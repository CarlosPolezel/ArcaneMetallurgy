package dev.arcanemetallurgy;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

@Mod.EventBusSubscriber(modid=Arcane.ID,value=Dist.DEDICATED_SERVER)
public class ServerSmoke {
    private static java.util.concurrent.CompletableFuture<Void> reload;
    private static Index before;
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
        var server=e.getServer();
        if(e.phase!=TickEvent.Phase.END || !server.isDedicatedServer()) return;
        if(Boolean.getBoolean("am.checkOres")){
            if(server.getTickCount()>=40)OreSmoke.scan(server);
            return;
        }
        String mode=System.getProperty("am.labMode","");
        if(!mode.isEmpty()){
            if(server.getTickCount()>=40) LabSmoke.step(server,mode);
            return;
        }
        if(server.getTickCount()==20){
            before=Index.get(server.overworld());
            reload=server.reloadResources(server.getPackRepository().getSelectedIds());
        }
        if(server.getTickCount()>=40 && reload!=null && reload.isDone()){
            reload.join();
            var after=Index.get(server.overworld());
            if(after==before || after.find(Tier.CRUSHER,net.minecraft.world.item.Items.RAW_IRON.getDefaultInstance())==null)
                throw new IllegalStateException("Reload failed to refresh industrial recipes");
            System.out.println("AM_RELOAD_OK");
            reload=null;
            System.out.println("AM_DEDICATED_READY");
            server.halt(false);
        }
    }
}
