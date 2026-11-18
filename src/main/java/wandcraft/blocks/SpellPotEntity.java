package wandcraft.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SpellPotEntity extends BlockEntity {
    public SpellPotEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPELL_POT_ENTITY, pos, state);
    }

    private Spell spell = Spell.NONE;
    private SpellType type = SpellType.NONE;
    private boolean brewReady = false;
    private int brewTicks = 0;


}
