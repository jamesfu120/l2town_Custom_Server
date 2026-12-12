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

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This packet is used to send a chat message from an {@code Npc} to the client.<br>
 * It handles the transmission of localized text or custom messages sent by non-player characters.
 * @author Kerberos, Mobius
 */
public class NpcSay extends ServerPacket
{
	private final int _objectId;
	private final ChatType _textType;
	private final int _npcId;
	private final String _text;
	
	/**
	 * Creates a new {@code NpcSay} packet for an NPC to speak.<br>
	 * This constructor sets the message type and the raw text content.<br>
	 * It also calculates the internal {@code npcId} by adding 1000000.
	 * @param objectId The unique identifier of the object.
	 * @param messageType The category of the chat message.
	 * @param npcId The base ID for the NPC.
	 * @param text The actual string content to be displayed.
	 */
	public NpcSay(int objectId, ChatType messageType, int npcId, String text)
	{
		_objectId = objectId;
		_textType = messageType;
		_npcId = 1000000 + npcId;
		_text = text;
	}
	
	/**
	 * Creates a new {@code NpcSay} packet for an NPC to speak.<br>
	 * This method sets the message type and the specific text content.<br>
	 * It automatically retrieves the object ID from the provided {@code Npc}.
	 * @param npc The {@code Npc} entity that is speaking.
	 * @param messageType The {@code ChatType} of the message.
	 * @param text The string content to be displayed in the chat.
	 */
	public NpcSay(Npc npc, ChatType messageType, String text)
	{
		_objectId = npc.getObjectId();
		_textType = messageType;
		_npcId = 1000000 + npc.getTemplate().getDisplayId();
		_text = text;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.NPC_SAY.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_textType.getClientId());
		buffer.writeInt(_npcId);
		buffer.writeString(_text);
	}
}
