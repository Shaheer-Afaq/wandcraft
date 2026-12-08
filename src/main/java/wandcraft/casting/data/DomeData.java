package wandcraft.casting.data;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DomeData(float radius, int color, long startTick, int duration) {
    public static final StreamCodec<ByteBuf, DomeData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, DomeData::radius,
            ByteBufCodecs.INT, DomeData::color,
            ByteBufCodecs.LONG, DomeData::startTick,
            ByteBufCodecs.INT, DomeData::duration,
            DomeData::new
    );
}
