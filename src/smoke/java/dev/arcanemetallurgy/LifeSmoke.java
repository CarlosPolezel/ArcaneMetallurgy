package dev.arcanemetallurgy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;

final class LifeSmoke {
    static volatile int stage;
    static int age;
    static int delay;
    static volatile boolean busy;
    static volatile Throwable failure;
    static final String world="life-"+System.currentTimeMillis();
    static final String[] keys={"gold","silver","iron"};
    static void check(boolean ok,String what){
        if(!ok)throw new IllegalStateException(what);
    }
    static void verify(ServerPlayer p){
        for(int i=0;i<3;i++){
            var s=Relics.slot(p,i+1);
            check(s.is(Arcane.item(keys[i]+"_relic")) && s.getCount()==1 &&
                s.getHoverName().getString().equals("test"+i),"slot "+i);
            check(p.getInventory().countItem(s.getItem())==0,"duplicate "+i);
        }
    }
    static void run(Minecraft mc){
        mc.options.pauseOnLostFocus=false;
        if(failure!=null)throw new IllegalStateException("Life test "+stage,failure);
        if(++age>6500)throw new IllegalStateException("Life timeout "+stage+" "+mc.screen);
        if(busy || mc.getOverlay()!=null)return;
        if(stage==0 && mc.screen instanceof TitleScreen){
            stage=1;
            var settings=new LevelSettings("AM life",GameType.SURVIVAL,false,Difficulty.PEACEFUL,
                true,new GameRules(),WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(world,settings,new WorldOptions(42L,false,false),
                WorldPresets::createNormalWorldDimensions);
            return;
        }
        if(stage==5){
            stage=6;
            mc.level.disconnect();
            mc.clearLevel(new TitleScreen());
            mc.setScreen(new TitleScreen());
            return;
        }
        if(stage==6 && mc.screen instanceof TitleScreen){
            stage=7;
            mc.createWorldOpenFlows().loadLevel(mc.screen,world);
            return;
        }
        if(stage==8){
            if(++delay==60){
                mc.options.hideGui=true;
            }
            if(delay==75){
                net.minecraft.client.Screenshot.grab(mc.gameDirectory,"workshop.png",mc.getMainRenderTarget(),m->{});
                mc.options.hideGui=false;
            }
            if(delay>100){
                if(StationSmoke.phase==16)mc.stop();
                else StationSmoke.tick(mc);
            }
            return;
        }
        var server=mc.getSingleplayerServer();
        if(mc.player==null || server==null || mc.level==null)return;
        if(stage==9){
            if(++delay==10)net.minecraft.client.KeyMapping.click(RelicClient.keys[1].getKey());
            if(delay==35)net.minecraft.client.KeyMapping.click(RelicClient.keys[0].getKey());
            if(delay>40 && mc.screen instanceof RelicClient.RackScreen screen){
                var menu=screen.getMenu();
                if(!menu.getSlot(0).hasItem() || RelicClient.seconds(0)==0)return;
                if(delay<135)return;
                net.minecraft.client.Screenshot.grab(mc.gameDirectory,"relics.png",mc.getMainRenderTarget(),m->{});
                System.out.println("AM_RACK_OK");
                mc.gameMode.handleInventoryMouseClick(menu.containerId,0,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,mc.player);
                stage=10;delay=0;
            }
            return;
        }
        if(stage==10){
            if(++delay<12)return;
            var menu=mc.player.containerMenu;
            check(!menu.getSlot(0).hasItem(),"shift remove");
            for(int i=3;i<39;i++)if(menu.getSlot(i).getItem().is(Arcane.item("gold_relic"))){
                mc.gameMode.handleInventoryMouseClick(menu.containerId,i,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,mc.player);
                stage=11;delay=0;return;
            }
            throw new IllegalStateException("missing gold");
        }
        if(stage==11){
            if(++delay<15)return;
            check(mc.player.containerMenu.getSlot(0).hasItem(),"shift equip");
            mc.player.closeContainer();
            stage=13;delay=0;return;
        }
        if(stage==13){
            if(++delay==10)mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            if(delay==20){
                check(RelicClient.tab!=null && RelicClient.tab.active,"inventory tab");
                check(RelicClient.tab.getX()>=0 && RelicClient.tab.getX()+RelicClient.tab.getWidth()<=mc.screen.width,"tab bounds");
                net.minecraft.client.Screenshot.grab(mc.gameDirectory,"inventory.png",mc.getMainRenderTarget(),m->{});
                RelicClient.tab.onPress();
            }
            if(delay>30 && mc.screen instanceof RelicClient.RackScreen screen){
                var menu=screen.getMenu();
                int id=menu.containerId;
                var pick=net.minecraft.world.inventory.ClickType.PICKUP;
                mc.gameMode.handleInventoryMouseClick(id,1,0,pick,mc.player);
                check(menu.getCarried().is(Arcane.item("silver_relic")),"pick up");
                mc.gameMode.handleInventoryMouseClick(id,1,0,pick,mc.player);
                check(menu.getCarried().isEmpty(),"put back");
                System.out.println("AM_TAB_OK");
                mc.player.closeContainer();
                stage=12;
            }
            return;
        }
        if(stage==2 && mc.player.isDeadOrDying()){
            mc.player.respawn();
            stage=3;
            return;
        }
        if(mc.screen!=null || mc.player.tickCount<25 || stage==2 || stage==6)return;
        if(stage==1 || stage==7){
            if(!ArqueuHud.drawn || ArqueuHud.value==null)return;
            var current=ArqueuHud.value;
            if(stage==7){
                check(current.amount()>=23 && current.amount()<100 && current.maximum()==150,"meter after login");
                ArqueuHud.accept(new Arqueu.Meter(java.util.UUID.randomUUID(),1,100));
                check(ArqueuHud.value==current,"foreign packet");
                net.minecraft.client.Screenshot.grab(mc.gameDirectory,"arqueu.png",mc.getMainRenderTarget(),msg->{});
                System.out.println("AM_HUD_OK "+current.amount()+"/"+current.maximum());
            }
        }
        var uuid=mc.player.getUUID();
        busy=true;
        server.execute(()->{
            try{
                var p=server.getPlayerList().getPlayer(uuid);
                if(p==null || !p.isAlive())return;
                if(stage==1){
                    var l=p.serverLevel();
                    var start=p.blockPosition().atY(260);
                    var end=start.south(3);
                    l.setBlockAndUpdate(start,net.minecraft.world.level.block.Blocks.IRON_BLOCK.defaultBlockState());
                    l.setBlockAndUpdate(end,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                    p.teleportTo(start.getX()+.5,261,start.getZ()+.5);
                    p.setOnGround(true);
                    p.setYRot(0);
                    p.setXRot(28);
                    p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Arcane.item("mercury_relic")));
                    check(Relics.exchange(p,1)==1,"mercury");
                    p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Arcane.item("mercury_activated")));
                    check(Arqueu.use(p,Arqueu.Power.mercury) && p.blockPosition().equals(end.above())
                        && p.getMainHandItem().isEmpty() && Arqueu.meter(p).amount()==70
                        && p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE),"passage");
                    System.out.println("AM_TRAVEL_OK");
                    check(Relics.exchange(p,1)==1,"mercury return");
                    p.removeAllEffects();
                    for(int i=0;i<3;i++){
                        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Arcane.item(keys[i]+"_relic"))
                            .setHoverName(Component.literal("test"+i)));
                        if(i==0){
                            Relics.equipment(p).put("slot1",p.getMainHandItem().save(new net.minecraft.nbt.CompoundTag()));
                            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                        }else check(Relics.exchange(p,i+1)==1,"equip");
                    }
                    verify(p);
                    Arqueu.state(p).putInt("Points",23);
                    Arqueu.state(p).putInt("gold",10);
                    Arqueu.state(p).putLong("until_gold",p.level().getGameTime()+1200);
                    stage=2;
                    p.kill();
                }else if(stage==3){
                    verify(p);
                    System.out.println("AM_DEATH_OK");
                    p.setInvulnerable(true);
                    p.teleportTo(server.getLevel(Level.NETHER),0.5,129,0.5,0,0);
                    stage=4;
                }else if(stage==4 && p.level().dimension()==Level.NETHER){
                    verify(p);
                    System.out.println("AM_DIMENSION_OK");
                    var spawn=server.overworld().getSharedSpawnPos();
                    p.teleportTo(server.overworld(),spawn.getX()+0.5,spawn.getY()+1,spawn.getZ()+0.5,0,0);
                    p.setInvulnerable(false);
                    stage=5;
                }else if(stage==7){
                    verify(p);
                    check(p.level().dimension()==Level.OVERWORLD,"return");
                    check(Arqueu.meter(p).maximum()==150 && Arqueu.state(p).getLong("until_gold")>0,"reconnect energy");
                    if(net.minecraftforge.fml.ModList.get().isLoaded("curios")){
                        check(Equipment.curios(p)!=null && !Relics.equipment(p).contains("slot1"),"curios storage");
                        System.out.println("AM_CURIOS_OK");
                    }
                    Arqueu.state(p).putInt("gold",9);
                    int sample=9;
                    for(String key:new String[]{"mercury","tin","platinum","bismuth"}){
                        for(int form=1;form<=4;form++){
                            var example=new ItemStack(Arcane.item(key+"_relic"));
                            example.getOrCreateTag().putInt("am_form",form);
                            p.getInventory().setItem(sample++,example);
                        }
                        sample++;
                    }
                    Arqueu.state(p).remove("until_gold");
                    p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Arcane.item("gold_activated")));
                    stage=9;
                }else if(stage==12){
                    verify(p);
                    check(Arqueu.state(p).getInt("gold")==10 && p.getMainHandItem().isEmpty(),"key dose");
                    System.out.println("AM_KEYS_OK");
                    for(int i=1;i<=3;i++){
                        check(Relics.exchange(p,i)==1 && Relics.slot(p,i).isEmpty() &&
                            p.getMainHandItem().is(Arcane.item(keys[i-1]+"_relic")),"unequip");
                        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                    }
                    System.out.println("AM_RECONNECT_OK");
                    var l=p.serverLevel();
                    var base=p.blockPosition().atY(230);
                    var tiles=net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE.defaultBlockState();
                    for(int x=-7;x<=7;x++)for(int z=-2;z<=9;z++){
                        l.setBlockAndUpdate(base.offset(x,0,z),tiles);
                        if(z==8 || x==-7 || x==7)for(int y=1;y<=6;y++){
                            var wall=x%3==0?net.minecraft.world.level.block.Blocks.WAXED_CUT_COPPER:
                                net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
                            if(y==4 && x%3==0)wall=net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
                            l.setBlockAndUpdate(base.offset(x,y,z),wall.defaultBlockState());
                        }
                    }
                    for(int i=0;i<8;i++){
                        int x=i<5?4-i*2:2-(i-5)*2,z=i<5?6:3;
                        if(i<5)l.setBlockAndUpdate(base.offset(x,1,z),tiles);
                        l.setBlockAndUpdate(base.offset(x,i<5?2:1,z),Arcane.machines.get(i).get().defaultBlockState());
                    }
                    l.setDayTime(1000);
                    p.teleportTo(l,base.getX()+.5,231,base.getZ()+.5,0,7);
                    delay=0;
                    stage=8;
                }
            }catch(Throwable ex){failure=ex;}
            finally{busy=false;}
        });
    }
}
