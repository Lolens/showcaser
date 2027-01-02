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

import io.github.lolens.showcaser.api.ShowcaserAPI;
import io.github.lolens.showcaser.api.handler.CreateContextResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.client.ClientHandlerCache;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

@ApiStatus.Internal
public interface ClientShareHandler<T extends Screen> {

  @NotNull
  Identifier getIdentifier();

  /**
   * Returns result of context creation.
   * <p>
   * If you're creating context for a screen with slots or any other cursor-hover-dependent zones it should be easy
   * to get hovered stack or anything like that to build context on.
   * <p>
   * If you're creating context for an overlay mod you may need to call this mod's API.
   * <p>
   * It is preferable to create context via {@link ShowcaserAPI#getContextFactory()}.
   * <p>
   * Do not forget to pass created context to the contextConsumer, as otherwise it'll go nowhere.
   *
   * @param screen          that is active when client tries to share a resource
   * @param contextConsumer accepts created {@link ShareContext} and passes it to server to verify and handle to all players
   * @return the result of handler execution
   */
  @NotNull
  CreateContextResult createContext(@NotNull Screen screen, @NotNull Consumer<ShareContext> contextConsumer);

  /**
   * Returns screen class that this handler is supposed to work on.
   * <p>
   * When client is trying to share resource {@link ClientHandlerCache#getClientHandlersFor(Class)}
   * is used to determine the most applicable handler to handle that screen.
   * <p>
   * If no handler is found it is using so-called overlay handlers, which do work on every screen, even blacklisted ones.
   * Handler is considered overlay handler if this method returns {@code null}
   *
   * @return screen class that this handler can operate on.
   */
  @Nullable Class<T> getTargetClass();

  /**
   * Acts as a tie-breaker when two different handlers target same screen. Lower is first to execute.
   *
   * @return {@link ClientShareHandler} priority.
   */
  default int getPriority() {
    return 100;
  }

}
