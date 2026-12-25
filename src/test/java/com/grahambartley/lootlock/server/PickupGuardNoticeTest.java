package com.grahambartley.lootlock.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.lootlock.network.ServerToClientPackets;
import com.grahambartley.lootlock.text.LootLockLang;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

class PickupGuardNoticeTest {
  private static final int FIRST_TICK = 100;
  private static final int WINDOW_END = 140;
  private static final int MINUTES_LATER = 6000;

  private final MinecraftServer server = mock(MinecraftServer.class);
  private final PlayerManager playerManager = mock(PlayerManager.class);
  private final PickupGuard guard = new PickupGuard(mock(ServerPlayerDataManager.class));
  private final List<Notice> notices = new ArrayList<>();
  private MockedStatic<ServerToClientPackets> packets;
  private ServerPlayerEntity player;
  private int now;

  private record Notice(int tick, UUID player, Item item, int count, boolean deleted) {}

  @BeforeAll
  static void bootstrap() {
    SharedConstants.createGameVersion();
    Bootstrap.initialize();
  }

  @BeforeEach
  void setUp() {
    when(server.getPlayerManager()).thenReturn(playerManager);
    when(server.getTicks()).thenAnswer(ignored -> now);
    player = joinedPlayer();
    now = FIRST_TICK;
    packets = mockStatic(ServerToClientPackets.class);
    packets
        .when(() -> ServerToClientPackets.sendBlockedNotice(any(), any(), anyInt(), anyBoolean()))
        .thenAnswer(
            call -> {
              ServerPlayerEntity target = call.getArgument(0);
              notices.add(
                  new Notice(
                      now,
                      target.getUuid(),
                      Registries.ITEM.get(call.<Identifier>getArgument(1)),
                      call.getArgument(2),
                      call.getArgument(3)));
              return true;
            });
  }

  @AfterEach
  void closePackets() {
    packets.close();
  }

