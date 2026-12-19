package dev.arcanemetallurgy;
import com.google.gson.*;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import java.util.*;
import static dev.arcanemetallurgy.Arcane.*;
import static dev.arcanemetallurgy.FactoryChecks.*;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class DataChecks {
    static Industrial recipe(GameTestHelper h,String path){
        return (Industrial)h.getLevel().getRecipeManager().byKey(id(path)).orElseThrow();
    }
    static Industrial edit(Industrial base,String name,String json){
        return new Industrial.Codec(base.tier()==Tier.MIXER).fromJson(id(name),JsonParser.parseString(json).getAsJsonObject());
    }
    @GameTest(template="empty")
    public static void codecs(GameTestHelper h){
        for(String path:List.of("refining/crusher/iron","mixing/solution")){
            var r=recipe(h,path);
            var codec=new Industrial.Codec(r.tier()==Tier.MIXER);
            var buf=new FriendlyByteBuf(Unpooled.buffer());
            try{
                codec.toNetwork(buf,r);
                check(codec.fromNetwork(r.id(),buf).equals(r) && !buf.isReadable(),"network");
            }finally{buf.release();}
            for(String bad:List.of("0","-2","1.5","99999999")){
                boolean rejected=false;
                try{edit(r,"bad","{\"ticks\":"+bad+","+r.json().substring(1));}
                catch(RuntimeException expected){rejected=true;}
                check(rejected,"bad ticks "+bad);
            }
        }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void collisions(GameTestHelper h){
        var a=recipe(h,"refining/crusher/iron");
        var b=edit(a,"duplicate",a.json());
        var raw=new ItemStack(Items.RAW_IRON);
        var level=h.getLevel();
        check(new Index(level,List.of(a,b)).find(Tier.CRUSHER,raw)==null,"ambiguity");
        var lo=edit(a,"lo","{\"priority\":1,"+a.json().substring(1));
        var hi=edit(a,"hi","{\"priority\":9,"+a.json().substring(1));
        check(new Index(level,List.of(lo,hi)).find(Tier.CRUSHER,raw)==hi,"priority");
        var bad=edit(a,"missing",a.json().replace("iron_ingot","gold_ingot"));
        check(new Index(level,List.of(bad)).find(Tier.CRUSHER,raw)==null,"no smelt");
        var rules=Settings.merge(Tier.CRUSHER,a.rules(),List.of(50,950,3,-1));
        check(rules.ticks()==50 && rules.energy()==950 && rules.count()==3,"override");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void recipeReload(GameTestHelper h){
        var m=place(h,Tier.CRUSHER);
        var manager=h.getLevel().getRecipeManager();
        var old=List.copyOf(manager.getRecipes());
        var r=recipe(h,"refining/crusher/iron");
        var changed=JsonParser.parseString(r.json()).getAsJsonObject();
        changed.addProperty("ticks",10);
        changed.addProperty("energy",300);
        changed.getAsJsonObject("result").addProperty("count",3);
        var next=edit(r,r.id().getPath(),changed.toString());
        m.fe=1100;
        m.slots.insertItem(0,new ItemStack(Items.RAW_IRON,2),false);
        m.tick();
        var nbt=m.saveWithoutMetadata();
        try{
            var all=new ArrayList<net.minecraft.world.item.crafting.Recipe<?>>(old);
            all.remove(r);all.add(next);
            manager.replaceRecipes(all);
            Index.clear();
            m.load(nbt);
            for(int i=1;i<40;i++)m.tick();
            check(m.fe==300 && m.at(6).getCount()==2,"old batch");
            for(int i=0;i<10;i++)m.tick();
            check(m.fe==0 && m.at(6).getCount()==5,"new batch");
            nbt.getCompound("Machine").getCompound("Plan").remove("Rules");
            m.load(nbt);
            check(!m.invalid && m.cost().duration()==40,"legacy");
        }finally{manager.replaceRecipes(old);Index.clear();}
        h.succeed();
    }
}
