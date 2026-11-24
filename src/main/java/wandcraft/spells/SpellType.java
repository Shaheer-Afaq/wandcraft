package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum SpellType implements StringRepresentable {

    NONE("none"),
    MELEE("melee"),
    RANGE("range"),
    SELF("self");

    private final String name;

    public static final Codec<SpellType> CODEC = StringRepresentable.fromEnum(SpellType::values);

    SpellType(String name) {
        this.name = name;
    }
    @Override
    public String getSerializedName() {
        return name;
    }
    public static SpellType byName(String name) {
        for (SpellType t : values()) if (t.name.equals(name)) return t;
        return NONE;
    }
}
