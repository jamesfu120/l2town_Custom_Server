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
package ai.bosses.Antharas;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.MountType;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.type.NoRestartZone;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcInfo;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.network.serverpackets.SpecialCamera;
import org.l2jmobius.gameserver.util.MathUtil;

/**
 * This class manages the AI behavior for the boss {@code Antharas}.<br>
 * It handles state transitions, cinematic sequences, and minion management.<br>
 * The script also controls advanced skill rotations and scripted movement phases.
 * @author Sero
 */
public class Antharas extends InstanceScript
{
	// NPCs
	private static final int ANTHARAS = 29223; // Antharas
	private static final int CUBE = 31859; // Teleportation Cubic
	private static final int GUIDE = 34543;
	private static final Map<Integer, Location> INVISIBLE_NPC = new HashMap<>();
	static
	{
		INVISIBLE_NPC.put(29077, new Location(177229, 113298, -7735)); // antaras_clear_npc_1
		INVISIBLE_NPC.put(29078, new Location(176707, 113585, -7735)); // antaras_clear_npc_2
		INVISIBLE_NPC.put(29079, new Location(176385, 113889, -7735)); // antaras_clear_npc_3
		INVISIBLE_NPC.put(29080, new Location(176082, 114241, -7735)); // antaras_clear_npc_4
		INVISIBLE_NPC.put(29081, new Location(176066, 114802, -7735)); // antaras_clear_npc_5
		INVISIBLE_NPC.put(29082, new Location(176095, 115313, -7735)); // antaras_clear_npc_6
		INVISIBLE_NPC.put(29083, new Location(176425, 115829, -7735)); // antaras_clear_npc_7
		INVISIBLE_NPC.put(29084, new Location(176949, 116378, -7735)); // antaras_clear_npc_8
		INVISIBLE_NPC.put(29085, new Location(177655, 116402, -7735)); // antaras_clear_npc_9
		INVISIBLE_NPC.put(29086, new Location(178248, 116395, -7735)); // antaras_clear_npc_10
		INVISIBLE_NPC.put(29087, new Location(178706, 115998, -7735)); // antaras_clear_npc_11
		INVISIBLE_NPC.put(29088, new Location(179208, 115452, -7735)); // antaras_clear_npc_12
		INVISIBLE_NPC.put(29089, new Location(179191, 115079, -7735)); // antaras_clear_npc_13
		INVISIBLE_NPC.put(29090, new Location(179221, 114546, -7735)); // antaras_clear_npc_14
		INVISIBLE_NPC.put(29091, new Location(178916, 113925, -7735)); // antaras_clear_npc_15
		INVISIBLE_NPC.put(29092, new Location(178782, 113814, -7735)); // antaras_clear_npc_16
		INVISIBLE_NPC.put(29093, new Location(178419, 113417, -7735)); // antaras_clear_npc_17
		INVISIBLE_NPC.put(29094, new Location(177855, 113282, -7735)); // antaras_clear_npc_18
	}
	
	// Skill
	private static final SkillHolder ANTH_JUMP = new SkillHolder(4106, 1); // Antharas Stun
	private static final SkillHolder ANTH_TAIL = new SkillHolder(4107, 1); // Antharas Stun
	private static final SkillHolder ANTH_FEAR = new SkillHolder(4108, 1); // Antharas Terror
	private static final SkillHolder ANTH_DEBUFF = new SkillHolder(4109, 1); // Curse of Antharas
	private static final SkillHolder ANTH_MOUTH = new SkillHolder(4110, 2); // Breath Attack
	private static final SkillHolder ANTH_BREATH = new SkillHolder(4111, 1); // Antharas Fossilization
	private static final SkillHolder ANTH_NORM_ATTACK = new SkillHolder(4112, 1); // Ordinary Attack
	private static final SkillHolder ANTH_NORM_ATTACK_EX = new SkillHolder(4113, 1); // Animal doing ordinary attack
	private static final SkillHolder ANTH_REGEN_1 = new SkillHolder(4125, 1); // Antharas Regeneration
	private static final SkillHolder ANTH_REGEN_2 = new SkillHolder(4239, 1); // Antharas Regeneration
	private static final SkillHolder ANTH_REGEN_3 = new SkillHolder(4240, 1); // Antharas Regeneration
	private static final SkillHolder ANTH_REGEN_4 = new SkillHolder(4241, 1); // Antharas Regeneration
	private static final SkillHolder DISPEL_BOM = new SkillHolder(5042, 1); // NPC Dispel Bomb
	private static final SkillHolder ANTH_ANTI_STRIDER = new SkillHolder(4258, 1); // Hinder Strider
	private static final SkillHolder ANTH_FEAR_SHORT = new SkillHolder(5092, 1); // Antharas Terror
	private static final SkillHolder ANTH_METEOR = new SkillHolder(5093, 1); // Antharas Meteor
	// Zone
	private static final NoRestartZone ZONE = ZoneManager.getInstance().getZoneById(70050, NoRestartZone.class); // Antharas Nest zone
	// @formatter:on
	
