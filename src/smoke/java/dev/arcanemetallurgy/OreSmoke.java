package dev.arcanemetallurgy;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraftforge.registries.ForgeRegistries;

final class OreSmoke {
    static int index;
    static final Map<String,Integer> found=new TreeMap<>();
    static void scan(MinecraftServer server){
        var l=server.overworld();
        var p=l.getSharedSpawnPos();
        var pos=new BlockPos.MutableBlockPos();
        var chunk=l.getChunk((p.getX()>>4)+index%13-6,(p.getZ()>>4)+index/13-6);
        for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=-64;y<=112;y++){
            var b=chunk.getBlockState(pos.set(x,y,z)).getBlock();
            var key=ForgeRegistries.BLOCKS.getKey(b);
            if(key!=null && key.getNamespace().equals(Arcane.ID) && key.getPath().endsWith("_ore"))
                found.merge(key.getPath(),1,Integer::sum);
        }
        if(++index==169){
            System.out.println("AM_ORES_SAMPLE "+found);
            boolean ok=true;
            for(String m:Arcane.METALS)if(Arcane.catalog.containsKey("raw_"+m))
                ok &= found.containsKey(m+"_ore") || found.containsKey("deepslate_"+m+"_ore");
            System.out.println(ok?"AM_ORES_OK":"AM_ORES_FAILED");
            server.halt(false);
        }
    }
}
