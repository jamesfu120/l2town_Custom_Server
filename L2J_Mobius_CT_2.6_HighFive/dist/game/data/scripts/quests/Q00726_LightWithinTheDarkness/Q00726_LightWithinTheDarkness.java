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
package quests.Q00726_LightWithinTheDarkness;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

import quests.Q00727_HopeWithinTheDarkness.Q00727_HopeWithinTheDarkness;

/**
 * Light within the Darkness (726)
 * @author Mobius
 */
public class Q00726_LightWithinTheDarkness extends Quest
{
	// NPCs
	private static final int SEDUCED_KNIGHT = 36562;
	private static final int SEDUCED_RANGER = 36563;
	private static final int SEDUCED_MAGE = 36564;
	private static final int SEDUCED_WARRIOR = 36565;
	private static final int KANADIS_GUIDE1 = 25659;
	private static final int KANADIS_GUIDE2 = 25660;
	private static final int KANADIS_GUIDE3 = 25661;
	private static final int KANADIS_FOLLOWER1 = 25662;
	private static final int KANADIS_FOLLOWER2 = 25663;
	private static final int KANADIS_FOLLOWER3 = 25664;
	
	// Item
	private static final int KNIGHTS_EPAULETTE = 9912;
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final int EPAULETTE_COUNT = 152;
	private static final int PARTY_RANGE = 1000;
	private static final long REENTER_DELAY = 14400000; // Four hours.
	private static final int WAVE_DELAY = 8 * 60 * 1000;
	private static final int[] ENTER_LOCATION =
	{
		48200,
		-12232,
		-9128
	};
	
	private final Map<Integer, FortDungeon> _fortDungeons = new HashMap<>(32);
	
