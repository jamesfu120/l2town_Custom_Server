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
package instances.RimKamaloka;

import java.util.Calendar;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.custom.PremiumSystemConfig;
import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExPCCafePointInfo;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for the {@code RimKamaloka} instance.<br>
 * It manages specific behaviors, spawns, and interactions within this unique zone.
 * @author Mobius
 */
public class RimKamaloka extends Script
{
	// NPCs.
	private static final int START_NPC = 32484;
	private static final int REWARDER = 32485;
	
	// Reset time for all Kamaloka Default: 6:30AM on server time.
	private static final int RESET_HOUR = 6;
	private static final int RESET_MIN = 30;
	
	private static final int LOCK_TIME = 10;
	
	// Duration of the instance, minutes.
	private static final int DURATION = 20;
	
	// Time after which instance without players will be destroyed Default: 5 minutes.
	private static final int EMPTY_DESTROY_TIME = 5;
	
	// Time to destroy instance (and eject player away) Default: 10 minutes.
	private static final int EXIT_TIME = 10;
	
	// Maximum level difference between players level and Kamaloka level Default: 5
	private static final int MAX_LEVEL_DIFFERENCE = 5;
	private static final int RESPAWN_DELAY = 30;
	private static final int DESPAWN_DELAY = 10000;
	
	// Hardcoded instance ids for Kamaloka.
	// @formatter:off
	private static final int[] INSTANCE_IDS =
	{
		46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56
	};
	
	// Level of the Kamaloka.
	private static final int[] LEVEL =
	{
		25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75
	};
	
	// Teleport points into instances x, y, z.
	private static final Location[] TELEPORTS =
	{
		new Location(10025, -219868, -8021),
		new Location(15617, -219883, -8021),
		new Location(22742, -220079, -7802),
		new Location(8559, -212987, -7802),
		new Location(15867, -212994, -7802),
		new Location(23038, -213052, -8007),
		new Location(9139, -205132, -8007),
		new Location(15943, -205740, -8008),
		new Location(22343, -206237, -7991),
		new Location(41496, -219694, -8759),
		new Location(48137, -219716, -8759)
	};
	
	private static final int[][] KANABIONS =
	{
		{22452, 22453, 22454},
		{22455, 22456, 22457},
		{22458, 22459, 22460},
		{22461, 22462, 22463},
		{22464, 22465, 22466},
		{22467, 22468, 22469},
		{22470, 22471, 22472},
		{22473, 22474, 22475},
		{22476, 22477, 22478},
		{22479, 22480, 22481},
		{22482, 22483, 22484}
	};
	
	private static final int[][][] SPAWNLIST =
	{
		{
			{8971, -219546, -8021},
			{9318, -219644, -8021},
			{9266, -220208, -8021},
			{9497, -220054,-8024}
		},
		{
			{16107, -219574, -8021},
			{16769, -219885, -8021},
			{16363, -220219, -8021},
			{16610, -219523, -8021}
		},
		{
			{23019, -219730, -7803},
			{23351, -220455, -7803},
			{23900, -219864, -7803},
			{23851, -220294, -7803}
		},
		{
			{9514, -212478, -7803},
			{9236, -213348, -7803},
			{8868, -212683, -7803},
			{9719, -213042, -7803}
		},
		{
			{16925, -212811, -7803},
			{16885, -213199, -7802},
			{16487, -213339, -7803},
			{16337, -212529, -7803}
		},
		{
			{23958, -213282, -8009},
			{23292, -212782, -8012},
			{23844, -212781, -8009},
			{23533, -213301, -8009}
		},
		{
			{8828, -205518, -8009},
			{8895, -205989, -8009},
			{9398, -205967, -8009},
			{9393, -205409, -8009}
		},
		{
			{16185, -205472, -8009},
			{16808, -205929, -8009},
			{16324, -206042, -8009},
			{16782, -205454, -8009}
		},
		{
			{23476, -206310, -7991},
			{23230, -205861, -7991},
			{22644, -205888, -7994},
			{23078, -206714, -7991}
		},
		{
			{42981, -219308, -8759},
			{42320, -220160, -8759},
			{42434, -219181, -8759},
			{42101, -219550, -8759},
			{41859, -220236, -8759},
			{42881, -219942, -8759}
		},
		{
			{48770, -219304, -8759},
			{49036, -220190, -8759},
			{49363, -219814, -8759},
			{49393, -219102, -8759},
			{49618, -220490, -8759},
			{48526, -220493, -8759}
		}
	};
	
