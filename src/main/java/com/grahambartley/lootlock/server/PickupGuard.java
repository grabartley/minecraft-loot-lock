package com.grahambartley.lootlock.server;

import com.grahambartley.lootlock.LootLock;
import com.grahambartley.lootlock.api.PickupDecision;
import com.grahambartley.lootlock.data.LootLockPlayerData;
import com.grahambartley.lootlock.data.LootLockProfile;
import com.grahambartley.lootlock.network.ServerToClientPackets;
import com.grahambartley.lootlock.text.LootLockLang;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PickupGuard {
  private static final Logger LOGGER = LoggerFactory.getLogger(PickupGuard.class);
  private static final long NOTIFICATION_COOLDOWN_TICKS = 40;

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
    window.count(itemEntity.getUuid(), key, stack.getCount());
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
      if (player == null || !window.hasUnreported()) {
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
    notices.forEach(
        (key, count) -> {
          if (!ServerToClientPackets.sendBlockedNotice(
              player, key.itemId(), count, key.deleted())) {
            Text verb =
                Text.translatable(
                    key.deleted() ? LootLockLang.BLOCKED_DELETED : LootLockLang.BLOCKED_BLOCKED);
            Text itemName = Registries.ITEM.get(key.itemId()).getName();
            player.sendMessage(Text.translatable(LootLockLang.BLOCKED_CHAT, verb, itemName), true);
          }
          LOGGER.debug(
              "{} {}x{} for player {}",
              key.deleted() ? "Deleted" : "Blocked",
              count,
              key.itemId(),
              player.getUuid());
        });
  }

  private record NoticeKey(Identifier itemId, boolean deleted) {}

  private static final class NoticeWindow {
    private Set<UUID> reportedEntities = Set.of();
    private Set<UUID> unreportedEntities = new HashSet<>();
    private Map<NoticeKey, Integer> unreportedCounts = new LinkedHashMap<>();
    private long openedTick;

    void count(UUID entityUuid, NoticeKey key, int amount) {
      if (reportedEntities.contains(entityUuid) || !unreportedEntities.add(entityUuid)) {
        return;
      }
      unreportedCounts.merge(key, amount, Integer::sum);
    }

    boolean hasEnded(long currentTick) {
      return currentTick - openedTick >= NOTIFICATION_COOLDOWN_TICKS;
    }

    boolean hasUnreported() {
      return !unreportedCounts.isEmpty();
    }

    Map<NoticeKey, Integer> report(long currentTick) {
      Map<NoticeKey, Integer> reported = unreportedCounts;
      reportedEntities = unreportedEntities;
      unreportedEntities = new HashSet<>();
      unreportedCounts = new LinkedHashMap<>();
      openedTick = currentTick;
      return reported;
    }
  }
}
