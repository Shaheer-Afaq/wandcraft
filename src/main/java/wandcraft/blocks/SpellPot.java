package wandcraft.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import wandcraft.items.ModItems;
import wandcraft.items.SpellPart;
import wandcraft.items.SpellTypePart;
import wandcraft.items.Wand;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;
import wandcraft.spells.SpellType;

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
                .setValue(MOD, SpellMod.NONE)
        );
    }

    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 11, 14);

    public static final EnumProperty<Spell> SPELL = EnumProperty.create("spell", Spell.class);
    public static final EnumProperty<PotStage> STAGE = EnumProperty.create("stage", PotStage.class);
    public static final EnumProperty<SpellMod> MOD = EnumProperty.create("mod", SpellMod.class);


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
        builder.add(STAGE, SPELL, MOD);
    }

    public void setLiquidColor(ItemStack stack, int color){
        if (stack.getItem() instanceof Wand){
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(List.of(), List.of(), List.of(), List.of(color)));
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.SPELL_POT_ENTITY, SpellPotEntity::tick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SpellPotEntity pot)) return InteractionResult.TRY_WITH_EMPTY_HAND;

        boolean isSpell = stack.getItem() instanceof SpellPart;
        boolean isSpellType = stack.getItem() instanceof SpellTypePart;

        if (!isSpell && !isSpellType) return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (isSpell ? !pot.canAddSpell() : !pot.canAddSpellType()) return InteractionResult.FAIL;

        if (!level.isClientSide()) {
            if (stack.getItem() instanceof SpellPart part) pot.addSpell(part.getSpell());
            else if (stack.getItem() instanceof SpellTypePart typePart) pot.addSpellType(typePart.getType());
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SpellPotEntity pot) {
            pot.dropParts(level, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
