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
package ai.bosses.Baium;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.MountType;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.entity.zone.type.NoRestartZone;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.util.MathUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class implements the grand boss AI for {@code Baium} during the tower rooftop encounter.<br>
 * It manages the entire lifecycle including cinematic sequences, combat logic, and minion spawning.<br>
 * The controller handles state restoration from {@code GrandBossManager}, arena teleportation, and zone cleanup.
 * @author St3eT, Edoo
 */
public class Baium extends Script
{
	// NPCs
	private static final int BAIUM = 29020; // Baium
	private static final int BAIUM_STONE = 29025; // Baium
	private static final int DIMENSION_VORTEX_1 = 30952; // Dimensional Vortex
	private static final int ARCHANGEL = 29021; // Archangel
	private static final int TELE_CUBE = 31842; // Teleportation Cubic
	
	// Skills
	private static final SkillHolder BAIUM_ATTACK = new SkillHolder(4127, 1); // Baium: General Attack
	private static final SkillHolder ENERGY_WAVE = new SkillHolder(4128, 1); // Wind Of Force
	private static final SkillHolder EARTH_QUAKE = new SkillHolder(4129, 1); // Earthquake
	private static final SkillHolder THUNDERBOLT = new SkillHolder(4130, 1); // Striking of Thunderbolt
	private static final SkillHolder GROUP_HOLD = new SkillHolder(4131, 1); // Stun
	private static final SkillHolder SPEAR_ATTACK = new SkillHolder(4132, 1); // Spear: Pound the Ground
	private static final SkillHolder ANGEL_HEAL = new SkillHolder(4133, 1); // Angel Heal
	private static final SkillHolder HEAL_OF_BAIUM = new SkillHolder(4135, 1); // Baium Heal
	private static final SkillHolder BAIUM_PRESENT = new SkillHolder(4136, 1); // Baium's Gift
	private static final SkillHolder ANTI_STRIDER = new SkillHolder(4258, 1); // Hinder Strider
	// Zone
	private static final NoRestartZone ZONE = ZoneManager.getInstance().getZoneById(70051, NoRestartZone.class); // Baium zone
	// Status
	private static final int ALIVE = 0;
	private static final int WAITING = 1;
	private static final int IN_FIGHT = 2;
	private static final int DEAD = 3;
	
	// Locations
	private static final Location BAIUM_GIFT_LOC = new Location(115910, 17337, 10105);
	private static final Location LOCATION_BAIUM_SPAWN = new Location(116033, 17447, 10107, 40188);
	private static final Location LOCATION_TELEPORT_CUBE = new Location(115017, 15549, 10090);
	private static final Location TELEPORT_IN_LOC = new Location(114077, 15882, 10078);
	private static final Location[] TELEPORT_OUT_LOCATIONS =
	{
		new Location(108784, 16000, -4928),
		new Location(113824, 10448, -5164),
		new Location(115488, 22096, -5168),
	};
	private static final Location[] ARCHANGEL_LOC =
	{
		new Location(115792, 16608, 10136, 0),
		new Location(115168, 17200, 10136, 0),
		new Location(115780, 15564, 10136, 13620),
		new Location(114880, 16236, 10136, 5400),
		new Location(114239, 17168, 10136, -1992)
	};
	
	// Misc
	private GrandBoss _baium = null;
	private static long _lastAttack = 0;
	private static Player _standbyPlayer = null;
	
