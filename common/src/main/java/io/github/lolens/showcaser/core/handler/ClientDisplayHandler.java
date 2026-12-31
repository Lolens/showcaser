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

package io.github.lolens.showcaser.core.handler;

import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * {@link ClientDisplayHandler} is the third and last step of sharing a resource.
 * <p>
 * Client displays a formatted message based on {@link ShareContext} which it had received from server's {@link ServerShareHandler}.
 *
 */
@ApiStatus.Internal
public interface ClientDisplayHandler {

  /**
   * Identifier that distinguishes one handler from another.
   * <p>It is recommended to use {@code Identifier.of(YOUR_MOD_ID, "some_meaningful_name")}
   * as an identifier for your handlers.
   *
   * @return the identifier of the handler
   */
  @NotNull Identifier getIdentifier();

  /**
   * Used to somehow meaningfully display anything that is getting shared via {@link ShareContext}.
   * <p>
   * All native implementation append received message to the client chat, although it may contain any suitable logic.
   *
   * @param senderName the name of the player that has sent the context
   * @param context    dispatched {@link ShareContext} received from {@link ServerShareHandler}
   */
  void display(@NotNull String senderName, @NotNull ShareContext context);


}
