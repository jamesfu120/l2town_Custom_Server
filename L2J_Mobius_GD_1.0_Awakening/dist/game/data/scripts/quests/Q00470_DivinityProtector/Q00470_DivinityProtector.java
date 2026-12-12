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
package quests.Q00470_DivinityProtector;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Divinity Protector (470)
 * @author St3eT, Trevor The Third
 */
public class Q00470_DivinityProtector extends Quest
{
	// NPCs
	private static final int ADVENTURER = 33463;
	private static final int AGRIPEL = 31348;
	private static final int EYE_OF_SPLENDOR = 21520;
	private static final int CLAWS_OF_SPLENDOR = 21521;
	private static final int FLASH_OF_SPLENDOR = 21523;
	private static final int BLADE_OF_SPLENDOR = 21524;
	private static final int WISDOM_OF_SPLENDOR = 21526;
	private static final int FURY_OF_SPLENDOR = 21527;
	private static final int SOUL_OF_SPLENDOR = 21529;
	private static final int VICTORY_OF_SPLENDOR = 21530;
	private static final int SHOUT_OF_SPLENDOR = 21532;
	private static final int ALLIANCE_OF_SPLENDOR = 21533;
	private static final int SIGNET_OF_SPLENDOR = 21535;
	private static final int CROWN_OF_SPLENDOR = 21536;
	private static final int FANG_OF_SPLENDOR = 21537;
	private static final int WAILING_OF_SPLENDOR = 21539;
	private static final int PILGRIM_OF_SPLENDOR = 21541;
	private static final int PILGRIMS_DISCIPLE = 21542;
	private static final int PILGRIMS_SERVANT = 21543;
	private static final int JUDGE_OF_SPLENDOR = 21544;
	private static final int JUDGE_OF_FIRE = 21545;
	private static final int JUDGE_OF_LIGHT = 21546;
	private static final int[] MONSTERS =
	{
		EYE_OF_SPLENDOR,
		CLAWS_OF_SPLENDOR,
		FLASH_OF_SPLENDOR,
		BLADE_OF_SPLENDOR,
		WISDOM_OF_SPLENDOR,
		FURY_OF_SPLENDOR,
		SOUL_OF_SPLENDOR,
		VICTORY_OF_SPLENDOR,
		SHOUT_OF_SPLENDOR,
		ALLIANCE_OF_SPLENDOR,
		SIGNET_OF_SPLENDOR,
		CROWN_OF_SPLENDOR,
		FANG_OF_SPLENDOR,
		WAILING_OF_SPLENDOR,
		PILGRIM_OF_SPLENDOR,
		PILGRIMS_DISCIPLE,
		PILGRIMS_SERVANT,
		JUDGE_OF_SPLENDOR,
		JUDGE_OF_FIRE,
		JUDGE_OF_LIGHT,
	};
	
	// Items
	private static final int REMNANT_ASH = 19489;
	
	// Misc
	private static final int MIN_LEVEL = 60;
	private static final int MAX_LEVEL = 64;
	
	// Rewards
	private static final int EXP_REWARD = 1879400;
	private static final int SP_REWARD = 1782000;
	private static final int ADENA_REWARD = 194000;
	
	public Q00470_DivinityProtector()
	{
		super(470);
		addStartNpc(ADVENTURER);
		addTalkId(ADVENTURER, AGRIPEL);
		addKillId(MONSTERS);
		registerQuestItems(REMNANT_ASH);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33463-07.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "33463-02.htm":
			case "33463-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33463-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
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
				if (npc.getId() == ADVENTURER)
				{
					htmltext = "33463-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == ADVENTURER)
				{
					if (qs.isCond(1))
					{
						htmltext = "33463-05.html";
					}
					else if (qs.isCond(2))
					{
						htmltext = "33463-06.html";
					}
				}
				else if (npc.getId() == AGRIPEL)
				{
					if (qs.isCond(1))
					{
						htmltext = "31348-01.html";
					}
					else if (qs.isCond(2))
					{
						qs.exitQuest(QuestFinishType.DAILY, true);
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						htmltext = "31348-02.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if ((npc.getId() == ADVENTURER) && qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					htmltext = "33463-01.htm";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			if (giveItemRandomly(killer, REMNANT_ASH, 1, 20, 0.20, true))
			{
				qs.setCond(2);
			}
		}
	}
}