	/**
	 * Private constructor for the {@code Baium} class.<br>
	 * This constructor initializes the boss logic and handles state transitions.<br>
	 * It sets up NPC IDs, spawn locations, and restores boss stats from memory.
	 */
	private Baium()
	{
		addFirstTalkId(DIMENSION_VORTEX_1);
		addTalkId(DIMENSION_VORTEX_1, TELE_CUBE, BAIUM_STONE);
		addStartNpc(DIMENSION_VORTEX_1, TELE_CUBE, BAIUM_STONE);
		addAttackId(BAIUM, ARCHANGEL);
		addKillId(BAIUM);
		addSpellFinishedId(BAIUM);
		addCreatureSeeId(BAIUM);
		
		final StatSet info = GrandBossManager.getInstance().getStatSet(BAIUM);
		
		switch (getStatus())
		{
			case WAITING:
			{
				setStatus(ALIVE);
				// fallthrough
			}
			case ALIVE:
			{
				addSpawn(BAIUM_STONE, LOCATION_BAIUM_SPAWN, false, 0);
				break;
			}
			case IN_FIGHT:
			{
				final double curr_hp = info.getDouble("currentHP");
				final double curr_mp = info.getDouble("currentMP");
				final int loc_x = info.getInt("loc_x");
				final int loc_y = info.getInt("loc_y");
				final int loc_z = info.getInt("loc_z");
				final int heading = info.getInt("heading");
				_baium = (GrandBoss) addSpawn(BAIUM, loc_x, loc_y, loc_z, heading, false, 0);
				_baium.setCurrentHpMp(curr_hp, curr_mp);
				_lastAttack = System.currentTimeMillis();
				addBoss(_baium);
				
				for (Location loc : ARCHANGEL_LOC)
				{
					final Npc archangel = addSpawn(ARCHANGEL, loc, false, 0, true);
					startScriptTimer("SELECT_TARGET", 5000, archangel);
				}
				
				startScriptTimer("CHECK_ATTACK", 60000, _baium);
				break;
			}
			case DEAD:
			{
				final long remain = info.getLong("respawn_time") - System.currentTimeMillis();
				if (remain > 0)
				{
					startScriptTimer("CLEAR_STATUS", remain);
				}
				else
				{
					notifyEvent("CLEAR_STATUS", null, null);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles various game events related to the Baium boss logic.<br>
	 * This method processes actions like player entry, cinematic sequences, and minion management.
	 * @param event The name of the event to be processed.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return A {@code String} representing the HTML response or the event name.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "30952-04.html":
			{
				return event;
			}
			case "enter":
			{
				String htmltext = null;
				if (getStatus() == DEAD)
				{
					htmltext = "30952-03.html";
				}
				else if (getStatus() == IN_FIGHT)
				{
					htmltext = "30952-02.html";
				}
				else
				{
					player.teleToLocation(TELEPORT_IN_LOC);
				}
				
				return htmltext;
			}
			case "teleportOut":
			{
				final Location destination = getRandomEntry(TELEPORT_OUT_LOCATIONS);
				player.teleToLocation(destination.getX() + getRandom(100), destination.getY() + getRandom(100), destination.getZ());
				break;
			}
			case "wakeUp":
			{
				if (getStatus() == ALIVE)
				{
					setStatus(IN_FIGHT);
					_baium = (GrandBoss) addSpawn(BAIUM, LOCATION_BAIUM_SPAWN, false, 0);
					_baium.disableCoreAI(true);
					_baium.setRandomWalking(false);
					addBoss(_baium);
					_lastAttack = System.currentTimeMillis();
					startScriptTimer("WAKEUP_ACTION", 50, _baium);
					startScriptTimer("MANAGE_EARTHQUAKE", 2000, _baium, player);
					startScriptTimer("CHECK_ATTACK", 60000, _baium);
					npc.deleteMe();
				}
				break;
			}
			case "CLEAR_STATUS":
			{
				clearStatus();
				break;
			}
			case "CLEAR_ZONE":
			{
				clearZone();
				break;
			}
			case "RESPAWN_BAIUM":
			{
				if (getStatus() == DEAD)
				{
					setRespawn(0);
					cancelScriptTimer("CLEAR_STATUS");
					notifyEvent("CLEAR_STATUS", null, null);
				}
				else
				{
					player.sendMessage(getClass().getSimpleName() + ": You cannot respawn Baium while Baium is alive!");
				}
				break;
			}
			case "ABORT_FIGHT":
			{
				if (getStatus() == IN_FIGHT)
				{
					_baium = null;
					notifyEvent("CLEAR_ZONE", null, null);
					notifyEvent("CLEAR_STATUS", null, null);
					player.sendMessage(getClass().getSimpleName() + ": Aborting fight!");
				}
				else
				{
					player.sendMessage(getClass().getSimpleName() + ": You cannot abort attack right now!");
				}
				
				cancelScriptTimers("CHECK_ATTACK");
				cancelScriptTimers("SELECT_TARGET");
				break;
			}
			case "DESPAWN_MINIONS":
			{
				if (getStatus() == IN_FIGHT)
				{
					for (Creature creature : ZONE.getCharactersInside())
					{
						if ((creature != null) && creature.isNpc() && (creature.getId() == ARCHANGEL))
						{
							creature.deleteMe();
						}
					}
					
					if (player != null)
					{
						player.sendMessage(getClass().getSimpleName() + ": All archangels has been deleted!");
					}
				}
				else if (player != null)
				{
					player.sendMessage(getClass().getSimpleName() + ": You cannot despawn archangels right now!");
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timer events for the Baium boss logic.<br>
	 * This method processes cinematic sequences, archangel spawning, target selection and skill management.
	 * @param event The name of the timer event to be processed.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "WAKEUP_ACTION":
			{
				if (npc != null)
				{
					ZONE.broadcastPacket(new SocialAction(_baium.getObjectId(), 2));
				}
				break;
			}
			case "MANAGE_EARTHQUAKE":
			{
				if (npc != null)
				{
					ZONE.broadcastPacket(new Earthquake(npc.getX(), npc.getY(), npc.getZ(), 40, 10));
					ZONE.broadcastPacket(new PlaySound("BS02_A"));
					startScriptTimer("SOCIAL_ACTION", 8000, npc, player);
				}
				break;
			}
			case "SOCIAL_ACTION":
			{
				if (npc != null)
				{
					ZONE.broadcastPacket(new SocialAction(npc.getObjectId(), 3));
					startScriptTimer("PLAYER_PORT", 6000, npc, player);
				}
				break;
			}
			case "PLAYER_PORT":
			{
				if (npc != null)
				{
					if ((player != null) && player.isInsideRadius3D(npc, 16000))
					{
						player.teleToLocation(BAIUM_GIFT_LOC);
						startScriptTimer("PLAYER_KILL", 3000, npc, player);
					}
					else if ((_standbyPlayer != null) && _standbyPlayer.isInsideRadius3D(npc, 16000))
					{
						_standbyPlayer.teleToLocation(BAIUM_GIFT_LOC);
						startScriptTimer("PLAYER_KILL", 3000, npc, _standbyPlayer);
					}
				}
				break;
			}
			case "PLAYER_KILL":
			{
				if ((player != null) && player.isInsideRadius3D(npc, 16000))
				{
					ZONE.broadcastPacket(new SocialAction(npc.getObjectId(), 1));
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HOW_DARE_YOU_WAKE_ME_NOW_YOU_SHALL_DIE, player.getName());
					npc.setTarget(player);
					npc.doCast(BAIUM_PRESENT.getSkill());
				}
				
				for (Player insidePlayer : ZONE.getPlayersInside())
				{
					if (insidePlayer.isHero() && GrandBossConfig.BAIUM_RECOGNIZE_HERO)
					{
						ZONE.broadcastPacket(new ExShowScreenMessage(NpcStringId.NOT_EVEN_THE_GODS_THEMSELVES_COULD_TOUCH_ME_BUT_YOU_S1_YOU_DARE_CHALLENGE_ME_IGNORANT_MORTAL, 2, 4000, insidePlayer.getName()));
						break;
					}
				}
				
				startScriptTimer("SPAWN_ARCHANGEL", 8000, npc);
				break;
			}
			case "SPAWN_ARCHANGEL":
			{
				_baium.disableCoreAI(false);
				_baium.setRandomWalking(true);
				
				for (Location loc : ARCHANGEL_LOC)
				{
					final Npc archangel = addSpawn(ARCHANGEL, loc, false, 0, true);
					startScriptTimer("SELECT_TARGET", 5000, archangel);
				}
				
				if ((player != null) && !player.isDead())
				{
					addAttackPlayerDesire(npc, player);
				}
				else if ((_standbyPlayer != null) && !_standbyPlayer.isDead())
				{
					addAttackPlayerDesire(npc, _standbyPlayer);
				}
				else
				{
					final Player creature = World.getFirstVisibleObjectInRange(npc, Player.class, 2000, c -> ZONE.isInsideZone(c) && !c.isDead());
					if (creature != null)
					{
						addAttackPlayerDesire(npc, creature);
					}
				}
				break;
			}
			case "SELECT_TARGET":
			{
				if (npc != null)
				{
					final Attackable mob = npc.asAttackable();
					if ((_baium == null) || _baium.isDead())
					{
						mob.deleteMe();
						break;
					}
					
					final Creature mostHated = mob.getMostHated();
					if ((mostHated != null) && mostHated.isPlayer() && ZONE.isInsideZone(mostHated))
					{
						if (mob.getTarget() != mostHated)
						{
							mob.clearAggroList();
						}
						
						addAttackPlayerDesire(mob, mostHated.asPlayable());
					}
					else
					{
						final Playable creature = World.getFirstVisibleObjectInRange(mob, Playable.class, 1000, c -> ZONE.isInsideZone(c) && !c.isDead());
						if (creature != null)
						{
							if (mob.getTarget() != creature)
							{
								mob.clearAggroList();
							}
							
							addAttackPlayerDesire(mob, creature);
						}
						else
						{
							if (mob.isInsideRadius3D(_baium, 40))
							{
								if (mob.getTarget() != _baium)
								{
									mob.clearAggroList();
								}
								
								mob.setRunning();
								mob.addDamageHate(_baium, 0, 999);
								mob.getAI().setIntentionAttack(_baium);
							}
							else
							{
								mob.getAI().setIntentionFollow(_baium);
							}
						}
					}
					
					startScriptTimer("SELECT_TARGET", 5000, npc);
				}
				break;
			}
			case "CHECK_ATTACK":
			{
				if ((npc != null) && ((_lastAttack + 1800000) < System.currentTimeMillis()))
				{
					notifyEvent("CLEAR_ZONE", null, null);
					addSpawn(BAIUM_STONE, LOCATION_BAIUM_SPAWN, false, 0);
					setStatus(ALIVE);
				}
				else if (npc != null)
				{
					if (((_lastAttack + 300000) < System.currentTimeMillis()) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.75)))
					{
						npc.setTarget(npc);
						npc.doCast(HEAL_OF_BAIUM.getSkill());
					}
					
					startScriptTimer("CHECK_ATTACK", 60000, npc);
				}
				break;
			}
			case "CLEAR_STATUS":
			{
				clearStatus();
				break;
			}
			case "CLEAR_ZONE":
			{
				clearZone();
				break;
			}
			case "MANAGE_SKILLS":
			{
				if (npc != null)
				{
					manageSkills(npc);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method updates AI parameters based on health ratios and handles specific boss behaviors.<br>
	 * It also manages special skill triggers for different NPC types.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used for the attack, or {@code null} if it was a basic attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		_lastAttack = System.currentTimeMillis();
		if (npc.getId() == BAIUM)
		{
			if (npc.getId() == BAIUM)
			{
				if ((attacker.getMountType() == MountType.STRIDER) && !attacker.isAffectedBySkill(ANTI_STRIDER.getSkillId()) && !npc.isSkillDisabled(ANTI_STRIDER.getSkill()))
				{
					npc.setTarget(attacker);
					npc.doCast(ANTI_STRIDER.getSkill());
				}
				
				if (skill == null)
				{
					refreshAiParams(attacker, npc, (damage * 1000));
				}
				else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.25))
				{
					refreshAiParams(attacker, npc, ((damage / 3) * 100));
				}
				else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.5))
				{
					refreshAiParams(attacker, npc, (damage * 20));
				}
				else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.75))
				{
					refreshAiParams(attacker, npc, (damage * 10));
				}
				else
				{
					refreshAiParams(attacker, npc, ((damage / 3) * 20));
				}
				
				manageSkills(npc);
			}
		}
		else
		{
			final Attackable mob = npc.asAttackable();
			final Creature mostHated = mob.getMostHated();
			if ((getRandom(100) < 10) && SkillCaster.checkUseConditions(mob, SPEAR_ATTACK.getSkill()))
			{
				if ((mostHated != null) && (npc.calculateDistance3D(mostHated) < 1000) && ZONE.isCharacterInZone(mostHated))
				{
					mob.setTarget(mostHated);
					mob.doCast(SPEAR_ATTACK.getSkill());
				}
				else if (ZONE.isCharacterInZone(attacker))
				{
					mob.setTarget(attacker);
					mob.doCast(SPEAR_ATTACK.getSkill());
				}
			}
			
			if ((getRandom(100) < 5) && (npc.getCurrentHp() < (npc.getMaxHp() * 0.5)) && SkillCaster.checkUseConditions(mob, ANGEL_HEAL.getSkill()))
			{
				npc.setTarget(npc);
				npc.doCast(ANGEL_HEAL.getSkill());
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles the death logic for the boss.<br>
	 * It updates the status to dead and schedules the next respawn time.<br>
	 * It also manages quest timers and spawns new objects in the zone.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (ZONE.isCharacterInZone(killer))
		{
			setStatus(DEAD);
			addSpawn(TELE_CUBE, LOCATION_TELEPORT_CUBE, false, 900000);
			ZONE.broadcastPacket(new PlaySound("BS01_D"));
			
			final long baseIntervalMillis = GrandBossConfig.BAIUM_SPAWN_INTERVAL * 3600000;
			final long randomRangeMillis = GrandBossConfig.BAIUM_SPAWN_RANDOM * 3600000;
			final long respawnTime = baseIntervalMillis + getRandom(-randomRangeMillis, randomRangeMillis);
			setRespawn(respawnTime);
			startScriptTimer("CLEAR_STATUS", respawnTime);
			startScriptTimer("CLEAR_ZONE", 900000);
			cancelScriptTimer("CHECK_ATTACK", npc);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} spots a {@code Creature}.<br>
	 * This method updates AI parameters based on the health of the {@code Npc} and the category of the target.<br>
	 * It also triggers skill management for the {@code Npc}.
	 * @param npc The {@code Npc} that sees the creature.
	 * @param creature The {@code Creature} that was spotted.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (!ZONE.isInsideZone(creature) || (creature.isNpc() && (creature.getId() == BAIUM_STONE)))
		{
			return;
		}
		
		if (creature.isPlayer() && !creature.isDead() && (_standbyPlayer == null))
		{
			_standbyPlayer = creature.asPlayer();
		}
		
		if (creature.isInCategory(CategoryType.CLERIC_GROUP))
		{
			final double currentHp = npc.getCurrentHp();
			final int maxHp = npc.getMaxHp();
			if (currentHp < (maxHp * 0.25))
			{
				refreshAiParams(creature, npc, 10000);
			}
			else if (currentHp < (maxHp * 0.5))
			{
				refreshAiParams(creature, npc, 10000, 6000);
			}
			else if (currentHp < (maxHp * 0.75))
			{
				refreshAiParams(creature, npc, 10000, 3000);
			}
			else
			{
				refreshAiParams(creature, npc, 10000, 2000);
			}
		}
		else
		{
			refreshAiParams(creature, npc, 10000, 1000);
		}
		
		manageSkills(npc);
	}
	
	/**
	 * Handles the logic executed after a spell is finished.<br>
	 * This method manages skill timers and boss teleportation.
	 * @param npc The {@code Npc} that cast the spell.
	 * @param player The {@code Player} who was targeted by the spell.
	 * @param skill The {@code Skill} object representing the finished ability.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		startScriptTimer("MANAGE_SKILLS", 1000, npc);
		if (!ZONE.isCharacterInZone(npc) && (_baium != null))
		{
			_baium.teleToLocation(LOCATION_BAIUM_SPAWN);
		}
	}
	
	/**
	 * Removes the boss instance from the game world.<br>
	 * This method calls {@code deleteMe()} on the internal instance if it exists.<br>
	 * It then proceeds to call the superclass unload logic.
	 * @param removeFromList Determines whether to remove this object from the managed list.
	 */
	@Override
	public void unload(boolean removeFromList)
	{
		if (_baium != null)
		{
			_baium.deleteMe();
		}
		
		super.unload(removeFromList);
	}
	
	/**
	 * Resets the boss status and respawns the Baium stone.
	 */
	private void clearStatus()
	{
		setStatus(ALIVE);
		addSpawn(BAIUM_STONE, LOCATION_BAIUM_SPAWN, false, 0);
	}
	
	/**
	 * Teleports the players out of the Baium zone and removes the creatures inside it.
	 */
	private void clearZone()
	{
		for (Creature creature : ZONE.getCharactersInside())
		{
			if (creature != null)
			{
				if (creature.isNpc())
				{
					creature.deleteMe();
				}
				else if (creature.isPlayer())
				{
					notifyEvent("teleportOut", null, creature.asPlayer());
				}
			}
		}
	}
	
	/**
	 * Updates the AI parameters for a specific {@code Npc}.<br>
	 * This method is called when an attack occurs to recalculate behavior.
	 * @param attacker The {@code Creature} performing the action.
	 * @param npc The {@code Npc} whose AI needs updating.
	 * @param damage The amount of {@code int} damage dealt.
	 */
	private void refreshAiParams(Creature attacker, Npc npc, int damage)
	{
		refreshAiParams(attacker, npc, damage, damage);
	}
	
	/**
	 * Updates the AI parameters for an {@code Npc} based on combat actions.<br>
	 * This method calculates a new aggro value and assigns it to the correct quest slot.<br>
	 * It identifies which creature is currently being targeted by the boss.
	 * @param attacker The {@code Creature} performing the action.
	 * @param npc The {@code Npc} instance whose AI parameters are being updated.
	 * @param damage The amount of damage dealt during the interaction.
	 * @param aggro The current base aggro level used for threshold checks.
	 */
	private void refreshAiParams(Creature attacker, Npc npc, int damage, int aggro)
	{
		final int newAggroVal = damage + getRandom(3000);
		final int aggroVal = aggro + 1000;
		final NpcVariables vars = npc.getVariables();
		for (int i = 0; i < 3; i++)
		{
			if (attacker == vars.getObject("c_quest" + i, Creature.class))
			{
				if (vars.getInt("i_quest" + i) < aggroVal)
				{
					vars.set("i_quest" + i, newAggroVal);
				}
				return;
			}
		}
		
		final int index = MathUtil.getIndexOfMinValue(vars.getInt("i_quest0"), vars.getInt("i_quest1"), vars.getInt("i_quest2"));
		vars.set("i_quest" + index, newAggroVal);
		vars.set("c_quest" + index, attacker);
	}
	
	/**
	 * Retrieves the current status of the boss.<br>
	 * This method queries the {@code GrandBossManager} for the specific NPC ID.
	 * @return The integer status value of the boss.
	 */
	private int getStatus()
	{
		return GrandBossManager.getInstance().getStatus(BAIUM);
	}
	
	/**
	 * Registers a new boss into the global manager.<br>
	 * This method updates the {@code GrandBossManager} instance.
	 * @param grandboss The {@code GrandBoss} object to be added.
	 */
	private void addBoss(GrandBoss grandboss)
	{
		GrandBossManager.getInstance().addBoss(grandboss);
	}
	
	/**
	 * Updates the current status of the {@code Baium} NPC.<br>
	 * This method communicates with the {@code GrandBossManager}.
	 * @param status The new status value to apply.
	 */
	private void setStatus(int status)
	{
		GrandBossManager.getInstance().setStatus(BAIUM, status);
	}
	
	/**
	 * Updates the boss respawn time in the manager.<br>
	 * This method calculates the new timestamp by adding {@code respawnTime} to the current system time.
	 * @param respawnTime The amount of time to wait before the boss can respawn.
	 */
	private void setRespawn(long respawnTime)
	{
		GrandBossManager.getInstance().getStatSet(BAIUM).set("respawn_time", (System.currentTimeMillis() + respawnTime));
	}
	
	/**
	 * Handles the logic for selecting and casting skills based on the NPC's health.<br>
	 * It updates quest variables and identifies the primary target from {@code NpcVariables}.<br>
	 * The method chooses a skill depending on the current health ratio of the {@code npc}.<br>
	 * If conditions are met, it sets the target and initiates the cast.
	 * @param npc The {@code Npc} instance to manage skills for.
	 */
	private void manageSkills(Npc npc)
	{
		if (npc.isCastingNow(SkillCaster::isAnyNormalType) || npc.isCoreAIDisabled() || !npc.isInCombat())
		{
			return;
		}
		
		final NpcVariables vars = npc.getVariables();
		for (int i = 0; i < 3; i++)
		{
			final Creature attacker = vars.getObject("c_quest" + i, Creature.class);
			if ((attacker == null) || ((npc.calculateDistance3D(attacker) > 9000) || attacker.isDead()))
			{
				vars.set("i_quest" + i, 0);
			}
		}
		
		final int index = MathUtil.getIndexOfMaxValue(vars.getInt("i_quest0"), vars.getInt("i_quest1"), vars.getInt("i_quest2"));
		final Creature creature = vars.getObject("c_quest" + index, Creature.class);
		final int i2 = vars.getInt("i_quest" + index);
		if ((i2 > 0) && (getRandom(100) < 70))
		{
			vars.set("i_quest" + index, 500);
		}
		
		SkillHolder skillToCast = null;
		if ((creature != null) && !creature.isDead())
		{
			final double currentHp = npc.getCurrentHp();
			final int maxHp = npc.getMaxHp();
			if (currentHp > (maxHp * 0.75))
			{
				if (getRandom(100) < 10)
				{
					skillToCast = ENERGY_WAVE;
				}
				else if (getRandom(100) < 10)
				{
					skillToCast = EARTH_QUAKE;
				}
				else
				{
					skillToCast = BAIUM_ATTACK;
				}
			}
			else if (currentHp > (maxHp * 0.5))
			{
				if (getRandom(100) < 10)
				{
					skillToCast = GROUP_HOLD;
				}
				else if (getRandom(100) < 10)
				{
					skillToCast = ENERGY_WAVE;
				}
				else if (getRandom(100) < 10)
				{
					skillToCast = EARTH_QUAKE;
				}
				else
				{
					skillToCast = BAIUM_ATTACK;
				}
			}
			else if (currentHp > (maxHp * 0.25))
			{
				if (getRandom(100) < 10)
				{
					skillToCast = THUNDERBOLT;
				}
				else if (getRandom(100) < 10)
				{
					skillToCast = GROUP_HOLD;
				}
				else if (getRandom(100) < 10)
				{
					skillToCast = ENERGY_WAVE;
				}
				else if (getRandom(100) < 10)
				{
					skillToCast = EARTH_QUAKE;
				}
				else
				{
					skillToCast = BAIUM_ATTACK;
				}
			}
			else if (getRandom(100) < 10)
			{
				skillToCast = THUNDERBOLT;
			}
			else if (getRandom(100) < 10)
			{
				skillToCast = GROUP_HOLD;
			}
			else if (getRandom(100) < 10)
			{
				skillToCast = ENERGY_WAVE;
			}
			else if (getRandom(100) < 10)
			{
				skillToCast = EARTH_QUAKE;
			}
			else
			{
				skillToCast = BAIUM_ATTACK;
			}
		}
		
		if ((skillToCast != null) && SkillCaster.checkUseConditions(npc, skillToCast.getSkill()))
		{
			npc.setTarget(creature);
			npc.doCast(skillToCast.getSkill());
		}
	}
	
	/**
	 * Handles the initial interaction between an {@code Npc} and a {@code Player}.<br>
	 * It returns the path to the dialogue file for the specific NPC.
	 * @param npc The {@code Npc} entity that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the HTML dialogue file path.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code Baium} class.<br>
	 * It initializes a new instance of the {@code Baium} object.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Baium();
	}
}
