package com.wandcraft.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.color.item.CustomModelDataSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;

import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import wandcraft.mod_registerers.ModItems;
import wandcraft.Wandcraft;
import wandcraft.wand.Wand;

public class ModelProvider extends FabricModelProvider {
    public ModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        itemModelGenerator.itemModelOutput.accept(
                ModItems.WAND,
                ItemModelUtils.tintedModel(Wandcraft.id("item/wand"), new CustomModelDataSource(0, 0xFFFFFF))
        );
        itemModelGenerator.generateFlatItem(ModItems.CRYSTAL, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ModItems.FIRE_PART, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ModItems.WATER_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.HEAL_PART, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ModItems.MELEE_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.RANGE_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.AOE_PART, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ModItems.LONG_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.STRONG_PART, ModelTemplates.FLAT_ITEM);

    }

    @Override
    public String getName() {
        return "ExampleModModelProvider";
    }
}