	public static final int[][] REWARDERS =
	{
		{9261, -219862, -8021},
		{16301, -219806, -8021},
		{23478, -220079, -7799},
		{9290, -212993, -7799},
		{16598, -212997, -7802},
		{23650, -213051, -8007},
		{9136, -205733, -8007},
		{16508, -205737, -8007},
		{23229, -206316, -7991},
		{42638, -219781, -8759},
		{49014, -219737, -8759}
	};
	
	private static final int[][][] REWARDS =
	{
		{ // 20-30
			null, // Grade F
			{13002, 2, 10839, 1}, // Grade D
			{13002, 2, 10838, 1}, // Grade C
			{13002, 2, 10837, 1}, // Grade B
			{13002, 2, 10836, 1}, // Grade A
			{13002, 2, 12824, 1}, // Grade S
		},
		{ // 25-35
			null,
			{13002, 3, 10838, 1},
			{13002, 3, 10837, 1},
			{13002, 3, 10836, 1},
			{13002, 3, 10840, 1},
			{13002, 3, 12825, 1}
		},
		{ // 30-40
			null,
			{13002, 3, 10841, 1},
			{13002, 3, 10842, 1},
			{13002, 3, 10843, 1},
			{13002, 3, 10844, 1},
			{13002, 3, 12826, 1}
		},
		{ // 35-45
			null,
			{13002, 5, 10842, 1},
			{13002, 5, 10843, 1},
			{13002, 5, 10844, 1},
			{13002, 5, 10845, 1},
			{13002, 5, 12827, 1}
		},
		{ // 40-50
			null,
			{13002, 7, 10846, 1},
			{13002, 7, 10847, 1},
			{13002, 7, 10848, 1},
			{13002, 7, 10849, 1},
			{13002, 7, 12828, 1}
		},
		{ // 45-55
			null,
			{13002, 8, 10847, 1},
			{13002, 8, 10848, 1},
			{13002, 8, 10849, 1},
			{13002, 8, 10850, 1},
			{13002, 8, 12829, 1}
		},
		{ // 50-60
			null,
			{13002, 10, 10851, 1},
			{13002, 10, 10852, 1},
			{13002, 10, 10853, 1},
			{13002, 10, 10854, 1},
			{13002, 10, 12830, 1}
		},
		{ // 55-65
			null,
			{13002, 12, 10852, 1},
			{13002, 12, 10853, 1},
			{13002, 12, 10854, 1},
			{13002, 12, 10855, 1},
			{13002, 12, 12831, 1}
		},
		{ // 60-70
			null,
			{13002, 13, 10856, 1},
			{13002, 13, 10857, 1},
			{13002, 13, 10858, 1},
			{13002, 13, 10859, 1},
			{13002, 13, 12832, 1}
		},
		{ // 65-75
			null,
			{13002, 15, 10857, 1},
			{13002, 15, 10858, 1},
			{13002, 15, 10859, 1},
			{13002, 15, 10860, 1},
			{13002, 15, 12833, 1}
		},
		{ // 70-80
			null,
			{13002, 17, 10861, 1},
			{13002, 17, 12834, 1},
			{13002, 17, 10862, 1},
			{13002, 17, 10863, 1},
			{13002, 17, 10864, 1}
		}
	};
	// @formatter:on
	
