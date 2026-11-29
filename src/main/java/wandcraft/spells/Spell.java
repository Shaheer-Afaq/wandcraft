package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum Spell implements StringRepresentable {
    NONE("none", 0x3A4A5C, 0),
    FIRE("fire", 0xFF7A1A, 5),
    HEAL("health", 0xef4a4a, 5),
    WATER("water", 0x4a9fef, 5),
    ELECTRO("electro", 0xB26BFF, 5);

    Spell(String name, int color, float cost) {
        this.name = name;
        this.color = color;
        this.cost = cost;
    }

    private final String name;
    private final int color;
    private final float cost;

    public static final Codec<Spell> CODEC = StringRepresentable.fromEnum(Spell::values);


    public String getKey() {
        return "item.wandcraft.spell." + name;
    }
    public int color() { return color; }
    public float cost() { return cost; }
    @Override
    public String getSerializedName() {
        return name;
    }

    public static Spell byName(String name) {
        for (Spell s : values()) if (s.name.equals(name)) return s;
        return NONE;
    }
}
