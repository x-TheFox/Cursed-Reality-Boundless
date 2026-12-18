package io.github.xthefox.crb.net;

import io.github.xthefox.crb.CRB;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The current profile already travels in SorcererSyncPayload. */
public record StatsPayload() implements CustomPacketPayload {
    public static final StatsPayload OPEN = new StatsPayload();
    public static final Type<StatsPayload> TYPE = new Type<>(CRB.id("stats"));
    public static final StreamCodec<FriendlyByteBuf, StatsPayload> CODEC = StreamCodec.unit(OPEN);
    @Override public Type<StatsPayload> type() { return TYPE; }
}
