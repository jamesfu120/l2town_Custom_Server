/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to synchronize the status of world objects with the client.<br>
 * It informs the player about changes such as animations, states, or visual updates for {@code WorldObject} instances.
 */
public class StatusUpdate extends ServerPacket
{
	public static final int LEVEL = 0x01;
	// Attribute 0x02 exp is refreshed through UserInfo instead.
	public static final int STR = 0x03;
	public static final int DEX = 0x04;
	public static final int CON = 0x05;
	public static final int INT = 0x06;
	public static final int WIT = 0x07;
	public static final int MEN = 0x08;
	public static final int CUR_HP = 0x09;
	public static final int MAX_HP = 0x0a;
	public static final int CUR_MP = 0x0b;
	public static final int MAX_MP = 0x0c;
	// Attribute 0x0d sp is refreshed through UserInfo instead.
	public static final int CUR_LOAD = 0x0e;
	public static final int MAX_LOAD = 0x0f;
	public static final int P_ATK = 0x11;
	public static final int ATK_SPD = 0x12;
	public static final int P_DEF = 0x13;
	public static final int EVASION = 0x14;
	public static final int ACCURACY = 0x15;
	public static final int CRITICAL = 0x16;
	public static final int M_ATK = 0x17;
	public static final int CAST_SPD = 0x18;
	public static final int M_DEF = 0x19;
	public static final int PVP_FLAG = 0x1a;
	public static final int KARMA = 0x1b;
	public static final int CUR_CP = 0x21;
	public static final int MAX_CP = 0x22;
	
	private final int _objectId;
	private final List<Attribute> _attributes = new ArrayList<>();
	
	private static class Attribute
	{
		/**
		 * id values 09 - current health 0a - max health 0b - current mana 0c - max mana
		 */
		public int id;
		public int value;
		
		Attribute(int pId, int pValue)
		{
			id = pId;
			value = pValue;
		}
	}
	
	/**
	 * Creates a new {@code StatusUpdate} packet for a specific object.<br>
	 * This constructor initializes the internal ID of the target entity.
	 * @param objectId The unique identifier of the world object to update.
	 */
	public StatusUpdate(int objectId)
	{
		_objectId = objectId;
	}
	
	/**
	 * Creates a new {@code StatusUpdate} packet for a specific world object.<br>
	 * This constructor initializes the packet with the object's ID and playability status.
	 * @param object The {@code WorldObject} to be represented in this update.
	 */
	public StatusUpdate(WorldObject object)
	{
		_objectId = object.getObjectId();
	}
	
	/**
	 * Adds a new attribute to the status update.<br>
	 * This method creates an {@code Attribute} object and stores it in the internal list.
	 * @param id The unique identifier for the attribute.
	 * @param level The value or level of the attribute.
	 */
	public void addAttribute(int id, int level)
	{
		_attributes.add(new Attribute(id, level));
	}
	
	/**
	 * Checks if the packet contains any attributes.<br>
	 * Returns {@code true} if there is at least one attribute.<br>
	 * Returns {@code false} if the attribute list is empty.
	 * @return a boolean indicating if attributes exist.
	 */
	public boolean hasAttributes()
	{
		return !_attributes.isEmpty();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.STATUS_UPDATE.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_attributes.size());
		for (Attribute temp : _attributes)
		{
			buffer.writeInt(temp.id);
			buffer.writeInt(temp.value);
		}
	}
	
	/**
	 * Checks if the packet can be dropped by the server.<br>
	 * This method currently always returns {@code true}.
	 * @param client The {@code GameClient} instance to check.
	 * @return {@code true} if the packet can be dropped, otherwise {@code false}.
	 */
	@Override
	public boolean canBeDropped(GameClient client)
	{
		return true;
	}
}
