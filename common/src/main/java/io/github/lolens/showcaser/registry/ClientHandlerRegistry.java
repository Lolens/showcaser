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

package io.github.lolens.showcaser.registry;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.api.handler.ClientShareHandler;
import io.github.lolens.showcaser.api.handler.DisplayHandler;
import io.github.lolens.showcaser.client.ClientHandlerCache;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public final class ClientHandlerRegistry {

    private static final Map<Identifier, ClientShareHandler<? extends Screen>> CLIENT_SHARE_HANDLERS = new HashMap<>();
    private static final Map<Identifier, ClientShareHandler<? extends Screen>> CLIENT_OVERLAY_SHARE_HANDLERS = new HashMap<>();


    private static final Map<Identifier, DisplayHandler> CLIENT_DISPLAY_HANDLERS = new HashMap<>();

    static boolean addClientShareHandler(@NotNull ClientShareHandler<? extends Screen> handler) {
        Objects.requireNonNull(handler);

        if (handler.getTargetClass() == null) { // null target == overlay handler

            if (CLIENT_OVERLAY_SHARE_HANDLERS.containsKey(handler.getIdentifier())) {
                Showcaser.LOGGER.warn("Tried registering ClientHandler for overlay with ID which is already registered: {}. It was omitted", handler.getIdentifier());
                return false;
            }
            CLIENT_OVERLAY_SHARE_HANDLERS.put(handler.getIdentifier(), handler);

        } else {

            if (CLIENT_SHARE_HANDLERS.containsKey(handler.getIdentifier())) {
                Showcaser.LOGGER.warn("Tried registering ClientHandler with ID which is already registered: {}. It was omitted", handler.getIdentifier());
                return false;
            }
            CLIENT_SHARE_HANDLERS.put(handler.getIdentifier(), handler);
        }

        ClientHandlerCache.invalidate();
        return true;
    }

    static boolean addClientDisplayHandler(@NotNull DisplayHandler handler) {
        Objects.requireNonNull(handler);
        if (CLIENT_DISPLAY_HANDLERS.containsKey(handler.getIdentifier())) {
            Showcaser.LOGGER.warn("Tried registering DisplayHandler with ID which is already registered: {}. It was omitted", handler.getIdentifier());
            return false;
        }
        CLIENT_DISPLAY_HANDLERS.put(handler.getIdentifier(), handler);

        ClientHandlerCache.invalidate();
        return true;
    }

    public static Collection<ClientShareHandler<? extends Screen>> getClientShareHandlers() {
        return Collections.unmodifiableCollection(CLIENT_SHARE_HANDLERS.values());
    }

    public static Collection<ClientShareHandler<? extends Screen>> getClientOverlayShareHandlers() {
        return Collections.unmodifiableCollection(CLIENT_OVERLAY_SHARE_HANDLERS.values());
    }

    public static Collection<DisplayHandler> getClientDisplayHandlers() {
        return Collections.unmodifiableCollection(CLIENT_DISPLAY_HANDLERS.values());
    }


    @Nullable
    public static DisplayHandler getClientDisplayHandler(Identifier id) {
        return CLIENT_DISPLAY_HANDLERS.get(id);
    }

    @Nullable
    public static ClientShareHandler<? extends Screen> getClientShareHandler(Identifier id) {
        return CLIENT_SHARE_HANDLERS.get(id);
    }

    public static void clear() {
        CLIENT_SHARE_HANDLERS.clear();
        CLIENT_DISPLAY_HANDLERS.clear();
    }

}
