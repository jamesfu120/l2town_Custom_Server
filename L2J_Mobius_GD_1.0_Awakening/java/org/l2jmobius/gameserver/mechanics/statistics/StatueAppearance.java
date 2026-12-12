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
 * Look of the player a statue represents.<br>
 * Items are the client statue slots: neck, head, right hand, left hand, gloves, chest, legs, feet, both hands, hair, hair2.
 * @author Mobius
 */
public class StatueAppearance
{
	public static final int ITEM_SLOTS = 11;
	
	private final int _charId;
	private final String _name;
	private final int _classId;
	private final int _race;
	private final int _sex;
	private final int _hairStyle;
	private final int _hairColor;
	private final int _face;
	private final int[] _items;
	
	public StatueAppearance(int charId, String name, int classId, int race, int sex, int hairStyle, int hairColor, int face, int[] items)
	{
		_charId = charId;
		_name = name;
		_classId = classId;
		_race = race;
		_sex = sex;
		_hairStyle = hairStyle;
		_hairColor = hairColor;
		_face = face;
		_items = items;
	}
	
	public int getCharId()
	{
		return _charId;
	}
	
	public String getName()
	{
		return _name;
	}
	
	public int getClassId()
	{
		return _classId;
	}
	
	public int getRace()
	{
		return _race;
	}
	
	public int getSex()
	{
		return _sex;
	}
	
	public int getHairStyle()
	{
		return _hairStyle;
	}
	
	public int getHairColor()
	{
		return _hairColor;
	}
	
	public int getFace()
	{
		return _face;
	}
	
	public int[] getItems()
	{
		return _items;
	}
}
