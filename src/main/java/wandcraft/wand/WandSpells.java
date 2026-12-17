package wandcraft.wand;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public record WandSpells(List<StoredSpell> storedSpells, int currentIndex){
    public static final int MAX = 3;
    public static final WandSpells EMPTY = new WandSpells(List.of(), 0);

    public static final Codec<WandSpells> CODEC = RecordCodecBuilder.create(builder ->
            builder.group(
                    StoredSpell.CODEC.listOf().fieldOf("storedSpells").forGetter(WandSpells::storedSpells),
                    Codec.INT.fieldOf("current").forGetter(WandSpells::currentIndex)
            ).apply(builder, WandSpells::new));

    public StoredSpell current(){
        return storedSpells.isEmpty() ? null : storedSpells.get(currentIndex);
    }
    public WandSpells add(StoredSpell spell){
        List<StoredSpell> spells = new ArrayList<>(storedSpells);
        if (spells.size() < MAX) {
            spells.add(spell);
            return new WandSpells(spells, spells.size() - 1);
        }
        spells.set(currentIndex, spell);
        return new WandSpells(spells, currentIndex);
    }

    public WandSpells next(){
        return storedSpells.isEmpty() ? this: new WandSpells(storedSpells, (currentIndex + 1) % storedSpells.size());
    }

    public WandSpells useCurrent(ServerPlayer player){
        StoredSpell s = current();
        if (s == null) return this;

        List<StoredSpell> spells = new ArrayList<>(storedSpells);

        if (s.uses() <= 1){
            spells.remove(currentIndex);
            int nextIndex = spells.isEmpty()? 0: Math.min(currentIndex, spells.size() - 1);
            Vec3 pos = player.getEyePosition();
            player.level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE, SoundSource.PLAYERS, 1.0f, 0.5f);
            return new WandSpells(spells, nextIndex);
        }

        spells.set(currentIndex, s.withUses(s.uses() - 1));
        return new WandSpells(spells, currentIndex);
    }
}
