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
package instances.MemoryOfDisaster;

import java.util.List;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureAttacked;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerCallToChangeClass;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLevelChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.OnEventTrigger;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocation;
import org.l2jmobius.gameserver.network.serverpackets.awakening.ExCallToChangeClass;
import org.l2jmobius.gameserver.taskmanagers.DecayTaskManager;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Defines the logic and behavior for the {@code MemoryOfDisaster} instance zone.<br>
 * This class handles all scripts, events, and mechanics specific to this dungeon.
 * @author Sdw
 */
public class MemoryOfDisaster extends InstanceScript
{
	// NPCs
	private static final int INVISIBLE_NPC = 18919;
	private static final int BRONK = 19192;
	private static final int ROGIN = 19193;
	private static final int TOROCCO = 19198;
	private static final int TENTACLE = 19171;
	private static final int TEREDOR = 19172;
	private static final int SOLDIER = 19196;
	private static final int SOLDIER2 = 19197;
	private static final int SIEGE_GOLEM = 19189;
	private static final int TEREDOR_TRANSPARENT = 18998;
	private static final int SILVERA = 19194;
	private static final int WIRPHY = 19195;
	private static final int EARTH_WYRM_TRASKEN = 19217;
	private static final int SWOOP_CANNON = 19190;
	private static final int[] DWARVES =
	{
		19191,
		19192,
		19193,
		19198,
		19199,
		19200,
		19201,
		19202,
		19203,
		19204,
		19205,
		19206,
		19207,
		19208,
		19209,
		19210,
		19211,
		19212,
		19213,
		19214,
		19215
	};
	private static final int CONTROL_DARKELF_AWAKE = 33550;
	private static final int[] SACRIFICED_DARK_ELF =
	{
		33536,
		33538,
		33540,
		33542,
		33544,
		33546
	};
	
	// Skills
	private static final SkillHolder SWOOP_CANNON_SKILL = new SkillHolder(16023, 1);
	private static final SkillHolder SIEGE_GOLEM_SKILL_1 = new SkillHolder(16022, 1);
	private static final SkillHolder SIEGE_GOLEM_SKILL_2 = new SkillHolder(16024, 1);
	private static final SkillHolder PULLER_SKILL = new SkillHolder(16031, 1);
	private static final SkillHolder BOUNCER_SKILL = new SkillHolder(14649, 1);
	private static final SkillHolder TEREDOR_TRANSPARENT_SKILL = new SkillHolder(16021, 1);
	private static final SkillHolder TRASKEN_SKILL_1 = new SkillHolder(14505, 1);
	private static final SkillHolder TRASKEN_SKILL_2 = new SkillHolder(14337, 1);
	private static final SkillHolder TRASKEN_SKILL_3 = new SkillHolder(14338, 1);
	private static final SkillHolder TRASKEN_SKILL_4 = new SkillHolder(14340, 1);
	
	// Items
	private static final int TRANSPARENT_1HS = 15280;
	
	// Locations
	private static final Location BATTLE_PORT = new Location(116063, -183167, -1480, 64960);
	private static final Location ROGIN_MOVE = new Location(116400, -183069, -1600);
	private static final Location AWAKENING_GUIDE_MOVE_1 = new Location(115830, -182103, -1400);
	private static final Location AWAKENING_GUIDE_MOVE_2 = new Location(115955, -181387, -1624);
	private static final Location AWAKENING_GUIDE_MOVE_3 = new Location(116830, -180257, -1176);
	private static final Location AWAKENING_GUIDE_MOVE_4 = new Location(115110, -178852, -896);
	private static final Location AWAKENING_GUIDE_MOVE_5 = new Location(115095, -176978, -808);
	private static final Location DWARVES_MOVE_1 = new Location(115830, -182103, -1400);
	private static final Location DWARVES_MOVE_2 = new Location(115955, -181387, -1624);
	private static final Location DWARVES_MOVE_3 = new Location(116830, -180257, -1176);
	private static final Location GOLEM_MOVE = new Location(116608, -179205, -1176);
	private static final Location PULLER_TELEPORT = new Location(115899, -181931, -1424, 0);
	private static final Location WIRPHY_MOVE = new Location(116639, -179990, -1160);
	private static final Location SILVERA_MOVE = new Location(116880, -179821, -1144);
	private static final Location[] DWARVES_MOVE_RANDOM =
	{
		new Location(117147, -179248, -1120),
		new Location(115110, -178852, -896),
		new Location(115959, -178311, -1064)
	};
	private static final Location[] TEREDOR_SPAWN_LOC =
	{
		new Location(117100, -181088, -1272, 19956),
		new Location(116925, -180420, -1200, 46585),
		new Location(116656, -180461, -1240, 56363),
	};
	private static final Location DE_VILLAGE_START = new Location(10400, 17092, -4584, getRandom(65520));
	
