package io.github.lolens.showcaser.core.handler.impl;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.api.handler.CreateContextResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.core.handler.ClientShareHandler;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Consumer;

public record ClientShareHandlerImpl<T extends Screen>(
    Identifier id,
    @Nullable Class<T> screenClass,
    BiFunction<T, Consumer<ShareContext>, CreateContextResult> creator,
    int priority
) implements ClientShareHandler<T> {

  @Override
  public @NotNull Identifier getIdentifier() {
    return id;
  }

  @Override
  public @Nullable Class<T> getTargetClass() {
    return screenClass;
  }

  @Override
  public int getPriority() {
    return priority;
  }

  @Override
  @SuppressWarnings("unchecked")
  public @NotNull CreateContextResult createContext(
      @NotNull Screen screen, @NotNull Consumer<ShareContext> consumer) {
    try {
      return creator.apply((T) screen, consumer);
    } catch (RuntimeException e) {
      Showcaser.LOGGER.error("Encountered error while creating ShareContext for screen {}",
          screen.getClass().getName(), e);
      return CreateContextResult.PASS;
    }
  }
}