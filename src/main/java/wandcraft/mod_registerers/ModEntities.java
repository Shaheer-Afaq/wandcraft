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
import wandcraft.Wandcraft;
import wandcraft.casting.entities.SpellProjectileEntity;
import wandcraft.wand.Wand;

public class ModEntities {
    public static final EntityType<SpellProjectileEntity> SPELL_PROJECTILE = register(
            ResourceKey.create(Registries.ENTITY_TYPE, Wandcraft.id("spell_projectile")),
            EntityType.Builder.of(SpellProjectileEntity::new, MobCategory.MISC)
            .sized(1f, 1f)
            .clientTrackingRange(5)
            .updateInterval(5)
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
