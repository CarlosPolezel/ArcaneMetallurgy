package dev.arcanemetallurgy;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.phys.*;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.Arcane.*;
import static dev.arcanemetallurgy.FactoryChecks.*;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class MetalChecks {
    @GameTest(template="empty") public static void records(GameTestHelper h) throws Exception{
        Set<String> names=new HashSet<>(),ranks=new HashSet<>();
        for(String key:METALS){
            var obj=Metals.read(h.getLevel().getServer(),key);
            check(names.add(obj.get("metal").getAsString()) && ranks.add(obj.get("pureza").getAsString()),key);
        }
        check(names.size()==12,"metals");
        for(String station:STATIONS)check(h.getLevel().getRecipeManager().byKey(id(station)).isPresent(),station);
        h.succeed();
    }
    static ItemStack use(GameTestHelper h,int stage,ItemStack input,boolean valid){
        var pos=new BlockPos(1,1,1);
        h.setBlock(pos,machines.get(5+stage).get());
        var target=h.absolutePos(pos);
        var player=IntegrityChecks.miner(h);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND,input);
        var hit=new BlockHitResult(Vec3.atCenterOf(target),Direction.UP,target,false);
        var action=h.getLevel().getBlockState(target).use(h.getLevel(),player,InteractionHand.MAIN_HAND,hit);
        check(action.consumesAction()==valid,"interaction "+stage);
        var inventory=player.getInventory();
        ItemStack out=ItemStack.EMPTY;
        for(int i=0;i<inventory.getContainerSize();i++){
            var s=inventory.getItem(i);
            if(s.isEmpty())continue;
            check(out.isEmpty() && s.getCount()==1,"station balance");
            out=s.copy();
        }
        check(!out.isEmpty() && (valid?input.isEmpty():ItemStack.matches(input,out)),"consumption");
        inventory.clearContent();
        return out;
    }
    @GameTest(template="empty") public static void gate(GameTestHelper h){
        use(h,0,new ItemStack(item("iron_dust")),false);
        use(h,1,new ItemStack(Items.IRON_INGOT),false);
        use(h,2,new ItemStack(item("iron_purified")),false);
        for(String key:METALS)finish(h,key,new ItemStack(item(key+"_purified")));
        h.succeed();
    }
    static void finish(GameTestHelper h,String key,ItemStack pure){
        check(pure.is(item(key+"_purified")),key);
        var active=use(h,1,pure,true);
        check(active.is(item(key+"_activated")),key);
        check(use(h,2,active,true).is(item(key+"_relic")),key);
    }
    @GameTest(template="empty",timeoutTicks=280) public static void alchemy(GameTestHelper h){smelt(h,0);}
    @GameTest(template="empty",timeoutTicks=280) public static void alchemyB(GameTestHelper h){smelt(h,3);}
    @GameTest(template="empty",timeoutTicks=280) public static void alchemyC(GameTestHelper h){smelt(h,6);}
    @GameTest(template="empty",timeoutTicks=280) public static void alchemyD(GameTestHelper h){smelt(h,9);}
    static void smelt(GameTestHelper h,int offset){
        String[] keys=Arrays.copyOfRange(METALS,offset,offset+3);
        var ovens=new FurnaceBlockEntity[3];
        for(int i=0;i<3;i++){
            var pos=new BlockPos(i,1,0);
            h.setBlock(pos,Blocks.FURNACE);
            ovens[i]=(FurnaceBlockEntity)h.getBlockEntity(pos);
            ovens[i].setItem(0,new ItemStack(item(keys[i]+"_dust")));
            ovens[i].setItem(1,new ItemStack(Items.COAL));
        }
        h.runAfterDelay(220,()->{
            for(int i=0;i<3;i++){
                check(ovens[i].getItem(0).isEmpty() && ovens[i].getItem(2).getCount()==1,"smelt");
                finish(h,keys[i],use(h,0,ovens[i].removeItem(2,1),true));
            }
            h.succeed();
        });
    }
}
