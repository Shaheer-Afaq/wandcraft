package wandcraft.mod_registerers;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import wandcraft.wand.PlayerMagic;

import static wandcraft.mod_registerers.ModAttachments.MAX_ENERGY;

public class ModEvents {
    public static void initialize(){
        ServerTickEvents.END_SERVER_TICK.register((server) -> {
            if (server.getTickCount() % 3 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()){
                PlayerMagic e = p.getAttachedOrCreate(ModAttachments.PLAYER_MAGIC);
                if (e.energy() < MAX_ENERGY) p.setAttached(ModAttachments.PLAYER_MAGIC, new PlayerMagic(Math.min(e.energy() + 0.5f, MAX_ENERGY), e.cooldown()));
            }
        });
    }
}
