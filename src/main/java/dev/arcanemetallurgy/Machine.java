package dev.arcanemetallurgy;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.*;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.*;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.*;
import static dev.arcanemetallurgy.Arcane.*;

public class Machine extends BlockEntity implements MenuProvider {
    final Tier tier;
    int fe,signal,reason,elapsed,rotation;
    boolean export;
    final int[] faces={2,1,0,4,8,16}; // bottom, top, front, back, left, right
    long receivedAt=-1;
    int received;
    final FluidTank input,output;
    record Plan(int n,int speed,int efficiency,ItemStack raw,ItemStack result,int damage,
                Industrial.Rules rules,ItemStack auxiliary,Tier.Cost price){}
    Plan plan;
    boolean invalid;
    final ItemStackHandler slots=new ItemStackHandler(10){
        protected void onContentsChanged(int i){setChanged();}
        public int getSlotLimit(int i){return switch(i){case 2,5->1;case 3,4->8;default->64;};}
        public boolean isItemValid(int i,ItemStack s){
            return switch(i){
                case 0 -> level!=null && Index.get(level).find(tier,s)!=null;
                case 1 -> tier==Tier.MIXER && level!=null && Index.get(level).auxiliaries.contains(s.getItem());
                case 2 -> tier==Tier.EXTRACTOR && s.is(item("catalyst")) && s.isDamageableItem()
                    && !s.isEnchanted() && s.getDamageValue()>=0 && s.getDamageValue()<256;
                case 3 -> s.is(item("speed"));
                case 4 -> s.is(item("efficiency"));
                case 5 -> parallel(s)>0;
                default -> false;
            };
        }
        public ItemStack extractItem(int i,int n,boolean sim){
            if(locked(i)) return ItemStack.EMPTY;
            return super.extractItem(i,n,sim);
        }
        public ItemStack insertItem(int i,ItemStack stack,boolean sim){
            return isItemValid(i,stack)?super.insertItem(i,stack,sim):stack;
        }
    };

