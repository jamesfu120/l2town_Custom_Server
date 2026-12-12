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
package quests.Q00250_WatchWhatYouEat;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Watch What You Eat (250)
 * @author Gnacik, Mobius
 * @version 2010-08-05 Based on Freya PTS
 */
public class Q00250_WatchWhatYouEat extends Quest
{
	// NPCs
	private static final int SALLY = 32743;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	// Mobs - Items
	private static final int[][] MOBS =
	{
		// @formatter:off
		{ 18864, 15493 },
		{ 18865, 15494 },
		{ 18868, 15495 }
		// @formatter:on
	};
	
	public Q00250_WatchWhatYouEat()
	{
		super(250);
		addStartNpc(SALLY);
		addFirstTalkId(SALLY);
		addTalkId(SALLY);
		for (int[] mob : MOBS)
		{
			addKillId(mob[0]);
		}
		
		registerQuestItems(15493, 15494, 15495);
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
			case "cute_harry_q0250_02.htm":
			case "cute_harry_q0250_07.htm":
			case "cute_harry_q0250_08.htm":
			case "cute_harry_q0250_09.htm":
			case "32743-20.html":
			case "32743-21.html":
			case "32743-24.html":
			case "32743-25.html":
			case "32743-26.html":
			case "32743-27.html":
			{
				htmltext = event;
				break;
			}
			case "cute_harry_q0250_03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "32743-22.html":
			{
				htmltext = qs.isCompleted() ? "32743-23.html" : event;
				break;
			}
			case "cute_harry_q0250_10.htm":
			{
				if (qs.isCond(2))
				{
					giveAdena(player, 135661, true);
					addExpAndSp(player, 698334, 76369);
					qs.exitQuest(false, true);
					htmltext = event;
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
		if (npc.getId() != SALLY)
		{
			return htmltext;
		}
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "cute_harry_q0250_01.htm" : "cute_harry_q0250_11.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "cute_harry_q0250_04.htm";
				}
				else if (qs.isCond(2))
				{
					if (hasQuestItems(player, MOBS[0][1]) && hasQuestItems(player, MOBS[1][1]) && hasQuestItems(player, MOBS[2][1]))
					{
						htmltext = "cute_harry_q0250_05.htm";
						for (int[] items : MOBS)
						{
							takeItems(player, items[1], -1);
						}
					}
					else
					{
						htmltext = "cute_harry_q0250_06.htm";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "cute_harry_q0250_12.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (npc.getId() == SALLY)
		{
			return "32743-20.html";
		}
		
		return null;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		final int npcId = npc.getId();
		for (int[] mob : MOBS)
		{
			if ((npcId == mob[0]) && !hasQuestItems(player, mob[1]))
			{
				giveItems(player, mob[1], 1);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
		
		if (hasQuestItems(player, MOBS[0][1]) && hasQuestItems(player, MOBS[1][1]) && hasQuestItems(player, MOBS[2][1]))
		{
			qs.setCond(2, true);
		}
	}
}
