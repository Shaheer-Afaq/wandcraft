package wandcraft.wand;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import wandcraft.mod_registerers.ModAttachments;

import static wandcraft.mod_registerers.ModAttachments.PLAYER_MAGIC;

public record PlayerMagic(float energy, long cooldown){
    public static final Codec<PlayerMagic> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("energy").forGetter(PlayerMagic::energy),
            Codec.LONG.fieldOf("cooldown").forGetter(PlayerMagic::cooldown)
    ).apply(i, PlayerMagic::new));

    public static final StreamCodec<ByteBuf, PlayerMagic> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, PlayerMagic::energy,
            ByteBufCodecs.LONG, PlayerMagic::cooldown,
            PlayerMagic::new
    );

    public static boolean spendEnergy(Player player, float cost, ItemStack stack){
        if (getEnergy(player) < cost || player.getCooldowns().isOnCooldown(stack)) return false;
        player.setAttached(PLAYER_MAGIC, new PlayerMagic(getEnergy(player) - cost, player.level().getGameTime() + ModAttachments.MAX_COOLDOWN));
        return true;
    }

    public static float getEnergy(Player player){
        return player.getAttachedOrCreate(PLAYER_MAGIC).energy();
    }

    public static long getCooldownLeft(Player player){
        long currentTime = player.level().getGameTime();
        long cooldown = player.getAttachedOrCreate(PLAYER_MAGIC).cooldown();
        return (cooldown > currentTime)? cooldown - currentTime : 0;
    }
}