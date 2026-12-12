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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * This class holds the data required to process a summon request from a {@code Player}.<br>
 * It stores temporary information needed to validate and execute the summoning action.
 * @author Mobius
 */
public class SummonRequestHolder
{
	private final Player _summoner;
	private final Location _location;
	
	/**
	 * Creates a new {@code SummonRequestHolder} for a specific player.<br>
	 * This constructor also captures the current location of the {@code Player}.<br>
	 * If the {@code Player} is {@code null}, the location will be set to {@code null}.
	 * @param summoner The {@code Player} who is requesting the summon.
	 */
	public SummonRequestHolder(Player summoner)
	{
		_summoner = summoner;
		_location = summoner == null ? null : new Location(summoner.getX(), summoner.getY(), summoner.getZ(), summoner.getHeading());
	}
	
	/**
	 * Retrieves the {@code Player} who initiated the summon request.<br>
	 * This method returns the owner of the current request.
	 * @return The {@code Player} object representing the summoner.
	 */
	public Player getSummoner()
	{
		return _summoner;
	}
	
	/**
	 * Retrieves the location associated with this request.<br>
	 * This method returns the {@code Location} where the summon was requested.
	 * @return The {@code Location} of the request.
	 */
	public Location getLocation()
	{
		return _location;
	}
	
	/**
	 * Checks if a target player can be summoned by another player.<br>
	 * This method validates the status of both players and their current environment.<br>
	 * It returns {@code false} if any conditions prevent the summon action.
	 * @param target The player who is being targeted for summoning.
	 * @param activeChar The player attempting to perform the summon.
	 * @return {@code true} if the summon is allowed, otherwise {@code false}.
	 */
	public static boolean checkSummonTargetStatus(Player target, Player activeChar)
	{
		if (target == activeChar)
		{
			return false;
		}
		
		final String targetName = target.getName();
		if (target.isAlikeDead())
		{
			activeChar.sendMessage(targetName + " is dead at the moment and cannot be summoned.");
			return false;
		}
		
		if (target.isInStoreMode())
		{
			activeChar.sendMessage(targetName + " is currently trading or operating a private store and cannot be summoned.");
			return false;
		}
		
		if (target.isRooted() || target.isInCombat())
		{
			activeChar.sendMessage(targetName + " is engaged in combat and cannot be summoned.");
			return false;
		}
		
		if (target.isOnEvent())
		{
			activeChar.sendMessage("Your target is in an area which blocks summoning.");
			return false;
		}
		
		if (target.isInsideZone(ZoneId.NO_SUMMON_FRIEND) || target.isInsideZone(ZoneId.JAIL))
		{
			activeChar.sendMessage(targetName + " is in a state which prevents summoning.");
			return false;
		}
		
		if (activeChar.isInInstance())
		{
			final Instance summonerInstance = activeChar.getInstanceWorld();
			if (!GeneralConfig.ALLOW_SUMMON_IN_INSTANCE || !summonerInstance.isPlayerSummonAllowed())
			{
				activeChar.sendPacket(SystemMessageId.YOU_MAY_NOT_SUMMON_FROM_YOUR_CURRENT_LOCATION);
				return false;
			}
		}
		
		return true;
	}
}
