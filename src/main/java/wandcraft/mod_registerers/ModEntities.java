package wandcraft.mod_registerers;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import wandcraft.Wandcraft;
import wandcraft.casting.entities.SpellProjectileEntity;

public class ModEntities {
    public static final EntityType<SpellProjectileEntity> SPELL_PROJECTILE = register(
            ResourceKey.create(Registries.ENTITY_TYPE, Wandcraft.id("spell_projectile")),
            EntityType.Builder.of(SpellProjectileEntity::new, MobCategory.MISC)
            .sized(0.5f, 0.5f)
            .clientTrackingRange(8)
            .updateInterval(8)
    );
    public static final EntityType<SpellProjectileEntity> INVISIBLE_PROJECTILE = register(
            ResourceKey.create(Registries.ENTITY_TYPE, Wandcraft.id("invisible_projectile")),
            EntityType.Builder.of(SpellProjectileEntity::new, MobCategory.MISC)
            .sized(1.5f, 1.5f)
            .clientTrackingRange(8)
            .updateInterval(8)
    );


    private static <T extends Entity> EntityType<T> register(ResourceKey<EntityType<?>> key, EntityType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void initialize() {

    }
}
