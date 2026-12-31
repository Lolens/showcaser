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

package io.github.lolens.showcaser.core.impl.builder.impl;

import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import io.github.lolens.showcaser.api.adapter.ShareContextAdapter;
import io.github.lolens.showcaser.api.handler.ShareHandlerBuilder;
import io.github.lolens.showcaser.api.handler.HandlerResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.client.registry.ShareContextAdapterRegistryImpl;
import io.github.lolens.showcaser.registry.ServerHandlerRegistry;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.function.TriFunction;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ShareHandlerBuilderImpl<S extends Screen, H extends ScreenHandler>
    implements ShareHandlerBuilder<S, H> {

  private final Identifier id;

  private Supplier<Class<S>> screenClass; // null: overlay
  private Class<H> handlerClass; // null: unhandled screen

  private Supplier<BiFunction<S, Consumer<ShareContext>, HandlerResult>> contextCreator;
  private TriFunction<H, PlayerEntity, ShareContext, ShareContext> processor = (h, entity, context) -> context;
  private BiConsumer<String, ShareContext> display;
  private final List<ShareContextAdapter> adapters = new ArrayList<>(3);
  private int priority = 100;

  private ShareHandlerBuilderImpl(Identifier id) {
    this.id = id;
  }

  public static ShareHandlerBuilder<Screen, ScreenHandler> create(Identifier id) {
    return new ShareHandlerBuilderImpl<>(id);
  }

  @SuppressWarnings("unchecked")
  public <NS extends Screen> ShareHandlerBuilder<NS, H> forScreen(Supplier<Class<NS>> screenClass) {
    var self = (ShareHandlerBuilderImpl<NS, H>) this;
    self.screenClass = screenClass;
    return self;
  }


  @SuppressWarnings("unchecked")
  public <NH extends ScreenHandler> ShareHandlerBuilder<S, NH> forHandler(Class<NH> handlerClass) {
    var self = (ShareHandlerBuilderImpl<S, NH>) this;
    self.handlerClass = handlerClass;
    return self;
  }

  public ShareHandlerBuilderImpl<S, H> process(TriFunction<H, PlayerEntity, ShareContext, ShareContext> processor) {
    this.processor = processor;
    return this;
  }

  public ShareHandlerBuilderImpl<S, H> createContext(Supplier<BiFunction<S, Consumer<ShareContext>, HandlerResult>> contextCreator) {
    this.contextCreator = contextCreator;
    return this;
  }

  public ShareHandlerBuilderImpl<S, H> display(BiConsumer<String, ShareContext> display) {
    this.display = display;
    return this;
  }

  public ShareHandlerBuilderImpl<S, H> adapter(ShareContextAdapter adapter) {
    this.adapters.add(adapter);
    return this;
  }

  public ShareHandlerBuilderImpl<S, H> priority(int priority) {
    this.priority = priority;
    return this;
  }

  public void register() {
    ServerHandlerRegistry.addServerHandler(
        new ServerShareHandlerImpl<>(id, handlerClass, processor));

    if (Platform.getEnvironment() != Env.CLIENT) return;

    Objects.requireNonNull(contextCreator, "createContext(...) must be set before register() on the client");
    Objects.requireNonNull(display, "display(...) must be set before register() on the client");

    ClientHandlerBuilderImpl.create(id)
        .forScreen(screenClass == null ? null : screenClass.get())
        .createContext(contextCreator.get())
        .display(display)
        .priority(priority)
        .register();

    if (!adapters.isEmpty()) {
      adapters.forEach(adapter -> {
        ShareContextAdapterRegistryImpl.INSTANCE.register(this.id, adapter);
      });
    }
  }
}