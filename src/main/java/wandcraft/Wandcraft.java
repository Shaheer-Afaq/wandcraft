package wandcraft;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wandcraft.casting.SpellEvents;
import wandcraft.casting.SpellRegistry;
import wandcraft.casting.SpellScheduler;
import wandcraft.casting.spells.RewindTracker;
import wandcraft.mod_registerers.*;
import wandcraft.utils.TaskScheduler;

public class Wandcraft implements ModInitializer {
	public static final String MOD_ID = "wandcraft";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModSounds.initialize();
		ModComponents.initialize();
		ModAttachments.initialize();
		ModEvents.initialize();
        ModEntities.initialize();
		SpellScheduler.initialize();
		SpellRegistry.initialize();
		SpellEvents.initialize();
		TaskScheduler.initialize();
		RewindTracker.initialize();

		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.UNDERGROUND_ORES,
				ResourceKey.create(Registries.PLACED_FEATURE, Wandcraft.id("crystal_ore"))
		);


	}
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
