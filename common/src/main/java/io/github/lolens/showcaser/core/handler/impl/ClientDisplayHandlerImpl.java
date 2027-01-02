package io.github.lolens.showcaser.core.handler.impl;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import io.github.lolens.showcaser.core.handler.ClientDisplayHandler;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public record ClientDisplayHandlerImpl(
    Identifier id,
    BiConsumer<String, ShareContext> action
) implements ClientDisplayHandler {

  @Override
  public @NotNull Identifier getIdentifier() { return id; }

  @Override
  public void display(@NotNull String sender, @NotNull ShareContext context) {
    try {
      action.accept(sender, context);
    } catch (RuntimeException e) {
      Showcaser.LOGGER.error("Encountered error while displaying ShareContext from {}. Context Id: {}",
          sender, context.getId(), e);
    }
  }
}