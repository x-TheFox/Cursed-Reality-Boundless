package io.github.xthefox.crb.net;

import io.github.xthefox.crb.CRB;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

/** A menu snapshot. The server checks availability again when the command arrives. */
public record RosterPayload(List<Card> cards) implements CustomPacketPayload {
    public record Card(ResourceLocation id, ResourceLocation technique, String name, int energy, boolean available) {}
    public static final Type<RosterPayload> TYPE = new Type<>(CRB.id("roster"));
    public static final StreamCodec<FriendlyByteBuf, RosterPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeCollection(p.cards(), (b, c) -> {
                b.writeResourceLocation(c.id());
                b.writeResourceLocation(c.technique());
                b.writeUtf(c.name(), 128);
                b.writeVarInt(c.energy());
                b.writeBoolean(c.available());
            }), b -> new RosterPayload(b.readList(in -> new Card(in.readResourceLocation(),
                    in.readResourceLocation(), in.readUtf(128), in.readVarInt(), in.readBoolean()))));

    @Override public Type<RosterPayload> type() { return TYPE; }
}
