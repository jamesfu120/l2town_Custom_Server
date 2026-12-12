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
package instances.PailakaInjuredDragon;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.entity.zone.type.TeleportZone;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnAttackableFactionCall;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.SpecialCamera;
import org.l2jmobius.gameserver.util.ArrayUtil;

import quests.Q00144_PailakaInjuredDragon.Q00144_PailakaInjuredDragon;

/**
 * Defines the instance zone for the Pailaka (Varka Silenos Barracks) area.<br>
 * This class handles the specific logic and scripts required for this instance.
 * @author Sdw
 */
public class PailakaInjuredDragon extends InstanceScript
{
	// NPCs
	private static final int KETRA_ORC_SHAMAN = 32499;
	private static final int KETRA_ORC_INTELLIGENCE_OFFICIER = 32509;
	private static final int KETRA_ORC_SUPPORTER = 32512;
	private static final int LATANA = 18660;
	private static final int DRAGON_CAMERA_1 = 18603;
	private static final int DRAGON_CAMERA_2 = 18604;
	private static final int DRAGON_TARGET = 18605;
	private static final int LATANA_SKILL_USE = 18661;
	private static final int TELEPORT_TRAP = 18663;
	// @formatter:off
	private static final int[] WARRIORS =
	{
		18635, 18636, 18638,
		18642, 18646, 18649,
		18650, 18653, 18654,
		18655, 18657,
	};
	private static final int[] WIZARDS =
	{
		18639, 18640, 18641,
		18644, 18645, 18648,
		18652, 18656, 18658,
		18659,
	};
	private static final int[] ANIMALS =
	{
		18637, 18643,
		18647, 18651,
	};
	
	// Skills
	private static final SkillHolder ULTIMATE_DEFENCE = new SkillHolder(5044, 3);
	private static final SkillHolder HEAL = new SkillHolder(4065, 7);
	private static final SkillHolder ELECTRIC_FLAME = new SkillHolder(5715, 1);
	private static final SkillHolder STUN = new SkillHolder(5716, 1);
	private static final SkillHolder FIRE_BREATH = new SkillHolder(5717, 1);
	private static final SkillHolder ANGER = new SkillHolder(5719, 1);
	private static final SkillHolder RISE_OF_LATANA = new SkillHolder(5759, 1);
	private static final int[] REJECTED_SKILLS =
	{
		28, 680, 51,
		511, 15, 254,
		1069, 1097, 1042,
		1072, 1170, 352,
		358, 1394, 695,
		115, 1083, 1160,
		1164, 1201, 1206,
		1222, 1223, 1224,
		1092, 65, 106,
		122, 127, 1049,
		1064, 1071, 1074,
		1169, 1263, 1269,
		352, 353, 1336,
		1337, 1338, 1358,
		1359, 402, 403,
		412, 1386, 1394,
		1396, 485, 501,
		1445, 1446, 1447,
		522, 531, 1481,
		1482, 1483, 1484,
		1485, 1486, 695,
		696, 716, 775,
		1511, 792, 1524,
		1529,
	};
	// @formatter:on
	
	// Items
	private static final int PAILAKA_INSTANT_SHIELD = 13032;
	private static final int QUICK_HEALING_POTION = 13033;
	private static final int WEAPON_UPGRADE_STAGE_1 = 13056;
	private static final int WEAPON_UPGRADE_STAGE_2 = 13057;
	
	// Misc
	private static final int TEMPLATE_ID = 45;
	
	/**
	 * Initializes the {@code PailakaInjuredDragon} instance script.<br>
	 * This constructor sets up the starting NPCs and interaction rules.<br>
	 * It defines which factions are attackable or visible within the zone.
	 */
	public PailakaInjuredDragon()
	{
		super(TEMPLATE_ID);
		addStartNpc(KETRA_ORC_SHAMAN);
		addTalkId(KETRA_ORC_SHAMAN, KETRA_ORC_INTELLIGENCE_OFFICIER);
		addAttackId(WARRIORS);
		addAttackId(WIZARDS);
		addAttackId(LATANA);
		addSpawnId(TELEPORT_TRAP, DRAGON_TARGET, LATANA_SKILL_USE, DRAGON_CAMERA_2);
		addSpawnId(WIZARDS);
		addCreatureSeeId(WIZARDS);
		addCreatureSeeId(LATANA);
		addKillId(ANIMALS);
		addKillId(LATANA);
	}
	
