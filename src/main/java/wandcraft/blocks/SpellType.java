package wandcraft.blocks;

import net.minecraft.util.StringRepresentable;

public enum SpellType implements StringRepresentable {

    NONE("none"),
    MELEE("melee"),
    RANGE("range"),
    AOE("heal");

    private final String name;

    SpellType(String name) {
        this.name = name;
    }
    @Override
    public String getSerializedName() {
        return name;
    }
}
