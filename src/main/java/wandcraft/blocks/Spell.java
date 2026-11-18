package wandcraft.blocks;

import net.minecraft.util.StringRepresentable;

public enum Spell implements StringRepresentable {

    NONE("none",0x3A4A5C),
    FIRE("fire", 0xFF7A1A),
    HEAL("heal", 0x4CD964),
    WATER("water", 0x4CD964);

    private final String name;
    private final int color;

    Spell(String name, int color) {
        this.name = name;
        this.color = color;
    }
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
