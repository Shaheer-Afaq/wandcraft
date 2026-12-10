package wandcraft.casting.data;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import wandcraft.spells.Spell;

public record DomeData(float radius, int color, Spell spell, long startTick, int duration, float fadeIn, float fadeOut) {
    public static final StreamCodec<ByteBuf, DomeData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, DomeData::radius,
            ByteBufCodecs.INT, DomeData::color,
            ByteBufCodecs.fromCodec(Spell.CODEC), DomeData::spell,
            ByteBufCodecs.LONG, DomeData::startTick,
            ByteBufCodecs.INT, DomeData::duration,
            ByteBufCodecs.FLOAT, DomeData::fadeIn,
            ByteBufCodecs.FLOAT, DomeData::fadeOut,
            DomeData::new
    );
}
