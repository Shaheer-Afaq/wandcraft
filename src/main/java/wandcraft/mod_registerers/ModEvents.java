package wandcraft.mod_registerers;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import wandcraft.wand.StoredSpell;
import wandcraft.wand.Wand;
import wandcraft.wand.WandSpells;

import static wandcraft.mod_registerers.ModAttachments.MAX_ENERGY;
import static wandcraft.wand.Wand.castSpell;
import static wandcraft.wand.Wand.setSpells;

public class ModEvents {
    public static void initialize(){
        ServerTickEvents.END_SERVER_TICK.register((server) -> {
            if (server.getTickCount() % 3 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()){
                float energy = p.getAttachedOrCreate(ModAttachments.ENERGY);
                if (energy < MAX_ENERGY) p.setAttached(ModAttachments.ENERGY, Math.min(energy + 0.5f, MAX_ENERGY));
            }
        });

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult)->{
            if (!(player.getItemInHand(hand).getItem() instanceof Wand wand)) return InteractionResult.PASS;
            InteractionResult result = wand.use(level, player, hand);
            if (result == InteractionResult.TRY_WITH_EMPTY_HAND) return InteractionResult.FAIL;
            return result;
        });

    }
}
