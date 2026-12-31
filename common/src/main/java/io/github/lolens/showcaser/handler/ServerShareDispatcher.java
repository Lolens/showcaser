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


import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.utils.GameInstance;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.config.ConfigManager;
import io.github.lolens.showcaser.network.message.c2s.ShareMessage;
import io.github.lolens.showcaser.network.message.s2c.ShareDisplayMessage;
import io.github.lolens.showcaser.registry.ServerHandlerRegistry;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.UUID;

import static io.github.lolens.showcaser.Showcaser.LOGGER;

public class ServerShareDispatcher {

  private static final Object2LongOpenHashMap<UUID> lastSendTimes = new Object2LongOpenHashMap<>();

  /**
   * Tries to find suitable handler and use it to dispatch {@link ShareContext} received from the client.
   *
   * @param context deserialized from {@link ShareMessage}
   * @param player  that sent that {@link ShareMessage}
   */
  public static void dispatch(ShareContext context, PlayerEntity player) {

    if (checkBanned(player)) {
      LOGGER.debug("Player {} tried sharing resource, but is banned", player.getName().getString());
      return;
    }
    if (checkCooldown(player)) {
      LOGGER.debug("Player {} tried sending resource while being on cooldown", player.getName().getString());
      return;
    }

    ShareContext out;
    if (context.hasTrustedSyncId()) {
      out = dispatchTrusted(context, player);
    } else {
      out = dispatchUntrusted(context, player);
    }

    if (out != null) {
      new ShareDisplayMessage(out, player.getDisplayName().getString()).sendToAll(GameInstance.getServer());
    } else {
      // can happen when screens override vanilla slot logic and client thinks that slot is not empty and sends this slot id to the server
      // but server can't get slot by handler.getSlot(slotIndex) or gets wrong slot
      //
      // Latency is also a reason why it can happen. Even in singleplayer if item is taken from ME network
      // simultaneously with sending a packet in will result in Items.AIR or null
      // The other reason is a bug in the code, though.
      LOGGER.debug("Player {} requested dispatch for context but it resulted in null. Context: {}", player.getName().getString(), context);
    }
  }

  private static ShareContext dispatchUntrusted(ShareContext context, PlayerEntity player) {
    var handler = ServerHandlerRegistry.getServerHandler(context.getId());
    if (handler == null) {
      LOGGER.error("No container handler found for ID: {} in container: {}. (untrusted)",
          context.getId(), player.currentScreenHandler.getClass().getSimpleName());
      return null;
    }

    return handler.handle(player, context);
  }

  private static ShareContext dispatchTrusted(ShareContext context, PlayerEntity player) {
    // Handler validation
    if (player.currentScreenHandler == null) {
      LOGGER.warn("Player {} requested sharing for context with id {} but doesn't have screen opened",
          player.getName().getString(), context.getId());
      return null;
    }

    if (player.currentScreenHandler.syncId != context.getSyncId()) {
      LOGGER.warn("Sync id mismatch for player {}. expected: {}, actual: {}",
          player.getName().getString(), context.getSyncId(), player.currentScreenHandler.syncId);
      return null;
    }

    var handler = ServerHandlerRegistry.getServerHandler(context.getId());
    if (handler == null) {
      LOGGER.warn("No container handler found for ID: {} in container: {}. (trusted)",
          context.getId(), player.currentScreenHandler.getClass().getSimpleName());
      return null;
    }

    Class<?> targetClass = handler.getTargetClass();
    /**
     * Dispatcher shouldn't dispatch contexts that have valid sync id and a wrong screen opened.
     * This situation is considered an anomaly and should not happen under normal circumstances.
     * These "not normal circumstances" primarily include direct sent packet/shareContext modification.
     * {@link ServerPlayerEntity#incrementScreenHandlerSyncId()}
     */
    // if target class is null it is an overlay handler, otherwise it must have same target or be an inheritor
    if (targetClass != null && !targetClass.isInstance(player.currentScreenHandler)) {
      LOGGER.warn("ScreenHandler mismatch for player {}. expected: {}, actual: {}",
          player.getName().getString(), targetClass, player.currentScreenHandler.getClass());
      return null;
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

    long lastTime = lastSendTimes.getLong(uuid);
    long sinceSend = time - lastTime;

    if (sinceSend <= cooldown) {
      return true;
    }

    lastSendTimes.put(uuid, time);
    return false;
  }

  public static void resetCooldowns() {
    lastSendTimes.clear();
  }

}