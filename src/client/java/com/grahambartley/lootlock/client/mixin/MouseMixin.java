package com.grahambartley.lootlock.client.mixin;

import com.grahambartley.lootlock.client.screen.inventory.LootLockInventoryPanel;
import com.grahambartley.lootlock.client.screen.inventory.LootLockPanelHolder;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {

  @Inject(
      method = "onMouseButton",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/screen/Screen;applyMousePressScrollNarratorDelay()V"))
  private void lootlock$releaseTextFocusBeforeOverlaysTakeTheClick(
      long window,
      int button,
      int action,
      int mods,
      CallbackInfo info,
      @Local Screen screen,
      @Local(ordinal = 0) double mouseX,
      @Local(ordinal = 1) double mouseY) {
    if (!(screen instanceof LootLockPanelHolder holder)) {
      return;
    }
    LootLockInventoryPanel panel = holder.lootlock$getPanel();
    if (panel != null) {
      panel.releaseTextFocusOnClickOutside(screen, mouseX, mouseY, button);
    }
  }
}
