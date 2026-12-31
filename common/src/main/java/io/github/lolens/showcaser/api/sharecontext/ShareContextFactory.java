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

package io.github.lolens.showcaser.api.sharecontext;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

/**
 * A factory to instantiate {@code ShareContext}.
 *
 * @see ShareContext
 */
public interface ShareContextFactory {

  /**
   * Creates a context bound to a screen handler and backed by the given data.
   *
   * @param id     identifier of the handler the context belongs to
   * @param syncId sync id of the opened screen handler. See {@link ShareContext#getSyncId()}
   * @param data   backing compound; it is not copied
   * @return a new context
   */
  ShareContext create(Identifier id, int syncId, NbtCompound data);

  /**
   * Creates an empty context bound to a screen handler.
   * Use it when the server has to verify the player's opened screen.
   *
   * @param id     identifier of the handler the context belongs to
   * @param syncId sync id of the opened screen handler. See {@link ShareContext#getSyncId()}
   * @return a new context
   */
  ShareContext create(Identifier id, int syncId);

  /**
   * Creates a context without a sync id (unverified), backed by the given data.
   *
   * @param id     identifier of the handler the context belongs to
   * @param data   backing compound; it is not copied
   * @return a new context
   */
  ShareContext create(Identifier id, NbtCompound data);

  /**
   * Creates an empty context without a sync id. (unverified)
   *
   * @param id identifier of the handler the context belongs to
   * @return a new context
   */
  ShareContext create(Identifier id);

}
