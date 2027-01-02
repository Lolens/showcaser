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

package io.github.lolens.showcaser.api.handler;


/**
 * Handlers are trying to sequentially create context.
 * <p>
 * {@link #PASS} is used when a handler cannot create a context on the screen it is working on. It passes the screen to the next handler.
 * <p>
 * {@link #SUCCESS} is used if context is created successfully. It prevents further execution.
 * <p>
 * {@link #STOP} is used when handler execution has led to a situation when context can't be created but further execution is also meaningless.
 *
 * @implNote {@link #SUCCESS} and {@link #STOP} work the same internally. But help to semantically differ the code
 */
public enum CreateContextResult {
  /**
   * Handler created context successfully. Stops further processing.
   */
  SUCCESS,

  /**
   * Handler can't create context and passes screen to the next one.
   */
  PASS,

  /**
   * Handler can't create context and stops further processing to avoid some unwanted behavior.
   */
  STOP
}
