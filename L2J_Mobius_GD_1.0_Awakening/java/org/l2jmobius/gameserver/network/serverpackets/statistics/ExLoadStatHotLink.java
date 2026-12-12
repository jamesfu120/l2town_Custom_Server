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
package org.l2jmobius.gameserver.network.serverpackets.statistics;

import java.util.List;

import org.l2jmobius.gameserver.mechanics.statistics.RankEntry;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * Ranking lists shown by the museum hot link window when a statue is clicked.<br>
 * Same layout as {@code ExLoadStatWorldRank}.
 * @author Mobius
 */
public class ExLoadStatHotLink extends ExLoadStatWorldRank
{
	public ExLoadStatHotLink(int typeId, int param, List<RankEntry> month, List<RankEntry> total)
	{
		super(typeId, param, month, total);
	}
	
	@Override
	protected ServerPackets getPacketId()
	{
		return ServerPackets.EX_LOAD_STAT_HOT_LINK;
	}
}
