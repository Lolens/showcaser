package io.github.lolens.showcaser.api.adapter;

import io.github.lolens.showcaser.api.ShowcaserAPI;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import org.jetbrains.annotations.NotNull;

/**
 * Accessed from {@link ShowcaserAPI#getAdapterRegistry()}
 */
public interface ShareContextAdapterRegistry {

  /**
   * Converts a {@link ShareContext} into a {@link ShareableResource} by trying
   * every adapter registered for {@link ShareContext#getId()}, in priority order,
   * until one returns a non-empty result.
   *
   * @param context the context to adapt
   * @return the resource produced by the first matching adapter
   * @throws IllegalStateException if no adapter is registered for its identifier, or if every registered adapter can't handle it
   * @see ShareContextAdapter
   */
  @NotNull ShareableResource adapt(@NotNull ShareContext context);

}
