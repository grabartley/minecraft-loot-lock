package com.grahambartley.lootlock.client.screen.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.grahambartley.lootlock.client.LootLockClient;
import com.grahambartley.lootlock.client.network.ClientMutationSync;
import com.grahambartley.lootlock.data.FilterMode;
import com.grahambartley.lootlock.data.LootLockProfile;
import com.grahambartley.lootlock.data.RejectedItemAction;
import com.grahambartley.lootlock.network.ServerToClientPackets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

class ProfileDropdownTest {
  private static final double RENAME_BUTTON_X = 175;
  private static final double RENAME_BUTTON_Y = 64;

  private final AtomicBoolean panelOpen = new AtomicBoolean(true);
  private final AtomicInteger openChanges = new AtomicInteger();
  private MockedStatic<MinecraftClient> client;
  private ProfileDropdown dropdown;

  @BeforeAll
  static void bootstrap() {
    SharedConstants.createGameVersion();
    Bootstrap.initialize();
  }

  @BeforeEach
  void newDropdown() {
    LootLockClient.getState().clear();
    MinecraftClient game = mock(MinecraftClient.class);
    when(game.getSoundManager()).thenReturn(mock(SoundManager.class));
    client = mockStatic(MinecraftClient.class);
    client.when(MinecraftClient::getInstance).thenReturn(game);
    dropdown = new ProfileDropdown(panelOpen::get, openChanges::incrementAndGet);
    dropdown.setAnchor(10, 40, 240);
  }

  @AfterEach
  void clearState() {
    client.close();
    LootLockClient.getState().clear();
  }

  @ParameterizedTest(name = "active={0} -> tinted={0}")
  @ValueSource(booleans = {true, false})
  void tintWhenActiveOnlyColoursLiveButtons(boolean active) {
    ButtonWidget button = ButtonWidget.builder(Text.literal("X"), b -> {}).build();
    button.active = active;

    ProfileDropdown.tintWhenActive(button, Formatting.RED);

    assertEquals(
        active ? TextColor.fromFormatting(Formatting.RED) : null,
        button.getMessage().getStyle().getColor());
  }

  @Test
  void startsClosed() {
    assertFalse(dropdown.isOpen());
    assertFalse(dropdown.isInlineRenameActive());
  }

  @Test
  void toggleOpensThenClosesAndNotifiesEachTime() {
    dropdown.toggle();
    assertTrue(dropdown.isOpen());

    dropdown.toggle();
    assertFalse(dropdown.isOpen());

    assertEquals(2, openChanges.get());
  }

  @Test
  void emptyDropdownFrameEndsBelowItsTwoFooterButtons() {
    dropdown.open();

    assertEquals(97, dropdown.frameBottom());
  }

  @Test
  void clicksAreIgnoredWhileClosed() {
    assertFalse(dropdown.handleMouseClick(20, 60, 0));
  }

  @Test
  void clicksAreIgnoredWhilePanelIsClosed() {
    dropdown.open();
    panelOpen.set(false);

    assertFalse(dropdown.handleMouseClick(20, 60, 0));
  }

  @Test
  void clickOutsideFrameClosesDropdownAndPassesThrough() {
    dropdown.open();

    assertFalse(dropdown.handleMouseClick(500, 500, 0));
    assertFalse(dropdown.isOpen());
  }

  @ParameterizedTest(name = "press at ({0}, {1}) leaves dropdown open: {2}")
  @CsvSource({"12, 42, true", "500, 500, false", "9, 20, true"})
  void pressOutsideFrameAndToggleClosesDropdown(double mouseX, double mouseY, boolean staysOpen) {
    attachWithToggle();
    dropdown.open();

    dropdown.closeOnClickOutside(mouseX, mouseY);

    assertEquals(staysOpen, dropdown.isOpen());
  }

  @ParameterizedTest(name = "press at ({0}, {1}) saves the typed name: {2}")
  @CsvSource({"500, 500, true", "9, 20, true", "12, 42, false"})
  void pressOutsideFrameCommitsAnActiveRename(double mouseX, double mouseY, boolean commits) {
    syncProfile("Default");
    attachWithToggle();
    dropdown.open();
    dropdown.handleMouseClick(RENAME_BUTTON_X, RENAME_BUTTON_Y, 0);
    assertTrue(dropdown.isInlineRenameActive());
    dropdown.handleInlineRenameChar('x', 0);

    try (MockedStatic<ClientMutationSync> sync = mockStatic(ClientMutationSync.class)) {
      dropdown.closeOnClickOutside(mouseX, mouseY);

      assertEquals(!commits, dropdown.isInlineRenameActive());
      sync.verify(
          () ->
              ClientMutationSync.sendSaveRequest(
                  argThat(request -> request.profile().getName().equals("Defaultx"))),
          times(commits ? 1 : 0));
    }
  }

  @Test
  void clickInsideFrameIsConsumed() {
    dropdown.open();

    assertTrue(dropdown.handleMouseClick(12, 42, 0));
    assertTrue(dropdown.isOpen());
  }

  @Test
  void renameKeysAreIgnoredWithoutActiveRename() {
    assertFalse(dropdown.handleInlineRenameKey(257, 0, 0));
    assertFalse(dropdown.handleInlineRenameChar('a', 0));
  }

  private void attachWithToggle() {
    ButtonWidget toggle =
        ButtonWidget.builder(Text.literal("toggle"), b -> {}).dimensions(0, 10, 200, 20).build();
    dropdown.attach(null, toggle);
  }

  private static void syncProfile(String name) {
    LootLockProfile profile =
        new LootLockProfile(
            UUID.randomUUID(),
            name,
            FilterMode.DENYLIST,
            RejectedItemAction.LEAVE_ON_GROUND,
            true,
            List.of());
    LootLockClient.getState()
        .onAuthoritativeSync(
            new ServerToClientPackets.SyncPayload(
                1, UUID.randomUUID(), 3L, profile.getId(), List.of(profile), true, true));
  }
}
