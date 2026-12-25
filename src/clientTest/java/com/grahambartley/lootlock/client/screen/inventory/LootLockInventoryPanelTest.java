package com.grahambartley.lootlock.client.screen.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.grahambartley.lootlock.client.LootLockClient;
import com.grahambartley.lootlock.data.FilterMode;
import com.grahambartley.lootlock.data.LootLockProfile;
import com.grahambartley.lootlock.data.RejectedItemAction;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;
import java.util.stream.Stream;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.text.Text;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

class LootLockInventoryPanelTest {
  private static final double DROPDOWN_TITLE_X = 45;
  private static final double DROPDOWN_TITLE_Y = 75;

  private LongSupplier originalClock;
  private AtomicLong now;
  private LootLockInventoryPanel panel;

  @BeforeAll
  static void bootstrap() {
    SharedConstants.createGameVersion();
    Bootstrap.initialize();
  }

  @BeforeEach
  void swapStaticsAndPanel() {
    originalClock = LootLockInventoryPanel.clockMillis;
    now = new AtomicLong(1000L);
    LootLockInventoryPanel.clockMillis = now::get;
    LootLockClient.getState().clear();
    panel = new LootLockInventoryPanel();
  }

  @AfterEach
  void restoreStatics() {
    LootLockInventoryPanel.clockMillis = originalClock;
    LootLockClient.getState().clear();
  }

  @Test
  void dropArmedDefaultsToFalse() {
    assertFalse(panel.isDropArmed());
  }

  @ParameterizedTest(name = "setDropArmed({0}) reflects in isDropArmed")
  @ValueSource(booleans = {true, false})
  void setDropArmedPropagatesValue(boolean state) {
    panel.setDropArmed(state);

    assertEquals(state, panel.isDropArmed());
  }

  @Test
  void setDropArmedClearsAfterPreviouslyArmed() {
    panel.setDropArmed(true);
    panel.setDropArmed(false);

    assertFalse(panel.isDropArmed());
  }

  @Test
  void flashIsInactiveBeforeAnyDrop() {
    assertFalse(panel.isFlashActive());
    assertEquals(1f, panel.flashProgress());
  }

  @Test
  void flashDropSuccessActivatesFlash() {
    panel.flashDropSuccess();

    assertTrue(panel.isFlashActive());
    assertEquals(0f, panel.flashProgress());
  }

  @Test
  void flashProgressAdvancesLinearlyOverDuration() {
    panel.flashDropSuccess();
    now.addAndGet(LootLockInventoryPanel.FLASH_DURATION_MILLIS / 2);

    assertEquals(0.5f, panel.flashProgress(), 0.001f);
  }

  @Test
  void flashClearsExactlyAtDurationEnd() {
    panel.flashDropSuccess();
    now.addAndGet(LootLockInventoryPanel.FLASH_DURATION_MILLIS);

    assertFalse(panel.isFlashActive());
    assertEquals(1f, panel.flashProgress());
  }

  @Test
  void flashClearsAfterDurationOverrun() {
    panel.flashDropSuccess();
    now.addAndGet(LootLockInventoryPanel.FLASH_DURATION_MILLIS + 250L);

    assertFalse(panel.isFlashActive());
  }

  @Test
  void backToBackFlashesResetTheTimer() {
    panel.flashDropSuccess();
    now.addAndGet(LootLockInventoryPanel.FLASH_DURATION_MILLIS - 50L);
    panel.flashDropSuccess();
    now.addAndGet(50L);

    assertTrue(panel.isFlashActive());
    assertEquals(50f / LootLockInventoryPanel.FLASH_DURATION_MILLIS, panel.flashProgress(), 0.001f);
  }

  @Test
  void closedButtonDropSequenceLeavesPanelOpenOnRulesWithFlashActive() {
    panel.setOpen(false);

    panel.setOpen(true);
    panel.setTab(PanelTab.RULES);
    panel.clearRulesSearch();
    panel.flashDropSuccess();

    assertTrue(panel.isOpen());
    assertEquals(PanelTab.RULES, panel.getActiveTab());
    assertTrue(panel.isFlashActive());
  }

  @Test
  void clientPrefsModeAttachOmitsPerWorldWidgets() {
    panel.setClientPrefsMode(true);
    List<ClickableWidget> collected = new ArrayList<>();

    panel.attach(null, 0, 0, collected::add);

    assertFalse(
        collected.stream().anyMatch(w -> w instanceof ProfilePill),
        "ProfilePill should not be created in client-prefs mode");
    assertFalse(
        collected.stream().anyMatch(w -> w instanceof SegmentedButton),
        "SegmentedButton (mode/action) should not be created in client-prefs mode");
    assertFalse(
        collected.stream().anyMatch(w -> w instanceof PanelTabButton),
        "PanelTabButton (tab row) should not be created in client-prefs mode");
    for (ClickableWidget widget : collected) {
      assertTrue(
          widget instanceof OnOffButton,
          "Only notification + safety switches should remain, got "
              + widget.getClass().getSimpleName());
    }
    assertEquals(
        4,
        collected.size(),
        "Expected 3 notification switches + 1 safety switch in client-prefs mode");
  }

