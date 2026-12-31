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

package io.github.lolens.showcaser.api.message;

import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Builds the chat message that announces a shared resource: the sender's name,
 * an icon with a tooltip and the resource name.
 */
public interface ChatMessageBuilder {

  /**
   * Sets the horizontal space reserved for the icon. The default is {@code 8}.
   *
   * @param width icon width, {@code 0} to reserve no space
   * @return this builder
   */
  ChatMessageBuilder withWidth(int width);

  /**
   * Sets whether the resource name is wrapped in square brackets. Enabled by default.
   *
   * @param use {@code true} to add brackets
   * @return this builder
   */
  ChatMessageBuilder useBrackets(boolean use);

  /**
   * Sets whether the resource is asked to include its amount in the name.
   * Enabled by default.
   *
   * @param show {@code true} to show the amount
   * @return this builder
   */
  ChatMessageBuilder showAmount(boolean show);

  /**
   * Sets the action performed when the icon or the resource name is clicked.
   * There is none by default.
   *
   * @param event click event
   * @return this builder
   */
  ChatMessageBuilder withClickEvent(ClickEvent event);

  /**
   * Sets the formatting of the resource name. Replaces formatting set earlier.
   * Styles already defined by the name itself take precedence.
   *
   * @param formatting formatting to apply
   * @return this builder
   */
  ChatMessageBuilder withFormatting(Formatting... formatting);

  /**
   * Sets the translation key of the whole message.
   * The default is {@code showcaser.chat.share_message}.
   * <p>
   * The translation receives two arguments: the sender's name and the icon with the resource name.
   *
   * @param key translation key
   * @return this builder
   */
  ChatMessageBuilder withTranslationKey(String key);

  /**
   * Sets a name to display instead of the resource's own name.
   *
   * @param name name to display
   * @return this builder
   */
  ChatMessageBuilder withForcedDisplayName(Text name);

  /**
   * Creates the message from the current settings. It is not sent anywhere.
   *
   * @return the message text
   */
  MutableText build();

}