  @Test
  void theFirstBlockedStackIsReportedAtOnce() {
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 12), false);

    assertEquals(List.of(notice(FIRST_TICK, Items.BIRCH_LOG, 12, false)), notices);
  }

  @Test
  void aStackBlockedDuringTheCooldownIsReportedWhenItEndsAndNeverAgain() {
    guard.notifyBlocked(player, drop(Items.COBBLESTONE, 1), false);
    now = FIRST_TICK + 5;
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 3), false);
    runTicksUntil(MINUTES_LATER);

    guard.notifyBlocked(player, drop(Items.DIAMOND, 2), false);

    assertEquals(
        List.of(
            notice(FIRST_TICK, Items.COBBLESTONE, 1, false),
            notice(WINDOW_END, Items.BIRCH_LOG, 3, false),
            notice(MINUTES_LATER, Items.DIAMOND, 2, false)),
        notices);
  }

  @Test
  void walkingOffTheOnlyBlockedStackLeavesNothingToReportLater() {
    ItemEntity log = drop(Items.BIRCH_LOG, 1);
    for (; now < FIRST_TICK + 10; now++) {
      guard.notifyBlocked(player, log, false);
      guard.tick(server);
    }

    runTicksUntil(MINUTES_LATER);

    assertEquals(List.of(notice(FIRST_TICK, Items.BIRCH_LOG, 1, false)), notices);
  }

  static Stream<Arguments> heldStacks() {
    return Stream.of(
        Arguments.of("single item", 1), Arguments.of("part stack", 7), Arguments.of("full", 64));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("heldStacks")
  void standingOnOneStackReportsItsRealSizeEachTime(String label, int size) {
    ItemEntity log = drop(Items.BIRCH_LOG, size);
    for (; now < FIRST_TICK + 200; now++) {
      guard.notifyBlocked(player, log, false);
      guard.tick(server);
    }

    assertEquals(
        List.of(size, size, size, size, size), notices.stream().map(Notice::count).toList());
  }

  @Test
  void separateStacksOfOneItemAreAddedUpAndOtherOutcomesStayApart() {
    guard.notifyBlocked(player, drop(Items.DIRT, 1), false);
    now = FIRST_TICK + 1;
    ItemEntity log = drop(Items.BIRCH_LOG, 4);
    guard.notifyBlocked(player, log, false);
    guard.notifyBlocked(player, log, false);
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 5), false);
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 6), true);
    runTicksUntil(WINDOW_END + 1);

    assertEquals(
        List.of(
            notice(FIRST_TICK, Items.DIRT, 1, false),
            notice(WINDOW_END, Items.BIRCH_LOG, 9, false),
            notice(WINDOW_END, Items.BIRCH_LOG, 6, true)),
        notices);
  }

  @Test
  void lateNoticesStartTheirOwnCooldown() {
    guard.notifyBlocked(player, drop(Items.DIRT, 1), false);
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 1), false);
    runTicksUntil(WINDOW_END + 1);
    guard.notifyBlocked(player, drop(Items.DIAMOND, 1), false);
    runTicksUntil(MINUTES_LATER);

    assertEquals(
        List.of(FIRST_TICK, WINDOW_END, WINDOW_END + 40),
        notices.stream().map(Notice::tick).toList());
  }

  @Test
  void playersOverTheSameStackAreEachToldInTheSameTick() {
    ServerPlayerEntity other = joinedPlayer();
    ItemEntity log = drop(Items.BIRCH_LOG, 2);

    guard.notifyBlocked(player, log, false);
    guard.notifyBlocked(other, log, false);

    assertEquals(
        List.of(
            new Notice(FIRST_TICK, player.getUuid(), Items.BIRCH_LOG, 2, false),
            new Notice(FIRST_TICK, other.getUuid(), Items.BIRCH_LOG, 2, false)),
        notices);
  }

  @Test
  void disconnectingDropsWaitingNoticesAndTheCooldown() {
    guard.notifyBlocked(player, drop(Items.DIRT, 1), false);
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 1), false);

    guard.clearNotificationCooldown(player.getUuid());
    runTicksUntil(WINDOW_END + 1);
    guard.notifyBlocked(player, drop(Items.DIAMOND, 1), false);

    assertEquals(
        List.of(
            notice(FIRST_TICK, Items.DIRT, 1, false),
            notice(WINDOW_END + 1, Items.DIAMOND, 1, false)),
        notices);
  }

  @Test
  void aPlayerTheServerNoLongerKnowsIsSkipped() {
    guard.notifyBlocked(player, drop(Items.DIRT, 1), false);
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 1), false);
    when(playerManager.getPlayer(player.getUuid())).thenReturn(null);

    runTicksUntil(MINUTES_LATER);

    assertEquals(List.of(notice(FIRST_TICK, Items.DIRT, 1, false)), notices);
  }

  static Stream<Arguments> chatVerbs() {
    return Stream.of(
        Arguments.of("left", false, LootLockLang.BLOCKED_BLOCKED),
        Arguments.of("deleted", true, LootLockLang.BLOCKED_DELETED));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("chatVerbs")
  void aClientWithoutTheModReadsEachBlockedItemsOwnName(
      String label, boolean deleted, String verbKey) {
    packets
        .when(() -> ServerToClientPackets.sendBlockedNotice(any(), any(), anyInt(), anyBoolean()))
        .thenReturn(false);

    guard.notifyBlocked(player, drop(Items.DIRT, 1), deleted);
    guard.notifyBlocked(player, drop(Items.BIRCH_LOG, 1), deleted);
    runTicksUntil(WINDOW_END + 1);

    verify(player).sendMessage(eq(chatNotice(verbKey, Items.DIRT)), eq(true));
    verify(player).sendMessage(eq(chatNotice(verbKey, Items.BIRCH_LOG)), eq(true));
  }

  private void runTicksUntil(int tick) {
    for (; now < tick; now++) {
      guard.tick(server);
    }
  }

  private Notice notice(int tick, Item item, int count, boolean deleted) {
    return new Notice(tick, player.getUuid(), item, count, deleted);
  }

  private static Text chatNotice(String verbKey, Item item) {
    return Text.translatable(LootLockLang.BLOCKED_CHAT, Text.translatable(verbKey), item.getName());
  }

  private ServerPlayerEntity joinedPlayer() {
    UUID uuid = UUID.randomUUID();
    ServerPlayerEntity joined = mock(ServerPlayerEntity.class);
    when(joined.getUuid()).thenReturn(uuid);
    when(joined.getServer()).thenReturn(server);
    when(playerManager.getPlayer(uuid)).thenReturn(joined);
    return joined;
  }

  private static ItemEntity drop(Item item, int count) {
    ItemEntity entity = mock(ItemEntity.class);
    when(entity.getUuid()).thenReturn(UUID.randomUUID());
    when(entity.getStack()).thenReturn(new ItemStack(item, count));
    return entity;
  }
}
