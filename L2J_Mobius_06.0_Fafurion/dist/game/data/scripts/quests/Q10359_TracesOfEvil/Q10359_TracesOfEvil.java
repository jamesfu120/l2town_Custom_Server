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
package quests.Q10359_TracesOfEvil;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Traces of Evil (10359)
 * @author St3eT, Trevor The Third
 */
public class Q10359_TracesOfEvil extends Quest
{
	// NPCs
	private static final int ADVENTURER_GUIDE = 31795;
	private static final int FRED = 33179;
	private static final int RAYMOND = 30289;
	private static final int RAINS = 30288;
	private static final int TOBIAS = 30297;
	private static final int DRIKUS = 30505;
	private static final int MENDIO = 30504;
	private static final int GERSHWIN = 32196;
	private static final int ESRANDELL = 30158;
	private static final int ELLENIA = 30155;
	private static final int MONSTER_EYE_WATCHER = 20067;
	private static final int LESSER_BASILISK = 20070;
	private static final int BASILISK = 20072;
	private static final int TYRANT = 20192;
	private static final int SAHARA = 23026;
	private static final int SKELETON_MARAUDER = 23097;
	private static final int GRANITE_GOLEM = 23098;
	private static final int[] MONSTERS =
	{
		MONSTER_EYE_WATCHER,
		LESSER_BASILISK,
		BASILISK,
		TYRANT,
		SAHARA,
		SKELETON_MARAUDER,
		GRANITE_GOLEM,
	};
	
	// Items
	private static final int SUSPICIOUS_FRAGMENT = 17586;
	
	// Misc
	private static final int MIN_LEVEL = 34;
	private static final int MAX_LEVEL = 40;
	
	// Rewards
	private static final int EXP_REWARD = 2160000;
	private static final int SP_REWARD = 216;
	private static final int ADENA_REWARD = 108000;
	
