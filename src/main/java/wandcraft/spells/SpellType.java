package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum SpellType implements StringRepresentable {

    NONE("none", 0),
    MELEE("melee", 8),
    RANGE("range", 15),
    SELF("self", 10);

    SpellType(String name, float cost) {
        this.name = name;
        this.cost = cost;
    }

    private final String name;
    private final float cost;

    public static final Codec<SpellType> CODEC = StringRepresentable.fromEnum(SpellType::values);

    public float cost() {return cost;}
    public String getKey() {
        return "item.wandcraft.type." + name;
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
