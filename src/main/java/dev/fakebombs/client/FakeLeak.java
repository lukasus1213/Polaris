package dev.fakebombs.client;

import java.util.UUID;

public record FakeLeak(UUID playerId, String playerName, String fakeIp) {
    public static FakeLeak create(UUID id, String name, int sequence) {
        // RFC 5737 TEST-NET-1 documentation range; not a real player's address.
        int lastOctet = 1 + Math.floorMod(sequence, 253);
        return new FakeLeak(id, name, "192.0.2." + lastOctet);
    }
}
