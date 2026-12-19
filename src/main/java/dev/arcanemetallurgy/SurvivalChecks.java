package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.Arcane.*;
import static dev.arcanemetallurgy.FactoryChecks.check;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class SurvivalChecks {
    @GameTest(template="empty") public static void ores(GameTestHelper h){
        var level=h.getLevel();
        var pick=new ItemStack(Items.IRON_PICKAXE);
        var silk=pick.copy();
        silk.enchant(Enchantments.SILK_TOUCH,1);
        var fortune=pick.copy();
        fortune.enchant(Enchantments.BLOCK_FORTUNE,3);
        int count=0;
        for(var metal:METALS){
            if(!catalog.containsKey("raw_"+metal))continue;
            count++;
            var raw=item("raw_"+metal);
            for(String prefix:new String[]{"","deepslate_"}){
                var block=((BlockItem)item(prefix+metal+"_ore")).getBlock();
                var state=block.defaultBlockState();
                check(pick.isCorrectToolForDrops(state) && !new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(state),"tool");
                for(var tool:new ItemStack[]{pick,silk,fortune}){
                    var drops=Block.getDrops(state,level,h.absolutePos(new BlockPos(1,1,1)),null,null,tool);
                    check(drops.size()==1 && drops.get(0).is(tool==silk?block.asItem():raw) &&
                        drops.get(0).getCount()>=1 && drops.get(0).getCount()<=(tool==fortune?4:1),"loot "+metal);
                }
                for(var input:new Item[]{raw,block.asItem()}){
                    var c=new SimpleContainer(new ItemStack(input));
                    var smelt=level.getRecipeManager().getRecipeFor(RecipeType.SMELTING,c,level).orElseThrow();
                    var blast=level.getRecipeManager().getRecipeFor(RecipeType.BLASTING,c,level).orElseThrow();
                    for(var recipe:new net.minecraft.world.item.crafting.AbstractCookingRecipe[]{smelt,blast}){
                        var product=recipe.assemble(c,level.registryAccess());
                        check(product.is(item(metal+"_ingot")) && product.getCount()==1,metal);
                    }
                }
            }
            for(Tier tier:Tier.values())if(tier!=Tier.MIXER)
                check(Index.get(level).find(tier,new ItemStack(raw))!=null,"refining "+metal+" "+tier);
        }
        check(count==9,"ores");
        h.succeed();
    }
    @GameTest(template="empty") public static void stations(GameTestHelper h){
        var p=ArqueuChecks.player(h);
        var pos=new BlockPos(1,1,1);
        var at=h.absolutePos(pos);
        p.setPos(at.getX()+1,at.getY(),at.getZ());
        for(String m:METALS){
            var ingot=switch(m){case "iron"->Items.IRON_INGOT;case "gold"->Items.GOLD_INGOT;case "copper"->Items.COPPER_INGOT;default->item(m+"_ingot");};
            ItemStack s=new ItemStack(ingot);
            for(int i=0;i<3;i++){
                h.setBlock(pos,machines.get(5+i).get());
                var menu=new StationMenu(1,p.getInventory(),(Machine)h.getBlockEntity(pos));
                p.containerMenu=menu;
                check(!menu.getSlot(0).mayPlace(new ItemStack(Items.STONE)) && menu.getSlot(0).mayPlace(s),"filter");
                menu.getSlot(0).set(s);
                var result=menu.preview();
                check(!result.isEmpty() && !menu.clickMenuButton(p,5) && menu.clickMenuButton(p,0) &&
                    !menu.clickMenuButton(p,0) && !menu.getSlot(0).hasItem(),"craft "+m);
                s=menu.getSlot(2).remove(1);
                check(ItemStack.matches(result,s),"preview");
                if(i==2){
                    check(s.is(item(m+"_relic")),"relic");
                    menu.getSlot(0).set(s);
                    menu.getSlot(1).set(new ItemStack(Items.STRING));
                    check(menu.clickMenuButton(p,0) && Artifact.form(menu.getSlot(2).getItem())==2,"pendant");
                    menu.getSlot(0).set(new ItemStack(item(m+"_activated")));
                    check(!menu.clickMenuButton(p,0) && menu.getSlot(0).hasItem(),"output blocked");
                    h.setBlock(pos,Blocks.AIR);
                    check(!menu.stillValid(p),"removed");
                    menu.removed(p);
                    check(p.getInventory().countItem(item(m+"_relic"))==1 && p.getInventory().countItem(item(m+"_activated"))==1,"return");
                }
                p.containerMenu=p.inventoryMenu;
            }
        }
        h.succeed();
    }
}
