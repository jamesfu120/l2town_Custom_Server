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

import java.util.Arrays;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to send UI events from the server to the client.<br>
 * It allows the game server to trigger specific interface actions or updates for a {@code Player}.
 */
public class ExSendUIEvent extends ServerPacket
{
	private final int _objectId;
	private final boolean _type;
	private final boolean _countUp;
	private final int _startTime;
	private final int _endTime;
	private final int _npcstringId;
	private List<String> _params = null;
	
	/**
	 * Creates a new UI event for a specific player.<br>
	 * This constructor handles the conversion of time values into minutes and seconds.
	 * @param player The {@code Player} who will receive the event.
	 * @param hide Set to {@code true} if the UI should be hidden.
	 * @param countUp Set to {@code true} if the timer counts upwards.
	 * @param startTime The starting time in seconds.
	 * @param endTime The ending time in seconds.
	 * @param text The display text for the UI event.
	 */
	public ExSendUIEvent(Player player, boolean hide, boolean countUp, int startTime, int endTime, String text)
	{
		this(player, hide, countUp, startTime, endTime, -1, text);
	}
	
	/**
	 * Creates a new UI event packet for a specific player.<br>
	 * This constructor handles the conversion of time values into minutes and seconds.
	 * @param player The {@code Player} who will receive the packet.
	 * @param hide Whether to hide the UI element when it is sent.
	 * @param countUp Whether the timer should count upwards.
	 * @param startTime The total start time in seconds.
	 * @param endTime The total end time in seconds.
	 * @param npcString The {@code NpcStringId} associated with the event.
	 * @param params Additional string parameters for the UI event.
	 */
	public ExSendUIEvent(Player player, boolean hide, boolean countUp, int startTime, int endTime, NpcStringId npcString, String... params)
	{
		this(player, hide, countUp, startTime, endTime, npcString.getId(), params);
	}
	
	/**
	 * Creates a new {@code ExSendUIEvent} for a specific player.<br>
	 * This event handles UI updates with optional parameters.
	 * @param player The {@code Player} receiving the event.
	 * @param hide Whether to hide the UI element.
	 * @param countUp Whether to enable counting up.
	 * @param startTime The start time for the event.
	 * @param endTime The end time for the event.
	 * @param npcstringId The unique identifier for the NPC string.
	 * @param params A variable number of strings used as additional parameters.
	 */
	public ExSendUIEvent(Player player, boolean hide, boolean countUp, int startTime, int endTime, int npcstringId, String... params)
	{
		_objectId = player.getObjectId();
		_type = hide;
		_countUp = countUp;
		_startTime = startTime;
		_endTime = endTime;
		_npcstringId = npcstringId;
		_params = Arrays.asList(params);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SEND_UI_EVENT.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_type); // 0 = show, 1 = hide (there is 2 = pause and 3 = resume also but they don't work well you can only pause count down and you cannot resume it because resume hides the counter).
		buffer.writeInt(0); // unknown
		buffer.writeInt(0); // unknown
		buffer.writeString(_countUp ? "1" : "0"); // 0 = count down, 1 = count up
		// timer always disappears 10 seconds before end
		buffer.writeString(String.valueOf(_startTime / 60));
		buffer.writeString(String.valueOf(_startTime % 60));
		buffer.writeString(String.valueOf(_endTime / 60));
		buffer.writeString(String.valueOf(_endTime % 60));
		buffer.writeInt(_npcstringId);
		if (_params != null)
		{
			for (String param : _params)
			{
				buffer.writeString(param);
			}
		}
	}
}
