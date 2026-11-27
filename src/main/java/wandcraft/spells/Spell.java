package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import wandcraft.wand.CastContext.SpellEffect;

public enum Spell implements StringRepresentable {
    NONE("none", 0x3A4A5C, 0, ((ctx, t) -> {})),

    FIRE("fire", 0xFF7A1A, 5, ((ctx, t) -> {
        t.target().igniteForSeconds(3*ctx.duration);
    })),
    HEAL("health", 0xef4a4a, 5, ((ctx, t) -> {

    })),
    WATER("water", 0x4a9fef, 5, ((ctx, t) -> {

    })),
    ELECTRO("electro", 0xB26BFF, 5, ((ctx, t) -> {

    }));

    Spell(String name, int color, float cost, SpellEffect effect) {
        this.name = name;
        this.color = color;
        this.cost = cost;
        this.effect = effect;
    }

    private final String name;
    private final int color;
    private final float cost;
    private final SpellEffect effect;

    public static final Codec<Spell> CODEC = StringRepresentable.fromEnum(Spell::values);


    public String getKey() {
        return "item.wandcraft.spell." + name;
    }
    public int color() { return color; }
    public float cost() { return cost; }
    public SpellEffect effect() { return effect; }
    @Override
    public String getSerializedName() {
        return name;
    }

    public static Spell byName(String name) {
        for (Spell s : values()) if (s.name.equals(name)) return s;
        return NONE;
    }
}
