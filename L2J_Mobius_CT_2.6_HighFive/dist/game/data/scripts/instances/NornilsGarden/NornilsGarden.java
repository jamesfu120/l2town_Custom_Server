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
package instances.NornilsGarden;

import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

import quests.Q00179_IntoTheLargeCavern.Q00179_IntoTheLargeCavern;

/**
 * This class handles the logic for the {@code NornilsGarden} instance.<br>
 * It manages the scripts and events specific to this dungeon area.
 * @author Gnacik
 */
public class NornilsGarden extends InstanceScript
{
	// NPCs
	private static final int GARDEN_GUARD = 32330;
	private static final int[] FINAL_GATES =
	{
		32260,
		32261,
		32262
	};
	
	// Skills
	private static final Skill SKILL_1 = SkillData.getInstance().getSkill(4322, 1);
	private static final Skill SKILL_2 = SkillData.getInstance().getSkill(4327, 1);
	private static final Skill SKILL_3 = SkillData.getInstance().getSkill(4329, 1);
	private static final Skill SKILL_4 = SkillData.getInstance().getSkill(4324, 1);
	
	// Locations
	private static final Location SPAWN_PPL = new Location(-111184, 74540, -12430);
	private static final Location EXIT_PPL = new Location(-74058, 52040, -3680);
	
	// Misc
	private static final int TEMPLATE_ID = 11;
	private static final int DURATION_TIME = 70;
	private static final int INSTANCE_LEVEL_MIN = 17;
	private static final int INSTANCE_LEVEL_MAX = 21;
	private static final int[][] AUTO_GATES =
	{
		// @formatter:off
		// Warriors gate
		{ 20110, 16200001 },
		// Midway gate
		{ 20111, 16200004 },
		// Gate
		{ 20112, 16200013 }
		// @formatter:on
	};
	private static final int HERB_JAR = 18478;
	private static final int[][] GATEKEEPERS =
	{
		// @formatter:off
		{ 18352, 9703, 0 }, // Kamael Guard
		{ 18353, 9704, 0 }, // Guardian of Records
		{ 18354, 9705, 0 }, // Guardian of Observation
		{ 18355, 9706, 0 }, // Spicula's Guard
		{ 18356, 9707, 16200024 }, // Harkilgamed's Gatekeeper
		{ 18357, 9708, 16200025 }, // Rodenpicula's Gatekeeper
		{ 18358, 9713, 0 }, // Guardian of Secrets
		{ 18359, 9709, 16200023 }, // Arviterre's Guardian
		{ 18360, 9710, 0 }, // Katenar's Gatekeeper
		{ 18361, 9711, 0 }, // Guardian of Prediction
		{ 25528, 9712, 0 }  // Tiberias
	};
	private static final int[][] HP_HERBS_DROPLIST =
	{
		// itemId, count, chance
		{ 8602, 1, 10 },
		{ 8601, 2, 40 },
		{ 8600, 3, 70 }
	};
	private static final int[][] GROUP_1 = 
	{
		{ 18363, -109899, 74431, -12528, 16488 },
		{ 18483, -109701, 74501, -12528, 24576 },
		{ 18483, -109892, 74886, -12528,     0 },
		{ 18363, -109703, 74879, -12528, 49336 }
	};
	private static final int[][] GROUP_2 = 
	{
		{ 18363, -110393, 78276, -12848, 49152 },
		{ 18363, -110561, 78276, -12848, 49152 },
		{ 18362, -110414, 78495, -12905, 48112 },
		{ 18362, -110545, 78489, -12903, 48939 },
		{ 18483, -110474, 78601, -12915, 49488 },
		{ 18362, -110474, 78884, -12915, 49338 },
		{ 18483, -110389, 79131, -12915, 48539 },
		{ 18483, -110551, 79134, -12915, 49151 }
	};
	private static final int[][] GROUP_3 =
	{
		{ 18483, -107798, 80721, -12912, 0 },
		{ 18483, -107798, 80546, -12912, 0 },
		{ 18347, -108033, 80644, -12912, 0 },
		{ 18363, -108520, 80647, -12912, 0 },
		{ 18483, -108740, 80752, -12912, 0 },
		{ 18363, -109016, 80642, -12912, 0 },
		{ 18483, -108740, 80546, -12912, 0 }
	};	
	private static final int[][] GROUP_4 =
	{
		{ 18362, -110082, 83998, -12928, 0 },
		{ 18362, -110082, 84210, -12928, 0 },
		{ 18363, -109963, 84102, -12896, 0 },
		{ 18347, -109322, 84102, -12880, 0 },
		{ 18362, -109131, 84097, -12880, 0 },
		{ 18483, -108932, 84101, -12880, 0 },
		{ 18483, -109313, 84488, -12880, 0 },
		{ 18362, -109122, 84490, -12880, 0 },
		{ 18347, -108939, 84489, -12880, 0 }
	};
	private static final int[][] MP_HERBS_DROPLIST =
	{
		// itemId, count, chance
		{ 8605, 1, 10 },
		{ 8604, 2, 40 },
		{ 8603, 3, 70 }
		// @formatter:on
	};
	
