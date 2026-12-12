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
package org.l2jmobius.gameserver.network.serverpackets.attendance;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet confirms the result of a VIP attendance check.<br>
 * It is sent to the client to notify them whether they have successfully met the requirements.
 * @author Mobius
 */
public class ExConfirmVipAttendanceCheck extends ServerPacket
{
	boolean _available;
	int _index;
	
	/**
	 * This constructor initializes the {@code ExConfirmVipAttendanceCheck} packet.<br>
	 * It sets whether a VIP attendance reward is available.<br>
	 * It also sets the specific index of the reward.
	 * @param rewardAvailable The boolean value indicating if the reward can be claimed.
	 * @param rewardIndex The integer index identifying the specific reward.
	 */
	public ExConfirmVipAttendanceCheck(boolean rewardAvailable, int rewardIndex)
	{
		_available = rewardAvailable;
		_index = rewardIndex;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_CONFIRM_VIP_ATTENDANCE_CHECK.writeId(this, buffer);
		buffer.writeByte(_available); // can receive reward today? 1 else 0
		buffer.writeByte(_index); // active reward index
		buffer.writeInt(0);
		buffer.writeInt(0);
	}
}
