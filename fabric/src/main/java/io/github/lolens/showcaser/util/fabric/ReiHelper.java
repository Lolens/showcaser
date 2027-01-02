package io.github.lolens.showcaser.util.fabric;

import me.shedaniel.math.Point;
import me.shedaniel.math.impl.PointHelper;
import me.shedaniel.rei.api.client.REIRuntime;
import me.shedaniel.rei.api.client.gui.widgets.Slot;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.common.entry.EntryStack;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.Nullable;

public final class ReiHelper {

  @Nullable
  public static EntryStack<?> getFocusedStackWithFallback(Screen screen, Point mouse) {

    EntryStack<?> focused = ScreenRegistry.getInstance().getFocusedStack(screen, mouse);
    if (focused != null) {
      return focused;
    }

    Element baseElement = REIRuntime.getInstance().getOverlay().orElse(null);
    if (baseElement == null) {
      return null;
    }

    double mx = PointHelper.getMouseFloatingX();
    double my = PointHelper.getMouseFloatingY();

    while (true) {
      if (baseElement instanceof Slot slot) {
        return slot.getCurrentEntry();
      }
      if (!(baseElement instanceof ParentElement parent)) {
        return null;
      }
      baseElement = parent.hoveredElement(mx, my).orElse(null);
      if (baseElement == null) {
        return null;
      }
    }
  }
}