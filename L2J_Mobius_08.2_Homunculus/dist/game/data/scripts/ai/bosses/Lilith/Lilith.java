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
package ai.bosses.Lilith;

import java.util.Calendar;
import java.util.Collection;
import java.util.List;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.data.xml.MapRegionData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the artificial intelligence for the {@code Lilith} boss.<br>
 * It manages combat behaviors, skill usage, and special mechanics during encounters.
 * @author LasTravel, NviX
 * @URL http://boards.lineage2.com/showpost.php?p=3386784&postcount=6<br>
 * @video https://www.youtube.com/watch?v=H3MuIwUjjD4
 */
public class Lilith extends Script
{
	// Status
	private static final int ALIVE = 0;
	private static final int FIGHTING = 1;
	private static final int DEAD = 2;
	
	// NPCs
	private static final int LILITH = 29336;
	private static final int EXIST_CUBIC = 31124;
	private static final int LILITH_CUBIC = 31118;
	// @formatter:off
	private static final int[] LILITH_MINIONS = {29337, 29338, 29339};
	// @formatter:on
	private static final int[] ALL_MOBS =
	{
		LILITH,
		LILITH_MINIONS[0],
		LILITH_MINIONS[1],
	};
	
	// Misc
	private static final Location ENTER_LILITH_LOC = new Location(184449, -9032, -5499);
	private static final ZoneType BOSS_ZONE = ZoneManager.getInstance().getZoneById(12005);
	private static final ZoneType PRE_LILITH_ZONE = ZoneManager.getInstance().getZoneById(12006);
	
	// Others
	private static long _lastAction;
	private static Npc _lilithBoss;
	private GrandBoss _tempLilith = null;
	
	/**
	 * Initializes the {@code Lilith} boss logic.<br>
	 * Registers all necessary talk IDs and NPC interactions.<br>
	 * Sets up event listeners for attacks, kills, and skills.<br>
	 * Checks the current status of the boss to handle respawning or unlocking.
	 */
	public Lilith()
	{
		addTalkId(EXIST_CUBIC, LILITH_CUBIC);
		addStartNpc(EXIST_CUBIC, LILITH_CUBIC);
		addFirstTalkId(EXIST_CUBIC, LILITH_CUBIC);
		addAttackId(ALL_MOBS);
		addKillId(ALL_MOBS);
		addSkillSeeId(ALL_MOBS);
		
		// Unlock
		final StatSet info = GrandBossManager.getInstance().getStatSet(LILITH);
		final int status = GrandBossManager.getInstance().getStatus(LILITH);
		if (status == DEAD)
		{
			final long time = info.getLong("respawn_time") - System.currentTimeMillis();
			if (time > 0)
			{
				startScriptTimer("unlock_lilith", time);
			}
			else
			{
				_tempLilith = (GrandBoss) addSpawn(LILITH, -126920, -234182, -15563, 0, false, 0);
				GrandBossManager.getInstance().addBoss(_tempLilith);
				GrandBossManager.getInstance().setStatus(LILITH, ALIVE);
			}
		}
		else
		{
			_tempLilith = (GrandBoss) addSpawn(LILITH, -126920, -234182, -15563, 0, false, 0);
			GrandBossManager.getInstance().addBoss(_tempLilith);
			GrandBossManager.getInstance().setStatus(LILITH, ALIVE);
		}
	}
	
