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
package quests.Q00511_AwlUnderFoot;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.RaidBoss;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Awl Under Foot (511)
 * @author Mobius
 */
public class Q00511_AwlUnderFoot extends Quest
{
	private static final long REENTERTIME = 14400000;
	
	private static final long RAID_SPAWN_DELAY = 120000;
	
	private final Map<Integer, FortDungeon> _fortDungeons = new HashMap<>(21);
	
	// QUEST ITEMS
	private static final int DL_MARK = 9797;
	
	// REWARDS
	private static final int KNIGHT_EPALUETTE = 9912;
	
	// MONSTER TO KILL -- Only last 3 Raids (lvl ordered) give DL_MARK
	protected static final int[] RAIDS1 =
	{
		25572,
		25575,
		25578
	};
	protected static final int[] RAIDS2 =
	{
		25579,
		25582,
		25585,
		25588
	};
	protected static final int[] RAIDS3 =
	{
		25589,
		25592,
		25593
	};
	
	// Dungeon Leader Mark payout per RAIDS3 boss: the solo amount, then the pool a party shares.
	private static final Map<Integer, int[]> MARK_REWARD = new HashMap<>();
	static
	{
		MARK_REWARD.put(25589, new int[]
		{
			143,
			1256
		});
		MARK_REWARD.put(25592, new int[]
		{
			144,
			1260
		});
		MARK_REWARD.put(25593, new int[]
		{
			145,
			1264
		});
	}
	
	// Skill
	private static final SkillHolder RAID_CURSE = new SkillHolder(5456, 1);
	
	// Misc
	private static final int MIN_LEVEL = 60;
	private static final int[] ENTER_LOC =
	{
		53322,
		246380,
		-6580
	};
	
