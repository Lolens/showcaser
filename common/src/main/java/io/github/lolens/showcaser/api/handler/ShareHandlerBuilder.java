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

import io.github.lolens.showcaser.api.ShowcaserAPI;
import io.github.lolens.showcaser.api.adapter.ShareContextAdapter;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.api.sharecontext.ShareContextFactory;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import org.apache.commons.lang3.function.TriFunction;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Describes one share handler: both its client and its server side.
 * <p>
 * The kind of the handler is defined by the calls made:
 * <ul>
 * <li>neither {@code forScreen} nor {@code forHandler}: an overlay, not bound to a particular screen</li>
 * <li>{@code forScreen} only: a screen without a {@link ScreenHandler}</li>
 * <li>{@code forScreen} and {@code forHandler}: a screen backed by a {@link ScreenHandler}</li>
 * </ul>
 * Call {@code forScreen} before {@code createContext}, and {@code forHandler} before {@code process},
 * because they define the types of the arguments.
 * <p>
 * {@code process} runs on the logical server, {@code createContext} and {@code display} on the logical client.
 * <p>
 * Client classes do not exist on a dedicated server. Therefore the screen class and the context creator
 * are passed as suppliers, which are only called on the client. Do not refer to client classes
 * outside of them.
 * <p>
 * A simplified player inventory handler:
 * <pre>{@code
 * private static final Identifier ID = Identifier.of(YOUR_MOD_ID, "my_inventory");
 *
 * public static void register() {
 *   ShowcaserAPI.createShareHandlerBuilder(ID)
 *       .forScreen(() -> InventoryScreen.class)
 *       .createContext(() -> (screen, contextConsumer) -> {
 *         // the focused slot is protected, so a mixin accessor is needed
 *         Slot slot = ((HandledScreenMixin) screen).showcaser$getFocusedSlot();
 *
 *         // a crafting result is not owned by the player: share nothing
 *         if (slot instanceof CraftingResultSlot) return HandlerResult.STOP;
 *
 *         // nothing hovered: let other handlers try
 *         if (slot == null || !slot.hasStack()) return HandlerResult.PASS;
 *
 *         contextConsumer.accept(ShowcaserAPI.getContextFactory()
 *             .create(ID, screen.getScreenHandler().syncId)
 *             .withSlotIndex(slot.id));
 *         return HandlerResult.SUCCESS;
 *       })
 *       .forHandler(PlayerScreenHandler.class)
 *       .process((handler, player, context) -> {
 *         // the index comes from the client, so check it
 *         int index = context.getSlotIndex();
 *         if (index < 0 || index >= handler.slots.size()) return null;
 *
 *         ItemStack stack = handler.getSlot(index).getStack();
 *         if (stack.isEmpty()) return null;
 *
 *         return ShowcaserAPI.getContextFactory().create(ID).withItemStack(stack);
 *       })
 *       .display((sender, context) -> {
 *         ShareableResource resource = ShowcaserAPI.getAdapterRegistry().adapt(context);
 *
 *         MutableText text = ShowcaserAPI
 *             .createChatMessageBuilder(sender, resource, MessageVerification.VERIFIED)
 *             .build();
 *
 *         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(text);
 *       })
 *       .adapter(ShareContextAdapters.itemStack(ID))
 *       .register();
 * }
 * }</pre>
 * <p>
 * To react to clicks on a message, register a server command that sends a packet to the client,
 * and run it with a click event. {@code EmiHandlerImpl} is an example.
 *
 * @param <S> the screen class type
 * @param <H> the screen handler class type
 */
public interface ShareHandlerBuilder<S extends Screen, H extends ScreenHandler> {

  /**
   * Binds the handler to a screen class. Without this call the handler is an overlay.
   *
   * @param screenClass supplies the screen class; called on the client only, must not return {@code null}
   * @param <NS>        the screen class type
   * @return this builder
   */
  <NS extends Screen> ShareHandlerBuilder<NS, H> forScreen(Supplier<Class<NS>> screenClass);

  /**
   * Sets the screen handler the player must have open. Showcaser checks it on the server
   * for contexts that carry a sync id.
   *
   * @param handlerClass screen handler class
   * @param <NH>         the screen handler class type
   * @return this builder
   */
  <NH extends ScreenHandler> ShareHandlerBuilder<S, NH> forHandler(Class<NH> handlerClass);

  /**
   * (1/3) Sets how a {@link ShareContext} is made from the opened screen. Required on the client.
   * <p>
   * The creator receives the screen and a consumer. Put the data needed by the server into a context
   * created with {@link ShareContextFactory}, pass it to the consumer and return
   * {@link HandlerResult#SUCCESS}. A context that is not passed to the consumer is not sent.
   * <p>
   * Several handlers may be tried for one screen, so the creator may not be called at all
   * if another handler stops the chain. See {@link HandlerResult}.
   *
   * @param contextCreator supplies the creator; called on the client only
   * @return this builder
   */
  ShareHandlerBuilder<S, H> createContext(
      Supplier<BiFunction<S, Consumer<ShareContext>, HandlerResult>> contextCreator);

  /**
   * (2/3) Sets what the server does with a received context. Optional: by default the context
   * is passed to the players unchanged.
   * <p>
   * The data comes from a client and must not be trusted. If the resource is available on the server,
   * read it there and build a new context containing only what is needed for display.
   * <p>
   * The first argument is the player's screen handler, or {@code null} if {@code forHandler}
   * was not called. Return {@code null} to share nothing.
   *
   * @param processor turns the received context into the one sent to players
   * @return this builder
   */
  ShareHandlerBuilder<S, H> process(TriFunction<H, PlayerEntity, ShareContext, ShareContext> processor);

  /**
   * (3/3) Sets how a shared resource is shown. It runs on every receiving client. Required on the client.
   * <p>
   * The arguments are the sender's name and the context returned by the server. Usually the context
   * is turned into a {@link ShareableResource} with {@link ShowcaserAPI#getAdapterRegistry()}
   * and shown in chat with
   * {@link ShowcaserAPI#createChatMessageBuilder(String, ShareableResource, MessageVerification)}.
   *
   * @param display shows the shared resource
   * @return this builder
   */
  ShareHandlerBuilder<S, H> display(BiConsumer<String, ShareContext> display);

  /**
   * Adds an adapter to the adapter registry on {@link #register()}, on the client only.
   * May be called several times.
   *
   * @param adapter adapter to register
   * @return this builder
   */
  ShareHandlerBuilder<S, H> adapter(ShareContextAdapter adapter);

  /**
   * Sets the order among handlers that target the same screen. Lower values run first.
   * The default is {@code 100}.
   *
   * @param priority priority of the client handler
   * @return this builder
   */
  ShareHandlerBuilder<S, H> priority(int priority);

  /**
   * Registers the handler: the server part on both sides, the client part on the client only.
   *
   * @throws NullPointerException on the client, if {@code createContext} or {@code display} was not set
   */
  void register();

}
