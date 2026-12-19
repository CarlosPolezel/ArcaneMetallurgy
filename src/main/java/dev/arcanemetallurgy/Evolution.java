package dev.arcanemetallurgy;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class Evolution extends ShapedRecipe {
    Evolution(ShapedRecipe r){
        super(r.getId(),r.getGroup(),r.category(),r.getWidth(),r.getHeight(),r.getIngredients(),r.getResultItem(RegistryAccess.EMPTY));
    }
    private int stored(CraftingContainer c){
        for(int i=0;i<c.getContainerSize();i++){
            var stack=c.getItem(i);
            if(stack.getItem() instanceof BlockItem b && b.getBlock() instanceof MachineBlock block){
                var tag=stack.getTagElement("BlockEntityTag");
                if(tag==null) return 0;
                var state=tag.getCompound("Machine");
                if(state.getInt("Version")!=1 || state.contains("Plan") ||
                    !state.getCompound("Items").getList("Items",10).isEmpty() ||
                    state.getCompound("Input").getInt("Amount")!=0 ||
                    state.getCompound("Output").getInt("Amount")!=0) return -1;
                int fe=state.getInt("FE");
                var product=getResultItem(RegistryAccess.EMPTY).getItem();
                if(block.tier==null || !(product instanceof BlockItem out)
                    || !(out.getBlock() instanceof MachineBlock next) || next.tier==null) return -1;
                return fe>=0 && fe<=Math.min(block.tier.buffer,next.tier.buffer)?fe:-1;
            }
        }
        return -1;
    }
    @Override public boolean matches(CraftingContainer c,Level l){return super.matches(c,l)&&stored(c)>=0;}
    @Override public ItemStack assemble(CraftingContainer c,RegistryAccess registry){
        int fe=stored(c);
        if(fe<0) return ItemStack.EMPTY;
        var result=super.assemble(c,registry);
        if(fe>0){
            var state=new net.minecraft.nbt.CompoundTag();
            state.putInt("Version",1); state.putInt("FE",fe);
            result.getOrCreateTagElement("BlockEntityTag").put("Machine",state);
        }
        return result;
    }
    @Override public RecipeSerializer<?> getSerializer(){return Arcane.EVOLUTION.get();}
    public static class Serializer implements RecipeSerializer<Evolution>{
        public Evolution fromJson(ResourceLocation id,JsonObject json){return new Evolution(RecipeSerializer.SHAPED_RECIPE.fromJson(id,json));}
        public Evolution fromNetwork(ResourceLocation id,FriendlyByteBuf buf){return new Evolution(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id,buf));}
        public void toNetwork(FriendlyByteBuf buf,Evolution recipe){RecipeSerializer.SHAPED_RECIPE.toNetwork(buf,recipe);}
    }
}
