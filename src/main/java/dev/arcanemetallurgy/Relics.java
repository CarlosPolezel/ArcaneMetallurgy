package dev.arcanemetallurgy;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Arcane.ID)
public class Relics {
    @SubscribeEvent public static void register(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("relic")
            .executes(c->show(c.getSource().getPlayerOrException()))
            .then(Commands.argument("slot",IntegerArgumentType.integer(1,3))
                .executes(c->exchange(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"slot")))));
    }
    static CompoundTag equipment(ServerPlayer player){
        CompoundTag data=player.getPersistentData();
        if(!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        var persisted=data.getCompound(Player.PERSISTED_NBT_TAG);
        if(!persisted.contains(Arcane.ID)) persisted.put(Arcane.ID,new CompoundTag());
        return persisted.getCompound(Arcane.ID);
    }
    static ItemStack slot(ServerPlayer p,int index){
        if(index<1 || index>3)return ItemStack.EMPTY;
        return Equipment.read(p,index-1);
    }
    static boolean has(ServerPlayer p,String metal){
        for(int i=1;i<=3;i++)if(slot(p,i).is(Arcane.item(metal+"_relic")))return true;
        return false;
    }
    static int show(ServerPlayer p){
        for(int i=1;i<=3;i++){
            var stack=slot(p,i);
            p.sendSystemMessage(Component.translatable("am.slot").append(" "+i+" · ")
                .append(stack.isEmpty()?Component.translatable("am.empty"):stack.getHoverName()));
        }
        return 1;
    }
    static int exchange(ServerPlayer p,int index){
        if(index<1 || index>3 || p.isSpectator() || !p.isAlive() || p.containerMenu!=p.inventoryMenu
            || !p.containerMenu.getCarried().isEmpty()) return 0;
        var held=p.getMainHandItem();
        boolean valid=held.isEmpty();
        for(String m:Arcane.METALS) if(held.is(Arcane.item(m+"_relic")) && held.getCount()==1) valid=true;
        if(!valid) return 0;
        if(!Equipment.valid(p))return 0;
        var old=slot(p,index);
        Equipment.write(p,index-1,held);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,old);
        RelicKeys.sync(p);
        return show(p);
    }
}
