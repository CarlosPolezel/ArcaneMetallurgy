package dev.arcanemetallurgy;

import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import static dev.arcanemetallurgy.Arcane.*;

@Mod.EventBusSubscriber(modid=Arcane.ID)
public final class Arqueu {
    enum Power {
        gold(0,1200), silver(0,1200), iron(15,100), tin(20,160), mercury(30,300);
        final int cost,delay;
        Power(int cost,int delay){this.cost=cost;this.delay=delay;}
    }
    record Meter(UUID owner,int amount,int maximum){}
    static final SimpleChannel channel=NetworkRegistry.newSimpleChannel(id("arqueu"),()->"2","2"::equals,"2"::equals);
    static void init(){
        RelicKeys.init();
        channel.messageBuilder(Meter.class,0,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((m,b)->{b.writeUUID(m.owner());b.writeVarInt(m.amount());b.writeVarInt(m.maximum());})
            .decoder(b->new Meter(b.readUUID(),b.readVarInt(),b.readVarInt()))
            .consumerMainThread((m,ctx)->{ArqueuHud.accept(m);ctx.get().setPacketHandled(true);}).add();
    }
    static CompoundTag state(ServerPlayer p){
        var data=Relics.equipment(p);
        if(!data.contains("Arqueu",10)){
            var initial=new CompoundTag();
            initial.putInt("Points",100);
            data.put("Arqueu",initial);
        }
        return data.getCompound("Arqueu");
    }
    static boolean dark(ServerPlayer p){return p.getTags().contains("am_dark");}
    @SubscribeEvent public static void clonePlayer(net.minecraftforge.event.entity.player.PlayerEvent.Clone event){
        if(event.getOriginal().getTags().contains("am_dark"))event.getEntity().addTag("am_dark");
    }
    static Meter meter(ServerPlayer p){
        var n=state(p);
        int max=!dark(p) && n.getInt("gold")>=10?150:100;
        return new Meter(p.getUUID(),Math.max(0,Math.min(max,n.getInt("Points"))),max);
    }
    static void sync(ServerPlayer p){
        RelicKeys.sync(p);
        if(!(p instanceof net.minecraftforge.common.util.FakePlayer))
            channel.send(PacketDistributor.PLAYER.with(()->p),meter(p));
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || !p.isAlive())return;
        if(p.tickCount==1)sync(p);
        if(p.tickCount%20!=0)return;
        regenerate(p);
        sync(p);
    }
    static void regenerate(ServerPlayer p){
        var m=meter(p);
        state(p).putInt("Points",Math.min(m.maximum(),m.amount()+1));
        if(dark(p) && state(p).getInt("silver")>=10)
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,45,0,true,false));
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){
        var cmd=Commands.literal("arqueu").executes(c->{
            var p=c.getSource().getPlayerOrException();
            var m=meter(p);
            p.sendSystemMessage(Component.literal("Arqueu "+m.amount()+"/"+m.maximum()));
            for(var power:Power.values()){
                var n=state(p);
                long ticks=Math.max(0,n.getLong("until_"+power)-p.level().getGameTime());
                p.sendSystemMessage(Component.literal(power+" · "+Math.max(0,power.cost-(Artifact.shaped(p,power.name(),1)?2:0))+" · "+((ticks+19)/20)+" s"+
                    (power.cost==0?" · "+n.getInt(power.name())+"/10":"")));
            }
            return 1;
        });
        for(var power:Power.values())cmd.then(Commands.literal(power.name()).executes(c->{
            var p=c.getSource().getPlayerOrException();
            if(!use(p,power)){
                c.getSource().sendFailure(Component.translatable("am.power_failed"));
                return 0;
            }
            p.sendSystemMessage(Component.literal("Arqueu · "+power+" · "+meter(p).amount()));
            return 1;
        }));
        e.getDispatcher().register(cmd);
    }
    static boolean use(ServerPlayer p,Power power){
        if(!p.isAlive() || p.isSpectator() || !Relics.has(p,power.name()) || p.containerMenu!=p.inventoryMenu)return false;
        var n=state(p);
        long now=p.level().getGameTime();
        String cooldown="until_"+power;
        int amount=meter(p).amount();
        int cost=Math.max(0,power.cost-(Artifact.shaped(p,power.name(),1)?2:0));
        if(now<n.getLong(cooldown) || amount<cost)return false;
        boolean ok=switch(power){
            case gold,silver -> dose(p,power);
            case iron -> excite(p);
            case tin -> freeze(p);
            case mercury -> travel(p);
        };
        if(!ok)return false;
        int bonus=Artifact.discount(p,power.name())+(Artifact.shaped(p,power.name(),2)?5:0);
        n.putLong(cooldown,now+power.delay*(100-bonus)/100);
        n.putInt("Points",amount-cost);
        if(Artifact.shaped(p,power.name(),3))p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,40,0,false,false));
        sync(p);
        return true;
    }
    static boolean dose(ServerPlayer p,Power power){
        var n=state(p);
        int count=n.getInt(power.name());
        if(dark(p)!=(power==Power.silver) || count>=10 || !p.getMainHandItem().is(item(power+"_activated")))return false;
        p.getMainHandItem().shrink(1);
        n.putInt(power.name(),count+1);
        return true;
    }
    static boolean excite(ServerPlayer p){
        var arrows=p.level().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(32),
            a->a.getOwner()==p && a.getDeltaMovement().lengthSqr()>0.01 && !a.getPersistentData().getBoolean("am_excited")
                && p.hasLineOfSight(a));
        var arrow=arrows.stream().min(Comparator.comparingDouble(a->p.distanceToSqr(a))).orElse(null);
        if(arrow==null)return false;
        arrow.getPersistentData().putBoolean("am_excited",true);
        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(1.5));
        arrow.hurtMarked=true;
        return true;
    }
    static boolean freeze(ServerPlayer p){
        var l=p.serverLevel();
        var hit=p.pick(6,1,true);
        if(!(hit instanceof BlockHitResult b) || hit.getType()!=HitResult.Type.BLOCK)return false;
        var pos=b.getBlockPos();
        var water=l.getBlockState(pos);
        if(!water.is(Blocks.WATER) || !water.getFluidState().isSource() || !l.isEmptyBlock(pos.above())
            || !p.mayBuild() || !l.mayInteract(p,pos) || !l.getWorldBorder().isWithinBounds(pos))return false;
        var ice=Blocks.FROSTED_ICE.defaultBlockState();
        if(!l.isUnobstructed(ice,pos,net.minecraft.world.phys.shapes.CollisionContext.empty()))return false;
        var snapshot=BlockSnapshot.create(l.dimension(),l,pos);
        if(!l.setBlock(pos,ice,2))return false;
        if(ForgeEventFactory.onBlockPlace(p,snapshot,Direction.UP)){
            snapshot.restore(true,true);
            return false;
        }
        l.updateNeighborsAt(pos,Blocks.FROSTED_ICE);
        l.scheduleTick(pos,Blocks.FROSTED_ICE,60);
        return true;
    }
    static boolean travel(ServerPlayer p){
        var l=p.serverLevel();
        var origin=p.blockPosition().below();
        if(!p.onGround() || p.isPassenger() || p.isVehicle() || !p.getMainHandItem().is(item("mercury_activated"))
            || !l.getBlockState(origin).is(Blocks.IRON_BLOCK) || !l.mayInteract(p,origin))return false;
        var hit=p.pick(24,1,false);
        if(!(hit instanceof BlockHitResult b) || hit.getType()!=HitResult.Type.BLOCK || b.getDirection()!=Direction.UP)return false;
        var floor=b.getBlockPos();
        var dest=floor.above();
        if(origin.equals(floor) || !l.hasChunkAt(dest) || !l.mayInteract(p,dest) || !l.mayInteract(p,floor)
            || !l.getWorldBorder().isWithinBounds(dest) || l.isOutsideBuildHeight(dest.above())
            || !l.getBlockState(floor).isFaceSturdy(l,floor,Direction.UP)
            || !l.isEmptyBlock(dest) || !l.isEmptyBlock(dest.above()))return false;
        var v=Vec3.atBottomCenterOf(dest);
        if(!l.noCollision(p,p.getBoundingBox().move(v.subtract(p.position()))))return false;
        p.teleportTo(v.x,v.y,v.z);
        if(!p.blockPosition().equals(dest))return false;
        p.getMainHandItem().shrink(1);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,20,4,false,false));
        p.fallDistance=0;
        return true;
    }
}
