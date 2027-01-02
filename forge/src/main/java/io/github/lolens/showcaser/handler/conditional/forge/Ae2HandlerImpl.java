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

package io.github.lolens.showcaser.handler.conditional.forge;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.me.common.RepoSlot;
import appeng.menu.AEBaseMenu;
import appeng.menu.me.common.GridInventoryEntry;
import appeng.menu.me.common.MEStorageMenu;
import appeng.menu.slot.FakeSlot;
import appeng.menu.slot.PatternTermSlot;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import io.github.lolens.showcaser.api.ShowcaserAPI;
import io.github.lolens.showcaser.api.handler.CreateContextResult;
import io.github.lolens.showcaser.api.handler.ProcessResult;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.client.adapter.impl.forge.Ae2Adapter;
import io.github.lolens.showcaser.forge.mixin.MEStorageMenuInvoker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.MutableText;
import net.minecraft.util.Identifier;

import static io.github.lolens.showcaser.Showcaser.MOD_ID;
import static io.github.lolens.showcaser.util.HandlerUtils.getHandler;

@SuppressWarnings("rawtypes")
public class Ae2HandlerImpl {
  private static final Identifier ID = Identifier.of(MOD_ID, "ae2");

  public static void register() {

    if (Platform.getEnvironment() == Env.CLIENT) {
      ShowcaserAPI.getExclusionRegistry().blacklistWithInheritors(UpgradeableScreen.class);
    }

    ShowcaserAPI.createShareHandlerBuilder(ID)
        .client(client -> client
            .forScreen(MEStorageScreen.class)
            .createContext((screen, contextConsumer) -> {
              Slot slot = screen.getSlotUnderMouse();

              // prevent fallback handler handling for slots that can be filled with ghost items
              if (slot instanceof FakeSlot || slot instanceof PatternTermSlot) return CreateContextResult.STOP;

              if (slot instanceof RepoSlot repoSlot && repoSlot.hasStack()) {

                GridInventoryEntry entry = repoSlot.getEntry();

                // for cases when "something" is 0 and displayed for crafting availability reason
                if (entry.getStoredAmount() == 0) return CreateContextResult.STOP;

                ShareContext context = ShowcaserAPI.getContextFactory().create(
                    ID,
                    screen.getScreenHandler().syncId
                ).with("serial", entry.getSerial());

                contextConsumer.accept(context);
                return CreateContextResult.SUCCESS;
              }
              return CreateContextResult.PASS;
            })
        )
        .forHandler(AEBaseMenu.class)
        .process((aeBaseMenu, player, context) -> {
          MEStorageMenu menu = (MEStorageMenu) getHandler(player);

          long serial = context.getLong("serial");

          AEKey key = ((MEStorageMenuInvoker) menu).showcaser$getStackBySerial(serial);

          long amount = menu.getHost().getInventory().extract(
              key,
              Long.MAX_VALUE,
              Actionable.SIMULATE,
              menu.getActionSource()
          );

          NbtCompound keyCompound = key.toTagGeneric();
          ShareContext out = ShowcaserAPI.getContextFactory().create(ID)
              .with("key", keyCompound)
              .withAmount(amount); // amount in droplets on fabric. Gets converted at display
          return ProcessResult.success(out);
        })
        .client(client -> client
            .display((player, context) -> {
              ShareableResource resource = ShowcaserAPI.getAdapterRegistry().adapt(context);

              MutableText text = ShowcaserAPI.createChatMessageBuilder(player, resource, MessageVerification.VERIFIED)
                  .showAmount(true)
                  .build();

              MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(text);
            })
            .adapter(Ae2Adapter.INSTANCE)
        )
        .register();

  }

}