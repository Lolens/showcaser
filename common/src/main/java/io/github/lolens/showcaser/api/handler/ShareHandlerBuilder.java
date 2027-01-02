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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import org.apache.commons.lang3.function.TriFunction;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Builds one share handler out of its client and server parts. A share goes through three steps:
 * <ol>
 * <li>client: {@code createContext} builds a {@link ShareContext} and sends it to the server</li>
 * <li>server: {@code process} validates it and returns the context to broadcast</li>
 * <li>every client: {@code display} shows the received context</li>
 * </ol>
 * Steps 1 and 3 are set in {@link #client(Consumer)} and are required. Step 2 is optional.
 * <p>
 * Handlers are looked up by {@link ShareContext#getId()} on both sides, so the context returned by
 * {@code process} must keep the identifier of this handler. Clients receive only that context:
 * any data not copied into it is lost.
 * <p>
 * The kind of the handler depends on {@code forScreen} and {@link #forHandler(Class)}:
 * <ul>
 * <li><b>Handled screen</b> (both set): the server verifies the opened screen handler and passes it
 * to {@code process}. The context should carry the screen handler's {@code syncId}.</li>
 * <li><b>Unhandled screen</b> ({@code forScreen} only): the screen has no server-side
 * {@link ScreenHandler}, so there is no screen to verify.</li>
 * <li><b>Overlay</b> (neither set): the client part works on any screen, including blacklisted ones.</li>
 * </ul>
 * <p>
 * {@code process} runs on the logical server, everything inside {@code client(...)} on the logical client.
 * Client classes are absent on a dedicated server: do not refer to them outside of {@code client(...)}.
 * <p>
 * To react to clicks on a message, register a server command that sends a packet to the client,
 * and run it with a click event. {@code EmiHandlerImpl} is an example.
 *
 * @param <H> the screen handler class type
 */
public interface ShareHandlerBuilder<H extends ScreenHandler> {

  /**
   * Sets the screen handler the player must have open.
   * The server will check that player actually has the screen opened.
   * Also {@link #process(TriFunction)} will have the appropriate screen type.
   *
   * @param handlerClass screen handler class (must be a common class)
   * @param <NH>         the screen handler class type
   * @return this builder
   */
  <NH extends ScreenHandler> ShareHandlerBuilder<NH> forHandler(Class<NH> handlerClass);

  /**
   * (2/3) Client -> <strong><u>Server</u></strong> -> Clients
   * <p>
   * Sets what the server does with a received context. Optional: by default the context is
   * passed to the players unchanged, so whatever a client sends is broadcast as is.
   * <p>
   * The context comes from a client and must not be trusted. Prefer reading the shared data
   * from the server state (e.g. by a slot index) over taking it from the context.
   * <p>
   * The processor receives the player's screen handler ({@code null} if {@code forHandler} was
   * not called), the player and the received context. It must not return {@code null}:
   * use {@link ProcessResult} to broadcast, share nothing or reject.
   * <p>
   * Next is {@link ClientShareHandlerBuilder#display(BiConsumer)}
   *
   * @param processor turns the received context into a result
   * @return this builder
   */
  ShareHandlerBuilder<H> process(TriFunction<H, PlayerEntity, ShareContext, ProcessResult> processor);

  /**
   * Configures the client side of the handler. The configurer is executed only on the client,
   * during {@link #register()}. All client-only references (screen classes, display actions,
   * adapters) must live inside it.
   * <p>
   * May be called multiple times: all configurers are applied to the same builder in call order.
   * For every setting the last call wins, except
   * {@link ClientShareHandlerBuilder#adapter(ShareContextAdapter)}, which accumulates.
   *
   * @param configurer configures a client builder
   * @return this builder
   */
  ShareHandlerBuilder<H> client(Consumer<ClientShareHandlerBuilder<?>> configurer);

  /**
   * Registers the handler: the server part on both sides, the client part on the client only.
   *
   * @throws IllegalStateException on the client, if {@code createContext} or {@code display} is not set
   */
  void register();
}
