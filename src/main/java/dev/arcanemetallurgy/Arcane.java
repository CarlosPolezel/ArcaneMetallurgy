package dev.arcanemetallurgy;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(Arcane.ID)
public class Arcane {
    public static final String ID="arcanemetallurgy";
    static final String[] METALS="gold mercury copper titanium silver iron tin lead aluminum bismuth platinum tungsten".split(" ");
    static final String[] STATIONS={"purifier","activation","altar"};
    static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,ID);
    static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,ID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,ID);
    static final DeferredRegister<Fluid> FLUIDS=DeferredRegister.create(ForgeRegistries.FLUIDS,ID);
    static final DeferredRegister<FluidType> TYPES=DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES,ID);
    static final DeferredRegister<RecipeSerializer<?>> RECIPES=DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS,ID);
    static final DeferredRegister<RecipeType<?>> RECIPE_TYPES=DeferredRegister.create(Registries.RECIPE_TYPE,ID);
    static final RegistryObject<RecipeType<Industrial>> REFINING=RECIPE_TYPES.register("refining",()->RecipeType.simple(id("refining")));
    static final RegistryObject<RecipeType<Industrial>> MIXING=RECIPE_TYPES.register("mixing",()->RecipeType.simple(id("mixing")));
    static final RegistryObject<RecipeSerializer<Industrial>> REF_CODEC=RECIPES.register("refining",()->new Industrial.Codec(false));
    static final RegistryObject<RecipeSerializer<Industrial>> MIX_CODEC=RECIPES.register("mixing",()->new Industrial.Codec(true));
    static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,ID);
    static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ID);
    static final Map<String,RegistryObject<Item>> catalog=new LinkedHashMap<>();
    static final List<RegistryObject<MachineBlock>> machines=new ArrayList<>();
    static final RegistryObject<FluidType> TYPE=TYPES.register("solution",()->new FluidType(FluidType.Properties.create()){
        @Override public void initializeClient(java.util.function.Consumer<IClientFluidTypeExtensions> consumer){
            consumer.accept(new IClientFluidTypeExtensions(){
                public ResourceLocation getStillTexture(){return id("block/solution_still");}
                public ResourceLocation getFlowingTexture(){return id("block/solution_flow");}
            });
        }
    });
    static final RegistryObject<ForgeFlowingFluid.Source> SOLUTION=FLUIDS.register("solution",()->new ForgeFlowingFluid.Source(properties()));
    static final RegistryObject<ForgeFlowingFluid.Flowing> FLOW=FLUIDS.register("flowing_solution",()->new ForgeFlowingFluid.Flowing(properties()));
    static final RegistryObject<Item> BUCKET=ITEMS.register("solution_bucket",()->new BucketItem(SOLUTION,new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)){
        @Override public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level l,net.minecraft.world.entity.player.Player p,net.minecraft.world.InteractionHand h){
            return net.minecraft.world.InteractionResultHolder.pass(p.getItemInHand(h));
        }
    });
    static ForgeFlowingFluid.Properties properties(){return new ForgeFlowingFluid.Properties(TYPE,SOLUTION,FLOW).bucket(BUCKET);}
    static final RegistryObject<BlockEntityType<Machine>> ENTITY=ENTITIES.register("machine",()->
        BlockEntityType.Builder.of(Machine::new,machines.stream().map(RegistryObject::get).toArray(MachineBlock[]::new)).build(null));
    static final RegistryObject<RecipeSerializer<Evolution>> EVOLUTION=RECIPES.register("evolution",Evolution.Serializer::new);
    static final RegistryObject<MenuType<StationMenu>> STATION_MENU=MENUS.register("station",()->IForgeMenuType.create(StationMenu::new));
    static final RegistryObject<MenuType<RelicMenu>> RACK=MENUS.register("relics",()->IForgeMenuType.create((id,inv,buf)->new RelicMenu(id,inv)));
    static final RegistryObject<MenuType<Panel>> MENU=MENUS.register("panel",()->IForgeMenuType.create(Panel::new));
    static ResourceLocation id(String x){return new ResourceLocation(ID,x);}
    static Item item(String x){return catalog.get(x).get();}
    static void component(String x){
        catalog.put(x,ITEMS.register(x,()->new Item(x.equals("catalyst")?new Item.Properties().durability(256).setNoRepair():
            new Item.Properties().stacksTo(x.endsWith("_relic")?1:64))));
    }
    static void block(String x,Tier tier){
        var b=BLOCKS.register(x,()->new MachineBlock(tier,x));
        machines.add(b);
        catalog.put(x,ITEMS.register(x,()->new BlockItem(b.get(),new Item.Properties().stacksTo(1))));
    }
    static void ore(String name,boolean deep){
        var block=BLOCKS.register(name,()->new net.minecraft.world.level.block.Block(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(deep?
                net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE:net.minecraft.world.level.block.Blocks.IRON_ORE)
                .requiresCorrectToolForDrops()));
        catalog.put(name,ITEMS.register(name,()->new BlockItem(block.get(),new Item.Properties())));
    }
    public Arcane(){
        Arqueu.init();
        for(Tier t:Tier.values()) block(t.name().toLowerCase(Locale.ROOT),t);
        for(String x:STATIONS) block(x,null);
        for(String x:"frame motor basic advanced elite coil catalyst speed efficiency parallel1 parallel2 parallel3 parallel4".split(" ")) component(x);
        for(String m:METALS){
            for(String k:new String[]{"dust","purified","activated","relic"}) component(m+"_"+k);
            if(!Set.of("gold","iron","copper").contains(m)){
                component(m+"_ingot");
                component("raw_"+m);
                ore(m+"_ore",false);
                ore("deepslate_"+m+"_ore",true);
            }
        }
        catalog.put("solution_bucket",BUCKET);
        TABS.register("main",()->CreativeModeTab.builder().title(net.minecraft.network.chat.Component.literal("Arcane Metallurgy"))
            .icon(()->new ItemStack(item("extractor"))).displayItems((params,out)->catalog.values().forEach(v->out.accept(v.get()))).build());
        var bus=FMLJavaModLoadingContext.get().getModEventBus();
        RECIPE_TYPES.register(bus);
        Settings.init(bus);
        for(var registry:List.of(ITEMS,BLOCKS,ENTITIES,FLUIDS,TYPES,RECIPES,MENUS,TABS)) registry.register(bus);
    }
}
