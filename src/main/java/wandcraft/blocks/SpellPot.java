package wandcraft.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import wandcraft.items.Wand;

import java.util.List;


public class SpellPot extends BaseEntityBlock {
    public SpellPot(Properties settings) {
        super(settings.sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                .lightLevel(state -> switch (state.getValue(STAGE)) {
                    case BREWING, READY -> 12;
                    case SPELL, SPELLTYPE -> 8;
                    default -> 5;
                })
        );
        registerDefaultState(stateDefinition.any()
                .setValue(STAGE, PotStage.EMPTY)
                .setValue(SPELL, Spell.NONE)
        );
    }

    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 11, 14);

    public static final EnumProperty<Spell> SPELL = EnumProperty.create("spell", Spell.class);
    public static final EnumProperty<PotStage> STAGE = EnumProperty.create("stage", PotStage.class);


    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpellPotEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE, SPELL);
    }

    public void setLiquidColor(ItemStack stack, int color){
        if (stack.getItem() instanceof Wand){
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(List.of(), List.of(), List.of(), List.of(color)));
        }
    }
}
