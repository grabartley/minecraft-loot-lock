package com.grahambartley.lootlock.client.screen.inventory;

import com.grahambartley.lootlock.client.config.ClientSettingsManager;
import com.grahambartley.lootlock.text.LootLockLang;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public enum DeleteConfirmation {
  REQUIRED,
  NOT_REQUIRED;

  public static DeleteConfirmation fromSettings(ClientSettingsManager settingsManager) {
    return settingsManager != null
            && settingsManager.getSettingsCopy().isConfirmBeforeEnablingDelete()
        ? REQUIRED
        : NOT_REQUIRED;
  }

  public static void prompt(Runnable onConfirmed) {
    MinecraftClient client = MinecraftClient.getInstance();
    Screen current = client == null ? null : client.currentScreen;
    if (client == null || current == null) {
      return;
    }
    client.setScreen(
        new ConfirmScreen(
            confirmed -> {
              client.setScreen(current);
              if (confirmed) {
                onConfirmed.run();
              }
            },
            Text.translatable(LootLockLang.CONFIRM_ENABLE_DELETE_TITLE),
            Text.translatable(LootLockLang.CONFIRM_ENABLE_DELETE_BODY)));
  }
}
