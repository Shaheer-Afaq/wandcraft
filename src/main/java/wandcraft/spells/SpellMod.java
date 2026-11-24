package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum SpellMod implements StringRepresentable {

    NONE("none"),
    LONG("long"),
    STRONG("strong"),
    SPLASH("splash");



    private final String name;

    public static final Codec<SpellMod> CODEC = StringRepresentable.fromEnum(SpellMod::values);


    SpellMod(String name) {
        this.name = name;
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
