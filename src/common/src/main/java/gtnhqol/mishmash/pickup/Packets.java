package gtnhqol.mishmash.pickup;

import gtnhqol.mishmash.Mishmash;
//#if >=1.21.1
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#else
import net.minecraft.network.FriendlyByteBuf;
//#endif

/** The one packet, client to server. The server answers with an ordinary chat message. */
public final class Packets {

    /** Sent on joining: the client's own setting, as a default. */
    public static final int LOGIN = 0;
    /** The player changed their setting in the config screen. */
    public static final int EXPLICIT = 1;
    /** The key: flip what is in force. */
    public static final int TOGGLE = 2;

    private static final String NAME = "pickup_preference";

    private Packets() {
    }

    //#if >=26.1.2
    private static net.minecraft.resources.Identifier id() {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath(Mishmash.MODID, NAME);
    }
    //#elif >=1.21.1
    private static net.minecraft.resources.ResourceLocation id() {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Mishmash.MODID, NAME);
    }
    //#else
    private static net.minecraft.resources.ResourceLocation id() {
        return new net.minecraft.resources.ResourceLocation(Mishmash.MODID, NAME);
    }
    //#endif

    //#if >=1.21.1
    public record SetPreference(int mode, boolean enabled) implements CustomPacketPayload {
        public static final Type<SetPreference> TYPE = new Type<>(id());
        public static final StreamCodec<RegistryFriendlyByteBuf, SetPreference> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SetPreference::mode,
                ByteBufCodecs.BOOL, SetPreference::enabled, SetPreference::new);

        @Override
        public Type<SetPreference> type() {
            return TYPE;
        }
    }
    //#else
    public record SetPreference(int mode, boolean enabled) {
        public static final net.minecraft.resources.ResourceLocation ID = id();

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(mode);
            buf.writeBoolean(enabled);
        }

        public static SetPreference read(FriendlyByteBuf buf) {
            return new SetPreference(buf.readVarInt(), buf.readBoolean());
        }
    }
    //#endif
}
