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

import io.github.lolens.showcaser.api.resource.ShareableResource;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.List;

/**
 * EmptyResource is used when no resource to render is present, and we want to share some message
 */
public class EmptyResource implements ShareableResource {

  @Override
  public Object get() {
    return null;
  }

  @Override
  public Text getDisplayName() {
    return Text.empty();
  }

  @Override
  public Text getOriginalName() {
    return Text.empty();
  }

  @Override
  public long getAmount() {
    return 0;
  }

  @Override
  public List<Text> getTooltip() {
    return List.of();
  }

  @Override
  public Text withAmount(Text name) {
    return name;
  }

  @Override
  public void render(DrawContext context, float x, float y, float scale, float alpha) {
    // nothing
  }

  public static ShareableResource create() {
    return new EmptyResource();
  }
}
