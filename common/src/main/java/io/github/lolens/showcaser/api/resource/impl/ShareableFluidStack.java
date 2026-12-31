/*
 * Showcaser - <https://github.com/Lolens/showcaser>
 * Copyright (C) 2026-present Lolens <https://github.com/Lolens>
 *
 * This file is part of Showcaser.
 *
 * Showcaser is free software; you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation; either version 3 of the License,
 * or (at your option) any later version.
 *
 * Showcaser is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along Showcaser.  If not, see <http://www.gnu.org/licenses/>.
 */

package io.github.lolens.showcaser.api.resource.impl;

import dev.architectury.fluid.FluidStack;
import dev.architectury.hooks.fluid.FluidStackHooks;
import dev.architectury.platform.Platform;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.fluid.Fluid;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class ShareableFluidStack implements ShareableResource {

  private final FluidStack fluidStack;

  public ShareableFluidStack(FluidStack fluidStack) {
    this.fluidStack = fluidStack;
  }

  @Override
  public Object get() {
    return fluidStack;
  }

  public FluidStack getFluidStack() {
    return fluidStack;
  }

  public Identifier getRegistryId() {
    return fluidStack.getFluid().arch$registryName();
  }

  @Override
  public Text getDisplayName() {
    return fluidStack.getName();

  }

  @Override
  public Text getOriginalName() {
    return getDisplayName();
  }

  /**
   *
   * @return amount converted to millibuckets
   */
  @Override
  public long getAmount() {
    long amount = fluidStack.getAmount();
    if (Platform.isFabric()) {
      return amount / 81;
    }

    return amount;
  }

  @Override
  public List<Text> getTooltip() {
    List<Text> tooltip = new ArrayList<>();
    tooltip.add(fluidStack.getName().copy());

    if (fluidStack.hasTag()) {
      tooltip.add(Text.literal(fluidStack.getTag().toString()).formatted(Formatting.GRAY));
    }
    return tooltip;
  }

  @Override
  public Text withAmount(Text name) {
    // not worth showing
    if (getAmount() <= 0) return name;

    return getFluidAmountText()
        .copy()
        .append(" ")
        .append(name);
  }

  public Text getFluidAmountText() {
    long amount = getAmount();
    return Text.of(formatFluid(amount));
  }

  private static final String[] UNITS = {
      " mB", " B", "K B", "M B", "G B", "T B"
  };

  public static String formatFluid(long mbAmount) {
    long value = mbAmount;
    long divisor = 1;
    int unit = 0;

    while (value >= 1000 && unit < UNITS.length - 1) {
      value /= 1000;
      divisor *= 1000;
      unit++;
    }

    if (value < 10 && unit > 0) {

      long whole = mbAmount / divisor;
      long decimal = (mbAmount % divisor) * 10 / divisor;

      if (decimal > 0) {
        return whole + "." + decimal + UNITS[unit];
      }

      return whole + UNITS[unit];
    }

    return value + UNITS[unit];
  }

  @Override
  public void render(DrawContext context, float x, float y, float scale, float alpha) {
    if (fluidStack.isEmpty()) return;
    Sprite sprite = FluidStackHooks.getStillTexture(fluidStack);
    if (sprite == null) return;
    int color = FluidStackHooks.getColor(fluidStack);

    float[] fluidRbg = RenderUtils.intToRGBNormalized(color);
    context.getMatrices().push();
    context.getMatrices().scale(scale, scale, 1.0F);
    context.getMatrices().translate(x / scale, y / scale, 200.0F);
    context.getMatrices().scale(0.5f, 0.5f, 0.5f);

    context.drawSprite(
        0,
        0,
        0,
        16,
        16,
        sprite,
        fluidRbg[0],
        fluidRbg[1],
        fluidRbg[2],
        alpha
    );

    context.getMatrices().pop();

  }

}