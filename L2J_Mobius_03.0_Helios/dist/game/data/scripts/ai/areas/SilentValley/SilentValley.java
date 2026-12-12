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
package ai.areas.SilentValley;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This class defines the artificial intelligence behavior for the {@code SilentValley} area.<br>
 * It handles specific NPC actions and logic within this region.
 * @author malyelfik
 */
public class SilentValley extends Script
{
	// Skills
	private static final SkillHolder BETRAYAL = new SkillHolder(6033, 1); // Treasure Seeker's Betrayal
	private static final SkillHolder BLAZE = new SkillHolder(4157, 10); // NPC Blaze - Magic
	// Item
	private static final int SACK = 13799; // Treasure Sack of the Ancient Giants
	
	// Chance
	private static final int SPAWN_CHANCE = 2;
	private static final int CHEST_DIE_CHANCE = 5;
	
	// Monsters
	private static final int CHEST = 18693; // Treasure Chest of the Ancient Giants
	private static final int GUARD1 = 18694; // Treasure Chest Guard
	private static final int GUARD2 = 18695; // Treasure Chest Guard
	private static final int[] MOBS =
	{
		20965, // Chimera Piece
		20966, // Changed Creation
		20967, // Past Creature
		20968, // Nonexistent Man
		20969, // Giant's Shadow
		20970, // Soldier of Ancient Times
		20971, // Warrior of Ancient Times
		20972, // Shaman of Ancient Times
		20973, // Forgotten Ancient People
	};
	
	/**
	 * Private constructor for the {@code SilentValley} class.<br>
	 * This constructor initializes the script by registering various IDs.<br>
	 * It sets up attack, event, kill, spawn, and sight IDs.
	 */
	private SilentValley()
	{
		addAttackId(MOBS);
		addAttackId(CHEST, GUARD1, GUARD2);
		addEventReceivedId(GUARD1, GUARD2);
		addKillId(MOBS);
		addSpawnId(CHEST, GUARD2);
		addCreatureSeeId(MOBS);
		addCreatureSeeId(GUARD1, GUARD2);
	}
	
	/**
	 * Handles specific events for the {@code Npc}.<br>
	 * This method processes actions like clearing the NPC or spawning a chest.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((npc != null) && !npc.isDead())
		{
			switch (event)
			{
				case "CLEAR":
				{
					npc.doDie(null);
					break;
				}
				case "CLEAR_EVENT":
				{
					npc.broadcastEvent("CLEAR_ALL_INSTANT", 2000, null);
					npc.doDie(null);
					break;
				}
				case "SPAWN_CHEST":
				{
					addSpawn(CHEST, npc.getX() - 100, npc.getY(), npc.getZ() - 100, 0, false, 0);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} attacks a {@code Player}.<br>
	 * This method triggers specific behaviors based on the NPC type.<br>
	 * It manages skill casting, item drops, and target selection.
	 * @param npc The {@code Npc} performing the attack.
	 * @param player The {@code Player} being attacked.
	 * @param damage The amount of damage dealt in this attack.
	 * @param isSummon Whether the NPC was spawned as a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isSummon)
	{
		switch (npc.getId())
		{
			case CHEST:
			{
				if (!isSummon && npc.isScriptValue(0))
				{
					npc.setScriptValue(1);
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_WILL_BE_CURSED_FOR_SEEKING_THE_TREASURE);
					npc.setTarget(player);
					npc.doCast(BETRAYAL.getSkill());
				}
				else if (isSummon || (getRandom(100) < CHEST_DIE_CHANCE))
				{
					npc.dropItem(player, SACK, 1);
					npc.broadcastEvent("CLEAR_ALL", 2000, null);
					npc.doDie(null);
					cancelScriptTimer("CLEAR_EVENT", npc);
				}
				break;
			}
			case GUARD1:
			case GUARD2:
			{
				npc.setTarget(player);
				npc.doCast(BLAZE.getSkill());
				addAttackPlayerDesire(npc, player);
				break;
			}
			default:
			{
				if (isSummon)
				{
					addAttackPlayerDesire(npc, player);
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles logic for spawning new entities based on the kill event.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Whether the killing action was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(1000) < SPAWN_CHANCE)
		{
			final int newZ = npc.getZ() + 100;
			final int npcX = npc.getX();
			final int npcY = npc.getY();
			addSpawn(GUARD2, npcX + 100, npcY, newZ, 0, false, 0);
			addSpawn(GUARD1, npcX - 100, npcY, newZ, 0, false, 0);
			addSpawn(GUARD1, npcX, npcY + 100, newZ, 0, false, 0);
			addSpawn(GUARD1, npcX, npcY - 100, newZ, 0, false, 0);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method checks if the creature is playable and determines the reaction.<br>
	 * It can trigger skill casts or set new targets based on specific conditions.
	 * @param npc The {@code Npc} that performs the action.
	 * @param creature The {@code Creature} that was spotted.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayable())
		{
			final Player player = (creature.isSummon()) ? creature.asSummon().getOwner() : creature.asPlayer();
			if ((npc != null) && ((npc.getId() == GUARD1) || (npc.getId() == GUARD2)))
			{
				npc.setTarget(player);
				npc.doCast(BLAZE.getSkill());
				addAttackPlayerDesire(npc, player);
			}
			else if (creature.isAffectedBySkill(BETRAYAL.getSkillId()))
			{
				addAttackPlayerDesire(npc, player);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It handles the initial setup for different types of NPCs.<br>
	 * If the NPC is a chest, it becomes invincible and starts a specific timer.<br>
	 * Otherwise, it starts a spawn timer.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		if (npc.getId() == CHEST)
		{
			npc.setInvul(true);
			startScriptTimer("CLEAR_EVENT", 300000, npc);
		}
		else
		{
			startScriptTimer("SPAWN_CHEST", 10000, npc);
		}
	}
	
	/**
	 * Handles specific events received by an {@code Npc}.<br>
	 * This method processes commands like "CLEAR_ALL" and "CLEAR_ALL_INSTANT".<br>
	 * It ensures the {@code receiver} is alive before taking action.
	 * @param eventName The name of the event being triggered.
	 * @param sender The {@code Npc} that sent the event.
	 * @param receiver The {@code Npc} receiving the event.
	 * @param reference The {@code WorldObject} associated with the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEventReceived(String eventName, Npc sender, Npc receiver, WorldObject reference)
	{
		if ((receiver != null) && !receiver.isDead())
		{
			switch (eventName)
			{
				case "CLEAR_ALL":
				{
					startScriptTimer("CLEAR", 60000, receiver);
					break;
				}
				case "CLEAR_ALL_INSTANT":
				{
					receiver.doDie(null);
					break;
				}
			}
		}
		
		return super.onEventReceived(eventName, sender, receiver, reference);
	}
	
	/**
	 * This is the entry point for the {@code SilentValley} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SilentValley();
	}
}
