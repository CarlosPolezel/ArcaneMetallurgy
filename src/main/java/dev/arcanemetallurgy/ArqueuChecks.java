package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import com.mojang.authlib.GameProfile;
import static dev.arcanemetallurgy.FactoryChecks.check;
import static dev.arcanemetallurgy.Arqueu.*;
import static dev.arcanemetallurgy.Arcane.item;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class ArqueuChecks {
    static ServerPlayer player(GameTestHelper h){
        var p=FakePlayerFactory.get(h.getLevel(),new GameProfile(java.util.UUID.randomUUID(),"[AM-test]"));
        p.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        return p;
    }
    static void equip(ServerPlayer p,Power power){
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item(power+"_relic")));
        check(Relics.exchange(p,1)==1,"equip "+power);
    }
    @GameTest(template="empty") public static void reserves(GameTestHelper h){
        var p=player(h);
        var other=player(h);
        check(meter(p).amount()==100 && !use(p,Power.gold),"defaults");
        for(var power:new Power[]{Power.gold,Power.silver}){
            equip(p,power);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item(power+"_activated"),11));
            if(power==Power.silver){
                check(!use(p,power),"not dark");
                p.addTag("am_dark");
            }
            for(int i=0;i<10;i++){
                state(p).remove("until_"+power);
                check(use(p,power) && !use(p,power),"dose "+i);
            }
            state(p).remove("until_"+power);
            check(!use(p,power) && p.getMainHandItem().getCount()==1,"limit");
            for(int i=0;i<55;i++)regenerate(p);
            if(power==Power.gold)check(meter(p).amount()==150 && meter(other).amount()==100,"capacity");
            else check(meter(p).maximum()==100 && p.hasEffect(MobEffects.DAMAGE_BOOST),"silver");
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void kinetic(GameTestHelper h){
        var p=player(h);
        var pos=h.absolutePos(new BlockPos(1,1,1)).above(12);
        p.setPos(pos.getX(),pos.getY(),pos.getZ());
        equip(p,Power.iron);
        var a=new Arrow(h.getLevel(),p);
        a.setDeltaMovement(1,0,0);
        h.getLevel().addFreshEntity(a);
        state(p).putInt("Points",14);
        check(!use(p,Power.iron) && a.getDeltaMovement().x==1,"low");
        regenerate(p);
        check(use(p,Power.iron) && meter(p).amount()==0 && a.getDeltaMovement().x==1.5,"velocity");
        state(p).putInt("Points",100);
        state(p).remove("until_iron");
        check(!use(p,Power.iron) && meter(p).amount()==100,"repeat");
        a.discard();
        h.succeed();
    }
    @GameTest(template="empty") public static void surfaces(GameTestHelper h){
        var p=player(h);
        var l=h.getLevel();
        var floor=h.absolutePos(new BlockPos(1,1,1)).above(12);
        var target=floor.south(3);
        p.setPos(floor.getX()+.5,floor.getY()+1,floor.getZ()+.5);
        p.setOnGround(true);
        p.setYRot(0);
        p.setXRot(28);
        equip(p,Power.tin);
        l.setBlock(target,Blocks.WATER.defaultBlockState(),2);
        check(use(p,Power.tin) && l.getBlockState(target).is(Blocks.FROSTED_ICE) && meter(p).amount()==80,"ice");
        l.setBlock(target,Blocks.STONE.defaultBlockState(),2);
        equip(p,Power.mercury);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item("mercury_activated")));
        check(!use(p,Power.mercury) && meter(p).amount()==80,"unprepared");
        l.setBlock(floor,Blocks.IRON_BLOCK.defaultBlockState(),2);
        // Forge FakePlayerNetHandler ignores teleport. Verify that failed travel is free.
        check(!use(p,Power.mercury) && p.getMainHandItem().getCount()==1
            && meter(p).amount()==80 && !p.hasEffect(MobEffects.DAMAGE_RESISTANCE),"failed travel");
        l.setBlock(target,Blocks.AIR.defaultBlockState(),2);
        l.setBlock(floor,Blocks.AIR.defaultBlockState(),2);
        h.succeed();
    }
}
