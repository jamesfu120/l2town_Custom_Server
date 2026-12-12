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
package instances.KartiasLabyrinth;

import java.util.List;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.taskmanagers.WalkingTaskManager;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Defines the logic and behavior for the {@code KartiasLabyrinth} instance zone.<br>
 * This class handles the specific scripts required for this dungeon area.
 * @author flanagak, Notorion
 */
public class KartiasLabyrinth extends InstanceScript
{
	// NPCs
	private static final int KARTIA_RESEARCHER = 33647;
	private static final int BOZ_ENERGY = 18830;
	private static final int[] ADOLPH =
	{
		33608,
		33619,
		33630,
	};
	private static final int[] BARTON =
	{
		33610,
		33621,
		33632,
	};
	private static final int[] ELISE =
	{
		33616,
		33627,
		33638,
	};
	private static final int[] ELIYAH =
	{
		33614,
		33625,
		33636,
	};
	private static final int[] HAYUK =
	{
		33612,
		33623,
		33634,
	};
	private static final int[] COMBAT_HELPERS =
	{
		33609, // Adolph (Kartia 85)
		33620, // Adolph (Kartia 90)
		33631, // Adolph (Kartia 95)
		33611, // Barton (Kartia 85)
		33622, // Barton (Kartia 90)
		33633, // Barton (Kartia 95)
		33613, // Hayuk (Kartia 85)
		33624, // Hayuk (Kartia 90)
		33635, // Hayuk (Kartia 95)
		33615, // Eliyah (Kartia 85)
		33626, // Eliyah (Kartia 90)
		33637, // Eliyah (Kartia 95)
		33617, // Elise (Kartia 85)
		33628, // Elise (Kartia 90)
		33639, // Elise (Kartia 95)
		33618, // Eliyah's Guardian Spirit (Kartia 85)
		33629, // Eliyah's Guardian Spirit (Kartia 90)
		33640, // Eliyah's Guardian Spirit (Kartia 95)
	};
	private static final int[] MONSTERS =
	{
		19220,
		19221,
		19222, // Solo 85
		19223,
		19224,
		19225, // Solo 90
		19226,
		19227,
		19228, // Solo 95
		19229,
		19230,
		19231, // Group 85
		19232,
		19233,
		19234, // Group 90
		19235,
		19236,
		19237, // Group 95
	};
	private static final int[] BOSSES =
	{
		19253, // Zellaka (Solo 85)
		25882, // Zellaka (Group 85)
		19254, // Pelline (Solo 90)
		25883, // Pelline (Group 90)
		19255, // Kalios (Solo 95)
		25884, // Kalios (Group 95)
	};
	private static final int[] MINI_BOSSES =
	{
		19222, // Kartia Dimensional Watchman (solo 85)
		19225, // Kartia Dimensional Watchman (solo 90)
		19228, // Kartia Dimensional Watchman (solo 95)
		19231, // Kartia Dimensional Watchman (group 85)
		19234, // Kartia Dimensional Watchman (group 90)
		19237, // Kartia Dimensional Watchman (group 95)
	};
	private static final int[] MIRRORS =
	{
		33798, // Life Plunderer (85)
		33799, // Life Plunderer (90)
		33800, // Life Plunderer (95)
	};
	private static final int[] PRISONERS =
	{
		33641, // Kartia Prisoner (85)
		33643, // Kartia Prisoner (90)
		33645, // Kartia Prisoner (95)
	};
	
	// Skills
	private static final SkillHolder MIRROR_SKILL_1 = new SkillHolder(15401, 1);
	private static final SkillHolder MIRROR_SKILL_2 = new SkillHolder(14065, 1);
	private static final SkillHolder BOSS_STONE = new SkillHolder(15155, 1);
	private static final SkillHolder DIMENSIONAL_POISON = new SkillHolder(15010, 1);
	private static final SkillHolder PRISONER_HOLD = new SkillHolder(14988, 1);
	private static final SkillHolder PRISONER_CLEANSE = new SkillHolder(14992, 1);
	
	// Zones
	private static final int KARTIA_85_DETECT_1 = 12020;
	private static final int KARTIA_85_TELEPORT_1 = 12022;
	private static final int KARTIA_90_DETECT_1 = 12025;
	private static final int KARTIA_90_TELEPORT_1 = 12027;
	private static final int KARTIA_95_DETECT_1 = 12030;
	private static final int KARTIA_95_TELEPORT_1 = 12032;
	
	// Misc
	private static final int TEMPLATE_ID_SOLO_85 = 205;
	private static final int TEMPLATE_ID_SOLO_90 = 206;
	private static final int TEMPLATE_ID_SOLO_95 = 207;
	private static final int TEMPLATE_ID_GROUP_85 = 208;
	private static final int TEMPLATE_ID_GROUP_90 = 209;
	private static final int TEMPLATE_ID_GROUP_95 = 210;
	private static final long WAVE_DEALY = 30000;
	private static final long WAVE_MONITOR_DELAY = 3000;
	
	// Solo instance XP reward values
	private static final int SOLO_BASE_EXP_85 = 480000000;
	private static final int SOLO_RAND_EXP_85 = 8055934;
	private static final int SOLO_BASE_EXP_90 = 670000000;
	private static final int SOLO_RAND_EXP_90 = 6173918;
	private static final int SOLO_BASE_EXP_95 = 970000000;
	private static final int SOLO_RAND_EXP_95 = 6305195;
	
	// Solo instance SP reward values
	private static final int SOLO_BASE_SP_85 = 3800000;
	private static final int SOLO_RAND_SP_85 = 73460;
	private static final int SOLO_BASE_SP_90 = 5600000;
	private static final int SOLO_RAND_SP_90 = 82134;
	private static final int SOLO_BASE_SP_95 = 8500000;
	private static final int SOLO_RAND_SP_95 = 39112;
	
