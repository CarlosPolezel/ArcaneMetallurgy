package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.Arcane.*;
import static dev.arcanemetallurgy.FactoryChecks.*;
import static net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class ChemistryChecks {
    static FluidStack solution(int amount){return new FluidStack(SOLUTION.get(),amount);}
    static IFluidHandler port(Machine m,Direction side){
        return m.getCapability(FLUID_HANDLER,side).resolve().orElseThrow();
    }
    static Machine next(GameTestHelper h,Tier t){
        var pos=new BlockPos(2,1,1);
        h.setBlock(pos,machines.get(t.ordinal()).get());
        return (Machine)h.getBlockEntity(pos);
    }
    static void operate(Machine m,int ticks,int rate){
        int initial=m.fe;
        for(int i=1;i<=ticks;i++){
            m.tick();
            check(m.fe==initial-i*rate,"charge "+m.tier+" tick "+i);
        }
    }
    static void ingredients(Machine m,int n){
        m.slots.insertItem(0,new ItemStack(Items.REDSTONE,n),false);
        m.slots.insertItem(1,new ItemStack(Items.QUARTZ,n),false);
        port(m,Direction.EAST).fill(new FluidStack(Fluids.WATER,1000*n),EXECUTE);
        m.fe=1000*n;
    }

    @GameTest(template="empty")
    public static void chemicalPipeline(GameTestHelper h){
        Machine mix=place(h,Tier.MIXER);
        Machine ref=next(h,Tier.REFINER);
        ingredients(mix,1);
        operate(mix,40,25);
        check(mix.input.isEmpty() && mix.at(0).isEmpty() && mix.at(1).isEmpty(),"inputs");
        var out=port(mix,Direction.WEST);
        var in=port(ref,Direction.EAST);
        check(in.fill(new FluidStack(Fluids.WATER,1000),EXECUTE)==0,"wrong fluid");
        check(FluidUtil.tryFluidTransfer(in,out,1000,false).getAmount()==1000 &&
            mix.output.getFluidAmount()==1000 && ref.input.isEmpty(),"simulate");
        check(FluidUtil.tryFluidTransfer(in,out,1000,true).getAmount()==1000 &&
            mix.output.isEmpty() && ref.input.getFluid().isFluidEqual(solution(1)),"pipe");
        ref.fe=20000;
        ref.slots.insertItem(0,new ItemStack(Items.RAW_COPPER,10),false);
        operate(ref,200,100);
        check(ref.at(6).is(item("copper_dust")) && ref.at(6).getCount()==40 &&
            ref.at(0).isEmpty() && ref.input.isEmpty(),"10 x 4");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void chemicalBuckets(GameTestHelper h){
        Machine mix=place(h,Tier.MIXER);
        Machine ext=next(h,Tier.EXTRACTOR);
        var p=h.makeMockPlayer();
        p.getAbilities().instabuild=false;
        var hand=InteractionHand.MAIN_HAND;
        p.setItemInHand(hand,new ItemStack(Items.WATER_BUCKET));
        check(mix.bucket(p,hand,Direction.EAST),"water");
        mix.fe=1000;
        mix.tick();
        check(mix.reason==1 && mix.fe==1000,"redstone missing");
        mix.slots.insertItem(0,new ItemStack(Items.REDSTONE),false);
        mix.tick();
        check(mix.reason==2 && mix.fe==1000,"quartz missing");
        mix.slots.insertItem(1,new ItemStack(Items.QUARTZ),false);
        operate(mix,40,25);
        check(mix.bucket(p,hand,Direction.WEST) && p.getItemInHand(hand).is(BUCKET.get()),"collect");
        check(ext.bucket(p,hand,Direction.EAST) && p.getItemInHand(hand).is(Items.BUCKET),"deliver");
        ext.fe=10000;
        ext.slots.insertItem(0,new ItemStack(Items.RAW_IRON,4),false);
        ext.tick();
        check(ext.reason==3 && ext.fe==10000,"no catalyst");
        ext.slots.insertItem(2,new ItemStack(item("catalyst")),false);
        operate(ext,40,250);
        check(ext.at(6).getCount()==20 && ext.at(6).is(item("iron_dust")) &&
            ext.input.isEmpty() && ext.at(2).getDamageValue()==4,"4 x 5");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void chemicalCapacity(GameTestHelper h){
        Machine m=place(h,Tier.MIXER);
        ingredients(m,2);
        m.output.setFluid(new FluidStack(Fluids.WATER,1));
        m.tick();
        check(m.plan==null && m.fe==2000,"incompatible tank");
        m.output.setFluid(solution(64000));
        m.tick();
        check(m.plan==null && m.reason==5 && m.fe==2000,"full");
        var out=port(m,Direction.WEST);
        out.drain(999,EXECUTE);
        m.tick();
        check(m.plan==null && m.at(0).getCount()==2 && m.fe==2000,"short by one");
        out.drain(1,EXECUTE);
        operate(m,20,25);
        var saved=m.saveWithoutMetadata();
        m.cancel();
        m.output.drain(64000,EXECUTE);
        m.load(saved);
        check(m.elapsed==20 && m.output.getFluidAmount()==63000 && m.input.getFluidAmount()==2000,"restore");
        operate(m,20,25);
        m.tick();
        check(m.output.getFluidAmount()==64000 && m.input.getFluidAmount()==1000 &&
            m.at(0).getCount()==1 && m.at(1).getCount()==1 && m.fe==1000 && m.plan==null,"full again");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void chemicalCatalyst(GameTestHelper h){
        Machine m=place(h,Tier.EXTRACTOR);
        var cat=new ItemStack(item("catalyst"));
        var invalid=cat.copy();
        invalid.getOrCreateTag().putBoolean("Unbreakable",true);
        check(!m.slots.isItemValid(2,invalid) && cat.getMaxDamage()==256,"durability");
        m.slots.insertItem(2,cat,false);
        m.fe=640000;
        port(m,Direction.EAST).fill(solution(64000),EXECUTE);
        int dust=0;
        for(int i=1;i<=253;i++){
            m.slots.insertItem(0,new ItemStack(Items.RAW_GOLD),false);
            operate(m,10,250);
            dust+=m.slots.extractItem(6,64,false).getCount();
            check(m.at(2).getDamageValue()==i,"wear "+i);
        }
        m.slots.insertItem(0,new ItemStack(Items.RAW_GOLD,16),false);
        m.slots.insertItem(5,new ItemStack(item("parallel4")),false);
        port(m,Direction.EAST).fill(solution(4000),EXECUTE);
        operate(m,5,750);
        check(m.plan.n()==3 && m.slots.extractItem(2,1,false).isEmpty(),"reserved");
        var save=m.saveWithoutMetadata();
        m.cancel();
        m.load(save);
        operate(m,5,750);
        check(m.at(2).isEmpty() && m.at(0).getCount()==13 && m.at(6).getCount()==15
            && dust+15==1280 && m.fe==0 && m.input.getFluidAmount()==4000,"256 total");
        h.succeed();
    }
}