	public Q10359_TracesOfEvil()
	{
		super(10359);
		addStartNpc(ADVENTURER_GUIDE);
		addTalkId(ADVENTURER_GUIDE, FRED, RAYMOND, RAINS, TOBIAS, DRIKUS, MENDIO, GERSHWIN, ESRANDELL, ELLENIA);
		addKillId(MONSTERS);
		registerQuestItems(SUSPICIOUS_FRAGMENT);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "31795-08.htm");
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
			case "31795-02.htm":
			case "31795-03.htm":
			case "33179-02.htm":
			case "30297-09.html":
			case "30289-09.html":
			case "30288-09.html":
			case "30505-09.html":
			case "30504-09.html":
			case "30158-09.html":
			case "32196-09.html":
			case "30155-09.html":
			{
				htmltext = event;
				break;
			}
			case "31795-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				htmltext = event;
				break;
			}
			case "33179-03.htm":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					htmltext = event;
				}
				break;
			}
			case "30297-10.html":
			case "30289-10.html":
			case "30288-10.html":
			case "30505-10.html":
			case "30504-10.html":
			case "30158-10.html":
			case "32196-10.html":
			case "30155-10.html":
			{
				if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == ADVENTURER_GUIDE)
				{
					htmltext = "31795-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case ADVENTURER_GUIDE:
					{
						htmltext = "31795-06.htm";
						break;
					}
					case FRED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "33179-01.htm";
								break;
							}
							case 2:
							{
								htmltext = "33179-04.htm";
								break;
							}
							case 3:
							{
								switch (player.getRace())
								{
									case HUMAN:
									{
										qs.setCond(player.isMageClass() ? 4 : 5);
										htmltext = player.isMageClass() ? "33179-06.htm" : "33179-11.htm";
										break;
									}
									case DARK_ELF:
									{
										qs.setCond(6);
										htmltext = "33179-05.htm";
										break;
									}
									case ORC:
									{
										qs.setCond(7);
										htmltext = "33179-07.htm";
										break;
									}
									case DWARF:
									{
										qs.setCond(8);
										htmltext = "33179-08.htm";
										break;
									}
									case KAMAEL:
									{
										qs.setCond(9);
										htmltext = "33179-09.htm";
										break;
									}
									case ELF:
									{
										qs.setCond(player.isMageClass() ? 11 : 10);
										htmltext = player.isMageClass() ? "33179-12.htm" : "33179-10.htm";
										break;
									}
								}
								
								takeItems(player, SUSPICIOUS_FRAGMENT, 20);
								playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
								break;
							}
						}
						break;
					}
					case RAYMOND:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "30289-01.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "30289-08.html" : "30289-02.html";
									break;
								}
								case ORC:
								{
									htmltext = "30289-03.html";
									break;
								}
								case DWARF:
								{
									htmltext = "30289-04.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "30289-05.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "30289-06.html" : "30289-07.html";
									break;
								}
							}
						}
						break;
					}
					case RAINS:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "30288-01.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "30288-02.html" : "30288-08.html";
									break;
								}
								case ORC:
								{
									htmltext = "30288-03.html";
									break;
								}
								case DWARF:
								{
									htmltext = "30288-04.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "30288-05.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "30288-06.html" : "30288-07.html";
									break;
								}
							}
						}
						break;
					}
					case TOBIAS:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "30297-08.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "30297-01.html" : "30297-02.html";
									break;
								}
								case ORC:
								{
									htmltext = "30297-03.html";
									break;
								}
								case DWARF:
								{
									htmltext = "30297-04.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "30297-05.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "30297-06.html" : "30297-07.html";
									break;
								}
							}
						}
						break;
					}
					case DRIKUS:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "30505-01.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "30505-02.html" : "30505-03.html";
									break;
								}
								case ORC:
								{
									htmltext = "30505-08.html";
									break;
								}
								case DWARF:
								{
									htmltext = "30505-04.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "30505-05.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "30505-06.html" : "30505-07.html";
									break;
								}
							}
						}
						break;
					}
					case MENDIO:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "30504-01.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "30504-02.html" : "30504-03.html";
									break;
								}
								case ORC:
								{
									htmltext = "30504-04.html";
									break;
								}
								case DWARF:
								{
									htmltext = "30504-08.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "30504-05.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "30504-06.html" : "30504-07.html";
									break;
								}
							}
						}
						break;
					}
					case GERSHWIN:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "32196-01.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "32196-02.html" : "32196-03.html";
									break;
								}
								case ORC:
								{
									htmltext = "32196-04.html";
									break;
								}
								case DWARF:
								{
									htmltext = "32196-05.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "32196-08.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "32196-06.html" : "32196-07.html";
									break;
								}
							}
						}
						break;
					}
					case ESRANDELL:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "30158-01.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "30158-02.html" : "30158-03.html";
									break;
								}
								case ORC:
								{
									htmltext = "30158-04.html";
									break;
								}
								case DWARF:
								{
									htmltext = "30158-05.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "30158-06.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "30158-08.html" : "30158-07.html";
									break;
								}
							}
						}
						break;
					}
					case ELLENIA:
					{
						if ((qs.getCond() >= 4) && (qs.getCond() <= 11))
						{
							switch (player.getRace())
							{
								case DARK_ELF:
								{
									htmltext = "30155-01.html";
									break;
								}
								case HUMAN:
								{
									htmltext = player.isMageClass() ? "30155-02.html" : "30155-03.html";
									break;
								}
								case ORC:
								{
									htmltext = "30155-04.html";
									break;
								}
								case DWARF:
								{
									htmltext = "30155-05.html";
									break;
								}
								case KAMAEL:
								{
									htmltext = "30155-06.html";
									break;
								}
								case ELF:
								{
									htmltext = player.isMageClass() ? "30155-07.html" : "30155-08.html";
									break;
								}
							}
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				switch (npc.getId())
				{
					case ADVENTURER_GUIDE:
					{
						htmltext = "31795-07.html";
						break;
					}
					case FRED:
					{
						htmltext = "33179-13.html";
						break;
					}
					case RAYMOND:
					case RAINS:
					case TOBIAS:
					case DRIKUS:
					case MENDIO:
					case GERSHWIN:
					case ESRANDELL:
					case ELLENIA:
					{
						htmltext = npc.getId() + "-11.html";
						break;
					}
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
		if ((qs != null) && qs.isStarted() && qs.isCond(2))
		{
			if (giveItemRandomly(killer, npc, SUSPICIOUS_FRAGMENT, 1, 1, 20, 0.4, true))
			{
				qs.setCond(3);
			}
		}
	}
}