package io.github.lolens.showcaser.core.handler.impl;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.api.handler.ProcessResult;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.core.handler.ServerShareHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.function.TriFunction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record ServerShareHandlerImpl<T extends ScreenHandler>(
    Identifier id,
    @Nullable Class<T> handlerClass,
    TriFunction<T, PlayerEntity, ShareContext, ProcessResult> processor
) implements ServerShareHandler<T> {

  @Override
  public @NotNull Identifier getIdentifier() {
    return id;
  }

  @Override
  public @Nullable Class<T> getTargetClass() {
    return handlerClass;
  }

  @Override
  @SuppressWarnings("unchecked")
  public @NotNull ProcessResult handle(PlayerEntity player, ShareContext context) {
    try {
      T handler = handlerClass == null ? null : (T) player.currentScreenHandler;
      return processor.apply(handler, player, context);
    } catch (RuntimeException e) {
      Showcaser.LOGGER.error("Encountered error while processing ShareContext from {}. Context Id: {}",
          player.getName().getString(), context.getId(), e);
      return null;
    }
  }
}