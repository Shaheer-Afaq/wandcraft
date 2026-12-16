package wandcraft.mod_registerers;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import wandcraft.Wandcraft;
import wandcraft.items.Crystal;
import wandcraft.items.CrystalApple;
import wandcraft.spells.*;
import wandcraft.wand.Wand;

import java.util.function.Function;


public class ModItems {

    public static final Item WAND = register("wand", Wand::new, new Item.Properties());
    public static final Item CRYSTAL = register("crystal", Crystal::new, new Item.Properties());
    public static final Item CRYSTAL_APPLE = register("crystal_apple", CrystalApple::new, new Item.Properties());

    public static final Item EMBER_PART = register("ember_part", props -> new SpellPart(props, Spell.EMBER), new Item.Properties());
    public static final Item AERIAL_PART = register("aerial_part", props -> new SpellPart(props, Spell.AERIAL), new Item.Properties());
    public static final Item REWIND_PART = register("rewind_part", props -> new SpellPart(props, Spell.REWIND), new Item.Properties());

    public static final Item MELEE_PART = register("melee_part", props -> new SpellTypePart(props, SpellType.MELEE), new Item.Properties());
    public static final Item RANGE_PART = register("range_part", props -> new SpellTypePart(props, SpellType.RANGE), new Item.Properties());
    public static final Item SELF_PART = register("self_part", props -> new SpellTypePart(props, SpellType.SELF), new Item.Properties());

    public static final Item LONG_PART = register("long_part", props -> new SpellModPart(props, SpellMod.LONG), new Item.Properties());
    public static final Item STRONG_PART = register("strong_part", props -> new SpellModPart(props, SpellMod.STRONG), new Item.Properties());
    public static final Item SPLASH_PART = register("splash_part", props -> new SpellModPart(props, SpellMod.SPLASH), new Item.Properties());

    public static Item spellPartFor(Spell spell){
        return switch (spell){
            case NONE -> Items.AIR;
            case EMBER -> EMBER_PART;
            case AERIAL -> AERIAL_PART;
            case REWIND -> REWIND_PART;
        };
    }
    public static Item spellTypePartFor(SpellType type){
        return switch (type){
            case NONE -> Items.AIR;
            case MELEE -> MELEE_PART;
            case RANGE -> RANGE_PART;
            case SELF -> SELF_PART;
        };
    }
    public static Item spellModPartFor(SpellMod mod){
        return switch (mod){
            case NONE -> Items.AIR;
            case LONG -> LONG_PART;
            case STRONG -> STRONG_PART;
            case SPLASH -> SPLASH_PART;
        };
    }

    public static Item register(String name, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Wandcraft.id(name));
        Item item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register((creativeTab) -> {
            creativeTab.accept(WAND);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register((creativeTab) -> {
            creativeTab.accept(CRYSTAL_APPLE);
        });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register((creativeTab) -> {
            creativeTab.accept(CRYSTAL);

            creativeTab.accept(EMBER_PART);
            creativeTab.accept(AERIAL_PART);
            creativeTab.accept(REWIND_PART);

            creativeTab.accept(MELEE_PART);
            creativeTab.accept(RANGE_PART);
            creativeTab.accept(SELF_PART);

            creativeTab.accept(LONG_PART);
            creativeTab.accept(STRONG_PART);
            creativeTab.accept(SPLASH_PART);
        });

    }

}
