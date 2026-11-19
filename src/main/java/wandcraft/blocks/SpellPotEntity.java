package wandcraft.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import wandcraft.items.ModItems;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;
import wandcraft.spells.SpellType;


public class SpellPotEntity extends BlockEntity {
    public SpellPotEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPELL_POT_ENTITY, pos, state);
    }

    private Spell spell = Spell.NONE;
    private SpellType type = SpellType.NONE;
    private SpellMod mod = SpellMod.NONE;
    private boolean brewReady = false;
    private int brewTicks = 0;
    private int brewTime = 100;

    public PotStage stage(){
        if (brewReady) return PotStage.READY;
        if (type != SpellType.NONE) return PotStage.SPELLTYPE;
        if (spell != Spell.NONE) return PotStage.SPELL;
        return PotStage.EMPTY;
    }

    public void addSpell(Spell spell){
        if (canAddSpell()){
            this.spell = spell;
            updateBlockState();
        }
    }
    public void addSpellType(SpellType type){
        if (canAddSpellType()){
            this.type = type;
            updateBlockState();
        }
    }
    public void addSpellMod(SpellMod mod){
        if (canAddSpellMod()){
            this.mod = mod;
            updateBlockState();
        }
    }

    public boolean canAddSpell(){ return stage() == PotStage.EMPTY;}
    public boolean canAddSpellType(){ return stage() == PotStage.SPELL;}
    public boolean canAddSpellMod(){ return stage() == PotStage.SPELLTYPE;}

    public boolean addCrystal(){
        if (stage() == PotStage.EMPTY || stage() == PotStage.BREWING || stage() == PotStage.READY) return false;
        return true;
    }

    public boolean takeSpell(){
        if (stage() != PotStage.READY) return false;
        this.spell = Spell.NONE;
        this.type = SpellType.NONE;
        this.mod = SpellMod.NONE;
        this.brewTicks = 0;
        this.brewReady = false;
        updateBlockState();
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SpellPotEntity pot) {
        if (pot.brewTicks > 0 && pot.brewTicks < pot.brewTime){
            pot.brewTicks ++;
        }
    }

    public void dropParts(Level level, BlockPos pos){
        Block.popResource(level, pos, new ItemStack(ModItems.spellPartFor(spell)));
        Block.popResource(level, pos, new ItemStack(ModItems.spellTypePartFor(type)));
        Block.popResource(level, pos, new ItemStack(ModItems.spellModPartFor(mod)));
    }

    public void updateBlockState(){
        setChanged();
        if (level != null && !level.isClientSide()){
            level.setBlock(worldPosition, getBlockState()
                    .setValue(SpellPot.SPELL, spell)
                    .setValue(SpellPot.MOD, mod)
                    .setValue(SpellPot.STAGE, stage()), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        output.putString("spell", spell.getSerializedName());
        output.putString("type", type.getSerializedName());
        output.putString("mod", mod.getSerializedName());
        output.putBoolean("brewReady", brewReady);
        output.putInt("brewTicks", brewTicks);
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.spell = Spell.byName(input.getStringOr("spell", "none"));
        this.type = SpellType.byName(input.getStringOr("type", "none"));
        this.mod = SpellMod.byName(input.getStringOr("mod", "none"));
        this.brewTicks = input.getIntOr("brew_ticks", 0);
        this.brewReady = input.getBooleanOr("brew_ready", false);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        return saveWithoutMetadata(registryLookup);
    }
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level == null) return;

        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }

}