	/**
	 * Initializes the {@code KartiasLabyrinth} instance script.<br>
	 * This constructor sets up all required NPCs and event listeners.<br>
	 * It registers starting conditions and monster behaviors for the zone.
	 */
	public KartiasLabyrinth()
	{
		super(TEMPLATE_ID_SOLO_85, TEMPLATE_ID_SOLO_90, TEMPLATE_ID_SOLO_95, TEMPLATE_ID_GROUP_85, TEMPLATE_ID_GROUP_90, TEMPLATE_ID_GROUP_95);
		addStartNpc(KARTIA_RESEARCHER);
		addFirstTalkId(KARTIA_RESEARCHER);
		addFirstTalkId(ADOLPH);
		addFirstTalkId(BARTON);
		addFirstTalkId(ELISE);
		addFirstTalkId(ELIYAH);
		addFirstTalkId(HAYUK);
		addTalkId(ADOLPH);
		addTalkId(KARTIA_RESEARCHER);
		addSpawnId(BOZ_ENERGY);
		addSpawnId(BOSSES);
		addAttackId(MINI_BOSSES);
		addAttackId(MIRRORS);
		addMoveFinishedId(MINI_BOSSES);
		addMoveFinishedId(PRISONERS);
		addRouteFinishedId(MONSTERS);
		addCreatureSeeId(MONSTERS);
		addEnterZoneId(KARTIA_85_DETECT_1, KARTIA_85_TELEPORT_1);
		addEnterZoneId(KARTIA_90_DETECT_1, KARTIA_90_TELEPORT_1);
		addEnterZoneId(KARTIA_95_DETECT_1, KARTIA_95_TELEPORT_1);
		addInstanceCreatedId(TEMPLATE_ID_SOLO_85, TEMPLATE_ID_SOLO_90, TEMPLATE_ID_SOLO_95, TEMPLATE_ID_GROUP_85, TEMPLATE_ID_GROUP_90, TEMPLATE_ID_GROUP_95);
		addInstanceDestroyId(TEMPLATE_ID_SOLO_85, TEMPLATE_ID_SOLO_90, TEMPLATE_ID_SOLO_95, TEMPLATE_ID_GROUP_85, TEMPLATE_ID_GROUP_90, TEMPLATE_ID_GROUP_95);
		setCreatureKillId(this::onCreatureKill, MONSTERS);
		setCreatureKillId(this::onCreatureKill, MIRRORS);
		setCreatureKillId(this::onBossKill, BOSSES);
	}
	
