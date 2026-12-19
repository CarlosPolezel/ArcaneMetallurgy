package dev.arcanemetallurgy;
import java.util.*;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import static dev.arcanemetallurgy.Industrial.Rules;

final class Settings {
    static final ForgeConfigSpec SPEC;
    static final Map<Tier,List<ForgeConfigSpec.IntValue>> fields=new EnumMap<>(Tier.class);
    static volatile Map<Tier,List<Integer>> active=Map.of();
    static {
        var b=new ForgeConfigSpec.Builder();
        for(Tier t:Tier.values()){
            b.comment("-1 inherits from datapack. Energy is FE per operation.").push(t.name().toLowerCase(Locale.ROOT));
            fields.put(t,List.of(b.defineInRange("ticks",-1,-1,72000),b.defineInRange("energy",-1,-1,1000000),
                b.defineInRange("output",-1,-1,t==Tier.MIXER?t.tank:5),b.defineInRange("fluid",-1,-1,t.tank)));
            b.pop();
        }
        SPEC=b.build();
    }
    static void init(IEventBus bus){
        bus.addListener(Settings::refresh);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER,SPEC);
    }
    static int choose(int v,int base){return v==-1?base:v;}
    static Rules merge(Tier t,Rules r,List<Integer> f){
        if(f==null) return r;
        var adjusted=new Rules(choose(f.get(0),r.ticks()),choose(f.get(1),r.energy()),choose(f.get(2),r.count()),
            choose(f.get(3),r.fluid()),r.primary(),r.secondary());
        adjusted.validate(t);
        return adjusted;
    }
    static void refresh(ModConfigEvent event){
        if(event.getConfig().getSpec()!=SPEC) return;
        if(event instanceof ModConfigEvent.Unloading){active=Map.of();Index.clear();return;}
        var next=new EnumMap<Tier,List<Integer>>(Tier.class);
        for(var entry:fields.entrySet()){
            var t=entry.getKey();
            var f=entry.getValue().stream().map(ForgeConfigSpec.IntValue::get).toList();
            try{merge(t,Rules.base(t),f);}
            catch(IllegalArgumentException ex){Index.LOG.error("Rejected overrides {} {}: {}",t,f,ex.getMessage());return;}
            next.put(t,f);
        }
        active=Map.copyOf(next);
        Index.clear();
    }
}
