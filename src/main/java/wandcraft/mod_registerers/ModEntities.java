package wandcraft.mod_registerers;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import wandcraft.Wandcraft;
import wandcraft.casting.entities.SpellProjectileEntity;
import wandcraft.wand.Wand;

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

    private static <T extends LivingEntity> EntityType<T> register(ResourceKey<EntityType<?>> key, EntityType.Builder<T> builder, AttributeSupplier.Builder attributes) {
        EntityType<T> type = register(key, builder);
        FabricDefaultAttributeRegistry.register(type, attributes);
        return type;
    }

    public static void initialize() {

    }
}