	// Misc
	private static final int TEMPLATE_ID = 304;
	
	/**
	 * Initializes a new instance of the {@code Antharas} class.<br>
	 * This constructor sets up the required IDs for talk, spawn, and combat events.
	 */
	public Antharas()
	{
		super(TEMPLATE_ID);
		addTalkId(GUIDE, CUBE);
		addSpawnId(INVISIBLE_NPC.keySet());
		addSpawnId(ANTHARAS);
		addSpellFinishedId(ANTHARAS);
		addAttackId(ANTHARAS);
		addKillId(ANTHARAS);
	}
	
	/**
	 * Handles various game events for the Antharas boss encounter.<br>
	 * This method processes logic such as entering/exiting the nest, camera sequences, and combat mechanics.<br>
	 * It manages player teleportation, quest timers, and NPC behaviors based on the provided event type.
	 * @param event The name of the timer to be processed.
	 * @param npc The {@code Npc} instance associated with the boss or encounter.
	 * @param player The {@code Player} who triggered the timer.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SPAWN_ANTHARAS":
			{
				final Instance world = player.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = addSpawn(ANTHARAS, 185708, 114298, -8221, 0, false, 0, false, world.getId());
				antharas.disableCoreAI(true);
				antharas.setRandomWalking(false);
				antharas.teleToLocation(181323, 114850, -7623, 32542);
				broadcastPacket(world, new PlaySound("BS02_A"));
				startScriptTimer("CAMERA_1", 23, antharas, false);
				broadcastPacket(world, new NpcInfo(antharas));
				world.setParameter("antharas", antharas);
				break;
			}
			case "CAMERA_1":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
				broadcastPacket(world, new SpecialCamera(antharas, 700, 13, -19, 0, 10000, 20000, 0, 0, 0, 0, 0));
				startScriptTimer("CAMERA_2", 3000, npc, false);
				break;
			}
			case "CAMERA_2":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
				broadcastPacket(world, new SpecialCamera(antharas, 700, 13, 0, 6000, 10000, 20000, 0, 0, 0, 0, 0));
				startScriptTimer("CAMERA_3", 10000, npc, false);
				break;
			}
			case "CAMERA_3":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
				broadcastPacket(world, new SpecialCamera(antharas, 3700, 0, -3, 0, 10000, 10000, 0, 0, 0, 0, 0));
				broadcastPacket(world, new SocialAction(antharas.getObjectId(), 1));
				startScriptTimer("CAMERA_4", 200, npc, false);
				startScriptTimer("SOCIAL", 5200, npc, false);
				break;
			}
			case "CAMERA_4":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
				broadcastPacket(world, new SpecialCamera(antharas, 1100, 0, -3, 22000, 10000, 30000, 0, 0, 0, 0, 0));
				startScriptTimer("CAMERA_5", 10800, npc, false);
				break;
			}
			case "CAMERA_5":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
				broadcastPacket(world, new SpecialCamera(antharas, 1100, 0, -3, 300, 10000, 7000, 0, 0, 0, 0, 0));
				startScriptTimer("START_MOVE", 1900, npc, false);
				break;
			}
			case "SOCIAL":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
				broadcastPacket(world, new SocialAction(antharas.getObjectId(), 2));
				break;
			}
			case "START_MOVE":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
				antharas.disableCoreAI(false);
				antharas.setRandomWalking(true);
				
				World.forFirstVisibleObjectInRange(npc, Player.class, 4000, players -> players.isHero() && GrandBossConfig.ANTHARAS_RECOGNIZE_HERO, players ->
				{
					broadcastPacket(world, new ExShowScreenMessage(NpcStringId.S1_YOU_CANNOT_HOPE_TO_DEFEAT_ME_WITH_YOUR_MEAGER_STRENGTH, 2, 4000, players.getName()));
				});
				
				antharas.getAI().setIntentionMoveTo(new Location(179011, 114871, -7704));
				startScriptTimer("CHECK_ATTACK", 60000, antharas, false);
				break;
			}
			case "SET_REGEN":
			{
				if (npc != null)
				{
					if (npc.getCurrentHp() < (npc.getMaxHp() * 0.25))
					{
						if (!npc.isAffectedBySkill(ANTH_REGEN_4.getSkillId()))
						{
							npc.getAI().setIntentionCast(ANTH_REGEN_4.getSkill(), npc);
						}
					}
					else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.5))
					{
						if (!npc.isAffectedBySkill(ANTH_REGEN_3.getSkillId()))
						{
							npc.getAI().setIntentionCast(ANTH_REGEN_3.getSkill(), npc);
						}
					}
					else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.75))
					{
						if (!npc.isAffectedBySkill(ANTH_REGEN_2.getSkillId()))
						{
							npc.getAI().setIntentionCast(ANTH_REGEN_2.getSkill(), npc);
						}
					}
					else if (!npc.isAffectedBySkill(ANTH_REGEN_1.getSkillId()))
					{
						npc.getAI().setIntentionCast(ANTH_REGEN_1.getSkill(), npc);
					}
					
					startScriptTimer("SET_REGEN", 60000, npc, player, false);
				}
				break;
			}
			case "CHECK_ATTACK":
			{
				if (npc != null)
				{
					final int attacker1hate = npc.getInstanceWorld().getParameters().getInt("attacker1hate", 0);
					if (attacker1hate > 10)
					{
						npc.getInstanceWorld().getParameters().set("attacker1hate", attacker1hate - getRandom(10));
					}
					
					final int attacker2hate = npc.getInstanceWorld().getParameters().getInt("attacker2hate", 0);
					if (attacker2hate > 10)
					{
						npc.getInstanceWorld().getParameters().set("attacker2hate", attacker2hate - getRandom(10));
					}
					
					final int attacker3hate = npc.getInstanceWorld().getParameters().getInt("attacker3hate", 0);
					if (attacker3hate > 10)
					{
						npc.getInstanceWorld().getParameters().set("attacker3hate", attacker3hate - getRandom(10));
					}
					
					manageSkills(npc);
					startScriptTimer("CHECK_ATTACK", 60000, npc, false);
				}
				break;
			}
			
			case "TID_USED_FEAR":
			{
				if (npc != null)
				{
					final int sandStorm = npc.getInstanceWorld().getParameters().getInt("sandStorm", 0);
					if (sandStorm == 0)
					{
						npc.getInstanceWorld().getParameters().set("sandStorm", 1);
						npc.disableCoreAI(true);
						npc.getAI().setIntentionMoveTo(new Location(177648, 114816, -7735));
						startScriptTimer("TID_FEAR_MOVE_TIMEOVER", 2000, npc);
						startScriptTimer("TID_FEAR_COOLTIME", 300000, npc);
					}
				}
				break;
			}
			case "TID_FEAR_COOLTIME":
			{
				npc.getInstanceWorld().getParameters().set("sandStorm", 0);
				break;
			}
			case "TID_FEAR_MOVE_TIMEOVER":
			{
				final int sandStorm = npc.getInstanceWorld().getParameters().getInt("sandStorm", 0);
				if ((sandStorm == 1) && (npc.getX() == 177648) && (npc.getY() == 114816))
				{
					npc.getInstanceWorld().getParameters().set("sandStorm", 2);
					npc.getInstanceWorld().getParameters().set("moveChance", 0);
					npc.disableCoreAI(false);
					INVISIBLE_NPC.entrySet().forEach(entry -> addSpawn(entry.getKey(), entry.getValue()));
				}
				else if (sandStorm == 1)
				{
					final int moveChance = npc.getInstanceWorld().getParameters().getInt("moveChance", 0);
					if (moveChance <= 3)
					{
						npc.getInstanceWorld().getParameters().set("moveChance", moveChance + 1);
						npc.getAI().setIntentionMoveTo(new Location(177648, 114816, -7735));
						startScriptTimer("TID_FEAR_MOVE_TIMEOVER", 5000, npc);
					}
					else
					{
						npc.teleToLocation(177648, 114816, -7735, npc.getHeading());
						startScriptTimer("TID_FEAR_MOVE_TIMEOVER", 1000, npc);
					}
				}
				break;
			}
			case "MANAGE_SKILL":
			{
				manageSkills(npc);
				break;
			}
		}
	}
	
	/**
	 * This method is called when a player enters the aggro range of an {@code Npc}.<br>
	 * It checks if the {@code Npc} is a specific bomber type.<br>
	 * If it matches, the {@code Npc} casts a dispel skill and dies immediately.
	 * @param npc The {@code Npc} that entered aggro range.
	 * @param player The {@code Player} who triggered the aggro.
	 * @param isSummon Indicates if the action was performed by a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		npc.doCast(DISPEL_BOM.getSkill());
		npc.doDie(player);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method updates AI parameters based on health and checks for specific conditions.<br>
	 * It also handles special interactions for different NPC types like bombers.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of {@code int} damage dealt.
	 * @param isSummon Whether the attacker is a summon.
	 * @param skill The {@code Skill} used for the attack, or {@code null}.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (npc.getId() == ANTHARAS)
		{
			if (!ZONE.isCharacterInZone(attacker))
			{
				LOGGER.warning(getClass().getSimpleName() + ": Player " + attacker.getName() + " attacked Antharas in invalid conditions!");
				attacker.teleToLocation(80464, 152294, -3534);
			}
			
			if ((attacker.getMountType() == MountType.STRIDER) && !attacker.isAffectedBySkill(ANTH_ANTI_STRIDER.getSkillId()) && SkillCaster.checkUseConditions(npc, ANTH_ANTI_STRIDER.getSkill()))
			{
				addSkillCastDesire(npc, attacker, ANTH_ANTI_STRIDER.getSkill(), 100);
			}
			
			if (skill == null)
			{
				refreshAiParams(attacker, damage * 1000);
			}
			else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.25))
			{
				refreshAiParams(attacker, (damage / 3) * 100);
			}
			else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.5))
			{
				refreshAiParams(attacker, damage * 20);
			}
			else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.75))
			{
				refreshAiParams(attacker, damage * 10);
			}
			else
			{
				refreshAiParams(attacker, (damage / 3) * 20);
			}
			
			manageSkills(npc);
		}
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method checks if the target is the boss and finishes the instance.<br>
	 * It also handles special effects like camera movements and sounds.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the action was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = player.getInstanceWorld();
		final Npc antharas = world.getParameters().getObject("antharas", Npc.class);
		if (ZONE.isCharacterInZone(player) && (npc.getId() == ANTHARAS))
		{
			notifyEvent("DESPAWN_MINIONS", null, null);
			ZONE.broadcastPacket(new SpecialCamera(antharas, 1200, 20, -10, 0, 10000, 13000, 0, 0, 0, 0, 0));
			ZONE.broadcastPacket(new PlaySound("BS01_D"));
			world.finishInstance();
		}
	}
	
	/**
	 * This method is called when an {@code Npc} finishes its movement.<br>
	 * It triggers the boss to cast a specific skill and then die.
	 * @param npc The {@code Npc} instance that finished moving.
	 */
	@Override
	public void onMoveFinished(Npc npc)
	{
		npc.doCast(DISPEL_BOM.getSkill());
		npc.doDie(null);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It configures the boss behavior if the NPC matches the main boss ID.<br>
	 * It disables returning to spawn points and random walking for the boss.<br>
	 * It also manages the quest timers for regeneration.
	 * @param npc The {@code Npc} instance that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		if (npc.getId() == ANTHARAS)
		{
			npc.asAttackable().setCanReturnToSpawnPoint(false);
			npc.setRandomWalking(false);
			startScriptTimer("SET_REGEN", 60000, npc);
		}
	}
	
