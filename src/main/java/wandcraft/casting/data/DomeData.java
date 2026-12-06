package wandcraft.casting.data;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DomeData(float radius, int color) {
    public static final StreamCodec<ByteBuf, DomeData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, DomeData::radius,
            ByteBufCodecs.INT, DomeData::color,
            DomeData::new
    );
}
