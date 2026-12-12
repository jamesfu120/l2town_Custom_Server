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
package ai.areas.Hellbound.AI.NPC.Quarry;

import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import ai.areas.Hellbound.HellboundEngine;

/**
 * This class defines the artificial intelligence behavior for NPCs located in the Quarry area.<br>
 * It handles the logic and actions for {@code Quarry} entities within the Hellbound zone.
 * @author DS, GKR
 */
public class Quarry extends Script
{
	// NPCs
	private static final int SLAVE = 32299;
	
	// Items
	protected static final ItemChanceHolder[] DROP_LIST =
	{
		new ItemChanceHolder(9628, 261), // Leonard
		new ItemChanceHolder(9630, 175), // Orichalcum
		new ItemChanceHolder(9629, 145), // Adamantine
		new ItemChanceHolder(1876, 6667), // Mithril ore
		new ItemChanceHolder(1877, 1333), // Adamantine nugget
		new ItemChanceHolder(1874, 2222), // Oriharukon ore
	};
	
	// Zone
	private static final int ZONE = 40107;
	
	// Misc
	private static final int TRUST = 50;
	
	/**
	 * Initializes the {@code Quarry} script.<br>
	 * This constructor registers all necessary IDs for NPCs, events, and zones.
	 */
	public Quarry()
	{
		addSpawnId(SLAVE);
		addFirstTalkId(SLAVE);
		addStartNpc(SLAVE);
		addTalkId(SLAVE);
		addKillId(SLAVE);
		addEnterZoneId(ZONE);
	}
	
	/**
	 * Handles specific events for the {@code Quarry} script.<br>
	 * This method processes logic for following, time limits, and decay.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "FollowMe":
			{
				npc.getAI().setIntentionFollow(player);
				npc.setTarget(player);
				npc.setAutoAttackable(true);
				npc.setRHandId(9136);
				npc.setWalking();
				
				if (!hasScriptTimer("TIME_LIMIT", npc))
				{
					startScriptTimer("TIME_LIMIT", 900000, npc); // 15 min limit for save.
				}
				
				htmltext = "32299-02.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the timers for the {@code Quarry} script.<br>
	 * This method processes logic for time limits and decay.
	 * @param event The name of the timer to trigger.
	 * @param npc The {@code Npc} instance involved in the timer.
	 * @param player The {@code Player} instance involved in the timer.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "TIME_LIMIT":
			{
				for (ZoneType zone : ZoneManager.getInstance().getZones(npc))
				{
					if (zone.getId() == 40108)
					{
						npc.setTarget(null);
						npc.getAI().setIntentionActive();
						npc.setAutoAttackable(false);
						npc.setRHandId(0);
						npc.teleToLocation(npc.getSpawn().getLocation());
						return;
					}
				}
				
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HUN_HUNGRY);
				npc.doDie(npc);
				break;
			}
			case "DECAY":
			{
				if ((npc != null) && !npc.isDead())
				{
					if (npc.getTarget().isPlayer())
					{
						for (ItemChanceHolder item : DROP_LIST)
						{
							if (getRandom(10000) < item.getChance())
							{
								npc.dropItem(npc.getTarget().asPlayer(), item.getId(), (int) item.getCount());
								break;
							}
						}
					}
					
					npc.setAutoAttackable(false);
					npc.getSpawn().decreaseCount(npc);
					HellboundEngine.getInstance().updateTrust(TRUST, true);
					npc.deleteMe();
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It disables auto-attack for the {@code Npc}.
	 * @param npc The {@code Npc} that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setAutoAttackable(false);
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to an {@code Npc} for the first time.<br>
	 * This method checks the current level of the {@code HellboundEngine}.<br>
	 * It returns different HTML files based on whether the level is 5 or not.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (HellboundEngine.getInstance().getLevel() != 5)
		{
			return "32299.htm";
		}
		
		return "32299-01.htm";
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for what happens after a kill event.<br>
	 * The method disables auto-attack on the target {@code Npc}.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		npc.setAutoAttackable(false);
	}
	
	/**
	 * This method is called when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * It checks if the creature is a living slave and triggers a quest reward.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The type of the {@code ZoneType} entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isAttackable())
		{
			final Attackable npc = creature.asAttackable();
			if ((npc.getId() == SLAVE) && !npc.isDead() && !npc.isDecayed() && (npc.getAI().getIntention() == Intention.FOLLOW) && (HellboundEngine.getInstance().getLevel() == 5))
			{
				startScriptTimer("DECAY", 1000, npc);
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THANK_YOU_FOR_THE_RESCUE_IT_S_A_SMALL_GIFT);
			}
		}
	}
}
