package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum SpellMod implements StringRepresentable {

    NONE("none", 0),
    LONG("long", 7),
    STRONG("strong", 7),
    SPLASH("splash", 9);

    SpellMod(String name, float cost) {
        this.name = name;
        this.cost = cost;
    }

    private final String name;
    private final float cost;

    public static final Codec<SpellMod> CODEC = StringRepresentable.fromEnum(SpellMod::values);

    public float cost() {return cost;}

    public String getKey() {
        return "hud.wandcraft.mod." + name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
    public static SpellMod byName(String name) {
        for (SpellMod t : values()) if (t.name.equals(name)) return t;
        return NONE;
    }
}
