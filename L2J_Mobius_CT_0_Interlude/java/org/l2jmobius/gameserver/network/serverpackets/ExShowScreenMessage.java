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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.custom.MultilingualSupportConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.SystemMessageId.SMLocalisation;

/**
 * This packet is used to display a specific message on the player's screen.<br>
 * It handles the transmission of localized text and associated data to the client.
 * @author Kerberos, Enryu
 */
public class ExShowScreenMessage extends ServerPacket
{
	// Positions
	public static final byte TOP_LEFT = 1;
	public static final byte TOP_CENTER = 2;
	public static final byte TOP_RIGHT = 3;
	public static final byte MIDDLE_LEFT = 4;
	public static final byte MIDDLE_CENTER = 5;
	public static final byte MIDDLE_RIGHT = 6;
	public static final byte BOTTOM_CENTER = 7;
	public static final byte BOTTOM_RIGHT = 8;
	
	// Colors (client maps these in OnScreenMessage1Wnd - EV_ShowScreenMessage)
	public static final int COLOR_WHITE = 1;
	public static final int COLOR_GREY = 2;
	public static final int COLOR_BLUE = 3;
	public static final int COLOR_RED = 4;
	public static final int COLOR_YELLOW = 5;
	
	private final int _type;
	private final int _sysMessageId;
	private final int _unk1;
	private final int _textColor;
	private final int _unk2;
	private final boolean _fade;
	private final int _size;
	private final int _position;
	private final boolean _effect;
	private final String _text;
	private final int _time;
	private List<String> _parameters;
	
	/**
	 * Creates a new message to be displayed on the player screen.<br>
	 * This constructor sets the default position to {@code TOP_CENTER}.
	 * @param text The content of the message to display.
	 * @param time The duration in milliseconds that the message remains visible.
	 */
	public ExShowScreenMessage(String text, int time)
	{
		_type = 1;
		_sysMessageId = -1;
		_unk1 = 0;
		_textColor = 0;
		_unk2 = 0;
		_fade = false;
		_position = TOP_CENTER;
		_text = text;
		_time = time;
		_size = 0;
		_effect = false;
	}
	
	/**
	 * Creates a new screen message with a specific position.<br>
	 * This constructor sets the default display properties for the message.
	 * @param text The content to be displayed on the screen.
	 * @param position The screen coordinate where the message will appear.
	 * @param time The duration in milliseconds that the message remains visible.
	 */
	public ExShowScreenMessage(String text, int position, int time)
	{
		_type = 1;
		_sysMessageId = -1;
		_unk1 = 0;
		_textColor = 0;
		_unk2 = 0;
		_fade = false;
		_position = position;
		_text = text;
		_time = time;
		_size = 0;
		_effect = false;
	}
	
	/**
	 * Creates a new screen message with specific visual properties.<br>
	 * This constructor allows for detailed control over the display appearance.
	 * @param text The content to be displayed on the screen.
	 * @param position The screen coordinate where the message will appear.
	 * @param time The duration in milliseconds that the message remains visible.
	 * @param size The font size of the displayed text.
	 * @param fade Whether the message should use a fading animation.
	 * @param showEffect Whether special visual effects should be applied to the message.
	 */
	public ExShowScreenMessage(String text, int position, int time, int size, boolean fade, boolean showEffect)
	{
		_type = 1;
		_sysMessageId = -1;
		_unk1 = 0;
		_textColor = 0;
		_unk2 = 0;
		_fade = fade;
		_position = position;
		_text = text;
		_time = time;
		_size = size;
		_effect = showEffect;
	}
	
