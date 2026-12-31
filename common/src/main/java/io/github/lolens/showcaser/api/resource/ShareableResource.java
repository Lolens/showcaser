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

package io.github.lolens.showcaser.api.resource;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.List;

/**
 * A resource that can be shown to other players in chat, such as an item or a fluid.
 * <p>
 * All methods are called on the client side.
 */
public interface ShareableResource extends IconRenderer {

  /**
   * @return the underlying object, for example an {@code ItemStack};
   *         its type depends on the implementation
   */
  Object get();

  /**
   * @return the name as the sharing player sees it, including a custom name if there is one
   */
  Text getDisplayName();

  /**
   * Returns the name ignoring any custom name given by a player.
   * Same as {@link #getDisplayName()} for resources that cannot be renamed.
   *
   * @return the original name of the resource
   */
  Text getOriginalName();

  /**
   * @return the amount of the resource; the unit depends on the resource type
   */
  long getAmount();

  /**
   * @return the tooltip lines of the resource
   */
  List<Text> getTooltip();

  /**
   * Adds this resource's amount to a name, formatted as suits the resource type.
   * <br>
   * The name is chosen by the caller because it may be forced and differ from other {@code get..Name} methods
   * <p>
   * Implementations must not modify the given text and may return it as is
   * if the amount is not worth showing (e.g. {@code 1x stone} doesn't actually have the count).
   *
   * @param name name to combine with the amount
   * @return the name with the amount
   */
  Text withAmount(Text name);

  @Override
  void render(DrawContext context, float x, float y, float scale, float alpha);
}