	/**
	 * Handles specific events triggered within the Kartias Labyrinth instance.<br>
	 * This method processes interactions like opening doors or entering new instances.<br>
	 * It returns a string for dialogue or {@code null} if an action is performed.
	 * @param event The unique identifier of the event to process.
	 * @param npc The {@code Npc} entity that triggered the event.
	 * @param player The {@code Player} entity interacting with the NPC.
	 * @return A string representing the response or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "33647-1.htm":
			case "33647-2.htm":
			case "33647-3.htm":
			case "33647-4.htm":
			{
				return event;
			}
			case "request_zellaka_solo":
			{
				enterInstance(player, npc, TEMPLATE_ID_SOLO_85);
				return null;
			}
			case "request_pelline_solo":
			{
				enterInstance(player, npc, TEMPLATE_ID_SOLO_90);
				return null;
			}
			case "request_kalios_solo":
			{
				enterInstance(player, npc, TEMPLATE_ID_SOLO_95);
				return null;
			}
			case "request_zellaka_party":
			{
				enterInstance(player, npc, TEMPLATE_ID_GROUP_85);
				return null;
			}
			case "request_pelline_party":
			{
				enterInstance(player, npc, TEMPLATE_ID_GROUP_90);
				return null;
			}
			case "request_kalios_party":
			{
				enterInstance(player, npc, TEMPLATE_ID_GROUP_95);
				return null;
			}
			default:
			{
				final Instance instance = npc.getInstanceWorld();
				if (instance != null)
				{
					switch (event)
					{
						case "adolph-01.html":
						case "adolph-03.html":
						{
							return event;
						}
						case "sendBarton":
						case "sendHayuk":
						case "sendEliyah":
						case "sendElise":
						{
							if (npc.isScriptValue(0))
							{
								npc.setScriptValue(1);
								final int firstDoorId = instance.getTemplateParameters().getInt("firstDoorId");
								instance.openCloseDoor(firstDoorId, true);
								instance.spawnGroup("HELPERS").stream().filter(n -> n.getId() == instance.getTemplateParameters().getInt(event.replace("send", "helper"))).forEach(Npc::deleteMe);
								startScriptTimer("TELEPORT_PLAYER", 3000, npc, player);
								return "adolph-04.html";
							}
							
							return "adolph-02.html";
						}
					}
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific logic triggered by timed events within the instance.<br>
	 * This method processes various actions like teleporting players, moving NPCs, and managing room transitions.
	 * @param event The unique identifier for the timer event to be executed.
	 * @param params The timer parameters, holding the instance for the timers of the whole instance.
	 * @param npc The {@code Npc} associated with the event, if applicable.
	 * @param player The {@code Player} associated with the event, if applicable.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		// Timers of the whole instance carry it in their params, their names end with the instance id.
		if (event.startsWith("CALL_PROGRESS") || event.startsWith("NEXT_WAVE_DELAY"))
		{
			manageProgressInInstance(params.getObject("instance", Instance.class));
			return;
		}
		
		if (event.startsWith("MONITOR_WAVE"))
		{
			manageWaves(params.getObject("instance", Instance.class));
			return;
		}
		
		if (event.startsWith("APPLY_POISON"))
		{
			applyPoison(params.getObject("instance", Instance.class));
			return;
		}
		
		if (event.startsWith("START_3RD_ROOM"))
		{
			startThirdRoom(params.getObject("instance", Instance.class));
			return;
		}
		
		if (event.startsWith("PRISONERS_ESCAPE"))
		{
			final Instance world = params.getObject("instance", Instance.class);
			final StatSet param = world.getParameters();
			for (Npc prisoner : world.getAliveNpcs(PRISONERS))
			{
				param.set("SURVIVOR_COUNT", param.getInt("SURVIVOR_COUNT", 0) + 1);
				prisoner.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.I_AM_SAFE_THANKS_TO_YOU_I_WILL_BEGIN_SUPPORTING_AS_SOON_AS_PREPARATIONS_ARE_COMPLETE);
				prisoner.setTargetable(false);
				PRISONER_CLEANSE.getSkill().applyEffects(prisoner, prisoner);
				final Location loc = world.getTemplateParameters().getLocation("prisonerEscapeLoc");
				addMoveToDesire(prisoner, loc, 23);
			}
			return;
		}
		
		if (event.startsWith("CLOSE_SECOND_DOORS"))
		{
			final Instance world = params.getObject("instance", Instance.class);
			final int secondDoorId = world.getTemplateParameters().getInt("secondDoorId");
			world.openCloseDoor(secondDoorId, false);
			world.getParameters().set("TELEPORT_2_ENABLED", true);
			return;
		}
		
		final Instance instance = (npc != null) ? npc.getInstanceWorld() : player.getInstanceWorld();
		if (instance != null)
		{
			switch (event)
			{
				case "TELEPORT_PLAYER":
				{
					final int firstDoorId = instance.getTemplateParameters().getInt("firstDoorId");
					instance.openCloseDoor(firstDoorId, false);
					instance.setStatus(1); // Used for notify helper's AI
					player.teleToLocation(instance.getTemplateParameters().getLocation("playerLoc"));
					manageProgressInInstance(instance);
					break;
				}
				case "TELEPORT_HELPERS_ROOM_2":
				{
					if (npc != null)
					{
						npc.setImmobilized(false);
						npc.disableCoreAI(false);
						npc.teleToLocation(instance.getTemplateParameters().getLocation("teleportZone2_loc"));
						npc.getAI().setIntentionActive();
					}
					break;
				}
				case "MOVE_TO_MIDDLE":
				{
					if (npc != null)
					{
						final int room = npc.getInstanceWorld().getParameters().getInt("ROOM", 1);
						if (room < 2)
						{
							// Move mobs in Room 1 to the middle at top of the steps. Add timer to start moving towards prisoners.
							final Location loc = instance.getTemplateParameters().getLocation("middlePointRoom1");
							final Location moveTo = new Location(loc.getX() + getRandom(-100, 100), loc.getY() + getRandom(-100, 100), loc.getZ());
							npc.setRunning();
							addMoveToDesire(npc, moveTo, 6);
							startScriptTimer("START_MOVE", 12000, npc);
						}
						else if (room == 3)
						{
							// Move mobs in Room 3 towards center of room.
							final Location loc = instance.getTemplateParameters().getLocation("middlePointRoom3");
							final Location moveTo = new Location(loc.getX() + getRandom(-200, 200), loc.getY() + getRandom(-200, 200), loc.getZ());
							npc.setRunning();
							addMoveToDesire(npc, moveTo, 23);
						}
					}
					break;
				}
				case "START_MOVE":
				{
					if (npc != null)
					{
						final String selectedRoute = (getRandomBoolean() ? "route1_" : "route2_") + Integer.toString(getRandom(1, 3));
						WalkingTaskManager.getInstance().startMoving(npc, instance.getTemplateParameters().getString(selectedRoute));
					}
					break;
				}
				case "MIRROR_DESPAWN":
				{
					showOnScreenMsg(instance, NpcStringId.THE_LIFE_PLUNDERER_HAS_DISAPPEARED, ExShowScreenMessage.TOP_CENTER, 5000, true);
					instance.getParameters().set("MIRROR_DEAD", true);
					manageProgressInInstance(instance);
					break;
				}
				case "SUICIDE":
				{
					if (npc != null)
					{
						npc.doDie(null);
					}
					break;
				}
				case "WATCHMAN_DISAPPEAR":
				{
					if (npc != null)
					{
						npc.deleteMe();
					}
					break;
				}
				case "WATCHMAN_LEASH_2":
				{
					enforceWatchmanLeash(npc, instance.getTemplateParameters().getLocation("bossEscapeLoc1"), 2);
					break;
				}
				case "WATCHMAN_LEASH_3":
				{
					enforceWatchmanLeash(npc, instance.getTemplateParameters().getLocation("bossEscapeLoc2"), 3);
					break;
				}
			}
		}
	}
	
	/**
	 * Poisons every living player while the watchman wave is up.<br>
	 * It repeats every two seconds until the watchman dies.
	 * @param instance The {@code Instance} being managed.
	 */
	private void applyPoison(Instance instance)
	{
		if (!instance.getParameters().getBoolean("CONTINUE_AFTER_KILL", false))
		{
			return;
		}
		
		for (Player member : instance.getPlayers())
		{
			if (!member.isDead())
			{
				DIMENSIONAL_POISON.getSkill().applyEffects(member, member);
			}
		}
		
		startScriptTimer("APPLY_POISON" + instance.getId(), createTimerParams(instance), 2000, null, instance.getFirstPlayer());
	}
	
