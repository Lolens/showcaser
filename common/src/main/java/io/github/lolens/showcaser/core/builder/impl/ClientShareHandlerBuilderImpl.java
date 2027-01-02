package io.github.lolens.showcaser.core.builder.impl;

import io.github.lolens.showcaser.api.adapter.ShareContextAdapter;
import io.github.lolens.showcaser.api.handler.ClientShareHandlerBuilder;
import io.github.lolens.showcaser.api.handler.CreateContextResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.client.registry.ClientHandlerRegistry;
import io.github.lolens.showcaser.client.registry.ShareContextAdapterRegistryImpl;
import io.github.lolens.showcaser.core.handler.impl.ClientDisplayHandlerImpl;
import io.github.lolens.showcaser.core.handler.impl.ClientShareHandlerImpl;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public final class ClientShareHandlerBuilderImpl<S extends Screen> implements ClientShareHandlerBuilder<S> {

  private final Identifier id;
  private Class<? extends Screen> screenClass;
  private BiFunction<S, Consumer<ShareContext>, CreateContextResult> contextCreator;
  private BiConsumer<String, ShareContext> displayHandler;
  private final List<ShareContextAdapter> adapters = new ArrayList<>(3);
  private int priority = 100;

  private ClientShareHandlerBuilderImpl(Identifier id) {
    this.id = id;
  }

  public static ClientShareHandlerBuilderImpl<Screen> create(Identifier id) {
    return new ClientShareHandlerBuilderImpl<>(id);
  }

  @Override
  @SuppressWarnings("unchecked")
  public <NS extends Screen> ClientShareHandlerBuilder<NS> forScreen(Class<NS> screenClass) {
    this.screenClass = screenClass;
    return (ClientShareHandlerBuilder<NS>) this;
  }

  @Override
  public ClientShareHandlerBuilder<S> createContext(
      BiFunction<S, Consumer<ShareContext>, CreateContextResult> contextCreator) {
    this.contextCreator = contextCreator;
    return this;
  }

  @Override
  public ClientShareHandlerBuilder<S> display(BiConsumer<String, ShareContext> displayHandler) {
    this.displayHandler = displayHandler;
    return this;
  }

  @Override
  public ClientShareHandlerBuilder<S> adapter(ShareContextAdapter adapter) {
    this.adapters.add(adapter);
    return this;
  }

  @Override
  public ClientShareHandlerBuilder<S> priority(int priority) {
    this.priority = priority;
    return this;
  }

  public void register() {
    Objects.requireNonNull(contextCreator, "createContext(...) must be set on the client. (%s)".formatted(id));
    Objects.requireNonNull(displayHandler, "display(...) must be set on the client. (%s)".formatted(id));

    //noinspection unchecked
    ClientHandlerRegistry.addClientShareHandler(
        new ClientShareHandlerImpl<>(id, (Class<S>) screenClass, contextCreator, priority));
    ClientHandlerRegistry.addClientDisplayHandler(
        new ClientDisplayHandlerImpl(id, displayHandler));

    if (!adapters.isEmpty()) {
      adapters.forEach(adapter ->
          ShareContextAdapterRegistryImpl.INSTANCE.register(id, adapter));
    }
  }
}