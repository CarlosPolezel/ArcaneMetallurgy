package dev.arcanemetallurgy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;

final class CurioBridge {
    static IItemHandlerModifiable slots(ServerPlayer player){
        return CuriosApi.getCuriosInventory(player).resolve()
            .flatMap(i->i.getStacksHandler("arcane_relic"))
            .map(h->h.getStacks()).filter(h->h.getSlots()==3).orElse(null);
    }
}
