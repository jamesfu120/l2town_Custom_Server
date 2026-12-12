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
package quests.Q00143_FallenAngelRequestOfDusk;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Fallen Angel - Request of Dusk (143)
 * @author Nonom, Mobius
 */
public class Q00143_FallenAngelRequestOfDusk extends Quest
{
	// NPCs
	private static final int TOBIAS = 30297;
	private static final int CASIAN = 30612;
	private static final int NATOOLS = 30894;
	private static final int ROCK = 32368;
	private static final int ANGEL = 32369;
	
	// Items
	private static final int SEALED_PROPHECY_PATH_OF_THE_GOD = 10354;
	private static final int PROPHECY_PATH_OF_THE_GOD = 10355;
	private static final int EMPTY_SOUND_CRYSTAL = 10356;
	private static final int ANGEL_MEDICINE = 10357;
	private static final int ANGELS_MESSAGE = 10358;
	
	// Misc
	private static final int MAX_REWARD_LEVEL = 43;
	private boolean isAngelSpawned = false;
	
	public Q00143_FallenAngelRequestOfDusk()
	{
		super(143, "Fallen Angel - Request of Dusk");
		addTalkId(NATOOLS, TOBIAS, CASIAN, ROCK, ANGEL);
		registerQuestItems(SEALED_PROPHECY_PATH_OF_THE_GOD, PROPHECY_PATH_OF_THE_GOD, EMPTY_SOUND_CRYSTAL, ANGEL_MEDICINE, ANGELS_MESSAGE);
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
			case "30297-04.html":
			case "30612-05.html":
			case "30612-06.html":
			case "30612-07.html":
			case "30612-08.html":
			case "32369-04.html":
			case "32369-05.html":
			case "32369-07.html":
			case "32369-08.html":
			case "32369-09.html":
			case "32369-10.html":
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
					qs.setCond(2, true);
					giveItems(player, SEALED_PROPHECY_PATH_OF_THE_GOD, 1);
					htmltext = event;
				}
				break;
			}
			case "30297-03.html":
			{
				if (qs.isCond(2))
				{
					takeItems(player, SEALED_PROPHECY_PATH_OF_THE_GOD, -1);
					qs.set("talk", "1");
					htmltext = event;
				}
				break;
			}
			case "30297-05.html":
			{
				if (qs.isCond(2))
				{
					qs.unset("talk");
					qs.setCond(3, true);
					giveItems(player, PROPHECY_PATH_OF_THE_GOD, 1);
					giveItems(player, EMPTY_SOUND_CRYSTAL, 1);
					htmltext = event;
				}
				break;
			}
			case "30612-03.html":
			{
				if (qs.isCond(3))
				{
					takeItems(player, PROPHECY_PATH_OF_THE_GOD, -1);
					qs.set("talk", "1");
					htmltext = event;
				}
				break;
			}
			case "30612-09.html":
			{
				if (qs.isCond(3))
				{
					qs.unset("talk");
					qs.setCond(4, true);
					giveItems(player, ANGEL_MEDICINE, 1);
					htmltext = event;
				}
				break;
			}
			case "32368-04.html":
			{
				if (qs.isCond(4))
				{
					if (isAngelSpawned)
					{
						htmltext = "32368-03.html";
						break;
					}
					
					addSpawn(ANGEL, npc.getX() + 100, npc.getY() + 100, npc.getZ(), 0, false, 120000);
					startScriptTimer("despawn", 120000, player);
					isAngelSpawned = true;
					htmltext = event;
				}
				break;
			}
			case "32369-03.html":
			{
				if (qs.isCond(4))
				{
					takeItems(player, ANGEL_MEDICINE, -1);
					qs.set("talk", "1");
					htmltext = event;
				}
				break;
			}
			case "32369-06.html":
			{
				if (qs.isCond(4) && (qs.getInt("talk") == 1))
				{
					qs.set("talk", "2");
					htmltext = event;
				}
				break;
			}
			case "32369-11.html":
			{
				if (qs.isCond(4) && (qs.getInt("talk") == 2))
				{
					qs.unset("talk");
					takeItems(player, EMPTY_SOUND_CRYSTAL, -1);
					giveItems(player, ANGELS_MESSAGE, 1);
					qs.setCond(5, true);
					npc.deleteMe();
					isAngelSpawned = false;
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
			case TOBIAS:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "30297-01.html";
							break;
						}
						case 2:
						{
							htmltext = qs.isSet("talk") ? "30297-04.html" : "30297-02.html";
							break;
						}
						case 3:
						case 4:
						{
							htmltext = "30297-06.html";
							break;
						}
						case 5:
						{
							giveAdena(player, 89046, true);
							if (player.getLevel() <= MAX_REWARD_LEVEL)
							{
								addExpAndSp(player, 223036, 13901);
							}
							
							qs.exitQuest(false, true);
							htmltext = "30297-07.html";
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
							htmltext = qs.isSet("talk") ? "30612-04.html" : "30612-02.html";
							break;
						}
						default:
						{
							htmltext = "30612-10.html";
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
						case 1:
						case 2:
						case 3:
						{
							htmltext = "32368-01.html";
							break;
						}
						case 4:
						{
							htmltext = "32368-02.html";
							break;
						}
						case 5:
						{
							htmltext = "32368-05.html";
							break;
						}
					}
				}
				break;
			}
			case ANGEL:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						{
							htmltext = "32369-01.html";
							break;
						}
						case 4:
						{
							final int talk = qs.getInt("talk");
							if (talk == 1)
							{
								htmltext = "32369-04.html";
							}
							else if (talk == 2)
							{
								htmltext = "32369-07.html";
							}
							else
							{
								htmltext = "32369-02.html";
							}
							break;
						}
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
