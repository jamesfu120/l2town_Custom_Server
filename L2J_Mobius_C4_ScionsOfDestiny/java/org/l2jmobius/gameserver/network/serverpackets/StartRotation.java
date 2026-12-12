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
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet informs the client to begin a rotation animation.<br>
 * It is used by {@code StartRotation} to synchronize visual movements between the server and the client.
 * @author Mobius
 */
public class StartRotation extends ServerPacket
{
	private final int _objectId;
	private final int _heading;
	private final int _side;
	private final int _speed;
	
	/**
	 * This method initializes a new {@code StartRotation} packet.<br>
	 * It sets the rotation for a specific object.<br>
	 * The side and speed are set to default values automatically.
	 * @param objectId The unique identifier of the object to rotate.
	 * @param heading The direction in which the object should face.
	 */
	public StartRotation(int objectId, int heading)
	{
		this(objectId, heading, heading < 32767 ? 1 : 0, 65535);
	}
	
	/**
	 * Starts a rotation for a specific game object.<br>
	 * This method initializes the rotation data for the client.
	 * @param objectId The unique identifier of the object.
	 * @param heading The direction in which the object faces.
	 * @param side The side orientation of the object.
	 * @param speed The velocity of the rotation.
	 */
	public StartRotation(int objectId, int heading, int side, int speed)
	{
		_objectId = objectId;
		_heading = heading;
		_side = side;
		_speed = speed;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.BEGIN_ROTATION.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_heading);
		buffer.writeInt(_side);
		buffer.writeInt(_speed);
	}
}
