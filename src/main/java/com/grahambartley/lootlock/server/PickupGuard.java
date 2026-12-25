package com.grahambartley.lootlock.server;

import com.grahambartley.lootlock.LootLock;
import com.grahambartley.lootlock.api.PickupDecision;
import com.grahambartley.lootlock.data.LootLockPlayerData;
import com.grahambartley.lootlock.data.LootLockProfile;
import com.grahambartley.lootlock.network.ServerToClientPackets;
import com.grahambartley.lootlock.text.LootLockLang;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PickupGuard {
  private static final Logger LOGGER = LoggerFactory.getLogger(PickupGuard.class);
  private static final long NOTIFICATION_COOLDOWN_TICKS = 40;
  private static final int MAX_NAMED_ITEMS = 3;
  private static final String VANILLA_AND_MORE = "container.shulkerBox.more";

  private final ServerPlayerDataManager playerDataManager;
  private final Map<UUID, NoticeWindow> noticeWindows = new HashMap<>();

  public PickupGuard(ServerPlayerDataManager playerDataManager) {
    this.playerDataManager = playerDataManager;
  }

  public PickupDecision evaluate(ServerPlayerEntity player, ItemStack stack) {
    Identifier itemId = Registries.ITEM.getId(stack.getItem());
    return evaluate(player.getUuid(), itemId);
  }

  public PickupDecision evaluate(UUID playerUuid, Identifier itemId) {
    LootLockPlayerData playerData = playerDataManager.getOrLoad(playerUuid);
    LootLockProfile activeProfile = playerData.getActiveProfile().orElse(null);

    if (activeProfile == null || !activeProfile.isEnabled()) {
      return PickupDecision.ALLOW;
    }

    PickupDecision decision = activeProfile.evaluate(itemId);
    if (!LootLock.SERVER_CONFIG.allowDeleteRejectedItems()
        && decision == PickupDecision.REJECT_DELETE) {
      return PickupDecision.REJECT_LEAVE;
    }
    return decision;
  }

  public void notifyBlocked(ServerPlayerEntity player, ItemEntity itemEntity, boolean deleted) {
    ItemStack stack = itemEntity.getStack();
    NoticeKey key = new NoticeKey(Registries.ITEM.getId(stack.getItem()), deleted);
    UUID playerUuid = player.getUuid();

    boolean opensWindow = !noticeWindows.containsKey(playerUuid);
    NoticeWindow window = noticeWindows.computeIfAbsent(playerUuid, ignored -> new NoticeWindow());
    window.add(itemEntity.getUuid(), new BlockedStack(key, stack.getCount()));
    if (opensWindow) {
      sendNotices(player, window.report(player.getServer().getTicks()));
    }
  }

  public void tick(MinecraftServer server) {
    long currentTick = server.getTicks();
    Iterator<Map.Entry<UUID, NoticeWindow>> windows = noticeWindows.entrySet().iterator();
    while (windows.hasNext()) {
      Map.Entry<UUID, NoticeWindow> entry = windows.next();
      NoticeWindow window = entry.getValue();
      if (!window.hasEnded(currentTick)) {
        continue;
      }
      ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
      if (player == null || !window.hasWaiting()) {
        windows.remove();
        continue;
      }
      sendNotices(player, window.report(currentTick));
    }
  }

  public void clearNotificationCooldown(UUID playerUuid) {
    noticeWindows.remove(playerUuid);
  }

  private static void sendNotices(ServerPlayerEntity player, Map<NoticeKey, Integer> notices) {
    List<NoticeKey> withoutToast = new ArrayList<>();
    notices.forEach(
        (key, count) -> {
          if (!ServerToClientPackets.sendBlockedNotice(
              player, key.itemId(), count, key.deleted())) {
            withoutToast.add(key);
          }
          LOGGER.debug(
              "{} {}x{} for player {}",
              key.deleted() ? "Deleted" : "Blocked",
              count,
              key.itemId(),
              player.getUuid());
        });
    if (!withoutToast.isEmpty()) {
      player.sendMessage(actionBarMessage(withoutToast), true);
    }
  }

  private static Text actionBarMessage(List<NoticeKey> notices) {
    NoticeKey first = notices.getFirst();
    MutableText message =
        readableWithoutTheMod(LootLockLang.BLOCKED_CHAT, verb(first), itemName(first));
    int named = Math.min(notices.size(), MAX_NAMED_ITEMS);
    for (int i = 1; i < named; i++) {
      NoticeKey notice = notices.get(i);
      message.append(", ");
      if (notice.deleted() != notices.get(i - 1).deleted()) {
        message.append(verb(notice)).append(" ");
      }
      message.append(itemName(notice));
    }
    if (named < notices.size()) {
      message.append(" ").append(Text.translatable(VANILLA_AND_MORE, notices.size() - named));
    }
    return message;
  }

  private static Text verb(NoticeKey notice) {
    return readableWithoutTheMod(
        notice.deleted() ? LootLockLang.BLOCKED_DELETED : LootLockLang.BLOCKED_BLOCKED);
  }

  private static Text itemName(NoticeKey notice) {
    return Registries.ITEM.get(notice.itemId()).getName();
  }

  private static MutableText readableWithoutTheMod(String key, Object... args) {
    return Text.translatableWithFallback(key, Language.getInstance().get(key), args);
  }

  private record NoticeKey(Identifier itemId, boolean deleted) {}

  private record BlockedStack(NoticeKey key, int count) {}

  private static final class NoticeWindow {
    private final Map<UUID, NoticeKey> reported = new HashMap<>();
    private final Map<UUID, BlockedStack> waiting = new LinkedHashMap<>();
    private long openedTick;

    void add(UUID entityUuid, BlockedStack stack) {
      if (!stack.key().equals(reported.get(entityUuid))) {
        waiting.put(entityUuid, stack);
      }
    }

    boolean hasEnded(long currentTick) {
      return currentTick - openedTick >= NOTIFICATION_COOLDOWN_TICKS;
    }

    boolean hasWaiting() {
      return !waiting.isEmpty();
    }

    Map<NoticeKey, Integer> report(long currentTick) {
      Map<NoticeKey, Integer> counts = new LinkedHashMap<>();
      reported.clear();
      waiting.forEach(
          (entityUuid, stack) -> {
            counts.merge(stack.key(), stack.count(), Integer::sum);
            reported.put(entityUuid, stack.key());
          });
      waiting.clear();
      openedTick = currentTick;
      return counts;
    }
  }
}
