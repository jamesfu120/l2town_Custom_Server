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
package org.l2jmobius.gameserver.communitybbs.BB;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

import org.l2jmobius.gameserver.network.enums.MailType;

/**
 * Represents a mail object within the community bulletin board system.<br>
 * This class handles the data and logic for individual messages sent to players.<br>
 * It maps database records to {@code Mail} objects for use in the game server.
 */
public class Mail
{
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	
	private final int _id;
	private final int _receiverId;
	private final int _senderId;
	
	private final String _recipients;
	public final String _subject;
	private final String _message;
	
	private final Timestamp _sentDate;
	
	private final String _formattedSentDate;
	
	private MailType _mailType;
	
	private boolean _isUnread;
	
	/**
	 * Creates a new {@code Mail} object from a database result set.<br>
	 * This constructor maps the columns in the {@code ResultSet} to the mail properties.
	 * @param rs The {@code ResultSet} containing the mail data.
	 * @throws SQLException If there is an error accessing the database results.
	 */
	public Mail(ResultSet rs) throws SQLException
	{
		_id = rs.getInt("id");
		_receiverId = rs.getInt("receiver_id");
		_senderId = rs.getInt("sender_id");
		_mailType = Enum.valueOf(MailType.class, rs.getString("location").toUpperCase());
		_recipients = rs.getString("recipients");
		_subject = rs.getString("subject");
		_message = rs.getString("message");
		_sentDate = rs.getTimestamp("sent_date");
		_formattedSentDate = _sentDate.toLocalDateTime().format(DATE_FORMATTER);
		_isUnread = rs.getInt("is_unread") != 0;
	}
	
	/**
	 * Creates a new instance of the {@code Mail} class.<br>
	 * This constructor initializes all fields for a specific mail object.
	 * @param id The unique identifier for the mail.
	 * @param receiverId The ID of the player receiving the mail.
	 * @param senderId The ID of the player who sent the mail.
	 * @param location The {@code MailType} category of the mail.
	 * @param recipients The list of recipient names or identifiers.
	 * @param subject The title of the mail message.
	 * @param message The main body content of the mail.
	 * @param sentDate The raw {@code Timestamp} of when the mail was sent.
	 * @param formattedSentDate The string representation of the sent date.
	 * @param isUnread The status indicating if the mail has been read.
	 */
	public Mail(int id, int receiverId, int senderId, MailType location, String recipients, String subject, String message, Timestamp sentDate, String formattedSentDate, boolean isUnread)
	{
		_id = id;
		_receiverId = receiverId;
		_senderId = senderId;
		_mailType = location;
		_recipients = recipients;
		_subject = subject;
		_message = message;
		_sentDate = sentDate;
		_formattedSentDate = formattedSentDate;
		_isUnread = isUnread;
	}
	
	/**
	 * Retrieves the unique identifier of the {@code Mail}.<br>
	 * This value is used to distinguish one mail from another.
	 * @return The unique {@code int} ID of the mail.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the unique identifier of the mail receiver.<br>
	 * This value corresponds to the {@code _receiverId} field.
	 * @return The {@code int} ID of the receiver.
	 */
	public int getReceiverId()
	{
		return _receiverId;
	}
	
	/**
	 * Retrieves the unique identifier of the sender.<br>
	 * This value corresponds to the {@code _senderId} field.
	 * @return The {@code int} ID of the person who sent the mail.
	 */
	public int getSenderId()
	{
		return _senderId;
	}
	
	/**
	 * Retrieves the type of the mail.<br>
	 * This method returns the {@code MailType} associated with this mail object.
	 * @return the {@code MailType} of the mail.
	 */
	public MailType getMailType()
	{
		return _mailType;
	}
	
	/**
	 * Sets the type of the mail.<br>
	 * This updates the {@code _mailType} field with the provided value.
	 * @param mailType The new {@code MailType} to assign to this mail.
	 */
	public void setMailType(MailType mailType)
	{
		_mailType = mailType;
	}
	
	/**
	 * Retrieves the list of recipients for this mail.<br>
	 * The result is returned as a {@code String}.
	 * @return The string containing all recipient information.
	 */
	public String getRecipients()
	{
		return _recipients;
	}
	
	/**
	 * Retrieves the subject of the mail.<br>
	 * This returns the title text associated with this {@code Mail}.
	 * @return The subject string.
	 */
	public String getSubject()
	{
		return _subject;
	}
	
	/**
	 * Retrieves the content of the mail message.<br>
	 * This method returns the main text body associated with this {@code Mail}.
	 * @return The message string.
	 */
	public String getMessage()
	{
		return _message;
	}
	
	/**
	 * Retrieves the date and time when the mail was sent.<br>
	 * This value is stored as a {@code Timestamp}.
	 * @return the {@code Timestamp} of the sent date.
	 */
	public Timestamp getSentDate()
	{
		return _sentDate;
	}
	
	/**
	 * Retrieves the date the mail was sent in a readable format.<br>
	 * This string is pre-formatted for display purposes.
	 * @return The formatted date as a {@code String}.
	 */
	public String getFormattedSentDate()
	{
		return _formattedSentDate;
	}
	
	/**
	 * Checks if the mail has been read.<br>
	 * Returns {@code true} if the mail is unread.<br>
	 * Returns {@code false} if the mail has already been read.
	 * @return The status of the mail's read state.
	 */
	public boolean isUnread()
	{
		return _isUnread;
	}
	
	/**
	 * Marks this mail as read.<br>
	 * Sets the {@code _isUnread} status to {@code false}.
	 */
	public void setAsRead()
	{
		_isUnread = false;
	}
}
