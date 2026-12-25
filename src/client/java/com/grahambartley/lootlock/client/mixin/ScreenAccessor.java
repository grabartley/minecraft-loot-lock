package com.grahambartley.lootlock.client.mixin;

import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface ScreenAccessor {
  @Invoker("addDrawableChild")
  <T extends Element & Drawable & Selectable> T lootlock$invokeAddDrawableChild(T child);

  @Invoker("addDrawable")
  <T extends Drawable> T lootlock$invokeAddDrawable(T drawable);
}
