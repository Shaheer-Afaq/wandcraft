package wandcraft;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wandcraft.mod_registerers.ModComponents;
import wandcraft.mod_registerers.ModSounds;
import wandcraft.mod_registerers.ModBlockEntities;
import wandcraft.mod_registerers.ModBlocks;
import wandcraft.mod_registerers.ModItems;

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
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
