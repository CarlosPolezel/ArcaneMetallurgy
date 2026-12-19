package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.fluids.FluidStack;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static dev.arcanemetallurgy.Arcane.*;
import static dev.arcanemetallurgy.FactoryChecks.*;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class IntegrityChecks {
    static FakePlayer miner(GameTestHelper h){
        var p=FakePlayerFactory.getMinecraft(h.getLevel());
        p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        return p;
    }
    static ItemStack collect(GameTestHelper h,BlockPos pos,Item expected){
        var drops=h.getLevel().getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1));
        check(h.getLevel().isEmptyBlock(pos) && h.getLevel().getBlockEntity(pos)==null,"block still present");
        check(drops.size()==1,"drops "+drops.size());
        var drop=drops.get(0);
        var stack=drop.getItem().copy();
        drop.discard();
        check(stack.getCount()==1 && stack.is(expected),"unexpected loot "+stack);
        return stack;
    }
    static ItemStack mine(GameTestHelper h,Machine m){
        var p=miner(h);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIAMOND_PICKAXE));
        check(p.gameMode.destroyBlock(m.getBlockPos()),"mining");
        check(m.isRemoved(),"stale entity");
        return collect(h,m.getBlockPos(),m.getBlockState().getBlock().asItem());
    }
    static Machine put(GameTestHelper h,BlockPos pos,ItemStack stack){
        var p=miner(h);
        p.setItemInHand(InteractionHand.MAIN_HAND,stack);
        var hit=new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos,false);
        var context=new BlockPlaceContext(p,InteractionHand.MAIN_HAND,stack,hit);
        check(((BlockItem)stack.getItem()).place(context).consumesAction() && stack.isEmpty(),"placement");
        return (Machine)h.getLevel().getBlockEntity(pos);
    }
    @GameTest(template="empty") public static void mining(GameTestHelper h){
        var m=place(h,Tier.EXTRACTOR);
        var pos=m.getBlockPos();
        m.fe=2500;
        m.slots.insertItem(0,new ItemStack(Items.RAW_GOLD),false);
        m.slots.insertItem(2,new ItemStack(item("catalyst")),false);
        m.input.fill(new FluidStack(SOLUTION.get(),500),EXECUTE);
        for(int i=0;i<4;i++)m.tick();
        var n=put(h,pos,mine(h,m));
        check(n.elapsed==4 && n.fe==1500 && n.locked(0) && !n.invalid,"mined batch");
        for(int i=0;i<12;i++)n.tick();
        check(n.at(0).isEmpty() && n.fe==0 && n.at(6).is(item("gold_dust")) && n.at(6).getCount()==5
            && n.input.getFluidAmount()==250 && n.at(2).getDamageValue()==1,"mined balance");
        h.succeed();
    }
    @GameTest(template="empty") public static void explosion(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(1,1,1)).above(20);
        check(level.isEmptyBlock(pos),"explosion area");
        level.setBlock(pos,machines.get(0).get().defaultBlockState(),2);
        var m=(Machine)level.getBlockEntity(pos);
        m.fe=800;
        m.slots.insertItem(0,new ItemStack(Items.RAW_IRON),false);
        m.tick();
        level.explode(null,pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5,4f,Level.ExplosionInteraction.TNT);
        var loot=collect(h,pos,item("crusher"));
        var n=put(h,pos,loot);
        check(n.fe==780 && n.elapsed==1 && n.at(0).getCount()==1,"explosion snapshot");
        for(int i=0;i<45;i++)n.tick();
        check(n.at(0).isEmpty() && n.fe==0 && n.at(6).getCount()==2,"explosion balance");
        level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
        h.succeed();
    }
    @GameTest(template="empty") public static void upgrades(GameTestHelper h){
        var p=miner(h);
        var m=place(h,Tier.CRUSHER);
        m.fe=37500;
        for(String name:new String[]{"separator","refiner","extractor"}){
            var recipe=(Evolution)h.getLevel().getRecipeManager().byKey(id(name)).orElseThrow();
            var menu=new CraftingMenu(1,p.getInventory());
            var grid=(CraftingContainer)menu.getSlot(1).container;
            var block=mine(h,m);
            for(int i=0;i<9;i++)grid.setItem(i,i==4?block:recipe.getIngredients().get(i).getItems()[0].copy());
            check(recipe.matches(grid,h.getLevel()),"upgrade "+name);
            var result=recipe.assemble(grid,h.getLevel().registryAccess());
            check(result.is(item(name)) && result.getCount()==1,"result "+name);
            menu.getSlot(0).onTake(p,result);
            check(grid.isEmpty(),"ingredients "+name);
            m=put(h,m.getBlockPos(),result);
            check(m.fe==37500 && m.plan==null && m.input.isEmpty() && m.output.isEmpty(),"FE "+name);
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void sparseSnapshot(GameTestHelper h){
        var m=place(h,Tier.CRUSHER);
        m.slots.insertItem(0,new ItemStack(Items.RAW_IRON),false);
        m.fe=800;
        m.tick();
        var root=new net.minecraft.nbt.CompoundTag();
        var state=new net.minecraft.nbt.CompoundTag();
        state.putInt("Version",1);
        state.putInt("FE",37500);
        root.put("Machine",state);
        m.load(root);
        m.tick();
        check(m.at(0).isEmpty() && m.plan==null && m.fe==37500 && !state.contains("Items"),"residual input");
        h.succeed();
    }
    static void equip(Machine m){
        m.slots.insertItem(3,new ItemStack(item("speed"),8),false);
        m.slots.insertItem(4,new ItemStack(item("efficiency"),8),false);
        m.slots.insertItem(5,new ItemStack(item("parallel4")),false);
    }
    @GameTest(template="empty") public static void volume(GameTestHelper h){
        var mix=place(h,Tier.MIXER);
        var pos=new BlockPos(2,1,1);
        h.setBlock(pos,machines.get(Tier.EXTRACTOR.ordinal()).get());
        var ext=(Machine)h.getBlockEntity(pos);
        equip(mix);
        equip(ext);
        for(int raw:new int[]{64,4096,8192}){
            int energy=0,dust=0,volume=0,ticks=0;
            ext.slots.setStackInSlot(2,ItemStack.EMPTY);
            for(int i=0;i<raw;i+=64){
                mix.fe=120000;
                mix.slots.insertItem(0,new ItemStack(Items.REDSTONE,16),false);
                mix.slots.insertItem(1,new ItemStack(Items.QUARTZ,16),false);
                mix.input.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER,16000),EXECUTE);
                for(int t=0;t<8;t++)mix.tick();
                check(mix.input.isEmpty() && mix.at(0).isEmpty() && mix.at(1).isEmpty() && mix.fe==113888,"mixture");
                var fluid=mix.output.drain(16000,EXECUTE);
                volume+=ext.input.fill(fluid,EXECUTE);
                check(fluid.getAmount()==16000 && mix.output.isEmpty(),"transfer");
                ext.fe=100000;
                if(i%256==0){
                    check(ext.at(2).isEmpty(),"catalyst life");
                    ext.slots.insertItem(2,new ItemStack(item("catalyst")),false);
                }
                ext.slots.insertItem(0,new ItemStack(Items.RAW_GOLD,64),false);
                for(int t=0;t<8;t++){
                    ext.tick();
                    ticks++;
                    for(int s=6;s<10;s++){
                        var out=ext.slots.extractItem(s,64,false);
                        check(out.isEmpty() || out.is(item("gold_dust")),"dust");
                        dust+=out.getCount();
                    }
                }
                check(ext.at(0).isEmpty() && ext.input.isEmpty() && ext.fe==38944 && ext.plan==null,"extract");
                energy+=120000-mix.fe+100000-ext.fe;
            }
            check(dust==raw*5 && volume==raw*250 && energy==raw/64*67168 && ticks==raw/8,"bulk");
            System.out.println("AM_VOLUME raw="+raw+" dust="+dust+" mB="+volume+" FE="+energy+" ticksPerMachine="+ticks);
        }
        h.succeed();
    }
}
