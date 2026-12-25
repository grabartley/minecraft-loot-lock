package com.grahambartley.lootlock.client.screen.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

class RulesTabViewTest {
  private static final int FIELD_X = 40;
  private static final int FIELD_Y = 60;
  private static final int FIELD_WIDTH = 200;

  private final List<ClickableWidget> widgets = new ArrayList<>();
  private MockedStatic<MinecraftClient> client;
  private RulesTabView view;
  private Screen host;
  private TextFieldWidget searchField;

  @BeforeAll
  static void bootstrap() {
    SharedConstants.createGameVersion();
    Bootstrap.initialize();
  }

  @BeforeEach
  void attachView() {
    client = mockStatic(MinecraftClient.class);
    client.when(MinecraftClient::getInstance).thenReturn(mock(MinecraftClient.class));
    LootLockInventoryPanel panel = mock(LootLockInventoryPanel.class);
    when(panel.getContentInsetX()).thenReturn(FIELD_X);
    when(panel.getContentInsetY()).thenReturn(FIELD_Y);
    when(panel.getContentInsetWidth()).thenReturn(FIELD_WIDTH);
    when(panel.getContentInsetHeight()).thenReturn(150);
    view = new RulesTabView();
    view.attach(panel, widgets::add);
    view.setVisible(true);
    searchField =
        widgets.stream()
            .filter(TextFieldWidget.class::isInstance)
            .map(TextFieldWidget.class::cast)
            .findFirst()
            .orElseThrow();
    host = new Screen(Text.empty()) {};
    host.setFocused(searchField);
  }

  @AfterEach
  void closeClient() {
    client.close();
  }

  @ParameterizedTest(name = "button {2} at ({0}, {1}) keeps focus: {3}")
  @CsvSource({
    "40, 60, 0, true",
    "239, 75, 0, true",
    "39, 60, 0, false",
    "240, 60, 0, false",
    "40, 59, 0, false",
    "40, 76, 0, false",
    "900, 400, 0, false",
    "900, 400, 1, true",
    "900, 400, 2, true"
  })
  void leftClickOutsideTheSearchFieldReleasesFocus(
      double mouseX, double mouseY, int button, boolean keepsFocus) {
    view.blurSearchOnClickOutside(host, mouseX, mouseY, button);

    assertEquals(keepsFocus, view.isSearchFieldFocused());
    assertEquals(keepsFocus ? searchField : null, host.getFocused());
  }

  @Test
  void hiddenSearchFieldReleasesFocusEvenWhenClickedWhereItWas() {
    view.setVisible(false);

    view.blurSearchOnClickOutside(host, FIELD_X, FIELD_Y, 0);

    assertFalse(view.isSearchFieldFocused());
    assertNull(host.getFocused());
  }

  @Test
  void clickOutsideLeavesOtherFocusedElementAlone() {
    ClickableWidget other = widgets.get(widgets.size() - 1);
    host.setFocused(other);

    view.blurSearchOnClickOutside(host, 900, 400, 0);

    assertSame(other, host.getFocused());
    assertTrue(other.isFocused());
  }

  @Test
  void searchFieldFocusedWithoutTheScreenStillReleasesFocus() {
    ClickableWidget other = widgets.get(widgets.size() - 1);
    host.setFocused(other);
    searchField.setFocused(true);

    view.blurSearchOnClickOutside(host, 900, 400, 0);

    assertFalse(view.isSearchFieldFocused());
    assertSame(other, host.getFocused());
  }
}
