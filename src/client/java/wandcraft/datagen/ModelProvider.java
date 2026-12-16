package wandcraft.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.color.item.CustomModelDataSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;

import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import org.jspecify.annotations.NonNull;
import wandcraft.mod_registerers.ModBlocks;
import wandcraft.mod_registerers.ModItems;
import wandcraft.Wandcraft;

public class ModelProvider extends FabricModelProvider {
    public ModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
        blockStateModelGenerator.createTrivialBlock(ModBlocks.CRYSTAL_ORE, TexturedModel.CUBE);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        itemModelGenerator.itemModelOutput.accept(
                ModItems.WAND,
                ItemModelUtils.tintedModel(Wandcraft.id("item/wand"), new CustomModelDataSource(0, 0xFFFFFF))
        );
        itemModelGenerator.generateFlatItem(ModItems.CRYSTAL, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.CRYSTAL_APPLE, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ModItems.EMBER_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.AERIAL_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.REWIND_PART, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ModItems.MELEE_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.RANGE_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.SELF_PART, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ModItems.LONG_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.STRONG_PART, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ModItems.SPLASH_PART, ModelTemplates.FLAT_ITEM);

    }

    @Override
    public @NonNull String getName() {
        return "ExampleModModelProvider";
    }
}
