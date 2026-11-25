package wandcraft.mod_registerers;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

public class ModEvents {
    public static void initialize(){
        ServerTickEvents.END_SERVER_TICK.register((server) -> {
            if (server.getTickCount() % 10 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()){
                float e = p.getAttachedOrCreate(ModAttachments.ENERGY);
                if (e < ModAttachments.MAX_ENERGY) p.setAttached(ModAttachments.ENERGY, Math.min(e + 0.5f, ModAttachments.MAX_ENERGY));
            }
        });
    }
}
