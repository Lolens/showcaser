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

package io.github.lolens.showcaser.event;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import io.github.lolens.showcaser.config.ConfigManager;
import io.github.lolens.showcaser.handler.ServerShareDispatcher;

public class CommonEvents {

  public static void register() {
    LifecycleEvent.SERVER_STARTING.register(instance -> {
      // Load server-side config
      ConfigManager.loadServer();
      // Reset world-dependent cooldowns
      ServerShareDispatcher.resetCooldowns();
    });

    // Sync server-side config values to the client
    PlayerEvent.PLAYER_JOIN.register(ConfigManager::syncServerConfigToPlayer);

  }

}
