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

package io.github.lolens.showcaser.handler.conditional.forge;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.api.ShowcaserAPI;
import io.github.lolens.showcaser.api.handler.CreateContextResult;
import io.github.lolens.showcaser.api.message.MessageVerification;
import io.github.lolens.showcaser.api.resource.impl.ShareableFluidStack;
import io.github.lolens.showcaser.api.resource.impl.ShareableItemStack;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import io.github.lolens.showcaser.client.adapter.impl.forge.JeiAdapter;
import io.github.lolens.showcaser.client.render.ActionClickEvent;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.common.Internal;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraftforge.fluids.FluidStack;

import java.util.Optional;

import static io.github.lolens.showcaser.Showcaser.MOD_ID;

@JeiPlugin
public class JeiHandlerImpl implements IModPlugin {

  public static IJeiRuntime runtime;
  private static final Identifier ID = Identifier.of(MOD_ID, "jei");

  public static void register() {
    ShowcaserAPI.createShareHandlerBuilder(ID)
        .client(client -> client
            .createContext((screen, contextConsumer) -> {

              Optional<ItemStack> stackOptional =
                  Optional.ofNullable(runtime.getBookmarkOverlay().getIngredientUnderMouse(VanillaTypes.ITEM_STACK)).or(
                      () -> Optional.ofNullable(runtime.getIngredientListOverlay().getIngredientUnderMouse(VanillaTypes.ITEM_STACK)).or(
                          () -> runtime.getRecipesGui().getIngredientUnderMouse(VanillaTypes.ITEM_STACK)
                      ));

              if (stackOptional.isPresent()) {
                NbtCompound entryNbt = new NbtCompound();
                stackOptional.get().writeNbt(entryNbt);
                contextConsumer.accept(
                    ShowcaserAPI.getContextFactory().create(ID)
                        .with("entry", entryNbt)
                        .with("type", "minecraft:item")
                );
                return CreateContextResult.SUCCESS;
              }

              Optional<FluidStack> fluidOptional =
                  Optional.ofNullable(runtime.getBookmarkOverlay().getIngredientUnderMouse(ForgeTypes.FLUID_STACK)).or(
                      () -> Optional.ofNullable(runtime.getIngredientListOverlay().getIngredientUnderMouse(ForgeTypes.FLUID_STACK)).or(
                          () -> runtime.getRecipesGui().getIngredientUnderMouse(ForgeTypes.FLUID_STACK)
                      ));

              if (fluidOptional.isPresent()) {
                FluidStack fluidStack = new FluidStack(fluidOptional.get().getFluid(), 1000);
                NbtCompound entryNbt = new NbtCompound();
                fluidStack.writeToNBT(entryNbt);
                contextConsumer.accept(
                    ShowcaserAPI.getContextFactory().create(ID)
                        .with("entry", entryNbt)
                        .with("type", "minecraft:fluid")
                );
                return CreateContextResult.SUCCESS;
              }
              return CreateContextResult.PASS;
            })
            .display((player, context) -> {
              ShareableResource resource = ShowcaserAPI.getAdapterRegistry().adapt(context);

              MutableText text = ShowcaserAPI.createChatMessageBuilder(player, resource, MessageVerification.NONE)
                  .withClickEvent(new ActionClickEvent(() -> onClick(resource)))
                  .withFormatting(Formatting.UNDERLINE)
                  .showAmount(false)
                  .withTranslationKey("showcaser.chat.share_message.recipe")
                  .build();

              MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(text);
            })
            .adapter(JeiAdapter.INSTANCE)
        )
        .register();
  }

  private static void onClick(ShareableResource resource) {
    if (runtime == null) {
      Showcaser.LOGGER.error("JEI runtime is unavailable to run onClick()");
      return;
    }
    IRecipesGui recipesGui = runtime.getRecipesGui();
    IFocusFactory focusFactory = runtime.getJeiHelpers().getFocusFactory();

    if (resource instanceof ShareableFluidStack fluidStack) {
      Fluid fluid = Registries.FLUID.get(fluidStack.getRegistryId());
      IFocus<FluidStack> focus = focusFactory.createFocus(
          RecipeIngredientRole.OUTPUT,
          ForgeTypes.FLUID_STACK,
          new FluidStack(fluid, 1000)
      );
      recipesGui.show(focus);
    }

    if (resource instanceof ShareableItemStack itemStack) {
      Item item = Registries.ITEM.get(itemStack.getRegistryId());
      IFocus<ItemStack> focus = focusFactory.createFocus(
          RecipeIngredientRole.OUTPUT,
          VanillaTypes.ITEM_STACK,
          item.getDefaultStack()
      );
      recipesGui.show(focus);
    }
  }

  @Override
  public Identifier getPluginUid() {
    return ID;
  }

  @Override
  public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
    runtime = jeiRuntime;
  }
}
