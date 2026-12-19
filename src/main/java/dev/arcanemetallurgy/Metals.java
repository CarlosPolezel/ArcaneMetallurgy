package dev.arcanemetallurgy;

import com.google.gson.*;
import java.io.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Arcane.ID)
public final class Metals {
    static final List<String> fields=List.of("metal","astro","divindade","quimica","simbolismo",
        "nachtritter","sustentacao","cor","pureza","elemento");
    static JsonObject read(MinecraftServer server,String key) throws IOException{
        try(var reader=server.getResourceManager().openAsReader(Arcane.id("metals/"+key+".json"))){
            var obj=JsonParser.parseReader(reader).getAsJsonObject();
            for(String field:fields){
                var value=obj.get(field);
                if(value==null || !(value.isJsonNull() || value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()))
                    throw new IOException(key+"/"+field);
            }
            return obj;
        }
    }
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        var root=Commands.literal("metal").executes(c->{
            c.getSource().sendSuccess(()->Component.literal(String.join(", ",Arcane.METALS)),false);
            return 1;
        });
        for(String key:Arcane.METALS) root.then(Commands.literal(key).executes(c->{
            var source=c.getSource();
            try{
                var data=read(source.getServer(),key);
                for(String field:fields){
                    var v=data.get(field);
                    if(!v.isJsonNull() && !v.getAsString().isBlank())
                        source.sendSuccess(()->Component.literal(field+" · "+v.getAsString().strip()),false);
                }
                return 1;
            }catch(IOException|RuntimeException bad){
                source.sendFailure(Component.literal("metals/"+key+".json"));
                return 0;
            }
        }));
        event.getDispatcher().register(root);
    }
}
