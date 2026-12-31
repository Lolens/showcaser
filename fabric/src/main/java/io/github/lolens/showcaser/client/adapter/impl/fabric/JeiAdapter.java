package io.github.lolens.showcaser.client.adapter.impl.fabric;

import dev.architectury.fluid.FluidStack;
import io.github.lolens.showcaser.api.adapter.ShareContextAdapter;
import io.github.lolens.showcaser.api.resource.impl.ShareableFluidStack;
import io.github.lolens.showcaser.api.resource.impl.ShareableItemStack;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class JeiAdapter implements ShareContextAdapter {

  public static final JeiAdapter INSTANCE = new JeiAdapter();

  @Override
  public @NotNull Optional<ShareableResource> adapt(@NotNull ShareContext context) {
    NbtCompound entryNbt = context.getCompound("entry");

    String type = context.getString("type");

    switch (type) {
      case "minecraft:item" -> {
        ItemStack stack = ItemStack.fromNbt(entryNbt);
        return Optional.of(new ShareableItemStack(stack));
      }
      case "minecraft:fluid" -> {
        FluidStack stack = FluidStack.read(entryNbt);
        return Optional.of(new ShareableFluidStack(stack));
      }
    }
    return Optional.empty();
  }
}