	/**
	 * Private constructor for the {@code RimKamaloka} class.<br>
	 * This constructor initializes the required NPCs and event IDs.<br>
	 * It sets up starting points, talk IDs, and faction interactions.
	 */
	private RimKamaloka()
	{
		addStartNpc(START_NPC);
		addFirstTalkId(START_NPC, REWARDER);
		addTalkId(START_NPC);
		addTalkId(REWARDER);
		
		for (int[] list : KANABIONS)
		{
			addFactionCallId(list[0]);
			addAttackId(list);
			addKillId(list);
		}
	}
	
	/**
	 * Handles specific events triggered by an {@code Npc} involving a {@code Player}.<br>
	 * This method processes actions like teleporting, rewarding players, and sending HTML messages.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return The HTML message to display or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || (player == null))
		{
			return null;
		}
		
		switch (event)
		{
			case "npc_rim_maker001.htm":
			case "npc_rim_maker001a.htm":
			case "npc_rim_maker001b.htm":
			case "npc_rim_maker001ba.htm":
			case "npc_rim_maker007.htm":
			case "npc_rim_maker010.htm":
			case "npc_rim_maker011.htm":
			{
				return event;
			}
			case "Exit":
			{
				try
				{
					final Instance world = npc.getInstanceWorld();
					if ((world != null) && ArrayUtil.contains(INSTANCE_IDS, world.getTemplateId()) && world.isAllowed(player))
					{
						world.ejectPlayer(player);
					}
				}
				catch (Exception e)
				{
					LOGGER.warning("RimKamaloka: problem with exit: " + e.getMessage());
				}
				break;
			}
			case "Reward":
			{
				try
				{
					final Instance world = npc.getInstanceWorld();
					if ((world != null) && ArrayUtil.contains(INSTANCE_IDS, world.getTemplateId()) && world.isAllowed(player))
					{
						rewardPlayer(world, npc);
					}
				}
				catch (Exception e)
				{
					LOGGER.warning("RimKamaloka: problem with reward: " + e.getMessage());
				}
				
				return "npc_rim_gift_giver003.htm";
			}
			case "challenge":
			{
				final NpcHtmlMessage htmlPacket = new NpcHtmlMessage(npc.getObjectId());
				String htmltext = getHtm(player, "npc_rim_maker002_" + npc.getCastle().getResidenceId() + ".htm");
				if (!PremiumSystemConfig.PC_CAFE_ENABLED)
				{
					htmltext = htmltext.replace("; <font color=\"LEVEL\">1000 PC Cafe points</font> are required", "");
				}
				
				htmlPacket.setHtml(htmltext);
				player.sendPacket(htmlPacket);
				break;
			}
			case "0":
			case "1":
			case "2":
			case "3":
			case "4":
			case "5":
			case "6":
			case "7":
			case "8":
			case "9":
			case "10":
			{
				enterInstance(player, npc, Integer.parseInt(event));
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the lock, finish and despawn timers of a Rim Kamaloka world.
	 * @param event The name of the timer event.
	 * @param params The {@code StatSet} holding the instance world.
	 * @param npc The {@code Npc} bound to the timer.
	 * @param player The {@code Player} bound to the timer.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		final Instance world = params.getObject("world", Instance.class);
		if (event.startsWith("LOCK_TASK_"))
		{
			if (world != null)
			{
				final Calendar reenter = Calendar.getInstance();
				reenter.set(Calendar.MINUTE, RESET_MIN);
				
				// If time is >= RESET_HOUR - roll to the next day.
				if (reenter.get(Calendar.HOUR_OF_DAY) >= RESET_HOUR)
				{
					reenter.roll(Calendar.DATE, true);
				}
				
				reenter.set(Calendar.HOUR_OF_DAY, RESET_HOUR);
				
				final SystemMessage sm = new SystemMessage(SystemMessageId.INSTANT_ZONE_FROM_HERE_S1_S_ENTRY_HAS_BEEN_RESTRICTED_YOU_CAN_CHECK_THE_NEXT_ENTRY_POSSIBLE_TIME_WITH_THE_COMMAND_INSTANCEZONE);
				sm.addString(InstanceManager.getInstance().getInstanceName(world.getTemplateId()));
				
				// Set instance reenter time for all allowed players.
				boolean found = false;
				for (Player member : world.getAllowed())
				{
					if ((member != null) && member.isOnline())
					{
						found = true;
						InstanceManager.getInstance().setReenterPenalty(member.getObjectId(), world.getTemplateId(), reenter.getTimeInMillis());
						member.sendPacket(sm);
					}
				}
				
				if (!found)
				{
					world.setParameter("isFinished", true);
					getSpawnedMobs(world).clear();
					getLastAttack(world).clear();
					cancelScriptTimers("FINISH_TASK_" + world.getId());
					
					cancelScriptTimers("DESPAWN_TASK_" + world.getId());
					
					world.destroy();
				}
			}
		}
		else if (event.startsWith("FINISH_TASK_"))
		{
			if (world != null)
			{
				world.setParameter("isFinished", true);
				cancelScriptTimers("DESPAWN_TASK_" + world.getId());
				
				getSpawnedMobs(world).clear();
				getLastAttack(world).clear();
				
				// Destroy instance after EXIT_TIME.
				final Instance inst = InstanceManager.getInstance().getInstance(world.getId());
				if (inst != null)
				{
					inst.removeNpcs();
					if (inst.getPlayers().isEmpty())
					{
						inst.setDuration(EMPTY_DESTROY_TIME);
					}
					else
					{
						inst.setDuration(EXIT_TIME);
					}
				}
				
				// Calculate reward.
				final StatSet worldParams = world.getParameters();
				final int kanabionsCount = worldParams.getInt("kanabionsCount", 0);
				if (kanabionsCount < 10)
				{
					world.setParameter("grade", 0);
				}
				else
				{
					world.setParameter("grade", Math.min(((worldParams.getInt("dopplersCount", 0) + (2 * worldParams.getInt("voidersCount", 0))) / kanabionsCount) + 1, 5));
				}
				
				final int index = worldParams.getInt("index", 0);
				
				// Spawn rewarder NPC.
				addSpawn(REWARDER, REWARDERS[index][0], REWARDERS[index][1], REWARDERS[index][2], 0, false, 0, false, world.getId());
			}
		}
		else if (event.startsWith("DESPAWN_TASK_"))
		{
			if ((world != null) && !world.getParameters().getBoolean("isFinished", false) && !getLastAttack(world).isEmpty() && !getSpawnedMobs(world).isEmpty())
			{
				final long time = System.currentTimeMillis();
				final Map<Integer, Long> lastAttack = getLastAttack(world);
				for (Monster mob : getSpawnedMobs(world))
				{
					if ((mob == null) || mob.isDead() || mob.isInvisible())
					{
						continue;
					}
					
					if (lastAttack.containsKey(mob.getObjectId()) && ((time - lastAttack.get(mob.getObjectId())) > DESPAWN_DELAY))
					{
						mob.deleteMe();
						synchronized (lastAttack)
						{
							lastAttack.remove(mob.getObjectId());
						}
					}
				}
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} calls another faction.<br>
	 * This method is triggered during interactions between different groups.
	 * @param npc The {@code Npc} receiving the call.
	 * @param caller The {@code Npc} initiating the call.
	 * @param attacker The {@code Player} who attacked, if applicable.
	 * @param isPet Whether the action was performed by a pet.
	 */
	@Override
	public void onFactionCall(Npc npc, Npc caller, Player attacker, boolean isPet)
	{
		// if ((npc == null) || (caller == null))
		// {
		// return;
		// }
		
		// if (npc.getId() == caller.getId())
		// {
		// return;
		// }
		
		// super.onFactionCall(npc, caller, attacker, isPet);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It returns the appropriate HTML file based on the NPC type and world status.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file, or {@code null} if no interaction occurs.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (npc == null)
		{
			return null;
		}
		
		final int npcId = npc.getId();
		if (npcId == START_NPC)
		{
			return npc.getCastle().getName() + ".htm";
		}
		else if (npcId == REWARDER)
		{
			final Instance world = npc.getInstanceWorld();
			if ((world != null) && ArrayUtil.contains(INSTANCE_IDS, world.getTemplateId()))
			{
				if (!world.getParameters().getBoolean("isFinished", false))
				{
					return "";
				}
				
				switch (world.getParameters().getInt("grade", 0))
				{
					case 0:
					{
						return "GradeF.htm";
					}
					case 1:
					{
						return "GradeD.htm";
					}
					case 2:
					{
						return "GradeC.htm";
					}
					case 3:
					{
						return "GradeB.htm";
					}
					case 4:
					{
						return "GradeA.htm";
					}
					case 5:
					{
						return "GradeS.htm";
					}
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Determines the HTML file to display when a player talks to an {@code Npc} for the first time.<br>
	 * It checks the unique ID of the {@code Npc} to return specific dialogue files.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		switch (npcId)
		{
			case START_NPC:
			{
				return "npc_rim_maker001.htm";
			}
			case REWARDER:
			{
				return "npc_rim_gift_giver001.htm";
			}
			default:
			{
				return npcId + ".htm";
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method updates the last attack time and handles special spawning conditions.<br>
	 * It checks if the damage dealt is significant enough to trigger new mob spawns.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt in the current hit.
	 * @param isPet Whether the attack was performed by a pet.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isPet)
	{
		if ((npc == null) || (attacker == null))
		{
			return;
		}
		
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && ArrayUtil.contains(INSTANCE_IDS, world.getTemplateId()))
		{
			final Map<Integer, Long> lastAttack = getLastAttack(world);
			synchronized (lastAttack)
			{
				lastAttack.put(npc.getObjectId(), System.currentTimeMillis());
			}
			
			final int maxHp = npc.getMaxHp();
			if (npc.getCurrentHp() == maxHp)
			{
				if (((damage * 100) / maxHp) > 40)
				{
					final StatSet params = world.getParameters();
					final int npcId = npc.getId();
					final int chance = Rnd.get(100);
					int nextId = 0;
					
					if (npcId == params.getInt("KANABION", 0))
					{
						if (chance < 5)
						{
							nextId = params.getInt("DOPPLER", 0);
						}
					}
					else if (npcId == params.getInt("DOPPLER", 0))
					{
						if (chance < 5)
						{
							nextId = params.getInt("DOPPLER", 0);
						}
						else if (chance < 10)
						{
							nextId = params.getInt("VOIDER", 0);
						}
					}
					else if (npcId == params.getInt("VOIDER", 0))
					{
						if (chance < 5)
						{
							nextId = params.getInt("VOIDER", 0);
						}
					}
					
					if (nextId > 0)
					{
						spawnNextMob(world, npc, nextId, attacker);
					}
				}
			}
		}
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates kill counts and determines if a new mob should spawn.<br>
	 * It checks specific conditions for bosses like Kanabion, Doppler, and Voider.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isPet Whether the kill was performed by a pet.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isPet)
	{
		if ((npc == null) || (player == null))
		{
			return;
		}
		
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && ArrayUtil.contains(INSTANCE_IDS, world.getTemplateId()))
		{
			final Map<Integer, Long> lastAttack = getLastAttack(world);
			synchronized (lastAttack)
			{
				lastAttack.remove(npc.getObjectId());
			}
			
			final StatSet params = world.getParameters();
			final int npcId = npc.getId();
			final int chance = Rnd.get(100);
			int nextId = 0;
			
			if (npcId == params.getInt("KANABION", 0))
			{
				world.setParameter("kanabionsCount", params.getInt("kanabionsCount", 0) + 1);
				if (((Attackable) npc).isOverhit())
				{
					if (chance < 30)
					{
						nextId = params.getInt("DOPPLER", 0);
					}
					else if (chance < 40)
					{
						nextId = params.getInt("VOIDER", 0);
					}
				}
				else if (chance < 15)
				{
					nextId = params.getInt("DOPPLER", 0);
				}
			}
			else if (npcId == params.getInt("DOPPLER", 0))
			{
				world.setParameter("dopplersCount", params.getInt("dopplersCount", 0) + 1);
				if (((Attackable) npc).isOverhit())
				{
					if (chance < 30)
					{
						nextId = params.getInt("DOPPLER", 0);
					}
					else if (chance < 60)
					{
						nextId = params.getInt("VOIDER", 0);
					}
				}
				else
				{
					if (chance < 10)
					{
						nextId = params.getInt("DOPPLER", 0);
					}
					else if (chance < 20)
					{
						nextId = params.getInt("VOIDER", 0);
					}
				}
			}
			else if (npcId == params.getInt("VOIDER", 0))
			{
				world.setParameter("voidersCount", params.getInt("voidersCount", 0) + 1);
				if (((Attackable) npc).isOverhit())
				{
					if (chance < 50)
					{
						nextId = params.getInt("VOIDER", 0);
					}
				}
				else if (chance < 20)
				{
					nextId = params.getInt("VOIDER", 0);
				}
			}
			
			if (nextId > 0)
			{
				spawnNextMob(world, npc, nextId, player);
			}
		}
	}
	
	/**
	 * Validates if a {@code Player} meets the requirements to enter an instance.<br>
	 * This method checks for party restrictions, level differences, and re-entry cooldowns.<br>
	 * It also handles {@code PremiumSystemConfig} point deductions if enabled.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @param npc The {@code Npc} interacting with the player.
	 * @param index The specific instance index being requested.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	private boolean checkConditions(Player player, Npc npc, int index)
	{
		final Party party = player.getParty();
		if (party != null)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_ENTER_DUE_TO_THE_PARTY_HAVING_EXCEEDED_THE_LIMIT);
			return false;
		}
		
		// Get level of the instance.
		final int level = LEVEL[index];
		
		// and client name
		final String instanceName = InstanceManager.getInstance().getInstanceName(INSTANCE_IDS[index]);
		
		// Player level must be in range.
		if (Math.abs(player.getLevel() - level) > MAX_LEVEL_DIFFERENCE)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
			sm.addPcName(player);
			player.sendPacket(sm);
			
			final NpcHtmlMessage htmlPacket = new NpcHtmlMessage(npc.getObjectId());
			htmlPacket.setHtml(getHtm(player, "npc_rim_maker004.htm"));
			player.sendPacket(htmlPacket);
			return false;
		}
		
		// Get instances reenter times for player.
		final Map<Integer, Long> instanceTimes = InstanceManager.getInstance().getAllInstanceTimes(player);
		if (instanceTimes != null)
		{
			for (int id : instanceTimes.keySet())
			{
				// Find instance with same name (Kamaloka or labyrinth).
				if (!instanceName.equals(InstanceManager.getInstance().getInstanceName(id)))
				{
					continue;
				}
				
				// If found instance still can't be reentered - exit.
				if (System.currentTimeMillis() < instanceTimes.get(id))
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.C1_MAY_NOT_RE_ENTER_YET);
					sm.addPcName(player);
					player.sendPacket(sm);
					return false;
				}
			}
		}
		
		if (PremiumSystemConfig.PC_CAFE_ENABLED)
		{
			final int points = player.getPcCafePoints();
			if (points < 1000)
			{
				final NpcHtmlMessage htmlPacket = new NpcHtmlMessage(npc.getObjectId());
				htmlPacket.setHtml(getHtm(player, "npc_rim_maker003.htm"));
				player.sendPacket(htmlPacket);
				return false;
			}
			
			player.setPcCafePoints(points - 1000);
			player.sendPacket(new ExPCCafePointInfo(player.getPcCafePoints(), -1000, 0));
		}
		
		return true;
	}
	
	/**
	 * Handles the logic for a player entering a new instance or re-entering an existing one.<br>
	 * It validates level requirements and checks if the player is already in another zone.<br>
	 * If conditions are met, it creates a new {@code Instance} and teleports the player.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @param npc The {@code Npc} that triggered the entry.
	 * @param index The specific instance index used to determine the template and teleport location.
	 */
	protected synchronized void enterInstance(Player player, Npc npc, int index)
	{
		int templateId;
		try
		{
			templateId = INSTANCE_IDS[index];
		}
		catch (ArrayIndexOutOfBoundsException e)
		{
			return;
		}
		
		// Check for existing instances for this player.
		final Instance tmpWorld = InstanceManager.getInstance().getPlayerInstance(player, false);
		if (tmpWorld != null) // Player already in the instance.
		{
			// But not in kamaloka.
			if (tmpWorld.getTemplateId() != templateId)
			{
				player.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON);
				return;
			}
			
			// Check for level difference again on reenter.
			if (Math.abs(player.getLevel() - LEVEL[tmpWorld.getParameters().getInt("index", 0)]) > MAX_LEVEL_DIFFERENCE)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(player);
				player.sendPacket(sm);
				return;
			}
			
			// Check what instance still exist.
			final int worldInstanceId = tmpWorld.getId();
			Instance inst = InstanceManager.getInstance().getInstance(worldInstanceId);
			if (inst != null)
			{
				teleportPlayer(player, TELEPORTS[index], worldInstanceId);
			}
		}
		else // Creating new kamaloka instance.
		{
			if (!checkConditions(player, npc, index))
			{
				return;
			}
			
			// Creating new instance world, using our instanceId and templateId.
			final Instance world = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(templateId), player);
			
			// Set index for easy access to the arrays.
			world.setParameter("index", index);
			world.setParameter("spawnedMobs", ConcurrentHashMap.<Monster> newKeySet());
			world.setParameter("lastAttack", new ConcurrentHashMap<>());
			
			// Spawn NPCs.
			spawnKama(world);
			final int worldId = world.getId();
			final StatSet params = new StatSet();
			params.set("world", world);
			startScriptTimer("FINISH_TASK_" + worldId, params, DURATION * 60000, null, player);
			startScriptTimer("DESPAWN_TASK_" + worldId, params, 1000, 1000, null, player);
			startScriptTimer("LOCK_TASK_" + worldId, params, LOCK_TIME * 60000, null, player);
			
			world.addAllowed(player);
			
			teleportPlayer(player, TELEPORTS[index], world.getId());
		}
	}
	