	/**
	 * Handles the logic for dropping herbs from a mob.<br>
	 * It iterates through the provided drop table and checks against a random chance.<br>
	 * If the roll is successful, the item is given to the player.
	 * @param mob The {@code Npc} that is dropping the items.
	 * @param player The {@code Player} who receives the dropped items.
	 * @param drop A 2D integer array containing item IDs, counts, and drop chances.
	 */
	private void dropHerb(Npc mob, Player player, int[][] drop)
	{
		final int chance = getRandom(100);
		for (int[] element : drop)
		{
			if (chance < element[2])
			{
				mob.dropItem(player, element[0], element[1]);
			}
		}
	}
	
	/**
	 * Applies various skills to the target creature.<br>
	 * This method checks if each skill is defined before applying it.
	 * @param ch The {@code Creature} that will receive the buffs.
	 */
	private void giveBuffs(Creature ch)
	{
		if (SKILL_1 != null)
		{
			SKILL_1.applyEffects(ch, ch);
		}
		
		if (SKILL_2 != null)
		{
			SKILL_2.applyEffects(ch, ch);
		}
		
		if (SKILL_3 != null)
		{
			SKILL_3.applyEffects(ch, ch);
		}
		
		if (SKILL_4 != null)
		{
			SKILL_4.applyEffects(ch, ch);
		}
	}
	
	/**
	 * Private constructor for the {@code NornilsGarden} class.<br>
	 * This constructor initializes the instance script data.<br>
	 * It registers NPCs, talk IDs, and attack IDs required for the zone.
	 */
	private NornilsGarden()
	{
		super(TEMPLATE_ID);
		addStartNpc(GARDEN_GUARD);
		addFirstTalkId(GARDEN_GUARD);
		addTalkId(GARDEN_GUARD);
		for (int[] i : GATEKEEPERS)
		{
			addKillId(i[0]);
		}
		
		for (int[] i : AUTO_GATES)
		{
			addEnterZoneId(i[0]);
		}
		
		addTalkId(FINAL_GATES);
		addAttackId(HERB_JAR);
		addAttackId(18362); // first garden guard
	}
	
	/**
	 * Moves a {@code Player} to a specific {@code Location}.<br>
	 * This method also applies buffs to the player and their summon.<br>
	 * It then calls the superclass teleport logic.
	 * @param player The {@code Player} to be moved.
	 * @param loc The destination {@code Location}.
	 * @param instanceId The unique identifier for the instance.
	 */
	@Override
	public void teleportPlayer(Player player, Location loc, int instanceId)
	{
		giveBuffs(player);
		if (player.hasSummon())
		{
			giveBuffs(player.getSummon());
		}
		
		super.teleportPlayer(player, loc, instanceId);
	}
	
