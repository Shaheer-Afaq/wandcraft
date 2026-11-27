package wandcraft.mod_registerers;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import wandcraft.Wandcraft;
import wandcraft.wand.PlayerMagic;

public class ModAttachments {
    public static final float MAX_ENERGY = 100f;
    public static final int MAX_COOLDOWN = 60;

    public static final AttachmentType<PlayerMagic> PLAYER_MAGIC = AttachmentRegistry.create(
            Wandcraft.id("example_string_attachment"),
            builder -> builder
                    .initializer(()->new PlayerMagic(MAX_ENERGY, 0))
                    .persistent(PlayerMagic.CODEC)
                    .syncWith(PlayerMagic.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
                    .copyOnDeath()
    );

    public static void initialize(){}

}
