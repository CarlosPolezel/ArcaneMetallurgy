package dev.arcanemetallurgy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fluids.FluidStack;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static dev.arcanemetallurgy.LabSmoke.*;

final class RestartSmoke {
    static BlockPos p;
    static int stage,deadline;
    static void step(MinecraftServer server,String mode){
        var level=server.overworld();
        int tick=server.getTickCount();
        if(stage==0){
            p=new BlockPos(4104,290,4104);
            level.setChunkForced(256,256,true);
            level.getChunk(256,256);
            if(mode.equals("save")){
                level.setBlock(p,Blocks.AIR.defaultBlockState(),2);
                level.setBlock(p,Arcane.machines.get(Tier.EXTRACTOR.ordinal()).get().defaultBlockState(),2);
                var m=(Machine)level.getBlockEntity(p);
                m.slots.insertItem(0,new ItemStack(Items.RAW_GOLD),false);
                m.slots.insertItem(2,new ItemStack(Arcane.item("catalyst")),false);
                m.input.fill(new FluidStack(Arcane.SOLUTION.get(),500),EXECUTE);
                m.fe=2500;
                for(int i=0;i<4;i++)m.tick();
                m.signal=1;
                m.setChanged();
                System.out.println("AM_SAVE_ACTIVE "+m.elapsed+" "+m.fe);
                stop(server);
                return;
            }
            verify((Machine)level.getBlockEntity(p));
            System.out.println("AM_RESTART_OK");
            level.setChunkForced(256,256,false);
            stage=1;deadline=tick+1200;
        }else if(stage==1){
            check(tick<deadline,"chunk unload timeout");
            if(level.getChunkSource().getChunkNow(256,256)!=null)return;
            System.out.println("AM_UNLOADED");
            stage=2;deadline=tick+40;
        }else if(stage==2 && tick>=deadline){
            level.setChunkForced(256,256,true);
            level.getChunk(256,256);
            var m=(Machine)level.getBlockEntity(p);
            verify(m);
            m.signal=0;
            m.setChanged();
            stage=3;deadline=tick+100;
        }else if(stage==3){
            check(tick<deadline,"resume timeout");
            var m=(Machine)level.getBlockEntity(p);
            if(m.plan!=null)return;
            check(m.at(6).getCount()==5 && m.at(6).is(Arcane.item("gold_dust")) && m.at(0).isEmpty()
                && m.input.getFluidAmount()==250 && m.at(2).getDamageValue()==1 && m.fe==0,"resource balance");
            level.setChunkForced(256,256,false);
            System.out.println("AM_RESUME_OK 5 dust 250 mB 1 use");
            stop(server);
        }
    }
    static void verify(Machine m){
        check(m!=null && !m.invalid && m.elapsed==4 && m.fe==1500 && m.at(0).getCount()==1 &&
            m.at(6).isEmpty() && m.input.getFluidAmount()==500 && m.at(2).getDamageValue()==0 && m.signal==1,"snapshot");
    }
}
