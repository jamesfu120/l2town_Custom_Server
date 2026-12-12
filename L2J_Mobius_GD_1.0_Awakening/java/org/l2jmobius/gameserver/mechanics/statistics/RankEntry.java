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
package org.l2jmobius.gameserver.mechanics.statistics;

/**
 * One row of a museum ranking list.
 * @author Mobius
 */
public class RankEntry
{
	private final int _rank;
	private final int _id;
	private final String _name;
	private final long _value;
	private final int _clanId;
	private final int _crestId;
	private final int _diff;
	
	/**
	 * @param rank The position in the list, starting at 1.
	 * @param id The character or clan id.
	 * @param name The displayed name.
	 * @param value The statistic value.
	 * @param clanId The clan id shown next to the name.
	 * @param crestId The clan crest id.
	 * @param diff The rank change arrow: -1 down, 0 same, 1 up.
	 */
	public RankEntry(int rank, int id, String name, long value, int clanId, int crestId, int diff)
	{
		_rank = rank;
		_id = id;
		_name = name;
		_value = value;
		_clanId = clanId;
		_crestId = crestId;
		_diff = diff;
	}
	
	public int getRank()
	{
		return _rank;
	}
	
	public int getId()
	{
		return _id;
	}
	
	public String getName()
	{
		return _name;
	}
	
	public long getValue()
	{
		return _value;
	}
	
	public int getClanId()
	{
		return _clanId;
	}
	
	public int getCrestId()
	{
		return _crestId;
	}
	
	public int getDiff()
	{
		return _diff;
	}
}
