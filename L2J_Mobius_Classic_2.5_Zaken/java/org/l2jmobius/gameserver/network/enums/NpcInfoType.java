/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.network.enums;

import org.l2jmobius.gameserver.interfaces.MaskComponent;

/**
 * Defines the types of information updates available for {@code Npc} entities.<br>
 * This enum is used to categorize different network update packets sent to clients.
 * @author UnAfraid
 */
public enum NpcInfoType implements MaskComponent
{
	// 0
	ID(0x00, 4),
	ATTACKABLE(0x01, 1),
	RELATIONS(0x02, 4),
	NAME(0x03, 2),
	POSITION(0x04, (3 * 4)),
	HEADING(0x05, 4),
	VEHICLE_ID(0x06, 4),
	ATK_CAST_SPEED(0x07, (2 * 4)),
	
	// 1
	SPEED_MULTIPLIER(0x08, (2 * 4)),
	EQUIPPED(0x09, (3 * 4)),
	STOP_MODE(0x0A, 1),
	MOVE_MODE(0x0B, 1),
	SWIM_OR_FLY(0x0E, 1),
	TEAM(0x0F, 1),
	
	// 2
	ENCHANT(0x10, 4),
	FLYING(0x11, 4),
	CLONE(0x12, 4),
	PET_EVOLUTION_ID(0x13, 4),
	DISPLAY_EFFECT(0x16, 4),
	TRANSFORMATION(0x17, 4),
	
	// 3
	CURRENT_HP(0x18, 4),
	CURRENT_MP(0x19, 4),
	MAX_HP(0x1A, 4),
	MAX_MP(0x1B, 4),
	SUMMONED(0x1C, 1),
	FOLLOW_INFO(0x1D, (2 * 4)),
	TITLE(0x1E, 2),
	NAME_NPCSTRINGID(0x1F, 4),
	
	// 4
	TITLE_NPCSTRINGID(0x20, 4),
	PVP_FLAG(0x21, 1),
	REPUTATION(0x22, 4),
	CLAN(0x23, (5 * 4)),
	ABNORMALS(0x24, 0),
	VISUAL_STATE(0x25, 1);
	
	private final int _mask;
	private final int _blockLength;
	
	/**
	 * Creates a new instance of {@code NpcInfoType}.<br>
	 * This constructor initializes the network mask and data length.
	 * @param mask The unique identifier for the NPC information type.
	 * @param blockLength The size in bytes of the data block associated with this type.
	 */
	private NpcInfoType(int mask, int blockLength)
	{
		_mask = mask;
		_blockLength = blockLength;
	}
	
	/**
	 * Retrieves the bitmask associated with this {@code NpcInfoType}.<br>
	 * This value identifies the specific data type in the network packet.
	 * @return The integer mask for this enum constant.
	 */
	@Override
	public int getMask()
	{
		return _mask;
	}
	
	/**
	 * Retrieves the size of the data block for this specific {@code NpcInfoType}.<br>
	 * This value represents the number of bytes used by the information type.
	 * @return The length of the data block as an {@code int}.
	 */
	public int getBlockLength()
	{
		return _blockLength;
	}
}
