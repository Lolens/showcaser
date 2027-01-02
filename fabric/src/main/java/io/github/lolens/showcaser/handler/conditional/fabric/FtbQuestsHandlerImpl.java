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

package io.github.lolens.showcaser.handler.conditional.fabric;

import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.TeamData;
import io.github.lolens.showcaser.api.ShowcaserAPI;
import io.github.lolens.showcaser.api.handler.CreateContextResult;
import io.github.lolens.showcaser.api.resource.impl.EmptyResource;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.client.render.ActionClickEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;


import static io.github.lolens.showcaser.Showcaser.MOD_ID;

public class FtbQuestsHandlerImpl {
  private static final Identifier ID = Identifier.of(MOD_ID, "ftbquests");


  public static void register() {
    ShowcaserAPI.createShareHandlerBuilder(ID)
        .client(client -> client
            .forScreen(ScreenWrapper.class) // workaround to handle ftblib screens
            .createContext((screen, contextConsumer) -> {
              if (screen.getGui() instanceof QuestScreen questScreen) {

                // true if quest book is opened and no quest selected
                if (questScreen.getViewedQuest() == null) return CreateContextResult.STOP;

                long questId = questScreen.getViewedQuest().getId();

                contextConsumer.accept(
                    ShowcaserAPI.getContextFactory().create(ID)
                        .with("questId", questId)
                );

                return CreateContextResult.SUCCESS;
              }

              return CreateContextResult.PASS;
            })
            .display((player, context) -> {
              long questId = context.getLong("questId");
              Quest quest = ClientQuestFile.INSTANCE.getQuest(questId);
              if (quest == null) return;

              MutableText text = ShowcaserAPI.createChatMessageBuilder(player, new EmptyResource(), MessageVerification.NONE)
                  .withWidth(0)
                  .withForcedDisplayName(quest.getTitle())
                  .withClickEvent(new ActionClickEvent(() -> onClick(quest)))
                  .withFormatting(Formatting.UNDERLINE)
                  .withTranslationKey("showcaser.chat.share_message.quest")
                  .build();

              MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(text);
            })
        )
        .register();
  }

  private static void onClick(Quest quest) {
    if (!quest.isVisible(ClientQuestFile.INSTANCE.selfTeamData)) {
      MinecraftClient.getInstance().player.sendMessage(
          Text.translatable("showcaser.chat.share_message.quest.not_visible").formatted(Formatting.RED),
          true
      );
      return;
    }
    ClientQuestFile.openGui(quest, true);
  }

}