    Machine(BlockPos p,BlockState state){
        super(ENTITY.get(),p,state);
        tier=((MachineBlock)state.getBlock()).tier;
        if(tier!=null) for(int i=0;i<faces.length;i++) faces[i]&=allowedMask();
        input=new FluidTank(tier==null?0:tier.tank,s->s.getFluid()==required()){
            protected void onContentsChanged(){setChanged();}
        };
        output=new FluidTank(tier==Tier.MIXER?tier.tank:0){
            protected void onContentsChanged(){setChanged();}
        };
    }
    int allowedMask(){
        return switch(tier){
            case CRUSHER -> 7;
            case MIXER -> 61; // no item output
            default -> 47;
        };
    }
    boolean usesInputTankOnly(){return tier==Tier.SEPARATOR || tier==Tier.REFINER || tier==Tier.EXTRACTOR;}
    Fluid required(){return tier==Tier.EXTRACTOR||tier==Tier.REFINER?SOLUTION.get():Fluids.WATER;}
    static int parallel(ItemStack stack){
        for(int i=1;i<=4;i++) if(stack.is(item("parallel"+i))) return i;
        return 0;
    }
    int currentYield(){
        if(plan!=null && !invalid) return plan.rules.count();
        if(at(0).isEmpty() || level==null){
            var fields=Settings.active.get(tier);
            return fields==null?tier.yield:Settings.choose(fields.get(2),tier.yield);
        }
        var index=Index.get(level);
        var recipe=index.find(tier,at(0));
        return recipe==null?tier.yield:index.effective.get(recipe).count();
    }
    ItemStack at(int i){return slots.getStackInSlot(i);}
    boolean locked(int i){return (plan!=null || invalid) && i<3;}
    int space(ItemStack result){
        if(tier==Tier.MIXER) return output.fill(new FluidStack(SOLUTION.get(),tier.tank),SIMULATE);
        int free=0;
        for(int i=6;i<10;i++){
            if(at(i).isEmpty()) free+=64;
            else if(ItemStack.isSameItemSameTags(at(i),result)) free+=64-at(i).getCount();
        }
        return free;
    }
    void start(){
        for(int i=3;i<=5;i++){
            if(!at(i).isEmpty() && (!slots.isItemValid(i,at(i)) || at(i).getCount()>slots.getSlotLimit(i))){
                reason=8;
                return;
            }
        }
        var index=Index.get(level);
        var recipe=index.find(tier,at(0));
        if(recipe==null){reason=1;return;}
        var rules=index.effective.get(recipe);
        if(at(0).getCount()<rules.primary()){reason=1;return;}
        if(tier==Tier.MIXER && (!at(1).is(recipe.second()) || at(1).getCount()<rules.secondary())){reason=2;return;}
        if(tier==Tier.EXTRACTOR && !slots.isItemValid(2,at(2))){reason=3;return;}
        if(rules.fluid()>0 && (input.getFluidAmount()<rules.fluid() || input.getFluid().getFluid()!=required())){
            reason=4;return;
        }
        var result=tier==Tier.MIXER?ItemStack.EMPTY:new ItemStack(recipe.product());
        int n=Math.min(1<<parallel(at(5)),at(0).getCount()/rules.primary());
        if(tier==Tier.MIXER) n=Math.min(n,at(1).getCount()/rules.secondary());
        if(tier==Tier.EXTRACTOR) n=Math.min(n,256-at(2).getDamageValue());
        if(rules.fluid()>0) n=Math.min(n,input.getFluidAmount()/rules.fluid());
        n=Math.min(n,space(result)/rules.count());
        if(n<=0){reason=5;return;}
        int speed=at(3).getCount(),eff=at(4).getCount();
        var price=rules.ticks()==tier.ticks && rules.energy()==tier.energy?tier.cost(speed,eff)
            :Tier.calculate(rules.ticks(),rules.energy(),speed,eff);
        plan=new Plan(n,speed,eff,at(0).copyWithCount(n*rules.primary()),result,at(2).getDamageValue(),rules,
            tier==Tier.MIXER?at(1).copyWithCount(n*rules.secondary()):ItemStack.EMPTY,price);
        setChanged();
    }
    boolean coherent(){
        var p=plan;
        int volume=p.rules.fluid();
        return p.n>0 && p.n<=16 && p.speed>=0 && p.speed<=8 && p.efficiency>=0 && p.efficiency<=8 &&
            elapsed>=0 && elapsed<=cost().duration() && !p.raw.isEmpty() && p.raw.getCount()==p.n*p.rules.primary()
            && at(0).getCount()>=p.raw.getCount() && ItemStack.isSameItemSameTags(at(0),p.raw)
            && (volume==0 || input.getFluid().getFluid()==required() && input.getFluidAmount()>=p.n*volume)
            && (tier!=Tier.EXTRACTOR || slots.isItemValid(2,at(2)) && at(2).getDamageValue()==p.damage && p.damage+p.n<=256)
            && (tier==Tier.MIXER?!p.auxiliary.isEmpty() && ItemStack.isSameItemSameTags(at(1),p.auxiliary)
                && at(1).getCount()>=p.n*p.rules.secondary():!p.result.isEmpty() && !p.result.is(p.raw.getItem()));
    }
    Tier.Cost cost(){return plan.price;}
    void finish(){
        var p=plan;
        int left=p.n*p.rules.count();
        if(space(p.result)<left){reason=5;return;}
        if(!coherent()){invalid=true;reason=8;return;}
        at(0).shrink(p.n*p.rules.primary());
        input.drain(p.n*p.rules.fluid(),EXECUTE);
        if(tier==Tier.MIXER){
            at(1).shrink(p.n*p.rules.secondary());
            output.fill(new FluidStack(SOLUTION.get(),left),EXECUTE);
        } else {
            if(tier==Tier.EXTRACTOR){
                if(p.damage+p.n==256) slots.setStackInSlot(2,ItemStack.EMPTY);
                else at(2).setDamageValue(p.damage+p.n);
            }
            for(int i=6;i<10 && left>0;i++){
                if(!at(i).isEmpty() && !ItemStack.isSameItemSameTags(at(i),p.result)) continue;
                int add=Math.min(left,64-at(i).getCount());
                slots.setStackInSlot(i,p.result.copyWithCount(at(i).getCount()+add));
                left-=add;
            }
        }
        cancel();
    }
    void cancel(){invalid=false;plan=null;elapsed=0;setChanged();}
    boolean advance(){
        if(invalid){reason=8;return false;}
        if(signal!=0 && level.hasNeighborSignal(worldPosition)!=(signal==1)){reason=7;return false;}
        if(plan==null){
            if(at(0).isEmpty()){reason=1;return false;}
            start();
        }
        if(plan==null) return false;
        var c=cost();
        reason=0;
        if(elapsed==c.duration()){finish();return false;}
        int due=c.charge(plan.n,elapsed);
        if(fe<due){reason=6;return false;}
        fe-=due; elapsed++; setChanged();
        if(elapsed==c.duration()) finish();
        return true;
    }
    void tick(){
        if(export && level.getGameTime()%4==0) push();
        boolean active=advance();
        if(active!=getBlockState().getValue(MachineBlock.ACTIVE))
            level.setBlock(worldPosition,getBlockState().setValue(MachineBlock.ACTIVE,active),2);
    }
    int face(Direction side){
        if(side==null) return allowedMask();
        Direction f=getBlockState().getValue(MachineBlock.FACING);
        return faces[side==Direction.DOWN?0:side==Direction.UP?1:side==f?2:side==f.getOpposite()?3:side==f.getClockWise()?4:5];
    }
    void push(){
        Direction[] directions=Direction.values();
        for(int i=6;i<10;i++){
            if(at(i).isEmpty()) continue;
            int first=rotation;
            for(int j=0;j<6;j++){
                Direction side=directions[(first+j)%6];
                if((face(side)&2)==0) continue;
                var pos=worldPosition.relative(side);
                if(!level.hasChunkAt(pos)) continue;
                var other=level.getBlockEntity(pos);
                if(other==null) continue;
                var target=other.getCapability(ForgeCapabilities.ITEM_HANDLER,side.getOpposite()).resolve();
                if(target.isEmpty()) continue;
                var rest=ItemHandlerHelper.insertItemStacked(target.get(),at(i).copy(),false);
                int accepted=at(i).getCount()-rest.getCount();
                if(accepted<=0) continue;
                slots.extractItem(i,accepted,false);
                rotation=(side.ordinal()+1)%6;
                if(rest.isEmpty()) break;
            }
        }
    }

