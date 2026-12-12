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
package instances.PailakaDevilsLegacy;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

import quests.Q00129_PailakaDevilsLegacy.Q00129_PailakaDevilsLegacy;

/**
 * This class defines the logic and behavior for the {@code PailakaDevilsLegacy} instance zone.<br>
 * It handles the specific mechanics and scripts required for this dungeon.
 * @author St3eT, Mobius
 */
public class PailakaDevilsLegacy extends InstanceScript
{
	// NPCs
	private static final int LEMATAN = 18633; // Lematan
	private static final int SURVIVOR = 32498; // Devil's Isle Survivor
	private static final int FOLLOWERS = 18634; // Lematan's Follower
	private static final int POWDER_KEG = 18622; // Powder Keg
	private static final int TREASURE_BOX = 32495; // Treasure Chest
	private static final int ADVENTURER2 = 32511; // Dwarf Adventurer
	
	// Items
	private static final int ANTIDOTE_POTION = 13048; // Pailaka Antidote
	private static final int DIVINE_POTION = 13049; // Divine Soul
	private static final int PAILAKA_KEY = 13150; // Pailaka All-Purpose Key
	private static final int SHIELD = 13032; // Pailaka Instant Shield
	private static final int DEFENCE_POTION = 13059; // Long-Range Defense Increasing Potion
	private static final int HEALING_POTION = 13033; // Quick Healing Potion
	
	// Skills
	private static final SkillHolder ENERGY = new SkillHolder(5712, 1); // Energy Ditch
	private static final SkillHolder BOOM = new SkillHolder(5714, 1); // Boom Up
	private static final SkillHolder AV_TELEPORT = new SkillHolder(4671, 1); // AV - Teleport
	private static final SkillHolder WATER_CANNON = new SkillHolder(5708, 1); // Water Cannon
	private static final SkillHolder WHIRLPOOL = new SkillHolder(5709, 1); // Whirlpool
	private static final SkillHolder TRIPLE_SWORD = new SkillHolder(5710, 1); // Triple Sword
	private static final SkillHolder POWER_OF_RAGE = new SkillHolder(5711, 1); // Power of Rage
	private static final SkillHolder SUMMON_PRESENTATION = new SkillHolder(5756, 1); // Presentation - Summon Follower
	// Locations
	private static final Location TELEPORT = new Location(76427, -219045, -3780);
	private static final Location LEMATAN_SPAWN = new Location(88108, -209252, -3744, 6425);
	private static final Location LEMATAN_PORT_POINT = new Location(86116, -209117, -3774);
	private static final Location LEMATAN_PORT = new Location(85000, -208699, -3336);
	private static final Location ADVENTURER_LOC = new Location(84983, -208736, -3336, 49915);
	private static final Location[] FOLLOWERS_LOC =
	{
		new Location(84704, -208726, -3336, 0),
		new Location(84820, -208431, -3336, 53247),
		new Location(85136, -208430, -3336, 45055),
		new Location(85271, -208726, -3336, 32768),
		new Location(84851, -209024, -3336, 8192),
		new Location(85144, -208995, -3336, 24576),
	};
	
	// Misc
	private static final int TEMPLATE_ID = 44;
	private static final int ZONE = 20109;
	private static final int ZONE_EXIT = 200000;
	private static final int TIGRESS_LEVEL1 = 14916;
	private static final int TIGRESS_LEVEL2 = 14917;
	
	/**
	 * Initializes the {@code PailakaDevilsLegacy} instance script.<br>
	 * This constructor sets up required IDs for NPCs, items, and zones.<br>
	 * It registers specific behaviors like talking, attacking, and spawning.
	 */
	public PailakaDevilsLegacy()
	{
		super(TEMPLATE_ID);
		addTalkId(SURVIVOR);
		addAttackId(POWDER_KEG, TREASURE_BOX, LEMATAN);
		addKillId(LEMATAN);
		addSpawnId(FOLLOWERS);
		addEnterZoneId(ZONE);
		addExitZoneId(ZONE_EXIT);
		addMoveFinishedId(LEMATAN);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * This method processes the instance entry bypass.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} associated with the event.
	 * @param player The {@code Player} involved in the event.
	 * @return A {@code null} value after processing the event.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("enter"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
		}
		
