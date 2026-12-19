package dev.arcanemetallurgy;

import java.util.*;
import java.nio.file.*;
import java.io.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import static dev.arcanemetallurgy.Arcane.*;

final class LabSmoke {
    static final int[] sizes={0,100,500,1000,100,500,1000};
    static final List<Machine> machines=new ArrayList<>();
    static int scenario=-1,window,cycles;
    static long start,last;
    static PrintWriter csv;
    static BlockPos origin;
    static long produced;
    static boolean done;
    static void check(boolean test,String detail){
        if(!test)throw new IllegalStateException(detail);
    }
    static void step(MinecraftServer server,String mode){
        if(done)return;
        try{
            if(mode.equals("bench")) bench(server);
            else RestartSmoke.step(server,mode);
        }catch(Exception ex){
            ex.printStackTrace();
            System.out.println("AM_LAB_FAILED "+ex);
            stop(server);
        }
    }
    static void stop(MinecraftServer server){
        if(csv!=null)csv.close();
        done=true;
        server.halt(false);
    }
    static void setup(ServerLevel level) throws IOException{
        if(scenario<0){
            csv=new PrintWriter(Files.newBufferedWriter(Path.of("am-samples.csv")));
            csv.println("scenario,machines,active,window,tick,interval_ns,work_ns,loaded_chunks");
            var spawn=level.getSharedSpawnPos();
            origin=new BlockPos(spawn.getX() & ~15,290,spawn.getZ() & ~15);
            for(int i=0;i<2;i++)for(int j=0;j<2;j++)level.setChunkForced((origin.getX()>>4)+i,(origin.getZ()>>4)+j,true);
            System.out.println("AM_LAB_JVM "+Runtime.version()+" maxHeap="+Runtime.getRuntime().maxMemory()+" threads="+Runtime.getRuntime().availableProcessors());
        }
        for(var m:machines)level.setBlock(m.getBlockPos(),Blocks.AIR.defaultBlockState(),2);
        machines.clear();
        scenario++;
        if(scenario==sizes.length){
            System.out.println("AM_BENCH_OK");
            stop(level.getServer());
            return;
        }
        for(int i=0;i<sizes[scenario];i++){
            var pos=origin.offset(i%32,0,i/32);
            level.setBlock(pos,Arcane.machines.get(0).get().defaultBlockState(),2);
            var m=(Machine)level.getBlockEntity(pos);
            if(scenario>=4){
                m.fe=40000;
                m.slots.insertItem(0,new ItemStack(Items.RAW_IRON,64),false);
            }
            machines.add(m);
        }
        cycles=window=0;
        produced=0;
        last=start=System.nanoTime();
        System.out.println("AM_WARMUP "+scenario+" machines="+sizes[scenario]+" active="+(scenario>=4));
    }
    static void bench(MinecraftServer server) throws IOException{
        var level=server.overworld();
        if(scenario<0){setup(level);return;}
        long now=System.nanoTime();
        int tick=server.getTickCount();
        long work=server.tickTimes[(tick-1)%server.tickTimes.length];
        if(window>0)csv.println(scenario+","+sizes[scenario]+","+(scenario>=4)+","+window+","+tick+","+(now-last)+","+work+","+level.getChunkSource().getLoadedChunksCount());
        last=now;
        cycles++;
        if(scenario>=4 && cycles%40==0){
            for(var m:machines){
                check(!m.isRemoved() && m.fe==39200 && m.at(6).getCount()==2 && m.at(0).getCount()==63,"inactive "+m.getBlockPos()+" FE "+m.fe+" progress "+m.elapsed);
                m.fe+=800;
                m.slots.insertItem(0,new ItemStack(Items.RAW_IRON),false);
                produced+=m.slots.extractItem(6,64,false).getCount();
            }
        }
        if(now-start>=(window==0?60L:120L)*1000000000L){
            csv.flush();
            check(!csv.checkError(),"CSV");
            System.out.println("AM_WINDOW "+scenario+" "+window+" ticksTotal="+cycles+" dustTotal="+produced+" lastMSPT="+work/1e6);
            start=now;
            if(++window==4)setup(level);
        }
    }
}
