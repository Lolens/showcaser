package io.github.lolens.showcaser.core;

import io.github.lolens.showcaser.api.ShowcaserProvider;
import io.github.lolens.showcaser.api.adapter.ShareContextAdapterRegistry;
import io.github.lolens.showcaser.api.exclusion.ExclusionRegistry;
import io.github.lolens.showcaser.api.handler.ShareHandlerBuilder;
import io.github.lolens.showcaser.api.message.ChatMessageBuilder;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContextFactory;
import io.github.lolens.showcaser.client.impl.messagebuilder.ChatMessageBuilderImpl;
import io.github.lolens.showcaser.client.registry.ExclusionRegistryImpl;
import io.github.lolens.showcaser.client.registry.ShareContextAdapterRegistryImpl;
import io.github.lolens.showcaser.core.impl.ShareContextFactoryImpl;
import io.github.lolens.showcaser.core.impl.builder.impl.ShareHandlerBuilderImpl;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;

public class ShowcaserProviderImpl implements ShowcaserProvider {
  @Override
  public ShareContextFactory contextFactory() {
    return ShareContextFactoryImpl.INSTANCE;
  }

  @Override
  public ShareContextAdapterRegistry adapterRegistry() {
    return ShareContextAdapterRegistryImpl.INSTANCE;
  }

  @Override
  public ExclusionRegistry exclusionRegistry() {
    return ExclusionRegistryImpl.INSTANCE;
  }

  @Override
  public ChatMessageBuilder createChatMessageBuilder(String sender, ShareableResource resource, MessageVerification verified) {
    return ChatMessageBuilderImpl.create(sender, resource, verified);
  }

  @Override
  public ShareHandlerBuilder<Screen, ScreenHandler> shareHandler(Identifier id) {
    return ShareHandlerBuilderImpl.create(id);
  }
}