	// Misc
	private static final int FIRE_IN_DWARVEN_VILLAGE = 23120700;
	private static final int TEMPLATE_ID = 200;
	private static final NpcStringId[] SHOUT_BRONK_DEATH =
	{
		NpcStringId.BRONK,
		NpcStringId.CHIEF,
		NpcStringId.BRONK_2,
		NpcStringId.NO_WAY_3
	};
	private static final NpcStringId[] SHOUT_RUN =
	{
		NpcStringId.FOR_BRONK,
		NpcStringId.DWARVES_FOREVER,
		NpcStringId.SAVE_THE_DWARVEN_VILLAGE,
		NpcStringId.WHOAAAAAA,
		NpcStringId.FIGHT
	};
	private static final NpcStringId[] SHOUT_SILVERA_DEATH =
	{
		NpcStringId.SILVERA,
		NpcStringId.WE_CAN_T_TAKE_ANY_MORE_LOSSES,
		NpcStringId.TOO_LATE_3,
		NpcStringId.NO_WAY_4,
		NpcStringId.ANOTHER_ONE_OVER_THERE
	};
	private static final NpcStringId[] SACRIFICED_DARK_ELF_SUICIDE_MESSAGES =
	{
		NpcStringId.GAH_SHILEN_WHY_MUST_YOU_MAKE_US_SUFFER,
		NpcStringId.SHILEN_ABANDONED_US_IT_IS_OUR_TIME_TO_DIE,
		NpcStringId.WITH_OUR_SACRIFICE_WILL_WE_FULFILL_THE_PROPHECY,
		NpcStringId.BLOODY_RAIN_PLAGUE_DEATH_SHE_IS_NEAR,
		NpcStringId.ARHHHH,
		NpcStringId.WE_OFFER_OUR_BLOOD_AS_A_SACRIFICE_SHILEN_SEE_US,
		NpcStringId.WILL_DARK_ELVES_BE_FORGOTTEN_AFTER_WHAT_WE_HAVE_DONE,
		NpcStringId.UNBELIEVERS_RUN_DEATH_WILL_FOLLOW_YOU,
		NpcStringId.I_CURSE_OUR_BLOOD_I_DESPISE_WHAT_WE_ARE_SHILEN
	};
	
	/**
	 * Initializes the {@code MemoryOfDisaster} instance script.<br>
	 * This constructor sets up all required IDs for events and spawns.<br>
	 * It registers specific behaviors for various creatures and NPCs.
	 */
	public MemoryOfDisaster()
	{
		super(TEMPLATE_ID);
		addInstanceCreatedId(TEMPLATE_ID);
		addSpawnId(INVISIBLE_NPC, SOLDIER, TEREDOR, SIEGE_GOLEM, WIRPHY, SILVERA, TEREDOR_TRANSPARENT, EARTH_WYRM_TRASKEN, SWOOP_CANNON);
		addMoveFinishedId(ROGIN, SOLDIER, WIRPHY, SILVERA);
		addMoveFinishedId(DWARVES);
		addSpellFinishedId(SIEGE_GOLEM, INVISIBLE_NPC, TEREDOR_TRANSPARENT, EARTH_WYRM_TRASKEN, SWOOP_CANNON);
		addCreatureSeeId(TENTACLE, SOLDIER, SOLDIER2, TEREDOR, INVISIBLE_NPC, CONTROL_DARKELF_AWAKE);
		addEventReceivedId(SACRIFICED_DARK_ELF);
		setCreatureKillId(this::onCreatureKill, BRONK, SILVERA);
		setCreatureAttackedId(this::onCreatureAttacked, BRONK, TENTACLE, SOLDIER, SOLDIER2, TEREDOR, SIEGE_GOLEM, WIRPHY, SILVERA);
	}
	
