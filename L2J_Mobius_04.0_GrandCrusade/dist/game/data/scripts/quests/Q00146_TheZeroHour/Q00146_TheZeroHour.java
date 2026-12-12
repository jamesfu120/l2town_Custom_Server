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
package quests.Q00146_TheZeroHour;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q00109_InSearchOfTheNest.Q00109_InSearchOfTheNest;

/**
 * The Zero Hour (146)
 * @author Gnacik, malyelfik, Trevor The Third
 */
public class Q00146_TheZeroHour extends Quest
{
	// NPCs
	private static final int KAHMAN = 31554;
	private static final int QUEEN_SHYEED = 25671;
	
	// Items
	private static final int STAKATO_QUEENS_FANG = 14859;
	private static final int KAHMANS_SUPPLY_BOX = 14849;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	
	// Rewards
	private static final int EXP_REWARD = 2850000;
	private static final int SP_REWARD = 684;
	private static final int BOX_REWARD = 1;
	
	public Q00146_TheZeroHour()
	{
		super(146);
		addStartNpc(KAHMAN);
		addTalkId(KAHMAN);
		addKillId(QUEEN_SHYEED);
		addCondMinLevel(MIN_LEVEL, "31554-04.htm");
		addCondCompletedQuest(Q00109_InSearchOfTheNest.class.getSimpleName(), "31554-04.htm");
		registerQuestItems(STAKATO_QUEENS_FANG);
	}
	
	@Override
	public int getNpcStringId()
	{
		return 640;
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		if (event.equalsIgnoreCase("31554-03.htm") && qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
			qs.setCond(2); // arrow hack
			qs.setCond(1);
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "31554-01.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "31554-06.html";
				}
				else
				{
					giveItems(player, KAHMANS_SUPPLY_BOX, BOX_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
					htmltext = "31554-05.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "31554-02.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	private void giveItem(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			if (!hasQuestItems(player, STAKATO_QUEENS_FANG))
			{
				giveItems(player, STAKATO_QUEENS_FANG, 1);
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (killer.isInParty())
		{
			for (Player member : killer.getParty().getMembers())
			{
				if (LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, member, false))
				{
					giveItem(member);
				}
			}
		}
		else
		{
			giveItem(killer);
		}
	}
}
