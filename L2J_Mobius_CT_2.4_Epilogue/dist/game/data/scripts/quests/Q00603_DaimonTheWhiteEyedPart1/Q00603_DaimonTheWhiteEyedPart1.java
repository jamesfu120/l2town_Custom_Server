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
package quests.Q00603_DaimonTheWhiteEyedPart1;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Daimon the White-Eyed - Part 1 (603)
 * @author Mobius
 */
public class Q00603_DaimonTheWhiteEyedPart1 extends Quest
{
	// NPC
	private static final int EYE_OF_ARGOS = 31683;
	
	// Retail walks the tablets as a chain: each one is offered at this cond and advances to the next.
	private static final Map<Integer, Integer> TABLET_CONDS = new HashMap<>();
	static
	{
		TABLET_CONDS.put(31548, 1);
		TABLET_CONDS.put(31549, 2);
		TABLET_CONDS.put(31550, 3);
		TABLET_CONDS.put(31551, 4);
		TABLET_CONDS.put(31552, 5);
	}
	
	// Items
	private static final int SPIRIT_OF_DARKNESS = 7190;
	private static final int BROKEN_CRYSTAL = 7191;
	
	// Monsters
	private static final Map<Integer, Double> MONSTER_CHANCES = new HashMap<>();
	static
	{
		MONSTER_CHANCES.put(21297, 0.5); // Canyon Bandersnatch Slave
		MONSTER_CHANCES.put(21299, 0.519); // Buffalo Slave
		MONSTER_CHANCES.put(21304, 0.673); // Grendel Slave
	}
	
	// Reward
	private static final int UNFINISHED_CRYSTAL = 7192;
	
	// Misc
	private static final int MIN_LEVEL = 73;
	private static final int REQUIRED_SPIRITS = 200;
	
	public Q00603_DaimonTheWhiteEyedPart1()
	{
		super(603, "Daimon the White-Eyed - Part 1");
		addStartNpc(EYE_OF_ARGOS);
		addTalkId(EYE_OF_ARGOS);
		for (int tablet : TABLET_CONDS.keySet())
		{
			addTalkId(tablet);
		}
		
		addKillId(MONSTER_CHANCES.keySet());
		registerQuestItems(SPIRIT_OF_DARKNESS, BROKEN_CRYSTAL);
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
			case "31683-03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "31548-02.html":
			case "31549-02.html":
			case "31550-02.html":
			case "31551-02.html":
			case "31552-02.html":
			{
				final Integer tabletCond = TABLET_CONDS.get(npc.getId());
				if ((tabletCond != null) && qs.isCond(tabletCond))
				{
					giveItems(player, BROKEN_CRYSTAL, 1);
					qs.setCond(tabletCond + 1, true);
					htmltext = event;
				}
				break;
			}
			case "31683-06.html":
			{
				if (qs.isCond(6) && (getQuestItemsCount(player, BROKEN_CRYSTAL) >= 5))
				{
					takeItems(player, BROKEN_CRYSTAL, -1);
					qs.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "31683-10.html":
			{
				if (qs.isCond(8))
				{
					if (getQuestItemsCount(player, SPIRIT_OF_DARKNESS) >= REQUIRED_SPIRITS)
					{
						takeItems(player, SPIRIT_OF_DARKNESS, -1);
						giveItems(player, UNFINISHED_CRYSTAL, 1);
						qs.exitQuest(true, true);
						htmltext = event;
					}
					else
					{
						htmltext = "31683-11.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		final int npcId = npc.getId();
		String htmltext = getNoQuestMsg(talker);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npcId == EYE_OF_ARGOS)
				{
					htmltext = ((talker.getLevel() < MIN_LEVEL) ? "31683-02.html" : "31683-01.htm");
				}
				break;
			}
			case State.STARTED:
			{
				if (npcId == EYE_OF_ARGOS)
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						case 4:
						case 5:
						{
							htmltext = "31683-04.html";
							break;
						}
						case 6:
						{
							htmltext = "31683-05.html";
							break;
						}
						case 7:
						{
							htmltext = "31683-07.html";
							break;
						}
						case 8:
						{
							htmltext = "31683-08.html";
							break;
						}
					}
				}
				else
				{
					final Integer tabletCond = TABLET_CONDS.get(npcId);
					if (tabletCond != null)
					{
						if (qs.isCond(tabletCond))
						{
							htmltext = npcId + "-01.html";
						}
						else if (qs.getCond() > tabletCond)
						{
							htmltext = npcId + "-03.html";
						}
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(talker);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, 7, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		if (giveItemRandomly(qs.getPlayer(), npc, SPIRIT_OF_DARKNESS, 1, REQUIRED_SPIRITS, MONSTER_CHANCES.get(npc.getId()), true))
		{
			qs.setCond(8, true);
		}
	}
}
