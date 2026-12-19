package dev.arcanemetallurgy;

import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import static dev.arcanemetallurgy.LifeSmoke.*;
import static dev.arcanemetallurgy.Arcane.*;

final class StationSmoke {
    static int phase,wait;
    static final String[] inputs={"silver_ingot","silver_purified","silver_activated","silver_relic"};
    static void tick(Minecraft mc){
        if(++wait>240)throw new IllegalStateException("station timeout "+phase+" screen="+mc.screen+" menu="+mc.player.containerMenu);
        int step=phase/4;
        if(phase%4==0){
            if(mc.screen!=null || wait<12)return;
            busy=true;
            var server=mc.getSingleplayerServer();
            var uuid=mc.player.getUUID();
            server.execute(()->{
                try{
                    var p=server.getPlayerList().getPlayer(uuid);
                    if(step==0){
                        p.getInventory().clearContent();
                        p.getInventory().setItem(9,new ItemStack(item(inputs[0])));
                        p.getInventory().selected=0;
                    }
                    if(step==3){
                        check(p.getInventory().countItem(item(inputs[3]))==1,"crafted relic");
                        System.out.println("AM_STATIONS_OK");
                        phase=16;
                        return;
                    }
                    var l=p.serverLevel();
                    var pos=p.blockPosition().south(2);
                    l.setBlockAndUpdate(pos,machines.get(5+step).get().defaultBlockState());
                    for(int i=0;i<9;i++)if(p.getInventory().getItem(i).isEmpty()){
                        p.getInventory().selected=i;break;
                    }
                    check(p.getMainHandItem().isEmpty(),"not empty");
                    var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
                    l.getBlockState(pos).use(l,p,InteractionHand.MAIN_HAND,hit);
                    check(p.containerMenu instanceof StationMenu,"open "+step);
                    System.out.println("AM_OPEN "+step+" count="+p.getInventory().countItem(item(inputs[step])));
                    phase++;wait=0;
                }catch(Throwable t){failure=t;}
                finally{busy=false;}
            });
        }else if(mc.screen instanceof StationScreen screen && wait>=12){
            var menu=screen.getMenu();
            if(phase%4==1){
                for(int i=3;i<39;i++)if(menu.getSlot(i).getItem().is(item(inputs[step]))){
                    mc.gameMode.handleInventoryMouseClick(menu.containerId,i,0,ClickType.QUICK_MOVE,mc.player);
                    phase++;wait=0;return;
                }
            }else if(phase%4==2){
                check(menu.preview().is(item(inputs[step+1])),"preview");
                net.minecraft.client.Screenshot.grab(mc.gameDirectory,STATIONS[step]+".png",mc.getMainRenderTarget(),msg->{});
                check(screen.mouseClicked(screen.getGuiLeft()+96,screen.getGuiTop()+94,0),"craft button");
                phase++;wait=0;
            }else{
                if(!menu.getSlot(2).hasItem())return;
                check(menu.getSlot(2).getItem().is(item(inputs[step+1])),"output");
                mc.player.closeContainer();
                phase++;wait=0;
            }
        }
    }
}
