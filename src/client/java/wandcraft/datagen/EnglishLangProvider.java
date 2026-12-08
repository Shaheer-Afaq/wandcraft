package wandcraft.datagen;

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
        translationBuilder.add("item.wandcraft.crystal_apple", "Crystal Apple");

        translationBuilder.add("item.wandcraft.fire_part", "Fire Part");
        translationBuilder.add("item.wandcraft.levitation_part", "Levitation Part");
        translationBuilder.add("item.wandcraft.electro_part", "Electro Part");

        translationBuilder.add("item.wandcraft.melee_part", "Melee Part");
        translationBuilder.add("item.wandcraft.range_part", "Range Part");
        translationBuilder.add("item.wandcraft.self_part", "Self Part");

        translationBuilder.add("item.wandcraft.long_part", "Long Part");
        translationBuilder.add("item.wandcraft.strong_part", "Strong Part");
        translationBuilder.add("item.wandcraft.splash_part", "Splash Part");

        translationBuilder.add("block.wandcraft.spell_pot", "Spell Pot");
        translationBuilder.add("block.wandcraft.crystal_ore", "Crystal Ore");

        translationBuilder.add("hud.wandcraft.spell.none", "None ❌");
        translationBuilder.add("hud.wandcraft.spell.fire", "Fire 🔥");
        translationBuilder.add("hud.wandcraft.spell.levitation", "Levitation 🪶");
        translationBuilder.add("hud.wandcraft.spell.water", "Water 💧");
        translationBuilder.add("hud.wandcraft.spell.electro", "Electro ⚡⚡");

        translationBuilder.add("hud.wandcraft.type.none", "None ❌");
        translationBuilder.add("hud.wandcraft.type.melee", "Melee 👊");
        translationBuilder.add("hud.wandcraft.type.range", "Range 🏹");
        translationBuilder.add("hud.wandcraft.type.self", "Self 👤");

        translationBuilder.add("hud.wandcraft.mod.none", "None ❌");
        translationBuilder.add("hud.wandcraft.mod.long", "Long 🕑");
        translationBuilder.add("hud.wandcraft.mod.strong", "Strong 💪");
        translationBuilder.add("hud.wandcraft.mod.splash", "Splash 💥");

    }
}
