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

package io.github.lolens.showcaser.util;

import io.github.lolens.showcaser.exception.ServerShareProcessingException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;

public final class HandlerUtils {

  private HandlerUtils() {
  }

  public static ScreenHandler getHandler(PlayerEntity player) {
    return player.currentScreenHandler;
  }

  public static boolean isValidSlotIndex(int index, ScreenHandler handler) {
    return (handler.slots.size() > index && index >= 0);
  }

  public static void throwIfNotValidSlotIndex(int index, ScreenHandler handler) {
    if (isValidSlotIndex(index, handler))
      throw new ServerShareProcessingException(ServerShareProcessingException.SLOT_NOT_VALID);
  }

}