	/**
	 * Handles specific game events for the Lilith boss.<br>
	 * This method processes logic such as spawning remnants and managing timers.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the super class {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "cancel_timers":
			{
				cancelScriptTimer("check_activity_task");
				
				cancelScriptTimer("end_lilith");
				break;
			}
			case "exist":
			{
				player.teleToLocation(TeleportWhereType.TOWN);
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timer events for the Lilith boss.
	 * @param event The name of the timer event to be processed.
	 * @param npc The {@code Npc} instance associated with the event.
	 * @param player The {@code Player} instance associated with the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "unlock_lilith":
			{
				_tempLilith = (GrandBoss) addSpawn(LILITH, -126920, -234182, -15563, 0, false, 0);
				GrandBossManager.getInstance().addBoss(_tempLilith);
				GrandBossManager.getInstance().setStatus(LILITH, ALIVE);
				break;
			}
			case "check_activity_task":
			{
				if ((_lastAction + 900000) < System.currentTimeMillis())
				{
					GrandBossManager.getInstance().setStatus(LILITH, ALIVE);
					for (Creature creature : BOSS_ZONE.getCharactersInside())
					{
						if (creature != null)
						{
							if (creature.isNpc())
							{
								creature.deleteMe();
							}
							else if (creature.isPlayer())
							{
								creature.teleToLocation(MapRegionData.getInstance().getTeleToLocation(creature, TeleportWhereType.TOWN));
							}
						}
					}
					
					startScriptTimer("end_lilith", 2000);
				}
				else
				{
					startScriptTimer("check_activity_task", 60000);
				}
				break;
			}
			case "end_lilith":
			{
				notifyEvent("cancel_timers", null, null);
				if (_lilithBoss != null)
				{
					_lilithBoss.deleteMe();
				}
				
				BOSS_ZONE.oustAllPlayers();
				PRE_LILITH_ZONE.oustAllPlayers();
				if (GrandBossManager.getInstance().getStatus(LILITH) != DEAD)
				{
					GrandBossManager.getInstance().setStatus(LILITH, ALIVE);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the interaction logic when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks for party requirements and level constraints before teleporting players.<br>
	 * This method also manages the spawning of the boss based on current status.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the HTML message to display, or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int _lilithStatus = GrandBossManager.getInstance().getStatus(LILITH);
		final int npcId = npc.getId();
		if ((npcId == LILITH_CUBIC) && (_lilithStatus > ALIVE))
		{
			return "31118-01.html";
		}
		
		if (!player.isInParty())
		{
			final NpcHtmlMessage packet = new NpcHtmlMessage(npc.getObjectId());
			packet.setHtml(getHtm(player, "31118-02.html"));
			packet.replace("%min%", Integer.toString(GrandBossConfig.LILITH_MIN_PLAYERS));
			player.sendPacket(packet);
			return null;
		}
		
		final Party party = player.getParty();
		final boolean isInCC = party.isInCommandChannel();
		final boolean isPartyLeader = (isInCC) ? party.getCommandChannel().isLeader(player) : party.isLeader(player);
		if (!isPartyLeader)
		{
			return "31118-03.html";
		}
		
		final List<Player> members = (isInCC) ? party.getCommandChannel().getMembers() : party.getMembers();
		
		final int memberSize = members.size();
		if ((memberSize < GrandBossConfig.LILITH_MIN_PLAYERS) || (memberSize > GrandBossConfig.LILITH_MAX_PLAYERS))
		{
			final NpcHtmlMessage packet = new NpcHtmlMessage(npc.getObjectId());
			packet.setHtml(getHtm(player, "31118-02.html"));
			packet.replace("%min%", Integer.toString(GrandBossConfig.LILITH_MIN_PLAYERS));
			player.sendPacket(packet);
			return null;
		}
		
		for (Player member : members)
		{
			if (member.getLevel() < GrandBossConfig.LILITH_MIN_PLAYER_LEVEL)
			{
				final NpcHtmlMessage packet = new NpcHtmlMessage(npc.getObjectId());
				packet.setHtml(getHtm(player, "31118-04.html"));
				packet.replace("%minLevel%", Integer.toString(GrandBossConfig.LILITH_MIN_PLAYER_LEVEL));
				player.sendPacket(packet);
				return null;
			}
		}
		
		for (Player member : members)
		{
			if (member.isInsideRadius3D(npc, 1000) && (npcId == LILITH_CUBIC))
			{
				member.teleToLocation(ENTER_LILITH_LOC, true);
			}
		}
		
		if ((_lilithStatus == ALIVE) && (npcId == LILITH_CUBIC))
		{
			GrandBossManager.getInstance().setStatus(LILITH, FIGHTING);
			
			// Spawn the rb
			_lilithBoss = addSpawn(LILITH, 185062, -9605, -5499, 15640, false, 0);
			GrandBossManager.getInstance().addBoss((GrandBoss) _lilithBoss);
			_lastAction = System.currentTimeMillis();
			startScriptTimer("check_activity_task", 60000, true);
			startScriptTimer("end_lilith", 60 * 60000); // 1h
		}
		
		return super.onTalk(npc, player);
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks for zone boundaries and handles specific boss mechanics.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isPet Whether the attack was performed by a pet.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isPet)
	{
		_lastAction = System.currentTimeMillis();
		if (npc.isMinion() || npc.isRaid()) // Lilith and minions
		{
			// Anti BUGGERS
			if (!BOSS_ZONE.isInsideZone(attacker)) // Character attacking out of zone
			{
				attacker.doDie(null);
			}
			
			if (!BOSS_ZONE.isInsideZone(npc)) // Npc moved out of the zone
			{
				final Spawn spawn = npc.getSpawn();
				if (spawn != null)
				{
					npc.teleToLocation(spawn.getX(), spawn.getY(), spawn.getZ());
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for spawning new entities and updating boss statuses.<br>
	 * It manages quest timers and respawn data based on which entity died.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isPet Whether the kill was performed by a pet.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isPet)
	{
		if (npc.getId() == LILITH)
		{
			notifyEvent("cancel_timers", null, null);
			addSpawn(EXIST_CUBIC, 185062, -9605, -5499, 15640, false, 900000); // 15min
			
			GrandBossManager.getInstance().setStatus(LILITH, DEAD);
			final long respawnTime = getRespawnTime();
			final StatSet info = GrandBossManager.getInstance().getStatSet(LILITH);
			info.set("respawn_time", System.currentTimeMillis() + respawnTime);
			GrandBossManager.getInstance().setStatSet(LILITH, info);
			
			startScriptTimer("unlock_lilith", respawnTime);
			startScriptTimer("end_lilith", 900000);
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} casts a specific {@code Skill}.<br>
	 * This method checks if the caster is a minion and triggers aggro behavior.<br>
	 * It forces the minion to target the {@code Player} if certain conditions are met.
	 * @param npc The {@code Npc} performing the action.
	 * @param caster The {@code Player} who cast the skill.
	 * @param skill The {@code Skill} being used.
	 * @param targets A collection of {@code WorldObject} entities targeted by the skill.
	 * @param isPet Whether the action was performed by a pet.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, Collection<WorldObject> targets, boolean isPet)
	{
		if (ArrayUtil.contains(LILITH_MINIONS, npc.getId()) && getRandomBoolean())
		{
			if (skill.getAbnormalType() == AbnormalType.HP_RECOVER)
			{
				if (!npc.isCastingNow())
				{
					final WorldObject target = npc.getTarget();
					if ((target != npc) && (target != caster) && (target != _lilithBoss))
					{
						npc.asAttackable().clearAggroList();
						npc.setTarget(caster);
						npc.asAttackable().addDamageHate(caster, 500, 99999);
						npc.getAI().setIntentionAttack(caster);
					}
				}
			}
		}
	}
	
	/**
	 * Calculates the time required for the boss to respawn.<br>
	 * This method uses specific days and hours to determine the duration.
	 * @return The total respawn time in seconds as an {@code int}.
	 */
	private int getRespawnTime()
	{
		return (int) calcReuseFromDays(0, 21, Calendar.THURSDAY, 0, 14, Calendar.SATURDAY);
	}
	
