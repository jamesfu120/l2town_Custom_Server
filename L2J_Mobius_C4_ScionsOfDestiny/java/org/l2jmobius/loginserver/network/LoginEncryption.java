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
package org.l2jmobius.loginserver.network;

import org.l2jmobius.commons.crypt.NewCrypt;
import org.l2jmobius.commons.network.buffer.ReadBuffer;
import org.l2jmobius.commons.network.buffer.WriteBuffer;

/**
 * This class handles the Blowfish cipher encryption used by the login protocol.<br>
 * It manages a 16-byte static key for the initial handshake and switches to a session-specific key thereafter.<br>
 * The class also processes XOR headers during the static phase and checksums during the session phase.
 * @author BazookaRpm, Mobius
 */
public class LoginEncryption
{
	// Static Blowfish key used for every packet of the connection.
	private static final String STATIC_BLOWFISH_KEY = "_;5.]94-31==-%xT!^[$\000";
	
	// Blowfish block size and protocol overhead constants.
	private static final int BLOWFISH_BLOCK_SIZE = 8;
	private static final int CHECKSUM_SIZE = 4;
	
	// Crypt instance shared by every packet of this connection.
	private final NewCrypt _crypt = new NewCrypt(STATIC_BLOWFISH_KEY);
	
	// Tracks whether the plain text Init handshake is still pending.
	private boolean _sendingInit = true;
	
	/**
	 * Decrypts a specific portion of the {@code ReadBuffer}.<br>
	 * It verifies the checksum after decryption.<br>
	 * If the data is valid, it updates the buffer with decrypted bytes.
	 * @param data The {@code ReadBuffer} containing the encrypted information.
	 * @param offset The starting position in the buffer to begin decryption.
	 * @param size The number of bytes to process.
	 * @return {@code true} if the checksum is valid, {@code false} otherwise.
	 */
	public boolean decrypt(ReadBuffer data, int offset, int size)
	{
		// Extract to byte array.
		final byte[] raw = new byte[size];
		for (int i = 0; i < size; i++)
		{
			raw[i] = data.readByte(offset + i);
		}
		
		// Decrypt and verify.
		_crypt.decrypt(raw, 0, size);
		final boolean valid = NewCrypt.verifyChecksum(raw, 0, size);
		
		// Write back to buffer if valid.
		if (valid)
		{
			for (int i = 0; i < size; i++)
			{
				data.writeByte(offset + i, raw[i]);
			}
		}
		
		return valid;
	}
	
	/**
	 * Calculates the total size of the data after encryption.<br>
	 * This includes the reserved checksum and the padding for block alignment.
	 * @param dataSize The original size of the raw data.
	 * @return The final size of the encrypted byte array.
	 */
	private int encryptedSize(int dataSize)
	{
		int size = dataSize + CHECKSUM_SIZE;
		
		// Align to Blowfish block size.
		final int remainder = size % BLOWFISH_BLOCK_SIZE;
		if (remainder != 0)
		{
			size += BLOWFISH_BLOCK_SIZE - remainder;
		}
		
		return size;
	}
	
	/**
	 * Encrypts the data provided in the {@code WriteBuffer}.<br>
	 * The {@code Init} handshake is only padded, every later packet also gets a checksum and is encrypted.<br>
	 * It updates the buffer with the encrypted result.
	 * @param data The {@code WriteBuffer} containing the raw data to encrypt.
	 * @param offset The starting position of the data in the buffer.
	 * @param size The number of bytes to encrypt.
	 * @return Always returns {@code true} after successful encryption.
	 */
	public boolean encrypt(WriteBuffer data, int offset, int size)
	{
		// The Init packet is sent in plain text, it only carries the padding.
		if (_sendingInit)
		{
			_sendingInit = false;
			
			final int initSize = encryptedSize(size);
			data.limit(offset + initSize);
			for (int i = size; i < initSize; i++)
			{
				data.writeByte(offset + i, (byte) 0);
			}
			
			return true;
		}
		
		final int packetSize = encryptedSize(size);
		
		// Extract to byte array.
		final byte[] raw = new byte[packetSize];
		for (int i = 0; i < size; i++)
		{
			raw[i] = data.readByte(offset + i);
		}
		
		// Encrypt.
		NewCrypt.appendChecksum(raw, 0, packetSize);
		_crypt.crypt(raw, 0, packetSize);
		
		// Write back to buffer.
		data.limit(offset + packetSize);
		for (int i = 0; i < packetSize; i++)
		{
			data.writeByte(offset + i, raw[i]);
		}
		
		return true;
	}
}
