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
package quests.Q00283_TheFewTheProudTheBrave;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * The Few, The Proud, The Brave (283)
 * @author xban1x, Mobius
 */
public class Q00283_TheFewTheProudTheBrave extends Quest
{
	// NPC
	private static final int PERWAN = 32133;
	
	// Item
	private static final int CRIMSON_SPIDER_CLAW = 9747;
	
	// Monster
	private static final int CRIMSON_SPIDER = 22244;
	
	// Misc
	private static final int CLAW_PRICE = 45;
	private static final int BONUS = 2187;
	private static final int MIN_LEVEL = 15;
	private static final int GUIDE_MISSION = 41;
	
	public Q00283_TheFewTheProudTheBrave()
	{
		super(283);
		addKillId(CRIMSON_SPIDER);
		addStartNpc(PERWAN);
		addTalkId(PERWAN);
		registerQuestItems(CRIMSON_SPIDER_CLAW);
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
			case "32133-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				return event;
			}
			case "32133-06.html":
			{
				return event;
			}
			case "32133-08.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (!hasQuestItems(player, CRIMSON_SPIDER_CLAW))
				{
					return "32133-07.html";
				}
				
				final long claws = getQuestItemsCount(player, CRIMSON_SPIDER_CLAW);
				giveAdena(player, (claws * CLAW_PRICE) + ((claws >= 10) ? BONUS : 0), true);
				takeItems(player, CRIMSON_SPIDER_CLAW, -1);
				
				// Newbie Guide.
				final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
				if (newbieGuide != null)
				{
					final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
					if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
					{
						setNRMemo(newbieGuideQs, GUIDE_MISSION);
						setNRMemoState(newbieGuideQs, GUIDE_MISSION, 100000);
						showOnScreenMsg(player, NpcStringId.LAST_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
					}
					else
					{
						final int memoState = getNRMemoState(newbieGuideQs, GUIDE_MISSION);
						if (((memoState % 100000000) / 10000000) != 1)
						{
							setNRMemoState(newbieGuideQs, GUIDE_MISSION, memoState + 10000000);
							showOnScreenMsg(player, NpcStringId.LAST_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
						}
					}
					
					newbieGuideQs.setState(State.COMPLETED);
				}
				
				return event;
			}
			case "32133-09.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		if (qs.isCreated())
		{
			return (talker.getLevel() >= MIN_LEVEL) ? "32133-01.htm" : "32133-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		return hasQuestItems(talker, CRIMSON_SPIDER_CLAW) ? "32133-04.html" : "32133-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer twice against one entry per party member, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		giveItemRandomly(qs.getPlayer(), npc, CRIMSON_SPIDER_CLAW, 1, 0, 0.6, true);
	}
}
