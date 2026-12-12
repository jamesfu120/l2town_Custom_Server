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
package org.l2jmobius.gameserver.entity.actor.instance;

import java.util.StringTokenizer;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.clan.ClanAccess;
import org.l2jmobius.gameserver.mechanics.siege.clanhalls.SiegableHall;

/**
 * Represents a doorman NPC specifically for castle instances.<br>
 * This class handles the logic for granting access to {@code SiegableHall} areas based on clan permissions.
 */
public class CastleDoorman extends Doorman
{
	/**
	 * Creates a new {@code CastleDoorman} instance.<br>
	 * This constructor initializes the doorman using a provided template.<br>
	 * It sets the specific instance type to {@code InstanceType.CastleDoorman}.
	 * @param template The {@code NpcTemplate} used to create this doorman.
	 */
	public CastleDoorman(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.CastleDoorman);
	}
	
	/**
	 * Opens specific doors based on a command string.<br>
	 * This method parses the {@code command} to identify door IDs.<br>
	 * It handles both conquerable halls and standard castle doors.
	 * @param player The {@code Player} who is issuing the command.
	 * @param command The raw command string containing door information.
	 */
	@Override
	protected void openDoors(Player player, String command)
	{
		final StringTokenizer st = new StringTokenizer(command.substring(10), ", ");
		st.nextToken();
		
		while (st.hasMoreTokens())
		{
			if (getConquerableHall() != null)
			{
				getConquerableHall().openCloseDoor(Integer.parseInt(st.nextToken()), true);
			}
			else
			{
				getCastle().openDoor(player, Integer.parseInt(st.nextToken()));
			}
		}
	}
	
	/**
	 * Closes the doors of a castle based on a specific command.<br>
	 * This method parses the {@code command} string to identify door IDs.<br>
	 * It updates the state of either conquerable halls or the main castle.
	 * @param player The {@code Player} who issued the command.
	 * @param command The raw command string containing door information.
	 */
	@Override
	protected void closeDoors(Player player, String command)
	{
		final StringTokenizer st = new StringTokenizer(command.substring(11), ", ");
		st.nextToken();
		
		while (st.hasMoreTokens())
		{
			if (getConquerableHall() != null)
			{
				getConquerableHall().openCloseDoor(Integer.parseInt(st.nextToken()), false);
			}
			else
			{
				getCastle().closeDoor(player, Integer.parseInt(st.nextToken()));
			}
		}
	}
	
	/**
	 * Checks if the given {@code Player} belongs to the clan that owns this castle.<br>
	 * It verifies the player has the required {@code ClanAccess.CASTLE_OPEN_DOOR} permission.<br>
	 * The check compares the player's clan ID against the owner ID of the hall or the castle.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player is part of the owner clan, {@code false} otherwise.
	 */
	@Override
	protected boolean isOwnerClan(Player player)
	{
		if ((player.getClan() != null) && player.hasAccess(ClanAccess.CASTLE_OPEN_DOOR))
		{
			final SiegableHall hall = getConquerableHall();
			
			// Save in variable because it's a costly call.
			if (hall != null)
			{
				if (player.getClanId() == hall.getOwnerId())
				{
					return true;
				}
			}
			else if (getCastle() != null)
			{
				if (player.getClanId() == getCastle().getOwnerId())
				{
					return true;
				}
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if the current castle or hall is currently under siege.<br>
	 * This method evaluates the status of the {@code SiegableHall}.<br>
	 * If no hall exists, it checks if the castle zone is active.
	 * @return {@code true} if a siege is in progress, {@code false} otherwise.
	 */
	@Override
	protected boolean isUnderSiege()
	{
		final SiegableHall hall = getConquerableHall();
		if (hall != null)
		{
			return hall.isInSiege();
		}
		
		return getCastle().getZone().isActive();
	}
}
