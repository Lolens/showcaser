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

import io.github.lolens.showcaser.api.handler.ProcessResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.network.message.c2s.ShareMessage;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


/**
 * {@link ServerShareHandler} is the second step of sharing a resource
 * <p>
 * Server gets the {@link ShareContext} that client has passed to it using {@link ClientShareHandler}
 * and transforms/validates it using {@link ServerShareHandler}, and then passes it back to clients to display using {@link ClientDisplayHandler}
 *
 * @param <T> the screen handler class
 */
@ApiStatus.Internal
public interface ServerShareHandler<T extends ScreenHandler> {

  /**
   * Identifier that distinguishes one handler from another.
   * <p>
   * It is recommended to use {@code Identifier.of(YOUR_MOD_ID, "some_meaningful_name")}
   * as an identifier for your handlers.
   *
   * @return the identifier of the handler.
   */
  @NotNull Identifier getIdentifier();

  /**
   * Returns transformed/validated {@link ShareContext} that is ready to be sent and displayed on clients.
   * <p>
   *
   * @param player  that server has received {@link ShareContext} from.
   * @param context received from the client.
   * @return {@link ProcessResult} the result of handling.
   */
  @NotNull ProcessResult handle(PlayerEntity player, ShareContext context);

  /**
   * Returns screen class that this handler should operate on.
   * <p>
   * Used as an additional check to {@code syncId} to ensure that player actually has the right screen opened.
   * Generally implementors should somehow validate every {@link ShareContext} received
   * from any {@link HandledScreen}.
   * <p>
   * Target class must be {@code null} in case when {@link Screen} opened by a player isn't backed up by a {@link ScreenHandler}.
   * Also, it may be null in case you want to skip additional server-side checks. See {@link io.github.lolens.showcaser.handler.ServerShareDispatcher}
   * <p>
   *
   * @return {@link ScreenHandler} class that this handler should operate on or {@code null}
   */
  @Nullable
  Class<T> getTargetClass();

}
