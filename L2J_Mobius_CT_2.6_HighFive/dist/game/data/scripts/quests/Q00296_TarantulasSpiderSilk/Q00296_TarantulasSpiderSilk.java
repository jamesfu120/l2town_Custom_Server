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
package quests.Q00296_TarantulasSpiderSilk;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.util.LocationUtil;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * Tarantula's Spider Silk (296)
 * @author xban1x, Mobius
 */
public class Q00296_TarantulasSpiderSilk extends Quest
{
	// NPCs
	private static final int TRADER_MION = 30519;
	private static final int DEFENDER_NATHAN = 30548;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		20394,
		20403,
		20508,
	};
	
	// Items
	private static final int TARANTULA_SPIDER_SILK = 1493;
	private static final int TARANTULA_SPINNERETTE = 1494;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	private static final int GUIDE_MISSION = 41;
	
	public Q00296_TarantulasSpiderSilk()
	{
		super(296);
		addStartNpc(TRADER_MION);
		addTalkId(TRADER_MION, DEFENDER_NATHAN);
		addKillId(MONSTERS);
		registerQuestItems(TARANTULA_SPIDER_SILK, TARANTULA_SPINNERETTE);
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
			case "30519-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				return event;
			}
			case "30519-06.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
			case "30519-07.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				return event;
			}
			case "30548-03.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (!hasQuestItems(player, TARANTULA_SPINNERETTE))
				{
					return "30548-02.html";
				}
				
				// Retail rolls the rate once and applies it to the whole stack.
				giveItems(player, TARANTULA_SPIDER_SILK, (15 + getRandom(9)) * getQuestItemsCount(player, TARANTULA_SPINNERETTE));
				takeItems(player, TARANTULA_SPINNERETTE, -1);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		if (npc.getId() == DEFENDER_NATHAN)
		{
			return qs.isStarted() ? "30548-01.html" : getNoQuestMsg(talker);
		}
		
		if (qs.isCreated())
		{
			return (talker.getLevel() >= MIN_LEVEL) ? "30519-02.htm" : "30519-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		final long silk = getQuestItemsCount(talker, TARANTULA_SPIDER_SILK);
		if (silk < 1)
		{
			return "30519-04.html";
		}
		
		giveAdena(talker, (silk * 30) + ((silk >= 10) ? 2000 : 0), true);
		takeItems(talker, TARANTULA_SPIDER_SILK, -1);
		rewardNewbieGuide(talker);
		return "30519-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		final int chance = getRandom(100);
		if (chance > 95)
		{
			giveItemRandomly(killer, npc, TARANTULA_SPINNERETTE, 1, 0, 1, true);
		}
		else if (chance > 45)
		{
			giveItemRandomly(killer, npc, TARANTULA_SPIDER_SILK, 1, 0, 1, true);
		}
	}
	
	/**
	 * Marks the Newbie Guide mission that every silk turn-in closes out.
	 * @param player the player being paid
	 */
	private void rewardNewbieGuide(Player player)
	{
		final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
		if (newbieGuide == null)
		{
			return;
		}
		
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
}