	/**
	 * This method handles the spawning of monsters in the instance.<br>
	 * It initializes specific monster data based on the current world index.<br>
	 * It iterates through a spawn list to create and start new {@code Spawn} objects.
	 * @param world The {@code Instance} object containing the instance data.
	 */
	private static void spawnKama(Instance world)
	{
		int[][] spawnlist;
		final int index = world.getParameters().getInt("index", 0);
		world.setParameter("KANABION", KANABIONS[index][0]);
		world.setParameter("DOPPLER", KANABIONS[index][1]);
		world.setParameter("VOIDER", KANABIONS[index][2]);
		
		try
		{
			final NpcTemplate mob1 = NpcData.getInstance().getTemplate(KANABIONS[index][0]);
			spawnlist = SPAWNLIST[index];
			
			Spawn spawn;
			for (int[] loc : spawnlist)
			{
				spawn = new Spawn(mob1);
				spawn.setInstanceId(world.getId());
				spawn.setXYZ(loc[0], loc[1], loc[2]);
				spawn.setHeading(-1);
				spawn.setRespawnDelay(RESPAWN_DELAY);
				spawn.setAmount(1);
				spawn.startRespawn();
				spawn.doSpawn();
			}
		}
		catch (Exception e)
		{
			LOGGER.warning("RimKamaloka: problem with spawnKama: " + e.getMessage());
		}
	}
	
