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
 * Month and total value of one statistic for a single player.
 * @author Mobius
 */
public class UserStatEntry
{
	private final int _typeId;
	private final int _param;
	private final long _monthValue;
	private final long _totalValue;
	
	public UserStatEntry(int typeId, int param, long monthValue, long totalValue)
	{
		_typeId = typeId;
		_param = param;
		_monthValue = monthValue;
		_totalValue = totalValue;
	}
	
	public int getTypeId()
	{
		return _typeId;
	}
	
	public int getParam()
	{
		return _param;
	}
	
	public long getMonthValue()
	{
		return _monthValue;
	}
	
	public long getTotalValue()
	{
		return _totalValue;
	}
}
