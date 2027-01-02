package io.github.lolens.showcaser.client.render;

import net.minecraft.text.ClickEvent;

public class ActionClickEvent extends ClickEvent {

  private final Runnable runnable;

  public ActionClickEvent(Runnable runnable) {
    super(Action.RUN_COMMAND, "");
    this.runnable = runnable;
  }

  public void run() {
    this.runnable.run();
  }


}
