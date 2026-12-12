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
package org.l2jmobius.gameserver.network.enums;

/**
 * Defines the different types of mail messages available in the game.<br>
 * This enumeration is used to categorize and handle various mail contents sent to players.
 */
public enum MailType
{
	INBOX("Inbox", "<a action=\"bypass _bbsmail\">Inbox</a>"),
	SENTBOX("Sent Box", "<a action=\"bypass _bbsmail;sentbox\">Sent Box</a>"),
	ARCHIVE("Mail Archive", "<a action=\"bypass _bbsmail;archive\">Mail Archive</a>"),
	TEMPARCHIVE("Temporary Mail Archive", "<a action=\"bypass _bbsmail;temp_archive\">Temporary Mail Archive</a>");
	
	private final String _description;
	private final String _bypass;
	
	/**
	 * Private constructor for the {@code MailType} enum.<br>
	 * It initializes the internal fields of each mail type.
	 * @param description The display name for the mail category.
	 * @param bypass The specific action string used to trigger a bypass.
	 */
	private MailType(String description, String bypass)
	{
		_description = description;
		_bypass = bypass;
	}
	
	/**
	 * Returns the human-readable name of the mail type.<br>
	 * This value is used to display the label in the user interface.
	 * @return The description string associated with this {@code MailType}.
	 */
	public String getDescription()
	{
		return _description;
	}
	
	/**
	 * Retrieves the internal bypass string for this {@code MailType}.<br>
	 * This value is used to handle specific actions in the game client.
	 * @return The {@code String} representation of the bypass command.
	 */
	public String getBypass()
	{
		return _bypass;
	}
	
	public static final MailType[] VALUES = values();
}
