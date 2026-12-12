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
package quests.Q00140_ShadowFoxPart2;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00139_ShadowFoxPart1.Q00139_ShadowFoxPart1;

/**
 * Shadow Fox - 2 (140)
 * @author Nonom, Mobius
 */
public class Q00140_ShadowFoxPart2 extends Quest
{
	// NPCs
	private static final int KLUCK = 30895;
	private static final int XENOVIA = 30912;
	
	// Items
	private static final int DARK_CRYSTAL = 10347;
	private static final int DARK_OXYDE = 10348;
	private static final int CRYPTOGRAM_OF_THE_GODDESS_SWORD = 10349;
	
	// Monsters
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20789, 45); // Crokian
		MOBS.put(20790, 58); // Dailaon
		MOBS.put(20791, 100); // Crokian Warrior
		MOBS.put(20792, 92); // Farhite
	}
	
	// Misc
	private static final int MIN_LEVEL = 37;
	private static final int MAX_REWARD_LEVEL = 42;
	private static final int CHANCE = 8;
	private static final int CRYSTAL_COUNT = 5;
	private static final int OXYDE_COUNT = 2;
	
	public Q00140_ShadowFoxPart2()
	{
		super(140, "Shadow Fox II");
		addStartNpc(KLUCK);
		addTalkId(KLUCK, XENOVIA);
		addKillId(MOBS.keySet());
		registerQuestItems(DARK_CRYSTAL, DARK_OXYDE, CRYPTOGRAM_OF_THE_GODDESS_SWORD);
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
			case "30895-05.html":
			case "30895-06.html":
			case "30912-03.html":
			case "30912-04.html":
			case "30912-05.html":
			case "30912-08.html":
			case "30895-10.html":
			{
				htmltext = event;
				break;
			}
			case "30895-03.htm":
			{
				final QuestState qst = player.getQuestState(Q00139_ShadowFoxPart1.class.getSimpleName());
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (qst != null) && qst.isCompleted())
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "30895-07.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "30912-06.html":
			{
				if (qs.isCond(2))
				{
					qs.set("talk", "1");
					htmltext = event;
				}
				break;
			}
			case "30912-09.html":
			{
				if (qs.isCond(2))
				{
					qs.unset("talk");
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "30912-14.html":
			{
				if (qs.isCond(3) && (getQuestItemsCount(player, DARK_CRYSTAL) >= CRYSTAL_COUNT))
				{
					if (getRandom(10) <= CHANCE)
					{
						if (getQuestItemsCount(player, DARK_OXYDE) < OXYDE_COUNT)
						{
							giveItems(player, DARK_OXYDE, 1);
							takeItems(player, DARK_CRYSTAL, 5);
							htmltext = "30912-12.html";
							break;
						}
						
						giveItems(player, CRYPTOGRAM_OF_THE_GODDESS_SWORD, 1);
						takeItems(player, DARK_CRYSTAL, -1);
						takeItems(player, DARK_OXYDE, -1);
						qs.setCond(4, true);
						htmltext = "30912-13.html";
						break;
					}
					
					takeItems(player, DARK_CRYSTAL, 5);
					htmltext = event;
				}
				break;
			}
			case "30895-11.html":
			{
				if (qs.isCond(4) && qs.isSet("talk"))
				{
					giveAdena(player, 18775, true);
					if (player.getLevel() <= MAX_REWARD_LEVEL)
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
			case KLUCK:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						final QuestState qst = player.getQuestState(Q00139_ShadowFoxPart1.class.getSimpleName());
						htmltext = (player.getLevel() >= MIN_LEVEL) ? ((qst != null) && qst.isCompleted()) ? "30895-01.htm" : "30895-00.htm" : "30895-02.htm";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "30895-04.html";
								break;
							}
							case 2:
							case 3:
							{
								htmltext = "30895-08.html";
								break;
							}
							case 4:
							{
								if (qs.isSet("talk"))
								{
									htmltext = "30895-10.html";
								}
								else
								{
									takeItems(player, CRYPTOGRAM_OF_THE_GODDESS_SWORD, -1);
									qs.set("talk", "1");
									htmltext = "30895-09.html";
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
			case XENOVIA:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "30912-01.html";
							break;
						}
						case 2:
						{
							htmltext = qs.isSet("talk") ? "30912-07.html" : "30912-02.html";
							break;
						}
						case 3:
						{
							htmltext = (getQuestItemsCount(player, DARK_CRYSTAL) >= CRYSTAL_COUNT) ? "30912-11.html" : "30912-10.html";
							break;
						}
						case 4:
						{
							htmltext = "30912-15.html";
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
		
		if (getRandom(100) < MOBS.get(npc.getId()))
		{
			giveItems(member, DARK_CRYSTAL, 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
