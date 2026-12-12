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
package quests.Q00311_ExpulsionOfEvilSpirits;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * Expulsion of Evil Spirits (311)
 * @author Trevor The Third
 */
public class Q00311_ExpulsionOfEvilSpirits extends Quest
{
	// NPCs
	private static final int CHAIREN = 32655;
	private static final int RAGNA_ORC = 22691;
	private static final int RAGNA_ORC_WARRIOR = 22692;
	private static final int RAGNA_ORC_HERO = 22693;
	private static final int RAGNA_ORC_COMMANDER = 22694;
	private static final int RAGNA_ORC_HEALER = 22695;
	private static final int RAGNA_ORC_SHAMAN = 22696;
	private static final int RAGNA_ORC_SEER = 22697;
	private static final int RAGNA_ORC_ARCHER = 22698;
	private static final int RAGNA_ORC_SNIPER = 22699;
	private static final int VARANGKAS_DRE_VANUL = 22701;
	private static final int VARANGKA_DESTROYER = 22702;
	private static final int GUARDIAN_OF_THE_ALTAR = 18811;
	private static final int DARK_SHAMAN_VARANGKA = 18808;
	private static final int VARANGKAS_CONFIDANT = 18809;
	private static final int VARANGKAS_SERVANT = 18810;
	private static final int VARANGKAS_GUARDIAN = 18836;
	private static final Map<Integer, Double> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(RAGNA_ORC, 0.694);
		MONSTERS.put(RAGNA_ORC_WARRIOR, 0.716);
		MONSTERS.put(RAGNA_ORC_HERO, 0.736);
		MONSTERS.put(RAGNA_ORC_COMMANDER, 0.712);
		MONSTERS.put(RAGNA_ORC_HEALER, 0.698);
		MONSTERS.put(RAGNA_ORC_SHAMAN, 0.692);
		MONSTERS.put(RAGNA_ORC_SEER, 0.640);
		MONSTERS.put(RAGNA_ORC_ARCHER, 0.716);
		MONSTERS.put(RAGNA_ORC_SNIPER, 0.752);
		MONSTERS.put(VARANGKAS_DRE_VANUL, 0.716);
		MONSTERS.put(VARANGKA_DESTROYER, 0.662);
		MONSTERS.put(GUARDIAN_OF_THE_ALTAR, 0.0);
		MONSTERS.put(DARK_SHAMAN_VARANGKA, 0.7);
		MONSTERS.put(VARANGKAS_CONFIDANT, 0.694);
		MONSTERS.put(VARANGKAS_SERVANT, 0.694);
		MONSTERS.put(VARANGKAS_GUARDIAN, 0.694);
	}
	
	// Locations
	private static final Location GUARDIAN_OF_THE_ALTAR_LOCATION_SPAWN = new Location(74120, -101920, -960, 32760);
	private static final Location SHAMAN_LOCATION_SPAWN = new Location(74914, -101922, -967, 0);
	private static final Location OUTSIDE_ALTAR_LOCATION = new Location(71986, -103443, -1000, 0);
	
	// Items
	private static final int PROTECTION_SOULS_PENDANT = 14848;
	private static final int SOUL_CORE_CONTAINING_EVIL_SPIRIT = 14881;
	private static final int RAGNA_ORCS_AMULET = 14882;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	private static final int SOUL_CORE_COUNT = 10;
	private static final int RAGNA_ORCS_KILLS_COUNT = 100;
	private static final int DEBUFF_SKILL_ID = 6148;
	private static final double ALTAR_GUARDIAN_INV_THERSHOLD = 0.05;
	private static final double SHAMAN_FIRST_INV_THERSHOLD = 0.75;
	private static final double SHAMAN_SECOND_INV_THERSHOLD = 0.5;
	private static final double SHAMAN_THIRD_INV_THERSHOLD = 0.25;
	private static final int GUARDIANS_SPAWN_COUNT = 2;
	private static final int GUARDIANS_SPAWN_MAX = 4;
	private static final int GUARDIANS_SPAWN_DELAY = 60000; // 1min
	private static final int DESPAWN_DELAY = 600000; // 10min
	protected static final ZoneType ALTARZONE = ZoneManager.getInstance().getZoneById(20201);
	protected static Npc _altarGuardian;
	private static Npc _varangkaShaman;
	private static long respawnTime = 0;
	
	/**
	 * Initializes quest NPCs, zones, kill/attack listeners, and registered items,<br>
	 * then schedules the altar guardian spawn based on the last saved respawn timestamp.
	 */
	public Q00311_ExpulsionOfEvilSpirits()
	{
		super(311);
		addStartNpc(CHAIREN);
		addTalkId(CHAIREN);
		addEnterZoneId(ALTARZONE.getId());
		addAttackId(GUARDIAN_OF_THE_ALTAR);
		addAttackId(DARK_SHAMAN_VARANGKA);
		addKillId(MONSTERS.keySet());
		registerQuestItems(SOUL_CORE_CONTAINING_EVIL_SPIRIT, RAGNA_ORCS_AMULET);
		
		respawnTime = GlobalVariablesManager.getInstance().getLong("VarangkaRespawn", 0);
		GlobalVariablesManager.getInstance().set("VarangkaRespawn", respawnTime);
		if ((respawnTime == 0) || ((respawnTime - System.currentTimeMillis()) < 0))
		{
			startScriptTimer("ALTAR_SPAWN", 5000);
		}
		else
		{
			startScriptTimer("ALTAR_SPAWN", respawnTime - System.currentTimeMillis());
		}
	}
	
	/**
	 * Handles dialogue transitions and reward exchange events.
	 * @param event event identifier (HTML link id)
	 * @param npc the NPC associated with the event, if any
	 * @param player the player triggering the event
	 * @return the next HTML page to display, or {@code null} if none
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		
		switch (event)
		{
			case "cheiren_q0311_03.htm":
			case "cheiren_q0311_04.htm":
			{
				final QuestState qs = getQuestState(player, false);
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				if (event.equals("cheiren_q0311_04.htm"))
				{
					qs.startQuest();
				}
				
				htmltext = event;
				break;
			}
			case "cheiren_q0311_15.html":
			{
				final QuestState qs = getQuestState(player, false);
				if ((qs == null) || !qs.isCond(1))
				{
					return null;
				}
				
				htmltext = event;
				break;
			}
			case "cheiren_q0311_11.html":
			{
				final QuestState qs = getQuestState(player, false);
				if (!qs.isCond(1))
				{
					return null;
				}
				
				if (getQuestItemsCount(player, SOUL_CORE_CONTAINING_EVIL_SPIRIT) >= SOUL_CORE_COUNT)
				{
					takeItems(player, SOUL_CORE_CONTAINING_EVIL_SPIRIT, SOUL_CORE_COUNT);
					giveItems(player, PROTECTION_SOULS_PENDANT, 1);
					htmltext = event;
				}
				else
				{
					htmltext = "cheiren_q0311_12.html";
				}
				break;
			}
			case "cheiren_q0311_13.html":
			{
				final QuestState qs = getQuestState(player, false);
				if (!qs.isCond(1))
				{
					return null;
				}
				
				// Retail only lets the mission go once nothing is left to trade in.
				if (hasAtLeastOneQuestItem(player, SOUL_CORE_CONTAINING_EVIL_SPIRIT, RAGNA_ORCS_AMULET))
				{
					htmltext = "cheiren_q0311_14.html";
					break;
				}
				
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles quest timers for the altar spawn, the area checks, the guardian waves and the wave spawns.
	 * @param event timer name
	 * @param npc the NPC associated with the timer, if any
	 * @param player the player associated with the timer, if any
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ALTAR_SPAWN":
			{
				if (!checkIfSpawned(GUARDIAN_OF_THE_ALTAR))
				{
					_altarGuardian = addSpawn(GUARDIAN_OF_THE_ALTAR, GUARDIAN_OF_THE_ALTAR_LOCATION_SPAWN, false, 0);
					GlobalVariablesManager.getInstance().set("VarangkaRespawn", 0);
					for (Player playerInside : ALTARZONE.getPlayersInside())
					{
						startScriptTimer("ZONE_CHECK", 1000, playerInside);
					}
				}
				break;
			}
			case "CHECK_AREA":
			{
				if (checkIfSpawned(DARK_SHAMAN_VARANGKA))
				{
					startScriptTimer("CHECK_AREA", DESPAWN_DELAY);
				}
				else
				{
					_altarGuardian.setCurrentHp(_altarGuardian.getMaxHp());
					_altarGuardian.setInvul(false);
				}
				break;
			}
			case "CLEAR_AREA":
			{
				for (Creature creature : ALTARZONE.getCharactersInside())
				{
					if ((creature instanceof Attackable) && (creature.getId() >= DARK_SHAMAN_VARANGKA) && (creature.getId() <= (RAGNA_ORC_SNIPER)))
					{
						creature.deleteMe();
					}
				}
				break;
			}
			case "SPAWN_GUARDIANS":
			{
				if (checkIfSpawned(DARK_SHAMAN_VARANGKA))
				{
					int _count = 0;
					for (Creature creature : ALTARZONE.getCharactersInside())
					{
						if ((creature instanceof Attackable) && (creature.getId() == VARANGKAS_GUARDIAN))
						{
							_count++;
						}
					}
					
					if (_count < GUARDIANS_SPAWN_MAX)
					{
						final int spawnCount = (GUARDIANS_SPAWN_MAX - _count) >= 2 ? GUARDIANS_SPAWN_COUNT : 1;
						for (int i = 0; i < spawnCount; i++)
						{
							final Npc spawn = addSpawn(VARANGKAS_GUARDIAN, _varangkaShaman.getX() + Rnd.get(10, 50), _varangkaShaman.getY() + Rnd.get(10, 50), _varangkaShaman.getZ(), 0, false, DESPAWN_DELAY);
							attackPlayer(_varangkaShaman, spawn);
						}
					}
				}
				startScriptTimer("SPAWN_GUARDIANS", GUARDIANS_SPAWN_DELAY);
				break;
			}
			case "SPAWN_WAVE":
			{
				if (checkIfSpawned(DARK_SHAMAN_VARANGKA))
				{
					final Npc spawn1 = addSpawn(RAGNA_ORC_HERO, _varangkaShaman.getX() + Rnd.get(10, 50), _varangkaShaman.getY() + Rnd.get(10, 50), _varangkaShaman.getZ(), 0, false, DESPAWN_DELAY);
					final Npc spawn2 = addSpawn(RAGNA_ORC_SEER, _varangkaShaman.getX() + Rnd.get(10, 50), _varangkaShaman.getY() + Rnd.get(10, 50), _varangkaShaman.getZ(), 0, false, DESPAWN_DELAY);
					attackPlayer(_varangkaShaman, spawn1);
					attackPlayer(_varangkaShaman, spawn2);
				}
				break;
			}
			case "ZONE_CHECK":
			{
				if ((_altarGuardian == null) || !ALTARZONE.isCharacterInZone(player))
				{
					return;
				}
				
				final QuestState qs = getQuestState(player, false);
				if ((qs != null) && hasQuestItems(player, PROTECTION_SOULS_PENDANT))
				{
					return;
				}
				
				castDebuffAndKick(player);
				startScriptTimer("ZONE_CHECK", 3000, player);
				break;
			}
		}
	}
	
	/**
	 * Builds the dialogue shown when a player talks to Chairen, based on quest state and whether the player is currently carrying quest items.
	 * @param npc the NPC being talked to
	 * @param player the talking player
	 * @return the HTML page to display
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "cheiren_q0311_01.htm" : "cheiren_q0311_02.htm";
		}
		else if (qs.isStarted())
		{
			htmltext = hasAtLeastOneQuestItem(player, RAGNA_ORCS_AMULET, SOUL_CORE_CONTAINING_EVIL_SPIRIT) ? "cheiren_q0311_06.html" : "cheiren_q0311_05.html";
		}
		
		return htmltext;
	}
	
	/**
	 * Starts the pendant/debuff check loop for a player entering the altar zone.
	 * @param creature the entering creature
	 * @param zone the zone entered
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			startScriptTimer("ZONE_CHECK", 1000, player);
		}
	}
	
	/**
	 * Handles HP-threshold triggers on the altar guardian and dark shaman — spawning the shaman/guardian waves and toggling invulnerability phases.
	 * @param npc the NPC being attacked
	 * @param player the attacking player
	 * @param damage damage dealt
	 * @param isPet whether the attacker was a pet/summon
	 */
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isPet)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		switch (npc.getId())
		{
			case GUARDIAN_OF_THE_ALTAR:
			{
				if (!hasQuestItems(player, PROTECTION_SOULS_PENDANT))
				{
					startScriptTimer("ZONE_CHECK", 1000, player);
				}
				
				if (npc.getCurrentHp() > (npc.getMaxHp() * ALTAR_GUARDIAN_INV_THERSHOLD))
				{
					return;
				}
				
				if (!_altarGuardian.isInvul())
				{
					_altarGuardian.setInvul(true);
					_varangkaShaman = addSpawn(DARK_SHAMAN_VARANGKA, SHAMAN_LOCATION_SPAWN, false, DESPAWN_DELAY);
					attackPlayer(_altarGuardian, _varangkaShaman);
					startScriptTimer("SPAWN_GUARDIANS", GUARDIANS_SPAWN_DELAY);
					startScriptTimer("CHECK_AREA", DESPAWN_DELAY, npc);
				}
				break;
			}
			case DARK_SHAMAN_VARANGKA:
			{
				if (_varangkaShaman.isInvul())
				{
					int _count = 0;
					for (Creature creature : ALTARZONE.getCharactersInside())
					{
						if ((creature instanceof Attackable) && (creature.getId() >= RAGNA_ORC_WARRIOR) && (creature.getId() <= (RAGNA_ORC_SEER)))
						{
							_count++;
						}
					}
					
					if (_count == 0)
					{
						_varangkaShaman.setInvul(false);
					}
				}
				
				final int valShamanVarangka = npc.getScriptValue();
				if (valShamanVarangka >= 3)
				{
					return;
				}
				
				if (npc.getCurrentHp() > (npc.getMaxHp() * SHAMAN_FIRST_INV_THERSHOLD))
				{
					return;
				}
				
				if ((valShamanVarangka == 1) && (npc.getCurrentHp() > (npc.getMaxHp() * SHAMAN_SECOND_INV_THERSHOLD)))
				{
					return;
				}
				
				if ((valShamanVarangka == 2) && (npc.getCurrentHp() > (npc.getMaxHp() * SHAMAN_THIRD_INV_THERSHOLD)))
				{
					return;
				}
				
				npc.setScriptValue(valShamanVarangka + 1);
				_varangkaShaman.setInvul(true);
				startScriptTimer("SPAWN_WAVE", 200);
				break;
			}
		}
	}
	
	/**
	 * Awards quest progress on monster kills: clears zone state on boss deaths, tracks Ragna Orc kill counts toward soul cores, and rolls amulet drops.
	 * @param npc the killed NPC
	 * @param killer the player who landed the kill
	 * @param isSummon whether the kill was made by a summon
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, 1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		switch (npc.getId())
		{
			case GUARDIAN_OF_THE_ALTAR:
			{
				_altarGuardian = null;
				cancelScriptTimers("CHECK_AREA");
				startScriptTimer("CLEAR_AREA", 500);
				
				takeItems(qs.getPlayer(), PROTECTION_SOULS_PENDANT, 1);
				
				final long respawn = Rnd.get(14400000, 28800000);
				GlobalVariablesManager.getInstance().set("VarangkaRespawn", System.currentTimeMillis() + respawn);
				startScriptTimer("ALTAR_SPAWN", respawn);
				break;
			}
			case DARK_SHAMAN_VARANGKA:
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (checkIfSpawned(GUARDIAN_OF_THE_ALTAR))
				{
					_altarGuardian.doDie(killer);
				}
				
				_varangkaShaman = null;
				cancelScriptTimers("SPAWN_GUARDIANS");
				break;
			}
		}
		
		final Player member = qs.getPlayer();
		final int count = qs.getMemoStateEx(1) + 1;
		if ((count >= RAGNA_ORCS_KILLS_COUNT) && (getRandom(20) < ((count % 100) + 1)))
		{
			qs.setMemoStateEx(1, 0);
			giveItems(member, SOUL_CORE_CONTAINING_EVIL_SPIRIT, 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		else
		{
			qs.setMemoStateEx(1, count);
		}
		
		if (Rnd.get(1d) < MONSTERS.get(npc.getId()))
		{
			giveItems(member, RAGNA_ORCS_AMULET, 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	/**
	 * Sets a spawned NPC to attack whoever the trigger NPC is currently targeting, falling back to a random player in the zone if no target is set.
	 * @param targetTrigger the NPC whose current target should be copied
	 * @param spawnedNpc the NPC to send into attack mode
	 */
	private void attackPlayer(Npc targetTrigger, Npc spawnedNpc)
	{
		if (targetTrigger.getTarget() != null)
		{
			final Player targetPlayer = targetTrigger.getTarget().asPlayer();
			spawnedNpc.setRunning();
			spawnedNpc.asAttackable().addDamageHate(targetPlayer, 1, 99999);
			spawnedNpc.getAI().setIntentionAttack(targetPlayer);
		}
		else
		{
			final List<Player> players = ALTARZONE.getPlayersInside();
			final Player target = (!players.isEmpty()) ? players.get(getRandom(0, (players.size() - 1))) : null;
			
			if (target != null)
			{
				spawnedNpc.setRunning();
				spawnedNpc.asAttackable().addDamageHate(target, 1, 99999);
				spawnedNpc.getAI().setIntentionAttack(target);
			}
			else
			{
				spawnedNpc.getAI().setIntentionActive();
			}
		}
	}
	
	/**
	 * Checks whether an NPC with the given id is currently present in the altar zone.
	 * @param npcId the NPC id to look for
	 * @return {@code true} if at least one matching NPC is in the zone
	 */
	private boolean checkIfSpawned(int npcId)
	{
		for (Creature creature : ALTARZONE.getCharactersInside())
		{
			if (creature.getId() == npcId)
			{
				return true;
			}
		}
		return false;
	}
	
	/**
	 * Debuffs a player who stays in the altar zone without the protection pendant and teleports them out.
	 * @param player the player to punish
	 */
	private void castDebuffAndKick(Player player)
	{
		for (BuffInfo info : player.getEffectList().getDebuffs())
		{
			if (info.getSkill().getId() == DEBUFF_SKILL_ID)
			{
				info.getEffected().getEffectList().stopSkillEffects(SkillFinishType.REMOVED, DEBUFF_SKILL_ID);
			}
		}
		
		_altarGuardian.broadcastPacket(new MagicSkillUse(_altarGuardian, player, DEBUFF_SKILL_ID, 1, 1000, 0));
		SkillData.getInstance().getSkill(DEBUFF_SKILL_ID, 1).applyEffects(_altarGuardian, player);
		player.teleToLocation(OUTSIDE_ALTAR_LOCATION, true);
	}
}