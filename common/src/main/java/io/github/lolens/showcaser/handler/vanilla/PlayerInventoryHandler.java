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

package io.github.lolens.showcaser.handler.vanilla;

import io.github.lolens.showcaser.api.ShowcaserAPI;
import io.github.lolens.showcaser.api.adapter.ItemStackAdapter;
import io.github.lolens.showcaser.api.handler.CreateContextResult;
import io.github.lolens.showcaser.api.handler.ProcessResult;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.exception.ServerShareProcessingException;
import io.github.lolens.showcaser.mixin.HandledScreenMixin;
import io.github.lolens.showcaser.util.HandlerUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.MutableText;
import net.minecraft.util.Identifier;

import static io.github.lolens.showcaser.Showcaser.MOD_ID;

public class PlayerInventoryHandler {
  private static final Identifier ID = Identifier.of(MOD_ID, "player_inventory");

  public static void register() {

    ShowcaserAPI.createShareHandlerBuilder(ID)
        .client(client -> client
                .forScreen(InventoryScreen.class)
                .createContext((screen, contextConsumer) -> {
                  Slot slot = ((HandledScreenMixin) screen).showcaser$getFocusedSlot();

                  if (slot instanceof CraftingResultSlot) return CreateContextResult.STOP;

                  if (slot == null || !slot.hasStack()) return CreateContextResult.PASS;

                  ShareContext shareContext = ShowcaserAPI.getContextFactory().create(
                          ID,
                          screen.getScreenHandler().syncId)
                      .withSlotIndex(slot.id);

                  contextConsumer.accept(shareContext);
                  return CreateContextResult.SUCCESS;
                })
            )
        .forHandler(PlayerScreenHandler.class)
        .process((handler, player, context) -> {
          if (!context.hasSlotIndex()) {
            return ProcessResult.rejected("Invalid data. No slot index.");
          }
          int slotIndex = context.getSlotIndex();
          if (!HandlerUtils.isValidSlotIndex(slotIndex, handler)) {
            return ProcessResult.rejected("Slot index out of handler's bounds.");
          }

          ItemStack stack = handler.getSlot(slotIndex).getStack();

          if (stack.isEmpty()) return ProcessResult.nothing();

          ShareContext out = ShowcaserAPI.getContextFactory().create(ID).with("stack", stack);
          return ProcessResult.success(out);
        })
        .client(client -> client
            .display((playerName, context) -> {
              ShareableResource resource = ShowcaserAPI.getAdapterRegistry().adapt(context);

              MutableText text = ShowcaserAPI.createChatMessageBuilder(playerName, resource, MessageVerification.VERIFIED)
                  .build();

              MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(text);
            })
            .adapter(ItemStackAdapter.INSTANCE)
        )
        .register();
  }

}