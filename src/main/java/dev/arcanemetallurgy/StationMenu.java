package dev.arcanemetallurgy;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import static dev.arcanemetallurgy.Arcane.*;

public final class StationMenu extends AbstractContainerMenu {
    final Machine station;
    final int stage;
    private final Player owner;
    private final SimpleContainer bench=new SimpleContainer(3);
    StationMenu(int id,Inventory inv,FriendlyByteBuf buf){
        this(id,inv,null,buf.readVarInt());
    }
    StationMenu(int id,Inventory inv,Machine m){
        this(id,inv,m,java.util.Arrays.asList(STATIONS).indexOf(((MachineBlock)m.getBlockState().getBlock()).name));
    }
    private StationMenu(int id,Inventory inv,Machine m,int step){
        super(STATION_MENU.get(),id);
        station=m;owner=inv.player;
        stage=step;
        if(stage<0 || stage>=STATIONS.length)throw new IllegalArgumentException("station");
        for(int i=0;i<3;i++){
            final int k=i;
            addSlot(new Slot(bench,i,i==0?22:i==1?64:154,44){
                public boolean isActive(){return k!=1 || stage==2;}
                public boolean mayPlace(ItemStack s){
                    if(k==2)return false;
                    if(k==0)return !convert(stage,s).isEmpty() || stage==2 && !Equipment.metal(s).isEmpty();
                    if(stage!=2)return false;
                    if(s.is(Items.GOLD_NUGGET)||s.is(Items.STRING)||s.is(Items.COPPER_INGOT)||s.is(Items.IRON_SWORD))return true;
                    for(var metal:METALS)if(s.is(item(metal+"_activated")))return true;
                    return false;
                }
            });
        }
        for(int i=0;i<36;i++)addSlot(new Slot(inv,i<27?i+9:i-27,15+18*(i%9),i<27?114+18*(i/9):172));
    }
    static ItemStack convert(int stage,ItemStack s){
        if(s.isEmpty())return ItemStack.EMPTY;
        ItemStack out=ItemStack.EMPTY;
        for(var metal:METALS){
            boolean match=switch(stage){
                case 0->s.is(ItemTags.create(new ResourceLocation("forge","ingots/"+metal)));
                case 1->s.is(item(metal+"_purified"));
                case 2->s.is(item(metal+"_activated"));
                default->false;
            };
            if(match){
                if(!out.isEmpty())return ItemStack.EMPTY;
                out=new ItemStack(item(metal+switch(stage){case 0->"_purified";case 1->"_activated";default->"_relic";}));
            }
        }
        return out;
    }
    boolean upgrading(){return stage==2 && !Equipment.metal(bench.getItem(0)).isEmpty();}
    ItemStack preview(){
        if(upgrading())return Artifact.preview(bench.getItem(0),bench.getItem(1));
        return bench.getItem(1).isEmpty()?convert(stage,bench.getItem(0)):ItemStack.EMPTY;
    }
    boolean fits(ItemStack result){
        var out=bench.getItem(2);
        return !result.isEmpty() && (out.isEmpty() || ItemStack.isSameItemSameTags(out,result)
            && out.getCount()+result.getCount()<=out.getMaxStackSize());
    }
    @Override public boolean stillValid(Player p){
        if(station==null)return p==owner && p.level().isClientSide;
        var level=station.getLevel();
        var pos=station.getBlockPos();
        return p==owner && p.isAlive() && !p.isSpectator() && level!=null && p.level()==level
            && !station.isRemoved() && level.hasChunkAt(pos) && level.getBlockEntity(pos)==station
            && p.distanceToSqr(pos.getCenter())<=64 && level.mayInteract(p,pos);
    }
    @Override public boolean clickMenuButton(Player p,int code){
        if(code!=0 || p.level().isClientSide || p.containerMenu!=this || !stillValid(p) || !getCarried().isEmpty())return false;
        var out=preview();
        if(!fits(out))return false;
        if(upgrading())bench.removeItem(1,1);
        bench.removeItem(0,1);
        out.grow(bench.getItem(2).getCount());
        bench.setItem(2,out);
        broadcastChanges();
        return true;
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!stillValid(p) || index<0 || index>=slots.size())return ItemStack.EMPTY;
        var slot=getSlot(index);
        if(!slot.hasItem() || !slot.isActive())return ItemStack.EMPTY;
        var source=slot.getItem();
        var old=source.copy();
        int dest=upgrading()?1:0;
        if(index<3?!moveItemStackTo(source,3,39,true):!moveItemStackTo(source,dest,dest+1,false))return ItemStack.EMPTY;
        if(source.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,source);
        return old;
    }
    @Override public void removed(Player p){
        super.removed(p);
        if(!p.level().isClientSide)clearContainer(p,bench);
    }
}