	public Q00726_LightWithinTheDarkness()
	{
		super(726);
		_fortDungeons.put(35666, new FortDungeon(89));
		_fortDungeons.put(35698, new FortDungeon(90));
		_fortDungeons.put(35735, new FortDungeon(91));
		_fortDungeons.put(35767, new FortDungeon(92));
		_fortDungeons.put(35804, new FortDungeon(93));
		_fortDungeons.put(35835, new FortDungeon(94));
		_fortDungeons.put(35867, new FortDungeon(95));
		_fortDungeons.put(35904, new FortDungeon(96));
		_fortDungeons.put(35936, new FortDungeon(97));
		_fortDungeons.put(35974, new FortDungeon(98));
		_fortDungeons.put(36011, new FortDungeon(99));
		_fortDungeons.put(36043, new FortDungeon(100));
		_fortDungeons.put(36081, new FortDungeon(101));
		_fortDungeons.put(36118, new FortDungeon(102));
		_fortDungeons.put(36149, new FortDungeon(103));
		_fortDungeons.put(36181, new FortDungeon(104));
		_fortDungeons.put(36219, new FortDungeon(105));
		_fortDungeons.put(36257, new FortDungeon(106));
		_fortDungeons.put(36294, new FortDungeon(107));
		_fortDungeons.put(36326, new FortDungeon(108));
		_fortDungeons.put(36364, new FortDungeon(109));
		
		for (int wardenId : _fortDungeons.keySet())
		{
			addStartNpc(wardenId);
			addTalkId(wardenId);
		}
		
		addKillId(KANADIS_GUIDE3);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "FortWarden-02.htm":
			case "FortWarden-03.htm":
			{
				return qs.isCreated() && (player.getLevel() >= MIN_LEVEL) ? event : null;
			}
			case "FortWarden-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.set("kanadis", "0");
				qs.startQuest();
				return event;
			}
			case "reward":
			{
				if (!qs.isCond(2) || (qs.getInt("done") != 1))
				{
					return null;
				}
				
				giveItems(player, KNIGHTS_EPAULETTE, EPAULETTE_COUNT);
				qs.exitQuest(true, true);
				return null;
			}
			case "Enter":
			{
				return enterInstance(player, _fortDungeons.get(npc.getId()), checkFortCondition(player, npc, true));
			}
		}
		
		return null;
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		switch (event)
		{
			case "FIRST_WAVE":
			{
				firstWave(player, params.getObject("world", Instance.class));
				break;
			}
			case "SPAWN_FIRST_STAGE":
			{
				final Instance world = params.getObject("world", Instance.class);
				final int instanceId = world.getId();
				addSpawn(SEDUCED_KNIGHT, 49384, -12232, -9384, 0, false, 0, false, instanceId);
				addSpawn(SEDUCED_RANGER, 49192, -12232, -9384, 0, false, 0, false, instanceId);
				addSpawn(SEDUCED_MAGE, 49192, -12456, -9392, 0, false, 0, false, instanceId);
				addSpawn(SEDUCED_WARRIOR, 49192, -11992, -9392, 0, false, 0, false, instanceId);
				addSpawn(KANADIS_GUIDE1, 50536, -12232, -9384, 32768, false, 0, false, instanceId);
				broadcastPacket(world, new ExShowScreenMessage(NpcStringId.BEGIN_STAGE_1, 2, 3000));
				for (int i = 0; i < 10; i++)
				{
					addSpawn(KANADIS_FOLLOWER1, 50536, -12232, -9384, 32768, false, 0, false, instanceId);
				}
				
				startScriptTimer("SECOND_WAVE", params, WAVE_DELAY, null, player);
				break;
			}
			case "SECOND_WAVE":
			{
				secondWave(player, params.getObject("world", Instance.class));
				break;
			}
			case "THIRD_WAVE":
			{
				thirdWave(params.getObject("world", Instance.class));
				break;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final String refusal = checkFortCondition(player, npc, false);
		if (refusal != null)
		{
			return refusal;
		}
		
		// The warden will only run one of his two missions at a time.
		final QuestState hopeState = player.getQuestState(Q00727_HopeWithinTheDarkness.class.getSimpleName());
		if ((hopeState != null) && hopeState.isStarted())
		{
			return "FortWarden-01b.htm";
		}
		
		final QuestState qs = getQuestState(player, true);
		if (qs.isStarted())
		{
			return qs.getInt("done") == 1 ? "FortWarden-06.htm" : "FortWarden-05.htm";
		}
		
		if (!qs.isCreated())
		{
			return getNoQuestMsg(player);
		}
		
		if (player.getLevel() >= MIN_LEVEL)
		{
			return "FortWarden-01.htm";
		}
		
		qs.exitQuest(true);
		return "FortWarden-00.htm";
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isPet)
	{
		final Party party = player.getParty();
		final Instance world = npc.getInstanceWorld();
		if ((party == null) || (world == null))
		{
			return;
		}
		
		boolean cleared = false;
		for (Player member : party.getMembers())
		{
			final QuestState qs = getQuestState(member, false);
			if ((qs == null) || !qs.isCond(1) || member.isDead() || !member.isInsideRadius3D(npc, PARTY_RANGE))
			{
				continue;
			}
			
			// Both guides have to fall before the camp is clear.
			if (qs.getInt("kanadis") == 0)
			{
				qs.set("kanadis", "1");
				continue;
			}
			
			qs.set("done", "1");
			qs.setCond(2, true);
			cleared = true;
		}
		
		if (!cleared)
		{
			return;
		}
		
		world.setDuration(6);
		world.removeNpcs();
	}
	
	private String enterInstance(Player player, FortDungeon dungeon, String refusal)
	{
		Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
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
			
			sendToDungeon(player, world);
			return "";
		}
		
		if (refusal != null)
		{
			return refusal;
		}
		
		final String blocked = checkConditions(player);
		if (blocked != null)
		{
			return blocked;
		}
		
		world = InstanceManager.getInstance().createInstance(InstanceManager.getInstance().getInstanceTemplate(dungeon.getInstanceId()), player);
		dungeon.setReEnterTime(System.currentTimeMillis() + REENTER_DELAY);
		
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("FIRST_WAVE", params, 10000, null, player);
		
		for (Player member : player.getParty().getMembers())
		{
			sendToDungeon(member, world);
			world.addAllowed(member);
			if (getQuestState(member, false) == null)
			{
				newQuestState(member);
			}
		}
		
		return "";
	}
	
	private void sendToDungeon(Player player, Instance instance)
	{
		player.teleToLocation(ENTER_LOCATION[0], ENTER_LOCATION[1], ENTER_LOCATION[2], instance);
	}
	
	// Every one of these refusals blocks the run, so none of them may answer null.
	private String checkConditions(Player player)
	{
		final Party party = player.getParty();
		if (party == null)
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_CURRENTLY_IN_A_PARTY_SO_YOU_CANNOT_ENTER);
			return "FortWarden-10.htm";
		}
		
		if (party.getLeader() != player)
		{
			player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
			return "";
		}
		
		for (Player member : party.getMembers())
		{
			if (!member.isInsideRadius3D(player, PARTY_RANGE))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED);
				sm.addPcName(member);
				player.sendPacket(sm);
				return "";
			}
			
			if (member.getLevel() < MIN_LEVEL)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(member);
				player.sendPacket(sm);
				return "";
			}
		}
		
		return null;
	}
	
	private String checkFortCondition(Player player, Npc npc, boolean isEnter)
	{
		final Fort fort = npc.getFort();
		final FortDungeon dungeon = _fortDungeons.get(npc.getId());
		if ((player == null) || (fort == null) || (dungeon == null))
		{
			return "FortWarden-01a.htm";
		}
		
		final int fortId = fort.getResidenceId();
		if ((player.getClan() == null) || (player.getClan().getFortId() != fortId))
		{
			return "FortWarden-01.htm";
		}
		
		final int fortState = fort.getFortState();
		if (fortState == 0)
		{
			return "FortWarden-07.htm";
		}
		
		if (fortState == 2)
		{
			return "FortWarden-08.htm";
		}
		
		if (isEnter && (dungeon.getReEnterTime() > System.currentTimeMillis()))
		{
			return "FortWarden-09.htm";
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			return "FortWarden-10.htm";
		}
		
		for (Player member : party.getMembers())
		{
			if ((member.getClan() == null) || (member.getClan().getFortId() != fortId))
			{
				return showHtmlFile(player, "FortWarden-11.htm").replace("%player%", member.getName());
			}
		}
		
		return null;
	}
	
	private void firstWave(Player player, Instance world)
	{
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("SPAWN_FIRST_STAGE", params, 10000, null, player);
	}
	
	private void secondWave(Player player, Instance world)
	{
		final int instanceId = world.getId();
		broadcastPacket(world, new ExShowScreenMessage(NpcStringId.BEGIN_STAGE_2, 2, 3000));
		addSpawn(KANADIS_GUIDE2, 50536, -12232, -9384, 32768, false, 0, false, instanceId);
		for (int i = 0; i < 10; i++)
		{
			addSpawn(KANADIS_FOLLOWER2, 50536, -12232, -9384, 32768, false, 0, false, instanceId);
		}
		
		final StatSet params = new StatSet();
		params.set("world", world);
		startScriptTimer("THIRD_WAVE", params, WAVE_DELAY, null, player);
	}
	
	private void thirdWave(Instance world)
	{
		final int instanceId = world.getId();
		broadcastPacket(world, new ExShowScreenMessage(NpcStringId.BEGIN_STAGE_3, 2, 3000));
		addSpawn(KANADIS_GUIDE3, 50536, -12232, -9384, 32768, false, 0, false, instanceId);
		addSpawn(KANADIS_GUIDE3, 50536, -12232, -9384, 32768, false, 0, false, instanceId);
		for (int i = 0; i < 10; i++)
		{
			addSpawn(KANADIS_FOLLOWER3, 50536, -12232, -9384, 32768, false, 0, false, instanceId);
		}
	}
	
	private void broadcastPacket(Instance world, ServerPacket packet)
	{
		final int instanceId = world.getId();
		for (Player player : world.getAllowed())
		{
			if ((player != null) && player.isOnline() && (player.getInstanceId() == instanceId))
			{
				player.sendPacket(packet);
			}
		}
	}
	
	public static class FortDungeon
	{
		private final int _instanceId;
		private long _reEnterTime = 0;
		
		public FortDungeon(int instanceId)
		{
			_instanceId = instanceId;
		}
		
		public int getInstanceId()
		{
			return _instanceId;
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
