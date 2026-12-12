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
package quests.Q00763_ADauntingTask;

import java.util.Arrays;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * A Daunting Task (763)
 * @author St3eT, Mobius
 */
public class Q00763_ADauntingTask extends Quest
{
	// NPCs
	private static final int ANDREI = 31292;
	private static final int JANITT = 33851;
	private static final int[] MONSTERS_MALICE =
	{
		21294, // Canyon Antelope
		21296, // Canyon Bandersnatch
		23311, // Valley Buffalo
		23312, // Valley Grendel
	};
	private static final int[] MONSTERS_EYE =
	{
		21295, // Canyon Antelope Slave
		21297, // Canyon Bandersnatch Slave
		21299, // Valley Buffalo Slave
		21304, // Valley Grendel Slave
	};
	
	// Items
	private static final ItemHolder EYE = new ItemHolder(36672, 200);
	private static final ItemHolder MALICE = new ItemHolder(36673, 200);
	
	// Rewards
	private static final long EXP = 474767890;
	private static final int SP = 5026;
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final int MAX_LEVEL = 75;
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.REPEATABLE; // REPEATABLE, ONE_TIME, DAILY
	
	public Q00763_ADauntingTask()
	{
		super(763);
		addStartNpc(ANDREI);
		addTalkId(ANDREI, JANITT);
		addKillId(MONSTERS_EYE);
		addKillId(MONSTERS_MALICE);
		registerQuestItems(EYE.getId(), MALICE.getId());
		addCondMinLevel(MIN_LEVEL, "noLevel.html");
		addCondMaxLevel(MAX_LEVEL, "noLevel.html");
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
			case "31292-02.htm":
			case "31292-03.htm":
			case "33851-02.html":
			{
				htmltext = event;
				break;
			}
			case "31292-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				// Starts
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33851-03.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				// Killing Cond
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "31292-06.html":
			{
				if (qs.isCond(3))
				{
					// Rewards
					if (player.getLevel() >= MIN_LEVEL)
					{
						addExpAndSp(player, EXP, SP);
					}
					
					takeAllItems(player, EYE, MALICE);
					qs.exitQuest(QUEST_TYPE, true);
					htmltext = event;
					break;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "31292-01.htm";
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == ANDREI)
				{
					if (qs.isCond(3))
					{
						htmltext = "31292-05.html";
					}
					else
					{
						htmltext = "31292-04.html";
					}
				}
				else if (npc.getId() == JANITT)
				{
					if (qs.isCond(1))
					{
						htmltext = "33851-01.html";
					}
					else
					{
						htmltext = "33851-03.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
				}
				else
				{
					qs.setState(State.CREATED);
					htmltext = "31292-01.htm";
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
		if ((qs != null) && qs.isCond(2))
		{
			if (contains(MONSTERS_EYE, npc.getId()) && (getQuestItemsCount(killer, EYE.getId()) < 200))
			{
				giveItems(killer, EYE.getId(), 1);
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			else if (contains(MONSTERS_MALICE, npc.getId()) && (getQuestItemsCount(killer, MALICE.getId()) < 200))
			{
				giveItems(killer, MALICE.getId(), 1);
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			
			if ((getQuestItemsCount(killer, EYE.getId()) >= 200) && (getQuestItemsCount(killer, MALICE.getId()) >= 200))
			{
				// Finish
				qs.setCond(3, true);
				showOnScreenMsg(killer, NpcStringId.YOU_CAN_GATHER_MORE_POWERFUL_DARK_MALICE, ExShowScreenMessage.TOP_CENTER, 6000);
			}
		}
	}
	
	public static boolean contains(int[] arr, Integer item)
	{
		return Arrays.stream(arr).anyMatch(item::equals);
	}
}