	/**
	 * Creates a new screen message using a {@code SystemMessageId}.<br>
	 * This method sets the message type to {@code 2}.<br>
	 * It handles the inclusion of optional string parameters.
	 * @param systemMsg The unique identifier for the system message.
	 * @param position The screen position where the message will appear.
	 * @param time The duration in milliseconds that the message remains visible.
	 * @param params Variable arguments to be inserted into the message text.
	 */
	public ExShowScreenMessage(SystemMessageId systemMsg, int position, int time, String... params)
	{
		_type = 2;
		_sysMessageId = systemMsg.getId();
		_unk1 = 0;
		_textColor = 0;
		_unk2 = 0;
		_fade = false;
		_position = position;
		_text = null;
		_time = time;
		_size = 0;
		_effect = false;
		if (params != null)
		{
			addStringParameter(params);
		}
	}
	
	/**
	 * Constructs a new {@code ExShowScreenMessage} with all specific configuration values.<br>
	 * This constructor allows for detailed control over the message appearance and behavior.
	 * @param type The message type identifier.
	 * @param messageId The unique ID of the system message.
	 * @param position The screen position where the message will appear.
	 * @param unk1 An unknown parameter used by the client.
	 * @param size The font size for the displayed text.
	 * @param unk2 An unknown parameter used by the client.
	 * @param unk3 An unknown parameter used by the client.
	 * @param showEffect Whether to play an effect when showing the message.
	 * @param time The duration in milliseconds that the message remains on screen.
	 * @param fade Whether the message should have a fade-in or fade-out animation.
	 * @param text The actual string content to be displayed.
	 * @param params Additional parameters for the message.
	 */
	public ExShowScreenMessage(int type, int messageId, int position, int unk1, int size, int unk2, int unk3, boolean showEffect, int time, boolean fade, String text, String params)
	{
		_type = type;
		_sysMessageId = messageId;
		_unk1 = unk1;
		_textColor = unk2;
		_unk2 = unk3;
		_fade = fade;
		_position = position;
		_text = text;
		_time = time;
		_size = size;
		_effect = showEffect;
	}
	
	/**
	 * Adds multiple string parameters to the message.<br>
	 * These strings are used to fill placeholders in localized text.
	 * @param params a variable number of {@code String} values to add
	 */
	public void addStringParameter(String... params)
	{
		if (_parameters == null)
		{
			_parameters = new ArrayList<>();
		}
		
		for (String param : params)
		{
			_parameters.add(param);
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SHOW_SCREEN_MESSAGE.writeId(this, buffer);
		
		// Localisation related.
		if (MultilingualSupportConfig.MULTILANG_ENABLE)
		{
			final Player player = client.getPlayer();
			if (player != null)
			{
				final String lang = player.getLang();
				if ((lang != null) && !lang.equals("en"))
				{
					if (_sysMessageId > -1)
					{
						final SystemMessageId sm = SystemMessageId.getSystemMessageId(_sysMessageId);
						if (sm != null)
						{
							final SMLocalisation sml = sm.getLocalisation(lang);
							if (sml != null)
							{
								buffer.writeInt(_type);
								buffer.writeInt(-1);
								buffer.writeInt(_position);
								buffer.writeInt(_unk1);
								buffer.writeInt(_size);
								buffer.writeInt(_textColor);
								buffer.writeInt(_unk2);
								buffer.writeInt(_effect);
								buffer.writeInt(_time);
								buffer.writeInt(_fade);
								buffer.writeInt(-1);
								buffer.writeString(sml.getLocalisation(_parameters != null ? _parameters : Collections.emptyList()));
								return;
							}
						}
					}
				}
			}
		}
		
		buffer.writeInt(_type);
		buffer.writeInt(_sysMessageId);
		buffer.writeInt(_position);
		buffer.writeInt(_unk1);
		buffer.writeInt(_size);
		buffer.writeInt(_textColor);
		buffer.writeInt(_textColor);
		buffer.writeInt(_effect);
		buffer.writeInt(_time);
		buffer.writeInt(_fade);
		buffer.writeString(_text);
		if (_sysMessageId == -1)
		{
			buffer.writeString(_text);
		}
		else if (_parameters != null)
		{
			for (String s : _parameters)
			{
				buffer.writeString(s);
			}
		}
	}
}
