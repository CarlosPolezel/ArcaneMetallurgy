package dev.arcanemetallurgy;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid=Arcane.ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public class Client {
    @SubscribeEvent public static void keys(net.minecraftforge.client.event.RegisterKeyMappingsEvent e){
        for(var mapping:RelicClient.keys)e.register(mapping);
    }
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){
        e.enqueueWork(()->{
            MenuScreens.register(Arcane.STATION_MENU.get(),StationScreen::new);
            MenuScreens.register(Arcane.RACK.get(),RelicClient.RackScreen::new);
            for(String m:Arcane.METALS)net.minecraft.client.renderer.item.ItemProperties.register(
                Arcane.item(m+"_relic"),Arcane.id("form"),(s,l,p,id)->Artifact.form(s));
        });
        e.enqueueWork(()->MenuScreens.register(Arcane.MENU.get(),Screen::new));
    }
    static class Screen extends AbstractContainerScreen<Panel>{
        Screen(Panel panel,Inventory inventory,Component title){
            super(panel,inventory,title);
            imageWidth=206;imageHeight=218;
        }
        int v(int i){return menu.value(i);}
        String tr(String k){return Component.translatable("am."+k).getString();}
        protected void renderBg(GuiGraphics g,float partial,int x,int y){
            int tint=switch(menu.machine.tier){
                case CRUSHER -> 0xfff4bb71;
                case SEPARATOR -> 0xff73c5ff;
                case REFINER -> 0xff71e7bf;
                case EXTRACTOR -> 0xffc49afa;
                case MIXER -> 0xfffb8c83;
            };
            int l=leftPos,t=topPos;
            g.fill(l-1,t-1,l+207,t+219,0xff090e18);
            g.fillGradient(l,t,l+206,t+218,0xff303e52,0xff151c2c);
            g.fill(l+2,t+2,l+204,t+216,0xff111c2a);
            g.fillGradient(l+3,t+2,l+203,t+16,0xff384962,0xff25364a);
            g.fill(l+3,t+2,l+203,t+3,tint);
            g.fill(l+3,t+3,l+5,t+15,tint);
            g.fill(l+8,t+27,l+92,t+29,0xff344055);
            g.fill(l+8,t+27,l+8+(int)(84L*v(0)/menu.machine.tier.buffer),t+29,0xffffbd61);
            g.fillGradient(l+5,t+30,l+201,t+62,0xff233348,0xff1a293b);
            g.fill(l+5,t+69,l+7,t+97,tint);
            g.fill(l+19,t+133,l+187,t+214,0xff1d2c3c);
            for(var s:menu.slots) if(s.isActive()){
                int u=leftPos+s.x,v=topPos+s.y;
                int edge=s.index>=10?0xff465a71:s.index>=6?0xff56bb9e:s.index>=3?0xffa28bd2:tint;
                g.fill(u-1,v-1,u+17,v+17,edge);
                g.fillGradient(u,v,u+16,v+16,0xff0b1420,0xff23334a);
                if(!s.hasItem() && s.index>=2 && s.index<=5){
                    String hint=switch(s.index){case 2->"catalyst";case 3->"speed";case 4->"efficiency";default->"parallel4";};
                    g.renderItem(Arcane.item(hint).getDefaultInstance(),u,v);
                    g.fill(u,v,u+16,v+16,200,0xac101827);
                }
            }
            for(int i=0;i<9;i++){
                int u=leftPos+7+(i<3?64*i:32*(i-3)),w=i<3?62:30,h=topPos+(i<3?99:116);
                boolean hover=x>=u && x<u+w && y>=h && y<h+14;
                int edge=i==2?0xffb2676a:i==1 && v(8)>0?0xff64cbb2:i>2 && v(11+i)==0?0xff36465b:0xff576c84;
                g.fill(u,h,u+w,h+14,hover?tint:edge);
                g.fillGradient(u+1,h+1,u+w-1,h+13,hover?0xff43637c:i==2?0xff573440:0xff2f475d,0xff1b2a3c);
            }
            g.fill(leftPos+8,topPos+64,leftPos+198,topPos+67,0xff384860);
            if(v(4)>0)g.fill(leftPos+8,topPos+64,leftPos+8+190*v(3)/v(4),topPos+67,tint);
        }
        void line(GuiGraphics g,String text,int x,int y){
            int width=font.width(text);
            int limit=(y==89 && x==8 && menu.machine.tier==Tier.EXTRACTOR)?112:199-x;
            if(width>limit){
                g.pose().pushPose();
                g.pose().translate(x,y,0);
                g.pose().scale((float)limit/width,1,1);
                g.drawString(font,text,0,0,0xffe3ecfa,false);
                g.pose().popPose();
            }else g.drawString(font,text,x,y,0xffe3ecfa,false);
        }
        void tank(GuiGraphics g,int x,int y,int amount,String label,int color,int width){
            int capacity=menu.machine.tier.tank;
            line(g,label+" "+amount+" mB",x,y);
            g.fill(x,y+9,x+width,y+11,0xff384860);
            g.fill(x,y+9,x+width*Math.min(amount,capacity)/capacity,y+11,color);
        }
        protected void renderLabels(GuiGraphics g,int x,int y){
            line(g,title.getString(),9,6);
            if(font.width(title.getString())<150 && v(4)>0)line(g,(100L*v(3)/v(4))+"%",171,6);
            Tier tier=menu.machine.tier;
            if(tier==Tier.CRUSHER || tier==Tier.SEPARATOR){
                if(tier==Tier.SEPARATOR){
                    line(g,v(0)+" FE",8,18);
                    line(g,tr("water")+" "+v(1)+" mB",100,18);
                    g.fill(100,27,198,29,0xff384860);
                    g.fill(100,27,100+98*Math.min(v(1),tier.tank)/tier.tank,29,0xff59c6ff);
                } else line(g,v(0)+" / "+tier.buffer+" FE",8,18);
                line(g,tr("raw"),8,32);
                line(g,tr("upgrades"),62,32);
                int batch=Math.max(1,v(6));
                line(g,batch+"→"+(v(20)*batch),29,48);
            } else {
                line(g,v(0)+" FE",8,18);
                boolean mix=tier==Tier.MIXER;
                tank(g,95,18,v(1),tr(mix?"water":"solution"),mix?0xff59c6ff:0xff62dec0,103);
                line(g,tr("upgrades"),62,32);
                if(mix){
                    line(g,tr("mix"),8,32);
                    line(g,tr("out"),128,32);
                    tank(g,122,46,v(2),"",0xff62dec0,76);
                } else {
                    line(g,tr("raw"),8,32);
                    int n=Math.max(1,v(6));
                    if(tier==Tier.REFINER) line(g,n+"→"+(v(20)*n),29,48);
                    else {
                        var catalyst=menu.getSlot(2).getItem();
                        int uses=catalyst.isEmpty()?0:256-catalyst.getDamageValue();
                        line(g,"×"+v(20),28,48);
                        line(g,uses+" "+tr("uses"),123,89);
                    }
                }
            }
            if(tier!=Tier.MIXER) line(g,tr("out"),139,32);
            if(v(4)>0){
                line(g,tr("state"+v(5))+"  "+v(3)+"/"+v(4)+" t   ×"+v(6),9,70);
                line(g,v(11)+" FE/u    "+v(13)+" FE/t    +"+v(12),9,80);
                line(g,tr("spent")+" "+v(10)+" FE",8,89);
            }else{
                line(g,tr("state"+v(5)),9,71);
                line(g,tr("help"+v(5)),9,81);
                if(v(12)>0)line(g,"+"+v(12)+" FE",8,90);
            }
            line(g,"RS "+tr("rs"+v(7)),10,102);
            line(g,"Auto "+tr("auto"+v(8)),74,102);
            line(g,tr("cancel"),138,102);
            for(int i=0;i<6;i++){
                int x0=7+32*i,mask=v(14+i);
                g.drawCenteredString(font,tr("dir"+i),x0+15,119,mask==0?0xffa1aebe:0xffe3ecfa);
                for(int bit=0;bit<6;bit++)if((mask&(1<<bit))!=0){
                    int stripe=switch(bit){case 0->0xffd9b6ff;case 1->0xff71e9b7;case 2->0xffffb656;
                        case 3->0xff69bcff;case 4->0xff7ce8e3;default->0xffff8292;};
                    g.fill(x0+1+bit*5,128,x0+5+bit*5,130,stripe);
                }
            }
        }
        public boolean mouseClicked(double x,double y,int button){
            int u=(int)x-leftPos-7,h=(int)y-topPos;
            if(u>=0 && u<192 && (button==0 && h>=99 && h<113 || (button==0 || button==1) && h>=116 && h<130)){
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId,h<113?u/64:3+u/32+6*button);
                return true;
            }
            return super.mouseClicked(x,y,button);
        }
        public void render(GuiGraphics g,int x,int y,float partial){
            renderBackground(g);
            super.render(g,x,y,partial);
            renderTooltip(g,x,y);
            if(hoveredSlot!=null && hoveredSlot.index>=2 && hoveredSlot.index<=5 && !hoveredSlot.hasItem()){
                String name=new String[]{"catalyst","speed","efficiency","parallel4"}[hoveredSlot.index-2];
                g.renderTooltip(font,Arcane.item(name).getDescription(),x,y);
            }
            int u=x-leftPos-7;
            if(u>=0 && u<192 && y-topPos>=116 && y-topPos<130){
                int side=u/32, mask=v(14+side);
                var lines=new java.util.ArrayList<Component>();
                lines.add(Component.translatable("am.face"+side).append(" · "+mask));
                if(mask==0) lines.add(Component.translatable("am.disabled"));
                for(int bit=0;bit<6;bit++) if((mask&(1<<bit))!=0)
                    lines.add(Component.translatable("am.port"+bit));
                lines.add(Component.translatable("am.cycle"));
                g.renderComponentTooltip(font,lines,x,y);
            }
            if(menu.machine.tier==Tier.MIXER && x-leftPos>=122 && x-leftPos<199 && y-topPos>=44 && y-topPos<=60){
                g.renderTooltip(font,Component.literal(tr("solution")+" "+v(2)+"/64000 mB"),x,y);
            } else if(y-topPos>=17 && y-topPos<=28 && x>=leftPos && x<leftPos+206){
                Tier t=menu.machine.tier;
                g.renderTooltip(font,Component.literal(v(0)+"/"+t.buffer+" FE"+(t.tank==0?"":" • "+v(1)+"/"+t.tank+" mB")),x,y);
            }
        }
    }
}