	/**
	 * Handles the logic for an {@code Npc} when it is spawned into the world.<br>
	 * This method checks if the instance is valid and executes specific behaviors based on the {@code Npc} ID.<br>
	 * It manages spawning additional entities, setting timers, and configuring AI movements or skills.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (npc.getId())
			{
				case INVISIBLE_NPC:
				{
					switch (npc.getParameters().getString("type", ""))
					{
						case "FIGHT":
						{
							final int npcId = npc.getParameters().getInt("npcId");
							addSpawn(npc, npcId, npc.getLocation(), true, instance.getId());
							switch (getRandom(3))
							{
								case 0:
								{
									addSpawn(npc, SOLDIER, npc.getLocation(), true, instance.getId());
									break;
								}
								case 1:
								{
									addSpawn(npc, SOLDIER, npc.getLocation(), true, instance.getId());
									addSpawn(npc, SOLDIER2, npc.getLocation(), true, instance.getId());
									break;
								}
								case 2:
								{
									addSpawn(npc, SOLDIER, npc.getLocation(), true, instance.getId());
									addSpawn(npc, SOLDIER2, npc.getLocation(), true, instance.getId());
									addSpawn(npc, SOLDIER2, npc.getLocation(), true, instance.getId());
									break;
								}
							}
							break;
						}
						case "EVENT_B":
						{
							startScriptTimer("WARNING_TIME", 180000, npc);
							break;
						}
						case "EVENT_C":
						{
							final Npc golem = addSpawn(npc, SIEGE_GOLEM, 116881, -180742, -1248, 1843, false, 0, false, instance.getId());
							golem.setInvul(true);
							break;
						}
						case "REINFORCE":
						{
							startScriptTimer("REINFORCE_SPAWN", 30000, npc);
							break;
						}
						default:
						{
							final String type = npc.getVariables().getString("type", "");
							if (type.equals("PULLER"))
							{
								addSkillCastDesire(npc, instance.getFirstPlayer(), PULLER_SKILL, 100000000);
							}
							else if (type.equals("BOUNCER"))
							{
								addSkillCastDesire(npc, instance.getFirstPlayer(), BOUNCER_SKILL, 100000000);
							}
							break;
						}
					}
					break;
				}
				case SOLDIER:
				{
					switch (npc.getVariables().getString("type", ""))
					{
						case "AWAKENING_GUIDE":
						{
							npc.getAI().setIntentionMoveTo(AWAKENING_GUIDE_MOVE_1);
							npc.setRunning();
							break;
						}
					}
					break;
				}
				case TEREDOR:
				{
					if (npc.isScriptValue(2))
					{
						addSpawn(WIRPHY, 116361, -179760, -1128, 57533, false, 0, false, instance.getId());
						addSpawn(SILVERA, 116361, -179760, -1128, 57533, false, 0, false, instance.getId());
					}
					break;
				}
				case SIEGE_GOLEM:
				{
					for (Location loc : TEREDOR_SPAWN_LOC)
					{
						final Npc teredor = addSpawn(TEREDOR, loc, false, 0, false, instance.getId());
						addAttackDesire(teredor, npc);
						teredor.setScriptValue(1);
					}
					break;
				}
				case WIRPHY:
				{
					npc.setRunning();
					addMoveToDesire(npc, WIRPHY_MOVE, 23);
					break;
				}
				case SILVERA:
				{
					npc.setRunning();
					addMoveToDesire(npc, SILVERA_MOVE, 23);
					break;
				}
				case TEREDOR_TRANSPARENT:
				{
					npc.setTarget(npc);
					npc.doCast(TEREDOR_TRANSPARENT_SKILL.getSkill());
					break;
				}
				case EARTH_WYRM_TRASKEN:
				{
					npc.setLHandId(TRANSPARENT_1HS);
					startScriptTimer("ENTER_EVENT", 5000, npc);
					break;
				}
				case SWOOP_CANNON:
				{
					npc.setTarget(npc);
					npc.doCast(SWOOP_CANNON_SKILL.getSkill());
					break;
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method checks if the entities are in an instance zone.<br>
	 * It manages attack desires between specific NPC types like soldiers and tentacles.<br>
	 * It also triggers special events or timers based on player interactions with specific NPCs.
	 * @param npc The {@code Npc} that sees the creature.
	 * @param creature The {@code Creature} being seen by the NPC.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			if (creature.isNpc())
			{
				switch (npc.getId())
				{
					case SOLDIER:
					case SOLDIER2:
					{
						final int creatureId = creature.getId();
						if ((creatureId == TENTACLE) || ((creatureId == TEREDOR) && !creature.asNpc().isScriptValue(2)))
						{
							addAttackDesire(npc, creature);
						}
						break;
					}
					case TENTACLE:
					{
						final int creatureId = creature.getId();
						if ((creatureId == SOLDIER) || (creatureId == SOLDIER2))
						{
							addAttackDesire(npc, creature);
						}
						break;
					}
					case TEREDOR:
					{
						if (!npc.isScriptValue(2) && ((creature.getId() == SOLDIER) || (creature.getId() == SOLDIER2)))
						{
							addAttackDesire(npc, creature);
						}
						break;
					}
				}
			}
			else if (creature.isPlayer())
			{
				switch (npc.getId())
				{
					case INVISIBLE_NPC:
					{
						final String typeParam = npc.getParameters().getString("type", "");
						if (typeParam.equals("EVENT_C"))
						{
							final Npc siegeGolem = npc.getInstanceWorld().getNpc(SIEGE_GOLEM);
							if (siegeGolem.isScriptValue(0))
							{
								siegeGolem.setScriptValue(1);
								siegeGolem.abortAttack();
								siegeGolem.abortCast();
								siegeGolem.doCast(SIEGE_GOLEM_SKILL_1.getSkill());
								world.getAliveNpcs(TEREDOR).stream().filter(n -> n.isScriptValue(1)).forEach(n -> startScriptTimer("TEREDOR_SUICIDE", 10000, n));
								startScriptTimer("CHASING_TRAJAN_TIME", 5000, npc);
								startScriptTimer("EARTHWORM_TIME", 15000, npc);
							}
						}
						else if (typeParam.equals("EVENT_B"))
						{
							cancelScriptTimer("WARNING_TIME", npc);
						}
						else if (npc.getVariables().getString("type", "").equals("PULLER"))
						{
							showOnScreenMsg(creature.asPlayer(), NpcStringId.WATCH_THE_DWARVEN_VILLAGE_LAST_STAND, ExShowScreenMessage.TOP_CENTER, 5000);
						}
						break;
					}
					case CONTROL_DARKELF_AWAKE:
					{
						startScriptTimer("OPENING_DE_SCENE", 1000, npc, creature.asPlayer());
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Handles specific logic for various timed events within the instance.<br>
	 * It executes actions like spawning NPCs, playing movies, or moving players based on the {@code event} string.
	 * @param event The unique identifier for the timer event to be processed.
	 * @param params The {@code StatSet} carrying the timer parameters.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance affected by the event.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		switch (event)
		{
			case "EARTHQUAKE":
			{
				player.sendPacket(new Earthquake(player.getLocation(), 50, 4));
				startScriptTimer("EARTHQUAKE", 10000, player);
				break;
			}
			case "END_OF_OPENING_SCENE":
			{
				player.teleToLocation(BATTLE_PORT, player.getInstanceWorld());
				startScriptTimer("SPAWN_ROGIN", 10000, player);
				break;
			}
			case "SPAWN_ROGIN":
			{
				showOnScreenMsg(player, NpcStringId.WATCH_THE_DWARVEN_VILLAGE_LAST_STAND, ExShowScreenMessage.TOP_CENTER, 5000);
				player.getInstanceWorld().spawnGroup("ROGIN").forEach(n ->
				{
					addMoveToDesire(n, ROGIN_MOVE, 23);
					n.setRunning();
				});
				break;
			}
			case "ROGIN_TALK":
			{
				switch (npc.getVariables().getInt("talkId", 0))
				{
					case 0:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.CHIEF_REPORTING_IN);
						npc.getVariables().set("talkId", 1);
						startScriptTimer("ROGIN_TALK", 2000, npc);
						break;
					}
					case 1:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.ENEMIES_ARE_APPROACHING_FORM_THE_SOUTH);
						npc.getVariables().set("talkId", 2);
						startScriptTimer("ROGIN_TALK", 2000, npc);
						final Instance instanceWorld = npc.getInstanceWorld();
						instanceWorld.getNpc(TOROCCO).broadcastSay(ChatType.NPC_GENERAL, NpcStringId.ROGIN_I_M_HERE);
						instanceWorld.getNpc(BRONK).broadcastSay(ChatType.NPC_GENERAL, NpcStringId.MM_I_SEE);
						
						// Set Bronk heading towards Rogin
						break;
					}
					case 2:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_ELDERS_HAVEN_T_BEEN_MOVED_TO_SAFETY);
						npc.getVariables().set("talkId", 3);
						startScriptTimer("ROGIN_TALK", 2000, npc);
						break;
					}
					case 3:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.MANY_RESIDENTS_STILL_HAVEN_T_LEFT_THEIR_HOMES);
						startScriptTimer("BRONK_TALK", 2000, npc.getInstanceWorld().getNpc(BRONK));
						break;
					}
				}
				break;
			}
			case "BRONK_TALK":
			{
				switch (npc.getVariables().getInt("talkId", 0))
				{
					case 0:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THANK_YOU_FOR_THE_REPORT_ROGIN);
						npc.getVariables().set("talkId", 1);
						startScriptTimer("BRONK_TALK", 2000, npc);
						npc.setHeading(17036);
						npc.broadcastPacket(new ValidateLocation(npc));
						break;
					}
					case 1:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.SOLDIERS_WE_RE_FIGHTING_A_BATTLE_THAT_CAN_T_BE_WON);
						npc.getVariables().set("talkId", 2);
						startScriptTimer("BRONK_TALK", 2000, npc);
						npc.setHeading(17036);
						npc.broadcastPacket(new ValidateLocation(npc));
						break;
					}
					case 2:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.BUT_WE_HAVE_TO_DEFEND_OUR_VILLAGE_SO_WE_RE_FIGHTING);
						npc.getVariables().set("talkId", 3);
						startScriptTimer("BRONK_TALK", 2000, npc);
						break;
					}
					case 3:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.FOR_THE_FINE_WINES_AND_TREASURES_OF_ADEN);
						npc.getVariables().set("talkId", 4);
						startScriptTimer("BRONK_TALK", 2000, npc);
						break;
					}
					case 4:
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_M_PROUD_OF_EVERY_ONE_OF);
						npc.getVariables().set("talkId", 5);
						startScriptTimer("BRONK_TALK", 2000, npc);
						break;
					}
					case 5:
					{
						npc.getInstanceWorld().spawnGroup("TENTACLE").forEach(n ->
						{
							n.getVariables().set("isLeaderKiller", true);
							addAttackDesire(n, npc);
						});
						break;
					}
				}
				break;
			}
			case "REINFORCE_SPAWN":
			{
				final Npc soldier = addSpawn(SOLDIER, npc.getLocation(), false, 0, false, npc.getInstanceId());
				soldier.getVariables().set("type", "AWAKENING_GUIDE");
				startScriptTimer("REINFORCE_SPAWN", 40000, npc);
				break;
			}
			case "ATTACK_TIME":
			{
				final List<Npc> tentacles = npc.getInstanceWorld().getAliveNpcs(TENTACLE).stream().filter(n -> n.getVariables().getBoolean("isLeaderKiller", false)).toList();
				npc.getInstanceWorld().getNpcs(DWARVES).forEach(n -> addAttackDesire(n, tentacles.get(getRandom(tentacles.size()))));
				break;
			}
			case "RUN_TIME":
			{
				npc.getInstanceWorld().getNpcs(DWARVES).forEach(n ->
				{
					n.setRunning();
					n.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(SHOUT_RUN));
					n.getAI().moveTo(DWARVES_MOVE_1);
				});
				break;
			}
			case "TEREDOR_SUICIDE":
			{
				npc.doDie(null);
				break;
			}
			case "WARNING_TIME":
			{
				final Npc invisibleNpc = addSpawn(INVISIBLE_NPC, 117100, -181088, -1272, 19956, false, 0, false, npc.getInstanceId());
				invisibleNpc.getVariables().set("type", "PULLER");
				break;
			}
			case "SECOND_PULL":
			{
				addSkillCastDesire(npc, npc.getInstanceWorld().getFirstPlayer(), PULLER_SKILL, 100000000);
				startScriptTimer("DESPAWN_PULLER", 3000, npc);
				break;
			}
			case "DESPAWN_PULLER":
			{
				npc.deleteMe();
				break;
			}
			case "CHASING_TRAJAN_TIME":
			{
				final Npc teredor = addSpawn(npc, TEREDOR, 116016, -179503, -1040, 58208, false, 0, false, npc.getInstanceId());
				teredor.setScriptValue(2);
				break;
			}
			case "EARTHWORM_TIME":
			{
				addSpawn(npc, TEREDOR_TRANSPARENT, 116511, -178729, -1176, 58208, false, 0, false, npc.getInstanceId());
				break;
			}
			case "ENTER_EVENT":
			{
				npc.setTarget(npc);
				npc.doCast(TRASKEN_SKILL_1.getSkill());
				npc.getInstanceWorld().getFirstPlayer().sendPacket(new Earthquake(npc.getLocation(), 50, 4));
				startScriptTimer("TRASKEN_UNEQUIP", 2000, npc);
				break;
			}
			case "TRASKEN_UNEQUIP":
			{
				npc.setLHandId(0);
				break;
			}
			case "PC_TEL_TIME":
			{
				player.sendPacket(new OnEventTrigger(FIRE_IN_DWARVEN_VILLAGE, false));
				cancelScriptTimer("EARTHQUAKE", player);
				player.teleToLocation(DE_VILLAGE_START, player.getInstanceWorld());
				break;
			}
			case "TIMER_ID_OP_SCEN_END":
			{
				npc.broadcastEvent("SCE_J4D_DARK_ELF_START", 8000, null);
				startScriptTimer("TIMER_ID_END", 60000, npc, player);
				break;
			}
			case "TIMER_ID_END":
			{
				playMovie(player, Movie.SC_AWAKENING_OPENING_F);
				startScriptTimer("TIMER_ID_FINAL_ED_SCEN_END", 40000, npc, player);
				break;
			}
			case "TIMER_ID_FINAL_ED_SCEN_END":
			{
				// myself->SetOneTimeQuestFlag(myself->c_ai0, 10491, 1);
				finishInstance(player, 0);
				player.sendPacket(new TutorialShowHtml(getHtm(player, "calltochange_end.htm")));
				break;
			}
			case "OPENING_DE_SCENE":
			{
				playMovie(player, Movie.SC_AWAKENING_OPENING_D);
				startScriptTimer("TIMER_ID_OP_SCEN_END", 25000, npc, player);
				break;
			}
			case "OPENING_SCENE":
			{
				params.getObject("instance", Instance.class).getPlayers().forEach(p ->
				{
					p.sendPacket(new OnEventTrigger(FIRE_IN_DWARVEN_VILLAGE, true));
					playMovie(p, Movie.SC_AWAKENING_OPENING);
					startScriptTimer("EARTHQUAKE", 10000, p);
					startScriptTimer("END_OF_OPENING_SCENE", 32000, p);
				});
				break;
			}
			case "DESPAWN_AWAKENING_GUIDE":
			{
				npc.deleteMe();
				break;
			}
			case "TIMER_ID_DIE":
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(SACRIFICED_DARK_ELF_SUICIDE_MESSAGES));
				npc.doDie(npc);
				DecayTaskManager.getInstance().cancel(npc);
				break;
			}
		}
	}
	
	/**
	 * This method is called when a new instance is created.<br>
	 * It initializes the opening scene for all players in the instance.<br>
	 * It triggers specific movies and starts several timers.
	 * @param instance The {@code Instance} that was just created.
	 * @param player The {@code Player} who triggered the creation.
	 */
	@Override
	public void onInstanceCreated(Instance instance, Player player)
	{
		final StatSet params = new StatSet();
		params.set("instance", instance);
		startScriptTimer("OPENING_SCENE", params, 1000, null, player);
	}
	
