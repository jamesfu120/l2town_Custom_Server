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
 * One museum statue pedestal: where it stands and which statistic it honors.
 * @author Mobius
 */
public class StatueHolder
{
	private final int _id;
	private final StatisticType _type;
	private final int _param;
	private final int _x;
	private final int _y;
	private final int _z;
	private final int _heading;
	private final int _socialAction;
	
	public StatueHolder(int id, StatisticType type, int param, int x, int y, int z, int heading, int socialAction)
	{
		_id = id;
		_type = type;
		_param = param;
		_x = x;
		_y = y;
		_z = z;
		_heading = heading;
		_socialAction = socialAction;
	}
	
	public int getId()
	{
		return _id;
	}
	
	public StatisticType getType()
	{
		return _type;
	}
	
	public int getParam()
	{
		return _param;
	}
	
	public int getX()
	{
		return _x;
	}
	
	public int getY()
	{
		return _y;
	}
	
	public int getZ()
	{
		return _z;
	}
	
	public int getHeading()
	{
		return _heading;
	}
	
	/**
	 * @return The social action the statue freezes on, 3 victory or 5 no.
	 */
	public int getSocialAction()
	{
		return _socialAction;
	}
}
