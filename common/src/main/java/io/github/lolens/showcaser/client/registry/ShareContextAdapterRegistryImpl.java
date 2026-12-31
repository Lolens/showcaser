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

package io.github.lolens.showcaser.client.registry;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.api.adapter.ShareContextAdapter;
import io.github.lolens.showcaser.api.adapter.ShareContextAdapterRegistry;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side registry that maps a handler's {@link Identifier} to the
 * {@link ShareContextAdapter}s of that handler.
 * <p>
 * Adapters are tried in ascending {@link ShareContextAdapter#getPriority()} order;
 * the first one that returns a non-empty {@link Optional} wins.
 */
public final class ShareContextAdapterRegistryImpl implements ShareContextAdapterRegistry {

  public static final ShareContextAdapterRegistryImpl INSTANCE = new ShareContextAdapterRegistryImpl();

  private static final Comparator<ShareContextAdapter> ADAPTER_COMPARATOR =
      Comparator.comparingInt(ShareContextAdapter::getPriority);

  private final Map<Identifier, List<ShareContextAdapter>> adapters = new ConcurrentHashMap<>();

  private ShareContextAdapterRegistryImpl() {}

  /**
   * Registers an adapter for a handler. The same instance may be registered
   * for several handlers; registering it twice for one handler has no effect.
   *
   * @param handlerId identifier of the handler
   * @param adapter   adapter to register
   */
  public void register(@NotNull Identifier handlerId, @NotNull ShareContextAdapter adapter) {
    Objects.requireNonNull(adapter);

    adapters.compute(handlerId, (id, old) -> {
      List<ShareContextAdapter> list = old == null ? new ArrayList<>() : new ArrayList<>(old);
      if (list.contains(adapter)) {
        Showcaser.LOGGER.warn("Adapter {} is already registered for {}", adapter.getClass().getName(), id);
        return old;
      }

      list.add(adapter);
      list.sort(ADAPTER_COMPARATOR);
      Showcaser.LOGGER.debug("Registered context adapter for handler with id {}", id);
      return List.copyOf(list);
    });
  }

  @Override
  public @NotNull ShareableResource adapt(@NotNull ShareContext context) {
    Identifier handlerId = context.getId();
    List<ShareContextAdapter> found = adapters.get(handlerId);

    if (found == null) {
      throw new IllegalStateException("No adapters are registered for requested handler id: " + handlerId);
    }

    for (ShareContextAdapter adapter : found) {
      try {
        Optional<ShareableResource> resource = adapter.adapt(context);
        if (resource.isPresent()) return resource.get();
      } catch (Exception e) {
        Showcaser.LOGGER.error("Adapter {} of handler {} failed to create ShareableResource",
            adapter.getClass().getName(), handlerId, e);
      }
    }

    throw new IllegalStateException("No adapters can handle context. Context: " + context);
  }

}