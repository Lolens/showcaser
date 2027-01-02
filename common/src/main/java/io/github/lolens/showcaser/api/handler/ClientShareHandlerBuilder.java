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

package io.github.lolens.showcaser.api.handler;

import io.github.lolens.showcaser.api.adapter.ShareContextAdapter;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import net.minecraft.client.gui.screen.Screen;
import org.apache.commons.lang3.function.TriFunction;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * Client side of a share handler. Configured lazily via
 * {@link ShareHandlerBuilder#client(Consumer)}; the lambda body runs only on the client.
 * @param <S> the screen class type
 */
public interface ClientShareHandlerBuilder<S extends Screen> {

  /**
   * Binds this handler to a screen class. Sets the type for the {@link #createContext}.
   * <p>
   * Subsequent calls override previous ones. Do not call this more than once.
   * <p>
   * <strong>If target screen is {@code null} or wasn't set at all for a handler then it is
   * considered an overlay handler and works on every screen, even blacklisted ones.</strong>
   *
   * @param screenClass screen class
   * @param <NS>        the screen class type
   * @return this builder, re-typed to {@code NS}
   */
  <NS extends Screen> ClientShareHandlerBuilder<NS> forScreen(Class<NS> screenClass);

  /**
   * (1/3) <strong><u>Client</u></strong> -> Server -> Clients
   * <p>
   * Sets how a {@link ShareContext} is made from the opened screen.
   * <p>
   * Subsequent calls override previous ones.
   * <p>
   * Next is {@link ShareHandlerBuilder#process(TriFunction)}
   *
   * @param contextCreator creator function
   * @return this builder
   * @see CreateContextResult
   */
  ClientShareHandlerBuilder<S> createContext(
      BiFunction<S, Consumer<ShareContext>, CreateContextResult> contextCreator);

  /**
   * (3/3) Client -> Server -> <strong><u>Clients</u></strong>
   * <p>
   * Sets how a shared resource is shown on every receiving client.
   * <p>
   * Subsequent calls override previous ones.
   *
   * @param display display action
   * @return this builder
   */
  ClientShareHandlerBuilder<S> display(BiConsumer<String, ShareContext> display);

  /**
   * Adds an adapter to the adapter registry on registration.
   * May be called several times to register multiple adapters.
   * <p>
   * The adapters are registered per-handler, which means that each handler has a list of adapters which it sets up itself.
   * Note that many adapters may share a single handler instance and vice versa.
   *
   * @param adapter adapter to register
   * @return this builder
   */
  ClientShareHandlerBuilder<S> adapter(ShareContextAdapter adapter);

  /**
   * Sets the order among handlers that target the same screen. Lower values run first.
   * Default is {@code 100}.
   * <p>
   * Subsequent calls override previous ones.
   *
   * @param priority priority of the client handler
   * @return this builder
   */
  ClientShareHandlerBuilder<S> priority(int priority);
}