	/**
	 * This method is called when a new instance is created.<br>
	 * It spawns the prisoner group and applies initial skills.<br>
	 * It also sets up timers for progress if it is not a solo run.
	 * @param instance The {@code Instance} object that was just created.
	 * @param player The {@code Player} who entered the instance.
	 */
	@Override
	public void onInstanceCreated(Instance instance, Player player)
	{
		instance.spawnGroup("PRISONERS").forEach(npc ->
		{
			final SkillHolder poison = npc.getParameters().getSkillHolder("poison_skill");
			poison.getSkill().applyEffects(npc, npc);
			PRISONER_HOLD.getSkill().applyEffects(npc, npc);
		});
		
		if (!isSoloKartia(instance))
		{
			startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 2500, null, instance.getFirstPlayer());
		}
	}
	
	/**
	 * Stops the timers of this instance when it is destroyed.
	 * @param instance The {@code Instance} being destroyed.
	 */
	@Override
	public void onInstanceDestroy(Instance instance)
	{
		// Timers without an npc or player are shared by every Kartia instance, so their names carry the instance id.
		cancelWaveTimers(instance);
		cancelScriptTimers("APPLY_POISON" + instance.getId());
		cancelScriptTimers("START_3RD_ROOM" + instance.getId());
	}
	
	/**
	 * Handles logic when a creature is killed in the instance.<br>
	 * This method checks if specific mini-bosses were defeated to open doors.<br>
	 * It also manages progress timers based on the remaining alive NPCs.
	 * @param event The {@code OnCreatureDeath} event containing the target creature.
	 */
	public void onCreatureKill(OnCreatureDeath event)
	{
		final Npc npc = event.getTarget().asNpc();
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			final StatSet param = instance.getParameters();
			if (param.getBoolean("BOSS_KILL_OPEN_DOOR", false) && ArrayUtil.contains(MINI_BOSSES, npc.getId()))
			{
				instance.setParameter("BOSS_KILL_OPEN_DOOR", false);
				instance.openCloseDoor(instance.getTemplateParameters().getInt("thirdDoorId"), true);
				instance.setStatus(3); // Used for notify helper's AI
				startScriptTimer("START_3RD_ROOM" + instance.getId(), createTimerParams(instance), 15000, null, instance.getFirstPlayer());
			}
			else if (param.getBoolean("CONTINUE_AFTER_KILL", false) && ArrayUtil.contains(MINI_BOSSES, npc.getId()))
			{
				param.set("CONTINUE_AFTER_KILL", false);
				for (Player member : instance.getPlayers())
				{
					member.stopSkillEffects(DIMENSIONAL_POISON.getSkill());
				}
				
				startScriptTimer("PRISONERS_ESCAPE" + instance.getId(), createTimerParams(instance), 2000, null, instance.getFirstPlayer());
				
				instance.getAliveNpcs(BOZ_ENERGY).forEach(Npc::deleteMe);
				startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 3000, null, instance.getFirstPlayer());
			}
			else if (ArrayUtil.contains(MIRRORS, npc.getId()) && !param.getBoolean("MIRROR_DEAD", false))
			{
				param.set("MIRROR_DEAD", true);
				cancelScriptTimer("MIRROR_DESPAWN", npc);
				manageProgressInInstance(instance);
			}
		}
	}
	
	/**
	 * Handles the logic for spawning and monitoring waves of monsters.<br>
	 * It checks if any monsters are alive to determine the next action.<br>
	 * If no monsters remain, it triggers progress updates.<br>
	 * Otherwise, it schedules a recurring check for the current wave.
	 * @param instance The {@code Instance} object being managed.
	 */
	private void manageWaves(Instance instance)
	{
		if (instance.getAliveNpcCount(MONSTERS) == 0)
		{
			cancelScriptTimers("NEXT_WAVE_DELAY" + instance.getId());
			cancelScriptTimers("MONITOR_WAVE" + instance.getId());
			startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 5000, null, instance.getFirstPlayer());
		}
		else
		{
			startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
		}
	}
	
	/**
	 * Cancels the wave timers of the given instance.
	 * @param instance The {@code Instance} being managed.
	 */
	private void cancelWaveTimers(Instance instance)
	{
		cancelScriptTimers("NEXT_WAVE_DELAY" + instance.getId());
		cancelScriptTimers("MONITOR_WAVE" + instance.getId());
		cancelScriptTimers("CALL_PROGRESS" + instance.getId());
	}
	
	/**
	 * Closes the third door and starts the waves of the last room.<br>
	 * Players left in the doorway are moved inside first.
	 * @param instance The {@code Instance} being managed.
	 */
	private void startThirdRoom(Instance instance)
	{
		final StatSet templateParams = instance.getTemplateParameters();
		instance.openCloseDoor(templateParams.getInt("thirdDoorId"), false);
		
		// Players still standing in the doorway would be shut out of the last room.
		final Location doorway = templateParams.getLocation("bossEscapeLoc2");
		for (Player member : instance.getPlayers())
		{
			if (member.calculateDistance2D(doorway) < 400)
			{
				member.teleToLocation(templateParams.getLocation("teleportZone3_loc"));
			}
		}
		
		final StatSet param = instance.getParameters();
		param.set("ROOM", 3);
		param.set("STAGE", 1);
		param.set("WAVE", 1);
		instance.getAliveNpcs(MONSTERS).forEach(n -> n.doDie(null));
		startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 1000, null, instance.getFirstPlayer());
		param.set("TELEPORT_3_ENABLED", true);
	}
	
	/**
	 * This method handles the logic when a boss is defeated.<br>
	 * It rewards the first player with experience and skill points in solo instances.<br>
	 * The instance is finished after the reward is given.
	 * @param event The {@code OnCreatureDeath} event containing the target npc.
	 */
	public void onBossKill(OnCreatureDeath event)
	{
		final Npc npc = event.getTarget().asNpc();
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			if (isSoloKartia(instance))
			{
				final Player player = instance.getFirstPlayer();
				if (player != null)
				{
					switch (instance.getTemplateId())
					{
						case TEMPLATE_ID_SOLO_85:
						{
							player.addExpAndSp(SOLO_BASE_EXP_85 + getRandom(SOLO_RAND_EXP_85), SOLO_BASE_SP_85 + getRandom(SOLO_RAND_SP_85));
							break;
						}
						case TEMPLATE_ID_SOLO_90:
						{
							player.addExpAndSp(SOLO_BASE_EXP_90 + getRandom(SOLO_RAND_EXP_90), SOLO_BASE_SP_90 + getRandom(SOLO_RAND_SP_90));
							break;
						}
						case TEMPLATE_ID_SOLO_95:
						{
							player.addExpAndSp(SOLO_BASE_EXP_95 + getRandom(SOLO_RAND_EXP_95), SOLO_BASE_SP_95 + getRandom(SOLO_RAND_SP_95));
							break;
						}
					}
				}
			}
			
			instance.finishInstance();
		}
	}
	
	/**
	 * Handles logic when a player attacks an {@code Npc}.<br>
	 * This method checks for specific health thresholds to trigger boss escapes or special effects.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			if (ArrayUtil.contains(MINI_BOSSES, npc.getId()))
			{
				// Script value 0 is idle, 1 is engaged and 2 or more is fleeing.
				if ((npc.getScriptValue() < 2) && (npc.getCurrentHpPercent() < 15) && instance.getParameters().getBoolean("BOSS_KILL_OPEN_DOOR", false))
				{
					npc.setScriptValue(2);
					instance.openCloseDoor(instance.getTemplateParameters().getInt("thirdDoorId"), true);
					npc.asAttackable().setCanReturnToSpawnPoint(false);
					npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.NOT_BAD_FOR_A_BUNCH_OF_HUMANS_I_M_LEAVING);
					enforceWatchmanLeash(npc, instance.getTemplateParameters().getLocation("bossEscapeLoc1"), 2);
				}
			}
			else
			{
				npc.setUndying(true);
				if (npc.isScriptValue(0) && (npc.getCurrentHpPercent() < 10))
				{
					npc.setScriptValue(1);
					instance.getParameters().set("MIRROR_DEAD", true);
					showOnScreenMsg(instance, NpcStringId.YOU_FEEL_THE_BURNING_BLOOD_EFFECT, ExShowScreenMessage.TOP_CENTER, 5000, true);
					MIRROR_SKILL_1.getSkill().applyEffects(attacker, attacker);
					MIRROR_SKILL_2.getSkill().applyEffects(attacker, attacker);
					manageProgressInInstance(instance);
					startScriptTimer("SUICIDE", 5000, npc);
					cancelScriptTimer("MIRROR_DESPAWN", npc);
				}
			}
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method manages door states and room progression for specific instance levels.
	 * @param creature The {@code Creature} entering the zone.
	 * @param zone The {@code ZoneType} that was entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		final Instance instance = creature.getInstanceWorld();
		if ((instance != null) && creature.isPlayer() && (instance.getTemplateId() >= TEMPLATE_ID_SOLO_85) && (instance.getTemplateId() <= TEMPLATE_ID_GROUP_95))
		{
			switch (zone.getId())
			{
				case KARTIA_85_TELEPORT_1:
				case KARTIA_90_TELEPORT_1:
				case KARTIA_95_TELEPORT_1:
				{
					if (!instance.getParameters().getBoolean("MIRROR_DEAD", false))
					{
						creature.teleToLocation(instance.getTemplateParameters().getLocation("teleportZone1_loc"), instance);
					}
					break;
				}
				case KARTIA_85_DETECT_1:
				case KARTIA_90_DETECT_1:
				case KARTIA_95_DETECT_1:
				{
					if (instance.getParameters().getBoolean("SECOND_ROOM_OPENED", true))
					{
						instance.getParameters().set("SECOND_ROOM_OPENED", false);
						startScriptTimer("CLOSE_SECOND_DOORS" + instance.getId(), createTimerParams(instance), 20000, null, instance.getFirstPlayer());
					}
					break;
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} finishes its movement.<br>
	 * It checks if the {@code Npc} is a prisoner and handles its next action.<br>
	 * If it has not moved yet, it assigns a new random destination.<br>
	 * Otherwise, the {@code Npc} is removed from the world.<br>
	 * A fleeing watchman moves on to its next escape point.
	 * @param npc The {@code Npc} that finished moving.
	 */
	@Override
	public void onMoveFinished(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if ((instance != null) && ArrayUtil.contains(PRISONERS, npc.getId()))
		{
			if (npc.isScriptValue(0))
			{
				npc.setScriptValue(1);
				final Location moveTo = new Location(npc.getX() + getRandom(-200, 200), npc.getY() + getRandom(-200, 200), npc.getZ());
				addMoveToDesire(npc, moveTo, 23);
			}
			else
			{
				npc.deleteMe();
			}
		}
		else if ((instance != null) && ArrayUtil.contains(MINI_BOSSES, npc.getId()) && instance.getParameters().getBoolean("BOSS_KILL_OPEN_DOOR", false))
		{
			final StatSet templateParams = instance.getTemplateParameters();
			if (npc.isScriptValue(2) && (npc.calculateDistance2D(templateParams.getLocation("bossEscapeLoc1")) < 150))
			{
				npc.setScriptValue(3);
				enforceWatchmanLeash(npc, templateParams.getLocation("bossEscapeLoc2"), 3);
			}
			else if (npc.isScriptValue(3) && (npc.calculateDistance2D(templateParams.getLocation("bossEscapeLoc2")) < 150))
			{
				npc.setScriptValue(4);
				instance.setParameter("BOSS_KILL_OPEN_DOOR", false);
				instance.getParameters().set("WATCHMAN_ESCAPED", true);
				for (Npc monster : instance.getAliveNpcs(MONSTERS))
				{
					if ((monster != npc) && (monster.calculateDistance2D(npc) < 400))
					{
						monster.deleteMe();
					}
				}
				
				startScriptTimer("WATCHMAN_DISAPPEAR", 2000, npc);
				startScriptTimer("START_3RD_ROOM" + instance.getId(), createTimerParams(instance), 17000, null, instance.getFirstPlayer());
			}
		}
		
		super.onMoveFinished(npc);
	}
	
	/**
	 * This method is called when an {@code Npc} finishes its current route.<br>
	 * It calculates a new random destination for the {@code Npc}.<br>
	 * The {@code Npc} then begins walking toward this new location.
	 * @param npc The {@code Npc} that has finished its route.
	 */
	@Override
	public void onRouteFinished(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			final Location moveTo = new Location(npc.getX() + getRandom(-100, 100), npc.getY() + getRandom(-100, 100), npc.getZ());
			npc.setRandomWalking(true);
			addMoveToDesire(npc, moveTo, 6);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns in the instance.<br>
	 * It initializes specific behaviors based on the NPC ID.<br>
	 * For example, it sets effects or invulnerability for certain bosses and monsters.
	 * @param npc The {@code Npc} that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			switch (npc.getId())
			{
				case BOZ_ENERGY:
				{
					npc.setDisplayEffect(2);
					break;
				}
				case 19253: // Zellaka (Solo 85)
				case 25882: // Zellaka (Group 85)
				case 19254: // Pelline (Solo 90)
				case 25883: // Pelline (Group 90)
				case 19255: // Kalios (Solo 95)
				case 25884: // Kalios (Group 95)
				{
					npc.setTarget(npc);
					npc.doCast(BOSS_STONE.getSkill());
					npc.asAttackable().setCanReturnToSpawnPoint(false);
					npc.setRandomWalking(false);
					npc.setTargetable(false);
					npc.setInvul(true);
					break;
				}
				case 19220:
				case 19221:
				case 19222: // Solo 85, also the Dimensional Watchman
				case 19223:
				case 19224:
				case 19225: // Solo 90, also the Dimensional Watchman
				case 19226:
				case 19227:
				case 19228: // Solo 95, also the Dimensional Watchman
				case 19229:
				case 19230:
				case 19231: // Group 85, also the Dimensional Watchman
				case 19232:
				case 19233:
				case 19234: // Group 90, also the Dimensional Watchman
				case 19235:
				case 19236:
				case 19237: // Group 95, also the Dimensional Watchman
				{
					npc.setTargetable(false);
					npc.setInvul(true);
					break;
				}
			}
		}
	}
	
	/**
	 * This method handles the progression logic for the instance.<br>
	 * It updates the current room, stage, and wave based on player actions.<br>
	 * It spawns monster groups and manages timers for transitions.
	 * @param instance The {@code Instance} object being updated.
	 */
	private void manageProgressInInstance(Instance instance)
	{
		// Each step replaces the timers of the previous one, so a wave can not advance twice.
		cancelWaveTimers(instance);
		
		final StatSet param = instance.getParameters();
		final int room = param.getInt("ROOM", 1);
		final int stage = param.getInt("STAGE", 1);
		final int wave = param.getInt("WAVE", 1);
		if (room == 1)
		{
			switch (stage)
			{
				case 1:
				{
					switch (wave)
					{
						case 1:
						{
							showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
							moveMonsters(instance.spawnGroup("ROOM1_STAGE1_WAVE1"));
							param.set("WAVE", 2);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 2:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE1_WAVE2"));
							param.set("WAVE", 3);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 3:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE1_WAVE3"));
							param.set("WAVE", 1);
							param.set("STAGE", 2);
							startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 8000, null, instance.getFirstPlayer());
							break;
						}
					}
					break;
				}
				case 2:
				{
					switch (wave)
					{
						case 1:
						{
							showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
							moveMonsters(instance.spawnGroup("ROOM1_STAGE2_WAVE1"));
							param.set("WAVE", 2);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 2:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE2_WAVE2"));
							param.set("WAVE", 3);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 3:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE2_WAVE3"));
							param.set("WAVE", 1);
							param.set("STAGE", 3);
							startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 8000, null, instance.getFirstPlayer());
							break;
						}
					}
					break;
				}
				case 3:
				{
					switch (wave)
					{
						case 1:
						{
							showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
							moveMonsters(instance.spawnGroup("ROOM1_STAGE3_WAVE1"));
							param.set("WAVE", 2);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 2:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE3_WAVE2"));
							param.set("WAVE", 3);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 3:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE3_WAVE3"));
							if (isSoloKartia(instance))
							{
								// The prisoners escape once the watchman of this wave dies.
								param.set("WAVE", 4);
								param.set("CONTINUE_AFTER_KILL", true);
								startScriptTimer("APPLY_POISON" + instance.getId(), createTimerParams(instance), 2000, null, instance.getFirstPlayer());
							}
							else
							{
								param.set("STAGE", 4);
								param.set("WAVE", 1);
								startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 8000, null, instance.getFirstPlayer());
							}
							break;
						}
						case 4:
						{
							showOnScreenMsg(instance, NpcStringId.THE_LIFE_PLUNDERER_S_TRUE_FORM_IS_REVEALED, ExShowScreenMessage.TOP_CENTER, 5000, true);
							instance.spawnGroup("ROOM1_STAGE3_WAVE4");
							instance.getAliveNpcs(BOZ_ENERGY).forEach(Npc::deleteMe);
							instance.getAliveNpcs(MIRRORS).forEach(npc -> startScriptTimer("MIRROR_DESPAWN", 180000, npc));
							param.set("ROOM", 2);
							param.set("STAGE", 1);
							param.set("WAVE", 1);
							break;
						}
					}
					break;
				}
				case 4: // Only used in group version of instance.
				{
					switch (wave)
					{
						case 1:
						{
							showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
							moveMonsters(instance.spawnGroup("ROOM1_STAGE4_WAVE1"));
							param.set("WAVE", 2);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 2:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE4_WAVE2"));
							param.set("WAVE", 3);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 3:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE4_WAVE3"));
							param.set("WAVE", 1);
							param.set("STAGE", 5);
							startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 8000, null, instance.getFirstPlayer());
							break;
						}
					}
					break;
				}
				case 5: // Only used in group version of instance.
				{
					switch (wave)
					{
						case 1:
						{
							showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
							moveMonsters(instance.spawnGroup("ROOM1_STAGE5_WAVE1"));
							param.set("WAVE", 2);
							startScriptTimer("NEXT_WAVE_DELAY" + instance.getId(), createTimerParams(instance), WAVE_DEALY, null, instance.getFirstPlayer());
							startScriptTimer("MONITOR_WAVE" + instance.getId(), createTimerParams(instance), WAVE_MONITOR_DELAY, null, instance.getFirstPlayer());
							break;
						}
						case 2:
						{
							moveMonsters(instance.spawnGroup("ROOM1_STAGE5_WAVE2"));
							
							// The prisoners escape once the watchman of this wave dies.
							param.set("WAVE", 3);
							param.set("CONTINUE_AFTER_KILL", true);
							startScriptTimer("APPLY_POISON" + instance.getId(), createTimerParams(instance), 2000, null, instance.getFirstPlayer());
							break;
						}
						case 3:
						{
							showOnScreenMsg(instance, NpcStringId.THE_LIFE_PLUNDERER_S_TRUE_FORM_IS_REVEALED, ExShowScreenMessage.TOP_CENTER, 5000, true);
							instance.spawnGroup("ROOM1_STAGE5_WAVE3");
							instance.getAliveNpcs(BOZ_ENERGY).forEach(Npc::deleteMe);
							instance.getAliveNpcs(MIRRORS).forEach(npc -> startScriptTimer("MIRROR_DESPAWN", 180000, npc));
							param.set("ROOM", 2);
							param.set("STAGE", 1);
							param.set("WAVE", 1);
							break;
						}
					}
					break;
				}
			}
		}
		else if (room == 2)
		{
			// Mirror death and despawn can both land here.
			if (param.getBoolean("ROOM2_STARTED", false))
			{
				return;
			}
			
			param.set("ROOM2_STARTED", true);
			instance.setParameter("BOSS_KILL_OPEN_DOOR", true);
			instance.spawnGroup("ROOM2_STAGE1_WAVE1");
			instance.openCloseDoor(instance.getTemplateParameters().getInt("secondDoorId"), true);
			instance.setStatus(2); // Used for notify helper's AI
			instance.getAliveNpcs(BOZ_ENERGY).forEach(npc -> npc.deleteMe());
			
			// Helpers hold still and join the players in the second room.
			for (Npc helper : instance.getAliveNpcs(COMBAT_HELPERS))
			{
				helper.abortAttack();
				helper.abortCast();
				helper.setTarget(null);
				helper.getAI().setIntentionIdle();
				helper.setImmobilized(true);
				helper.disableCoreAI(true);
				startScriptTimer("TELEPORT_HELPERS_ROOM_2", 8000, helper);
			}
		}
		else if (room == 3)
		{
			switch (stage)
			{
				case 1:
				{
					showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
					moveMonsters(instance.spawnGroup("ROOM3_STAGE1_WAVE1"));
					param.set("STAGE", 2);
					startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 36000, null, instance.getFirstPlayer());
					
					final Location survivorLoc = instance.getTemplateParameters().getLocation("middlePointRoom3");
					final int survivorCount = param.getInt("SURVIVOR_COUNT", 0);
					for (int i = 0; i < survivorCount; i++)
					{
						final Location loc = new Location(survivorLoc.getX() + getRandom(-200, 200), survivorLoc.getY() + getRandom(-200, 200), survivorLoc.getZ(), 47595);
						addSpawn(instance.getTemplateParameters().getInt("helperSurvivor"), loc, false, 0, false, instance.getId());
					}
					break;
				}
				case 2:
				{
					showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
					moveMonsters(instance.spawnGroup("ROOM3_STAGE2_WAVE1"));
					param.set("STAGE", 3);
					startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 36000, null, instance.getFirstPlayer());
					break;
				}
				case 3:
				{
					showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
					moveMonsters(instance.spawnGroup("ROOM3_STAGE3_WAVE1"));
					
					if (isSoloKartia(instance))
					{
						spawnEscapedWatchman(instance);
						instance.getAliveNpcs(BOSSES).forEach(npc ->
						{
							npc.stopSkillEffects(BOSS_STONE.getSkill());
							npc.setTargetable(true);
							npc.setInvul(false);
							final Location loc = instance.getTemplateParameters().getLocation("middlePointRoom3");
							final Location moveTo = new Location(loc.getX() + getRandom(-200, 200), loc.getY() + getRandom(-200, 200), loc.getZ());
							addMoveToDesire(npc, moveTo, 23);
						});
					}
					else
					{
						param.set("STAGE", 4);
						startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 36000, null, instance.getFirstPlayer());
					}
					break;
				}
				case 4:
				{
					showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
					moveMonsters(instance.spawnGroup("ROOM3_STAGE4_WAVE1"));
					param.set("STAGE", 5);
					startScriptTimer("CALL_PROGRESS" + instance.getId(), createTimerParams(instance), 36000, null, instance.getFirstPlayer());
					break;
				}
				case 5:
				{
					showOnScreenMsg(instance, NpcStringId.STAGE_S1, ExShowScreenMessage.TOP_CENTER, 5000, true, Integer.toString(stage));
					moveMonsters(instance.spawnGroup("ROOM3_STAGE4_WAVE1"));
					spawnEscapedWatchman(instance);
					instance.getAliveNpcs(BOSSES).forEach(npc ->
					{
						npc.stopSkillEffects(BOSS_STONE.getSkill());
						npc.setTargetable(true);
						npc.setInvul(false);
						npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.THE_RITUAL_IS_COMPLETE_NOW_I_WILL_SHOW_YOU_HELL);
						final Location loc = instance.getTemplateParameters().getLocation("middlePointRoom3");
						final Location moveTo = new Location(loc.getX() + getRandom(-200, 200), loc.getY() + getRandom(-200, 200), loc.getZ());
						addMoveToDesire(npc, moveTo, 23);
					});
					break;
				}
			}
		}
	}
	
	/**
	 * Updates the movement behavior for a list of monsters.<br>
	 * This method handles specific positioning logic based on the current room.<br>
	 * It disables random walking and sets timers to move monsters to the middle area.
	 * @param monsterList The list of {@code Npc} objects to process.
	 */
	private void moveMonsters(List<Npc> monsterList)
	{
		int delay = 500;
		for (Npc monster : monsterList)
		{
			final Instance world = monster.getInstanceWorld();
			if (monster.isAttackable() && (world != null))
			{
				final int roomValue = world.getParameters().getInt("ROOM", 1);
				if (roomValue <= 2)
				{
					monster.setRandomWalking(false);
					startScriptTimer("MOVE_TO_MIDDLE", delay, monster);
					delay += 250;
				}
				else if (roomValue == 3)
				{
					onTimerEvent("MOVE_TO_MIDDLE", null, monster, null);
				}
				
				monster.asAttackable().setCanReturnToSpawnPoint(false);
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} detects a {@code Creature}.<br>
	 * This method checks if the target is a player or friendly NPC.<br>
	 * It updates the {@code Npc} state to be targetable and active.<br>
	 * The {@code Npc} will then begin moving toward and attacking the creature.
	 * @param npc The {@code Npc} that sees the creature.
	 * @param creature The {@code Creature} being seen by the {@code Npc}.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world != null) && (creature.isPlayer() || creature.getInstanceType().isType(InstanceType.FriendlyNpc)) && npc.isScriptValue(0))
		{
			final double distance = npc.calculateDistance2D(creature);
			if ((distance < 450) && !ArrayUtil.contains(PRISONERS, creature.getId()))
			{
				npc.setTargetable(true);
				npc.setInvul(false);
				npc.setScriptValue(1);
				WalkingTaskManager.getInstance().cancelMoving(npc);
				npc.asMonster().addDamageHate(creature, 0, 1000);
				npc.getAI().setIntentionActive();
				addAttackDesire(npc, creature);
			}
		}
	}
	
	/**
	 * Determines the correct dialogue file to display when a player talks to an {@code Npc} for the first time.<br>
	 * This method checks the unique ID of the {@code Npc} and returns the corresponding HTML filename.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the name of the dialogue file, or an empty string if no match is found.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if (npcId == KARTIA_RESEARCHER)
		{
			return "33647.htm";
		}
		
		switch (npcId)
		{
			case 33608:
			case 33619:
			case 33630:
			{
				return "adolph.html";
			}
			case 33610:
			case 33621:
			case 33632:
			{
				return "barton.html";
			}
			case 33616:
			case 33627:
			case 33638:
			{
				return "elise.html";
			}
			case 33614:
			case 33625:
			case 33636:
			{
				return "eliyah.html";
			}
			case 33612:
			case 33623:
			case 33634:
			{
				return "hayuk.html";
			}
		}
		
		return "";
	}
	
	/**
	 * Keeps a fleeing watchman moving to its escape point until it arrives.
	 * @param npc The fleeing watchman.
	 * @param destination The escape point.
	 * @param fleeState The script value the watchman holds on this leg of the escape.
	 */
	private void enforceWatchmanLeash(Npc npc, Location destination, int fleeState)
	{
		if (!npc.isSpawned() || npc.isDead() || !npc.isScriptValue(fleeState) || (npc.calculateDistance2D(destination) < 150))
		{
			return;
		}
		
		npc.abortAttack();
		npc.abortCast();
		npc.setTarget(null);
		npc.asAttackable().clearAggroList();
		npc.getAI().setIntentionMoveTo(destination);
		if (isSoloKartia(npc.getInstanceWorld()))
		{
			npc.setWalking();
		}
		else
		{
			npc.setRunning();
		}
		
		addMoveToDesire(npc, destination, 99999999);
		startScriptTimer("WATCHMAN_LEASH_" + fleeState, 500, npc);
	}
	
	/**
	 * Brings back the watchman that escaped from the second room.
	 * @param instance The {@code Instance} being managed.
	 */
	private void spawnEscapedWatchman(Instance instance)
	{
		final StatSet param = instance.getParameters();
		if (!param.getBoolean("WATCHMAN_ESCAPED", false))
		{
			return;
		}
		
		param.set("WATCHMAN_ESCAPED", false);
		
		// The watchman returns from deep inside the last room. MINI_BOSSES follows the template id order.
		final Location middle = instance.getTemplateParameters().getLocation("middlePointRoom3");
		final Npc watchman = addSpawn(MINI_BOSSES[instance.getTemplateId() - TEMPLATE_ID_SOLO_85], middle.getX(), middle.getY() - 1000, middle.getZ(), 16383, false, 0, false, instance.getId());
		watchman.setRunning();
		watchman.asAttackable().setCanReturnToSpawnPoint(false);
		addMoveToDesire(watchman, new Location(middle.getX() + getRandom(-200, 200), middle.getY() + getRandom(-200, 200), middle.getZ()), 23);
		for (Player member : instance.getPlayers())
		{
			if (!member.isDead())
			{
				watchman.asAttackable().addDamageHate(member, 0, 1000);
			}
		}
	}
	
	/**
	 * @param instance The {@code Instance} a timer of the whole instance works on.
	 * @return The timer parameters holding the instance.
	 */
	private StatSet createTimerParams(Instance instance)
	{
		final StatSet params = new StatSet();
		params.set("instance", instance);
		return params;
	}
	
	/**
	 * Checks if the current instance is a solo version of Kartia.<br>
	 * It verifies if the {@code Instance} template ID matches any of the solo IDs.
	 * @param instance The {@code Instance} to check.
	 * @return {@code true} if it is a solo instance, {@code false} otherwise.
	 */
	private boolean isSoloKartia(Instance instance)
	{
		return (instance.getTemplateId() == TEMPLATE_ID_SOLO_85) || (instance.getTemplateId() == TEMPLATE_ID_SOLO_90) || (instance.getTemplateId() == TEMPLATE_ID_SOLO_95);
	}
	
	/**
	 * This is the main entry point for the {@code KartiasLabyrinth} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new KartiasLabyrinth();
	}
}
