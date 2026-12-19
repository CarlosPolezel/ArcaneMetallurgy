package dev.arcanemetallurgy;

import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.FactoryChecks.check;
import static dev.arcanemetallurgy.Arcane.item;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class RackChecks {
    @GameTest(template="empty") public static void rack(GameTestHelper h){
        var p=ArqueuChecks.player(h);
        var inv=p.getInventory();
        var menu=new RelicMenu(1,inv);
        inv.setItem(9,new ItemStack(Items.STONE));
        check(menu.quickMoveStack(p,3).isEmpty(),"stone");
        String[] names={"gold","silver","iron","tin"};
        for(int i=0;i<4;i++){
            inv.setItem(9+i,new ItemStack(item(names[i]+"_relic")));
            check(menu.quickMoveStack(p,3+i).isEmpty()==(i==3),"shift "+i);
        }
        check(Artifact.discount(p,"gold")==5 && Relics.slot(p,1).is(item("gold_relic")),"trio");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item("gold_activated"),2));
        RelicKeys.handle(p,4);
        check(p.getMainHandItem().getCount()==2,"invalid key");
        RelicKeys.handle(p,1);
        RelicKeys.handle(p,1);
        check(p.getMainHandItem().getCount()==1 && Arqueu.state(p).getInt("gold")==1,"cooldown");
        check(!menu.quickMoveStack(p,0).isEmpty() && Relics.slot(p,1).isEmpty() &&
            inv.countItem(item("gold_relic"))==1 && Artifact.discount(p,"iron")==0,"remove");
        h.succeed();
    }
    @GameTest(template="empty") public static void shapes(GameTestHelper h){
        var p=ArqueuChecks.player(h);
        var s=new ItemStack(item("tin_relic"));
        Item[] costs={Items.GOLD_NUGGET,Items.STRING,Items.COPPER_INGOT,Items.IRON_SWORD};
        for(int i=0;i<4;i++){
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(costs[i]));
            Artifact.shape(p,s);
            check(Artifact.form(s)==i+1 && p.getOffhandItem().isEmpty(),"form "+i);
        }
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(item("tin_activated"),4));
        for(int i=0;i<4;i++)Artifact.shape(p,s);
        check(Artifact.quality(s)==3 && p.getOffhandItem().getCount()==1,"cap");
        p.setItemInHand(InteractionHand.MAIN_HAND,s);
        Relics.exchange(p,2);
        check(Artifact.shaped(p,"tin",4) && Artifact.discount(p,"tin")==15,"persist");
        h.succeed();
    }
}