  @Test
  void attachRecordsPanelOrigin() {
    panel.setClientPrefsMode(true);

    panel.attach(null, 37, 52, w -> {});

    assertEquals(37, panel.getPanelX());
    assertEquals(52, panel.getPanelY());
  }

  @Test
  void setClientPrefsModeAfterAttachThrows() {
    panel.setClientPrefsMode(true);
    panel.attach(null, 0, 0, w -> {});

    assertThrows(IllegalStateException.class, () -> panel.setClientPrefsMode(false));
  }

  @Test
  void inlineRenameInactiveByDefault() {
    assertFalse(panel.isInlineRenameActive());
  }

  @ParameterizedTest(
      name = "handleInlineRenameKey(keyCode={0}) returns false when no rename is active")
  @ValueSource(ints = {69, 257, 256, 263, 259})
  void handleInlineRenameKeyReturnsFalseWhenInactive(int keyCode) {
    assertFalse(panel.handleInlineRenameKey(keyCode, 0, 0));
  }

  @Test
  void handleInlineRenameCharReturnsFalseWhenInactive() {
    assertFalse(panel.handleInlineRenameChar('e', 0));
  }

  @ParameterizedTest(name = "button {0} outside both keeps search focus: {1}")
  @CsvSource({"0, false", "1, true"})
  void clickOutsideClosesDropdownAndReleasesSearchOnLeftClick(int button, boolean keepsSearch) {
    MinecraftClient game = mock(MinecraftClient.class);
    when(game.getSoundManager()).thenReturn(mock(SoundManager.class));
    try (MockedStatic<MinecraftClient> client = mockStatic(MinecraftClient.class)) {
      client.when(MinecraftClient::getInstance).thenReturn(game);
      Screen host = new Screen(Text.empty()) {};
      List<ClickableWidget> widgets = new ArrayList<>();
      panel.attach(host, 0, 0, widgets::add);
      panel.setTab(PanelTab.RULES);
      panel.setOpen(true);
      ProfilePill pill = firstOf(widgets, ProfilePill.class);
      pill.onClick(pill.getX(), pill.getY());
      host.setFocused(firstOf(widgets, TextFieldWidget.class));
      assertTrue(panel.handleDropdownMouseClick(DROPDOWN_TITLE_X, DROPDOWN_TITLE_Y, 0));
      assertTrue(panel.isSearchFieldFocused());

      panel.releaseTextFocusOnClickOutside(host, 900, 900, button);

      assertFalse(panel.handleDropdownMouseClick(DROPDOWN_TITLE_X, DROPDOWN_TITLE_Y, 0));
      assertEquals(keepsSearch, panel.isSearchFieldFocused());
    }
  }

  private static <T extends ClickableWidget> T firstOf(
      List<ClickableWidget> widgets, Class<T> type) {
    return widgets.stream().filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
  }

  static Stream<Arguments> summaryAccentCases() {
    return Stream.of(
        Arguments.of("disabled overrides profile", false, FilterMode.ALLOWLIST, Palette.LEAVE),
        Arguments.of("no active profile", true, null, Palette.SLOT_LO),
        Arguments.of("allowlist", true, FilterMode.ALLOWLIST, Palette.ALLOW),
        Arguments.of("denylist", true, FilterMode.DENYLIST, Palette.DENY));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("summaryAccentCases")
  void summaryAccentFollowsEnabledStateAndMode(
      String label, boolean enabled, FilterMode mode, int expected) {
    LootLockProfile profile = mode == null ? null : newProfile(mode);

    assertEquals(expected, LootLockInventoryPanel.summaryAccent(enabled, profile));
  }

  static Stream<Arguments> blendCases() {
    return Stream.of(
        Arguments.of(0f, 0xFF000000, 0xFFFFFFFF, 0xFF000000),
        Arguments.of(1f, 0xFF000000, 0xFFFFFFFF, 0xFFFFFFFF),
        Arguments.of(0.5f, 0xFF000000, 0xFFFFFFFF, 0xFF7F7F7F),
        Arguments.of(0.5f, 0x00204060, 0xFF204060, 0x7F204060));
  }

  @ParameterizedTest(name = "blend(0x{1}, 0x{2}, {0})")
  @MethodSource("blendCases")
  void blendArgbInterpolatesEachChannel(float t, int from, int to, int expected) {
    assertEquals(expected, LootLockInventoryPanel.blendArgb(from, to, t));
  }

  private static LootLockProfile newProfile(FilterMode mode) {
    return new LootLockProfile(
        UUID.randomUUID(), "Profile", mode, RejectedItemAction.LEAVE_ON_GROUND, true, 0, List.of());
  }
}