	public Q00511_AwlUnderFoot()
	{
		super(511, "Awl Under Foot");
		_fortDungeons.put(35666, new FortDungeon(22));
		_fortDungeons.put(35698, new FortDungeon(23));
		_fortDungeons.put(35735, new FortDungeon(24));
		_fortDungeons.put(35767, new FortDungeon(25));
		_fortDungeons.put(35804, new FortDungeon(26));
		_fortDungeons.put(35835, new FortDungeon(27));
		_fortDungeons.put(35867, new FortDungeon(28));
		_fortDungeons.put(35904, new FortDungeon(29));
		_fortDungeons.put(35936, new FortDungeon(30));
		_fortDungeons.put(35974, new FortDungeon(31));
		_fortDungeons.put(36011, new FortDungeon(32));
		_fortDungeons.put(36043, new FortDungeon(33));
		_fortDungeons.put(36081, new FortDungeon(34));
		_fortDungeons.put(36118, new FortDungeon(35));
		_fortDungeons.put(36149, new FortDungeon(36));
		_fortDungeons.put(36181, new FortDungeon(37));
		_fortDungeons.put(36219, new FortDungeon(38));
		_fortDungeons.put(36257, new FortDungeon(39));
		_fortDungeons.put(36294, new FortDungeon(40));
		_fortDungeons.put(36326, new FortDungeon(41));
		_fortDungeons.put(36364, new FortDungeon(42));
		
		for (int i : _fortDungeons.keySet())
		{
			addStartNpc(i);
			addTalkId(i);
		}
		
		addKillId(RAIDS1);
		addKillId(RAIDS2);
		addKillId(RAIDS3);
		
		for (int i = 25572; i <= 25595; i++)
		{
			addAttackId(i);
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("enter"))
		{
			return enterInstance(player, ENTER_LOC, _fortDungeons.get(npc.getId()), checkFortCondition(player, npc, true));
		}
		
		final QuestState qs = getQuestState(player, true);
		switch (event)
		{
			case "FortressWarden-10.htm":
			{
				if (!qs.isCond(0) || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "FortressWarden-11.htm":
			case "FortressWarden-12.htm":
			case "FortressWarden-13.htm":
			{
				break;
			}
			case "FortressWarden-15.htm":
			{
				qs.exitQuest(true, true);
				break;
			}
			default:
			{
				return null;
			}
		}
		
		return event;
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.startsWith("SPAWN_RAID_"))
		{
			final Instance world = params.getObject("world", Instance.class);
			try
			{
				final int status = world.getStatus();
				int spawnId;
				if (status == 0)
				{
					spawnId = getRandomEntry(RAIDS1);
				}
				else if (status == 1)
				{
					spawnId = getRandomEntry(RAIDS2);
				}
				else
				{
					spawnId = getRandomEntry(RAIDS3);
				}
				
				final Npc raid = addSpawn(spawnId, 53319, 245814, -6576, 0, false, 0, false, world.getId());
				if (raid instanceof RaidBoss)
				{
					((RaidBoss) raid).setUseRaidCurse(false);
				}
			}
			catch (Exception e)
			{
				LOGGER.warning("Fortress AwlUnderFoot Raid Spawn error: " + e);
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final String ret = checkFortCondition(player, npc, false);
		if (ret != null)
		{
			return ret;
		}
		
		final QuestState qs = getQuestState(player, true);
		if (!_fortDungeons.containsKey(npc.getId()))
		{
			return getNoQuestMsg(player);
		}
		
		final int cond = qs.getCond();
		if (cond == 0)
		{
			if (player.getLevel() >= MIN_LEVEL)
			{
				return "FortressWarden-09.htm";
			}
			
			qs.exitQuest(true);
			return "FortressWarden-00.htm";
		}
		
		if ((cond != 1) || !qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final long count = getQuestItemsCount(player, DL_MARK);
		if (count == 0)
		{
			return "FortressWarden-10.htm";
		}
		
		takeItems(player, DL_MARK, -1);
		rewardItems(player, KNIGHT_EPALUETTE, count);
		return "FortressWarden-14.htm";
	}
	
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isSummon)
	{
		final Playable attacker = (isSummon ? player.getSummon() : player);
		if ((attacker.getLevel() - npc.getLevel()) < 9)
		{
			return;
		}
		
		if ((attacker.getBuffCount() > 0) || (attacker.getDanceCount() > 0))
		{
			npc.setTarget(attacker);
			SkillCaster.triggerCast(npc, attacker, RAID_CURSE.getSkill());
			return;
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			return;
		}
		
		for (Player pmember : party.getMembers())
		{
			if ((pmember.getBuffCount() > 0) || (pmember.getDanceCount() > 0))
			{
				npc.setTarget(pmember);
				SkillCaster.triggerCast(npc, pmember, RAID_CURSE.getSkill());
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			final int npcId = npc.getId();
			if (ArrayUtil.contains(RAIDS3, npcId))
			{
				final int[] marks = MARK_REWARD.get(npcId);
				final Party party = player.getParty();
				if (party == null)
				{
					rewardPlayer(player, marks[0]);
				}
				else
				{
					int questing = 0;
					for (Player pl : party.getMembers())
					{
						final QuestState memberQs = getQuestState(pl, false);
						if ((memberQs != null) && memberQs.isCond(1))
						{
							questing++;
						}
					}
					
					final int amount = (questing > 0) ? (marks[1] / questing) : marks[1];
					for (Player pl : party.getMembers())
					{
						rewardPlayer(pl, amount);
					}
				}
				
				world.setDuration(6);
				world.removeNpcs();
			}
			else
			{
				world.incStatus();
				final StatSet params = new StatSet();
				params.set("world", world);
				startScriptTimer("SPAWN_RAID_" + world.getId(), params, RAID_SPAWN_DELAY, null, world.getFirstPlayer());
			}
		}
	}
	
	private String checkConditions(Player player)
	{
		final Party party = player.getParty();
		if (party == null)
		{
			return "FortressWarden-03.htm";
		}
		
		if (party.getLeader() != player)
		{
			return getHtm(player, "FortressWarden-04.htm").replace("%leader%", party.getLeader().getName());
		}
		
		for (Player partyMember : party.getMembers())
		{
			final QuestState qs = getQuestState(partyMember, false);
			if ((qs == null) || (qs.getCond() < 1))
			{
				return getHtm(player, "FortressWarden-05.htm").replace("%player%", partyMember.getName());
			}
			
			if (!LocationUtil.checkIfInRange(1000, player, partyMember, true))
			{
				return getHtm(player, "FortressWarden-06.htm").replace("%player%", partyMember.getName());
			}
		}
		
		return null;
	}
	
	private String checkFortCondition(Player player, Npc npc, boolean isEnter)
	{
		final Fort fortress = npc.getFort();
		final FortDungeon dungeon = _fortDungeons.get(npc.getId());
		if ((player == null) || (fortress == null) || (dungeon == null))
		{
			return "FortressWarden-01.htm";
		}
		
		final Clan clan = player.getClan();
		if ((clan == null) || (clan.getFortId() != fortress.getResidenceId()))
		{
			return "FortressWarden-01.htm";
		}
		
		final int fortState = fortress.getFortState();
		if (fortState == 0)
		{
			return "FortressWarden-02a.htm";
		}
		
		if (fortState == 2)
		{
			return "FortressWarden-02b.htm";
		}
		
		if (isEnter && (dungeon.getReEnterTime() > System.currentTimeMillis()))
		{
			return "FortressWarden-07.htm";
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			return "FortressWarden-03.htm";
		}
		
		for (Player partyMember : party.getMembers())
		{
			final Clan memberClan = partyMember.getClan();
			if ((memberClan == null) || (memberClan.getFortId() != fortress.getResidenceId()))
			{
				return getHtm(player, "FortressWarden-05.htm").replace("%player%", partyMember.getName());
			}
		}
		
		return null;
	}
	
	protected String enterInstance(Player player, int[] coords, FortDungeon dungeon, String retValue)
	{
		// check for existing instances for this player
		Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		
		// existing instance
		if (world != null)
		{
			boolean fortDungeon = false;
			for (FortDungeon existing : _fortDungeons.values())
			{
				if (existing.getInstanceId() == world.getTemplateId())
				{
					fortDungeon = true;
					break;
				}
			}
			
			if (!fortDungeon)
			{
				player.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON);
				return "";
			}
			
			teleportPlayer(player, coords, world);
			return "";
		}
		
		// New instance
		if (retValue != null)
		{
			return retValue;
		}
		
		final String ret = checkConditions(player);
		if (ret != null)
		{
			return ret;
		}
		
		final Party party = player.getParty();
		world = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(dungeon.getInstanceId()), player);
		dungeon.setReEnterTime(System.currentTimeMillis() + REENTERTIME);
		LOGGER.info("Fortress AwlUnderFoot started " + dungeon.getInstanceId() + " Instance: " + world.getId() + " created by player: " + player.getName());
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("SPAWN_RAID_" + world.getId(), params, RAID_SPAWN_DELAY, null, player);
		
		// teleport players
		if (party == null)
		{
			teleportPlayer(player, coords, world);
			world.addAllowed(player);
		}
		else
		{
			for (Player partyMember : party.getMembers())
			{
				teleportPlayer(partyMember, coords, world);
				world.addAllowed(partyMember);
				getQuestState(partyMember, true);
			}
		}
		
		return getHtm(player, "FortressWarden-08.htm").replace("%clan%", player.getClan().getName());
	}
	
	private void rewardPlayer(Player player, int count)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			giveItems(player, DL_MARK, count);
			playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		}
	}
	
	private void teleportPlayer(Player player, int[] coords, Instance instance)
	{
		player.teleToLocation(coords[0], coords[1], coords[2], instance);
	}
	
	public static class FortDungeon
	{
		private final int INSTANCEID;
		private long _reEnterTime = 0;
		
		public FortDungeon(int iId)
		{
			INSTANCEID = iId;
		}
		
		public int getInstanceId()
		{
			return INSTANCEID;
		}
		
		public long getReEnterTime()
		{
			return _reEnterTime;
		}
		
		public void setReEnterTime(long time)
		{
			_reEnterTime = time;
		}
	}
}
