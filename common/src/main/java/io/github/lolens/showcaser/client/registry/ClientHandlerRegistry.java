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

package io.github.lolens.showcaser.client.registry;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.client.ClientHandlerCache;
import io.github.lolens.showcaser.core.handler.ClientShareHandler;
import io.github.lolens.showcaser.core.handler.ClientDisplayHandler;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


public final class ClientHandlerRegistry {

  private static final Map<Identifier, ClientShareHandler<? extends Screen>> CLIENT_SHARE_HANDLERS = new ConcurrentHashMap<>();
  private static final Map<Identifier, ClientShareHandler<? extends Screen>> CLIENT_OVERLAY_SHARE_HANDLERS = new ConcurrentHashMap<>();

  private static final Map<Identifier, ClientDisplayHandler> CLIENT_DISPLAY_HANDLERS = new ConcurrentHashMap<>();

  public static boolean addClientShareHandler(@NotNull ClientShareHandler<? extends Screen> handler) {
    Objects.requireNonNull(handler);

    // null target == overlay handler
    var handlers = handler.getTargetClass() == null
        ? CLIENT_OVERLAY_SHARE_HANDLERS
        : CLIENT_SHARE_HANDLERS;

    return add(handlers, handler.getIdentifier(), handler, "ClientHandler");
  }

  public static boolean addClientDisplayHandler(@NotNull ClientDisplayHandler handler) {
    Objects.requireNonNull(handler);
    return add(CLIENT_DISPLAY_HANDLERS, handler.getIdentifier(), handler, "DisplayHandler");
  }

  private static <V> boolean add(Map<Identifier, V> handlers, Identifier id, V handler, String kind) {
    if (handlers.putIfAbsent(id, handler) != null) {
      Showcaser.LOGGER.error("Tried registering {} with ID which is already registered: {}. It was omitted. This is an unwanted behavior and should be looked in", kind, id);
      return false;
    }

    ClientHandlerCache.invalidate();
    return true;
  }

  public static Collection<ClientShareHandler<? extends Screen>> getClientShareHandlers() {
    return Collections.unmodifiableCollection(CLIENT_SHARE_HANDLERS.values());
  }

  public static Collection<ClientShareHandler<? extends Screen>> getClientOverlayShareHandlers() {
    return Collections.unmodifiableCollection(CLIENT_OVERLAY_SHARE_HANDLERS.values());
  }

  public static Collection<ClientDisplayHandler> getClientDisplayHandlers() {
    return Collections.unmodifiableCollection(CLIENT_DISPLAY_HANDLERS.values());
  }


  @Nullable
  public static ClientDisplayHandler getClientDisplayHandler(Identifier id) {
    return CLIENT_DISPLAY_HANDLERS.get(id);
  }

}
