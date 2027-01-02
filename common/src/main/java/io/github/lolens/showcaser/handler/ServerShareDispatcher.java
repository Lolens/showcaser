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

package io.github.lolens.showcaser.handler;


import dev.architectury.utils.GameInstance;
import io.github.lolens.showcaser.api.handler.ProcessResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.config.ConfigManager;
import io.github.lolens.showcaser.network.message.s2c.ShareDisplayMessage;
import io.github.lolens.showcaser.registry.ServerHandlerRegistry;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.UUID;

import static io.github.lolens.showcaser.Showcaser.LOGGER;

public class ServerShareDispatcher {

  private static final Object2LongOpenHashMap<UUID> lastSendTimes = new Object2LongOpenHashMap<>();

  public static void dispatch(ShareContext context, PlayerEntity player) {

    if (checkBanned(player)) {
      LOGGER.debug("Player {} tried sharing resource, but is banned", player.getName().getString());
      return;
    }
    if (checkCooldown(player)) {
      LOGGER.debug("Player {} tried sending resource while being on cooldown", player.getName().getString());
      return;
    }

    ProcessResult result = process(context, player);

    if (result instanceof ProcessResult.Success success) {
      new ShareDisplayMessage(success.context(), player.getDisplayName().getString())
          .sendToAll(GameInstance.getServer());
    } else if (result instanceof ProcessResult.Rejected rejected) {
      LOGGER.warn("Rejected share from {} ({}): {}",
          player.getName().getString(), context.getId(), rejected.reason());
    } else {
      LOGGER.debug("Nothing to share for {}", context.getId());
    }
  }

  private static ProcessResult process(ShareContext context, PlayerEntity player) {
    var handler = ServerHandlerRegistry.getServerHandler(context.getId());
    if (handler == null) {
      return ProcessResult.rejected("no server handler is registered for this id");
    }

    Class<?> targetClass = handler.getTargetClass();
    if (targetClass != null && !targetClass.isInstance(player.currentScreenHandler)) {
      return ProcessResult.rejected("screen handler mismatch, expected: %s, actual: %s"
          .formatted(targetClass.getName(), player.currentScreenHandler.getClass().getName()));
    }

    if (context.hasTrustedSyncId()) {
      int syncId = player.currentScreenHandler.syncId;
      if (syncId != context.getSyncId()) {
        return ProcessResult.rejected(
            "sync id mismatch, expected: %d, actual: %d".formatted(syncId, context.getSyncId()));
      }
    }

    return handler.handle(player, context);
  }

  private static boolean checkBanned(PlayerEntity player) {
    if (ConfigManager.getStorage().shareBannedPlayer.containsKey(player.getUuid())) {
      player.sendMessage(Text.translatable("showcaser.chat.banned").formatted(Formatting.RED));
      return true; // true -> return from dispatch
    }
    return false;
  }

  private static boolean checkCooldown(PlayerEntity player) {
    int cooldown = ConfigManager.getServerConfig().chatSharingCooldown;

    // dispatch should only be called only after server is loaded
    long time = GameInstance.getServer().getOverworld().getTime();

    UUID uuid = player.getUuid();

    long lastSend = lastSendTimes.getLong(uuid);
    long sinceSend = time - lastSend;

    if (lastSendTimes.containsKey(uuid) && sinceSend <= cooldown) {
      return true; // true -> cooldown
    }

    lastSendTimes.put(uuid, time);
    return false; // false -> allow sharing
  }

  public static void resetCooldowns() {
    lastSendTimes.clear();
  }

}