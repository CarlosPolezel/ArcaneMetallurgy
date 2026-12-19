package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.*;
import static dev.arcanemetallurgy.Arcane.*;
import static dev.arcanemetallurgy.FactoryChecks.*;
import static net.minecraftforge.common.capabilities.ForgeCapabilities.*;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

@GameTestHolder(Arcane.ID)
@PrefixGameTestTemplate(false)
public class AutomationChecks {
    @GameTest(template="empty")
    public static void menuActions(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        var p=h.makeMockPlayer();
        var pos=m.getBlockPos();
        p.setPos(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5);
        var menu=new Panel(7,p.getInventory(),m);
        check(!menu.clickMenuButton(p,1),"closed menu");
        p.containerMenu=menu;
        for(int bad:new int[]{-1,15,63,127,Integer.MAX_VALUE})
            check(!menu.clickMenuButton(p,bad),"invalid action");
        check(!m.export && m.signal==0,"no mutation");
        check(menu.clickMenuButton(p,1) && m.export,"valid action");
        var old=m.getCapability(ITEM_HANDLER,Direction.DOWN);
        check(old.isPresent(),"output");
        check(menu.clickMenuButton(p,9) && m.faces[0]==1 && !old.isPresent(),"reverse cycle");
        check(menu.clickMenuButton(p,9) && m.faces[0]==0 && !m.getCapability(ITEM_HANDLER,Direction.DOWN).isPresent(),"off");
        for(int mask=1;mask<=7;mask++)
            check(menu.clickMenuButton(p,3) && m.faces[0]==mask,"all crusher masks");
        check(menu.clickMenuButton(p,3) && m.faces[0]==0,"wrap");
        var other=h.makeMockPlayer();
        other.setPos(p.getX(),p.getY(),p.getZ());
        other.containerMenu=menu;
        check(!menu.clickMenuButton(other,1),"owner");
        p.setPos(pos.getX()+20,pos.getY(),pos.getZ());
        check(!menu.clickMenuButton(p,1) && m.export,"range");
        p.setPos(pos.getX(),pos.getY(),pos.getZ());
        h.setBlock(new BlockPos(1,1,1),Blocks.AIR);
        check(!menu.clickMenuButton(p,1),"removed");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void upgradesAndReservation(GameTestHelper h){
        Machine m=place(h,Tier.EXTRACTOR);
        var p=h.makeMockPlayer();
        var inv=p.getInventory();
        var menu=new Panel(2,inv,m);
        ItemStack[] source={new ItemStack(Items.RAW_IRON,17),new ItemStack(item("catalyst")),
            new ItemStack(item("speed"),12),new ItemStack(item("efficiency"),11),new ItemStack(item("parallel4"),2)};
        for(int i=0;i<source.length;i++){
            inv.setItem(9+i,source[i]);
            check(!menu.quickMoveStack(p,10+i).isEmpty(),"route "+i);
        }
        check(m.at(3).getCount()==8 && m.at(4).getCount()==8 && m.at(5).getCount()==1,"limits");
        check(inv.getItem(11).getCount()==4 && inv.getItem(12).getCount()==3 && inv.getItem(13).getCount()==1,"remainders");
        m.input.fill(new FluidStack(SOLUTION.get(),4250),EXECUTE);
        m.fe=17764;
        m.tick();
        check(m.fe==10132 && menu.value(4)==2 && menu.value(6)==16 && menu.value(11)==954,"snapshot");
        check(menu.quickMoveStack(p,0).isEmpty() && menu.quickMoveStack(p,2).isEmpty(),"lock");
        for(int i=3;i<=5;i++)check(!menu.quickMoveStack(p,i).isEmpty(),"swap");
        var tag=m.saveWithoutMetadata();
        m.cancel();
        m.load(tag);
        m.tick();
        check(m.fe==2500 && m.at(6).getCount()==64 && m.at(7).getCount()==16 &&
            m.at(2).getDamageValue()==16 && m.input.getFluidAmount()==250,"80 dust");
        m.tick();
        check(m.plan.n()==1 && m.cost().duration()==10 && m.fe==2250,"next batch");
        for(int i=1;i<10;i++)m.tick();
        check(m.at(7).getCount()==21 && m.at(0).isEmpty() && m.fe==0,"85 total");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void signalPause(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        m.fe=800;
        m.slots.insertItem(0,new ItemStack(Items.RAW_GOLD),false);
        var neighbor=new BlockPos(1,1,0);
        m.signal=1;
        m.tick();
        check(m.plan==null && m.fe==800,"require high");
        h.setBlock(neighbor,Blocks.REDSTONE_BLOCK);
        m.tick();
        check(m.elapsed==1 && m.fe==780,"high");
        m.signal=2;
        m.tick();
        check(m.elapsed==1 && m.fe==780 && m.locked(0),"pause high");
        h.setBlock(neighbor,Blocks.AIR);
        m.tick();
        check(m.elapsed==2 && m.fe==760,"low");
        m.signal=0;
        h.setBlock(neighbor,Blocks.REDSTONE_BLOCK);
        for(int i=0;i<38;i++)m.tick();
        check(m.fe==0 && m.at(6).getCount()==2,"ignore");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void exportRemainder(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        var a=new BlockPos(1,0,1);
        var b=new BlockPos(1,2,1);
        h.setBlock(a,Blocks.BARREL);
        h.setBlock(b,Blocks.BARREL);
        var first=(BarrelBlockEntity)h.getBlockEntity(a);
        var second=(BarrelBlockEntity)h.getBlockEntity(b);
        for(int i=1;i<first.getContainerSize();i++)first.setItem(i,new ItemStack(Items.STONE,64));
        first.setItem(0,new ItemStack(item("gold_dust"),61));
        m.slots.setStackInSlot(6,new ItemStack(item("gold_dust"),10));
        check(!m.export,"default off");
        m.push();
        check(first.getItem(0).getCount()==64 && m.at(6).getCount()==7 && second.isEmpty(),"partial");
        m.faces[1]=2;
        first.setItem(0,ItemStack.EMPTY);
        m.push();
        check(second.getItem(0).getCount()==7 && first.getItem(0).isEmpty() && m.at(6).isEmpty(),"rotation");
        m.slots.setStackInSlot(6,new ItemStack(item("gold_dust"),4));
        m.export=true;
        h.runAfterDelay(6,()->{
            check(m.at(6).isEmpty() && first.getItem(0).getCount()==4 && second.getItem(0).getCount()==7,"scheduled");
            h.succeed();
        });
    }

    @GameTest(template="empty")
    public static void invalidUpgrade(GameTestHelper h){
        Machine m=place(h,Tier.CRUSHER);
        m.fe=800;
        m.slots.setStackInSlot(0,new ItemStack(Items.RAW_IRON));
        m.slots.setStackInSlot(3,new ItemStack(item("speed"),9));
        m.tick();
        check(m.reason==8 && m.plan==null && m.fe==800,"invalid upgrade");
        m.slots.extractItem(3,9,false);
        m.tick();
        check(m.elapsed==1 && m.fe==780,"recovered");
        h.succeed();
    }
}
