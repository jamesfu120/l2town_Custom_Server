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
package quests.Q00142_FallenAngelRequestOfDawn;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Fallen Angel - Request of Dawn (142)
 * @author Nonom, Mobius
 */
public class Q00142_FallenAngelRequestOfDawn extends Quest
{
	// NPCs
	private static final int RAYMOND = 30289;
	private static final int CASIAN = 30612;
	private static final int NATOOLS = 30894;
	private static final int ROCK = 32368;
	
	// Monsters
	private static final int FALLEN_ANGEL = 27338;
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20079, 338); // Ant
		MOBS.put(20080, 363); // Ant Captain
		MOBS.put(20081, 611); // Ant Overseer
		MOBS.put(20082, 371); // Ant Recruit
		MOBS.put(20084, 421); // Ant Patrol
		MOBS.put(20086, 371); // Ant Guard
		MOBS.put(20087, 900); // Ant Soldier
		MOBS.put(20088, 1000); // Ant Warrior Captain
		MOBS.put(20089, 431); // Noble Ant
		MOBS.put(20090, 917); // Noble Ant Leader
	}
	
	// Items
	private static final int CRYPTOGRAM_OF_THE_ANGEL_SEARCH = 10351;
	private static final int PROPHECY_FRAGMENT = 10352;
	private static final int FALLEN_ANGEL_BLOOD = 10353;
	
	// Misc
	private static final int MAX_REWARD_LEVEL = 43;
	private static final int FRAGMENT_COUNT = 30;
	private boolean isAngelSpawned = false;
	
	public Q00142_FallenAngelRequestOfDawn()
	{
		super(142, "Fallen Angel - Request of Dawn");
		addTalkId(NATOOLS, RAYMOND, CASIAN, ROCK);
		addKillId(MOBS.keySet());
		addKillId(FALLEN_ANGEL);
		registerQuestItems(CRYPTOGRAM_OF_THE_ANGEL_SEARCH, PROPHECY_FRAGMENT, FALLEN_ANGEL_BLOOD);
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
			case "30894-02.html":
			case "30289-03.html":
			case "30289-04.html":
			case "30612-03.html":
			case "30612-04.html":
			case "30612-06.html":
			case "30612-07.html":
			{
				htmltext = event;
				break;
			}
			case "30894-01.html":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "30894-03.html":
			{
				if (qs.isCond(1))
				{
					giveItems(player, CRYPTOGRAM_OF_THE_ANGEL_SEARCH, 1);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "30289-05.html":
			{
				if (qs.isCond(2))
				{
					qs.unset("talk");
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "30612-05.html":
			{
				if (qs.isCond(3))
				{
					qs.set("talk", "2");
					htmltext = event;
				}
				break;
			}
			case "30612-08.html":
			{
				if (qs.isCond(3))
				{
					qs.unset("talk");
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "32368-04.html":
			{
				if (qs.isCond(5))
				{
					if (isAngelSpawned)
					{
						htmltext = "32368-03.html";
						break;
					}
					
					addSpawn(FALLEN_ANGEL, npc.getX() + 100, npc.getY() + 100, npc.getZ(), 0, false, 120000);
					isAngelSpawned = true;
					startScriptTimer("despawn", 120000, player);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "despawn":
			{
				if (isAngelSpawned)
				{
					isAngelSpawned = false;
				}
				break;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case NATOOLS:
			{
				switch (qs.getState())
				{
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "30894-01.html";
								break;
							}
							default:
							{
								htmltext = "30894-04.html";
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
			case RAYMOND:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "30289-01.html";
							break;
						}
						case 2:
						{
							if (qs.isSet("talk"))
							{
								htmltext = "30289-03.html";
							}
							else
							{
								takeItems(player, CRYPTOGRAM_OF_THE_ANGEL_SEARCH, -1);
								qs.set("talk", "1");
								htmltext = "30289-02.html";
							}
							break;
						}
						case 3:
						case 4:
						case 5:
						{
							htmltext = "30289-06.html";
							break;
						}
						case 6:
						{
							giveAdena(player, 92676, true);
							if (player.getLevel() <= MAX_REWARD_LEVEL)
							{
								addExpAndSp(player, 223036, 13901);
							}
							
							qs.exitQuest(false, true);
							htmltext = "30289-07.html";
							break;
						}
					}
				}
				break;
			}
			case CASIAN:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						{
							htmltext = "30612-01.html";
							break;
						}
						case 3:
						{
							final int talk = qs.getInt("talk");
							if (talk == 1)
							{
								htmltext = "30612-03.html";
							}
							else if (talk == 2)
							{
								htmltext = "30612-06.html";
							}
							else
							{
								htmltext = "30612-02.html";
								qs.set("talk", "1");
							}
							break;
						}
						case 4:
						case 5:
						case 6:
						{
							htmltext = "30612-09.html";
							break;
						}
					}
				}
				break;
			}
			case ROCK:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 5:
						{
							htmltext = "32368-02.html";
							break;
						}
						case 6:
						{
							htmltext = "32368-05.html";
							break;
						}
						default:
						{
							htmltext = "32368-01.html";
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
		final int npcId = npc.getId();
		final QuestState qs;
		if (npcId == FALLEN_ANGEL)
		{
			qs = getQuestState(player, false);
			if (qs.isCond(5))
			{
				giveItems(player, FALLEN_ANGEL_BLOOD, 1);
				qs.setCond(6, true);
				isAngelSpawned = false;
			}
		}
		else
		{
			final Player member = getRandomPartyMember(player, 4);
			if (member != null)
			{
				qs = getQuestState(member, false);
				if (getRandom(1000) < MOBS.get(npcId))
				{
					giveItems(member, PROPHECY_FRAGMENT, 1);
					if (getQuestItemsCount(member, PROPHECY_FRAGMENT) >= FRAGMENT_COUNT)
					{
						takeItems(member, PROPHECY_FRAGMENT, -1);
						qs.setCond(5, true);
					}
					else
					{
						playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
			}
		}
	}
}
