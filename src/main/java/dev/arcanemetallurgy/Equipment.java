package dev.arcanemetallurgy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.*;

final class Equipment {
    static String metal(ItemStack s){
        if(!s.isEmpty() && s.getCount()==1)
            for(String m:Arcane.METALS)if(s.is(Arcane.item(m+"_relic")))return m;
        return "";
    }
    static IItemHandlerModifiable curios(ServerPlayer p){
        if(!ModList.get().isLoaded("curios"))return null;
        var handler=CurioBridge.slots(p);
        if(handler==null)return null;
        var n=Relics.equipment(p);
        for(int i=0;i<3;i++){
            String key="slot"+(i+1);
            if(!n.contains(key) || !handler.getStackInSlot(i).isEmpty())continue;
            var s=ItemStack.of(n.getCompound(key));
            if(metal(s).isEmpty())continue;
            handler.setStackInSlot(i,s);
            if(ItemStack.matches(s,handler.getStackInSlot(i)))n.remove(key);
        }
        return handler;
    }
    static ItemStack read(ServerPlayer p,int i){
        var h=curios(p);
        return h==null?ItemStack.of(Relics.equipment(p).getCompound("slot"+(i+1))):h.getStackInSlot(i).copy();
    }
    static void write(ServerPlayer p,int i,ItemStack s){
        var h=curios(p);
        if(h!=null){h.setStackInSlot(i,s.copy());return;}
        String k="slot"+(i+1);
        if(s.isEmpty())Relics.equipment(p).remove(k);
        else Relics.equipment(p).put(k,s.save(new CompoundTag()));
    }
    static boolean valid(ServerPlayer p){
        var h=curios(p);
        for(int i=0;i<3;i++){
            String key="slot"+(i+1);
            var s=read(p,i);
            if(h==null && Relics.equipment(p).contains(key) && s.isEmpty())return false;
            if(!s.isEmpty() && metal(s).isEmpty())return false;
        }
        return true;
    }
}
