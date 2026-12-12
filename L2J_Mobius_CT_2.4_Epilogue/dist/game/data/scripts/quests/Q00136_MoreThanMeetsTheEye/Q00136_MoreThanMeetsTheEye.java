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
package quests.Q00136_MoreThanMeetsTheEye;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * More Than Meets the Eye (136)
 * @author malyelfik, Mobius
 */
public class Q00136_MoreThanMeetsTheEye extends Quest
{
	// NPCs
	private static final int HARDIN = 30832;
	private static final int ERRICKIN = 30701;
	private static final int CLAYTON = 30464;
	
	// Monsters
	private static final int GLASS_JAGUAR = 20250;
	private static final int GHOST1 = 20636;
	private static final int GHOST2 = 20637;
	private static final int GHOST3 = 20638;
	private static final int MIRROR = 20639;
	
	// Items
	private static final int ECTOPLASM = 9787;
	private static final int STABILIZED_ECTOPLASM = 9786;
	private static final int ORDER = 9788;
	private static final int GLASS_JAGUAR_CRYSTAL = 9789;
	private static final int BOOK_OF_SEAL = 9790;
	private static final int TRANSFORM_BOOK = 9648;
	
	// Misc
	private static final int MIN_LEVEL = 50;
	private static final int ECTOPLASM_COUNT = 35;
	private static final int CRYSTAL_COUNT = 5;
	private static final int[] CHANCES =
	{
		0,
		40,
		90,
		290
	};
	
	public Q00136_MoreThanMeetsTheEye()
	{
		super(136, "More Than Meets The Eye");
		addStartNpc(HARDIN);
		addTalkId(HARDIN, ERRICKIN, CLAYTON);
		addKillId(GHOST1, GHOST2, GHOST3, GLASS_JAGUAR, MIRROR);
		registerQuestItems(ECTOPLASM, STABILIZED_ECTOPLASM, ORDER, GLASS_JAGUAR_CRYSTAL, BOOK_OF_SEAL);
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
			case "30832-05.html":
			case "30832-06.html":
			case "30832-12.html":
			case "30832-13.html":
			case "30832-18.html":
			{
				htmltext = event;
				break;
			}
			case "30832-03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "30832-07.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "30832-11.html":
			{
				if (qs.isCond(5))
				{
					qs.set("talked", "2");
					htmltext = event;
				}
				break;
			}
			case "30832-14.html":
			{
				if (qs.isCond(5))
				{
					qs.unset("talked");
					giveItems(player, ORDER, 1);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "30832-17.html":
			{
				if (qs.isCond(9))
				{
					qs.set("talked", "2");
					htmltext = event;
				}
				break;
			}
			case "30832-19.html":
			{
				if (qs.isCond(9))
				{
					giveItems(player, TRANSFORM_BOOK, 1);
					giveAdena(player, 67550, true);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "30701-03.html":
			{
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "30464-03.html":
			{
				if (qs.isCond(6))
				{
					takeItems(player, ORDER, -1);
					qs.setCond(7, true);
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
			case HARDIN:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= MIN_LEVEL) ? "30832-01.htm" : "30832-02.htm";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "30832-04.html";
								break;
							}
							case 2:
							case 3:
							case 4:
							{
								htmltext = "30832-08.html";
								break;
							}
							case 5:
							{
								final int talked = qs.getInt("talked");
								if (talked == 1)
								{
									htmltext = "30832-10.html";
								}
								else if (talked == 2)
								{
									htmltext = "30832-12.html";
								}
								else if (hasQuestItems(player, STABILIZED_ECTOPLASM))
								{
									takeItems(player, STABILIZED_ECTOPLASM, -1);
									qs.set("talked", "1");
									htmltext = "30832-09.html";
								}
								else
								{
									htmltext = "30832-08.html";
								}
								break;
							}
							case 6:
							case 7:
							case 8:
							{
								htmltext = "30832-15.html";
								break;
							}
							case 9:
							{
								final int talked = qs.getInt("talked");
								if (talked == 1)
								{
									qs.set("talked", "2");
									htmltext = "30832-17.html";
								}
								else if (talked == 2)
								{
									htmltext = "30832-18.html";
								}
								else
								{
									takeItems(player, BOOK_OF_SEAL, -1);
									qs.set("talked", "1");
									htmltext = "30832-16.html";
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
			case ERRICKIN:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "30701-01.html";
							break;
						}
						case 2:
						{
							htmltext = "30701-02.html";
							break;
						}
						case 3:
						{
							htmltext = "30701-04.html";
							break;
						}
						case 4:
						{
							if (getQuestItemsCount(player, ECTOPLASM) < ECTOPLASM_COUNT)
							{
								giveItems(player, STABILIZED_ECTOPLASM, 1);
								qs.setCond(5, true);
								htmltext = "30701-06.html";
							}
							else
							{
								takeItems(player, ECTOPLASM, -1);
								htmltext = "30701-05.html";
							}
							break;
						}
						default:
						{
							htmltext = "30701-07.html";
							break;
						}
					}
				}
				break;
			}
			case CLAYTON:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						case 4:
						case 5:
						{
							htmltext = "30464-01.html";
							break;
						}
						case 6:
						{
							htmltext = "30464-02.html";
							break;
						}
						case 7:
						{
							htmltext = "30464-04.html";
							break;
						}
						case 8:
						{
							giveItems(player, BOOK_OF_SEAL, 1);
							takeItems(player, GLASS_JAGUAR_CRYSTAL, -1);
							qs.setCond(9, true);
							htmltext = "30464-05.html";
							break;
						}
						default:
						{
							htmltext = "30464-06.html";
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
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if (qs == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		if ((npcId != GLASS_JAGUAR) && qs.isCond(3))
		{
			final long ectoplasmCount = getQuestItemsCount(killer, ECTOPLASM);
			final int count = ((npcId == MIRROR) && ((ectoplasmCount + 2) < ECTOPLASM_COUNT)) ? 2 : 1;
			if ((getRandom(1000) < CHANCES[npcId - GHOST1]) && ((ectoplasmCount + count) < ECTOPLASM_COUNT))
			{
				giveItems(killer, ECTOPLASM, 1);
			}
			
			giveItem(qs, ECTOPLASM, count, ECTOPLASM_COUNT, 4);
		}
		else if ((npcId == GLASS_JAGUAR) && qs.isCond(7))
		{
			giveItem(qs, GLASS_JAGUAR_CRYSTAL, 1, CRYSTAL_COUNT, 8);
		}
	}
	
	private void giveItem(QuestState qs, int itemId, int count, int maxCount, int cond)
	{
		final Player player = qs.getPlayer();
		giveItems(player, itemId, count);
		if (getQuestItemsCount(player, itemId) >= maxCount)
		{
			qs.setCond(cond, true);
		}
		else
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