	/**
	 * Calculates the remaining time until a specific reuse event.<br>
	 * It compares two different scheduled times and returns the difference in milliseconds.<br>
	 * The method automatically adjusts to the next week if the current time has passed the target date.
	 * @param day1Minute The minute for the first scheduled time.
	 * @param day1Hour The hour for the first scheduled time.
	 * @param day1Day The day of the week for the first scheduled time.
	 * @param day2Minute The minute for the second scheduled time.
	 * @param day2Hour The hour for the second scheduled time.
	 * @param day2Day The day of the week for the second scheduled time.
	 * @return The number of milliseconds remaining until the earliest of the two scheduled times.
	 */
	private long calcReuseFromDays(int day1Minute, int day1Hour, int day1Day, int day2Minute, int day2Hour, int day2Day)
	{
		Calendar now = Calendar.getInstance();
		Calendar day1 = (Calendar) now.clone();
		day1.set(Calendar.MINUTE, day1Minute);
		day1.set(Calendar.HOUR_OF_DAY, day1Hour);
		day1.set(Calendar.DAY_OF_WEEK, day1Day);
		
		Calendar day2 = (Calendar) day1.clone();
		day2.set(Calendar.MINUTE, day2Minute);
		day2.set(Calendar.HOUR_OF_DAY, day2Hour);
		day2.set(Calendar.DAY_OF_WEEK, day2Day);
		
		if (now.after(day1))
		{
			day1.add(Calendar.WEEK_OF_MONTH, 1);
		}
		
		if (now.after(day2))
		{
			day2.add(Calendar.WEEK_OF_MONTH, 1);
		}
		
		Calendar reenter = day1;
		if (day2.before(day1))
		{
			reenter = day2;
		}
		
		return reenter.getTimeInMillis() - System.currentTimeMillis();
	}
	
	/**
	 * Handles the logic for when a player talks to an {@code Npc} for the first time.<br>
	 * It returns the specific HTML file associated with that NPC.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML message.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code Lilith} class.<br>
	 * It initializes a new instance of the {@code Lilith} object.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Lilith();
	}
}
