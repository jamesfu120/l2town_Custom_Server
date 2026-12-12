/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.entity.zone.type;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Represents a specific zone configuration for an olympiad stadium.<br>
 * This class handles the unique behaviors and settings required for olympiad events.
 * @author durgus
 */
public class OlympiadStadiumZone extends ZoneType
{
	private int _stadiumId;
	
	/**
	 * Creates a new {@code OlympiadStadiumZone} instance.<br>
	 * This constructor initializes the zone with a specific ID.<br>
	 * It also loads or creates the default settings for this zone.
	 * @param id The unique identifier for the stadium zone.
	 */
	public OlympiadStadiumZone(int id)
	{
		super(id);
	}
	
	/**
	 * Sets a specific configuration parameter for this zone.<br>
	 * It handles the {@code stadiumId} property specifically.<br>
	 * Other parameters are passed to the parent class.
	 * @param name The name of the parameter to set.
	 * @param value The string value associated with the parameter.
	 */
	@Override
	public void setParameter(String name, String value)
	{
		if (name.equals("stadiumId"))
		{
			_stadiumId = Integer.parseInt(value);
		}
		else
		{
			super.setParameter(name, value);
		}
	}
	
	/**
	 * This method is called when a {@code Creature} enters the zone.<br>
	 * It updates various zone flags for the character.<br>
	 * It sends a system message to players who enter.<br>
	 * It teleports unauthorized players back to town.
	 * @param character The {@code Creature} entering the zone.
	 */
	@Override
	protected void onEnter(Creature character)
	{
		character.setInsideZone(ZoneId.PVP, true);
		character.setInsideZone(ZoneId.NO_SUMMON_FRIEND, true);
		character.setInsideZone(ZoneId.NO_LANDING, true);
		character.setInsideZone(ZoneId.NO_RESTART, true);
		character.setInsideZone(ZoneId.NO_BOOKMARK, true);
		
		if (character instanceof Player)
		{
			character.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_A_COMBAT_ZONE);
		}
		
		if (character instanceof Playable)
		{
			// Only participants, observers and GMs allowed.
			final Player player = character.asPlayer();
			if ((player != null) && !player.isGM() && !player.isInOlympiadMode() && !player.getObserverMode().isActive())
			{
				if (character instanceof Summon)
				{
					character.asSummon().unSummon(player);
				}
				
				player.teleToLocation(TeleportWhereType.TOWN);
			}
		}
	}
	
	/**
	 * This method is called when a {@code Creature} leaves the zone.<br>
	 * It resets various zone-specific flags for the character.<br>
	 * It also sends a system message if the character is a {@code Player}.
	 * @param character The {@code Creature} that is leaving the zone.
	 */
	@Override
	protected void onExit(Creature character)
	{
		character.setInsideZone(ZoneId.PVP, false);
		character.setInsideZone(ZoneId.NO_SUMMON_FRIEND, false);
		character.setInsideZone(ZoneId.NO_LANDING, false);
		character.setInsideZone(ZoneId.NO_RESTART, false);
		character.setInsideZone(ZoneId.NO_BOOKMARK, false);
		
		if (character instanceof Player)
		{
			character.sendPacket(SystemMessageId.YOU_HAVE_LEFT_A_COMBAT_ZONE);
		}
	}
	
	/**
	 * This method is called when a {@code Creature} dies within the stadium.<br>
	 * It handles any specific logic required for deaths in this zone.
	 * @param character The {@code Creature} that died inside the zone.
	 */
	@Override
	public void onDieInside(Creature character)
	{
	}
	
	/**
	 * This method is called when a {@code Creature} is revived inside the stadium.<br>
	 * It handles any specific logic required for resurrection in this zone.
	 * @param character The {@code Creature} that was revived.
	 */
	@Override
	public void onReviveInside(Creature character)
	{
	}
	
	/**
	 * Retrieves the unique identifier for this stadium.<br>
	 * This ID is used to distinguish between different olympiad locations.
	 * @return The {@code int} value of the stadium ID.
	 */
	public int getStadiumId()
	{
		return _stadiumId;
	}
}
