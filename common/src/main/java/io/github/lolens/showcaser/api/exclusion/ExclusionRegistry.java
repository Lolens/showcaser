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

package io.github.lolens.showcaser.api.exclusion;

import net.minecraft.client.gui.screen.Screen;

/**
 * Config rules override code rules. Within one source an exact rule wins over an inherited one,
 * a closer superclass wins over a farther one, and whitelist wins over blacklist on the same level.
 */
public interface ExclusionRegistry {

  /**
   * Excludes specified class from being handled. Overridden by {@link #whitelistExact(Class)}.
   *
   * @param screenClass class to be excluded from handling
   */
  void blacklistExact(Class<? extends Screen> screenClass);

  /**
   * Excludes specified class and its inheritors from being handled. Overridden by any whitelist method.
   *
   * @param screenClass class to be excluded from handling
   */
  void blacklistWithInheritors(Class<? extends Screen> screenClass);

  /**
   * Allows screen class to be handled if it was blacklisted.
   *
   * @param screenClass class to be excluded from handling
   */
  void whitelistExact(Class<?> screenClass);

  /**
   * Allows screen class and its inheritors to be handled if they were blacklisted. Overridden by {@link #blacklistExact(Class)}
   *
   * @param screenClass class to be excluded from handling
   */
  void whitelistInherit(Class<?> screenClass);
}