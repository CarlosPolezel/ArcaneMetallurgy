package dev.arcanemetallurgy;

import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.gametest.*;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.*;
import static net.minecraftforge.common.capabilities.ForgeCapabilities.*;
import static dev.arcanemetallurgy.FactoryChecks.*;
import static dev.arcanemetallurgy.Arcane.item;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class SeparatorChecks {
    static FluidStack water(int n){return new FluidStack(Fluids.WATER,n);}

    @GameTest(template="empty")
    public static void separatorBuckets(GameTestHelper h){
        Machine m=place(h,Tier.SEPARATOR);
        var p=h.makeMockPlayer();
        p.getAbilities().instabuild=false;
        var hand=InteractionHand.MAIN_HAND;
        p.setItemInHand(hand,new ItemStack(Items.WATER_BUCKET));
        check(!m.bucket(p,hand,Direction.WEST) && m.input.isEmpty(),"wrong face");
        check(m.bucket(p,hand,Direction.EAST) && p.getItemInHand(hand).is(Items.BUCKET),"empty bucket");
        check(m.input.getFluidAmount()==1000 && !m.bucket(p,hand,Direction.EAST),"input only");
        m.faces[5]=32;
        check(m.bucket(p,hand,Direction.WEST) && p.getItemInHand(hand).is(Items.WATER_BUCKET)
            && m.input.isEmpty(),"maintenance");
        m.input.fill(water(15001),EXECUTE);
        check(!m.bucket(p,hand,Direction.EAST) && m.input.getFluidAmount()==15001
            && p.getItemInHand(hand).is(Items.WATER_BUCKET),"no partial bucket");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void separatorPipe(GameTestHelper h){
        Machine m=place(h,Tier.SEPARATOR);
        var source=new FluidTank(20000);
        source.fill(water(17000),EXECUTE);
        var handle=m.getCapability(FLUID_HANDLER,Direction.EAST);
        var pipe=handle.resolve().orElseThrow();
        check(!m.getCapability(FLUID_HANDLER,Direction.WEST).isPresent(),"no mixer port");
        check(pipe.fill(new FluidStack(Fluids.LAVA,250),EXECUTE)==0,"lava");
        check(FluidUtil.tryFluidTransfer(pipe,source,17000,false).getAmount()==16000
            && source.getFluidAmount()==17000 && m.input.isEmpty(),"simulation");
        check(FluidUtil.tryFluidTransfer(pipe,source,17000,true).getAmount()==16000
            && source.getFluidAmount()==1000 && m.input.getFluidAmount()==16000,"capacity");
        m.faces[4]=0;
        m.resetPorts();
        check(!handle.isPresent() && !pipe.isFluidValid(0,water(1)) &&
            !m.getCapability(FLUID_HANDLER,Direction.EAST).isPresent(),"disabled");
        var tag=m.saveWithoutMetadata();
        int[] legacy=tag.getCompound("Machine").getIntArray("Faces");
        legacy[5]=16;
        tag.getCompound("Machine").putIntArray("Faces",legacy);
        m.load(tag);
        check(m.faces[5]==0 && m.faces[4]==0 && m.input.getFluidAmount()==16000,"legacy");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void separatorPower(GameTestHelper h){
        Machine m=place(h,Tier.SEPARATOR);
        m.faces[1]=4;
        var rear=m.getCapability(ENERGY,Direction.SOUTH).resolve().orElseThrow();
        var top=m.getCapability(ENERGY,Direction.UP).resolve().orElseThrow();
        var internal=m.getCapability(ENERGY,null).resolve().orElseThrow();
        check(rear.receiveEnergy(20000,true)==16000 && top.receiveEnergy(20000,true)==16000 && m.fe==0,"simulate");
        check(rear.receiveEnergy(7500,false)==7500 && top.receiveEnergy(12000,true)==8500,"remaining");
        check(top.receiveEnergy(6000,false)==6000 && internal.receiveEnergy(3000,false)==2500
            && rear.receiveEnergy(1,false)==0 && m.fe==16000,"shared quota");
        m.faces[1]=0;
        m.resetPorts();
        h.runAfterDelay(2,()->{
            check(!top.canReceive() && top.receiveEnergy(10,false)==0,"disabled power");
            check(rear.receiveEnergy(20000,false)==16000 && m.fe==32000,"new tick");
            check(rear.extractEnergy(10,false)==0,"receive only");
            h.succeed();
        });
    }

    @GameTest(template="empty")
    public static void separatorResume(GameTestHelper h){
        Machine m=place(h,Tier.SEPARATOR);
        m.faces[5]=32;
        var pipe=m.getCapability(FLUID_HANDLER,Direction.EAST).resolve().orElseThrow();
        pipe.fill(water(249),EXECUTE);
        m.slots.insertItem(0,new ItemStack(Items.RAW_GOLD),false);
        m.fe=601;
        m.tick();
        check(m.fe==601 && m.plan==null && m.reason==4,"short water");
        pipe.fill(water(1001),EXECUTE);
        for(int i=1;i<=15;i++){m.tick();check(m.fe==601-40*i,"40 FE");}
        m.tick();
        check(m.elapsed==15 && m.reason==6 && m.input.getFluidAmount()==1250,"pause");
        var state=m.saveWithoutMetadata();
        m.cancel();
        m.input.drain(1250,EXECUTE);
        m.load(state);
        var drain=m.getCapability(FLUID_HANDLER,Direction.WEST).resolve().orElseThrow();
        check(!m.invalid && m.elapsed==15 && drain.drain(1000,EXECUTE).isEmpty()
            && drain.drain(water(250),EXECUTE).isEmpty(),"reservation");
        m.fe+=599;
        for(int i=0;i<15;i++)m.tick();
        check(m.fe==0 && m.input.getFluidAmount()==1000 && m.at(0).isEmpty() &&
            m.at(6).is(item("gold_dust")) && m.at(6).getCount()==3,"completion");
        check(drain.drain(1000,SIMULATE).getAmount()==1000 && drain.drain(1000,EXECUTE).getAmount()==1000
            && m.input.isEmpty(),"release");
        h.succeed();
    }
}
