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
package instances.IceQueensCastle;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;

import quests.Q10285_MeetingSirra.Q10285_MeetingSirra;

/**
 * Defines the logic and behavior for the {@code IceQueensCastle} instance zone.<br>
 * This class handles the script execution for players entering this specific area.
 * @author Adry_85
 */
public class IceQueensCastle extends InstanceScript
{
	// NPCs
	private static final int FREYA = 18847;
	private static final int BATTALION_LEADER = 18848;
	private static final int LEGIONNAIRE = 18849;
	private static final int MERCENARY_ARCHER = 18926;
	private static final int ARCHERY_KNIGHT = 22767;
	private static final int JINIA = 32781;
	
	// Locations
	private static final Location START_LOC = new Location(114000, -112357, -11200, 0);
	private static final Location EXIT_LOC = new Location(113883, -108777, -848, 0);
	private static final Location FREYA_LOC = new Location(114730, -114805, -11200, 50);
	
	// Skill
	private static final SkillHolder ETHERNAL_BLIZZARD = new SkillHolder(6276, 1);
	
	// Misc
	private static final int TEMPLATE_ID = 137;
	private static final int ICE_QUEEN_DOOR = 23140101;
	private static final int MIN_LV = 82;
	
	/**
	 * Private constructor for the {@code IceQueensCastle} class.<br>
	 * This constructor initializes the instance by registering NPCs and events.<br>
	 * It sets up starting points and specific interaction IDs.
	 */
	private IceQueensCastle()
	{
		super(TEMPLATE_ID);
		addStartNpc(JINIA);
		addTalkId(JINIA);
		addSpawnId(FREYA);
		addSpellFinishedId(FREYA);
		addCreatureSeeId(BATTALION_LEADER, LEGIONNAIRE, MERCENARY_ARCHER);
	}
	
	/**
	 * Handles specific script events for the Ice Queen's Castle instance.<br>
	 * This method processes logic for combat, movement, and quest progression.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ATTACK_KNIGHT":
			{
				World.forEachVisibleObject(npc, Creature.class, character ->
				{
					if ((character.getId() == ARCHERY_KNIGHT) && !character.isDead() && !character.asAttackable().isDecayed())
					{
						npc.setRunning();
						npc.getAI().setIntentionAttack(character);
						npc.asAttackable().addDamageHate(character, 0, 999999);
					}
				});
				startScriptTimer("ATTACK_KNIGHT", 3000, npc);
				break;
			}
			case "TIMER_MOVING":
			{
				if (npc != null)
				{
					npc.getAI().setIntentionMoveTo(FREYA_LOC);
				}
				break;
			}
			case "TIMER_BLIZZARD":
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_CAN_NO_LONGER_STAND_BY);
				npc.stopMove(null);
				npc.setTarget(player);
				npc.doCast(ETHERNAL_BLIZZARD.getSkill());
				break;
			}
			case "TIMER_SCENE_21":
			{
				if (npc != null)
				{
					playMovie(player, Movie.SC_BOSS_FREYA_FORCED_DEFEAT);
					startScriptTimer("TIMER_PC_LEAVE", 24000, player);
					npc.deleteMe();
				}
				break;
			}
			case "TIMER_PC_LEAVE":
			{
				final QuestState qs = player.getQuestState(Q10285_MeetingSirra.class.getSimpleName());
				if (qs != null)
				{
					qs.setMemoState(3);
					qs.setCond(10, true);
					player.teleToLocation(EXIT_LOC, null);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method triggers specific behaviors if the {@code Creature} is a player.<br>
	 * It checks for nearby active knights to initiate combat and quest timers.
	 * @param npc The {@code Npc} that detects the creature.
	 * @param creature The {@code Creature} being seen by the NPC.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer() && npc.isScriptValue(0))
		{
			World.forEachVisibleObject(npc, Creature.class, character ->
			{
				if ((character.getId() == ARCHERY_KNIGHT) && !character.isDead() && !character.asAttackable().isDecayed())
				{
					npc.setRunning();
					npc.getAI().setIntentionAttack(character);
					npc.asAttackable().addDamageHate(character, 0, 999999);
					npc.setScriptValue(1);
					startScriptTimer("ATTACK_KNIGHT", 5000, npc);
				}
			});
			npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.S1_MAY_THE_PROTECTION_OF_THE_GODS_BE_UPON_YOU, creature.getName());
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns in the instance.<br>
	 * It initializes specific quest timers for the spawned NPC.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("TIMER_MOVING", 60000, npc);
		startScriptTimer("TIMER_BLIZZARD", 180000, npc);
	}
	
	/**
	 * This method is called when a spell finishes.<br>
	 * It checks if the skill used was {@code ETHERNAL_BLIZZARD}.<br>
	 * If it matches, it starts a quest timer for the instance leader.
	 * @param npc The {@code Npc} that cast the spell.
	 * @param player The {@code Player} who cast the spell.
	 * @param skill The {@code Skill} object representing the spell used.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			final Player leader = world.getParameters().getObject("player", Player.class);
			if ((skill == ETHERNAL_BLIZZARD.getSkill()) && (leader != null))
			{
				startScriptTimer("TIMER_SCENE_21", 1000, npc, leader);
			}
		}
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * This method triggers the instance entrance for the specified template.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return The result of the super class {@code onTalk} method.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		if (checkConditions(talker))
		{
			enterInstance(talker, npc, TEMPLATE_ID);
		}
		
		return super.onTalk(npc, talker);
	}
	
	/**
	 * Handles logic when a {@code Player} enters the instance.<br>
	 * This method sets up initial parameters and opens the door if it is their first time.<br>
	 * It also teleports the player to the starting location.
	 * @param player The {@code Player} entering the instance.
	 * @param world The {@code Instance} where the player entered.
	 * @param firstEntrance A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance world, boolean firstEntrance)
	{
		if (firstEntrance)
		{
			world.addAllowed(player);
			world.setParameter("player", player);
			world.openCloseDoor(ICE_QUEEN_DOOR, true);
		}
		
		teleportPlayer(player, START_LOC, world.getId(), false);
	}
	
	/**
	 * Verifies if the player meets the requirements to enter the instance.<br>
	 * It checks if the {@code Player} level is at least {@code MIN_LV}.<br>
	 * If the level is too low, it sends a system message and returns {@code false}.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if requirements are met, otherwise {@code false}.
	 */
	protected boolean checkConditions(Player player)
	{
		if (player.getLevel() < MIN_LV)
		{
			player.sendPacket(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
			return false;
		}
		
		return true;
	}
	
	/**
	 * This is the main entry point for the {@code IceQueensCastle} class.<br>
	 * It initializes a new instance of the class to start the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new IceQueensCastle();
	}
}
