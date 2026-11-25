package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum Spell implements StringRepresentable {
    NONE("none",0x3A4A5C),
    FIRE("fire", 0xFF7A1A),
    HEAL("health", 0xef4a4a),
    WATER("water", 0x4a9fef),
    ELECTRO("electro", 0x3e4abc);

    Spell(String name, int color) {
        this.name = name;
        this.color = color;
    }

    private final String name;
    private final int color;

    public static final Codec<Spell> CODEC = StringRepresentable.fromEnum(Spell::values);

    public int color() { return color; }
    @Override
    public String getSerializedName() {
        return name;
    }
    public static Spell byName(String name) {
        for (Spell s : values()) if (s.name.equals(name)) return s;
        return NONE;
    }
}
