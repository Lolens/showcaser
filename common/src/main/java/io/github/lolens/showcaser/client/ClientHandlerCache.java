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

package io.github.lolens.showcaser.client;

import io.github.lolens.showcaser.Showcaser;
import io.github.lolens.showcaser.core.handler.ClientShareHandler;
import io.github.lolens.showcaser.core.PriorityCalculator;
import io.github.lolens.showcaser.client.registry.ClientHandlerRegistry;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

@ApiStatus.Internal
public final class ClientHandlerCache {

  // Screen class / sorted client handlers by execution priority
  private static final Map<Class<? extends Screen>, List<ClientShareHandler<? extends Screen>>> CLIENT_CACHE = new HashMap<>();

  // rules added from code
  private static final ScreenRules CODE_RULES = new ScreenRules();
  // rules added from config, they override the ones from code
  private static final ScreenRules CONFIG_RULES = new ScreenRules();

  private static volatile boolean dirty = true;

  public static void blacklistExact(Class<? extends Screen> screenClass) {
    CODE_RULES.exactDeny.add(screenClass);
  }

  public static void blacklistWithInheritors(Class<? extends Screen> screenClass) {
    CODE_RULES.inheritDeny.add(screenClass);
  }

  public static void whitelistExact(Class<?> screenClass) {
    CODE_RULES.exactAllow.add(screenClass);
  }

  public static void whitelistInherit(Class<?> screenClass) {
    CODE_RULES.inheritAllow.add(screenClass);
  }

  /** Do not call in code */
  public static void blacklistExact(String className) {
    addFromConfig(CONFIG_RULES.exactDeny, className);
  }

  /** Do not call in code */
  public static void blacklistWithInheritors(String className) {
    addFromConfig(CONFIG_RULES.inheritDeny, className);
  }

  /** Do not call in code */
  public static void whitelistExact(String className) {
    addFromConfig(CONFIG_RULES.exactAllow, className);
  }

  /** Do not call in code */
  public static void whitelistInherit(String className) {
    addFromConfig(CONFIG_RULES.inheritAllow, className);
  }

  private static void addFromConfig(Set<Class<?>> target, String className) {
    try {
      // don't initialize the class just to put it into a list
      target.add(Class.forName(className, false, ClientHandlerCache.class.getClassLoader()));
    } catch (ClassNotFoundException e) {
      Showcaser.LOGGER.error("Screen class {} from config was not found.", className);
    }
  }

  /**
   * Checks whether screen-specific handlers are disabled for a screen.
   * <p>Config rules override code rules. Within one source an exact rule wins over an inherited one,
   * a closer superclass wins over a farther one, and whitelist wins over blacklist on the same level.
   *
   * @param screenClass class of the screen
   * @return {@code true} if the screen is blacklisted
   */
  public static boolean isBlacklisted(Class<?> screenClass) {
    Boolean verdict = CONFIG_RULES.verdict(screenClass);
    if (verdict == null) verdict = CODE_RULES.verdict(screenClass);
    return Boolean.TRUE.equals(verdict);
  }

  /**
   * Clears rules that were added by config
   * <p>Used on server-client sync to clear the old data
   */
  public static void clearConfigRules() {
    CONFIG_RULES.clear();
  }

  /**
   * Returns {@code List} of ClientShareHandlers that are able to process specified {@code Screen}
   *
   * @param screen the screen
   * @return {@code List} of ClientShareHandlers that are able to process specified {@code Screen}
   */
  public static List<ClientShareHandler<? extends Screen>> getClientHandlersFor(Screen screen) {
    return getClientHandlersFor(screen.getClass());
  }

  /**
   * Returns {@code List} of ClientShareHandlers that are able to process specified {@code Class}
   *
   * @param screenClass the class of the screen
   * @return {@code List} of ClientShareHandlers that are able to process specified {@code Class}
   */
  public static <T extends Screen> List<ClientShareHandler<? extends Screen>> getClientHandlersFor(Class<T> screenClass) {
    if (isBlacklisted(screenClass)) {
      // overlay handlers should work even on blacklisted screens
      return List.copyOf(ClientHandlerRegistry.getClientOverlayShareHandlers());
    }

    clearIfDirty();

    return CLIENT_CACHE.computeIfAbsent(screenClass, clazz -> {
      List<ClientShareHandler<? extends Screen>> handlers = new ArrayList<>(ClientHandlerRegistry.getClientOverlayShareHandlers());

      // add all handlers that can handle that screen class
      for (ClientShareHandler<? extends Screen> handler : ClientHandlerRegistry.getClientShareHandlers()) {
        Class<?> target = handler.getTargetClass();

        if (target == null || target.isAssignableFrom(clazz)) {
          handlers.add(handler);
        }
      }

      // sort them by inheritance distance
      handlers.sort(PriorityCalculator.createComparator(clazz));

      return Collections.unmodifiableList(handlers);
    });
  }