	/**
	 * Spawns the next monster in the instance sequence.<br>
	 * It checks if a decayed monster with the correct {@code npcId} already exists to reuse it.<br>
	 * If no such monster is found, it creates a new {@code Monster} from the template.<br>
	 * The new monster is positioned near the {@code oldNpc} and set to attack the {@code player}.
	 * @param world The current instance world context.
	 * @param oldNpc The previous NPC used to determine spawn location and heading.
	 * @param npcId The unique identifier for the monster template to spawn.
	 * @param player The player who triggered the spawn or is being targeted.
	 */
	private static void spawnNextMob(Instance world, Npc oldNpc, int npcId, Player player)
	{
		if (world.getParameters().getBoolean("isFinished", false))
		{
			return;
		}
		
		Monster monster = null;
		final Set<Monster> spawnedMobs = getSpawnedMobs(world);
		if (!spawnedMobs.isEmpty())
		{
			for (Monster mob : spawnedMobs)
			{
				if ((mob == null) || !mob.isDecayed() || (mob.getId() != npcId))
				{
					continue;
				}
				
				mob.setDecayed(false);
				mob.setDead(false);
				mob.overhitEnabled(false);
				mob.refreshId();
				monster = mob;
				break;
			}
		}
		
		if (monster == null)
		{
			final NpcTemplate template = NpcData.getInstance().getTemplate(npcId);
			monster = new Monster(template);
			spawnedMobs.add(monster);
		}
		
		final Map<Integer, Long> lastAttack = getLastAttack(world);
		synchronized (lastAttack)
		{
			lastAttack.put(monster.getObjectId(), System.currentTimeMillis());
		}
		
		monster.setCurrentHpMp(monster.getMaxHp(), monster.getMaxMp());
		monster.setHeading(oldNpc.getHeading());
		monster.setInstanceById(oldNpc.getInstanceId());
		monster.spawnMe(oldNpc.getX(), oldNpc.getY(), oldNpc.getZ() + 20);
		monster.setRunning();
		monster.addDamageHate(player, 0, 9999);
		monster.getAI().setIntentionAttack(player);
	}
	
