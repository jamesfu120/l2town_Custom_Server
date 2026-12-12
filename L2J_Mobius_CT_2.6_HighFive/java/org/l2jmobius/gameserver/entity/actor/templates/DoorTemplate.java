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
package org.l2jmobius.gameserver.entity.actor.templates;

import org.l2jmobius.gameserver.entity.actor.enums.creature.DoorOpenType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class serves as a template for door entities in the game world.<br>
 * It defines the base properties and behaviors shared by all types of doors.
 * @author JIV, Mobius
 */
public class DoorTemplate extends CreatureTemplate
{
	private final int _doorId;
	private final int[] _nodeX;
	private final int[] _nodeY;
	private final int _nodeZ;
	private final int _height;
	private final int _posX;
	private final int _posY;
	private final int _posZ;
	private final int _emmiter;
	private final int _childDoorId;
	private final String _name;
	private final String _groupName;
	private final boolean _showHp;
	private final boolean _isWall;
	
	// -1 close, 0 nothing, 1 open
	private final byte _masterDoorClose;
	private final byte _masterDoorOpen;
	
	private final boolean _isTargetable;
	private final boolean _default_status;
	
	private int _openTime;
	private int _randomTime;
	private final int _closeTime;
	private final int _reopenTime;
	private final int _level;
	private final DoorOpenType _openType;
	private final boolean _checkCollision;
	private final boolean _isAttackableDoor;
	private final int _clanhallId;
	private final boolean _stealth;
	
	/**
	 * Creates a new {@code DoorTemplate} using the provided statistics.<br>
	 * This constructor initializes all door properties from the {@code StatSet}.<br>
	 * It sets values for position, dimensions, and behavior flags.
	 * @param set The {@code StatSet} containing the configuration data.
	 */
	public DoorTemplate(StatSet set)
	{
		super(set);
		_doorId = set.getInt("id");
		_name = set.getString("name");
		
		// position
		final String[] pos = set.getString("pos").split(",");
		_height = set.getInt("height");
		_nodeZ = set.getInt("nodeZ");
		_nodeX = new int[4]; // 4 * x
		_nodeY = new int[4]; // 4 * y
		for (int i = 0; i < 4; i++)
		{
			final String[] split = set.getString("node" + (i + 1)).split(",");
			_nodeX[i] = Integer.parseInt(split[0]);
			_nodeY[i] = Integer.parseInt(split[1]);
		}
		
		_posX = Integer.parseInt(pos[0]);
		_posY = Integer.parseInt(pos[1]);
		_posZ = Math.min(Integer.parseInt(pos[2]), _nodeZ);
		
		// optional
		_emmiter = set.getInt("emitter_id", 0);
		_showHp = set.getBoolean("hp_showable", true);
		_isWall = set.getBoolean("is_wall", false);
		_groupName = set.getString("group", null);
		_childDoorId = set.getInt("child_id_event", -1);
		
		// true if door is opening
		String masterevent = set.getString("master_close_event", "act_nothing");
		_masterDoorClose = (byte) (masterevent.equals("act_open") ? 1 : masterevent.equals("act_close") ? -1 : 0);
		masterevent = set.getString("master_open_event", "act_nothing");
		_masterDoorOpen = (byte) (masterevent.equals("act_open") ? 1 : masterevent.equals("act_close") ? -1 : 0);
		_isTargetable = set.getBoolean("targetable", true);
		_default_status = set.getString("default_status", "close").equals("open");
		_closeTime = set.getInt("close_time", -1);
		_reopenTime = set.getInt("reopenTime", 0);
		_level = set.getInt("level", 0);
		_openType = set.getEnum("openMethod", DoorOpenType.class, DoorOpenType.NONE);
		_checkCollision = set.getBoolean("check_collision", true);
		if (_openType == DoorOpenType.BY_TIME)
		{
			_openTime = set.getInt("open_time");
			_randomTime = set.getInt("random_time", -1);
		}
		
		_isAttackableDoor = set.getBoolean("is_attackable", false);
		_clanhallId = set.getInt("clanhall_id", 0);
		_stealth = set.getBoolean("stealth", false);
	}
	
	/**
	 * Retrieves the unique identifier for this door.<br>
	 * This value is used to identify the specific {@code DoorTemplate}.
	 * @return The unique {@code int} ID of the door.
	 */
	public int getId()
	{
		return _doorId;
	}
	
	/**
	 * Retrieves the display name of the door.<br>
	 * This value is used to identify the door in the game world.
	 * @return The {@code String} name of the door template.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the X coordinates of the nodes.<br>
	 * This returns an array of integers representing the horizontal positions.
	 * @return an {@code int[]} containing the node X values.
	 */
	public int[] getNodeX()
	{
		return _nodeX;
	}
	
	/**
	 * Retrieves the Y coordinates of the nodes.<br>
	 * This returns an array of integers representing vertical positions.
	 * @return an {@code int[]} containing the node Y values.
	 */
	public int[] getNodeY()
	{
		return _nodeY;
	}
	
	/**
	 * Retrieves the Z coordinate of a node.<br>
	 * This value is part of the door's spatial data.
	 * @return The integer value of the {@code _nodeZ} coordinate.
	 */
	public int getNodeZ()
	{
		return _nodeZ;
	}
	
	/**
	 * Returns the height of the door.<br>
	 * This value represents the vertical size of the {@code DoorTemplate}.
	 * @return The height as an {@code int}.
	 */
	public int getHeight()
	{
		return _height;
	}
	
