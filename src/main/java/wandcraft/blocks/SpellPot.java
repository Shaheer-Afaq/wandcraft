package wandcraft.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import wandcraft.mod_registerers.ModBlockEntities;
import wandcraft.mod_registerers.ModComponents;
import wandcraft.items.*;
import wandcraft.spells.*;
import wandcraft.wand.Wand;
import wandcraft.wand.WandSpells;

import java.util.Random;


public class SpellPot extends BaseEntityBlock {
    public SpellPot(Properties settings) {
        super(settings.sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                .lightLevel(state -> switch (state.getValue(STAGE)) {
                    case BREWING, READY -> 15;
                    case SPELLMOD -> 12;
                    case SPELLTYPE -> 9;
                    case SPELL-> 6;
                    default -> 2;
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

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.SPELL_POT_ENTITY, SpellPotEntity::tick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SpellPotEntity pot)) return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (stack.getItem() instanceof Wand){
            if (pot.stage() == PotStage.READY){
                if (!level.isClientSide()){
                    WandSpells old = stack.getOrDefault(ModComponents.WAND_SPELLS, WandSpells.EMPTY);
                    Wand.setSpells(stack, old.add(pot.collectSpell()));
                    level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4f + 0.6f);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }

        boolean isSpell = stack.getItem() instanceof SpellPart;
        boolean isSpellType = stack.getItem() instanceof SpellTypePart;
        boolean isSpellMod = stack.getItem() instanceof SpellModPart;
        boolean isCrystal = stack.getItem() instanceof Crystal;

        if (!isSpell && !isSpellType && !isSpellMod && !isCrystal) return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (isSpell ? !pot.canAddSpell() : isSpellType ? !pot.canAddSpellType() : isSpellMod ? !pot.canAddSpellMod() : !pot.canAddCrystal()) return InteractionResult.FAIL;

        if (!level.isClientSide()) {
            if (stack.getItem() instanceof SpellPart part) {
                pot.addSpell(part.getSpell());
                level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 0.5F);
            }
            else if (stack.getItem() instanceof SpellTypePart typePart) {
                pot.addSpellType(typePart.getType());
                level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 0.7F);
            }
            else if (stack.getItem() instanceof SpellModPart modPart) {
                pot.addSpellMod(modPart.getMod());
                level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 0.9F);
            }
            else if (isCrystal) {
                pot.addCrystal();
                level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(5) != 0) return;
        PotStage stage = state.getValue(STAGE);
        if (stage == PotStage.EMPTY) return;

        level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                state.getValue(STAGE) == PotStage.READY? SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT : SoundEvents.CONDUIT_AMBIENT,
                SoundSource.BLOCKS, level.getRandom().nextFloat() + 0.6f, level.getRandom().nextFloat() + 0.5f, false);

    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SpellPotEntity pot) {
            pot.dropParts(level, pos);
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() + 0.5f);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
