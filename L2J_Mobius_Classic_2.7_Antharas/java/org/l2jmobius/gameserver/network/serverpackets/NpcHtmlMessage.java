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
package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.enums.HtmlActionScope;

/**
 * This class handles the {@code NpcHtmlMessage} server packet.<br>
 * It is used to send HTML-formatted messages to clients from NPCs.
 * @author HorridoJoho
 */
public class NpcHtmlMessage extends AbstractHtmlPacket
{
	private final int _itemId;
	
	/**
	 * Creates a new instance of {@code NpcHtmlMessage}.<br>
	 * This constructor initializes the default state for an NPC HTML message.<br>
	 * The internal {@code _itemId} is set to {@code 0}.
	 */
	public NpcHtmlMessage()
	{
		_itemId = 0;
	}
	
	/**
	 * Creates a new {@code NpcHtmlMessage} for a specific NPC.<br>
	 * This constructor initializes the message with the provided {@code npcObjId}.<br>
	 * The default value for {@code _itemId} is set to {@code 0}.
	 * @param npcObjId The unique identifier of the NPC object.
	 */
	public NpcHtmlMessage(int npcObjId)
	{
		super(npcObjId);
		_itemId = 0;
	}
	
	/**
	 * Creates a new {@code NpcHtmlMessage} using the provided HTML string.<br>
	 * This constructor initializes the message with a default item ID of {@code 0}.
	 * @param html The HTML content to be displayed by the NPC.
	 */
	public NpcHtmlMessage(String html)
	{
		super(html);
		_itemId = 0;
	}
	
	/**
	 * Creates a new {@code NpcHtmlMessage} with a specific NPC ID and HTML content.<br>
	 * This packet is used to send HTML messages associated with an NPC.
	 * @param npcObjId The unique identifier of the NPC object.
	 * @param html The HTML string to be displayed.
	 */
	public NpcHtmlMessage(int npcObjId, String html)
	{
		super(npcObjId, html);
		_itemId = 0;
	}
	
	/**
	 * Creates a new {@code NpcHtmlMessage} using an NPC ID and an item ID.<br>
	 * This constructor initializes the packet with specific object identifiers.
	 * @param npcObjId The unique identifier of the NPC object.
	 * @param itemId The unique identifier of the item associated with this message.
	 */
	public NpcHtmlMessage(int npcObjId, int itemId)
	{
		super(npcObjId);
		if (itemId < 0)
		{
			throw new IllegalArgumentException();
		}
		
		_itemId = itemId;
	}
	
	/**
	 * Creates a new {@code NpcHtmlMessage} with an item ID.<br>
	 * This packet is used to display HTML content associated with a specific NPC and item.
	 * @param npcObjId The unique identifier of the NPC object.
	 * @param itemId The unique identifier of the item.
	 * @param html The HTML string to be displayed.
	 */
	public NpcHtmlMessage(int npcObjId, int itemId, String html)
	{
		super(npcObjId, html);
		if (itemId < 0)
		{
			throw new IllegalArgumentException();
		}
		
		_itemId = itemId;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.NPC_HTML_MESSAGE.writeId(this, buffer);
		buffer.writeInt(getNpcObjId());
		buffer.writeString(getHtml());
		buffer.writeInt(_itemId);
		buffer.writeInt(0); // TODO: Find me!
	}
	
	/**
	 * Retrieves the scope of the HTML action.<br>
	 * It determines if the message belongs to an NPC or an item.
	 * @return the {@code HtmlActionScope} associated with this packet.
	 */
	@Override
	public HtmlActionScope getScope()
	{
		return _itemId == 0 ? HtmlActionScope.NPC_HTML : HtmlActionScope.NPC_ITEM_HTML;
	}
}
