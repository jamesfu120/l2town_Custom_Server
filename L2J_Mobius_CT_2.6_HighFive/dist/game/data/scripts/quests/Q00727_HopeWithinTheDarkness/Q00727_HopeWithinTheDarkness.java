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
package quests.Q00727_HopeWithinTheDarkness;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.FriendlyNpc;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Hope within the Darkness (727)
 * @author GKR, Mobius
 */
public class Q00727_HopeWithinTheDarkness extends Quest
{
	public static class CastleDungeon
	{
		private final int INSTANCEID;
		private final int _wardenId;
		
		public CastleDungeon(int iId, int wardenId)
		{
			INSTANCEID = iId;
			_wardenId = wardenId;
		}
		
		public int getInstanceId()
		{
			return INSTANCEID;
		}
		
		public long getReEnterTime()
		{
			long reEnterTime = 0;
			if (GlobalVariablesManager.getInstance().hasVariable("CastlePailaka " + _wardenId))
			{
				reEnterTime = GlobalVariablesManager.getInstance().getLong("CastlePailaka " + _wardenId);
			}
			else
			{
				GlobalVariablesManager.getInstance().set("CastlePailaka " + _wardenId, 0);
			}
			
			return reEnterTime;
		}
		
		public void setReEnterTime(long time)
		{
			GlobalVariablesManager.getInstance().set("CastlePailaka " + _wardenId, time);
		}
	}
	
	// NPCs
	private static final int NPC_KNIGHT = 36562;
	private static final int NPC_RANGER = 36563;
	private static final int NPC_MAGE = 36564;
	private static final int NPC_WARRIOR = 36565;
	
	private static final int[] BOSSES =
	{
		25653,
		25654,
		25655
	};
	private static final int[] MONSTERS =
	{
		25656,
		25657,
		25658
	};
	
	// Reward
	private static final int KNIGHTS_EPAULETTE = 9912;
	
	// Skills
	private static final Map<Integer, SkillHolder> NPC_BUFFS = new HashMap<>();
	static
	{
		NPC_BUFFS.put(NPC_KNIGHT, new SkillHolder(5970, 1));
		NPC_BUFFS.put(NPC_RANGER, new SkillHolder(5971, 1));
		NPC_BUFFS.put(NPC_MAGE, new SkillHolder(5972, 1));
		NPC_BUFFS.put(NPC_WARRIOR, new SkillHolder(5973, 1));
	}
	private static final SkillHolder RAID_CURSE = new SkillHolder(5456, 1);
	
	// Strings
	protected static final NpcStringId STRINGID_WIN = NpcStringId.YOU_VE_DONE_IT_WE_BELIEVED_IN_YOU_WARRIOR_WE_WANT_TO_SHOW_OUR_SINCERITY_THOUGH_IT_IS_SMALL_PLEASE_GIVE_ME_SOME_OF_YOUR_TIME;
	private static final NpcStringId STRINGID_WELCOME = NpcStringId.WARRIORS_HAVE_YOU_COME_TO_HELP_THOSE_WHO_ARE_IMPRISONED_HERE;
	private static final NpcStringId STRINGID_BOSS_DEATH = NpcStringId.HOW_DARE_YOU;
	private static final NpcStringId[] STRINGID_INJURED =
	{
		NpcStringId.YOUR_MIND_IS_GOING_BLANK,
		NpcStringId.UGH_IT_HURTS_DOWN_TO_THE_BONES
	};
	private static final NpcStringId[] STRINGID_DIE =
	{
		NpcStringId.I_CAN_T_STAND_IT_ANYMORE_AAH,
		NpcStringId.KYAAAK,
		NpcStringId.GASP_HOW_CAN_THIS_BE
	};
	private static final NpcStringId[] STRINGID_BOSS_SPAWN =
	{
		NpcStringId.I_LL_RIP_THE_FLESH_FROM_YOUR_BONES,
		NpcStringId.YOU_LL_FLOUNDER_IN_DELUSION_FOR_THE_REST_OF_YOUR_LIFE,
		NpcStringId.THERE_IS_NO_ESCAPE_FROM_THIS_PLACE
	};
	
