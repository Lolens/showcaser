package io.github.lolens.showcaser.api;

import io.github.lolens.showcaser.api.adapter.ShareContextAdapterRegistry;
import io.github.lolens.showcaser.api.exclusion.ExclusionRegistry;
import io.github.lolens.showcaser.api.handler.ShareHandlerBuilder;
import io.github.lolens.showcaser.api.message.ChatMessageBuilder;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContextFactory;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;

public interface ShowcaserProvider {

  ShareContextFactory contextFactory();

  ShareContextAdapterRegistry adapterRegistry();

  ExclusionRegistry exclusionRegistry();

  ChatMessageBuilder createChatMessageBuilder(
      String sender,
      ShareableResource resource,
      MessageVerification verified
  );

  ShareHandlerBuilder<Screen, ScreenHandler> shareHandler(Identifier id);

}
