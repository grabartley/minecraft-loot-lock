package com.grahambartley.lootlock.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.grahambartley.lootlock.LootLock;
import com.grahambartley.lootlock.config.LootLockConfig;
import com.grahambartley.lootlock.data.FilterMode;
import com.grahambartley.lootlock.data.LootLockPlayerData;
import com.grahambartley.lootlock.data.LootLockProfile;
import com.grahambartley.lootlock.data.RejectedItemAction;
import com.grahambartley.lootlock.data.RuleEntry;
import com.grahambartley.lootlock.server.ServerPlayerDataManager;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class ServerToClientPacketsTest {

  @AfterEach
  void resetServerState() {
    LootLock.PLAYER_DATA_MANAGER = null;
    LootLock.SERVER_CONFIG = LootLockConfig.defaults();
  }

  private static <T extends CustomPayload> T roundTrip(
      PacketCodec<PacketByteBuf, T> codec, T payload) {
    PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    codec.encode(buf, payload);
    return codec.decode(buf);
  }

  @Test
  void syncPayloadRoundTripsFullPlayerSnapshot() {
    UUID playerId = UUID.randomUUID();
    UUID profileId = UUID.randomUUID();
    LootLockProfile profile =
        new LootLockProfile(
            profileId,
            "Mining",
            FilterMode.DENYLIST,
            RejectedItemAction.DELETE,
            true,
            List.of(new RuleEntry("minecraft:cobblestone"), new RuleEntry("minecraft:gravel")));
    LootLockPlayerData data = LootLockPlayerData.createDefault(playerId);
    data.setActiveProfileId(profileId);
    data.setProfiles(List.of(profile));
    data.setClientCanEdit(false);
    data.setRevision(42L);

    ServerToClientPackets.SyncPayload decoded =
        roundTrip(
            ServerToClientPackets.SyncPayload.CODEC, ServerToClientPackets.syncPayloadOf(data));

    assertEquals(data.getSchemaVersion(), decoded.schemaVersion());
    assertEquals(playerId, decoded.playerUuid());
    assertEquals(42L, decoded.revision());
    assertEquals(profileId, decoded.activeProfileId());
    assertEquals(1, decoded.profiles().size());

    LootLockProfile decodedProfile = decoded.profiles().get(0);
    assertEquals("Mining", decodedProfile.getName());
    assertEquals(FilterMode.DENYLIST, decodedProfile.getMode());
    assertEquals(RejectedItemAction.DELETE, decodedProfile.getRejectedItemAction());
    assertEquals(2, decodedProfile.getRules().size());
    assertEquals("minecraft:cobblestone", decodedProfile.getRules().get(0).itemId());

    assertFalse(decoded.clientCanEdit());
    assertTrue(decoded.allowDeleteRejectedItems());
  }

  @Test
  void syncPayloadRoundTripsExplicitPolicyValue() {
    LootLockPlayerData data = LootLockPlayerData.createDefault(UUID.randomUUID());

    ServerToClientPackets.SyncPayload decoded =
        roundTrip(
            ServerToClientPackets.SyncPayload.CODEC,
            ServerToClientPackets.syncPayloadOf(data, true, false));

    assertFalse(decoded.allowDeleteRejectedItems());
  }

  @Test
  void syncPayloadRoundTripsEmptyRuleList() {
    UUID playerId = UUID.randomUUID();
    UUID profileId = UUID.randomUUID();
    LootLockProfile profile =
        new LootLockProfile(
            profileId,
            "EmptyRules",
            FilterMode.ALLOWLIST,
            RejectedItemAction.LEAVE_ON_GROUND,
            true,
            List.of());
    LootLockPlayerData data = LootLockPlayerData.createDefault(playerId);
    data.setActiveProfileId(profileId);
    data.setProfiles(List.of(profile));
    data.setRevision(7L);

    ServerToClientPackets.SyncPayload decoded =
        roundTrip(
            ServerToClientPackets.SyncPayload.CODEC, ServerToClientPackets.syncPayloadOf(data));

    assertEquals(1, decoded.profiles().size());
    assertEquals("EmptyRules", decoded.profiles().get(0).getName());
    assertEquals(0, decoded.profiles().get(0).getRules().size());
  }

  @Test
  void syncPayloadRoundTripsNullActiveProfileId() {
    LootLockPlayerData data = LootLockPlayerData.createDefault(UUID.randomUUID());
    data.setActiveProfileId(null);
    data.setRevision(3L);

    ServerToClientPackets.SyncPayload decoded =
        roundTrip(
            ServerToClientPackets.SyncPayload.CODEC, ServerToClientPackets.syncPayloadOf(data));

    assertNull(decoded.activeProfileId());
    assertEquals(1, decoded.profiles().size());
  }

  @Test
  void syncPayloadRejectsOutOfBoundsProfileCount() {
    PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    buf.writeVarInt(LootLockPlayerData.CURRENT_SCHEMA_VERSION);
    buf.writeUuid(UUID.randomUUID());
    buf.writeVarLong(1L);
    buf.writeBoolean(false);
    buf.writeVarInt(PacketLimits.MAX_PROFILES + 1);

    assertThrows(DecoderException.class, () -> ServerToClientPackets.SyncPayload.CODEC.decode(buf));
  }

  @Test
  void blockedNoticePayloadRoundTrips() {
    Identifier itemId = Identifier.of("minecraft", "wheat_seeds");

    ServerToClientPackets.BlockedNoticePayload decoded =
        roundTrip(
            ServerToClientPackets.BlockedNoticePayload.CODEC,
            new ServerToClientPackets.BlockedNoticePayload(itemId, 16, false));

    assertEquals(itemId, decoded.itemId());
    assertEquals(16, decoded.count());
    assertFalse(decoded.deleted());
  }

  @Test
  void syncToAllSendsEveryConnectedPlayerTheirOwnData() {
    MinecraftServer server = mock(MinecraftServer.class);
    PlayerManager playerManager = mock(PlayerManager.class);
    ServerPlayerDataManager dataManager = mock(ServerPlayerDataManager.class);
    ServerPlayerEntity first = connectedPlayer(server);
    ServerPlayerEntity second = connectedPlayer(server);
    LootLockPlayerData firstData = LootLockPlayerData.createDefault(UUID.randomUUID());
    LootLockPlayerData secondData = LootLockPlayerData.createDefault(UUID.randomUUID());
    when(server.getPlayerManager()).thenReturn(playerManager);
    when(playerManager.getPlayerList()).thenReturn(List.of(first, second));
    when(dataManager.get(first)).thenReturn(firstData);
    when(dataManager.get(second)).thenReturn(secondData);
    LootLock.PLAYER_DATA_MANAGER = dataManager;
    LootLock.SERVER_CONFIG = new LootLockConfig(false);

    try (MockedStatic<ServerPlayNetworking> networking = mockStatic(ServerPlayNetworking.class)) {
      networking
          .when(
              () ->
                  ServerPlayNetworking.canSend(
                      any(ServerPlayerEntity.class), eq(ServerToClientPackets.SyncPayload.ID)))
          .thenReturn(true);

      ServerToClientPackets.sendAuthoritativeSyncToAll(server);

      networking.verify(
          () ->
              ServerPlayNetworking.send(
                  first, ServerToClientPackets.syncPayloadOf(firstData, true, false)));
      networking.verify(
          () ->
              ServerPlayNetworking.send(
                  second, ServerToClientPackets.syncPayloadOf(secondData, true, false)));
    }
  }

  private static ServerPlayerEntity connectedPlayer(MinecraftServer server) {
    ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    ServerWorld world = mock(ServerWorld.class);
    when(player.getServer()).thenReturn(server);
    when(player.getServerWorld()).thenReturn(world);
    when(world.getPlayers()).thenReturn(List.of(player));
    return player;
  }
}