	/**
	 * Handles the logic for a player entering the Nornils Garden instance.<br>
	 * It validates the player's level and checks if they are already in an active instance.<br>
	 * If conditions are met, it creates a new dynamic instance and teleports the party inside.
	 * @param npc The {@code Npc} that triggered the entry.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return A {@code String} containing an error message if entry fails, or {@code null} if successful.
	 */
	private synchronized String enterInstance(Npc npc, Player player)
	{
		final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		if (world != null)
		{
			if (world.getTemplateId() != TEMPLATE_ID)
			{
				player.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON);
				return null;
			}
			
			// check for level difference again on reenter
			final int playerLevel = player.getLevel();
			if ((playerLevel > INSTANCE_LEVEL_MAX) || (playerLevel < INSTANCE_LEVEL_MIN))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(player);
				player.sendPacket(sm);
				return null;
			}
			
			// check what instance still exist
			final int worldInstanceId = world.getId();
			final Instance inst = InstanceManager.getInstance().getInstance(worldInstanceId);
			if (inst != null)
			{
				teleportPlayer(player, SPAWN_PPL, worldInstanceId);
			}
			
			return null;
		}
		
		// Creating new instance
		final String result = checkConditions(npc, player);
		if (!(result.equalsIgnoreCase("ok")))
		{
			return result;
		}
		
		final Instance instance = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(TEMPLATE_ID), player);
		instance.setDuration(DURATION_TIME);
		final int instanceId = instance.getId();
		LOGGER.info("Nornils Garden: started, Instance: " + instanceId + " created by player: " + player.getName());
		instance.setParameter("first_npc", addSpawn(18362, -109702, 74696, -12528, 49568, false, 0, false, instanceId));
		final Door door = instance.getDoor(16200010);
		if (door != null)
		{
			door.setTargetable(false);
			door.setMeshIndex(2);
		}
		
		// and finally teleport party into instance
		final Party party = player.getParty();
		if (party != null)
		{
			for (Player partyMember : party.getMembers())
			{
				instance.addAllowed(partyMember);
				teleportPlayer(partyMember, SPAWN_PPL, instanceId);
			}
		}
		
		return null;
	}
	
	/**
	 * Spawns the first group of mobs in the instance.<br>
	 * This method checks if the {@code npc} is the correct starting NPC.<br>
	 * It updates the {@code spawned_1} flag to true after spawning.
	 * @param npc The {@code Npc} that triggers the spawn event.
	 */
	private void spawn1(Npc npc)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
		{
			final StatSet params = world.getParameters();
			if (npc.equals(params.getObject("first_npc", Npc.class)) && !params.getBoolean("spawned_1", false))
			{
				world.setParameter("spawned_1", true);
				for (int[] mob : GROUP_1)
				{
					addSpawn(mob[0], mob[1], mob[2], mob[3], mob[4], false, 0, false, world.getId());
				}
			}
		}
	}
	
	/**
	 * Spawns the second group of mobs in the instance.<br>
	 * This method checks if the {@code Instance} has already spawned this group.<br>
	 * It updates the {@code spawned_2} flag to true before adding the mobs.
	 * @param npc The {@code Npc} used to identify the current world.
	 */
	private void spawn2(Npc npc)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
		{
			if (!world.getParameters().getBoolean("spawned_2", false))
			{
				world.setParameter("spawned_2", true);
				for (int[] mob : GROUP_2)
				{
					addSpawn(mob[0], mob[1], mob[2], mob[3], mob[4], false, 0, false, world.getId());
				}
			}
		}
	}
	
	/**
	 * Spawns the third group of mobs in the instance.<br>
	 * This method checks if the mobs have already been spawned before adding them to the world.<br>
	 * It updates the {@code spawned_3} flag to true upon successful spawning.
	 * @param creature The {@code Creature} that triggered the spawn event.
	 */
	private void spawn3(Creature creature)
	{
		final Instance world = creature.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
		{
			if (!world.getParameters().getBoolean("spawned_3", false))
			{
				world.setParameter("spawned_3", true);
				for (int[] mob : GROUP_3)
				{
					addSpawn(mob[0], mob[1], mob[2], mob[3], mob[4], false, 0, false, world.getId());
				}
			}
		}
	}
	
	/**
	 * Spawns the fourth group of mobs in the instance.<br>
	 * This method checks if the mobs have already been spawned before adding them.<br>
	 * It updates the {@code spawned_4} flag to true once the action is complete.
	 * @param creature The {@code Creature} that triggered the spawn event.
	 */
	private void spawn4(Creature creature)
	{
		final Instance world = creature.getInstanceWorld();
		if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
		{
			if (!world.getParameters().getBoolean("spawned_4", false))
			{
				world.setParameter("spawned_4", true);
				for (int[] mob : GROUP_4)
				{
					addSpawn(mob[0], mob[1], mob[2], mob[3], mob[4], false, 0, false, world.getId());
				}
			}
		}
	}
	
	/**
	 * Opens a specific door in the instance world.<br>
	 * This method resets the quest state and updates the door status.
	 * @param st The current {@code QuestState} of the player.
	 * @param player The {@code Player} who triggered the action.
	 * @param doorId The unique identifier for the door to be opened.
	 */
	public void openDoor(QuestState st, Player player, int doorId)
	{
		st.unset("correct");
		final Instance tmpworld = player.getInstanceWorld();
		if ((tmpworld != null) && (tmpworld.getTemplateId() == TEMPLATE_ID))
		{
			tmpworld.openCloseDoor(doorId, true);
		}
	}
	
	/**
	 * Validates if the player and their party meet the requirements to enter the instance.<br>
	 * Checks for party leadership, level ranges, proximity, and specific quest states.
	 * @param npc The {@code Npc} interacting with the player.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return A string representing the HTML file to display or {@code ok} if successful.
	 */
	private static String checkConditions(Npc npc, Player player)
	{
		final Party party = player.getParty();
		
		// player must be in party
		if (party == null)
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_CURRENTLY_IN_A_PARTY_SO_YOU_CANNOT_ENTER);
			return "32330-05.html";
		}
		
		// ...and be party leader
		if (party.getLeader() != player)
		{
			player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
			return "32330-08.html";
		}
		
		boolean kamael = false;
		
		// for each party member
		for (Player partyMember : party.getMembers())
		{
			// player level must be in range
			final int partyMemberLevel = partyMember.getLevel();
			if (partyMemberLevel > INSTANCE_LEVEL_MAX)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(partyMember);
				player.sendPacket(sm);
				return "32330-06.html";
			}
			
			if (partyMemberLevel < INSTANCE_LEVEL_MIN)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(partyMember);
				player.sendPacket(sm);
				return "32330-07.html";
			}
			
			if (partyMember.getPlayerClass().level() != 0)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(partyMember);
				player.sendPacket(sm);
				return "32330-06.html";
			}
			
			// player must be near party leader
			if (!partyMember.isInsideRadius3D(player, 500))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED);
				sm.addPcName(partyMember);
				player.sendPacket(sm);
				return "32330-08.html";
			}
			
			if (partyMember.getRace().ordinal() == 5)
			{
				final QuestState checkst = partyMember.getQuestState(Q00179_IntoTheLargeCavern.class.getSimpleName());
				if ((checkst != null) && (checkst.getState() == State.STARTED))
				{
					kamael = true;
				}
				else
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_QUEST_REQUIREMENT_IS_NOT_SUFFICIENT_AND_CANNOT_BE_ENTERED);
					sm.addPcName(partyMember);
					player.sendPacket(sm);
					return "32330-08.html";
				}
			}
		}
		
		if (!kamael)
		{
			return "32330-08.html";
		}
		
		return "ok";
	}
	
	/**
	 * This method is called when a {@code Creature} enters a specific zone.<br>
	 * It checks if the creature is an online player and not currently teleporting.<br>
	 * If the conditions are met, it triggers door openings or spawns based on the {@code ZoneType}.
	 * @param creature The {@code Creature} entering the zone.
	 * @param zone The {@code ZoneType} of the area entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer() && !creature.isDead() && !creature.isTeleporting() && creature.asPlayer().isOnline())
		{
			final Instance tmpworld = creature.getInstanceWorld();
			if ((tmpworld != null) && (tmpworld.getTemplateId() == TEMPLATE_ID))
			{
				for (int[] auto : AUTO_GATES)
				{
					final int zoneId = zone.getId();
					if (zoneId == auto[0])
					{
						tmpworld.openCloseDoor(auto[1], true);
					}
					
					if (zoneId == 20111)
					{
						spawn3(creature);
					}
					else if (zoneId == 20112)
					{
						spawn4(creature);
					}
				}
			}
		}
	}
	
	/**
	 * Handles specific script events for the Nornils Garden instance.<br>
	 * This method manages stage transitions, monster spawning, and door states.<br>
	 * It also handles initial entry logic for players.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} object associated with the event.
	 * @param player The {@code Player} object involved in the action.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		final int npcId = npc.getId();
		
		// Party members are teleported in without ever talking, so the way out cannot depend on a quest state.
		if ((npcId == 32258) && event.equalsIgnoreCase("exit"))
		{
			if (player.isInInstance())
			{
				super.teleportPlayer(player, EXIT_PPL, 0);
			}
			
			return htmltext;
		}
		
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return getNoQuestMsg(player);
		}
		
		if ((npcId == GARDEN_GUARD) && event.equalsIgnoreCase("enter_instance"))
		{
			try
			{
				htmltext = enterInstance(npc, player);
			}
			catch (Exception e)
			{
				// Not Important.
			}
		}
		else if (ArrayUtil.contains(FINAL_GATES, npcId))
		{
			if (event.equalsIgnoreCase("32260-02.html") || event.equalsIgnoreCase("32261-02.html") || event.equalsIgnoreCase("32262-02.html"))
			{
				st.unset("correct");
			}
			else if (StringUtil.isNumeric(event))
			{
				int correct = st.getInt("correct");
				correct++;
				st.set("correct", String.valueOf(correct));
				htmltext = npcId + "-0" + Integer.sum(correct, 2) + ".html";
			}
			else if (event.equalsIgnoreCase("check"))
			{
				final int correct = st.getInt("correct");
				if ((npcId == 32260) && (correct == 3))
				{
					openDoor(st, player, 16200014);
				}
				else if ((npcId == 32261) && (correct == 3))
				{
					openDoor(st, player, 16200015);
				}
				else if ((npcId == 32262) && (correct == 4))
				{
					openDoor(st, player, 16200016);
				}
				else
				{
					return npcId + "-00.html";
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks if the {@code Npc} is one of the final gates.<br>
	 * If the quest is started, it returns the specific dialogue file.<br>
	 * Otherwise, it returns a default message for players without the quest.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the talk.
	 * @return A string containing the dialogue filename or null.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if (ArrayUtil.contains(FINAL_GATES, npcId))
		{
			final QuestState cst = player.getQuestState(Q00179_IntoTheLargeCavern.class.getSimpleName());
			if ((cst != null) && (cst.getState() == State.STARTED))
			{
				return npcId + "-01.html";
			}
			
			return getNoQuestMsg(player);
		}
		
		return null;
	}
	
	/**
	 * Handles the dialogue when a player talks to an {@code Npc} for the first time.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		getQuestState(player, true);
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks the health of the {@code Npc} to trigger specific skills.<br>
	 * It also manages door states within the instance.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (npc.getId() == HERB_JAR && !npc.isDead())
		{
			dropHerb(npc, attacker, HP_HERBS_DROPLIST);
			dropHerb(npc, attacker, MP_HERBS_DROPLIST);
			npc.doDie(attacker);
		}
		else if (npc.getId() == 18362 && npc.isInInstance())
		{
			spawn1(npc);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles item drops and triggers specific world events based on the NPC ID.<br>
	 * The logic checks if the defeated NPC was a gatekeeper or a special trigger.
	 * @param npc The {@code Npc} that was just killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates whether the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return;
		}
		
		for (int[] gk : GATEKEEPERS)
		{
			final int npcId = npc.getId();
			if (npcId == gk[0])
			{
				// Drop key
				npc.dropItem(player, gk[1], 1);
				
				// Check if gatekeeper should open bridge, and open it
				if (gk[2] > 0)
				{
					final Instance tmpworld = player.getInstanceWorld();
					if ((tmpworld != null) && (tmpworld.getTemplateId() == TEMPLATE_ID))
					{
						tmpworld.openCloseDoor(gk[2], true);
					}
				}
			}
			
			if (npcId == 18355)
			{
				spawn2(npc);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code NornilsGarden} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new NornilsGarden();
	}
}