		return null;
	}
	
	/**
	 * Handles specific timer events triggered within the instance.<br>
	 * This method processes actions like teleporting, spawning followers, and deleting NPCs.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} associated with the event.
	 * @param player The {@code Player} involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			switch (event)
			{
				case "FOLLOWER_CAST":
				{
					if (!npc.isDead())
					{
						for (Npc follower : world.getNpcs(FOLLOWERS))
						{
							follower.setTarget(npc);
							follower.doCast(ENERGY.getSkill());
						}
						
						startScriptTimer("FOLLOWER_CAST", 15000, npc);
					}
					break;
				}
				case "LEMATAN_GROUND_SKILLS":
				{
					if (npc.isDead() || !npc.isScriptValue(0))
					{
						break;
					}
					
					// Water Cannon lands on three attacks in ten, the core AI swings on the rest.
					final Creature groundTarget = npc.asAttackable().getMostHated();
					if ((groundTarget != null) && (getRandom(100) < 30))
					{
						npc.setTarget(groundTarget);
						npc.doCast(WATER_CANNON.getSkill());
					}
					
					startScriptTimer("LEMATAN_GROUND_SKILLS", 5000, npc);
					break;
				}
				case "LEMATAN_SHIP_SKILLS":
				{
					if (npc.isDead())
					{
						break;
					}
					
					// He fights only on the deck, so a target that has drawn away drags him back aboard.
					final Creature shipTarget = npc.asAttackable().getMostHated();
					if ((shipTarget != null) && (npc.calculateDistance3D(shipTarget) > 800))
					{
						npc.teleToLocation(LEMATAN_PORT);
					}
					
					// Power of Rage buffs Lematan himself and is rolled before the attack skills.
					if (getRandom(100) < 10)
					{
						npc.setTarget(npc);
						npc.doCast(POWER_OF_RAGE.getSkill());
					}
					
					// Half the ticks cast, and that cast is an even split between the two ship skills.
					if ((shipTarget != null) && (getRandom(100) < 50))
					{
						final SkillHolder skill = getRandom(2) == 0 ? WHIRLPOOL : TRIPLE_SWORD;
						npc.setTarget(shipTarget);
						npc.doCast(skill.getSkill());
					}
					
					startScriptTimer("LEMATAN_SHIP_SKILLS", 15000, npc);
					break;
				}
				case "LEMATAN_MOVE_RETRY":
				{
					if (!npc.isDead() && npc.isScriptValue(1))
					{
						npc.setRunning();
						npc.getAI().setIntentionMoveTo(LEMATAN_PORT_POINT);
						startScriptTimer("LEMATAN_MOVE_RETRY", 5000, npc);
					}
					break;
				}
				case "LEMATAN_TELEPORT":
				{
					if (npc.isDead())
					{
						break;
					}
					
					npc.asAttackable().clearAggroList();
					npc.disableCoreAI(false);
					npc.teleToLocation(LEMATAN_PORT);
					npc.getVariables().set("ON_SHIP", 1);
					npc.getSpawn().setLocation(LEMATAN_PORT);
					npc.setTarget(npc);
					npc.doCast(SUMMON_PRESENTATION.getSkill());
					for (Location loc : FOLLOWERS_LOC)
					{
						addSpawn(FOLLOWERS, loc, false, 0, false, world.getId());
					}
					
					startScriptTimer("FOLLOWER_CAST", 4000, npc);
					startScriptTimer("LEMATAN_SHIP_SKILLS", 10, npc);
					break;
				}
				case "TELEPORT":
				{
					player.teleToLocation(TELEPORT);
					break;
				}
				case "DELETE":
				{
					npc.deleteMe();
					break;
				}
			}
		}
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It teleports the player inside and spawns Lematan on the first entry.<br>
	 * It checks quest conditions and displays the appropriate HTML file.
	 * @param player The {@code Player} who entered the zone.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(TELEPORT, instance);
		if (firstEnter)
		{
			addSpawn(LEMATAN, LEMATAN_SPAWN, false, 0, false, instance.getId());
			final QuestState qs = player.getQuestState(Q00129_PailakaDevilsLegacy.class.getSimpleName());
			if (qs.isCond(1))
			{
				qs.setCond(2, true);
				showHtmlFile(player, "32498-01.htm");
			}
			else
			{
				showHtmlFile(player, "32498-02.htm");
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method triggers specific behaviors for different NPC types based on damage and state.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			switch (npc.getId())
			{
				case POWDER_KEG:
				{
					if ((damage > 0) && npc.isScriptValue(0))
					{
						// The blast itself is the skill, it reaches players as well.
						World.forEachVisibleObjectInRange(npc, Monster.class, 600, monster ->
						{
							monster.addDamageHate(npc, 0, 999);
							monster.getAI().setIntentionAttack(npc);
						});
						npc.doCast(BOOM.getSkill());
						npc.setScriptValue(1);
						startScriptTimer("DELETE", 2000, npc);
					}
					break;
				}
				case LEMATAN:
				{
					if (npc.isScriptValue(0) && (!hasScriptTimer("LEMATAN_GROUND_SKILLS", npc)))
					{
						startScriptTimer("LEMATAN_GROUND_SKILLS", 1000, npc);
					}
					
					if (npc.isScriptValue(0) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.5)))
					{
						npc.disableCoreAI(true);
						npc.setScriptValue(1);
						npc.setRunning();
						npc.getAI().setIntentionMoveTo(LEMATAN_PORT_POINT);
						startScriptTimer("LEMATAN_MOVE_RETRY", 5000, npc);
					}
					break;
				}
				case TREASURE_BOX:
				{
					if (npc.isScriptValue(0))
					{
						switch (getRandom(7))
						{
							case 0:
							case 1:
							{
								npc.dropItem(attacker, ANTIDOTE_POTION, getRandom(1, 10));
								break;
							}
							case 2:
							{
								npc.dropItem(attacker, DIVINE_POTION, getRandom(1, 5));
								break;
							}
							case 3:
							{
								npc.dropItem(attacker, PAILAKA_KEY, getRandom(1, 2));
								break;
							}
							case 4:
							{
								npc.dropItem(attacker, DEFENCE_POTION, getRandom(1, 7));
								break;
							}
							case 5:
							{
								npc.dropItem(attacker, SHIELD, getRandom(1, 10));
								break;
							}
							case 6:
							{
								npc.dropItem(attacker, HEALING_POTION, getRandom(1, 10));
								break;
							}
						}
						
						npc.setScriptValue(1);
						startScriptTimer("DELETE", 3000, npc, attacker);
					}
					break;
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles the logic for spawning new entities after a kill.
	 * @param npc The {@code Npc} that was just killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Whether the killing entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			world.getNpcs(FOLLOWERS).forEach(Npc::deleteMe);
			addSpawn(ADVENTURER2, ADVENTURER_LOC, false, 0, false, npc.getInstanceId());
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific zone.<br>
	 * This method checks if the creature is an online player in the correct instance.<br>
	 * If conditions are met, it starts a quest timer for the teleport event.
	 * @param creature The {@code Creature} entering the zone.
	 * @param zone The {@code ZoneType} of the entered area.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if ((creature.isPlayer()) && !creature.isDead() && !creature.isTeleporting() && creature.asPlayer().isOnline())
		{
			final Instance world = creature.getInstanceWorld();
			if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
			{
				startScriptTimer("TELEPORT", 1000, world.getNpc(LEMATAN), creature.asPlayer());
			}
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} leaves a specific zone.<br>
	 * This method checks if the creature is a {@code Player} with an active summon.<br>
	 * It automatically unsummons specific Tigress summons upon exit.
	 * @param creature The {@code Creature} that is leaving the zone.
	 * @param zone The {@code ZoneType} being exited.
	 */
	@Override
	public void onExitZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer() && creature.hasSummon())
		{
			World.forEachVisibleObject(creature, Summon.class, summon ->
			{
				final int templateId = summon.getTemplate().getId();
				if ((templateId == TIGRESS_LEVEL1) || (templateId == TIGRESS_LEVEL2))
				{
					summon.unSummon(creature.asPlayer());
				}
			});
		}
	}
	
	/**
	 * This method is called when an {@code Npc} finishes moving.<br>
	 * It checks whether the {@code Npc} is running to the pier.<br>
	 * If true, it shows the teleport cast and starts a quest timer.
	 * @param npc The {@code Npc} that finished its movement.
	 */
	@Override
	public void onMoveFinished(Npc npc)
	{
		if (npc.isScriptValue(1))
		{
			npc.setScriptValue(2);
			npc.broadcastPacket(new MagicSkillUse(npc, npc, AV_TELEPORT.getSkillId(), AV_TELEPORT.getSkillLevel(), 2000, 0));
			startScriptTimer("LEMATAN_TELEPORT", 2000, npc);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns in the instance.<br>
	 * It disables the core AI of the NPC.<br>
	 * It also sets the NPC to be immobilized.
	 * @param npc The {@code Npc} object that was spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.disableCoreAI(true);
		npc.setImmobilized(true);
	}
	
	/**
	 * This is the main entry point for the {@code PailakaDevilsLegacy} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new PailakaDevilsLegacy();
	}
}
