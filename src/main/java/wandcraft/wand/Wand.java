package wandcraft.wand;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.mod_registerers.ModComponents;

import java.util.List;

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
        WandSpells spells = stack.getOrDefault(ModComponents.WAND_SPELLS,  WandSpells.EMPTY);

        if (player.isShiftKeyDown()){
            if (spells.current() == null) return InteractionResult.FAIL;
            if (!level.isClientSide()) setSpells(stack, spells.next());
            return InteractionResult.SUCCESS;
        }

        StoredSpell spell = spells.current();

        if (spell == null || !PlayerMagic.spendEnergy(player, spell.cost(), stack)) return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (player instanceof ServerPlayer serverPlayer) {
            CastContext ctx = new CastContext(serverPlayer);
            spell.mod().modifier().modify(ctx);
            spell.type().delivery().deliver(ctx, target -> spell.spell().effect().apply(ctx, target));

            level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.TRIAL_SPAWNER_OMINOUS_ACTIVATE, SoundSource.PLAYERS);

            serverPlayer.getCooldowns().addCooldown(stack, ModAttachments.MAX_COOLDOWN);
        };
        return InteractionResult.SUCCESS;
    }


}
