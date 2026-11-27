package wandcraft.spells;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import wandcraft.wand.CastContext.Target;
import wandcraft.wand.CastContext.SpellDelivery;

public enum SpellType implements StringRepresentable {

    NONE("none", 0, (ctx, hit) -> {}),

    MELEE("melee", 3, (ctx, hit) -> {

    }),
    RANGE("range", 3, (ctx, hit) -> {

    }),
    SELF("self", 3, (ctx, hit) -> {
        hit.accept(new Target(ctx.caster.position(), ctx.caster));
    });

    SpellType(String name, float cost, SpellDelivery delivery) {
        this.name = name;
        this.cost = cost;
        this.delivery = delivery;
    }

    private final String name;
    private final float cost;
    private final SpellDelivery delivery;

    public static final Codec<SpellType> CODEC = StringRepresentable.fromEnum(SpellType::values);

    public float cost() {return cost;}
    public String getKey() {
        return "item.wandcraft.type." + name;
    }

    public SpellDelivery delivery() {return delivery;}
    @Override
    public String getSerializedName() {
        return name;
    }
    public static SpellType byName(String name) {
        for (SpellType t : values()) if (t.name.equals(name)) return t;
        return NONE;
    }
}
