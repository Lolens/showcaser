package io.github.lolens.showcaser.mixin;

import io.github.lolens.showcaser.client.render.ActionClickEvent;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
public class ScreenMixin {

  @Inject(method = "handleTextClick", at = @At("HEAD"), cancellable = true)
  private void showcaser$handleTextClick(Style style, CallbackInfoReturnable<Boolean> cir) {
    if (style != null && style.getClickEvent() instanceof ActionClickEvent click) {
      click.run();
      cir.setReturnValue(true);
    }
  }

}
