package dev.arcanemetallurgy;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Arcane.ID)
public final class Artifact {
    static final int[] purity={1,11,4,9,3,10,5,12,8,7,2,6};
    static int read(ItemStack s,String key,int max){
        return s.hasTag()?Math.max(0,Math.min(max,s.getTag().getInt(key))):0;
    }
    static int quality(ItemStack s){return read(s,"am_quality",3);}
    static int form(ItemStack s){return read(s,"am_form",4);}
    static ItemStack preview(ItemStack original,ItemStack cost){
        var relic=original.copy();
        var metal=Equipment.metal(relic);
        if(metal.isEmpty() || cost.isEmpty())return ItemStack.EMPTY;
        int type=cost.is(Items.GOLD_NUGGET)?1:cost.is(Items.STRING)?2:cost.is(Items.COPPER_INGOT)?3:
            cost.is(Items.IRON_SWORD) && !cost.isDamaged() && !cost.isEnchanted() && !cost.hasCustomHoverName()?4:0;
        if(type>0 && type!=form(relic)){
            relic.getOrCreateTag().putInt("am_form",type);
        }else if(cost.is(Arcane.item(metal+"_activated")) && quality(relic)<3){
            relic.getOrCreateTag().putInt("am_quality",quality(relic)+1);
        }else return ItemStack.EMPTY;
        return relic;
    }
    static InteractionResult shape(ServerPlayer p,ItemStack relic){
        if(Equipment.metal(relic).isEmpty())return InteractionResult.PASS;
        var cost=p.getOffhandItem();
        var result=preview(relic,cost);
        if(result.isEmpty()){
            p.displayClientMessage(Component.translatable("am.forge"),true);
            return InteractionResult.CONSUME;
        }
        relic.setTag(result.getTag());
        if(!p.isCreative())cost.shrink(1);
        p.displayClientMessage(Component.translatable("am.form"+form(relic)).append("  "+quality(relic)+"/3"),true);
        return InteractionResult.CONSUME;
    }
    static int discount(ServerPlayer p,String key){
        int best=0;
        Set<String> metals=new HashSet<>();
        for(int i=1;i<=3;i++){
            var s=Relics.slot(p,i);
            String m=Equipment.metal(s);
            if(m.isEmpty())continue;
            metals.add(m);
            if(m.equals(key))best=Math.max(best,quality(s)*5);
        }
        return best+(metals.size()==3?5:0);
    }
    static boolean shaped(ServerPlayer p,String key,int type){
        for(int i=1;i<=3;i++){
            var s=Relics.slot(p,i);
            if(form(s)==type && key.equals(Equipment.metal(s)))return true;
        }
        return false;
    }
    @SubscribeEvent public static void attributes(ItemAttributeModifierEvent e){
        if(e.getSlotType()!=EquipmentSlot.MAINHAND || form(e.getItemStack())!=4 || Equipment.metal(e.getItemStack()).isEmpty())return;
        e.addModifier(Attributes.ATTACK_DAMAGE,new AttributeModifier(UUID.fromString("5b87a937-0e77-413c-92fb-ab969d07ea2e"),
            "Arcane blade",4+quality(e.getItemStack()),AttributeModifier.Operation.ADDITION));
        e.addModifier(Attributes.ATTACK_SPEED,new AttributeModifier(UUID.fromString("85339844-f21a-4ac2-89ba-58a773a20f52"),
            "Arcane tempo",-2.4,AttributeModifier.Operation.ADDITION));
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        String m=Equipment.metal(e.getItemStack());
        if(m.isEmpty())return;
        var s=e.getItemStack();
        var list=e.getToolTip();
        list.add(Component.translatable("am.form"+form(s)).withStyle(net.minecraft.ChatFormatting.AQUA));
        list.add(Component.translatable("am.rank",purity[Arrays.asList(Arcane.METALS).indexOf(m)],quality(s)));
        list.add(Component.translatable("am.power."+RelicKeys.power(m)));
        list.add(Component.translatable("am.forge").withStyle(net.minecraft.ChatFormatting.GRAY));
        for(int i=1;i<=4;i++){
            var ingredient=switch(i){
                case 1 -> Items.GOLD_NUGGET;
                case 2 -> Items.STRING;
                case 3 -> Items.COPPER_INGOT;
                default -> Items.IRON_SWORD;
            };
            list.add(ingredient.getDescription().copy().append(" → ").append(Component.translatable("am.form"+i))
                .withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
        }
        list.add(Arcane.item(m+"_activated").getDescription().copy().append(" → +1 / 3").withStyle(net.minecraft.ChatFormatting.GOLD));
    }
}
