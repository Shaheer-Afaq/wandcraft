package wandcraft.wand;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import wandcraft.casting.CastContext;
import wandcraft.casting.SpellRegistry;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.mod_registerers.ModComponents;

import java.util.List;
import java.util.function.Consumer;

import static wandcraft.mod_registerers.ModAttachments.getCooldown;
import static wandcraft.mod_registerers.ModAttachments.resetCooldown;

public class Wand extends Item {
    public Wand(Properties properties) {
        super(properties.stacksTo(1).component(ModComponents.WAND_SPELLS, WandSpells.EMPTY));
    }

    public static void setSpells(ItemStack stack, WandSpells spells){
        stack.set(ModComponents.WAND_SPELLS, spells);
        int color = spells.current() == null ? 0xFFFFFF : spells.current().spell().color();
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(), List.of(color)));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof Wand)) return InteractionResult.PASS;
        WandSpells spells = stack.getOrDefault(ModComponents.WAND_SPELLS,  WandSpells.EMPTY);

        if (player.isShiftKeyDown()){
            if (spells.current() == null) return InteractionResult.FAIL;
            if (!level.isClientSide()) setSpells(stack, spells.next());
            return InteractionResult.SUCCESS;
        }
        StoredSpell spell = spells.current();

        if (spell == null || getCooldown(player) > level.getGameTime() || player.getAttachedOrCreate(ModAttachments.ENERGY) < spell.cost()) return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (player instanceof ServerPlayer serverPlayer) {
            if (!castSpell(serverPlayer, spell)) return InteractionResult.FAIL;
            setSpells(stack, spells.useCurrent(serverPlayer));
            resetCooldown(serverPlayer);
        }
        return InteractionResult.SUCCESS;

    }
    public static boolean castSpell(ServerPlayer player, StoredSpell spell) {
        SpellRegistry.SpellHandler handler = SpellRegistry.get(spell.spell(), spell.type());
        if (handler == null) return false;
        if (!handler.cast(new CastContext(player, spell.spell(), spell.type(), spell.mod()))) return false;

        ModAttachments.spendEnergy(player, spell.cost());
        return true;
    }

    @Override
    public @NonNull ItemUseAnimation getUseAnimation(final ItemStack itemStack) {
        return ItemUseAnimation.SPEAR;
    }
    @Override
    public int getUseDuration(final ItemStack itemStack, final LivingEntity user) {
        return 40;
    }

    @Override
    public void appendHoverText(final ItemStack itemStack, final TooltipContext context, final TooltipDisplay display, final Consumer<Component> builder, final TooltipFlag tooltipFlag) {
        WandSpells spells = itemStack.getOrDefault(ModComponents.WAND_SPELLS, WandSpells.EMPTY);

        if (spells.storedSpells().isEmpty()){
            builder.accept(Component.literal("No spells loaded").withColor(TextColor.GRAY));
            return;
        }

        for (int i = 0; i < spells.storedSpells().size(); i++){
            StoredSpell spell = spells.storedSpells().get(i);
            boolean selected = i == spells.currentIndex();

            MutableComponent line = Component.literal(selected? "> " : "  ").append(Component.translatable("hud.wandcraft.spell." + spell.spell().getSerializedName()));
            line.append(" ").append(Component.translatable("hud.wandcraft.type." +  spell.type().getSerializedName()));
            line.append(" ").append(Component.translatable("hud.wandcraft.mod." +  spell.mod().getSerializedName()));

            line.withColor(spell.spell().color());
            if (selected) line.withStyle(ChatFormatting.BOLD);

            line.append(Component.literal(" " + spell.cost() + " energy").withStyle(ChatFormatting.GRAY));
            line.append(Component.literal(" " + spell.uses() + "/" + StoredSpell.MAX_USES).withStyle(ChatFormatting.DARK_GRAY));

            builder.accept(line);
        }
    }

}
