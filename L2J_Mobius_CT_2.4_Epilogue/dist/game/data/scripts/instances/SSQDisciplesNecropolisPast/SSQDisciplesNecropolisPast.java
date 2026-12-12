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
package instances.SSQDisciplesNecropolisPast;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q00196_SevenSignsSealOfTheEmperor.Q00196_SevenSignsSealOfTheEmperor;

/**
 * This class manages the logic for the {@code SSQDisciplesNecropolisPast} instance zone.<br>
 * It handles the script execution for the Disciple's Necropolis Past area.
 * @author Adry_85
 */
public class SSQDisciplesNecropolisPast extends InstanceScript
{
	// NPCs
	private static final int SEAL_DEVICE = 27384;
	private static final int PROMISE_OF_MAMMON = 32585;
	private static final int SHUNAIMAN = 32586;
	private static final int LEON = 32587;
	private static final int DISCIPLES_GATEKEEPER = 32657;
	
	// Monsters
	private static final int LILITH = 32715;
	private static final int ANAKIM = 32718;
	private static final int LILIM_BUTCHER = 27371;
	private static final int LILIM_MAGUS = 27372;
	private static final int LILIM_KNIGHT_ERRANT = 27373;
	private static final int SHILENS_EVIL_THOUGHTS1 = 27374;
	private static final int SHILENS_EVIL_THOUGHTS2 = 27375;
	private static final int LILIM_KNIGHT = 27376;
	private static final int LILIM_SLAYER = 27377;
	private static final int LILIM_GREAT_MAGUS = 27378;
	private static final int LILIM_GUARD_KNIGHT = 27379;
	private static final int[] ANAKIM_GROUP =
	{
		ANAKIM,
		32719,
		32720,
		32721
	};
	private static final int[] LILITH_GROUP =
	{
		LILITH,
		32716,
		32717
	};
	
	// Items
	private static final int SACRED_SWORD_OF_EINHASAD = 15310;
	private static final int SEAL_OF_BINDING = 13846;
	
	// Skills
	private static final SkillHolder SEAL_ISOLATION = new SkillHolder(5980, 3);
	private static final Map<Integer, SkillHolder> SKILLS = new HashMap<>();
	static
	{
		SKILLS.put(32715, new SkillHolder(6187, 1)); // Presentation - Lilith Battle
		SKILLS.put(32716, new SkillHolder(6188, 1)); // Presentation - Lilith's Steward Battle1
		SKILLS.put(32717, new SkillHolder(6190, 1)); // Presentation - Lilith's Bodyguards Battle1
		SKILLS.put(32718, new SkillHolder(6191, 1)); // Presentation - Anakim Battle
		SKILLS.put(32719, new SkillHolder(6192, 1)); // Presentation - Anakim's Guardian Battle1
		SKILLS.put(32720, new SkillHolder(6194, 1)); // Presentation - Anakim's Guard Battle
		SKILLS.put(32721, new SkillHolder(6195, 1)); // Presentation - Anakim's Executor Battle
	}
	
	// Locations
	private static final Location ENTER = new Location(-89554, 216078, -7488);
	
	// String
	private static final String[] LILITH_SHOUT =
	{
		"How dare you try to contend against me in strength? Ridiculous.",
		"Anakim! In the name of Great Shilien, I will cut your throat!",
		"You cannot be the match of Lilith. I'll teach you a lesson!"
	};
	
	// Misc
	private static final int TEMPLATE_ID = 112;
	private static final int DOOR_1 = 17240102;
	private static final int DOOR_2 = 17240104;
	private static final int DOOR_3 = 17240106;
	private static final int DOOR_4 = 17240108;
	private static final int DOOR_5 = 17240110;
	private static final int DISCIPLES_NECROPOLIS_DOOR = 17240111;
	private static final Map<Integer, Location> LILITH_SPAWN = new HashMap<>();
	private static final Map<Integer, Location> ANAKIM_SPAWN = new HashMap<>();
	static
	{
		LILITH_SPAWN.put(LILITH, new Location(-83175, 217021, -7504, 49151));
		LILITH_SPAWN.put(32716, new Location(-83327, 216938, -7492, 50768));
		LILITH_SPAWN.put(32717, new Location(-83003, 216909, -7492, 4827));
		ANAKIM_SPAWN.put(ANAKIM, new Location(-83179, 216479, -7504, 16384));
		ANAKIM_SPAWN.put(32719, new Location(-83321, 216507, -7492, 16166));
		ANAKIM_SPAWN.put(32720, new Location(-83086, 216519, -7495, 15910));
		ANAKIM_SPAWN.put(32721, new Location(-83031, 216604, -7492, 17071));
	}
	
