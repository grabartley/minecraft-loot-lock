package com.grahambartley.lootlock.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.lootlock.network.ServerToClientPackets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

class PickupGuardNoticeTest {
  private static final int FIRST_TICK = 100;
  private static final int WINDOW_END = 140;
  private static final int MINUTES_LATER = 6000;

  private static final Language CLIENT_LANGUAGE = Language.getInstance();
  private static final Language SERVER_LANGUAGE =
      new Language() {
        private final Map<String, String> modWords =
            Map.of(
                "loot-lock.blocked.chat", "[LootLock] %s %s",
                "loot-lock.blocked.blocked", "Blocked",
                "loot-lock.blocked.deleted", "Deleted");

        @Override
        public String get(String key, String fallback) {
          return modWords.getOrDefault(key, CLIENT_LANGUAGE.get(key, fallback));
        }

        @Override
        public boolean hasTranslation(String key) {
          return modWords.containsKey(key) || CLIENT_LANGUAGE.hasTranslation(key);
        }

        @Override
        public boolean isRightToLeft() {
          return false;
        }

        @Override
        public OrderedText reorder(StringVisitable text) {
          return CLIENT_LANGUAGE.reorder(text);
        }
      };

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
  void restore() {
    Language.setInstance(CLIENT_LANGUAGE);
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

  static Stream<Arguments> outcomesOfOneStack() {
    return Stream.of(
        Arguments.of("left then deleted", false, true),
        Arguments.of("deleted then left", true, false));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("outcomesOfOneStack")
  void aStackWhoseOutcomeChangesIsReportedAgain(String label, boolean before, boolean after) {
    ItemEntity log = drop(Items.BIRCH_LOG, 3);
    guard.notifyBlocked(player, log, before);
    now = FIRST_TICK + 5;
    guard.notifyBlocked(player, log, after);
    runTicksUntil(MINUTES_LATER);

    assertEquals(
        List.of(
            notice(FIRST_TICK, Items.BIRCH_LOG, 3, before),
            notice(WINDOW_END, Items.BIRCH_LOG, 3, after)),
        notices);
  }

  @Test
  void aStackThatGrowsWhileWaitingIsReportedAtItsLatestSize() {
    guard.notifyBlocked(player, drop(Items.DIRT, 1), false);
    ItemEntity log = drop(Items.BIRCH_LOG, 3);
    guard.notifyBlocked(player, log, false);
    when(log.getStack()).thenReturn(new ItemStack(Items.BIRCH_LOG, 8));
    guard.notifyBlocked(player, log, false);
    runTicksUntil(WINDOW_END + 1);

    assertEquals(notice(WINDOW_END, Items.BIRCH_LOG, 8, false), notices.getLast());
  }

  static Stream<Arguments> actionBarMessages() {
    return Stream.of(
        Arguments.of("one left", List.of(Items.DIRT), List.of(), "[LootLock] Blocked Dirt"),
        Arguments.of("one deleted", List.of(), List.of(Items.DIRT), "[LootLock] Deleted Dirt"),
        Arguments.of(
            "three left",
            List.of(Items.DIRT, Items.BIRCH_LOG, Items.DIAMOND),
            List.of(),
            "[LootLock] Blocked Dirt, Birch Log, Diamond"),
        Arguments.of(
            "left and deleted",
            List.of(Items.DIRT),
            List.of(Items.BIRCH_LOG, Items.DIAMOND),
            "[LootLock] Blocked Dirt, Deleted Birch Log, Diamond"),
        Arguments.of(
            "more than fit",
            List.of(Items.DIRT, Items.BIRCH_LOG, Items.DIAMOND, Items.STICK, Items.APPLE),
            List.of(),
            "[LootLock] Blocked Dirt, Birch Log, Diamond and 2 more..."));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("actionBarMessages")
  void aClientWithoutTheModGetsOneReadableMessagePerReport(
      String label, List<Item> left, List<Item> deleted, String expected) {
    packets
        .when(() -> ServerToClientPackets.sendBlockedNotice(any(), any(), anyInt(), anyBoolean()))
        .thenReturn(false);
    Language.setInstance(SERVER_LANGUAGE);
    guard.notifyBlocked(player, drop(Items.COBBLESTONE, 1), false);
    left.forEach(item -> guard.notifyBlocked(player, drop(item, 1), false));
    deleted.forEach(item -> guard.notifyBlocked(player, drop(item, 1), true));
    runTicksUntil(WINDOW_END + 1);

    ArgumentCaptor<Text> messages = ArgumentCaptor.forClass(Text.class);
    verify(player, times(2)).sendMessage(messages.capture(), eq(true));
    Language.setInstance(CLIENT_LANGUAGE);
    assertEquals(
        List.of("[LootLock] Blocked Cobblestone", expected),
        messages.getAllValues().stream().map(Text::getString).toList());
  }

  private void runTicksUntil(int tick) {
    for (; now < tick; now++) {
      guard.tick(server);
    }
  }

  private Notice notice(int tick, Item item, int count, boolean deleted) {
    return new Notice(tick, player.getUuid(), item, count, deleted);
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
