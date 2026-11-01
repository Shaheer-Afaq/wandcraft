package com.wandcraft.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.color.item.CustomModelDataSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;

import net.minecraft.client.data.models.model.ItemModelUtils;
import wandcraft.ModItems;
import wandcraft.Wand;
import wandcraft.Wandcraft;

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
    }

    @Override
    public String getName() {
        return "ExampleModModelProvider";
    }
}