	// Misc
	private static final int MIN_LEVEL = 80;
	private static final int EPAULETTE_COUNT = 159;
	private static final int PARTY_RANGE = 1000;
	private static final long REENTER_INTERVAL = 14400000;
	private static final long INITIAL_SPAWN_DELAY = 120000; // Spawn NPCs and 1st Wave bosses (2 min)
	private static final long WAVE_SPAWN_DELAY = 480000; // Spawn next wave's bosses (8 min)
	private static final long PRIVATE_SPAWN_DELAY = 180000; // Spawn monsters (3 min after boss had been spawned)
	private static final Location PLAYER_SPAWN_POINT = new Location(48163, -12195, -9140);
	private static final Map<Integer, CastleDungeon> CASTLE_DUNGEONS = new HashMap<>();
	static
	{
		CASTLE_DUNGEONS.put(36403, new CastleDungeon(80, 36403));
		CASTLE_DUNGEONS.put(36404, new CastleDungeon(81, 36404));
		CASTLE_DUNGEONS.put(36405, new CastleDungeon(82, 36405));
		CASTLE_DUNGEONS.put(36406, new CastleDungeon(83, 36406));
		CASTLE_DUNGEONS.put(36407, new CastleDungeon(84, 36407));
		CASTLE_DUNGEONS.put(36408, new CastleDungeon(85, 36408));
		CASTLE_DUNGEONS.put(36409, new CastleDungeon(86, 36409));
		CASTLE_DUNGEONS.put(36410, new CastleDungeon(87, 36410));
		CASTLE_DUNGEONS.put(36411, new CastleDungeon(88, 36411));
	}
	
