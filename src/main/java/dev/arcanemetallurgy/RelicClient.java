package dev.arcanemetallurgy;

import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static org.lwjgl.glfw.GLFW.*;

@Mod.EventBusSubscriber(modid=Arcane.ID,value=Dist.CLIENT)
public final class RelicClient {
    static KeyMapping key(String id,int code){return new KeyMapping("key.am."+id,code,"key.categories.am");}
    static final KeyMapping[] keys={key("open",GLFW_KEY_R),key("one",GLFW_KEY_Z),key("two",GLFW_KEY_X),key("three",GLFW_KEY_C)};
    static RelicKeys.Bar bar;
    static long time;
    static void receive(RelicKeys.Bar info){
        var p=Minecraft.getInstance().player;
        if(p!=null && info.id().equals(p.getUUID()) && info.types().length==3 && info.remaining().length==3){
            bar=info;time=p.level().getGameTime();
        }
    }
    @SubscribeEvent public static void exit(ClientPlayerNetworkEvent.LoggingOut e){bar=null;}
    static void send(int i){Arqueu.channel.sendToServer(new RelicKeys.Action(i));}
    @SubscribeEvent public static void input(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        for(int i=0;i<4;i++)while(keys[i].consumeClick()){
            if(mc.player!=null && mc.screen==null && !mc.player.isSpectator())send(i);
        }
    }
    static Button tab;
    @SubscribeEvent public static void attach(ScreenEvent.Init.Post event){
        if(event.getScreen() instanceof InventoryScreen screen){
            tab=Button.builder(Component.translatable("am.relics"),b->{
                if(screen.getMenu().getCarried().isEmpty())send(0);
            }).bounds(screen.getGuiLeft(),screen.getGuiTop()-19,74,18).build();
            event.addListener(tab);
        }
    }
    @SubscribeEvent public static void align(ScreenEvent.Render.Pre event){
        if(event.getScreen() instanceof InventoryScreen s && tab!=null){
            int left=s.getGuiLeft(),top=s.getGuiTop();
            // Keep the tab opposite recipe toasts. At minimum height anchor beside the bag.
            tab.setPosition(left,Math.max(0,top-19));
            if(top<19){
                int x=left+178;
                if(x+74>s.width)x=Math.max(0,left-75);
                tab.setWidth(Math.min(74,x<left?left-1:s.width-x));
                tab.setPosition(x,top+34);
            }else tab.setWidth(74);
            tab.active=s.getMenu().getCarried().isEmpty();
        }
    }
    static int seconds(int i){
        if(bar==null || Minecraft.getInstance().level==null)return 0;
        return (int)Math.max(0,(bar.remaining()[i]-(Minecraft.getInstance().level.getGameTime()-time)+19)/20);
    }
    static String label(int i){
        return keys[i+1].getTranslatedKeyMessage().getString();
    }
    @SubscribeEvent public static void overlay(RenderGuiEvent.Post e){
        var mc=Minecraft.getInstance();
        if(bar==null || mc.player==null || mc.screen!=null || mc.options.hideGui || mc.options.renderDebug || mc.player.isSpectator())return;
        var g=e.getGuiGraphics();
        for(int i=0;i<3;i++){
            int x=6+36*i,sec=seconds(i),type=bar.types()[i];
            int tint=type==0 || type==6?0xff8391a1:sec>0?0xffffb475:0xff86ead1;
            g.fill(x,28,x+34,42,0xd013172b);
            g.fill(x,41,x+34,42,tint);
            String value=sec>0?sec+"s":label(i);
            g.drawCenteredString(mc.font,mc.font.plainSubstrByWidth(value,32),x+17,31,tint);
        }
    }
    static final class RackScreen extends AbstractContainerScreen<RelicMenu>{
        RackScreen(RelicMenu m,Inventory inv,Component title){
            super(m,inv,title);
            imageWidth=188;imageHeight=186;
        }
        protected void init(){
            super.init();
            addRenderableWidget(Button.builder(Component.translatable("am.bag"),b->{
                onClose();
                minecraft.setScreen(new InventoryScreen(minecraft.player));
            }).bounds(leftPos+111,topPos+5,70,16).build());
        }
        public boolean keyPressed(int key,int scan,int modifiers){
            if(keys[0].matches(key,scan)){onClose();return true;}
            return super.keyPressed(key,scan,modifiers);
        }
        protected void renderBg(GuiGraphics g,float partial,int mx,int my){
            int x=leftPos,y=topPos;
            g.fill(x-1,y-1,x+189,y+187,0xffb49158);
            g.fillGradient(x,y,x+188,y+186,0xff242944,0xff101e2b);
            g.fill(x+6,y+24,x+182,y+25,0xff6c6170);
            for(int i=0;i<3;i++){
                int u=x+8+i*60;
                boolean full=menu.getSlot(i).hasItem();
                int trim=full?0xffe9ba78:0xff627289;
                g.fill(u,y+29,u+52,y+78,trim);
                g.fillGradient(u+1,y+30,u+51,y+77,0xff334259,0xff172235);
                for(int j=-12;j<=12;j++){
                    int r=12-Math.abs(j);
                    g.fill(u+26-r,y+47+j,u+27+r,y+48+j,trim);
                }
            }
            for(var s:menu.slots){
                int a=x+s.x,b=y+s.y;
                g.fill(a-1,b-1,a+17,b+17,0xff586779);
                g.fillGradient(a,b,a+16,b+16,0xff101827,0xff263648);
            }
        }
        protected void renderLabels(GuiGraphics g,int x,int y){
            g.drawString(font,title,9,10,0xffffd497,true);
            for(int i=0;i<3;i++){
                int t=RelicKeys.power(Equipment.metal(menu.getSlot(i).getItem()));
                int sec=seconds(i);
                String state=t==0?"–":t==6?"◇":sec>0?sec+"s":"♦";
                String text=label(i)+"  "+state;
                g.drawCenteredString(font,font.plainSubstrByWidth(text,48),34+i*60,64,sec>0?0xffffb475:0xff94ebdf);
            }
            var a=ArqueuHud.value;
            if(a!=null){
                g.drawString(font,"Arqueu "+a.amount()+"/"+a.maximum(),13,85,0xffcfe7fa,false);
                g.fill(106,87,175,91,0xff465568);
                g.fill(106,87,106+69*a.amount()/a.maximum(),91,0xff73e0cf);
            }
        }
        public void render(GuiGraphics g,int x,int y,float partial){
            renderBackground(g);super.render(g,x,y,partial);renderTooltip(g,x,y);
            for(int i=0;i<3;i++)if(isHovering(8+60*i,29,52,49,x,y) && (hoveredSlot==null || !hoveredSlot.hasItem())){
                var type=RelicKeys.power(Equipment.metal(menu.getSlot(i).getItem()));
                g.renderTooltip(font,Component.literal(label(i)+" · ").append(Component.translatable("am.power."+type)),x,y);
            }
        }
    }
}