    class Power implements IEnergyStorage {
        final Direction side;
        Power(Direction side){this.side=side;}
        public int receiveEnergy(int amount,boolean sim){
            if(!canReceive() || level==null || level.isClientSide) return 0;
            long now=level.getGameTime();
            int used=receivedAt==now?received:0;
            int n=Math.max(0,Math.min(amount,Math.min(tier.rate-used,tier.buffer-fe)));
            if(!sim && n>0){receivedAt=now;received=used+n;fe+=n;setChanged();}
            return n;
        }
        public int extractEnergy(int amount,boolean sim){return 0;}
        public int getEnergyStored(){return fe;}
        public int getMaxEnergyStored(){return tier.buffer;}
        public boolean canExtract(){return false;}
        public boolean canReceive(){return !isRemoved() && (face(side)&4)!=0;}
    }
    class Port implements IItemHandler {
        final Direction side;
        Port(Direction side){this.side=side;}
        public int getSlots(){return 10;}
        public ItemStack getStackInSlot(int i){return at(i).copy();}
        public int getSlotLimit(int i){return slots.getSlotLimit(i);}
        public boolean isItemValid(int i,ItemStack s){return !isRemoved() && i<3 && (face(side)&1)!=0 && slots.isItemValid(i,s);}
        public ItemStack insertItem(int i,ItemStack s,boolean sim){return isItemValid(i,s)?slots.insertItem(i,s,sim):s;}
        public ItemStack extractItem(int i,int n,boolean sim){
            return !isRemoved() && i>=6 && (face(side)&2)!=0?slots.extractItem(i,n,sim):ItemStack.EMPTY;
        }
    }
    class Pipes implements IFluidHandler {
        final Direction side;
        Pipes(Direction side){this.side=side;}
        public int getTanks(){return tier==Tier.MIXER?2:1;}
        public FluidStack getFluidInTank(int i){return (i==0?input:output).getFluid().copy();}
        public int getTankCapacity(int i){return (i==0?input:output).getCapacity();}
        public boolean isFluidValid(int i,FluidStack f){
            return i==0 && !isRemoved() && (face(side)&8)!=0 && f.getFluid()==required() && !f.hasTag();
        }
        public int fill(FluidStack f,FluidAction action){
            return !isRemoved() && (face(side)&8)!=0 && isFluidValid(0,f)?input.fill(f,action):0;
        }
        public FluidStack drain(FluidStack f,FluidAction a){
            if(isRemoved() || f.isEmpty()) return FluidStack.EMPTY;
            if((face(side)&16)!=0 && f.isFluidEqual(output.getFluid())) return output.drain(f,a);
            if((face(side)&32)!=0 && !locked(0)) return input.drain(f,a);
            return FluidStack.EMPTY;
        }
        public FluidStack drain(int n,FluidAction a){
            if(isRemoved() || n<=0) return FluidStack.EMPTY;
            if((face(side)&16)!=0 && !output.isEmpty()) return output.drain(n,a);
            if((face(side)&32)!=0 && !locked(0)) return input.drain(n,a);
            return FluidStack.EMPTY;
        }
    }
    boolean bucket(Player p,InteractionHand h,Direction side){
        ItemStack held=p.getItemInHand(h);
        Pipes pipe=new Pipes(side);
        Item result;
        if(held.is(required().getBucket()) && pipe.fill(new FluidStack(required(),1000),SIMULATE)==1000){
            pipe.fill(new FluidStack(required(),1000),EXECUTE);
            result=Items.BUCKET;
        } else if(held.is(Items.BUCKET) && pipe.drain(1000,SIMULATE).getAmount()==1000){
            result=pipe.drain(1000,EXECUTE).getFluid().getBucket();
        } else return false;
        p.setItemInHand(h,ItemUtils.createFilledResult(held,p,new ItemStack(result)));
        return true;
    }

