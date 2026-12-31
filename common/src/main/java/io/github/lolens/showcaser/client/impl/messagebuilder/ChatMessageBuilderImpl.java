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

package io.github.lolens.showcaser.client.impl.messagebuilder;

import io.github.lolens.showcaser.api.message.ChatMessageBuilder;
import io.github.lolens.showcaser.api.resource.impl.EmptyResource;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.impl.ShareableItemStack;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.client.render.RenderableHoverEvent;
import io.github.lolens.showcaser.config.ConfigManager;
import io.github.lolens.showcaser.util.ResourceUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;

import static io.github.lolens.showcaser.util.ResourceUtils.*;

public final class ChatMessageBuilderImpl implements ChatMessageBuilder {

  private final String senderName;
  private final ShareableResource resource;
  private final MessageVerification messageVerification;

  private float iconWidth = 8;
  private boolean useBrackets = true;
  private boolean showAmount = true;
  private ClickEvent clickEvent;
  private Style contentStyle = Style.EMPTY;
  private String translationKey = "showcaser.chat.share_message";
  private Text forcedName;

  private ChatMessageBuilderImpl(
      String senderName,
      ShareableResource resource,
      MessageVerification messageVerification
  ) {
    this.senderName = senderName;
    this.resource = resource;
    this.messageVerification = messageVerification;
  }

  public static ChatMessageBuilderImpl create(
      String sender,
      ShareableResource resource,
      MessageVerification verified
  ) {
    return new ChatMessageBuilderImpl(sender, resource, verified);
  }

  // === BUILDER METHODS ===

  public ChatMessageBuilderImpl withWidth(int width) {
    this.iconWidth = width;
    return this;
  }

  public ChatMessageBuilderImpl useBrackets(boolean use) {
    this.useBrackets = use;
    return this;
  }

  public ChatMessageBuilderImpl showAmount(boolean show) {
    this.showAmount = show;
    return this;
  }

  public ChatMessageBuilderImpl withClickEvent(ClickEvent event) {
    this.clickEvent = event;
    return this;
  }

  public ChatMessageBuilderImpl withFormatting(Formatting... formatting) {
    this.contentStyle = Style.EMPTY.withFormatting(formatting);
    return this;
  }

  public ChatMessageBuilderImpl withTranslationKey(String key) {
    this.translationKey = key;
    return this;
  }

  public ChatMessageBuilderImpl withForcedDisplayName(Text name) {
    this.forcedName = name;
    return this;
  }

  public MutableText build() {

    RenderableHoverEvent hoverEvent = buildHoverEvent();

    MutableText marker = Text.literal(String.valueOf(ResourceUtils.MARKER))
        .styled(style -> style
            .withClickEvent(clickEvent)
            .withHoverEvent(hoverEvent)
            // for items with rarity use rarity even for brackets
            .withFormatting(resource instanceof ShareableItemStack itemStack
                ? itemStack.getRarity().formatting
                : Formatting.WHITE)
        );

    MutableText content = buildName().copy(); // name

    if (!contentStyle.isEmpty()) {
      content = content.styled(style -> style.withParent(contentStyle)); // styles
    }

    MutableText displayText = useBrackets ? Texts.bracketed(content) : content; // brackets

    String indent = INV_CHAR_STR.repeat(hoverEvent.getSpacesToFill());

    // there is already leading space in front of marker in lang "%s shared %s",
    return Text.translatable(
        translationKey,
        senderName,
        resource instanceof EmptyResource ?
            marker.append(indent).append(displayText) :
            marker.append(indent).append(SPACE_STR).append(displayText)

    );

  }

  // === HELPERS ===

  private Text buildName() {
    Text name;
    if (forcedName != null) {
      name = forcedName;
    } else if (ConfigManager.getClientConfig().ignoreCustomNames) {
      name = resource.getOriginalName();
    } else {
      name = resource.getDisplayName();
    }

    return showAmount ? resource.withAmount(name) : name;
  }

  private RenderableHoverEvent buildHoverEvent() {

    // use marked default stack tooltip for stacks and custom text for everything else
    if (resource instanceof ShareableItemStack itemStack) {
      ItemStack copy = ResourceUtils.markStackVerified(itemStack.getStack(), messageVerification);

      if (ConfigManager.getClientConfig().ignoreCustomNames) copy.setCustomName(null);

      return new RenderableHoverEvent(
          iconWidth,
          resource,
          copy
      );
    } else {
      Text fullTooltip = markTooltip(resource, messageVerification);
      return new RenderableHoverEvent(
          iconWidth,
          resource,
          fullTooltip
      );
    }
  }

}