  private static void clearIfDirty() {
    if (dirty) {
      CLIENT_CACHE.clear();
      dirty = false;
    }
  }

  /**
   * Marks cache as dirty
   */
  public static void invalidate() {
    dirty = true;
  }

  private static void prewarmCache(Collection<Class<? extends Screen>> classes) {
    for (Class<? extends Screen> clazz : classes) {
      getClientHandlersFor(clazz);
    }

    printInfo(classes);
  }

  /**
   * Builds cache on server-client sync
   */
  public static void prewarmCache() {
    Set<Class<? extends Screen>> targets = new HashSet<>();

    ClientHandlerRegistry.getClientShareHandlers().forEach(handler -> {
      Class<? extends Screen> target = handler.getTargetClass();
      if (target != null) {
        targets.add(target);
      }
    });

    prewarmCache(targets);
  }

  public static void printInfo(Collection<Class<? extends Screen>> classes) {
    StringBuilder sb = new StringBuilder();
    sb.append("Prewarmed cache for ").append(classes.size()).append(" classes:\n");

    if (CLIENT_CACHE.isEmpty()) {
      sb.append("  Client cache is empty\n");
    } else {
      sb.append("  Client cache entries:\n");
      CLIENT_CACHE.forEach((clazz, handlers) -> {
        sb.append("    ").append(clazz.getSimpleName()).append(" -> ");

        String handlerInfo = handlers.stream()
            .map(h -> {
              int priority = PriorityCalculator.calculatePriority(h, clazz);
              return h.getIdentifier() + "(" + priority + ")";
            })
            .collect(Collectors.joining(", "));

        sb.append(handlerInfo).append("\n");
      });
    }

    CODE_RULES.appendTo(sb, "code");
    CONFIG_RULES.appendTo(sb, "config");

    Showcaser.LOGGER.debug(sb.toString());
  }

  private static final class ScreenRules {
    private final Set<Class<?>> exactDeny = new HashSet<>();
    private final Set<Class<?>> exactAllow = new HashSet<>();
    private final Set<Class<?>> inheritDeny = new HashSet<>();
    private final Set<Class<?>> inheritAllow = new HashSet<>();

    /**
     * @return {@code true} if denied, {@code false} if allowed, {@code null} if no rule matches
     */
    private @Nullable Boolean verdict(Class<?> screenClass) {
      if (exactAllow.contains(screenClass)) return false;
      if (exactDeny.contains(screenClass)) return true;

      // the closest superclass with a rule wins
      for (Class<?> c = screenClass; c != null; c = c.getSuperclass()) {
        if (inheritAllow.contains(c)) return false;
        if (inheritDeny.contains(c)) return true;
      }

      // interfaces are not a part of the superclass chain
      if (matchesInterface(inheritAllow, screenClass)) return false;
      if (matchesInterface(inheritDeny, screenClass)) return true;

      return null;
    }

    private static boolean matchesInterface(Set<Class<?>> rules, Class<?> screenClass) {
      for (Class<?> rule : rules) {
        if (rule.isInterface() && rule.isAssignableFrom(screenClass)) return true;
      }
      return false;
    }

    private void clear() {
      exactDeny.clear();
      exactAllow.clear();
      inheritDeny.clear();
      inheritAllow.clear();
    }

    private void appendTo(StringBuilder sb, String source) {
      append(sb, source, "blacklist exact", exactDeny);
      append(sb, source, "blacklist with inheritors", inheritDeny);
      append(sb, source, "whitelist exact", exactAllow);
      append(sb, source, "whitelist with inheritors", inheritAllow);
    }

    private static void append(StringBuilder sb, String source, String kind, Set<Class<?>> rules) {
      if (rules.isEmpty()) return;

      sb.append('\n').append(source).append(' ').append(kind).append(":\n");
      rules.forEach(clazz -> sb.append("   ").append(clazz.getName()).append('\n'));
    }
  }

}