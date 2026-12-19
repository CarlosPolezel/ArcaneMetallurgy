package dev.arcanemetallurgy;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class Panel extends AbstractContainerMenu {
    final Machine machine;
    private final Player owner;
    final int[] data=new int[21];
    Panel(int id,Inventory inv,FriendlyByteBuf buf){
        this(id,inv,(Machine)inv.player.level().getBlockEntity(buf.readBlockPos()));
    }
    Panel(int id,Inventory inv,Machine m){
        super(Arcane.MENU.get(),id);
        machine=m;
        owner=inv.player;
        for(int i=0;i<10;i++){
            int index=i;
            addSlot(new SlotItemHandler(m.slots,i,i<6?9+i*18:126+(i-6)*18,44){
                public boolean isActive(){
                    return switch(index){
                        case 1 -> m.tier==Tier.MIXER;
                        case 2 -> m.tier==Tier.EXTRACTOR;
                        default -> index<6 || m.tier!=Tier.MIXER;
                    };
                }
                public boolean mayPickup(Player p){return index>=3 || value(9)==0;}
                public boolean mayPlace(ItemStack s){return index<6 && m.slots.isItemValid(index,s);}
            });
        }
        for(int i=0;i<36;i++) addSlot(new Slot(inv,i<27?i+9:i-27,23+18*(i%9),i<27?137+18*(i/9):195));
        // Vanilla transports each data slot as a signed short.
        for(int i=0;i<data.length*2;i++){
            int index=i/2,shift=(i%2)*16;
            addDataSlot(new DataSlot(){
                public int get(){return (short)(value(index)>>>shift);}
                public void set(int part){data[index]=(data[index]&~(65535<<shift))|((part&65535)<<shift);}
            });
        }
    }
    int value(int i){
        Machine m=machine;
        if(m.getLevel().isClientSide) return data[i];
        boolean running=m.plan!=null && !m.invalid;
        return switch(i){
            case 0 -> m.fe;
            case 1 -> m.input.getFluidAmount();
            case 2 -> m.output.getFluidAmount();
            case 3 -> m.elapsed;
            case 4 -> running?m.cost().duration():0;
            case 5 -> m.reason;
            case 6 -> running?m.plan.n():0;
            case 7 -> m.signal;
            case 8 -> m.export?1:0;
            case 9 -> m.plan==null?0:1;
            case 10 -> running?m.cost().spent(m.plan.n(),m.elapsed):0;
            case 11 -> running?m.cost().unit():0;
            case 12 -> m.receivedAt>=m.getLevel().getGameTime()-1?m.received:0;
            case 13 -> running && m.elapsed<m.cost().duration()?m.cost().charge(m.plan.n(),m.elapsed):0;
            case 20 -> m.currentYield();
            default -> m.faces[i-14];
        };
    }
    public boolean stillValid(Player p){
        var l=machine.getLevel();
        var pos=machine.getBlockPos();
        return p==owner && p.isAlive() && l!=null && p.level()==l && !machine.isRemoved()
            && l.hasChunkAt(pos) && l.getBlockEntity(pos)==machine && p.distanceToSqr(pos.getCenter())<=64 && l.mayInteract(p,pos);
    }
    public boolean clickMenuButton(Player p,int action){
        if(p.level().isClientSide || p.containerMenu!=this || !stillValid(p) || p.isSpectator()) return false;
        if(action==0) machine.signal=(machine.signal+1)%3;
        else if(action==1) machine.export=!machine.export;
        else if(action==2) machine.cancel();
        else if(action>=3 && action<15){
            int side=(action-3)%6;
            int mask=machine.allowedMask();
            int value=machine.faces[side];
            do { value=(value+(action<9?1:-1))&63; } while((value & ~mask)!=0);
            machine.faces[side]=value;
            machine.resetPorts();
        } else return false;
        machine.setChanged();
        return true;
    }
    public ItemStack quickMoveStack(Player p,int i){
        if(i<0 || i>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(i);
        if(!slot.hasItem() || !slot.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),before=stack.copy();
        if(i<10){
            if(!moveItemStackTo(stack,10,46,true)) return ItemStack.EMPTY;
        } else {
            boolean moved=false;
            for(int j=0;j<6;j++){
                Slot target=slots.get(j);
                if(!target.mayPlace(stack)) continue;
                int n=Math.min(machine.slots.getSlotLimit(j),stack.getMaxStackSize())-target.getItem().getCount();
                if(n<=0 || target.hasItem() && !ItemStack.isSameItemSameTags(stack,target.getItem())) continue;
                var copy=stack.split(Math.min(n,stack.getCount()));
                copy.grow(target.getItem().getCount());
                target.set(copy); moved=true; break;
            }
            if(!moved) return ItemStack.EMPTY;
        }
        if(stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(p,stack);
        machine.setChanged();
        return before;
    }
}
