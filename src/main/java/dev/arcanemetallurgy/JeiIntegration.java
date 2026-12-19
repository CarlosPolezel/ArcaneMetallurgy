package dev.arcanemetallurgy;
import mezz.jei.api.*;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.Fluids;
import java.util.*;
import static dev.arcanemetallurgy.Arcane.*;

@JeiPlugin
public class JeiIntegration implements IModPlugin {
    public ResourceLocation getPluginUid(){return id("jei");}
    record Display(Industrial recipe,Industrial.Rules rules,List<ItemStack> inputs){}
    final List<Category> categories=new ArrayList<>();

    public void registerCategories(IRecipeCategoryRegistration reg){
        categories.clear();
        for(Tier t:Tier.values()){
            Category c=new Category(t,reg.getJeiHelpers().getGuiHelper());
            categories.add(c);
            reg.addRecipeCategories(c);
        }
    }
    public void registerRecipeCatalysts(IRecipeCatalystRegistration reg){
        for(var c:categories) reg.addRecipeCatalyst(c.block,c.type);
    }
    public void registerRecipes(IRecipeRegistration reg){
        var level=Minecraft.getInstance().level;
        if(level==null) return;
        Index index=Index.get(level);
        for(var c:categories){
            var rows=new ArrayList<Display>();
            index.effective.forEach((r,rules)->{
                if(r.tier()!=c.tier) return;
                var stacks=new ArrayList<ItemStack>();
                index.byInput.forEach((key,recipe)->{
                    if(recipe==r) stacks.add(new ItemStack(key.item(),rules.primary()));
                });
                rows.add(new Display(r,rules,stacks));
            });
            reg.addRecipes(c.type,rows);
            Index.LOG.info("AM_JEI {} {}",c.tier,rows.size());
        }
    }
    static class Category implements IRecipeCategory<Display>{
        final Tier tier;
        final RecipeType<Display> type;
        final Item block;
        final IDrawable icon,background;
        Category(Tier t,IGuiHelper helper){
            tier=t;
            String key=t.name().toLowerCase(Locale.ROOT);
            type=RecipeType.create(ID,key,Display.class);
            block=item(key);
            icon=helper.createDrawableItemStack(new ItemStack(block));
            background=helper.createBlankDrawable(158,65);
        }
        public RecipeType<Display> getRecipeType(){return type;}
        public Component getTitle(){return block.getDescription();}
        public IDrawable getIcon(){return icon;}
        public IDrawable getBackground(){return background;}
        public void setRecipe(IRecipeLayoutBuilder b,Display d,IFocusGroup focus){
            b.addSlot(RecipeIngredientRole.INPUT,2,2).addItemStacks(d.inputs);
            if(tier==Tier.MIXER) b.addSlot(RecipeIngredientRole.INPUT,24,2)
                .addItemStack(new ItemStack(d.recipe.second(),d.rules.secondary()));
            if(tier==Tier.EXTRACTOR) b.addSlot(RecipeIngredientRole.CATALYST,24,2).addItemStack(new ItemStack(item("catalyst")));
            if(d.rules.fluid()>0) b.addSlot(RecipeIngredientRole.INPUT,48,2)
                .addFluidStack(tier==Tier.MIXER || tier==Tier.SEPARATOR?Fluids.WATER:SOLUTION.get(),d.rules.fluid());
            var out=b.addSlot(RecipeIngredientRole.OUTPUT,134,2);
            if(tier==Tier.MIXER) out.addFluidStack(SOLUTION.get(),d.rules.count());
            else out.addItemStack(new ItemStack(d.recipe.product(),d.rules.count()));
        }
        public void draw(Display d,IRecipeSlotsView slots,GuiGraphics g,double x,double y){
            var font=Minecraft.getInstance().font;
            var r=d.rules;
            g.drawString(font,"→",92,6,0x404040,false);
            g.drawString(font,r.ticks()+" t   "+r.energy()+" FE   "+r.fluid()+" mB",1,24,0x404040,false);
            var fast=Tier.calculate(r.ticks(),r.energy(),8,8);
            g.drawString(font,"8/8  "+fast.duration()+" t   "+fast.unit()+" FE",1,37,0x404040,false);
            g.drawString(font,"I–IV  ×2 / ×4 / ×8 / ×16"+(tier==Tier.EXTRACTOR?"   -1":""),
                1,50,0x404040,false);
        }
    }
}