	/**
	 * Handles specific events for the Pailaka Injured Dragon instance.<br>
	 * This method processes logic for entering, re-entering, and exiting the instance.<br>
	 * It updates the quest state and returns the corresponding HTML text file.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the instance.
	 * @return The path to the HTML text file or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = player.getQuestState(Q00144_PailakaInjuredDragon.class.getSimpleName());
		if (qs != null)
		{
			switch (event)
			{
				case "enterInstance":
				{
					enterInstance(player, npc, TEMPLATE_ID);
					qs.setCond(2, true);
					htmltext = "32499-01.html";
					break;
				}
				case "reEnterInstance":
				{
					enterInstance(player, npc, TEMPLATE_ID);
					htmltext = "32499-02.html";
					break;
				}
				case "exitInstance":
				{
					finishInstance(player, 0);
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles periodic events for the Pailaka Injured Dragon instance.<br>
	 * This method processes various logic such as skill casting, camera movements, and spawning rewards based on the event name.
	 * @param event The unique identifier for the timer event to execute.
	 * @param npc The {@code Npc} instance that is triggering the timer event.
	 * @param player The {@code Player} instance associated with the current action.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			switch (event)
			{
				case "SET_VISIBLE":
				{
					if (!npc.getVariables().getBoolean("visible", false))
					{
						npc.setInvisible(false);
						npc.getVariables().set("visible", true);
						startScriptTimer("CAST_SKILL", 5000, npc, player);
					}
					break;
				}
				case "CAST_SKILL":
				{
					final SkillHolder holder = npc.getParameters().getSkillHolder(getRandomBoolean() ? "Skill01_ID" : "Skill02_ID");
					if (holder != null)
					{
						addSkillCastDesire(npc, player, holder, 500000);
					}
					
					startScriptTimer("CAST_SKILL", 10000, npc, player);
					break;
				}
				case "LOOK_NEIGHBOR":
				{
					World.forEachVisibleObjectInRange(npc, Npc.class, HEAL.getSkill().getCastRange(), npcs ->
					{
						if ((npcs.getCurrentHpPercent() < 70) && (getRandom(100) < 10))
						{
							addSkillCastDesire(npc, npcs, HEAL, 1000000);
						}
					});
					startScriptTimer("LOOK_NEIGHBOR", 5000, npc);
					break;
				}
				case "CHECK_FOR_DROP":
				{
					if (world.getNpcsOfGroup(npc.getParameters().getString("control_maker"), n -> !n.isDead()).isEmpty())
					{
						final ZoneType zone = ZoneManager.getInstance().getZoneByName(npc.getParameters().getString("AreaName"), TeleportZone.class);
						if (zone != null)
						{
							zone.setEnabled(false, world.getId());
						}
						
						npc.dropItem(world.getFirstPlayer(), PAILAKA_INSTANT_SHIELD, getRandom(10) + 1);
						npc.dropItem(world.getFirstPlayer(), QUICK_HEALING_POTION, getRandom(10) + 1);
						switch (npc.getParameters().getInt("GM_ID", 0))
						{
							case 2316001:
							case 2316002:
							case 2316003:
							{
								if ((world.getParameters().getInt("2316001", 0) == 1) && (world.getParameters().getInt("2316002", 0) == 1) && (world.getParameters().getInt("2316003", 0) == 1))
								{
									giveItems(world.getFirstPlayer(), WEAPON_UPGRADE_STAGE_1, 1, true);
									world.getParameters().set(npc.getParameters().getString("GM_ID"), 0);
								}
								break;
							}
							case 2316007:
							case 2316008:
							{
								if ((world.getParameters().getInt("2316007", 0) == 1) && (world.getParameters().getInt("2316008", 0) == 1))
								{
									giveItems(world.getFirstPlayer(), WEAPON_UPGRADE_STAGE_2, 1, true);
									world.getParameters().set(npc.getParameters().getString("GM_ID"), 0);
								}
								break;
							}
						}
						
						npc.deleteMe();
					}
					else
					{
						startScriptTimer("CHECK_FOR_DROP", 2000, npc);
					}
					break;
				}
				case "SCE_RATANA_CAMERA_START_1":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 600, 200, 5, 0, 15000, 10000, -10, 8, 1, 1, 1));
					startScriptTimer("SCE_RATANA_CAMERA_START_1_1", 2000, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_1_1":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 400, 200, 5, 4000, 15000, 10000, -10, 8, 1, 1, 0));
					startScriptTimer("SCE_RATANA_CAMERA_START_1_2", 4000, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_1_2":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 300, 195, 4, 1500, 15000, 10000, -5, 10, 1, 1, 0));
					startScriptTimer("SCE_RATANA_CAMERA_START_1_3", 1700, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_1_3":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 130, 2, 5, 0, 15000, 10000, 0, 0, 1, 0, 1));
					startScriptTimer("SCE_RATANA_CAMERA_START_1_4", 2000, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_1_4":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 220, 0, 4, 800, 15000, 10000, 5, 10, 1, 0, 0));
					startScriptTimer("SCE_RATANA_CAMERA_START_1_5", 2000, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_1_5":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 250, 185, 5, 4000, 15000, 10000, -5, 10, 1, 1, 0));
					startScriptTimer("SCE_RATANA_CAMERA_START_1_6", 4000, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_1_6":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 200, 0, 5, 2000, 15000, 10000, 0, 25, 1, 0, 0));
					startScriptTimer("SCE_RATANA_CAMERA_START_1_7", 4530, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_1_7":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 300, -3, 5, 3500, 15000, 6000, 0, 6, 1, 0, 0));
					startScriptTimer("SUICIDE_DRAGON", 10000, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_2":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 250, 0, 6, 0, 15000, 10000, 2, 0, 1, 0, 1));
					startScriptTimer("SCE_RATANA_CAMERA_START_2_1", 2000, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_2_1":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 230, 0, 5, 2000, 15000, 10000, 0, 0, 1, 0, 0));
					startScriptTimer("SCE_RATANA_CAMERA_START_2_2", 2500, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_2_2":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 180, 175, 2, 1500, 15000, 10000, 0, 10, 1, 1, 0));
					startScriptTimer("SCE_RATANA_CAMERA_START_2_3", 1500, npc, player);
					break;
				}
				case "SCE_RATANA_CAMERA_START_2_3":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 300, 180, 5, 1500, 15000, 3000, 0, 6, 1, 1, 0));
					startScriptTimer("SUICIDE_DRAGON", 3000, npc, player);
					break;
				}
				case "SUICIDE_DRAGON":
				{
					npc.deleteMe();
					break;
				}
				case "LATANA_ANGER_RESET":
				{
					npc.setScriptValue(0);
					break;
				}
				case "SPAWN_DRAGON_TARGET":
				{
					addSpawn(npc, DRAGON_TARGET, 105465, -41817, -1768, 0, false, 0, false, world.getId());
					startScriptTimer("SOCIAL_ACTION", 3000, npc, player);
					break;
				}
				case "SOCIAL_ACTION":
				{
					npc.broadcastSocialAction(0);
					startScriptTimer("DISPLAY_SKILL", 3000, npc, player);
					break;
				}
				case "DISPLAY_SKILL":
				{
					final Npc target = world.getNpc(DRAGON_TARGET);
					if (target != null)
					{
						addSkillCastDesire(npc, target, RISE_OF_LATANA, 5000);
					}
					
					startScriptTimer("LATANA_CAST", 9700, npc, player);
					break;
				}
				case "LATANA_CAST":
				{
					final Npc target = world.getNpc(DRAGON_TARGET);
					if (target != null)
					{
						addSkillCastDesire(npc, target, STUN, 5000);
					}
					
					startScriptTimer("ATTACK", 11030, npc, player);
					break;
				}
				case "ATTACK":
				{
					if (npc.calculateDistance2D(player) < 100)
					{
						if (getRandom(100) < 30)
						{
							addSkillCastDesire(npc, player, ELECTRIC_FLAME, 500000);
						}
						else
						{
							addAttackDesire(npc, player);
						}
					}
					else if (getRandomBoolean())
					{
						addSpawn(npc, LATANA_SKILL_USE, player.getLocation(), false, world.getId());
					}
					else
					{
						addSkillCastDesire(npc, player, FIRE_BREATH, 500000);
					}
					
					startScriptTimer("ATTACK", 6000, npc, player);
					break;
				}
				case "SPAWN_DRAGON_TARGET2":
				{
					addSpawn(npc, DRAGON_TARGET, 105465, -41817, -1768, 0, false, 0, false, world.getId());
					startScriptTimer("SOCIAL_ACTION", 3000, npc, player);
					break;
				}
				case "LATANA_ATTACK":
				{
					addSkillCastDesire(npc, npc, ELECTRIC_FLAME, 50000);
					startScriptTimer("LATANA_CAST", 3000, npc, player);
					break;
				}
				case "SPAWN_REWARD_NPC":
				{
					addSpawn(npc, KETRA_ORC_SUPPORTER, npc.getLocation(), false, world.getId());
					npc.deleteMe();
					break;
				}
				case "DRAGON_CAMERA_2_1":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 350, 200, 5, 5600, 15000, 10000, -15, 10, 1, 1, 0));
					startScriptTimer("DRAGON_CAMERA_2_2", 5600, npc);
					break;
				}
				case "DRAGON_CAMERA_2_2":
				{
					npc.broadcastPacket(new SpecialCamera(npc, 360, 200, 5, 1000, 15000, 2000, -15, 10, 1, 1, 0));
					startScriptTimer("SUICIDE", 10000, npc);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is spawned in the instance.<br>
	 * It sets specific parameters and timers based on the NPC ID.<br>
	 * This method manages special behaviors like camera effects and skill desires.
	 * @param npc The {@code Npc} that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			final int npcId = npc.getId();
			switch (npcId)
			{
				case TELEPORT_TRAP:
				{
					world.getParameters().set(npc.getParameters().getString("GM_ID"), 1);
					startScriptTimer("CHECK_FOR_DROP", 2000, npc);
					break;
				}
				case DRAGON_TARGET:
				{
					startScriptTimer("SUICIDE", 60000, npc);
					break;
				}
				case LATANA_SKILL_USE:
				{
					final Npc latana = world.getNpc(LATANA);
					final Player player = world.getFirstPlayer();
					if ((latana != null) && (player != null) && (latana.calculateDistance2D(player) <= 900))
					{
						addSkillCastDesire(npc, player, STUN, 500000);
					}
					
					startScriptTimer("SUICIDE", 5000, npc);
					break;
				}
				case DRAGON_CAMERA_2:
				{
					npc.broadcastPacket(new SpecialCamera(npc, 450, 200, 3, 0, 15000, 10000, -15, 20, 1, 1, 1));
					startScriptTimer("DRAGON_CAMERA_2_1", 100, npc);
					break;
				}
				default:
				{
					if (ArrayUtil.contains(WIZARDS, npcId))
					{
						npc.setInvisible(true);
						startScriptTimer("LOOK_NEIGHBOR", 1000, npc);
					}
					break;
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method checks if the interaction occurs within an instance.<br>
	 * It triggers specific quest events or visibility changes based on the NPC type.
	 * @param npc The {@code Npc} that performs the seeing action.
	 * @param creature The {@code Creature} that is being seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			final int npcId = npc.getId();
			if (ArrayUtil.contains(WIZARDS, npcId))
			{
				if (creature.isPlayer() && npc.isScriptValue(0))
				{
					npc.setScriptValue(1);
					startScriptTimer("SET_VISIBLE", 1000, npc, creature.asPlayer());
				}
			}
			else if ((npcId == LATANA) && !npc.getVariables().getBoolean("creatureSeen", false) && creature.isPlayer())
			{
				final Player player = creature.asPlayer();
				final QuestState qs = player.getQuestState(Q00144_PailakaInjuredDragon.class.getSimpleName());
				if (qs != null)
				{
					if (qs.getCond() == 4)
					{
						startScriptTimer("SPAWN_REWARD_NPC", 1000, npc, player);
						npc.setScriptValue(1);
					}
					else
					{
						playSound(player, QuestSound.BS08_A);
						startScriptTimer("SPAWN_DRAGON_TARGET", 1000, npc, player);
						startScriptTimer("SCE_RATANA_CAMERA_START_1", 10, world.getNpc(DRAGON_CAMERA_1), player);
						npc.getVariables().set("creatureSeen", true);
					}
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * It checks for specific conditions to trigger defensive skills or special quest events.<br>
	 * This method manages behaviors for different NPC types within the instance.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used for the attack, can be {@code null}.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			final int npcId = npc.getId();
			if (ArrayUtil.contains(WARRIORS, npcId) || ArrayUtil.contains(WIZARDS, npcId))
			{
				final int longRangeGuardRate = npc.getParameters().getInt("LongRangeGuardRate", -1);
				if ((longRangeGuardRate != -1) && ((skill != null) && !ArrayUtil.contains(REJECTED_SKILLS, skill.getId())))
				{
					if (npc.calculateDistance2D(attacker) > 150)
					{
						if ((npc.getEffectList().getFirstBuffInfoByAbnormalType(AbnormalType.PD_UP_SPECIAL) == null) && (getRandom(100) < longRangeGuardRate))
						{
							addSkillCastDesire(npc, npc, ULTIMATE_DEFENCE.getSkill(), 1000000000);
						}
					}
					else
					{
						npc.getEffectList().stopEffects(AbnormalType.PD_UP_SPECIAL);
					}
				}
				
				if (ArrayUtil.contains(WARRIORS, npcId))
				{
					if (npc.calculateDistance2D(attacker) < 40)
					{
						addAttackPlayerDesire(npc, attacker, 1000);
					}
					else if (getRandom(100) < 33)
					{
						final SkillHolder holder = npc.getParameters().getSkillHolder(getRandomBoolean() ? "Skill01_ID" : "Skill02_ID");
						if (holder != null)
						{
							addSkillCastDesire(npc, attacker, holder, 500000);
						}
					}
				}
			}
			else if ((npcId == LATANA))
			{
				if (!npc.getVariables().getBoolean("creatureSeen", false))
				{
					final QuestState qs = attacker.getQuestState(Q00144_PailakaInjuredDragon.class.getSimpleName());
					if (qs != null)
					{
						if (qs.getCond() == 4)
						{
							startScriptTimer("SPAWN_REWARD_NPC", 1000, npc, attacker);
							npc.setScriptValue(1);
						}
						else
						{
							playSound(attacker, QuestSound.BS08_A);
							startScriptTimer("SPAWN_DRAGON_TARGET2", 1000, npc, attacker);
							startScriptTimer("SCE_RATANA_CAMERA_START_2", 10, world.getNpc(DRAGON_CAMERA_1), attacker);
							npc.getVariables().set("creatureSeen", true);
						}
					}
				}
				
				if ((npc.getCurrentHpPercent() < 30) && npc.isScriptValue(0))
				{
					addSkillCastDesire(npc, npc, ANGER, 50000000);
					npc.setScriptValue(1);
					startScriptTimer("LATANA_ANGER_RESET", 120000, npc, attacker);
				}
			}
		}
	}
	
	// @formatter:off
	/**
	 * Handles logic when an NPC is called by an attackable faction.<br>
	 * This method checks the distance between the {@code Npc} and the {@code Player}.<br>
	 * It may increase the desire to attack or trigger a skill cast based on random chance.
	 * @param event The {@code OnAttackableFactionCall} event containing the NPC and attacker data.
	 */
	@RegisterEvent(EventType.ON_ATTACKABLE_FACTION_CALL)
	@RegisterType(ListenerRegisterType.NPC)
	@Id({18635,18636,18638,18642,18646,18649,18650,18653,18654,18655,18657})
	// @formatter:on
	public void onAttackableFactionCall(OnAttackableFactionCall event)
	{
		final Npc npc = event.getNpc();
		final Player attacker = event.getAttacker();
		if (npc.calculateDistance2D(attacker) < 40)
		{
			addAttackPlayerDesire(npc, attacker, 1000);
		}
		else if (getRandom(100) < 33)
		{
			final SkillHolder holder = npc.getParameters().getSkillHolder(getRandomBoolean() ? "Skill01_ID" : "Skill02_ID");
			if (holder != null)
			{
				addSkillCastDesire(npc, attacker, holder, 500000);
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method checks if the kill occurred inside an instance.<br>
	 * It rewards items or spawns new entities based on the specific NPC type.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			final int npcId = npc.getId();
			if (ArrayUtil.contains(ANIMALS, npcId))
			{
				npc.dropItem(killer, getRandomBoolean() ? PAILAKA_INSTANT_SHIELD : QUICK_HEALING_POTION, getRandom(10) + 1);
			}
			else if (npcId == LATANA)
			{
				addSpawn(npc, KETRA_ORC_SUPPORTER, 105974, -41794, -1784, 32768, false, 0, false, world.getId());
				addSpawn(npc, DRAGON_CAMERA_2, npc.getLocation(), false, world.getId());
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code PailakaInjuredDragon} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new PailakaInjuredDragon();
	}
}
