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

package io.github.lolens.showcaser.client.event;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import io.github.lolens.showcaser.client.event.config.ClientConfigSyncEvent;
import io.github.lolens.showcaser.client.ClientHandlerCache;
import io.github.lolens.showcaser.client.ClientShareDispatcher;
import io.github.lolens.showcaser.config.ConfigManager;
import net.minecraft.client.gui.screen.Screen;

import static io.github.lolens.showcaser.client.KeyMappings.SHARE_ITEM_IN_CHAT;

public class ClientEvents {

  public static void register() {

    // Initiates resource sharing
    ClientScreenInputEvent.KEY_PRESSED_PRE.register((client, screen, keyCode, scanCode, modifiers) -> {
      if (client.player == null) return EventResult.pass(); // do not dispatch when not in the world
      if (keyCode == SHARE_ITEM_IN_CHAT.getDefaultKey().getCode() && Screen.hasShiftDown()) {
        ClientShareDispatcher.onKeyPress(screen);
        return EventResult.interruptDefault();
      }
      return EventResult.pass();
    });

    ClientPlayerEvent.CLIENT_PLAYER_JOIN.register(player -> {
      ConfigManager.loadClient();
    });


    // When config updates
    ClientConfigSyncEvent.EVENT.register(config -> {
      // update cooldown on client
      ClientShareDispatcher.COOLDOWN_MANAGER.setCooldown(config.chatSharingCooldown);

      // update exclusion rules
      ClientHandlerCache.clearConfigRules();

      // blacklist
      for (String className : config.blacklistedClassesWithInheritors) {
        ClientHandlerCache.blacklistWithInheritors(className);
      }
      for (String className : config.blacklistedClassesExact) {
        ClientHandlerCache.blacklistExact(className);
      }

      // whitelist
      for (String className : config.whitelistedClassesWithInheritors) {
        ClientHandlerCache.whitelistInherit(className);
      }
      for (String className : config.whitelistedClassesExact) {
        ClientHandlerCache.whitelistExact(className);
      }

      ClientHandlerCache.prewarmCache();

    });

  }
}
