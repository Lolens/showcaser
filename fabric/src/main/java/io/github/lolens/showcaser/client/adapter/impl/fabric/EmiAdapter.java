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

package io.github.lolens.showcaser.client.adapter.impl.fabric;

import com.google.gson.JsonElement;
import dev.architectury.fluid.FluidStack;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.FluidEmiStack;
import dev.emi.emi.api.stack.ItemEmiStack;
import dev.emi.emi.api.stack.serializer.EmiIngredientSerializer;
import io.github.lolens.showcaser.api.adapter.ShareContextAdapter;
import io.github.lolens.showcaser.api.resource.impl.ShareableFluidStack;
import io.github.lolens.showcaser.api.resource.impl.ShareableItemStack;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.api.sharecontext.ShareContext;
import net.minecraft.fluid.Fluid;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class EmiAdapter implements ShareContextAdapter {

  public static final EmiAdapter INSTANCE = new EmiAdapter();

  @SuppressWarnings("UnstableApiUsage")
  @Override
  public @NotNull Optional<ShareableResource> adapt(@NotNull ShareContext context) {
    if (!context.hasJsonElement()) return Optional.empty();

    JsonElement json = context.getJsonElement();
    EmiIngredient ingredient = EmiIngredientSerializer.getDeserialized(json);

    if (ingredient instanceof ItemEmiStack emiStack) {
      return Optional.of(new ShareableItemStack(emiStack.getItemStack()));
    }
    if (ingredient instanceof FluidEmiStack emiStack) {
      FluidStack fluidStackArch = FluidStack.create((Fluid) emiStack.getKey(), 1000);
      return Optional.of(new ShareableFluidStack(fluidStackArch));
    }

    return Optional.empty();
  }
}