	/**
	 * Grants rewards to all eligible players in the instance.<br>
	 * This method checks if the world is finished and not already rewarded.<br>
	 * It distributes items based on the current grade of the {@code Instance}.
	 * @param world The {@code Instance} instance where rewards are distributed.
	 * @param npc The {@code Npc} associated with the reward distribution.
	 */
	private synchronized void rewardPlayer(Instance world, Npc npc)
	{
		final StatSet params = world.getParameters();
		if (!params.getBoolean("isFinished", false) || params.getBoolean("isRewarded", false))
		{
			return;
		}
		
		world.setParameter("isRewarded", true);
		
		final int[][] allRewards = REWARDS[params.getInt("index", 0)];
		final int grade = Math.min(params.getInt("grade", 0), allRewards.length);
		world.setParameter("grade", grade);
		final int[] reward = allRewards[grade];
		if (reward == null)
		{
			return;
		}
		
		for (Player player : world.getAllowed())
		{
			if ((player != null) && player.isOnline())
			{
				player.sendMessage("Grade:" + grade);
				for (int i = 0; i < reward.length; i += 2)
				{
					player.addItem(ItemProcessType.REWARD, reward[i], reward[i + 1], npc, true);
				}
			}
		}
	}
	
	/**
	 * Retrieves the spawned mob set stored in the world parameters.
	 * @param world The {@code Instance} holding the parameter.
	 * @return The set of spawned monsters.
	 */
	@SuppressWarnings("unchecked")
	private static Set<Monster> getSpawnedMobs(Instance world)
	{
		return world.getParameters().getObject("spawnedMobs", Set.class);
	}
	
	/**
	 * Retrieves the last attack time map stored in the world parameters.
	 * @param world The {@code Instance} holding the parameter.
	 * @return The map of npc object ids to last attack times.
	 */
	@SuppressWarnings("unchecked")
	private static Map<Integer, Long> getLastAttack(Instance world)
	{
		return world.getParameters().getObject("lastAttack", Map.class);
	}
	
	/**
	 * This is the entry point for the {@code RimKamaloka} instance.<br>
	 * It initializes a new instance of the class to start the logic.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new RimKamaloka();
	}
}
