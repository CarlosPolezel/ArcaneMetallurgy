package dev.arcanemetallurgy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.client.Screenshot;
import net.minecraftforge.network.NetworkHooks;
@Mod.EventBusSubscriber(modid=Arcane.ID,value=Dist.CLIENT)
public class ClientSmoke {
    private static int frames;
    private static boolean created;
    private static int step,age,delay;
    private static double original;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        var mc=Minecraft.getInstance();
        if(e.phase!=TickEvent.Phase.END) return;
        if(Boolean.getBoolean("am.checkLife")){LifeSmoke.run(mc);return;}
        boolean test=Boolean.getBoolean("am.checkPanels");
        if(test && ++age>3600) throw new IllegalStateException("AM_PANEL_TIMEOUT "+step+" "+mc.screen);
        if(test) mc.options.pauseOnLostFocus=false;
        if(test && created){
            if(mc.level==null || mc.player==null || mc.getSingleplayerServer()==null || mc.getOverlay()!=null) return;
            if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null);
            if(++delay<20) return;
            if(step>=15){
                mc.getWindow().setGuiScale(original);
                System.out.println("AM_PANELS_OK");
                mc.stop();return;
            }
            var tier=Tier.values()[step%5];
            int scale=2+step/5;
            if(delay==20 || delay==40){
                boolean open=delay==40;
                var server=mc.getSingleplayerServer();
                var uuid=mc.player.getUUID();
                server.execute(()->{
                    var player=server.getPlayerList().getPlayer(uuid);
                    var pos=player.blockPosition().offset(2,0,0);
                    var world=player.serverLevel();
                    if(!open){
                        world.setBlockAndUpdate(pos,Arcane.machines.get(tier.ordinal()).get().defaultBlockState());
                        return;
                    }
                    var m=(Machine)world.getBlockEntity(pos);
                    m.fe=tier.buffer;
                    m.signal=1;
                    if(tier.fluid>0)m.input.fill(new net.minecraftforge.fluids.FluidStack(m.required(),tier.tank),
                        net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                    NetworkHooks.openScreen(player,m,pos);
                });
            }
            if(!(mc.screen instanceof Client.Screen s) || s.getMenu().machine.tier!=tier) return;
            if(delay<60) return;
            if(mc.getWindow().getGuiScale()!=scale || s.width!=mc.getWindow().getGuiScaledWidth()){
                mc.getWindow().setGuiScale(scale);
                s.resize(mc,mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
                return;
            }
            if(delay<70) return;
            if(s.width<206 || s.height<218) throw new IllegalStateException("panel exceeds window");
            String name="panel-"+scale+"-"+tier+".png";
            Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),msg->{});
            System.out.println("AM_PANEL "+name+" "+s.width+"x"+s.height);
            mc.player.closeContainer();
            delay=0;step++;return;
        }
        if(mc.screen instanceof TitleScreen && mc.getOverlay()==null && ++frames==5){
            System.out.println("AM_CLIENT_TITLE_OK");
            if(test){
                created=true;
                original=mc.getWindow().getGuiScale();
                var settings=new LevelSettings("AM panels",GameType.CREATIVE,false,net.minecraft.world.Difficulty.PEACEFUL,
                    true,new GameRules(),WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel("panels-"+System.currentTimeMillis(),settings,
                    new WorldOptions(42L,false,false),WorldPresets::createNormalWorldDimensions);
                return;
            }
            mc.stop();
        }
    }
}
