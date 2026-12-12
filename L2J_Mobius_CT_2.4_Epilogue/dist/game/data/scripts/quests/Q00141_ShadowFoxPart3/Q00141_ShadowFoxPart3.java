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
package quests.Q00141_ShadowFoxPart3;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00140_ShadowFoxPart2.Q00140_ShadowFoxPart2;
import quests.Q00998_FallenAngelSelect.Q00998_FallenAngelSelect;

/**
 * Shadow Fox - 3 (141)
 * @author Nonom, Mobius
 */
public class Q00141_ShadowFoxPart3 extends Quest
{
	// NPCs
	private static final int NATOOLS = 30894;
	
	// Monsters
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20135, 53); // Alligator
		MOBS.put(20791, 100); // Crokian Warrior
		MOBS.put(20792, 92); // Farhite
	}
	
	// Items
	private static final int PREDECESSORS_REPORT = 10350;
	
	// Misc
	private static final int MIN_LEVEL = 37;
	private static final int MAX_REWARD_LEVEL = 42;
	private static final int REPORT_COUNT = 30;
	
	public Q00141_ShadowFoxPart3()
	{
		super(141, "Shadow Fox III");
		addStartNpc(NATOOLS);
		addTalkId(NATOOLS);
		addKillId(MOBS.keySet());
		registerQuestItems(PREDECESSORS_REPORT);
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
			case "30894-05.html":
			case "30894-10.html":
			case "30894-11.html":
			case "30894-12.html":
			case "30894-13.html":
			case "30894-14.html":
			case "30894-16.html":
			case "30894-17.html":
			case "30894-19.html":
			case "30894-20.html":
			{
				htmltext = event;
				break;
			}
			case "30894-03.htm":
			{
				final QuestState qst = player.getQuestState(Q00140_ShadowFoxPart2.class.getSimpleName());
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (qst != null) && qst.isCompleted())
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "30894-06.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "30894-15.html":
			{
				if (qs.isCond(3))
				{
					qs.set("talk", "2");
					htmltext = event;
				}
				break;
			}
			case "30894-18.html":
			{
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
					qs.unset("talk");
					htmltext = event;
				}
				break;
			}
			case "30894-21.html":
			{
				if (qs.isCond(4))
				{
					giveAdena(player, 88888, true);
					if (player.getLevel() <= MAX_REWARD_LEVEL)
					{
						addExpAndSp(player, 278005, 17058);
					}
					
					qs.exitQuest(false, true);
					
					final Quest q = ScriptManager.getInstance().getScript(Q00998_FallenAngelSelect.class.getSimpleName());
					if (q != null)
					{
						q.newQuestState(player).setState(State.STARTED);
					}
					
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				final QuestState qst = player.getQuestState(Q00140_ShadowFoxPart2.class.getSimpleName());
				htmltext = (player.getLevel() >= MIN_LEVEL) ? ((qst != null) && qst.isCompleted()) ? "30894-01.htm" : "30894-00.html" : "30894-02.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "30894-04.html";
						break;
					}
					case 2:
					{
						htmltext = "30894-07.html";
						break;
					}
					case 3:
					{
						final int talk = qs.getInt("talk");
						if (talk == 1)
						{
							htmltext = "30894-09.html";
						}
						else if (talk == 2)
						{
							htmltext = "30894-16.html";
						}
						else
						{
							htmltext = "30894-08.html";
							takeItems(player, PREDECESSORS_REPORT, -1);
							qs.set("talk", "1");
						}
						break;
					}
					case 4:
					{
						htmltext = "30894-19.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player member = getRandomPartyMember(player, 2);
		if (member == null)
		{
			return;
		}
		
		if (getRandom(100) < MOBS.get(npc.getId()))
		{
			giveItems(member, PREDECESSORS_REPORT, 1);
			if (getQuestItemsCount(member, PREDECESSORS_REPORT) >= REPORT_COUNT)
			{
				getQuestState(member, false).setCond(3, true);
			}
			else
			{
				playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
	}
}
