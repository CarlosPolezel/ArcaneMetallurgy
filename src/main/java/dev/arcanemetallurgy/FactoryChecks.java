package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.Arcane.*;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class FactoryChecks {
    static Machine place(GameTestHelper h,Tier tier){
        BlockPos pos=new BlockPos(1,1,1);
        h.setBlock(pos,machines.get(tier.ordinal()).get());
        return (Machine)h.getBlockEntity(pos);
    }
    static void check(boolean condition,String msg){
        if(!condition) throw new IllegalStateException(msg);
    }
    @GameTest(template="empty") public static void foundation(GameTestHelper h){
        check(catalog.size()==106 && machines.size()==8,"catalog size");
        catalog.forEach((name,entry)->check(entry.isPresent() &&
            id(name).equals(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(entry.get())),name));
        for(var machine:machines){
            var block=machine.get();
            check(ENTITY.get().isValid(block.defaultBlockState()),"block entity");
            check(block.asItem()==item(machine.getId().getPath()),"block item");
        }
        check(SOLUTION.get().getBucket()==BUCKET.get() && FLOW.get().getFluidType()==TYPE.get(),"solution");
        check(MENU.isPresent() && EVOLUTION.isPresent(),"menu and recipe");
        h.succeed();
    }
    @GameTest(template="empty") public static void harvest(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        m.fe=800;
        m.slots.insertItem(0,new ItemStack(Items.RAW_IRON),false);
        m.tick();
        var drops=net.minecraft.world.level.block.Block.getDrops(m.getBlockState(),h.getLevel(),m.getBlockPos(),m);
        check(drops.size()==1 && drops.get(0).is(item("crusher")) && drops.get(0).getCount()==1,"single machine");
        var restored=new Machine(m.getBlockPos(),m.getBlockState());
        restored.load(drops.get(0).getTagElement("BlockEntityTag"));
        check(restored.fe==780 && restored.elapsed==1 && restored.locked(0) && !restored.invalid
            && restored.at(0).is(Items.RAW_IRON) && restored.at(0).getCount()==1,"saved batch");
        h.succeed();
    }
    @GameTest(template="empty") public static void evolution(GameTestHelper h){
        var level=h.getLevel();
        for(String name:new String[]{"separator","refiner","extractor"}){
            var recipe=(Evolution)level.getRecipeManager().byKey(id(name)).orElseThrow();
            var grid=new net.minecraft.world.inventory.TransientCraftingContainer(
                new net.minecraft.world.inventory.AbstractContainerMenu(null,0){
                    public boolean stillValid(net.minecraft.world.entity.player.Player p){return true;}
                    public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p,int index){return ItemStack.EMPTY;}
                },3,3);
            for(int i=0;i<9;i++) grid.setItem(i,recipe.getIngredients().get(i).getItems()[0].copy());
            check(recipe.matches(grid,level),"fresh machine "+name);
            var tag=grid.getItem(4).getOrCreateTagElement("BlockEntityTag");
            var state=new net.minecraft.nbt.CompoundTag();
            tag.put("Machine",state);
            state.putInt("Version",1);
            state.putInt("FE",37500);
            var result=recipe.assemble(grid,level.registryAccess());
            check(result.is(item(name)) && result.getTagElement("BlockEntityTag").getCompound("Machine").getInt("FE")==37500,"transfer "+name);
            for(String key:new String[]{"Input","Output","Plan","Items"}){
                var data=new net.minecraft.nbt.CompoundTag();
                data.putInt("Amount",1);
                var list=new net.minecraft.nbt.ListTag();
                list.add(new ItemStack(Items.RAW_IRON).save(new net.minecraft.nbt.CompoundTag()));
                data.put("Items",list);
                state.put(key,data);
                check(!recipe.matches(grid,level) && recipe.assemble(grid,level.registryAccess()).isEmpty(),"blocked "+key);
                state.remove(key);
            }
            state.putInt("FE",Integer.MAX_VALUE);
            check(!recipe.matches(grid,level),"overflow");
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void crusher(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        var power=m.getCapability(ForgeCapabilities.ENERGY,Direction.SOUTH).resolve().orElseThrow();
        check(power.receiveEnergy(9000,true)==8000,"sim");
        check(power.receiveEnergy(400,false)==400,"receive");
        m.slots.insertItem(0,new ItemStack(Items.RAW_IRON),false);
        for(int i=0;i<25;i++)m.tick();
        check(m.elapsed==20 && m.fe==0 && m.locked(0),"pause");
        var nbt=m.saveWithoutMetadata();
        m.load(nbt);
        check(m.elapsed==20 && !m.invalid,"resume");
        check(power.receiveEnergy(9000,false)==7600,"limit");
        for(int i=0;i<20;i++)m.tick();
        check(m.at(6).is(item("iron_dust")) && m.at(6).getCount()==2 && m.fe==7200,"2x");
        check(!m.slots.isItemValid(0,m.at(6)),"loop");
        h.succeed();
    }
    @GameTest(template="empty") public static void extractor(GameTestHelper h){
        Machine m=place(h,Tier.EXTRACTOR);
        m.fe=100000;
        m.slots.insertItem(0,new ItemStack(Items.RAW_GOLD,32),false);
        m.slots.insertItem(2,new ItemStack(item("catalyst")),false);
        m.slots.insertItem(3,new ItemStack(item("speed"),8),false);
        m.slots.insertItem(4,new ItemStack(item("efficiency"),8),false);
        m.slots.insertItem(5,new ItemStack(item("parallel4")),false);
        m.input.fill(new FluidStack(SOLUTION.get(),4750),FluidAction.EXECUTE);
        m.tick(); m.tick();
        check(m.fe==84736 && m.at(6).getCount()==64 && m.at(7).getCount()==16,"80 dust");
        m.at(2).setDamageValue(253);
        m.tick();m.tick();
        check(m.at(2).isEmpty() && m.at(7).getCount()==31 && m.input.isEmpty(),"partial");
        h.succeed();
    }
    @GameTest(template="empty") public static void separator(GameTestHelper h){
        Machine m=place(h,Tier.SEPARATOR);
        m.fe=1200;
        var port=m.getCapability(ForgeCapabilities.FLUID_HANDLER,Direction.EAST).resolve().orElseThrow();
        var water=new FluidStack(Fluids.WATER,250);
        check(port.fill(water,FluidAction.SIMULATE)==250 && m.input.isEmpty(),"simulate water");
        port.fill(water,FluidAction.EXECUTE);
        m.slots.insertItem(0,new ItemStack(Items.RAW_COPPER),false);
        m.signal=1;
        m.tick();
        check(m.fe==1200 && m.plan==null,"redstone");
        m.signal=0;
        for(int i=0;i<30;i++)m.tick();
        check(m.at(6).is(item("copper_dust")) && m.at(6).getCount()==3 && m.input.isEmpty() && m.fe==0,"3x");
        m.faces[4]=0;
        m.resetPorts();
        check(port.fill(water,FluidAction.EXECUTE)==0,"disabled");
        h.succeed();
    }
    @GameTest(template="empty") public static void refiner(GameTestHelper h){
        Machine m=place(h,Tier.REFINER);
        m.fe=2100;
        m.input.fill(new FluidStack(SOLUTION.get(),100),FluidAction.EXECUTE);
        m.slots.insertItem(0,new ItemStack(Items.RAW_IRON),false);
        m.tick();
        m.cancel();
        check(m.fe==2000 && m.input.getFluidAmount()==100 && !m.locked(0),"cancel");
        m.tick();
        m.slots.insertItem(3,new ItemStack(item("speed"),8),false);
        for(int i=6;i<10;i++) m.slots.setStackInSlot(i,new ItemStack(Items.STONE,64));
        for(int i=0;i<23;i++) m.tick();
        check(m.elapsed==20 && m.fe==0 && m.input.getFluidAmount()==100,"blocked");
        m.slots.extractItem(6,64,false);
        m.tick();
        check(m.at(6).getCount()==4 && m.input.isEmpty() && m.plan==null,"4x");
        h.succeed();
    }
    @GameTest(template="empty") public static void mixer(GameTestHelper h){
        Machine m=place(h,Tier.MIXER);
        m.fe=1000;
        m.input.fill(new FluidStack(Fluids.WATER,1000),FluidAction.EXECUTE);
        m.slots.insertItem(0,new ItemStack(Items.REDSTONE),false);
        m.slots.insertItem(1,new ItemStack(Items.QUARTZ),false);
        for(int i=0;i<40;i++)m.tick();
        check(m.output.getFluidAmount()==1000 && m.input.isEmpty() && m.fe==0 && m.at(1).isEmpty(),"mix");
        h.succeed();
    }
}