	/**
	 * This method is called when an {@code Npc} finishes its movement.<br>
	 * It updates the next move destination or triggers specific actions based on the current location.<br>
	 * For example, it handles pathing for dwarves and manages timers or dialogue for other NPCs.
	 * @param npc The {@code Npc} that finished moving.
	 */
	@Override
	public void onMoveFinished(Npc npc)
	{
		final int npcId = npc.getId();
		if (ArrayUtil.contains(DWARVES, npcId))
		{
			final int x = npc.getX();
			final int y = npc.getY();
			if ((x == DWARVES_MOVE_1.getX()) && (y == DWARVES_MOVE_1.getY()))
			{
				addMoveToDesire(npc, DWARVES_MOVE_2, 23);
			}
			else if ((x == DWARVES_MOVE_2.getX()) && (y == DWARVES_MOVE_2.getY()))
			{
				addMoveToDesire(npc, DWARVES_MOVE_3, 23);
			}
			else if ((x == DWARVES_MOVE_3.getX()) && (y == DWARVES_MOVE_3.getY()))
			{
				addMoveToDesire(npc, getRandomEntry(DWARVES_MOVE_RANDOM), 23);
			}
		}
		
		switch (npcId)
		{
			case ROGIN:
			{
				if ((npc.getX() == ROGIN_MOVE.getX()) && (npc.getY() == ROGIN_MOVE.getY()))
				{
					startScriptTimer("ROGIN_TALK", 3000, npc);
				}
				break;
			}
			case SOLDIER:
			{
				switch (npc.getVariables().getString("type", ""))
				{
					case "AWAKENING_GUIDE":
					{
						final int x = npc.getX();
						final int y = npc.getY();
						if ((x == AWAKENING_GUIDE_MOVE_1.getX()) && (y == AWAKENING_GUIDE_MOVE_1.getY()))
						{
							addMoveToDesire(npc, AWAKENING_GUIDE_MOVE_2, 23);
						}
						else if ((x == AWAKENING_GUIDE_MOVE_2.getX()) && (y == AWAKENING_GUIDE_MOVE_2.getY()))
						{
							addMoveToDesire(npc, AWAKENING_GUIDE_MOVE_3, 23);
						}
						else if ((x == AWAKENING_GUIDE_MOVE_3.getX()) && (y == AWAKENING_GUIDE_MOVE_3.getY()))
						{
							addMoveToDesire(npc, AWAKENING_GUIDE_MOVE_4, 23);
						}
						else if ((x == AWAKENING_GUIDE_MOVE_4.getX()) && (y == AWAKENING_GUIDE_MOVE_4.getY()))
						{
							addMoveToDesire(npc, AWAKENING_GUIDE_MOVE_5, 23);
						}
						else if ((x == AWAKENING_GUIDE_MOVE_5.getX()) && (y == AWAKENING_GUIDE_MOVE_5.getY()))
						{
							startScriptTimer("DESPAWN_AWAKENING_GUIDE", 1000, npc);
						}
						break;
					}
				}
				break;
			}
			case WIRPHY:
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HELP_ME_3);
				npc.getInstanceWorld().getAliveNpcs(TEREDOR).stream().filter(n -> n.isScriptValue(2)).forEach(n -> addAttackDesire(n, npc));
				break;
			}
			case SILVERA:
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_VE_GOT_A_MONSTER_ON_MY_TAIL);
				break;
			}
		}
	}
	
	/**
	 * Handles logic when a creature is attacked within the instance.<br>
	 * This method checks if the attacker is an {@code Npc} and updates attack counters.<br>
	 * It triggers specific death conditions or spawns based on the target {@code Npc} ID.
	 * @param event The {@code OnCreatureAttacked} event containing the attacker and target.
	 */
	private void onCreatureAttacked(OnCreatureAttacked event)
	{
		final Instance world = event.getTarget().getInstanceWorld();
		if (isInInstance(world) && !event.getAttacker().isPlayable())
		{
			final Npc npc = event.getTarget().asNpc();
			final Npc attacker = event.getAttacker().asNpc();
			final int npcId = npc.getId();
			if (ArrayUtil.contains(DWARVES, npcId))
			{
				final int attackCount = npc.getVariables().getInt("attackCount", 0) + 1;
				if (attackCount == 10)
				{
					npc.doDie(attacker);
				}
				else
				{
					npc.getVariables().set("attackCount", attackCount);
				}
			}
			
			switch (npcId)
			{
				case BRONK:
				{
					npc.doDie(attacker);
					break;
				}
				case SOLDIER:
				case SOLDIER2:
				{
					final int attackCount = npc.getVariables().getInt("attackCount", 0) + 1;
					if (attackCount == 10)
					{
						npc.doDie(attacker);
						addSpawn(npc.getSummoner().asNpc(), SOLDIER, npc.getLocation(), true, world.getId());
					}
					else
					{
						npc.getVariables().set("attackCount", attackCount);
					}
					break;
				}
				case TENTACLE:
				{
					final int attackCount = npc.getVariables().getInt("attackCount", 0) + 1;
					final boolean isBronKiller = npc.getVariables().getBoolean("isLeaderKiller", false);
					final int killCount = isBronKiller ? 5 : 20;
					if (attackCount == killCount)
					{
						npc.doDie(attacker);
						if (!isBronKiller)
						{
							addSpawn(npc.getSummoner().asNpc(), npcId, npc.getLocation(), true, world.getId());
						}
					}
					else
					{
						npc.getVariables().set("attackCount", attackCount);
						addAttackDesire(npc, attacker);
					}
					break;
				}
				case TEREDOR:
				{
					if (npc.isScriptValue(0))
					{
						final int attackCount = npc.getVariables().getInt("attackCount", 0) + 1;
						if (attackCount == 20)
						{
							npc.doDie(attacker);
							addSpawn(npc.getSummoner().asNpc(), npcId, npc.getLocation(), true, world.getId());
						}
						else
						{
							npc.getVariables().set("attackCount", attackCount);
							addAttackDesire(npc, attacker);
						}
					}
					else if (npc.isScriptValue(2))
					{
						final int attackCount = npc.getVariables().getInt("attackCount", 0) + 1;
						if ((attackCount == 80) || (attacker.getId() == SIEGE_GOLEM))
						{
							npc.doDie(attacker);
							final Npc golem = world.getNpc(SIEGE_GOLEM);
							golem.abortAttack();
							golem.abortCast();
							world.getNpc(SIEGE_GOLEM).getAI().moveTo(GOLEM_MOVE);
						}
						
						addAttackDesire(npc, attacker);
					}
					break;
				}
				case SIEGE_GOLEM:
				{
					if (npc.isScriptValue(0))
					{
						addSkillCastDesire(npc, attacker, SIEGE_GOLEM_SKILL_2, 1000000);
					}
					break;
				}
				case WIRPHY:
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.NO_WAY_2);
					npc.doDie(null);
					attacker.doAutoAttack(world.getNpc(SILVERA));
					break;
				}
				case SILVERA:
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.MY_GOD);
					npc.doDie(null);
					world.getNpc(SIEGE_GOLEM).doAutoAttack(attacker);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles the logic that occurs when a creature dies.<br>
	 * This method checks if specific NPCs like {@code BRONK} or {@code SILVERA} were killed.<br>
	 * It triggers dialogue broadcasts and starts timers based on which NPC died.
	 * @param event The {@code OnCreatureDeath} event containing the target creature.
	 */
	private void onCreatureKill(OnCreatureDeath event)
	{
		final Npc npc = event.getTarget().asNpc();
		final int npcId = npc.getId();
		if (npcId == BRONK)
		{
			for (Npc dwarf : npc.getInstanceWorld().getNpcs(DWARVES))
			{
				if (dwarf.getId() == ROGIN)
				{
					dwarf.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.CHIEF_2);
				}
				else
				{
					dwarf.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(SHOUT_BRONK_DEATH));
				}
			}
			
			npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.UGH_IF_I_SEE_YOU_IN_THE_SPIRIT_WORLD_FIRST_ROUND_IS_ON_ME);
			startScriptTimer("ATTACK_TIME", 1000, npc);
			startScriptTimer("RUN_TIME", 10000, npc);
		}
		else if (npcId == SILVERA)
		{
			npc.getInstanceWorld().getNpcs(DWARVES).forEach(n -> n.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(SHOUT_SILVERA_DEATH)));
		}
	}
	
	/**
	 * This method handles logic that occurs after a spell is finished.<br>
	 * It triggers specific behaviors for different {@code Npc} types based on the {@code Skill} used.<br>
	 * The behavior varies depending on whether the NPC is a siege golem, an invisible NPC, or other entities.
	 * @param npc The {@code Npc} that performed the action.
	 * @param player The {@code Player} who cast the spell.
	 * @param skill The {@code Skill} object representing the finished spell.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		switch (npc.getId())
		{
			case SIEGE_GOLEM:
			{
				if (skill.getId() == SIEGE_GOLEM_SKILL_1.getSkillId())
				{
					npc.setRunning();
					npc.getAI().moveTo(GOLEM_MOVE);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final String type = npc.getVariables().getString("type", "");
				if (type.equals("PULLER") && (skill.getId() == PULLER_SKILL.getSkillId()) && npc.isScriptValue(0))
				{
					npc.teleToLocation(PULLER_TELEPORT, npc.getInstanceWorld());
					npc.setScriptValue(1);
					startScriptTimer("SECOND_PULL", 2000, npc);
				}
				else if (type.equals("BOUNCER") && (skill.getId() == BOUNCER_SKILL.getSkillId()))
				{
					npc.deleteMe();
				}
				break;
			}
			case TEREDOR_TRANSPARENT:
			{
				if (skill.getId() == TEREDOR_TRANSPARENT_SKILL.getSkillId())
				{
					final Npc invisibleNpc = addSpawn(npc, INVISIBLE_NPC, npc.getLocation(), false, npc.getInstanceId());
					invisibleNpc.getVariables().set("type", "BOUNCER");
					addSpawn(npc, EARTH_WYRM_TRASKEN, npc.getLocation(), false, npc.getInstanceId());
					npc.deleteMe();
				}
				break;
			}
			case EARTH_WYRM_TRASKEN:
			{
				if (skill.getId() == TRASKEN_SKILL_1.getSkillId())
				{
					final Instance world = npc.getInstanceWorld();
					playMovie(world.getFirstPlayer(), Movie.SC_AWAKENING_OPENING_C);
					npc.setTarget(world.getNpc(SIEGE_GOLEM));
					npc.doCast(TRASKEN_SKILL_2.getSkill());
					startScriptTimer("PC_TEL_TIME", 23000, npc, world.getFirstPlayer());
				}
				else if (skill.getId() == TRASKEN_SKILL_2.getSkillId())
				{
					if (npc.isScriptValue(0))
					{
						npc.getInstanceWorld().getNpc(SIEGE_GOLEM).doDie(npc);
						final Npc invisibleNpc = addSpawn(npc, INVISIBLE_NPC, npc.getLocation(), false, npc.getInstanceId());
						invisibleNpc.getVariables().set("type", "BOUNCER");
					}
					
					npc.setTarget(npc);
					npc.doCast(TRASKEN_SKILL_4.getSkill());
				}
				else if (skill.getId() == TRASKEN_SKILL_4.getSkillId())
				{
					npc.setTarget(npc);
					npc.doCast(TRASKEN_SKILL_3.getSkill());
					if (npc.isScriptValue(0))
					{
						final Npc invisibleNpc = addSpawn(npc, INVISIBLE_NPC, npc.getLocation(), false, npc.getInstanceId());
						invisibleNpc.getVariables().set("type", "BOUNCER");
						npc.setScriptValue(1);
					}
				}
				else if (skill.getId() == TRASKEN_SKILL_3.getSkillId())
				{
					npc.setTarget(npc);
					npc.doCast(TRASKEN_SKILL_2.getSkill());
				}
				break;
			}
			case SWOOP_CANNON:
			{
				npc.setTarget(npc);
				npc.doCast(SWOOP_CANNON_SKILL.getSkill());
				break;
			}
		}
	}
	
	/**
	 * Handles specific events received by an {@code Npc}.<br>
	 * This method checks for the {@code SCE_J4D_DARK_ELF_START} event.<br>
	 * If triggered inside a valid instance, it starts a random timer.
	 * @param event The name of the event being processed.
	 * @param sender The {@code Npc} that sent the event.
	 * @param receiver The {@code Npc} receiving the event.
	 * @param reference The {@code WorldObject} associated with the event.
	 * @return The result of the superclass method call.
	 */
	@Override
	public String onEventReceived(String event, Npc sender, Npc receiver, WorldObject reference)
	{
		final Instance instance = receiver.getInstanceWorld();
		if (isInInstance(instance) && event.equals("SCE_J4D_DARK_ELF_START"))
		{
			startScriptTimer("TIMER_ID_DIE", getRandom(60000) + 5000, receiver);
		}
		
		return super.onEventReceived(event, sender, receiver, reference);
	}
	
	/**
	 * This method handles the logic when a player attempts to change their class.<br>
	 * It triggers the entry into the instance for the player involved in the event.
	 * @param event The {@code OnPlayerCallToChangeClass} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_CALL_TO_CHANGE_CLASS)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerCallToChangeClass(OnPlayerCallToChangeClass event)
	{
		enterInstance(event.getPlayer(), null, TEMPLATE_ID);
	}
	
	/**
	 * This method handles logic when a player logs into the instance.<br>
	 * It checks if the player is eligible for a class change tutorial.<br>
	 * If requirements are met, it sends a packet to prompt the player to change classes.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		final PlayerClass playerClass = player.getPlayerClass();
		
		if ((player.getLevel() > 84) && player.isInCategory(CategoryType.FOURTH_CLASS_GROUP) && !player.isSubClassActive() && (playerClass != PlayerClass.JUDICATOR) && (player.getRace() != Race.ERTHEIA))
		{
			for (PlayerClass newClass : playerClass.getNextClasses())
			{
				player.sendPacket(new ExCallToChangeClass(newClass.getId(), false));
				showOnScreenMsg(player, NpcStringId.FREE_THE_GIANT_FROM_HIS_IMPRISONMENT_AND_AWAKEN_YOUR_TRUE_POWER, ExShowScreenMessage.TOP_CENTER, 5000);
			}
		}
	}
	
	/**
	 * This method handles logic when a player's level changes.<br>
	 * It checks if the player meets specific requirements to trigger a class change prompt.<br>
	 * If conditions are met, it sends a packet and displays a message on the screen.
	 * @param event The {@code OnPlayerLevelChanged} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LEVEL_CHANGED)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		if ((player.getLevel() > 84) && player.isInCategory(CategoryType.FOURTH_CLASS_GROUP) && !player.isSubClassActive() && (player.getPlayerClass() != PlayerClass.JUDICATOR) && (player.getRace() != Race.ERTHEIA))
		{
			for (PlayerClass newClass : player.getPlayerClass().getNextClasses())
			{
				player.sendPacket(new ExCallToChangeClass(newClass.getId(), false));
				showOnScreenMsg(player, NpcStringId.FREE_THE_GIANT_FROM_HIS_IMPRISONMENT_AND_AWAKEN_YOUR_TRUE_POWER, ExShowScreenMessage.TOP_CENTER, 5000);
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code MemoryOfDisaster} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new MemoryOfDisaster();
	}
}
