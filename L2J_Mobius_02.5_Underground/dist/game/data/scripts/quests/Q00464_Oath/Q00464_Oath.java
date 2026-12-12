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
package quests.Q00464_Oath;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Oath (464)
 * @author malyelfik, Mobius
 */
public class Q00464_Oath extends Quest
{
	// NPCs @formatter:off
	private static final int[][] NPC =
	{
		// NPC id, EXP, SP, Adena
		{32596,	0, 0, 0},
		{30657,	15449, 17696, 42910},
		{30839, 189377, 21692, 52599},
		{30899,	249180, 28542, 69210},
		{31350, 249180, 28542, 69210},
		{30539,	19408, 47062, 169442},
		{30297,	24146, 58551, 210806},
		{31960,	15449, 17696, 42910},
		{31588,	15449, 17696, 42910}
	};
	// @formatter:on
	
	// Each destination shows its own pair of pages, keyed by npc id.
	private static final Map<Integer, String> PAGES = new HashMap<>();
	static
	{
		PAGES.put(32596, "director_sophia_q0464_");
		PAGES.put(30657, "cardinal_seresin_q0464_");
		PAGES.put(30839, "trader_holly_q0464_");
		PAGES.put(30899, "gatekeeper_flauen_q0464_");
		PAGES.put(31350, "falsepriest_dominic_q0464_");
		PAGES.put(30539, "chichirin_q0464_");
		PAGES.put(30297, "master_tobias_q0464_");
		PAGES.put(31960, "blacksmith_buryun_q0464_");
		PAGES.put(31588, "saint_agnes_q0464_");
	}
	
	// Items
	private static final int STRONGBOX = 15537;
	private static final int BOOK = 15538;
	private static final int BOOK2 = 15539;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	// Monsters
	private static final Map<Integer, Integer> MOBS = new HashMap<>();
	static
	{
		MOBS.put(22799, 9);
		MOBS.put(22794, 6);
		MOBS.put(22800, 10);
		MOBS.put(22796, 9);
		MOBS.put(22798, 9);
		MOBS.put(22795, 8);
		MOBS.put(22797, 7);
		MOBS.put(22789, 5);
		MOBS.put(22791, 4);
		MOBS.put(22790, 5);
		MOBS.put(22792, 4);
		MOBS.put(22793, 5);
	}
	
	public Q00464_Oath()
	{
		super(464);
		for (int[] npc : NPC)
		{
			addTalkId(npc[0]);
		}
		
		addKillId(MOBS.keySet());
		addItemTalkId(STRONGBOX);
		registerQuestItems(BOOK, BOOK2);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "director_sophia_q0464_04.html":
			{
				if (!hasQuestItems(player, BOOK))
				{
					return getNoQuestMsg(player);
				}
				
				final int cond = getRandom(2, 9);
				qs.set("npc", String.valueOf(NPC[cond - 1][0]));
				qs.setCond(cond, true);
				takeItems(player, BOOK, 1);
				giveItems(player, BOOK2, 1);
				switch (cond)
				{
					case 2:
					{
						htmltext = "director_sophia_q0464_04.html";
						break;
					}
					case 3:
					{
						htmltext = "director_sophia_q0464_04a.html";
						break;
					}
					case 4:
					{
						htmltext = "director_sophia_q0464_04b.html";
						break;
					}
					case 5:
					{
						htmltext = "director_sophia_q0464_04c.html";
						break;
					}
					case 6:
					{
						htmltext = "director_sophia_q0464_04d.html";
						break;
					}
					case 7:
					{
						htmltext = "director_sophia_q0464_04e.html";
						break;
					}
					case 8:
					{
						htmltext = "director_sophia_q0464_04f.html";
						break;
					}
					case 9:
					{
						htmltext = "director_sophia_q0464_04g.html";
						break;
					}
				}
				break;
			}
			case "end_quest":
			{
				if (!hasQuestItems(player, BOOK2))
				{
					return getNoQuestMsg(player);
				}
				
				final int i = qs.getCond() - 1;
				addExpAndSp(player, NPC[i][1], NPC[i][2]);
				giveAdena(player, NPC[i][3], true);
				qs.exitQuest(QuestFinishType.DAILY, true);
				htmltext = PAGES.get(npc.getId()) + "02.html";
				break;
			}
			case "director_sophia_q0464_02.html":
			case "director_sophia_q0464_03.html":
			{
				break;
			}
			default:
			{
				htmltext = null;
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
		if (qs.isStarted())
		{
			final int npcId = npc.getId();
			if (npcId == NPC[0][0])
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "director_sophia_q0464_01.html";
						break;
					}
					case 2:
					{
						htmltext = "director_sophia_q0464_05.html";
						break;
					}
					case 3:
					{
						htmltext = "director_sophia_q0464_05a.html";
						break;
					}
					case 4:
					{
						htmltext = "director_sophia_q0464_05b.html";
						break;
					}
					case 5:
					{
						htmltext = "director_sophia_q0464_05c.html";
						break;
					}
					case 6:
					{
						htmltext = "director_sophia_q0464_05d.html";
						break;
					}
					case 7:
					{
						htmltext = "director_sophia_q0464_05e.html";
						break;
					}
					case 8:
					{
						htmltext = "director_sophia_q0464_05f.html";
						break;
					}
					case 9:
					{
						htmltext = "director_sophia_q0464_05g.html";
						break;
					}
				}
			}
			else if ((qs.getCond() > 1) && (qs.getInt("npc") == npcId))
			{
				htmltext = PAGES.get(npcId) + "01.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		boolean startQuest = false;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				startQuest = true;
				break;
			}
			case State.STARTED:
			{
				htmltext = "strongbox_of_promise_q0464_06.html";
				break;
			}
			case State.COMPLETED:
			{
				if (qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					startQuest = true;
				}
				else
				{
					htmltext = "strongbox_of_promise_q0464_07.html";
				}
				break;
			}
		}
		
		if (startQuest)
		{
			if (player.getLevel() >= MIN_LEVEL)
			{
				qs.startQuest();
				takeItems(player, STRONGBOX, 1);
				giveItems(player, BOOK, 1);
				htmltext = "strongbox_of_promise_q0464_05.htm";
			}
			else
			{
				htmltext = "strongbox_of_promise_q0464_04.htm";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(1000) < MOBS.get(npc.getId()))
		{
			npc.dropItem(killer, STRONGBOX, 1);
		}
	}
}
