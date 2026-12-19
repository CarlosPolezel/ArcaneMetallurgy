package dev.arcanemetallurgy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

public final class RelicMenu extends AbstractContainerMenu {
    private final Player owner;
    private final SimpleContainer rack=new SimpleContainer(3);
    static void open(ServerPlayer p){
        if(!ready(p) || !Equipment.valid(p))return;
        p.openMenu(new SimpleMenuProvider((id,inv,player)->new RelicMenu(id,inv),
            Component.translatable("am.relics")));
    }
    static boolean ready(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && p.containerMenu==p.inventoryMenu && p.inventoryMenu.getCarried().isEmpty();
    }
    RelicMenu(int id,Inventory inv){
        super(Arcane.RACK.get(),id);
        owner=inv.player;
        if(owner instanceof ServerPlayer p){
            for(int i=0;i<3;i++)rack.setItem(i,Equipment.read(p,i));
            rack.addListener(c->{for(int i=0;i<3;i++)Equipment.write(p,i,c.getItem(i));});
        }
        for(int i=0;i<3;i++)addSlot(new Slot(rack,i,26+60*i,39){
            public boolean mayPlace(ItemStack s){return !Equipment.metal(s).isEmpty();}
            public int getMaxStackSize(){return 1;}
        });
        for(int r=0;r<3;r++)for(int col=0;col<9;col++)
            addSlot(new Slot(inv,9+r*9+col,14+col*18,99+r*18));
        for(int i=0;i<9;i++)addSlot(new Slot(inv,i,14+i*18,157));
    }
    public boolean stillValid(Player p){return p==owner && p.isAlive() && !p.isSpectator();}
    @Override public void removed(Player p){
        super.removed(p);
        if(p instanceof ServerPlayer sp && sp.isAlive())RelicKeys.sync(sp);
    }
    public ItemStack quickMoveStack(Player p,int n){
        if(!stillValid(p) || n<0 || n>=slots.size())return ItemStack.EMPTY;
        var slot=getSlot(n);
        var source=slot.getItem();
        if(source.isEmpty())return ItemStack.EMPTY;
        var copy=source.copy();
        if(n<3?!moveItemStackTo(source,3,39,true):!moveItemStackTo(source,0,3,false))return ItemStack.EMPTY;
        if(source.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,source);
        return copy;
    }
}
