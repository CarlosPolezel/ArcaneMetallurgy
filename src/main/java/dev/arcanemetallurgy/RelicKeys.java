package dev.arcanemetallurgy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.*;
import net.minecraftforge.common.util.FakePlayer;

final class RelicKeys {
    record Action(int index){}
    record Bar(java.util.UUID id,int[] types,int[] remaining){}
    static int power(String key){
        for(var power:Arqueu.Power.values())if(key.equals(power.name()))return power.ordinal()+1;
        return key.isEmpty()?0:6;
    }
    static void init(){
        Arqueu.channel.messageBuilder(Action.class,1,NetworkDirection.PLAY_TO_SERVER)
            .encoder((a,b)->b.writeByte(a.index())).decoder(b->new Action(b.readByte()))
            .consumerMainThread((a,ctx)->{var p=ctx.get().getSender();if(p!=null)handle(p,a.index());ctx.get().setPacketHandled(true);}).add();
        Arqueu.channel.messageBuilder(Bar.class,2,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((a,b)->{b.writeUUID(a.id());b.writeVarIntArray(a.types());b.writeVarIntArray(a.remaining());})
            .decoder(b->new Bar(b.readUUID(),b.readVarIntArray(3),b.readVarIntArray(3)))
            .consumerMainThread((a,ctx)->{RelicClient.receive(a);ctx.get().setPacketHandled(true);}).add();
    }
    static void handle(ServerPlayer p,int i){
        if(i<0 || i>3 || !RelicMenu.ready(p))return;
        if(!(p instanceof FakePlayer)){
            var data=p.getPersistentData();
            long now=p.level().getGameTime();
            if(data.contains("am_last_action") && data.getLong("am_last_action")==now)return;
            data.putLong("am_last_action",now);
        }
        if(i==0){RelicMenu.open(p);return;}
        int type=power(Equipment.metal(Relics.slot(p,i)));
        if(type==0 || type>5){
            p.displayClientMessage(Component.translatable("am.power."+type),true);
            return;
        }
        var power=Arqueu.Power.values()[type-1];
        if(!Arqueu.use(p,power))p.displayClientMessage(Component.translatable("am.power_failed"),true);
        else p.displayClientMessage(Component.translatable("am.power."+type),true);
    }
    static void sync(ServerPlayer p){
        if(p instanceof FakePlayer)return;
        int[] types=new int[3],remaining=new int[3];
        for(int i=0;i<3;i++){
            var m=Equipment.metal(Relics.slot(p,i+1));
            types[i]=power(m);
            if(types[i]>0 && types[i]<=5)remaining[i]=(int)Math.max(0,Math.min(1200,
                Arqueu.state(p).getLong("until_"+m)-p.level().getGameTime()));
        }
        Arqueu.channel.send(PacketDistributor.PLAYER.with(()->p),new Bar(p.getUUID(),types,remaining));
    }
}
