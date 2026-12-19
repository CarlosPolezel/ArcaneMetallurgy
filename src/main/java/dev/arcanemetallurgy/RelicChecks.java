package dev.arcanemetallurgy;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.FactoryChecks.check;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class RelicChecks {
    @GameTest(template="empty") public static void exchange(GameTestHelper h){
        var p=IntegrityChecks.miner(h);
        var hand=InteractionHand.MAIN_HAND;
        p.getInventory().clearContent();
        var slots=Relics.equipment(p);
        for(int i=1;i<=3;i++)slots.remove("slot"+i);
        p.setItemInHand(hand,new ItemStack(Items.STONE));
        check(Relics.exchange(p,1)==0,"stone");
        p.setItemInHand(hand,new ItemStack(Arcane.item("gold_relic"),2));
        check(Relics.exchange(p,1)==0,"stack");
        p.getMainHandItem().shrink(1);
        check(Relics.exchange(p,0)==0 && Relics.exchange(p,4)==0,"bounds");
        check(Relics.exchange(p,1)==1 && Relics.has(p,"gold"),"gold");
        p.setItemInHand(hand,new ItemStack(Arcane.item("iron_relic")));
        check(Relics.exchange(p,1)==1 && Relics.has(p,"iron") && !Relics.has(p,"gold")
            && p.getMainHandItem().is(Arcane.item("gold_relic")),"swap");
        p.setItemInHand(hand,ItemStack.EMPTY);
        check(Relics.exchange(p,1)==1 && p.getMainHandItem().is(Arcane.item("iron_relic")),"return");
        p.getInventory().clearContent();
        h.succeed();
    }
}
