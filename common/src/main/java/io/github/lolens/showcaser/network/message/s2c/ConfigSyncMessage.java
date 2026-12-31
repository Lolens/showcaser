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

package io.github.lolens.showcaser.network.message.s2c;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import io.github.lolens.showcaser.config.ConfigManager;
import io.github.lolens.showcaser.config.ShowcaserServerConfig;
import io.github.lolens.showcaser.network.Networking;
import net.minecraft.network.PacketByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ConfigSyncMessage extends BaseS2CMessage {

  private final int sharingCooldown;
  private final boolean shouldHideVerificationMessage;

  private final List<String> blacklistExact;
  private final List<String> blacklistWithInheritors;

  private final List<String> whitelistExact;
  private final List<String> whitelistWithInheritors;

  public ConfigSyncMessage(ShowcaserServerConfig config) {
    this.sharingCooldown = config.chatSharingCooldown;
    this.shouldHideVerificationMessage = config.hideVerifiedTooltipLine;

    this.blacklistExact = config.blacklistedClassesExact;
    this.blacklistWithInheritors = config.blacklistedClassesWithInheritors;

    this.whitelistExact = config.whitelistedClassesExact;
    this.whitelistWithInheritors = config.whitelistedClassesWithInheritors;
  }

  public ConfigSyncMessage(PacketByteBuf buf) {
    this.sharingCooldown = buf.readVarInt();
    this.shouldHideVerificationMessage = buf.readBoolean();
    // blacklist
    this.blacklistExact = new ArrayList<>();
    this.blacklistWithInheritors = new ArrayList<>();
    // whitelist
    this.whitelistExact = new ArrayList<>();
    this.whitelistWithInheritors = new ArrayList<>();

    readStringList(buf, blacklistExact);
    readStringList(buf, blacklistWithInheritors);
    readStringList(buf, whitelistExact);
    readStringList(buf, whitelistWithInheritors);
  }

  @Override
  public MessageType getType() {
    return Networking.MessageTypes.S2C.CONFIG_SYNC;
  }

  @Override
  public void write(PacketByteBuf buf) {
    buf.writeVarInt(sharingCooldown);
    buf.writeBoolean(shouldHideVerificationMessage);

    writeStringList(buf, blacklistExact);
    writeStringList(buf, blacklistWithInheritors);
    writeStringList(buf, whitelistExact);
    writeStringList(buf, whitelistWithInheritors);
  }

  public void writeStringList(PacketByteBuf buf, List<String> list) {
    int size = list.size();
    buf.writeVarInt(size);
    for (int i = 0; i < size; i++) {
      buf.writeString(list.get(i));
    }
  }

  public void readStringList(PacketByteBuf buf, List<String> list) {
    int size = buf.readVarInt();
    for (int i = 0; i < size; i++) {
      list.add(buf.readString());
    }
  }

  @Override
  public void handle(NetworkManager.PacketContext context) {
    ConfigManager.applySyncMessage(this);
  }

  public int getSharingCooldown() {
    return sharingCooldown;
  }

  public boolean isShouldHideVerificationMessage() {
    return shouldHideVerificationMessage;
  }

  public List<String> getBlacklistExact() {
    return blacklistExact;
  }

  public List<String> getBlacklistWithInheritors() {
    return blacklistWithInheritors;
  }

  public List<String> getWhitelistExact() {
    return whitelistExact;
  }

  public List<String> getWhitelistWithInheritors() {
    return whitelistWithInheritors;
  }

}
