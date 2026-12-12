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
package quests.Q00016_TheComingDarkness;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00017_LightAndDarkness.Q00017_LightAndDarkness;

/**
 * The Coming Darkness (16)
 * @author Mobius
 */
public class Q00016_TheComingDarkness extends Quest
{
	// NPCs
	private static final int HIERARCH = 31517;
	private static final int EVIL_ALTAR_1 = 31512;
	private static final int EVIL_ALTAR_2 = 31513;
	private static final int EVIL_ALTAR_3 = 31514;
	private static final int EVIL_ALTAR_4 = 31515;
	private static final int EVIL_ALTAR_5 = 31516;
	
	// Item
	private static final int CRYSTAL_OF_SEAL = 7167;
	
	// Misc
	private static final int MIN_LEVEL = 62;
	
	public Q00016_TheComingDarkness()
	{
		super(16, "The Coming Darkness");
		addStartNpc(HIERARCH);
		addTalkId(HIERARCH, EVIL_ALTAR_1, EVIL_ALTAR_2, EVIL_ALTAR_3, EVIL_ALTAR_4, EVIL_ALTAR_5);
		registerQuestItems(CRYSTAL_OF_SEAL);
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
			case "31517-02.htm":
			{
				return event;
			}
			case "31517-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasFinishedLightAndDarkness(player))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, CRYSTAL_OF_SEAL, 5);
				return event;
			}
			case "31512-02.html":
			case "31513-02.html":
			case "31514-02.html":
			case "31515-02.html":
			case "31516-02.html":
			{
				final int npcId = Integer.parseInt(event.substring(0, 5));
				if (!qs.isCond((npcId - EVIL_ALTAR_1) + 1))
				{
					return null;
				}
				
				if (!hasQuestItems(player, CRYSTAL_OF_SEAL))
				{
					return npcId + "-03.html";
				}
				
				takeItems(player, CRYSTAL_OF_SEAL, 1);
				qs.setCond(qs.getCond() + 1, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			case State.CREATED:
			{
				if (hasFinishedLightAndDarkness(player))
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "31517-01.htm" : "31517-03.html";
				}
				break;
			}
			case State.STARTED:
			{
				final int npcId = npc.getId();
				final int cond = qs.getCond();
				if (npcId == HIERARCH)
				{
					if (cond == 6)
					{
						addExpAndSp(player, 865187, 69172);
						qs.exitQuest(false, true);
						htmltext = "31517-07.html";
					}
					else if ((cond + getQuestItemsCount(player, CRYSTAL_OF_SEAL)) >= 6)
					{
						htmltext = "31517-05.html";
					}
					else
					{
						// The crystals of binding are gone, the Hierarch casts the player out.
						qs.exitQuest(true, true);
						htmltext = "31517-06.html";
					}
				}
				else if (cond == ((npcId - EVIL_ALTAR_1) + 1))
				{
					htmltext = hasQuestItems(player, CRYSTAL_OF_SEAL) ? (npcId + "-01.html") : (npcId + "-04.html");
				}
				else if (cond == ((npcId - EVIL_ALTAR_1) + 2))
				{
					htmltext = npcId + "-05.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	private static boolean hasFinishedLightAndDarkness(Player player)
	{
		final QuestState qs = player.getQuestState(Q00017_LightAndDarkness.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
}
