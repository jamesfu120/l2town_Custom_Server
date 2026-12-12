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
package events.ChuseokHarvestFestival;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.OnDailyReset;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Manages the logic for the Chuseok Harvest Festival event.<br>
 * This class handles the festival mechanics and activities for players.<br>
 * It extends {@code LongTimeEvent} to manage its duration.
 * @URL https://l2central.info/main/events_and_promos/1459.html
 * @author CostyKiller
 */
public class ChuseokHarvestFestival extends LongTimeEvent
{
	// NPCs
	private static final int MOON_RABBIT = 34604;
	private static final int FULL_MOON = 34605;
	
	// Item
	private static final int WISH_TICKET = 82196;
	
	// Skill
	private static final SkillHolder ENERGY_BUFF = new SkillHolder(34288, 1); // Full Moon's Festive Energy
	
	// Misc
	private static final String CHUSEOK_HARVEST_FESTIVAL_VAR = "CHUSEOK_HARVEST_FESTIVAL_TICKET_RECEIVED";
	private static final int PLAYER_LEVEL = 105;
	
	// Moon Location
	private static final Location FULL_MOON_LOC = new Location(81241, 148863, -3472);
	
	/**
	 * Initializes the {@code ChuseokHarvestFestival} event.<br>
	 * This constructor sets up the required NPCs and dialogue IDs.<br>
	 * It registers the {@code MOON_RABBIT} as a starting NPC.<br>
	 * It links the initial talk and subsequent dialogues to the {@code FULL_MOON}.
	 */
	public ChuseokHarvestFestival()
	{
		addStartNpc(MOON_RABBIT);
		addFirstTalkId(MOON_RABBIT, FULL_MOON);
		addTalkId(MOON_RABBIT, FULL_MOON);
	}
	
	/**
	 * Handles specific interactions for the Chuseok Harvest Festival event.<br>
	 * This method processes requests like getting tickets, buffs, or teleporting.
	 * @param event The identifier of the action being performed.
	 * @param npc The {@code Npc} entity involved in the interaction.
	 * @param player The {@code Player} who triggered the event.
	 * @return The name of the HTML file to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "34604.htm":
			case "34604-1.htm":
			case "34605.htm":
			case "34605-1.htm":
			case "34605-2.htm":
			{
				htmltext = event;
				break;
			}
			case "getTicket":
			{
				if (npc.getId() != FULL_MOON)
				{
					break;
				}
				
				if (player.getLevel() < PLAYER_LEVEL)
				{
					htmltext = "no-level.htm";
					break;
				}
				
				if (player.getVariables().getBoolean(CHUSEOK_HARVEST_FESTIVAL_VAR, false))
				{
					player.sendPacket(SystemMessageId.YOU_HAVE_ALREADY_BEEN_REWARDED_FOR_ENTERING_A_WISH_YOU_CAN_ONLY_MAKE_1_WISH_PER_CHARACTER);
					break;
				}
				
				player.getVariables().set(CHUSEOK_HARVEST_FESTIVAL_VAR, true);
				player.getVariables().storeMe();
				giveItems(player, WISH_TICKET, 1);
				break;
			}
			case "getBuff":
			{
				if (npc.getId() != FULL_MOON)
				{
					break;
				}
				
				if (player.getLevel() < PLAYER_LEVEL)
				{
					htmltext = "no-level.htm";
					break;
				}
				
				if (player.isAffectedBySkill(ENERGY_BUFF))
				{
					player.sendPacket(SystemMessageId.YOU_CANNOT_CHANGE_YOUR_WISH_ONCE_ENTERED_PROCEED);
					break;
				}
				
				SkillCaster.triggerCast(player, player, ENERGY_BUFF.getSkill());
				break;
			}
			case "moveToTheMoon":
			{
				if (npc.getId() == MOON_RABBIT)
				{
					player.teleToLocation(FULL_MOON_LOC, true);
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the first interaction between a player and an {@code Npc}.<br>
	 * It determines which dialogue file to display based on the NPC ID.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A string representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".htm";
	}
	
	/**
	 * Handles the daily reset logic for the Chuseok Harvest Festival.<br>
	 * This method clears event variables for both online and offline players.<br>
	 * It ensures that progress is reset correctly every day during the event period.
	 * @param event The {@code OnDailyReset} event object containing reset details.
	 */
	@RegisterEvent(EventType.ON_DAILY_RESET)
	@RegisterType(ListenerRegisterType.GLOBAL)
	public void onDailyReset(OnDailyReset event)
	{
		if (!isEventPeriod())
		{
			return;
		}
		
		// Update data for offline players.
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM character_variables WHERE var = ? AND charId IN (SELECT charId FROM characters WHERE online = 0)"))
		{
			ps.setString(1, CHUSEOK_HARVEST_FESTIVAL_VAR);
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Could not reset variables: " + e.getMessage());
		}
		
		// Update data for online players.
		for (Player player : World.getPlayers())
		{
			player.getVariables().remove(CHUSEOK_HARVEST_FESTIVAL_VAR);
		}
		
		LOGGER.info(getClass().getSimpleName() + " has been reset.");
	}
	
	/**
	 * This is the entry point for the {@code ChuseokHarvestFestival} class.<br>
	 * It initializes a new instance of the event.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new ChuseokHarvestFestival();
	}
}