	/**
	 * Initializes the {@code SSQDisciplesNecropolisPast} instance script.<br>
	 * This constructor sets up the required NPCs and interaction IDs.<br>
	 * It registers specific actions for talking, attacking, and spawning.
	 */
	public SSQDisciplesNecropolisPast()
	{
		super(TEMPLATE_ID);
		addAttackId(SEAL_DEVICE);
		addFirstTalkId(SHUNAIMAN, LEON, DISCIPLES_GATEKEEPER);
		addKillId(LILIM_BUTCHER, LILIM_MAGUS, LILIM_KNIGHT_ERRANT, LILIM_KNIGHT, SHILENS_EVIL_THOUGHTS1, SHILENS_EVIL_THOUGHTS2, LILIM_SLAYER, LILIM_GREAT_MAGUS, LILIM_GUARD_KNIGHT);
		addAggroRangeEnterId(LILIM_BUTCHER, LILIM_MAGUS, LILIM_KNIGHT_ERRANT, LILIM_KNIGHT, SHILENS_EVIL_THOUGHTS1, SHILENS_EVIL_THOUGHTS2, LILIM_SLAYER, LILIM_GREAT_MAGUS, LILIM_GUARD_KNIGHT);
		addSpawnId(SEAL_DEVICE);
		addStartNpc(PROMISE_OF_MAMMON);
		addTalkId(PROMISE_OF_MAMMON, SHUNAIMAN, LEON, DISCIPLES_GATEKEEPER);
	}
	
	/**
	 * Handles the timers of the instance zone.<br>
	 * It processes logic for finishing the quest, teleporting players, and managing combat behaviors.
	 * @param event The name of the timer event being triggered.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			switch (event)
			{
				case "FINISH":
				{
					if (getQuestItemsCount(player, SEAL_OF_BINDING) >= 4)
					{
						player.abortAttack();
						playMovie(player, Movie.SSQ_SEALING_EMPEROR_2ND);
						startScriptTimer("TELEPORT", 27000, player);
					}
					break;
				}
				case "TELEPORT":
				{
					player.teleToLocation(ENTER);
					break;
				}
				case "FIGHT":
				{
					final List<Npc> anakimGroup = world.getNpcs(ANAKIM_GROUP);
					final List<Npc> lilithGroup = world.getNpcs(LILITH_GROUP);
					for (Npc caster : anakimGroup)
					{
						if ((caster != null) && !caster.isCastingNow())
						{
							makeCast(caster, lilithGroup);
						}
						
						if ((caster != null) && (caster.getId() == ANAKIM))
						{
							final int casterId = caster.getId();
							final int objectId = caster.getObjectId();
							if (caster.isScriptValue(0))
							{
								caster.broadcastPacket(new NpcSay(objectId, ChatType.NPC_SHOUT, casterId, "You, such a fool! The victory over this war belongs to Shilien!!!"));
								caster.setScriptValue(1);
							}
							else if (getRandom(100) < 10)
							{
								caster.broadcastPacket(new NpcSay(objectId, ChatType.NPC_SHOUT, casterId, getRandomEntry(LILITH_SHOUT)));
							}
						}
					}
					
					for (Npc caster : lilithGroup)
					{
						if ((caster != null) && !caster.isCastingNow())
						{
							makeCast(caster, anakimGroup);
						}
						
						if ((caster != null) && (caster.getId() == 32715))
						{
							final int casterId = caster.getId();
							final int objectId = caster.getObjectId();
							if (caster.isScriptValue(0))
							{
								caster.broadcastPacket(new NpcSay(objectId, ChatType.NPC_SHOUT, casterId, "For the eternity of Einhasad!!!"));
								if (LocationUtil.checkIfInRange(2000, caster, player, true))
								{
									player.sendPacket(new NpcSay(objectId, ChatType.WHISPER, casterId, "My power's weakening.. Hurry and turn on the sealing device!!!"));
								}
								
								caster.setScriptValue(1);
							}
							else if (getRandom(100) < 10)
							{
								switch (getRandom(3))
								{
									case 0:
									{
										caster.broadcastPacket(new NpcSay(objectId, ChatType.NPC_SHOUT, casterId, "Dear Shillien's offsprings! You are not capable of confronting us!"));
										if (LocationUtil.checkIfInRange(2000, caster, player, true))
										{
											player.sendPacket(new NpcSay(objectId, ChatType.WHISPER, casterId, "All 4 sealing devices must be turned on!!!"));
										}
										break;
									}
									case 1:
									{
										caster.broadcastPacket(new NpcSay(objectId, ChatType.NPC_SHOUT, casterId, "I'll show you the real power of Einhasad!"));
										if (LocationUtil.checkIfInRange(2000, caster, player, true))
										{
											player.sendPacket(new NpcSay(objectId, ChatType.WHISPER, casterId, "Lilith's attack is getting stronger! Go ahead and turn it on!"));
										}
										break;
									}
									case 2:
									{
										caster.broadcastPacket(new NpcSay(objectId, ChatType.NPC_SHOUT, casterId, "Dear Military Force of Light! Go destroy the offsprings of Shillien!!!"));
										if (LocationUtil.checkIfInRange(2000, caster, player, true))
										{
											player.sendPacket(new NpcSay(objectId, ChatType.WHISPER, casterId, "Dear " + player.getName() + ", give me more strength."));
										}
										break;
									}
								}
							}
						}
					}
					
					startScriptTimer("FIGHT", 1000, player);
					break;
				}
			}
		}
	}
	
	/**
	 * This method opens specific doors based on the provided count.<br>
	 * It checks the {@code count} value to determine which door to open.<br>
	 * The {@code world} instance is used to trigger the door state change.
	 * @param world The {@code Instance} where the doors are located.
	 * @param count The number used to decide which door opens.
	 */
	private void checkDoors(Instance world, int count)
	{
		switch (count)
		{
			case 4:
			{
				world.openCloseDoor(DOOR_1, true);
				break;
			}
			case 10:
			{
				world.openCloseDoor(DOOR_2, true);
				break;
			}
			case 18:
			{
				world.openCloseDoor(DOOR_3, true);
				break;
			}
			case 28:
			{
				world.openCloseDoor(DOOR_4, true);
				break;
			}
			case 40:
			{
				world.openCloseDoor(DOOR_5, true);
				break;
			}
		}
	}
	