	/**
	 * Returns the X coordinate of the door.<br>
	 * This value represents the horizontal position in the world.
	 * @return The {@code int} value of the X coordinate.
	 */
	public int getX()
	{
		return _posX;
	}
	
	/**
	 * Returns the vertical position of the door.<br>
	 * This value corresponds to the {@code _posY} field.
	 * @return The current Y coordinate as an {@code int}.
	 */
	public int getY()
	{
		return _posY;
	}
	
	/**
	 * Retrieves the Z coordinate of the door.<br>
	 * This value represents the depth position in the 3D space.
	 * @return The {@code int} value of the Z coordinate.
	 */
	public int getZ()
	{
		return _posZ;
	}
	
	/**
	 * Retrieves the emitter ID for this door.<br>
	 * This value identifies the specific effect or particle associated with the door.
	 * @return The {@code int} value of the emitter.
	 */
	public int getEmmiter()
	{
		return _emmiter;
	}
	
	/**
	 * Retrieves the unique identifier for a child door.<br>
	 * This value links this door to another specific door template.
	 * @return The {@code int} ID of the child door.
	 */
	public int getChildDoorId()
	{
		return _childDoorId;
	}
	
	/**
	 * Retrieves the name of the group associated with this door.<br>
	 * This value is used to identify which group a door belongs to.
	 * @return The {@code String} name of the group.
	 */
	public String getGroupName()
	{
		return _groupName;
	}
	
	/**
	 * Checks if the health points of this door are visible.<br>
	 * Returns {@code true} if health is shown.<br>
	 * Returns {@code false} if health is hidden.
	 * @return The visibility status of the health points.
	 */
	public boolean isShowHp()
	{
		return _showHp;
	}
	
	/**
	 * Checks if this door acts as a wall.<br>
	 * This determines if the object blocks movement or vision.
	 * @return {@code true} if it is a wall, {@code false} otherwise.
	 */
	public boolean isWall()
	{
		return _isWall;
	}
	
	/**
	 * Retrieves the master door open state.<br>
	 * This value represents the default opening status for a master door.
	 * @return The {@code byte} value representing the master door open state.
	 */
	public byte getMasterDoorOpen()
	{
		return _masterDoorOpen;
	}
	
	/**
	 * Retrieves the master door close state.<br>
	 * This value determines if the door is closed, open, or has no specific state.
	 * @return The {@code byte} value representing the master door close status.
	 */
	public byte getMasterDoorClose()
	{
		return _masterDoorClose;
	}
	
	/**
	 * Checks if this door can be targeted by other entities.<br>
	 * Returns {@code true} if the door is targetable.<br>
	 * Returns {@code false} if it cannot be targeted.
	 * @return a boolean indicating whether the door is targetable.
	 */
	public boolean isTargetable()
	{
		return _isTargetable;
	}
	
	/**
	 * Checks if the door starts in an open state.<br>
	 * This method returns the default status of the door.
	 * @return {@code true} if the door is open by default, {@code false} otherwise.
	 */
	public boolean isOpenByDefault()
	{
		return _default_status;
	}
	
	/**
	 * Retrieves the time it takes for the door to open.<br>
	 * This value is stored in the {@code _openTime} field.
	 * @return The opening time as an {@code int}.
	 */
	public int getOpenTime()
	{
		return _openTime;
	}
	
	/**
	 * Retrieves the random time value for this door.<br>
	 * This value is used to determine timing behaviors.
	 * @return the {@code int} value of the random time.
	 */
	public int getRandomTime()
	{
		return _randomTime;
	}
	
	/**
	 * Returns the time it takes for a door to close.<br>
	 * This value is retrieved from the {@code _closeTime} field.
	 * @return The closing time as an {@code int}.
	 */
	public int getCloseTime()
	{
		return _closeTime;
	}
	
	/**
	 * Returns how long the door stays locked after it closes.
	 * @return The lock time in seconds, {@code 0} when the door can be opened again right away.
	 */
	public int getReopenTime()
	{
		return _reopenTime;
	}
	
	/**
	 * Retrieves the level of the door.<br>
	 * This value represents the difficulty or rank of the template.
	 * @return The current level as an {@code int}.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Retrieves the type of opening for this door.<br>
	 * This value determines how the door behaves when it opens.
	 * @return The {@code int} value representing the open type.
	 */
	public DoorOpenType getOpenType()
	{
		return _openType;
	}
	
	/**
	 * Checks if the door has collision enabled.<br>
	 * This determines if entities can physically interact with the door.
	 * @return {@code true} if collisions are checked, {@code false} otherwise.
	 */
	public boolean isCheckCollision()
	{
		return _checkCollision;
	}
	
	/**
	 * Checks if the door can be attacked by other entities.<br>
	 * This returns {@code true} if the door is marked as attackable.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if the door is attackable, {@code false} otherwise.
	 */
	public boolean isAttackable()
	{
		return _isAttackableDoor;
	}
	
	/**
	 * Retrieves the unique identifier for the clan hall.<br>
	 * This value identifies which specific clan hall this door belongs to.
	 * @return The {@code int} ID of the clan hall.
	 */
	public int getClanHallId()
	{
		return _clanhallId;
	}
	
	/**
	 * Checks if the door is set to stealth mode.<br>
	 * Returns {@code true} if stealth is enabled.<br>
	 * Returns {@code false} if stealth is disabled.
	 * @return The stealth status of the door.
	 */
	public boolean isStealth()
	{
		return _stealth;
	}
}
