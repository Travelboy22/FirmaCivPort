package dev.travelboy.firmacivport.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Registers this mod's network payloads. Hooked to the mod event bus in {@code Firmaciv}; on
 * NeoForge 1.21 payloads are registered through {@link RegisterPayloadHandlersEvent} instead of the
 * 1.20 Forge SimpleChannel. Currently only {@link ClientBoundBarrelCompartmentUpdatePacket}.
 */
public final class PacketHandler {
    public static void init(RegisterPayloadHandlersEvent event) {
        // "1" is the protocol version; handlers run on the main thread via enqueueWork.
        event.registrar("1").playToClient(ClientBoundBarrelCompartmentUpdatePacket.TYPE,
            ClientBoundBarrelCompartmentUpdatePacket.CODEC,
            (payload, context) -> context.enqueueWork(payload::handle));
    }
}