	/**
	 * Handles logic when a player enters the instance.<br>
	 * It spawns the Lilith and Anakim groups on the first entrance.<br>
	 * The player is then teleported to the starting location.
	 * @param player The {@code Player} entering the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		if (firstEnter)
		{
			for (Entry<Integer, Location> entry : LILITH_SPAWN.entrySet())
			{
				addSpawn(entry.getKey(), entry.getValue(), false, 0, false, instance.getId());
			}
			
			for (Entry<Integer, Location> entry : ANAKIM_SPAWN.entrySet())
			{
				addSpawn(entry.getKey(), entry.getValue(), false, 0, false, instance.getId());
			}
		}
		
		player.teleToLocation(ENTER, instance);
	}
	
	/**
	 * Makes an {@code Npc} perform a skill cast on a random target.<br>
	 * The method selects one target from the provided list.<br>
	 * It checks if the {@code Npc} has any skills assigned before casting.
	 * @param npc The {@code Npc} that will perform the action.
	 * @param targets A {@code List} of {@code Npc} objects to choose from.
	 */
	private void makeCast(Npc npc, List<Npc> targets)
	{
		npc.setTarget(targets.get(getRandom(targets.size())));
		if (SKILLS.containsKey(npc.getId()))
		{
			npc.doCast(SKILLS.get(npc.getId()).getSkill());
		}
	}
	
