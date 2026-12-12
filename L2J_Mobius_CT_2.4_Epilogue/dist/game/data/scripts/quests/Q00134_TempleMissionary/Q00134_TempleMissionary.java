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
package quests.Q00134_TempleMissionary;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Temple Missionary (134)
 * @author malyelfik, Mobius
 */
public class Q00134_TempleMissionary extends Quest
{
	// NPCs
	private static final int GLYVKA = 30067;
	private static final int ROUKE = 31418;
	
	// Items
	private static final int GIANTS_EXPERIMENTAL_TOOL_FRAGMENT = 10335;
	private static final int GIANTS_EXPERIMENTAL_TOOL = 10336;
	private static final int GIANTS_TECHNOLOGY_REPORT = 10337;
	private static final int ROUKES_REPOT = 10338;
	private static final int BADGE_TEMPLE_MISSIONARY = 10339;
	
	// Monsters
	private static final int CRUMA_MARSHLANDS_TRAITOR = 27339;
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20157, 78); // Marsh Stakato
		MOBS.put(20229, 75); // Stinger Wasp
		MOBS.put(20230, 86); // Marsh Stakato Worker
		MOBS.put(20231, 83); // Toad Lord
		MOBS.put(20232, 81); // Marsh Stakato Soldier
		MOBS.put(20233, 95); // Marsh Spider
		MOBS.put(20234, 96); // Marsh Stakato Drone
	}
	
	// Misc
	private static final int MIN_LEVEL = 35;
	private static final int MAX_REWARD_LEVEL = 41;
	private static final int FRAGMENT_COUNT = 10;
	private static final int REPORT_COUNT = 3;
	
	public Q00134_TempleMissionary()
	{
		super(134, "Temple Missionary");
		addStartNpc(GLYVKA);
		addTalkId(GLYVKA, ROUKE);
		addKillId(CRUMA_MARSHLANDS_TRAITOR);
		addKillId(MOBS.keySet());
		registerQuestItems(GIANTS_EXPERIMENTAL_TOOL_FRAGMENT, GIANTS_EXPERIMENTAL_TOOL, GIANTS_TECHNOLOGY_REPORT, ROUKES_REPOT);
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
			case "30067-05.html":
			case "30067-09.html":
			case "31418-07.html":
			{
				htmltext = event;
				break;
			}
			case "30067-03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "30067-06.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "31418-03.html":
			{
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "31418-08.html":
			{
				if (qs.isCond(4))
				{
					qs.setCond(5, true);
					giveItems(player, ROUKES_REPOT, 1);
					qs.unset("talk");
					htmltext = event;
				}
				break;
			}
			case "30067-10.html":
			{
				if (qs.isCond(5))
				{
					giveItems(player, BADGE_TEMPLE_MISSIONARY, 1);
					giveAdena(player, 15100, true);
					if (player.getLevel() < MAX_REWARD_LEVEL)
					{
						addExpAndSp(player, 30000, 2000);
					}
					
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
		switch (npc.getId())
		{
			case GLYVKA:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= MIN_LEVEL) ? "30067-01.htm" : "30067-02.htm";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "30067-04.html";
								break;
							}
							case 2:
							case 3:
							case 4:
							{
								htmltext = "30067-07.html";
								break;
							}
							case 5:
							{
								if (qs.isSet("talk"))
								{
									htmltext = "30067-09.html";
								}
								else
								{
									takeItems(player, ROUKES_REPOT, -1);
									qs.set("talk", "1");
									htmltext = "30067-08.html";
								}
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
				break;
			}
			case ROUKE:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "31418-01.html";
							break;
						}
						case 2:
						{
							htmltext = "31418-02.html";
							break;
						}
						case 3:
						{
							final long fragmentCount = getQuestItemsCount(player, GIANTS_EXPERIMENTAL_TOOL_FRAGMENT);
							if ((fragmentCount < FRAGMENT_COUNT) && (getQuestItemsCount(player, GIANTS_TECHNOLOGY_REPORT) < REPORT_COUNT))
							{
								htmltext = "31418-04.html";
							}
							else if (fragmentCount >= FRAGMENT_COUNT)
							{
								final int count = (int) (fragmentCount / 10);
								takeItems(player, GIANTS_EXPERIMENTAL_TOOL_FRAGMENT, count * 10);
								giveItems(player, GIANTS_EXPERIMENTAL_TOOL, count);
								htmltext = "31418-05.html";
							}
							break;
						}
						case 4:
						{
							if (qs.isSet("talk"))
							{
								htmltext = "31418-07.html";
							}
							else if (getQuestItemsCount(player, GIANTS_TECHNOLOGY_REPORT) >= REPORT_COUNT)
							{
								takeItems(player, GIANTS_EXPERIMENTAL_TOOL_FRAGMENT, -1);
								takeItems(player, GIANTS_EXPERIMENTAL_TOOL, -1);
								takeItems(player, GIANTS_TECHNOLOGY_REPORT, -1);
								qs.set("talk", "1");
								htmltext = "31418-06.html";
							}
							break;
						}
						case 5:
						{
							htmltext = "31418-09.html";
							break;
						}
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player member = getRandomPartyMember(player, 3);
		if (member == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		if (npcId == CRUMA_MARSHLANDS_TRAITOR)
		{
			giveItems(member, GIANTS_TECHNOLOGY_REPORT, 1);
			if (getQuestItemsCount(member, GIANTS_TECHNOLOGY_REPORT) >= REPORT_COUNT)
			{
				getQuestState(member, false).setCond(4, true);
			}
			else
			{
				playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
		else if (hasQuestItems(member, GIANTS_EXPERIMENTAL_TOOL))
		{
			takeItems(member, GIANTS_EXPERIMENTAL_TOOL, 1);
			if (getRandom(100) != 0)
			{
				addSpawn(CRUMA_MARSHLANDS_TRAITOR, npc.getX() + 20, npc.getY() + 20, npc.getZ(), npc.getHeading(), false, 60000);
			}
		}
		else if (getRandom(100) < MOBS.get(npcId))
		{
			giveItems(member, GIANTS_EXPERIMENTAL_TOOL_FRAGMENT, 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
