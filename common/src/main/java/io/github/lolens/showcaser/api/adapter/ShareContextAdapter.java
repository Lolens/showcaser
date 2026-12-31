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

package io.github.lolens.showcaser.api.adapter;

import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Converts a {@link ShareContext} into a {@link ShareableResource}.
 * <p>
 * An adapter is not bound to a handler and one instance may be registered for several handlers,
 * therefore implementations must be stateless.
 */
@FunctionalInterface
public interface ShareContextAdapter {

  /**
   * Tries to adapt a context received from the server. Called on the client.
   *
   * @param context context to adapt
   * @return the resource, or an empty {@code Optional} if this adapter cannot handle the context
   */
  @NotNull Optional<ShareableResource> adapt(@NotNull ShareContext context);

  /**
   * @return order among adapters of one handler; lower values are tried first
   */
  default int getPriority() {
    return 100;
  }

}
