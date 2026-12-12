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
package ai.areas.Hellbound.AI.Zones.BaseTower;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.data.xml.DoorData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Represents the base tower area within the Hellbound zone.<br>
 * This class handles the specific logic and behaviors for this location.<br>
 * It extends {@code Script} to manage interactive elements in the tower.
 * @author GKR
 */
public class BaseTower extends Script
{
	// NPCs
	private static final int GUZEN = 22362;
	private static final int KENDAL = 32301;
	private static final int BODY_DESTROYER = 22363;
	
	// Skills
	private static final SkillHolder DEATH_WORD = new SkillHolder(5256, 1);
	
	// Misc
	private static final Map<Integer, Player> BODY_DESTROYER_TARGET_LIST = new ConcurrentHashMap<>();
	
	/**
	 * Initializes the {@code BaseTower} script.<br>
	 * This constructor registers specific NPC IDs for various events.<br>
	 * It sets up requirements for talking, aggro, and killing.
	 */
	public BaseTower()
	{
		addKillId(GUZEN);
		addKillId(BODY_DESTROYER);
		addFirstTalkId(KENDAL);
		addAggroRangeEnterId(BODY_DESTROYER);
	}
	
	/**
	 * Handles specific events triggered by the {@code BaseTower} script.<br>
	 * It checks for a {@code CLOSE} event to interact with doors.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("CLOSE"))
		{
			DoorData.getInstance().getDoor(20260004).closeMe();
		}
	}
	
	/**
	 * Handles the dialogue shown when a player talks to an {@code Npc} for the first time.<br>
	 * It checks the {@code PlayerClass} of the {@code Player}.<br>
	 * Different HTML files are returned based on whether the player is a {@code HELL_KNIGHT} or {@code SOULTAKER}.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return The name of the HTML file to display as dialogue.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final PlayerClass playerClass = player.getPlayerClass();
		if (playerClass.equalsOrChildOf(PlayerClass.HELL_KNIGHT) || playerClass.equalsOrChildOf(PlayerClass.SOULTAKER))
		{
			return "32301-02.htm";
		}
		
		return "32301-01.htm";
	}
	
	/**
	 * This method is called when an {@code Npc} enters the aggro range of a {@code Player}.<br>
	 * It handles the initial targeting logic for specific NPCs.<br>
	 * If the NPC is not already in the target list, it sets the player as its target and casts a skill.
	 * @param npc The {@code Npc} that entered the aggro range.
	 * @param player The {@code Player} who triggered the aggro.
	 * @param isSummon Indicates whether the action was triggered by a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		final int objectId = npc.getObjectId();
		if (!BODY_DESTROYER_TARGET_LIST.containsKey(objectId))
		{
			BODY_DESTROYER_TARGET_LIST.put(objectId, player);
			npc.setTarget(player);
			npc.doCast(DEATH_WORD.getSkill());
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles specific logic for different NPC types.<br>
	 * For example, it can trigger door openings or remove skill effects.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who killed the {@code Npc}.
	 * @param isSummon A boolean indicating if the kill was caused by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		switch (npc.getId())
		{
			case GUZEN:
			{
				// Should Kendal be despawned before Guzen's spawn? Or it will be crowd of Kendal's
				addSpawn(KENDAL, npc.getSpawn().getLocation(), false, npc.getSpawn().getRespawnDelay(), false);
				DoorData.getInstance().getDoor(20260003).openMe();
				DoorData.getInstance().getDoor(20260004).openMe();
				startScriptTimer("CLOSE", 60000, npc, false);
				break;
			}
			case BODY_DESTROYER:
			{
				final int objectId = npc.getObjectId();
				if (BODY_DESTROYER_TARGET_LIST.containsKey(objectId))
				{
					final Player pl = BODY_DESTROYER_TARGET_LIST.get(objectId);
					if ((pl != null) && pl.isOnline() && !pl.isDead())
					{
						pl.stopSkillEffects(SkillFinishType.REMOVED, DEATH_WORD.getSkillId());
					}
					
					BODY_DESTROYER_TARGET_LIST.remove(objectId);
				}
				break;
			}
		}
	}
}
