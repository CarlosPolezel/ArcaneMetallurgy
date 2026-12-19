package dev.arcanemetallurgy;
import com.google.gson.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
import static dev.arcanemetallurgy.Arcane.*;

public record Industrial(ResourceLocation id,Tier tier,String metal,Item first,Item second,
    Item product,Item ingot,Integer priority,Rules rules,String json) implements Recipe<Container> {

    public record Rules(int ticks,int energy,int count,int fluid,int primary,int secondary){
        void validate(Tier t){
            boolean mix=t==Tier.MIXER;
            if(ticks<1 || ticks>72000 || energy<1 || energy>1000000 ||
                count<1 || count>(mix?t.tank:5) || fluid>t.tank ||
                (t==Tier.CRUSHER?fluid!=0:fluid<1) || primary<1 || primary>64 ||
                secondary<1 || secondary>64 || (!mix && (primary!=1 || secondary!=1)))
                throw new IllegalArgumentException("Invalid industrial parameters "+this);
            for(int s=0;s<=8;s++){
                var c=Tier.calculate(ticks,energy,s,0);
                if((16L*c.unit()+c.duration()-1)/c.duration()>t.rate)
                    throw new IllegalArgumentException("Peak FE exceeds "+t+" rate");
            }
        }
        public static Rules base(Tier t){return new Rules(t.ticks,t.energy,t.yield,t.fluid,1,1);}
    }
    public boolean matches(Container c,Level l){return false;}
    public boolean isSpecial(){return true;}
    public boolean canCraftInDimensions(int x,int y){return false;}
    public ItemStack assemble(Container c,RegistryAccess r){return getResultItem(r);}
    public ItemStack getResultItem(RegistryAccess r){return tier==Tier.MIXER?new ItemStack(BUCKET.get()):new ItemStack(product,rules.count);}
    public ResourceLocation getId(){return id;}
    public RecipeType<?> getType(){return tier==Tier.MIXER?MIXING.get():REFINING.get();}
    public RecipeSerializer<?> getSerializer(){return tier==Tier.MIXER?MIX_CODEC.get():REF_CODEC.get();}

    public record Codec(boolean mix) implements RecipeSerializer<Industrial>{
        static int number(JsonObject j,String key,int fallback){
            if(!j.has(key)) return fallback;
            var v=j.getAsJsonPrimitive(key);
            if(!v.isNumber() || !v.getAsString().matches("-?[0-9]+")) throw new JsonSyntaxException(key);
            return Integer.parseInt(v.getAsString());
        }
        static Item lookup(String key){
            var id=ResourceLocation.tryParse(key);
            Item i=id==null?null:ForgeRegistries.ITEMS.getValue(id);
            if(i==null || i==Items.AIR) throw new JsonSyntaxException("Unknown item "+key);
            return i;
        }
        public Industrial fromJson(ResourceLocation id,JsonObject j){
            Tier t=Tier.valueOf(j.get("tier").getAsString().toUpperCase(Locale.ROOT));
            if(mix!=(t==Tier.MIXER)) throw new JsonSyntaxException("tier");
            var in=j.getAsJsonObject("input");
            var out=j.getAsJsonObject("result");
            String metal="";
            Item a=Items.AIR,b=Items.AIR,dust=Items.AIR,ingot=Items.AIR;
            int secondCount=1;
            if(mix){
                a=lookup(in.get("item").getAsString());
                var aux=j.getAsJsonObject("second");
                b=lookup(aux.get("item").getAsString());
                secondCount=number(aux,"count",1);
                if(a==b || !out.get("fluid").getAsString().equals(ID+":solution")) throw new JsonSyntaxException("mix");
            }else{
                String tag=in.get("tag").getAsString();
                if(!tag.matches("forge:raw_materials/[a-z0-9_]+")) throw new JsonSyntaxException("raw material tag");
                metal=tag.substring(tag.indexOf('/')+1);
                dust=lookup(out.get("item").getAsString());
                if(dust.getDefaultInstance().getMaxStackSize()!=64) throw new JsonSyntaxException("dust stack");
                if(j.has("ingot")) ingot=lookup(j.get("ingot").getAsString());
                if(j.has("priority") && ingot==Items.AIR) throw new JsonSyntaxException("profile needs ingot");
            }
            int fluid=t.fluid;
            if(j.has("fluid")){
                var f=j.getAsJsonObject("fluid");
                String expected=t==Tier.SEPARATOR || mix?"minecraft:water":ID+":solution";
                if(t==Tier.CRUSHER || !expected.equals(f.get("id").getAsString())) throw new JsonSyntaxException("fluid");
                fluid=number(f,"amount",fluid);
            }
            int uses=t==Tier.EXTRACTOR?1:0;
            if(number(j,"catalyst_uses",uses)!=uses) throw new JsonSyntaxException("catalyst_uses");
            var rules=new Rules(number(j,"ticks",t.ticks),number(j,"energy",t.energy),
                number(out,mix?"amount":"count",t.yield),fluid,number(in,"count",1),secondCount);
            rules.validate(t);
            if(j.toString().length()>16384) throw new JsonSyntaxException("oversized recipe");
            return new Industrial(id,t,metal,a,b,dust,ingot,j.has("priority")?number(j,"priority",0):null,rules,j.toString());
        }
        public Industrial fromNetwork(ResourceLocation id,FriendlyByteBuf buf){
            return fromJson(id,JsonParser.parseString(buf.readUtf(16384)).getAsJsonObject());
        }
        public void toNetwork(FriendlyByteBuf buf,Industrial r){buf.writeUtf(r.json,16384);}
    }
}
