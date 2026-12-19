package dev.arcanemetallurgy;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
import static dev.arcanemetallurgy.Arcane.*;

@Mod.EventBusSubscriber(modid=Arcane.ID)
public final class Index {
    static final org.slf4j.Logger LOG=LogUtils.getLogger();
    private static final Map<RecipeManager,Index> CACHE=new WeakHashMap<>();
    static synchronized void clear(){CACHE.clear();}
    @SubscribeEvent public static void onTags(TagsUpdatedEvent event){clear();}
    static synchronized Index get(Level level){
        return CACHE.computeIfAbsent(level.getRecipeManager(),rm->{
            var all=new ArrayList<>(rm.getAllRecipesFor(REFINING.get()));
            all.addAll(rm.getAllRecipesFor(MIXING.get()));
            return new Index(level,all);
        });
    }
    record Key(Tier tier,Item item){}
    final Map<Key,Industrial> byInput=new HashMap<>();
    final Map<Industrial,Industrial.Rules> effective=new HashMap<>();
    final Set<Item> auxiliaries=new HashSet<>();
    static boolean raw(Item item){
        if(item instanceof BlockItem) return false;
        return item.getDefaultInstance().getTags().noneMatch(tag->tag.location().getNamespace().equals("forge")
            && tag.location().getPath().matches("(dusts|ingots|nuggets|gems|storage_blocks|ores)(/.*)?"));
    }
    Index(Level level,Collection<Industrial> recipes){
        var groups=new HashMap<Key,List<Industrial>>();
        var smelts=level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING);
        for(var r:recipes){
            if(r.tier()==Tier.MIXER){
                groups.computeIfAbsent(new Key(r.tier(),r.first()),k->new ArrayList<>()).add(r);
                continue;
            }
            if(r.ingot()!=Items.AIR && smelts.stream().noneMatch(s->{
                var result=s.getResultItem(level.registryAccess());
                return result.is(r.ingot()) && result.getCount()==1 && !s.getIngredients().isEmpty() &&
                    s.getIngredients().get(0).test(r.product().getDefaultInstance());
            })){
                LOG.warn("Missing 1:1 smelting {} -> {} for {}",r.product(),r.ingot(),r.id());
                continue;
            }
            var tag=ItemTags.create(new ResourceLocation("forge","raw_materials/"+r.metal()));
            for(var input:ForgeRegistries.ITEMS.tags().getTag(tag)){
                if(input==r.product() || !raw(input)) continue;
                groups.computeIfAbsent(new Key(r.tier(),input),k->new ArrayList<>()).add(r);
            }
        }
        for(var entry:groups.entrySet()){
            var candidates=entry.getValue();
            if(candidates.size()>1){
                if(candidates.stream().anyMatch(r->r.priority()==null) ||
                    candidates.stream().map(Industrial::metal).distinct().count()!=1){
                    LOG.warn("Ambiguous {} disabled: {}",entry.getKey(),candidates.stream().map(Industrial::id).toList());
                    continue;
                }
                candidates.sort(Comparator.comparing(Industrial::priority).reversed().thenComparing(r->r.id().toString()));
            }
            var r=candidates.get(0);
            try{
                var rules=Settings.merge(r.tier(),r.rules(),Settings.active.get(r.tier()));
                effective.put(r,rules);
            }catch(IllegalArgumentException ex){
                LOG.warn("Ignoring incompatible override for {}: {}",r.id(),ex.getMessage());
                effective.put(r,r.rules());
            }
            byInput.put(entry.getKey(),r);
            if(r.tier()==Tier.MIXER) auxiliaries.add(r.second());
        }
    }
    Industrial find(Tier tier,ItemStack stack){return byInput.get(new Key(tier,stack.getItem()));}
}
