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
package quests.Q00694_BreakThroughTheHallOfSuffering;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Break Through the Hall of Suffering (694)
 * @author Mobius
 */
public class Q00694_BreakThroughTheHallOfSuffering extends Quest
{
	// NPCs
	private static final int TEPIOS = 32603;
	private static final int TEPIOS2 = 32530;
	
	// Items
	private static final int MARK = 13691;
	private static final int SOE = 736;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int MAX_LEVEL = 82;
	private static final int TEMPLATE_ID = 115;
	private static final int ATTACK_STAGE = 1;
	private static final int REENTER_HOUR = 6;
	
	// The instance tags the run with the reward it earned, and each reward has its own page.
	private static final Map<Integer, String> REWARD_PAGES = new HashMap<>();
	static
	{
		REWARD_PAGES.put(13777, "32530-00.html");
		REWARD_PAGES.put(13778, "32530-01.html");
		REWARD_PAGES.put(13779, "32530-02.html");
		REWARD_PAGES.put(13780, "32530-03.html");
		REWARD_PAGES.put(13781, "32530-04.html");
		REWARD_PAGES.put(13782, "32530-05.html");
		REWARD_PAGES.put(13783, "32530-06.html");
		REWARD_PAGES.put(13784, "32530-07.html");
		REWARD_PAGES.put(13785, "32530-08.html");
		REWARD_PAGES.put(13786, "32530-09.html");
	}
	
	public Q00694_BreakThroughTheHallOfSuffering()
	{
		super(694, "Break Through the Hall of Suffering");
		addStartNpc(TEPIOS);
		addTalkId(TEPIOS, TEPIOS2);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equals("32603-02.html"))
		{
			return null;
		}
		
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final int level = player.getLevel();
		if (!qs.isCreated() || (level < MIN_LEVEL) || (level > MAX_LEVEL))
		{
			return null;
		}
		
		// Tepios only sends anyone in while the seed is being attacked.
		if (SeedOfInfinityManager.getCurrentStage() != ATTACK_STAGE)
		{
			return "32603-04.html";
		}
		
		qs.startQuest();
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			final int level = player.getLevel();
			if (level < MIN_LEVEL)
			{
				return "32603-00.html";
			}
			
			if (level > MAX_LEVEL)
			{
				// Too late for this run, but the proof it grants still opens the next one.
				if (!hasQuestItems(player, MARK))
				{
					giveItems(player, MARK, 1);
				}
				
				return "32603-05.html";
			}
			
			return "32603-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (npc.getId() == TEPIOS)
		{
			return "32603-01a.html";
		}
		
		final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		if ((world == null) || (world.getTemplateId() != TEMPLATE_ID))
		{
			return "32530-11.html";
		}
		
		final int rewardId = world.getParameters().getInt("tag", -1);
		final String page = REWARD_PAGES.get(rewardId);
		if (page == null)
		{
			return "32530-11.html";
		}
		
		// Only the leader claims, and the whole party is paid off it.
		final Party party = player.getParty();
		if ((party == null) || (party.getLeaderObjectId() != player.getObjectId()))
		{
			return "32530-10.html";
		}
		
		for (Player member : party.getMembers())
		{
			final QuestState memberState = getQuestState(member, false);
			if (memberState == null)
			{
				continue;
			}
			
			if (!hasQuestItems(member, MARK))
			{
				giveItems(member, MARK, 1);
			}
			
			giveItems(member, rewardId, 1);
			giveItems(member, SOE, 1);
			memberState.exitQuest(true);
			playSound(member, QuestSound.ITEMSOUND_QUEST_FINISH);
		}
		
		finishInstance(world);
		return page;
	}
	
	private void finishInstance(Instance world)
	{
		final Calendar reenter = Calendar.getInstance();
		reenter.set(Calendar.MINUTE, 30);
		if (reenter.get(Calendar.HOUR_OF_DAY) >= REENTER_HOUR)
		{
			reenter.add(Calendar.DATE, 1);
		}
		
		reenter.set(Calendar.HOUR_OF_DAY, REENTER_HOUR);
		
		final SystemMessage sm = new SystemMessage(SystemMessageId.INSTANT_ZONE_FROM_HERE_S1_S_ENTRY_HAS_BEEN_RESTRICTED_YOU_CAN_CHECK_THE_NEXT_ENTRY_POSSIBLE_TIME_WITH_THE_COMMAND_INSTANCEZONE);
		sm.addInstanceName(TEMPLATE_ID);
		for (Player allowed : world.getAllowed())
		{
			if (allowed == null)
			{
				continue;
			}
			
			InstanceManager.getInstance().setReenterPenalty(allowed.getObjectId(), TEMPLATE_ID, reenter.getTimeInMillis());
			if (allowed.isOnline())
			{
				allowed.sendPacket(sm);
			}
		}
		
		world.setDuration(5);
	}
}
