package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import wandcraft.wand.CastContext.SpellModifier;

public enum SpellMod implements StringRepresentable {

    NONE("none", 0, ctx -> {}),
    LONG("long", 3, ctx -> ctx.duration = 2f),
    STRONG("strong", 3, ctx -> {}),
    SPLASH("splash", 3, ctx -> {});

    SpellMod(String name, float cost, SpellModifier modifier) {
        this.name = name;
        this.cost = cost;
        this.modifier = modifier;
    }

    private final String name;
    private final float cost;
    private final SpellModifier modifier;

    public static final Codec<SpellMod> CODEC = StringRepresentable.fromEnum(SpellMod::values);

    public float cost() {return cost;}

    public String getKey() {
        return "item.wandcraft.mod." + name;
    }

    public SpellModifier modifier() {return modifier;}
    @Override
    public String getSerializedName() {
        return name;
    }
    public static SpellMod byName(String name) {
        for (SpellMod t : values()) if (t.name.equals(name)) return t;
        return NONE;
    }
}
