package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.*;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.Arcane.item;
import static dev.arcanemetallurgy.FactoryChecks.*;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class CrusherChecks {
    @GameTest(template="empty",timeoutTicks=120)
    public static void crusherHoppers(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        var top=new BlockPos(1,2,1);
        var bottom=new BlockPos(1,0,1);
        h.setBlock(top,Blocks.HOPPER);
        h.setBlock(bottom,Blocks.HOPPER);
        var feed=(HopperBlockEntity)h.getBlockEntity(top);
        var sink=(HopperBlockEntity)h.getBlockEntity(bottom);
        feed.setItem(0,new ItemStack(Items.RAW_IRON));
        feed.setItem(1,new ItemStack(Items.IRON_INGOT));
        m.fe=800;
        h.succeedWhen(()->{
            h.assertTrue(sink.getItem(0).getCount()==2,"waiting for two dust");
            check(sink.getItem(0).is(item("iron_dust")) && feed.getItem(0).isEmpty()
                && feed.getItem(1).is(Items.IRON_INGOT) && m.fe==0 && m.plan==null,"hopper balance");
            for(int i=0;i<10;i++)check(m.at(i).isEmpty(),"residue");
        });
    }

    @GameTest(template="empty",timeoutTicks=480)
    public static void crusherFurnaces(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        Item[] raw={Items.RAW_IRON,Items.RAW_COPPER,Items.RAW_GOLD};
        Item[] ingot={Items.IRON_INGOT,Items.COPPER_INGOT,Items.GOLD_INGOT};
        FurnaceBlockEntity[] ovens=new FurnaceBlockEntity[3];
        for(int i=0;i<3;i++){
            m.fe=800;
            m.slots.insertItem(0,new ItemStack(raw[i]),false);
            for(int t=1;t<=40;t++){
                m.tick();
                check(m.fe==800-20*t && (t==40 || m.at(6).isEmpty()),"tick charge");
            }
            var pos=new BlockPos(i,1,0);
            h.setBlock(pos,Blocks.FURNACE);
            ovens[i]=(FurnaceBlockEntity)h.getBlockEntity(pos);
            var dust=m.slots.extractItem(6,64,false);
            check(dust.getCount()==2 && m.at(0).isEmpty(),"yield");
            ovens[i].setItem(0,dust);
            ovens[i].setItem(1,new ItemStack(Items.COAL));
        }
        h.succeedWhen(()->{
            for(int i=0;i<3;i++) h.assertTrue(ovens[i].getItem(0).isEmpty() &&
                ovens[i].getItem(2).is(ingot[i]) && ovens[i].getItem(2).getCount()==2,"smelting "+i);
        });
    }

    @GameTest(template="empty")
    public static void crusherBlocked(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        var input=m.getCapability(ForgeCapabilities.ITEM_HANDLER,Direction.UP).resolve().orElseThrow();
        for(var bad:new Item[]{Items.IRON_ORE,Items.RAW_IRON_BLOCK,Items.IRON_BLOCK,Items.IRON_NUGGET,
                Items.DIAMOND,Items.IRON_INGOT,item("iron_dust"),Items.REDSTONE}){
            check(input.insertItem(0,new ItemStack(bad),false).is(bad) && m.at(0).isEmpty(),"invalid "+bad);
        }
        m.fe=800;
        input.insertItem(0,new ItemStack(Items.RAW_GOLD),false);
        for(int i=6;i<10;i++)m.slots.setStackInSlot(i,new ItemStack(item("gold_dust"),64));
        m.tick();
        m.slots.extractItem(6,1,false);
        m.tick();
        check(m.fe==800 && m.plan==null && m.reason==5,"need two free spaces");
        m.slots.extractItem(7,1,false);
        m.tick();
        check(m.elapsed==1 && m.fe==780,"start");
        m.slots.setStackInSlot(6,new ItemStack(item("gold_dust"),64));
        for(int t=0;t<45;t++)m.tick();
        check(m.fe==0 && m.elapsed==40 && m.at(0).getCount()==1 && m.reason==5,"ready");
        var saved=m.saveWithoutMetadata();
        m.load(saved);
        m.slots.extractItem(6,1,false);
        m.tick();
        check(m.plan==null && m.at(0).isEmpty() && m.fe==0 && m.at(6).getCount()==64 &&
            m.at(7).getCount()==64,"split output");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void crusherMenu(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        var player=h.makeMockPlayer();
        var inv=player.getInventory();
        var menu=new Panel(1,inv,m);
        check(!menu.getSlot(1).isActive() && !menu.getSlot(2).isActive(),"no reagents");
        var raw=new ItemStack(Items.RAW_COPPER);
        raw.getOrCreateTag().putString("test","reserved");
        inv.setItem(9,raw);
        menu.quickMoveStack(player,10);
        m.fe=399;
        for(int i=0;i<21;i++)m.tick();
        check(menu.value(3)==19 && menu.value(5)==6 && menu.value(10)==380 && m.fe==19,"pause");
        check(menu.quickMoveStack(player,0).isEmpty() && m.slots.extractItem(0,1,false).isEmpty(),"locked");
        var saved=m.saveWithoutMetadata();
        m.cancel();
        m.slots.setStackInSlot(0,ItemStack.EMPTY);
        m.load(saved);
        check(!m.invalid && m.elapsed==19 && m.at(0).getTag().getString("test").equals("reserved"),"restore");
        m.fe+=401;
        for(int i=0;i<21;i++)m.tick();
        check(menu.quickMoveStack(player,6).getCount()==2 && inv.countItem(item("copper_dust"))==2
            && m.fe==0 && m.at(6).isEmpty(),"collect");
        h.succeed();
    }
}
