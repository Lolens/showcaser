package io.github.lolens.showcaser.core.builder.impl;

import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import io.github.lolens.showcaser.api.handler.ClientShareHandlerBuilder;
import io.github.lolens.showcaser.api.handler.ProcessResult;
import io.github.lolens.showcaser.api.handler.ShareHandlerBuilder;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.core.handler.impl.ServerShareHandlerImpl;
import io.github.lolens.showcaser.registry.ServerHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.function.TriFunction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class ShareHandlerBuilderImpl<H extends ScreenHandler>
    implements ShareHandlerBuilder<H> {

  private final Identifier id;

  private Class<H> handlerClass; // null: unhandled screen
  private final List<Consumer<ClientShareHandlerBuilder<?>>> clientConfigurers = new ArrayList<>();

  private TriFunction<H, PlayerEntity, ShareContext, ProcessResult> processor =
      (h, entity, context) -> ProcessResult.success(context);

  private ShareHandlerBuilderImpl(Identifier id) {
    this.id = id;
  }

  public static ShareHandlerBuilder<ScreenHandler> create(Identifier id) {
    return new ShareHandlerBuilderImpl<>(id);
  }

  @Override
  @SuppressWarnings("unchecked")
  public <NH extends ScreenHandler> ShareHandlerBuilder<NH> forHandler(Class<NH> handlerClass) {
    this.handlerClass = (Class<H>) handlerClass;
    return (ShareHandlerBuilder<NH>) this;
  }

  @Override
  public ShareHandlerBuilder<H> process(
      TriFunction<H, PlayerEntity, ShareContext, ProcessResult> processor) {
    this.processor = processor;
    return this;
  }

  @Override
  public ShareHandlerBuilder<H> client(Consumer<ClientShareHandlerBuilder<?>> configurer) {
    this.clientConfigurers.add(configurer);
    return this;
  }

  @Override
  public void register() {
    ServerHandlerRegistry.addServerHandler(
        new ServerShareHandlerImpl<>(id, handlerClass, processor));


    if (Platform.getEnvironment() != Env.CLIENT) return;

    var clientBuilder = ClientShareHandlerBuilderImpl.create(id);
    clientConfigurers.forEach(c -> c.accept(clientBuilder));
    clientBuilder.register();
  }
}