	public Q00727_HopeWithinTheDarkness()
	{
		super(727);
		
		for (int i : CASTLE_DUNGEONS.keySet())
		{
			addStartNpc(i);
			addTalkId(i);
		}
		
		for (int i = NPC_KNIGHT; i <= NPC_WARRIOR; i++)
		{
			addSpawnId(i);
			addKillId(i);
			addAttackId(i);
			addTalkId(i);
			addFirstTalkId(i);
		}
		
		for (int i : BOSSES)
		{
			addSpawnId(i);
			addKillId(i);
			addAttackId(i);
		}
		
		for (int i : MONSTERS)
		{
			addKillId(i);
			addAttackId(i);
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("enter"))
		{
			return enterInstance(player, PLAYER_SPAWN_POINT, CASTLE_DUNGEONS.get(npc.getId()), checkEnterConditions(player, npc));
		}
		
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "CastleWarden-02.htm":
			case "CastleWarden-14.html":
			{
				return event;
			}
			case "CastleWarden-05.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
				}
				
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("suicide"))
		{
			final Instance world = npc.getInstanceWorld();
			if (world != null)
			{
				world.setStatus(5);
				for (Npc _npc : world.getNpcs())
				{
					if ((_npc != null) && ((_npc.getId() >= NPC_KNIGHT) && (_npc.getId() <= NPC_WARRIOR)))
					{
						cancelScriptTimer("check_for_foes", _npc);
						cancelScriptTimer("buff", _npc);
						if (!_npc.isDead())
						{
							_npc.doDie(null);
						}
					}
				}
				
				// Destroy instance after 5 minutes
				world.setDuration(5);
			}
		}
		else if (event.equalsIgnoreCase("buff"))
		{
			World.forEachVisibleObject(npc, Player.class, pl ->
			{
				if ((pl != null) && LocationUtil.checkIfInRange(75, npc, pl, false) && (NPC_BUFFS.get(npc.getId()) != null))
				{
					npc.setTarget(pl);
					npc.doCast(NPC_BUFFS.get(npc.getId()).getSkill());
				}
			});
			
			startScriptTimer("buff", 120000, npc);
		}
		else if (event.equalsIgnoreCase("check_for_foes"))
		{
			if (npc.getAI().getIntention() != Intention.ATTACK)
			{
				World.forEachVisibleObjectInRange(npc, Creature.class, npc.getAggroRange(), foe ->
				{
					if (foe.isAttackable() && !(foe instanceof FriendlyNpc))
					{
						((FriendlyNpc) npc).addDamageHate(foe, 0, 999);
						npc.getAI().setIntentionAttack(foe);
					}
				});
			}
			
			startScriptTimer("check_for_foes", 5000, npc);
		}
		
		switch (event)
		{
			// Spawns npcs and bosses.
			case "SPAWN_NPCS_INITIAL":
			case "NPCS_FROM_STATUS_0":
			case "NPCS_FROM_STATUS_1":
			{
				final Instance world = params.getObject("world", Instance.class);
				try
				{
					if (world.getStatus() == 0)
					{
						world.spawnGroup("victims");
						world.spawnGroup("bosses_1");
						
						startScriptTimer("NPCS_FROM_STATUS_0", params, WAVE_SPAWN_DELAY, null, world.getFirstPlayer());
						startScriptTimer("PRIVATES_FROM_STATUS_0", params, PRIVATE_SPAWN_DELAY, null, world.getFirstPlayer());
					}
					else if (world.getStatus() == 1)
					{
						world.spawnGroup("bosses_2");
						
						startScriptTimer("NPCS_FROM_STATUS_1", params, WAVE_SPAWN_DELAY, null, world.getFirstPlayer());
						startScriptTimer("PRIVATES_FROM_STATUS_1", params, PRIVATE_SPAWN_DELAY, null, world.getFirstPlayer());
					}
					else if (world.getStatus() == 2)
					{
						world.spawnGroup("bosses_3");
						
						startScriptTimer("PRIVATES_FROM_STATUS_2", params, PRIVATE_SPAWN_DELAY, null, world.getFirstPlayer());
					}
				}
				catch (Exception e)
				{
					LOGGER.warning("Castle HopeWithinTheDarkness NPC Spawn error: " + e);
				}
				break;
			}
			// Spawns monsters (minions).
			case "PRIVATES_FROM_STATUS_0":
			case "PRIVATES_FROM_STATUS_1":
			case "PRIVATES_FROM_STATUS_2":
			{
				final Instance world = params.getObject("world", Instance.class);
				try
				{
					if (world.getStatus() == 0)
					{
						world.spawnGroup("monsters_first_wave");
						
						world.setParameter("underAttack", true);
					}
					else if (world.getStatus() == 1)
					{
						world.spawnGroup("monsters_second_wave");
					}
					else if (world.getStatus() == 2)
					{
						world.spawnGroup("monsters_third_wave");
					}
					
					world.setStatus(world.getStatus() + 1);
				}
				catch (Exception e)
				{
					LOGGER.warning("Castle HopeWithinTheDarkness Monster Spawn error: " + e);
				}
				break;
			}
			// Manages complete dungeon event.
			case "COMPLETE_DUNGEON":
			{
				final Instance world = params.getObject("world", Instance.class);
				try
				{
					if (world.getStatus() == 4)
					{
						world.setParameter("underAttack", false);
						
						for (Npc _npc : world.getNpcs())
						{
							if ((_npc != null) && ((_npc.getId() >= NPC_KNIGHT) && (_npc.getId() <= NPC_WARRIOR)))
							{
								cancelScriptTimer("check_for_foes", _npc);
								cancelScriptTimer("buff", _npc);
								if (_npc.getId() == NPC_KNIGHT)
								{
									_npc.broadcastPacket(new NpcSay(_npc.getObjectId(), ChatType.SHOUT, _npc.getId(), STRINGID_WIN));
								}
							}
						}
						
						if (player != null)
						{
							final Party party = player.getParty();
							if (party == null)
							{
								rewardPlayer(player);
							}
							else
							{
								for (Player partyMember : party.getMembers())
								{
									if ((partyMember != null) && (partyMember.getInstanceId() == player.getInstanceId()))
									{
										rewardPlayer(partyMember);
									}
								}
							}
						}
					}
				}
				catch (Exception e)
				{
					LOGGER.warning("Complete dungeon manage error: " + e);
				}
				break;
			}
		}
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			if (world.getParameters().getBoolean("underAttack", false))
			{
				return "Victim-02.html";
			}
			else if (world.getStatus() == 4)
			{
				return "Victim-03.html";
			}
			else
			{
				return "Victim-01.html";
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = Quest.getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		if ((npcId >= NPC_KNIGHT) && (npcId <= NPC_WARRIOR))
		{
			final Instance world = player.getInstanceWorld();
			if (world != null)
			{
				world.ejectPlayer(player);
				return null;
			}
		}
		
		final Clan clan = player.getClan();
		final Castle castle = npc.getCastle();
		if ((clan == null) || (castle == null) || (clan.getCastleId() != castle.getResidenceId()))
		{
			return "CastleWarden-03.html";
		}
		
		int cond = 0;
		if (qs.isCreated())
		{
			qs.setCond(0);
		}
		else
		{
			cond = qs.getCond();
		}
		
		if (CASTLE_DUNGEONS.containsKey(npcId) && (cond == 0))
		{
			if (player.getLevel() >= MIN_LEVEL)
			{
				htmltext = "CastleWarden-01.htm";
			}
			else
			{
				htmltext = "CastleWarden-04.html";
				qs.exitQuest(true);
			}
		}
		else if (CASTLE_DUNGEONS.containsKey(npcId) && (cond > 0) && (qs.isStarted()))
		{
			if (cond == 1)
			{
				htmltext = "CastleWarden-15.htm";
			}
			else if (cond == 3)
			{
				rewardItems(player, KNIGHTS_EPAULETTE, EPAULETTE_COUNT);
				qs.exitQuest(true, true);
				htmltext = "CastleWarden-16.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isSummon)
	{
		if ((npc.getId() >= NPC_KNIGHT) && (npc.getId() <= NPC_WARRIOR))
		{
			if (npc.getCurrentHp() <= (npc.getMaxHp() * 0.1))
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), STRINGID_INJURED[1]));
			}
			else if (npc.getCurrentHp() <= (npc.getMaxHp() * 0.4))
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), STRINGID_INJURED[0]));
			}
			return;
		}
		
		if (player != null)
		{
			final Playable attacker = (isSummon ? player.getSummon() : player);
			if ((attacker.getLevel() - npc.getLevel()) >= 9)
			{
				if ((attacker.getBuffCount() > 0) || (attacker.getDanceCount() > 0))
				{
					npc.setTarget(attacker);
					SkillCaster.triggerCast(npc, attacker, RAID_CURSE.getSkill());
				}
				else if (player.getParty() != null)
				{
					for (Player pmember : player.getParty().getMembers())
					{
						if ((pmember.getBuffCount() > 0) || (pmember.getDanceCount() > 0))
						{
							npc.setTarget(pmember);
							SkillCaster.triggerCast(npc, pmember, RAID_CURSE.getSkill());
						}
					}
				}
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		if ((npc.getId() >= NPC_KNIGHT) && (npc.getId() <= NPC_WARRIOR))
		{
			npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), STRINGID_DIE[npc.getId() - 36562]));
			
			// All other friendly NPCs do suicide - start timer
			startScriptTimer("suicide", 1500, npc);
			cancelScriptTimer("check_for_foes", npc);
			cancelScriptTimer("buff", npc);
		}
		
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			if (ArrayUtil.contains(BOSSES, npc.getId()))
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), STRINGID_BOSS_DEATH));
			}
			
			if ((world.getStatus() == 3) && (ArrayUtil.contains(BOSSES, npc.getId()) || ArrayUtil.contains(MONSTERS, npc.getId())))
			{
				boolean allMonstersDead = true;
				for (Npc _npc : world.getNpcs())
				{
					if ((_npc != null) && !_npc.isDead() && (ArrayUtil.contains(BOSSES, _npc.getId()) || ArrayUtil.contains(MONSTERS, _npc.getId())))
					{
						allMonstersDead = false;
						break;
					}
				}
				
				if (allMonstersDead)
				{
					world.setStatus(4);
					
					// Destroy instance after 5 minutes
					world.setDuration(5);
					final StatSet params = new StatSet();
					params.set("world", world);
					startScriptTimer("COMPLETE_DUNGEON", params, 1500, null, player);
				}
			}
		}
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		// Buff players every two minutes, check for foes in aggro range
		final int npcId = npc.getId();
		if ((npcId >= NPC_KNIGHT) && (npcId <= NPC_WARRIOR))
		{
			startScriptTimer("buff", 120000, npc);
			startScriptTimer("check_for_foes", 120000, npc);
			if (npcId == NPC_KNIGHT)
			{
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npcId, STRINGID_WELCOME));
			}
			
			return;
		}
		
		final int boss = Arrays.binarySearch(BOSSES, npcId);
		if (boss >= 0)
		{
			npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npcId, STRINGID_BOSS_SPAWN[boss]));
		}
	}
	
	private String checkEnterConditions(Player player, Npc npc)
	{
		final Castle castle = npc.getCastle();
		final CastleDungeon dungeon = CASTLE_DUNGEONS.get(npc.getId());
		if ((player == null) || (castle == null) || (dungeon == null))
		{
			return "CastleWarden-03.html";
		}
		
		final int castleId = castle.getResidenceId();
		boolean haveContract = false;
		
		// The castle only opens the dungeon while one of its forts is under contract.
		for (Fort fort : FortManager.getInstance().getForts())
		{
			if (fort.getContractedCastleId() == castleId)
			{
				haveContract = true;
				break;
			}
		}
		
		if (!haveContract)
		{
			return "CastleWarden-13a.html";
		}
		
		final String questName = getName();
		QuestState qs = player.getQuestState(questName);
		
		// Check if player has quest
		if ((qs == null) || qs.isCreated())
		{
			// Check if player is from clan, that owns castle
			final Clan clan = player.getClan();
			if ((clan == null) || (clan.getCastleId() != castleId))
			{
				return "CastleWarden-08.html";
			}
			
			if (player.getLevel() >= MIN_LEVEL)
			{
				return "CastleWarden-06.htm";
			}
			
			return "CastleWarden-07.html";
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			return "CastleWarden-09.html";
		}
		
		if (party.getLeader() != player)
		{
			return getHtm(player, "CastleWarden-10.html").replace("%leader%", party.getLeader().getName());
		}
		
		for (Player partyMember : party.getMembers())
		{
			qs = partyMember.getQuestState(questName);
			
			// Check if each party member has quest
			if ((qs == null) || qs.isCreated())
			{
				return getHtm(player, "CastleWarden-12.html").replace("%player%", partyMember.getName());
			}
			
			final Clan memberClan = partyMember.getClan();
			if ((memberClan == null) || (memberClan.getCastleId() != castleId))
			{
				return getHtm(player, "CastleWarden-11.html").replace("%player%", partyMember.getName());
			}
			
			// Check if each party member not very far from leader
			if (!LocationUtil.checkIfInRange(PARTY_RANGE, player, partyMember, true))
			{
				return getHtm(player, "CastleWarden-17.html").replace("%player%", partyMember.getName());
			}
		}
		
		if (dungeon.getReEnterTime() > System.currentTimeMillis())
		{
			return "CastleWarden-18.html";
		}
		
		return null;
	}
	
	protected String enterInstance(Player player, Location coords, CastleDungeon dungeon, String ret)
	{
		// Check for existing instances for this player
		Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		
		// Existing instance
		if (world != null)
		{
			boolean castleDungeon = false;
			for (CastleDungeon existing : CASTLE_DUNGEONS.values())
			{
				if (existing.getInstanceId() == world.getTemplateId())
				{
					castleDungeon = true;
					break;
				}
			}
			
			if (!castleDungeon)
			{
				player.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON);
				return "";
			}
			
			teleportPlayer(player, coords, world.getId());
			return "";
		}
		
		// New instance
		if (ret != null)
		{
			return ret;
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			return "CastleWarden-09.html";
		}
		
		world = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(dungeon.getInstanceId()), player);
		final int instanceId = world.getId();
		dungeon.setReEnterTime(System.currentTimeMillis() + REENTER_INTERVAL);
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("SPAWN_NPCS_INITIAL", params, INITIAL_SPAWN_DELAY, null, player);
		
		// Teleport players
		for (Player partyMember : party.getMembers())
		{
			teleportPlayer(partyMember, coords, instanceId);
			world.addAllowed(partyMember);
			
			QuestState memberState = getQuestState(partyMember, false);
			if (memberState == null)
			{
				memberState = newQuestState(partyMember);
			}
			
			memberState.setCond(2);
		}
		
		return getHtm(player, "CastleWarden-13.html").replace("%clan%", player.getClan().getName());
	}
	
	protected void rewardPlayer(Player player)
	{
		final QuestState qs = player.getQuestState(getName());
		if ((qs != null) && (qs.isCond(2)))
		{
			qs.setCond(3);
		}
	}
}
