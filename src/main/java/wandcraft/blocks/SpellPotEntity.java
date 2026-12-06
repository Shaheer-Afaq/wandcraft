package wandcraft.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import wandcraft.mod_registerers.ModBlockEntities;
import wandcraft.mod_registerers.ModItems;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;
import wandcraft.spells.SpellType;
import wandcraft.wand.StoredSpell;


public class SpellPotEntity extends BlockEntity {
    public SpellPotEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPELL_POT_ENTITY, pos, state);
    }

    private Spell spell = Spell.NONE;
    private SpellType type = SpellType.NONE;
    private SpellMod mod = SpellMod.NONE;
    private boolean brewReady = false;
    private int brewTicks = 0;
    private final int brewTime = 160;

    private float animTime = 0;

    public PotStage stage(){
        if (brewReady) return PotStage.READY;
        if (brewTicks > 0) return PotStage.BREWING;
        if (mod != SpellMod.NONE) return PotStage.SPELLMOD;
        if (type != SpellType.NONE) return PotStage.SPELLTYPE;
        if (spell != Spell.NONE) return PotStage.SPELL;
        return PotStage.EMPTY;
    }

    public boolean canAddSpell(){ return stage() == PotStage.EMPTY;}
    public boolean canAddSpellType(){ return stage() == PotStage.SPELL;}
    public boolean canAddSpellMod(){ return stage() == PotStage.SPELLTYPE;}
    public boolean canAddCrystal(){ return stage() == PotStage.SPELLTYPE || stage() == PotStage.SPELLMOD;}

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
    public void addCrystal(){
        if (canAddCrystal()){
            this.brewTicks = 1;
            updateBlockState();
        }
    }

    public Spell getSpell() { return spell; }
    public SpellType getSpellType() { return type; }
    public SpellMod getSpellMod() { return mod; }

    public float getBrewProgress(){
        return (float) brewTicks / brewTime;
    }

    public float getAnimTime(float partialTicks){
        return animTime + partialTicks * (1 + 3 * getBrewProgress());
    }

    public StoredSpell collectSpell() {
        StoredSpell s = new StoredSpell(spell, type, mod);
        spell = Spell.NONE;
        type = SpellType.NONE;
        mod = SpellMod.NONE;
        brewTicks = 0;
        brewReady = false;
        updateBlockState();
        return s;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SpellPotEntity pot) {
        pot.animTime += 1 + 3 * pot.getBrewProgress();
        if (pot.stage() != PotStage.BREWING) return;
        pot.brewTicks ++;
        if (level.isClientSide()) return;

        if (pot.brewTicks % 5 == 0) level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0f, pot.getBrewProgress() * 1.5f + 0.1f);

        if (pot.brewTicks >= pot.brewTime){
            pot.brewReady = true;
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 2.0F, 1.5F);
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.5F);
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 1.0F, 1.5F);
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 1.0F, 1.5F);
            spawnBurst((ServerLevel) level, pos, pot.getSpell().color());
            pot.updateBlockState();
        }
    }

    public void dropParts(Level level, BlockPos pos){
        if (stage() == PotStage.READY) return;
        Block.popResource(level, pos, new ItemStack(ModItems.spellPartFor(spell)));
        Block.popResource(level, pos, new ItemStack(ModItems.spellTypePartFor(type)));
        Block.popResource(level, pos, new ItemStack(ModItems.spellModPartFor(mod)));
    }

    public void updateBlockState(){
        setChanged();
        if (level != null && !level.isClientSide()){
            level.setBlock(worldPosition, getBlockState()
                    .setValue(SpellPot.SPELL, spell)
                    .setValue(SpellPot.STAGE, stage()), Block.UPDATE_ALL);
        }
    }

    public static void spawnBurst(ServerLevel level, BlockPos pos, int color) {
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5, cy = pos.getY() + 1.1, cz = pos.getZ() + 0.5;

        for (int i = 0; i < 100; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dy = random.nextDouble() * 2 - 1;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);

            ParticleOptions particle;
            if (random.nextFloat() < 0.5) particle = ParticleTypes.END_ROD;
            else particle = ParticleTypes.FIREWORK;

            level.sendParticles(particle, cx, cy, cz, 0, dx, dy, dz, 0.1 + random.nextDouble() * 0.3);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        output.putString("spell", spell.getSerializedName());
        output.putString("type", type.getSerializedName());
        output.putString("mod", mod.getSerializedName());
        output.putBoolean("brew_ready", brewReady);
        output.putInt("brew_ticks", brewTicks);
        super.saveAdditional(output);
    }
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.spell = Spell.byName(input.getStringOr("spell", "none"));
        this.type = SpellType.byName(input.getStringOr("type", "none"));
        this.mod = SpellMod.byName(input.getStringOr("mod", "none"));
        this.brewReady = input.getBooleanOr("brew_ready", false);
        this.brewTicks = input.getIntOr("brew_ticks", 0);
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
