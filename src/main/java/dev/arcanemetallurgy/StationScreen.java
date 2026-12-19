package dev.arcanemetallurgy;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

final class StationScreen extends AbstractContainerScreen<StationMenu>{
    private Button craft;
    private final int accent;
    StationScreen(StationMenu m,Inventory inv,Component title){
        super(m,inv,title);
        imageWidth=192;imageHeight=195;
        accent=new int[]{0xff6be4d8,0xffcea3ff,0xffffcb79}[m.stage];
    }
    private static Component tr(String key){return Component.translatable("am.bench."+key);}
    protected void init(){
        super.init();
        craft=addRenderableWidget(Button.builder(tr("make"),b->{
            if(menu.fits(menu.preview()) && menu.getCarried().isEmpty())
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+13,topPos+87,166,19).build());
    }
    protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+193,y+196,accent);
        g.fillGradient(x,y,x+192,y+195,0xff27344a,0xff101725);
        g.fill(x+5,y+5,x+187,y+21,0xff151d2d);
        g.fill(x+5,y+5,x+8,y+21,accent);
        g.fill(x+7,y+36,x+185,y+69,0xff121c2d);
        for(var s:menu.slots)if(s.isActive()){
            int u=x+s.x,v=y+s.y,b=s.index<3?3:1;
            int edge=s.index==2?0xff75d7a9:s.index<2?accent:0xff46566c;
            g.fill(u-b,v-b,u+16+b,v+16+b,edge);
            g.fillGradient(u,v,u+16,v+16,0xff101724,0xff23334a);
        }
        int from=menu.stage==2?88:48;
        g.fill(x+from,y+51,x+105,y+53,accent);
        for(int i=0;i<5;i++)g.fill(x+100+i,y+47+i,x+101+i,y+57-i,accent);
        g.fill(x+111,y+42,x+131,y+62,0xff3a4656);
        var out=menu.preview();
        if(!out.isEmpty())g.renderItem(out,x+113,y+44);
    }
    protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,title,12,9,accent,false);
        g.drawString(font,(menu.stage+1)+"/3",162,9,0xffebddbc,false);
        g.drawCenteredString(font,tr("input"+menu.stage),30,25,0xffe6f1ff);
        if(menu.stage==2){
            g.drawCenteredString(font,tr("extra"),73,25,0xffe6f1ff);
            g.drawString(font,"+",48,48,accent,false);
        }
        g.drawCenteredString(font,tr("preview"),121,25,0xffc6d5e3);
        g.drawCenteredString(font,tr("out"),162,25,0xff95ebc3);
        g.drawString(font,"›",139,48,0xff95ebc3,false);
        var out=menu.preview();
        var hint=menu.getSlot(0).getItem().isEmpty()?tr("hint"+menu.stage):
            out.isEmpty()?tr(menu.upgrading()?"add":"remove"):
            !menu.fits(out)?tr("full"):out.getHoverName();
        g.drawCenteredString(font,font.plainSubstrByWidth(hint.getString(),182),96,74,0xffffdf9d);
    }
    public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);
        craft.active=menu.fits(menu.preview()) && menu.getCarried().isEmpty();
        craft.setMessage(tr(menu.upgrading()?"upgrade":"make"));
        super.render(g,mx,my,partial);
        renderTooltip(g,mx,my);
        if(isHovering(111,42,20,20,mx,my) && !menu.preview().isEmpty())
            g.renderTooltip(font,menu.preview(),mx,my);
        if(menu.stage==2 && isHovering(61,41,22,22,mx,my) && !menu.getSlot(1).hasItem())
            g.renderTooltip(font,tr("cost"),mx,my);
    }
}
