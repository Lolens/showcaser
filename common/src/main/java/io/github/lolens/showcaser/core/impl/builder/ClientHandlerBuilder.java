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

package io.github.lolens.showcaser.core.impl.builder;

import io.github.lolens.showcaser.core.handler.ClientShareHandler;
import io.github.lolens.showcaser.core.handler.ClientDisplayHandler;
import io.github.lolens.showcaser.api.handler.HandlerResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * Builder used to create your own {@link ClientShareHandler} and {@link ClientDisplayHandler} in a builder manner.
 * <p>
 * Builder combines both handlers and makes it easy to register them.
 *
 * @param <T> Screen that resource is being shared from
 */
@ApiStatus.Internal
public interface ClientHandlerBuilder<T extends Screen> {

  <S extends Screen> ClientHandlerBuilder<S> forScreen(Class<S> screenClass);

  ClientHandlerBuilder<T> createContext(BiFunction<T, Consumer<ShareContext>, HandlerResult> contextCreator);

  ClientHandlerBuilder<T> display(BiConsumer<String, ShareContext> displayHandler);

  ClientHandlerBuilder<T> priority(int priority);

  void register();

}
