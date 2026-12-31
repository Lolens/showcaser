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

package io.github.lolens.showcaser.api.sharecontext;

import com.google.gson.JsonElement;
import io.github.lolens.showcaser.api.resource.ShareableResource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * NBT-backed data about a shared resource
 * that travels from the client to the server and back to clients.
 * <p>
 * A context is mutable: every {@code with...} method modifies this instance and returns it.
 * Writing to an existing key replaces the previous value.
 * <p>
 * Typed getters return the NBT default ({@code 0}, an empty string or an empty compound)
 * when a key is missing or has an incompatible type. Use the {@code has...} methods
 * to tell a missing value from a default one.
 * <p>
 * The keys {@code slot}, {@code amount}, {@code stack}, {@code json}, {@code id-namespace},
 * {@code id-path} and {@code id-<key>-namespace}/{@code id-<key>-path} are used by the
 * convenience methods, so avoid them for custom data.
 * <p>
 */
public interface ShareContext {

  /**
   * The identifier of the handler this context belongs to.
   * <br><br>
   * It is used to find the right handlers both on client and server side and to adapt {@link ShareContext} to {@link ShareableResource}.
   */
  Identifier getId();

  /**
   * The sync id of the screen handler managing the screen this context is built upon. {@code -1} if absent.
   * <br><br>
   * It is used to distinguish trusted contexts from untrusted ones.
   * <br>
   * Trusted ones are additionally verified by the dispatcher before sending to other players.
   * <br>
   * This includes checking for sync id and container type mismatch, abandoning operation if it is.
   */
  int getSyncId();

  /**
   * @return {@code true} if the sync id is not {@code -1}
   * @see #getSyncId()
   */
  boolean hasTrustedSyncId();

  /**
   * @param key data key
   * @return the stored string, or an empty string if absent
   * @see NbtCompound#getString(String)
   */
  String getString(String key);

  /**
   * @param key data key
   * @return the stored int, or {@code 0} if absent
   * @see NbtCompound#getInt(String)
   */
  int getInt(String key);

  /**
   * @param key data key
   * @return the stored long, or {@code 0} if absent
   * @see NbtCompound#getLong(String)
   */
  long getLong(String key);

  /**
   * @param key data key
   * @return {@code true} if any value is stored under the key
   * @see NbtCompound#contains(String)
   */
  boolean contains(String key);

  /**
   * @param key data key
   * @return the compound associated with {@code key}, or an empty compound if there is no
   * compound stored with the key
   * @see NbtCompound#getCompound(String)
   */
  NbtCompound getCompound(String key);

  /**
   * @param key data key
   * @return the deserialized stack, or an empty stack if absent or invalid
   */
  ItemStack getItemStack(String key);

  /**
   * Stores the context's main item stack.
   *
   * @param stack stack to serialize
   * @return this context
   */
  ShareContext withItemStack(ItemStack stack);

  /**
   * @return the main item stack, or an empty stack if absent
   */
  ItemStack getItemStack();

  /**
   * @return {@code true} if a main item stack is stored
   */
  boolean hasItemStack();

  /**
   * Converts JSON to NBT and stores it.
   *
   * @param jsonElement JSON to store
   * @return this context
   */
  ShareContext withJsonElement(JsonElement jsonElement);

  /**
   * Call only if {@link #hasJsonElement()} returns {@code true}.
   *
   * @return the stored data converted back to JSON
   */
  JsonElement getJsonElement();

  /**
   * @return {@code true} if anything is stored under 'json' key in underlying {@code NbtCompound}
   */
  boolean hasJsonElement();

  /**
   * @param value slot index within the screen handler
   * @return this context
   */
  ShareContext withSlotIndex(int value);

  /**
   * @return the slot index, or {@code 0} if absent; check {@link #hasSlotIndex()}
   */
  int getSlotIndex();

  /**
   * @return {@code true} if anything is stored under 'slot' key in underlying {@code NbtCompound}
   */
  boolean hasSlotIndex();

  /**
   * @param value resource amount
   * @return this context
   */
  ShareContext withAmount(long value);

  /**
   * @return the resource amount, or {@code 0} if absent
   *
   */
  long getAmount();

  /**
   * @return {@code true} if anything is stored under 'amount' key in underlying {@code NbtCompound}
   */
  boolean hasAmount();

  /**
   * Stores the context's main resource identifier, for example a recipe id.
   * It is independent of {@link #getId()}, which identifies the handler.
   *
   * @param identifier identifier to store
   * @return this context
   */
  ShareContext withIdentifier(Identifier identifier);

  /**
   * Stores an additional identifier under the given key.
   *
   * @param key        name of the identifier
   * @param identifier identifier to store
   * @return this context
   */
  ShareContext withIdentifier(String key, Identifier identifier);


  /**
   * Call only if {@link #hasIdentifier()} returns {@code true}.
   *
   * @return the main resource identifier
   */
  Identifier getIdentifier();

  /**
   * Call only if {@link #hasIdentifier(String)} returns {@code true}.
   *
   * @param key name of the identifier
   * @return the identifier stored under the key
   */
  Identifier getIdentifier(String key);

  /**
   * @return {@code true} if a main resource identifier is stored
   */
  boolean hasIdentifier();

  /**
   * @param key name of the identifier
   * @return {@code true} if an identifier is stored under the key
   */
  boolean hasIdentifier(String key);

  /**
   * Stores a string under the given key.
   *
   * @param key   data key
   * @param value value to store
   * @return this context
   */
  ShareContext with(String key, String value);

  /**
   * Stores an int under the given key.
   *
   * @param key   data key
   * @param value value to store
   * @return this context
   */
  ShareContext with(String key, int value);

  /**
   * Stores a long under the given key.
   *
   * @param key   data key
   * @param value value to store
   * @return this context
   */
  ShareContext with(String key, long value);

  /**
   * Stores an item stack under the given key. The count is written as an int,
   * so that inventories with larger stack sizes can be represented.
   *
   * @param key   data key
   * @param stack stack to serialize
   * @return this context
   */
  ShareContext with(String key, ItemStack stack);

  /**
   * Stores a raw NBT element under the given key. The element is not copied.
   *
   * @param key     data key
   * @param element element to store
   * @return this context
   */
  ShareContext with(String key, NbtElement element);


}