    record Key(Capability<?> cap,Direction side){}
    final Map<Key,LazyOptional<?>> ports=new HashMap<>();
    public <T> LazyOptional<T> getCapability(Capability<T> cap,Direction side){
        if(tier!=null && !isRemoved()){
            int mask=face(side);
            if(cap==ForgeCapabilities.ENERGY && (mask&4)!=0)
                return ports.computeIfAbsent(new Key(cap,side),k->LazyOptional.of(()->new Power(side))).cast();
            if(cap==ForgeCapabilities.ITEM_HANDLER && (mask&3)!=0)
                return ports.computeIfAbsent(new Key(cap,side),k->LazyOptional.of(()->new Port(side))).cast();
            int fluidMask=usesInputTankOnly()?40:56;
            if(cap==ForgeCapabilities.FLUID_HANDLER && (mask&fluidMask)!=0 && tier.tank>0)
                return ports.computeIfAbsent(new Key(cap,side),k->LazyOptional.of(()->new Pipes(side))).cast();
        }
        return super.getCapability(cap,side);
    }
    void resetPorts(){
        var old=new ArrayList<>(ports.values());
        ports.clear();
        old.forEach(LazyOptional::invalidate);
    }
    @Override public void invalidateCaps(){super.invalidateCaps();resetPorts();}
    public Component getDisplayName(){return getBlockState().getBlock().getName();}
    public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new Panel(id,inv,this);}
    protected void saveAdditional(CompoundTag root){
        super.saveAdditional(root);
        if(tier==null) return;
        CompoundTag n=new CompoundTag();
        n.putInt("Version",1);n.putInt("FE",fe);n.putIntArray("Faces",faces);
        n.putInt("Signal",signal);n.putBoolean("Export",export);
        n.put("Items",slots.serializeNBT());
        n.put("Input",input.writeToNBT(new CompoundTag()));
        n.put("Output",output.writeToNBT(new CompoundTag()));
        if(plan!=null){
            CompoundTag p=new CompoundTag();
            p.putInt("Size",plan.n);p.putInt("Speed",plan.speed);p.putInt("Efficiency",plan.efficiency);
            p.putInt("Damage",plan.damage);p.putInt("Elapsed",elapsed);
            p.put("Raw",plan.raw.save(new CompoundTag()));p.put("Result",plan.result.save(new CompoundTag()));
            var r=plan.rules;
            p.putIntArray("Rules",new int[]{r.ticks(),r.energy(),r.count(),r.fluid(),r.primary(),r.secondary()});
            p.put("Aux",plan.auxiliary.save(new CompoundTag()));
            n.put("Plan",p);
        }
        root.put("Machine",n);
    }
    public void load(CompoundTag root){
        super.load(root);
        if(tier==null) return;
        CompoundTag n=root.getCompound("Machine");
        fe=Math.max(0,n.getInt("FE"));signal=n.getInt("Signal");export=n.getBoolean("Export");
        if(n.getIntArray("Faces").length==6) System.arraycopy(n.getIntArray("Faces"),0,faces,0,6);
        if(signal<0 || signal>2) signal=0;
        for(int i=0;i<faces.length;i++) faces[i]&=allowedMask();
        resetPorts();
        // Evolution writes only version and energy. A reload must replace all slots.
        var items=n.getCompound("Items").copy();
        items.putInt("Size",10);
        slots.deserializeNBT(items);
        input.readFromNBT(n.getCompound("Input"));output.readFromNBT(n.getCompound("Output"));
        plan=null;elapsed=0;invalid=false;
        if(n.contains("Plan")){
            var p=n.getCompound("Plan");
            elapsed=p.getInt("Elapsed");
            int[] v=p.getIntArray("Rules");
            int speed=p.getInt("Speed"),eff=p.getInt("Efficiency");
            boolean legacy=!p.contains("Rules");
            var r=v.length==6?new Industrial.Rules(v[0],v[1],v[2],v[3],v[4],v[5]):Industrial.Rules.base(tier);
            invalid=n.getInt("Version")!=1 || (!legacy && v.length!=6);
            try{r.validate(tier);}catch(IllegalArgumentException ex){invalid=true;}
            var price=invalid || speed<0 || speed>8 || eff<0 || eff>8?tier.cost(0,0):
                Tier.calculate(r.ticks(),r.energy(),speed,eff);
            plan=new Plan(p.getInt("Size"),speed,eff,ItemStack.of(p.getCompound("Raw")),
                ItemStack.of(p.getCompound("Result")),p.getInt("Damage"),r,
                legacy?at(1).copy():ItemStack.of(p.getCompound("Aux")),price);
            invalid=invalid || !coherent();
        }
    }
}
