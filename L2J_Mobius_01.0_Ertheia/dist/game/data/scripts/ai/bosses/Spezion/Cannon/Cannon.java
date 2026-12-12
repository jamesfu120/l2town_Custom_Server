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
package ai.bosses.Spezion.Cannon;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.OnEventTrigger;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the artificial intelligence for the {@code Cannon} boss.<br>
 * It defines the behaviors and actions performed by this specific entity during combat.
 * @author St3eT
 */
public class Cannon extends Script
{
	// NPCs
	private static final int[] CANNONS =
	{
		32939,
		32940,
		32941,
		32942,
	};
	private static final int INVISIBLE_NPC = 32943;
	
	// Skills
	private static final SkillHolder PRESENT_SKILL = new SkillHolder(14175, 1); // Cannon Blast
	// Items
	private static final int CANNONBALL = 17611; // Giant Cannonbal
	private static final int MEMORY_FRAGMENT = 17612; // Memory Fragment
	private static final int F_MEMORY_FRAGMENT = 17613; // Frightening Memory Fragment
	
	// Misc
	private static final Map<Integer, Integer> TRANSFORM_DATA = new HashMap<>();
	static
	{
		TRANSFORM_DATA.put(22965, 22979); // Novice Phantom -> Novice Escort Swordsman
		TRANSFORM_DATA.put(22966, 22980); // Phantom Wizard -> Novice Escort Wizard
		TRANSFORM_DATA.put(22967, 22981); // Median Phantom -> Median Escort Swordsman
	}
	
	/**
	 * Private constructor for the {@code Cannon} class.<br>
	 * This constructor initializes the required NPC IDs and event triggers.<br>
	 * It registers all necessary script hooks during object creation.
	 */
	private Cannon()
	{
		addStartNpc(CANNONS);
		addTalkId(CANNONS);
		addFirstTalkId(CANNONS);
		addSpawnId(CANNONS);
		addSpellFinishedId(CANNONS);
		addKillId(TRANSFORM_DATA.keySet());
		addKillId(TRANSFORM_DATA.values());
	}
	
	/**
	 * Handles specific events for the cannon script.<br>
	 * It manages item usage, recharge states, and monster transformations.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} interacting with the cannon.
	 * @return A string containing HTML text or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "useCannonBall":
			{
				if (npc.isScriptValue(0))
				{
					htmltext = "cannon-recharge.html";
				}
				else if (getQuestItemsCount(player, CANNONBALL) == 0)
				{
					htmltext = "cannon-noItem.html";
				}
				else
				{
					takeItems(player, CANNONBALL, 1);
					npc.setScriptValue(0);
					npc.setTitleString(NpcStringId.CANNON_IS_LOADING);
					npc.broadcastInfo();
					addSkillCastDesire(npc, npc, PRESENT_SKILL, 23);
					startScriptTimer("CANNON_RECHARGE", 300000, npc);
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the script timers of the cannon script.<br>
	 * It manages the cannon recharge, light zone check and countdown timers.
	 * @param event The name of the timer.
	 * @param npc The {@code Npc} instance the timer runs on.
	 * @param player The {@code Player} the timer runs for.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "CANNON_RECHARGE":
			{
				npc.setScriptValue(1);
				npc.setTitleString(NpcStringId.EMPTY_CANNON);
				npc.broadcastInfo();
				break;
			}
			case "LIGHT_CHECK":
			{
				World.forEachVisibleObjectInRange(npc, Monster.class, 1000, monster ->
				{
					final int monsterId = monster.getId();
					if (TRANSFORM_DATA.containsKey(monsterId))
					{
						final Npc transformed = addSpawn(TRANSFORM_DATA.get(monsterId), monster);
						transformed.getVariables().set("DROP_MEMORY_FRAGMENT", true);
						transformed.getVariables().set("COUNTDOWN_TIME", 21);
						startScriptTimer("COUTDOWN", 100, transformed);
						monster.deleteMe();
					}
				});
				break;
			}
			case "COUTDOWN":
			{
				final int time = npc.getVariables().getInt("COUNTDOWN_TIME", 0) - 1;
				final boolean dead = npc.isDead();
				npc.setTitle(dead ? null : Integer.toString(time));
				npc.broadcastInfo();
				if (time == 0)
				{
					npc.deleteMe();
				}
				else if (!dead)
				{
					npc.getVariables().set("COUNTDOWN_TIME", time);
					startScriptTimer("COUTDOWN", 1000, npc);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method determines which items the NPC should drop based on its variables.<br>
	 * It may drop memory fragments or cannonballs depending on specific conditions.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the NPC was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getVariables().getBoolean("DROP_MEMORY_FRAGMENT", false))
		{
			npc.dropItem(killer, MEMORY_FRAGMENT, 1);
			npc.dropItem(killer, F_MEMORY_FRAGMENT, 1);
		}
		else if (getRandom(10) < 1)
		{
			npc.dropItem(killer, CANNONBALL, 1);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It starts the recharge timer for the cannon.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("CANNON_RECHARGE", 1000, npc);
	}
	
	/**
	 * This method is called when a spell finishes casting.<br>
	 * It handles specific effects for the {@code PRESENT_SKILL}.<br>
	 * It triggers an earthquake and spawns a light source.
	 * @param npc The {@code Npc} that cast the skill.
	 * @param player The {@code Player} who was targeted by the skill.
	 * @param skill The {@code Skill} object representing the finished spell.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		if (skill.getId() == PRESENT_SKILL.getSkillId())
		{
			final StatSet npcParams = npc.getParameters();
			npc.broadcastPacket(new Earthquake(npc, 10, 5));
			npc.broadcastPacket(new OnEventTrigger(npcParams.getInt("TRIGGER_ID"), true));
			final Npc light = addSpawn(INVISIBLE_NPC, npcParams.getInt("LIGHT_ZONE_POS_X"), npcParams.getInt("LIGHT_ZONE_POS_Y"), npcParams.getInt("LIGHT_ZONE_POS_Z"), 0, false, 10000);
			startScriptTimer("LIGHT_CHECK", 500, light);
		}
	}
	
	/**
	 * This method handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return A {@code String} containing the filename for the dialogue UI.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "cannon.html";
	}
	
	/**
	 * This is the entry point for the {@code Cannon} class.<br>
	 * It initializes a new instance of the {@code Cannon} script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Cannon();
	}
}
