package dev.arcanemetallurgy;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import static dev.arcanemetallurgy.Arcane.*;

public class MachineBlock extends BaseEntityBlock {
    static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    final Tier tier;
    final String name;
    MachineBlock(Tier tier,String name){
        super(Properties.of().strength(3.5f,6f).sound(SoundType.METAL).pushReaction(PushReaction.BLOCK));
        this.tier=tier; this.name=name;
        registerDefaultState(defaultBlockState().setValue(FACING,Direction.NORTH).setValue(ACTIVE,false));
    }
    protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,ACTIVE);}
    public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
    public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Machine(pos,state);}
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> type){
        return l.isClientSide || tier==null?null:createTickerHelper(type,ENTITY.get(),(world,pos,state,m)->m.tick());
    }
    public InteractionResult use(BlockState state,Level l,BlockPos pos,Player p,InteractionHand hand,BlockHitResult hit){
        if(l.isClientSide) return InteractionResult.SUCCESS;
        if(!(p instanceof ServerPlayer sp) || !l.mayInteract(p,pos) || !(l.getBlockEntity(pos) instanceof Machine m)) return InteractionResult.PASS;
        ItemStack held=p.getItemInHand(hand);
        if(tier==null){
            if(p.isSpectator() || !p.isAlive()) return InteractionResult.PASS;
            if(held.isEmpty() && hand==InteractionHand.MAIN_HAND && StationMenu.convert(java.util.Arrays.asList(STATIONS).indexOf(name),p.getOffhandItem()).isEmpty()){
                NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,player)->new StationMenu(id,inv,m),getName()),
                    buf->buf.writeVarInt(java.util.Arrays.asList(STATIONS).indexOf(name)));
                return InteractionResult.CONSUME;
            }
            if(name.equals("altar") && hand==InteractionHand.MAIN_HAND && !Equipment.metal(held).isEmpty())
                return Artifact.shape(sp,held);
            var result=StationMenu.convert(java.util.Arrays.asList(STATIONS).indexOf(name),held);
            if(result.isEmpty())return InteractionResult.PASS;
            if(!p.isCreative()) held.shrink(1);
            p.getInventory().placeItemBackInInventory(result);
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("am.bench.open"),true);
            return InteractionResult.CONSUME;
        }
        if(!m.bucket(p,hand,hit.getDirection())) NetworkHooks.openScreen(sp,m,pos);
        return InteractionResult.CONSUME;
    }
}
