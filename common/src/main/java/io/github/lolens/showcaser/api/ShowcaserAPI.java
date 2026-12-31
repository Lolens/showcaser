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

package io.github.lolens.showcaser.api;

import io.github.lolens.showcaser.api.adapter.ShareContextAdapterRegistry;
import io.github.lolens.showcaser.api.exclusion.ExclusionRegistry;
import io.github.lolens.showcaser.api.handler.ShareHandlerBuilder;
import io.github.lolens.showcaser.api.message.ChatMessageBuilder;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.api.sharecontext.ShareContextFactory;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus;

import java.util.Objects;

/**
 * Entry point of the Showcaser API.
 * <p>
 * The API becomes available during Showcaser's initialization.
 * Use it from a post-initialization hook or later.
 * <p>
 * To add a handler, start with {@link #createShareHandlerBuilder(Identifier)}.
 * <p>
 * Every class not in {@code showcaser.api} is a subject to change. Don't use it.
 */
public class ShowcaserAPI {

  private static ShowcaserProvider provider;

  @ApiStatus.Internal
  public static void init(ShowcaserProvider impl) {
    if (provider != null) throw new IllegalStateException("Showcaser API is already initialized.");
    provider = Objects.requireNonNull(impl);
  }

  private static ShowcaserProvider provider() {
    if (provider == null) throw new IllegalStateException("Showcaser API is not initialized.");
    return provider;
  }

  /**
   * Returns the registry of adapters, which turn a received {@link ShareContext}
   * into a {@link ShareableResource}.
   *
   * @return the adapter registry
   */
  public static ShareContextAdapterRegistry getAdapterRegistry() {
    return provider().adapterRegistry();
  }


  /**
   * Returns the factory of {@link ShareContext} objects, which carry data between handler stages.
   *
   * @return the context factory
   */
  public static ShareContextFactory getContextFactory() {
    return provider().contextFactory();
  }

  /**
   * Returns the registry used to blacklist and whitelist screens. A blacklisted screen
   * is not handled by screen-specific handlers, but overlay handlers still work on it.
   *
   * @return the exclusion registry
   */
  public static ExclusionRegistry getExclusionRegistry() {
    return provider().exclusionRegistry();
  }

  /**
   * Creates a builder of a chat message about a shared resource.
   *
   * @param sender   name of the player who shares
   * @param resource shared resource
   * @param verified verification mark shown with the resource
   * @return a new message builder
   */
  public static ChatMessageBuilder createChatMessageBuilder(
      String sender,
      ShareableResource resource,
      MessageVerification verified
  ) {
    return provider().createChatMessageBuilder(sender, resource, verified);
  }

  /**
   * Creates a builder of a share handler. This is the recommended way to create handlers.
   *
   * @param id unique identifier of the handler, for example {@code Identifier.of(YOUR_MOD_ID, "name")}
   * @return a new handler builder
   */
  public static ShareHandlerBuilder<Screen, ScreenHandler> createShareHandlerBuilder(Identifier id) {
    return provider().shareHandler(id);
  }

}