package io.github.lolens.showcaser.client.registry;

import io.github.lolens.showcaser.api.exclusion.ExclusionRegistry;
import io.github.lolens.showcaser.client.ClientHandlerCache;
import net.minecraft.client.gui.screen.Screen;

public final class ExclusionRegistryImpl implements ExclusionRegistry {

  public static final ExclusionRegistry INSTANCE = new ExclusionRegistryImpl();

  private ExclusionRegistryImpl() {}

  @Override
  public void blacklistExact(Class<? extends Screen> screenClass) {
    ClientHandlerCache.blacklistExact(screenClass);
  }

  @Override
  public void blacklistWithInheritors(Class<? extends Screen> screenClass) {
    ClientHandlerCache.blacklistWithInheritors(screenClass);
  }

  @Override
  public void whitelistExact(Class<?> screenClass) {
    ClientHandlerCache.whitelistExact(screenClass);
  }

  @Override
  public void whitelistInherit(Class<?> screenClass) {
    ClientHandlerCache.whitelistInherit(screenClass);
  }

}