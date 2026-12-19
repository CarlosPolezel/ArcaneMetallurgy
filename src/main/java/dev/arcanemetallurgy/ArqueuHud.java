package dev.arcanemetallurgy;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Arcane.ID,value=Dist.CLIENT)
public final class ArqueuHud {
    static Arqueu.Meter value;
    static boolean drawn;
    static void accept(Arqueu.Meter m){
        var player=Minecraft.getInstance().player;
        if(player!=null && player.getUUID().equals(m.owner()) && m.maximum()>0 && m.amount()>=0 && m.amount()<=m.maximum())
            value=m;
    }
    @SubscribeEvent public static void leave(ClientPlayerNetworkEvent.LoggingOut event){value=null;drawn=false;}
    @SubscribeEvent public static void render(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();
        var m=value;
        if(m==null || mc.player==null || !mc.player.getUUID().equals(m.owner()) || mc.options.hideGui
            || mc.options.renderDebug || mc.screen!=null || mc.player.isSpectator())return;
        var g=event.getGuiGraphics();
        g.fill(6,6,112,26,0xc413172b);
        g.fill(9,19,109,23,0xff403855);
        g.fill(9,19,9+100*m.amount()/m.maximum(),23,0xff98e9e2);
        g.drawString(mc.font,"Arqueu",10,9,0xffdfcaff,true);
        var label=m.amount()+"/"+m.maximum();
        g.drawString(mc.font,label,108-mc.font.width(label),9,0xffffffff,true);
        drawn=true;
    }
}
