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

package io.github.lolens.showcaser.api.message;

/**
 * Any resource shared in chat may be marked as verified or unverified, or have no markings at all.
 * <p>
 * When resource is shared in chat and being hovered it shows a tooltip which may have additional text appended to it.
 * <p>
 * In case that player has that resource in possession, and it is not something ephemeral
 * like quest or recipe and can be verified from server side with any meaningful checks
 * it should be marked as {@link #VERIFIED}
 * <p>
 * In case that player doesn't have that resource in possession or server can't verify
 * it on its side as check cannot be done for some reason it should be marked as {@link #UNVERIFIED}
 * <p>
 * In case that server doesn't have to verify the shared resource because it is something
 * that can't be possessed by a player, e.g. quest, EMI's recipe, or anything similar - the message
 * shouldn't display any verification message - use {@link #NONE}
 */
public enum MessageVerification {
  VERIFIED,
  UNVERIFIED,
  NONE
}