	/**
	 * Handles logic when a player enters the aggro range of an {@code Npc}.<br>
	 * This method triggers specific dialogue for certain monster types.<br>
	 * It ensures these messages are only broadcast once by checking script values.
	 * @param npc The {@code Npc} that has been entered.
	 * @param player The {@code Player} who entered the range.
	 * @param isSummon Indicates if the entity was summoned.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		switch (npc.getId())
		{
			case LILIM_BUTCHER:
			case LILIM_GUARD_KNIGHT:
			{
				if (npc.isScriptValue(0))
				{
					npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), "This place once belonged to Lord Shilen."));
					npc.setScriptValue(1);
				}
				break;
			}
			case LILIM_MAGUS:
			case LILIM_GREAT_MAGUS:
			{
				if (npc.isScriptValue(0))
				{
					npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), "Who dares enter this place?"));
					npc.setScriptValue(1);
				}
				break;
			}
			case LILIM_KNIGHT_ERRANT:
			case LILIM_KNIGHT:
			{
				if (npc.isScriptValue(0))
				{
					npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), "Those who are afraid should get away and those who are brave should fight!"));
					npc.setScriptValue(1);
				}
				break;
			}
			case LILIM_SLAYER:
			{
				if (npc.isScriptValue(0))
				{
					npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), "Leave now!"));
					npc.setScriptValue(1);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} attacks a {@code Player}.<br>
	 * Checks if the {@code Npc} is low on health to trigger quest rewards.<br>
	 * Executes random skill casts during the attack.
	 * @param npc The {@code Npc} performing the attack.
	 * @param player The {@code Player} being attacked.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summoned entity.
	 */
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isSummon)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			if (npc.isScriptValue(0) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.1)))
			{
				giveItems(player, SEAL_OF_BINDING, 1);
				player.sendPacket(SystemMessageId.THE_SEALING_DEVICE_GLITTERS_AND_MOVES_ACTIVATION_COMPLETE_NORMALLY);
				npc.setScriptValue(1);
				startScriptTimer("FINISH", 1000, npc, player);
				cancelScriptTimer("FIGHT", npc, player);
			}
			
			if (getRandom(100) < 50)
			{
				npc.doCast(SEAL_ISOLATION.getSkill());
			}
		}
	}
	
	/**
	 * Handles the first interaction between a player and an {@code Npc}.<br>
	 * It returns the filename for the dialogue to be displayed.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who is initiating the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".htm";
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates the kill count in the instance world.<br>
	 * It also triggers specific NPC dialogue based on the monster type.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who killed the entity.
	 * @param isSummon Indicates if the kill was performed by a summoned unit.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			synchronized (world)
			{
				final int count = world.getParameters().getInt("countKill", 0) + 1;
				world.setParameter("countKill", count);
				checkDoors(world, count);
			}
		}
		
		switch (npc.getId())
		{
			case LILIM_MAGUS:
			case LILIM_GREAT_MAGUS:
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), "Lord Shilen... some day... you will accomplish... this mission..."));
				break;
			}
			case LILIM_KNIGHT_ERRANT:
			case LILIM_KNIGHT:
			case LILIM_GUARD_KNIGHT:
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), "Why are you getting in our way?"));
				break;
			}
			case LILIM_SLAYER:
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), "For Shilen!"));
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It sets the {@code mortal} property of the NPC to {@code false}.<br>
	 * This prevents the NPC from dying during the instance.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setUndying(true);
	}
	
	/**
	 * Handles the interaction between a {@code Player} and an {@code Npc}.<br>
	 * This method checks the quest progress of the player to trigger specific events.<br>
	 * It can open doors, play movies, or finish the instance based on the NPC ID.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return A string containing the HTML text to display to the player.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = talker.getQuestState(Q00196_SevenSignsSealOfTheEmperor.class.getSimpleName());
		String htmltext = getNoQuestMsg(talker);
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (npc.getId())
		{
			case PROMISE_OF_MAMMON:
			{
				if (qs.isCond(3) || qs.isCond(4))
				{
					enterInstance(talker, npc, TEMPLATE_ID);
					return "";
				}
				break;
			}
			case LEON:
			{
				if (qs.getCond() >= 3)
				{
					takeItems(talker, SACRED_SWORD_OF_EINHASAD, -1);
					finishInstance(talker, 0);
					htmltext = "32587-01.html";
				}
				break;
			}
			case DISCIPLES_GATEKEEPER:
			{
				if (qs.getCond() >= 3)
				{
					final Instance world = npc.getInstanceWorld();
					if (world != null)
					{
						world.openCloseDoor(DISCIPLES_NECROPOLIS_DOOR, true);
						playMovie(talker, Movie.SSQ_SEALING_EMPEROR_1ST);
						startScriptTimer("FIGHT", 1000, talker);
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the main entry point for the {@code SSQDisciplesNecropolisPast} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new SSQDisciplesNecropolisPast();
	}
}
