package com.wandcraft.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class EnglishLangProvider extends FabricLanguageProvider {
    protected EnglishLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider holderLookup, TranslationBuilder translationBuilder) {
        translationBuilder.add("item.better-smp.war_token", "War Token");
        translationBuilder.add("item.better-smp.wooden_kit", "Wooden Kit");
        translationBuilder.add("item.better-smp.stone_kit", "Stone Kit");
        translationBuilder.add("item.better-smp.iron_kit", "Iron Kit");
        translationBuilder.add("item.better-smp.reapers_scyth", "Reaper's Scyth");
        translationBuilder.add("item.better-smp.bloodlust_knife", "Bloodlust Knife");

        translationBuilder.add("sound.better-smp.dash", "Scyth Dashes");
        translationBuilder.add("sound.better-smp.scyth-hit", "Scyth Strikes");
        translationBuilder.add("sound.better-smp.knife-backstab", "Knife Backstabs");
        translationBuilder.add("sound.better-smp.knife-stab", "Knife Stabs");
        translationBuilder.add("sound.better-smp.bleed", "Blood Spurts");

        translationBuilder.add("effect.better-smp.bleeding", "Bleeding");

        translationBuilder.add("death.attack.bleeding", "%s bled to death");
        translationBuilder.add("death.attack.bleeding.player", "%s bled to death while fighting %s");

    }
}
