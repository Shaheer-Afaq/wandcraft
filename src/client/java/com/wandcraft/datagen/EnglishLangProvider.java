package com.wandcraft.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.waypoints.WaypointStyleAsset;

import java.util.concurrent.CompletableFuture;

public class EnglishLangProvider extends FabricLanguageProvider {
    protected EnglishLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider holderLookup, TranslationBuilder translationBuilder) {
        translationBuilder.add("item.wandcraft.wand", "Wand");
        translationBuilder.add("item.wandcraft.crystal", "Crystal");
        translationBuilder.add("block.wandcraft.spell_pot", "Spell Pot");

        translationBuilder.add("item.wandcraft.fire_part", "Fire Part");
        translationBuilder.add("item.wandcraft.water_part", "Water Part");
        translationBuilder.add("item.wandcraft.heal_part", "Heal Part");

        translationBuilder.add("item.wandcraft.melee_part", "Melee Part");
        translationBuilder.add("item.wandcraft.range_part", "Range Part");
        translationBuilder.add("item.wandcraft.aoe_part", "AOE Part");

        translationBuilder.add("item.wandcraft.long_part", "Long Part");
        translationBuilder.add("item.wandcraft.strong_part", "Strong Part");

    }
}