	/**
	 * Handles logic that occurs after a spell is completed.<br>
	 * This method checks if the finished skill was a fear effect.<br>
	 * It starts specific quest timers based on the skill used.
	 * @param npc The {@code Npc} that cast the skill.
	 * @param player The {@code Player} who was targeted by the skill.
	 * @param skill The {@code Skill} object representing the finished spell.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final int skillId = skill.getId();
		if ((skillId == ANTH_FEAR.getSkillId()) || (skillId == ANTH_FEAR_SHORT.getSkillId()))
		{
			startScriptTimer("TID_USED_FEAR", 7000, npc);
		}
		
		startScriptTimer("MANAGE_SKILL", 1000, npc);
	}
	
	/**
	 * Updates the hate levels for the primary, secondary, and tertiary attackers.<br>
	 * This method determines which player should be targeted based on the damage dealt.<br>
	 * It assigns a new hate value if the current damage exceeds the existing threshold.
	 * @param attacker The {@code Player} who performed the attack.
	 * @param damage The amount of damage dealt by the attack.
	 */
	private void refreshAiParams(Player attacker, int damage)
	{
		final Instance world = attacker.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		final Player attacker1 = world.getParameters().getObject("attacker1", Player.class);
		final Player attacker2 = world.getParameters().getObject("attacker2", Player.class);
		final Player attacker3 = world.getParameters().getObject("attacker3", Player.class);
		final int attacker1hate = world.getParameters().getInt("attacker1hate", 0);
		final int attacker2hate = world.getParameters().getInt("attacker2hate", 0);
		final int attacker3hate = world.getParameters().getInt("attacker3hate", 0);
		
		if ((attacker1 != null) && (attacker == attacker1))
		{
			if (attacker1hate < (damage + 1000))
			{
				world.getParameters().set("attacker1hate", damage + getRandom(3000));
			}
		}
		else if ((attacker2 != null) && (attacker == attacker2))
		{
			if (attacker2hate < (damage + 1000))
			{
				world.getParameters().set("attacker2hate", damage + getRandom(3000));
			}
		}
		else if ((attacker3 != null) && (attacker == attacker3))
		{
			if (attacker3hate < (damage + 1000))
			{
				world.getParameters().set("attacker3hate", damage + getRandom(3000));
			}
		}
		else
		{
			final int i1 = MathUtil.min(attacker1hate, attacker2hate, attacker3hate);
			if (attacker1hate == i1)
			{
				world.getParameters().set("attacker1hate", damage + getRandom(3000));
				attacker.getInstanceWorld().getParameters().set("attacker1", attacker);
			}
			else if (attacker2hate == i1)
			{
				world.getParameters().set("attacker2hate", damage + getRandom(3000));
				attacker.getInstanceWorld().getParameters().set("attacker2", attacker);
			}
			else if (attacker3hate == i1)
			{
				world.getParameters().set("attacker3hate", damage + getRandom(3000));
				attacker.getInstanceWorld().getParameters().set("attacker3", attacker);
			}
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * It checks if the NPC is a guide to start the instance or teleports the player out.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return A {@code null} value after processing the logic.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (npc.getId() == GUIDE)
		{
			enterInstance(player, npc, TEMPLATE_ID);
			Instance world = player.getInstanceWorld();
			if ((world != null) && world.isStatus(0))
			{
				world.setStatus(1);
				startScriptTimer("SPAWN_ANTHARAS", GrandBossConfig.ANTHARAS_WAIT_TIME * 60000, player);
			}
		}
		else // Teleport Cube
		{
			Instance world = player.getInstanceWorld();
			if (world != null)
			{
				teleportPlayerOut(player, world);
			}
		}
		
		return null;
	}
	
	/**
	 * Sends a specific packet to all online players in an instance.<br>
	 * It iterates through the {@code Instance} and checks if each {@code Player} is active.
	 * @param world The {@code Instance} where the packet will be sent.
	 * @param packet The {@code ServerPacket} to distribute to the players.
	 */
	private void broadcastPacket(Instance world, ServerPacket packet)
	{
		for (Player player : world.getPlayers())
		{
			if ((player != null) && player.isOnline())
			{
				player.sendPacket(packet);
			}
		}
	}
	
	/**
	 * This method handles the logic for selecting and casting skills based on the NPC's health and target threat.<br>
	 * It identifies the most threatening attacker and chooses a skill from various options depending on current conditions.<br>
	 * The method updates the AI intention or adds a cast desire for the chosen {@code Skill}.
	 * @param npc The {@code Npc} instance whose skills are being managed.
	 */
	private void manageSkills(Npc npc)
	{
		if (npc.isCastingNow() || npc.isCoreAIDisabled() || !npc.isInCombat())
		{
			return;
		}
		
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		int i1 = 0;
		int i2 = 0;
		Player c2 = null;
		final Player attacker1 = world.getParameters().getObject("attacker1", Player.class);
		int attacker1hate = world.getParameters().getInt("attacker1hate", 0);
		if ((attacker1 == null) || (npc.calculateDistance3D(attacker1) > 9000) || attacker1.isDead())
		{
			attacker1hate = 0;
			world.getParameters().set("attacker1hate", attacker1hate);
		}
		
		final Player attacker2 = world.getParameters().getObject("attacker2", Player.class);
		int attacker2hate = world.getParameters().getInt("attacker2hate", 0);
		if ((attacker2 == null) || (npc.calculateDistance3D(attacker2) > 9000) || attacker2.isDead())
		{
			attacker2hate = 0;
			world.getParameters().set("attacker2hate", attacker2hate);
		}
		
		final Player attacker3 = world.getParameters().getObject("attacker3", Player.class);
		int attacker3hate = world.getParameters().getInt("attacker3hate", 0);
		if ((attacker3 == null) || (npc.calculateDistance3D(attacker3) > 9000) || attacker3.isDead())
		{
			attacker3hate = 0;
			world.getParameters().set("attacker3hate", attacker3hate);
		}
		
		if (attacker1hate > attacker2hate)
		{
			i1 = 2;
			i2 = attacker1hate;
			c2 = attacker1;
		}
		else if (attacker2hate > 0)
		{
			i1 = 3;
			i2 = attacker2hate;
			c2 = attacker2;
		}
		
		if (attacker3hate > i2)
		{
			i1 = 4;
			i2 = attacker3hate;
			c2 = attacker3;
		}
		
		if (i2 > 0)
		{
			if (getRandom(100) < 70)
			{
				switch (i1)
				{
					case 2:
					{
						attacker1hate = 500;
						world.getParameters().set("attacker1hate", attacker1hate);
						break;
					}
					case 3:
					{
						attacker2hate = 500;
						world.getParameters().set("attacker1hate", attacker2hate);
						break;
					}
					case 4:
					{
						attacker3hate = 500;
						world.getParameters().set("attacker1hate", attacker3hate);
						break;
					}
				}
			}
			
			final double distanceC2 = npc.calculateDistance3D(c2);
			final double directionC2 = npc.calculateDirectionTo(c2);
			SkillHolder skillToCast = null;
			boolean castOnTarget = false;
			final int maxHp = npc.getMaxHp();
			if (npc.getCurrentHp() < (maxHp * 0.25))
			{
				if (getRandom(100) < 30)
				{
					castOnTarget = true;
					skillToCast = ANTH_MOUTH;
				}
				else if ((getRandom(100) < 80) && (((distanceC2 < 1423) && (directionC2 < 188) && (directionC2 > 172)) || ((distanceC2 < 802) && (directionC2 < 194) && (directionC2 > 166))))
				{
					skillToCast = ANTH_TAIL;
				}
				else if ((getRandom(100) < 40) && (((distanceC2 < 850) && (directionC2 < 210) && (directionC2 > 150)) || ((distanceC2 < 425) && (directionC2 < 270) && (directionC2 > 90))))
				{
					skillToCast = ANTH_DEBUFF;
				}
				else if ((getRandom(100) < 10) && (distanceC2 < 1100))
				{
					skillToCast = ANTH_JUMP;
				}
				else if (getRandom(100) < 10)
				{
					castOnTarget = true;
					skillToCast = ANTH_METEOR;
				}
				else if (getRandom(100) < 6)
				{
					castOnTarget = true;
					skillToCast = ANTH_BREATH;
				}
				else if (getRandomBoolean())
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK_EX;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
				}
				else
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK;
				}
			}
			else if (npc.getCurrentHp() < (maxHp * 0.5))
			{
				if ((getRandom(100) < 80) && (((distanceC2 < 1423) && (directionC2 < 188) && (directionC2 > 172)) || ((distanceC2 < 802) && (directionC2 < 194) && (directionC2 > 166))))
				{
					skillToCast = ANTH_TAIL;
				}
				else if ((getRandom(100) < 40) && (((distanceC2 < 850) && (directionC2 < 210) && (directionC2 > 150)) || ((distanceC2 < 425) && (directionC2 < 270) && (directionC2 > 90))))
				{
					skillToCast = ANTH_DEBUFF;
				}
				else if ((getRandom(100) < 10) && (distanceC2 < 1100))
				{
					skillToCast = ANTH_JUMP;
				}
				else if (getRandom(100) < 7)
				{
					castOnTarget = true;
					skillToCast = ANTH_METEOR;
				}
				else if (getRandom(100) < 6)
				{
					castOnTarget = true;
					skillToCast = ANTH_BREATH;
				}
				else if (getRandomBoolean())
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK_EX;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
				}
				else
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK;
				}
			}
			else if (npc.getCurrentHp() < (maxHp * 0.75))
			{
				if ((getRandom(100) < 80) && (((distanceC2 < 1423) && (directionC2 < 188) && (directionC2 > 172)) || ((distanceC2 < 802) && (directionC2 < 194) && (directionC2 > 166))))
				{
					skillToCast = ANTH_TAIL;
				}
				else if ((getRandom(100) < 10) && (distanceC2 < 1100))
				{
					skillToCast = ANTH_JUMP;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = ANTH_METEOR;
				}
				else if (getRandom(100) < 6)
				{
					castOnTarget = true;
					skillToCast = ANTH_BREATH;
				}
				else if (getRandomBoolean())
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK_EX;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
				}
				else
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK;
				}
			}
			else if ((getRandom(100) < 80) && (((distanceC2 < 1423) && (directionC2 < 188) && (directionC2 > 172)) || ((distanceC2 < 802) && (directionC2 < 194) && (directionC2 > 166))))
			{
				skillToCast = ANTH_TAIL;
			}
			else if (getRandom(100) < 3)
			{
				castOnTarget = true;
				skillToCast = ANTH_METEOR;
			}
			else if (getRandom(100) < 6)
			{
				castOnTarget = true;
				skillToCast = ANTH_BREATH;
			}
			else if (getRandomBoolean())
			{
				castOnTarget = true;
				skillToCast = ANTH_NORM_ATTACK_EX;
			}
			else if (getRandom(100) < 5)
			{
				castOnTarget = true;
				skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
			}
			else
			{
				castOnTarget = true;
				skillToCast = ANTH_NORM_ATTACK;
			}
			
			if ((skillToCast != null) && SkillCaster.checkUseConditions(npc, skillToCast.getSkill()))
			{
				if (castOnTarget)
				{
					addSkillCastDesire(npc, c2, skillToCast.getSkill(), 100);
				}
				else
				{
					npc.getAI().setIntentionCast(skillToCast.getSkill(), npc);
				}
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code Antharas} class.<br>
	 * It initializes a new instance of the boss entity.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Antharas();
	}
}
