package com.grahambartley.lootlock.client.screen.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.lootlock.client.config.ClientSettings;
import com.grahambartley.lootlock.client.config.ClientSettingsManager;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeleteConfirmationTest {

  @ParameterizedTest(name = "confirm before deleting = {0} -> {1}")
  @CsvSource({"true, REQUIRED", "false, NOT_REQUIRED"})
  void followsTheConfirmBeforeDeletingSetting(
      boolean confirmBeforeDeleting, DeleteConfirmation expected, @TempDir Path tempDir) {
    ClientSettingsManager manager =
        new ClientSettingsManager(tempDir.resolve("loot-lock-client.json"));
    ClientSettings settings = manager.getSettingsCopy();
    settings.setConfirmBeforeEnablingDelete(confirmBeforeDeleting);
    manager.replaceAndSave(settings);

    assertEquals(expected, DeleteConfirmation.fromSettings(manager));
  }

  @Test
  void isNotRequiredBeforeSettingsExist() {
    assertEquals(DeleteConfirmation.NOT_REQUIRED, DeleteConfirmation.fromSettings(null));
  }
}
