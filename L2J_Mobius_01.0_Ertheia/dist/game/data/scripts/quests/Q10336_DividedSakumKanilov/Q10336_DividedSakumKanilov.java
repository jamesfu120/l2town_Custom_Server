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
package quests.Q10336_DividedSakumKanilov;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10333_DisappearedSakum.Q10333_DisappearedSakum;

/**
 * Divided Sakum, Kanilov (10336)
 * @author St3eT, Trevor The Third
 */
public class Q10336_DividedSakumKanilov extends Quest
{
	// NPCs
	private static final int ZENATH = 33509;
	private static final int ADVENTURE_GUILDSMAN = 31795;
	private static final int KANILOV = 27451;
	
	// Items
	private static final int SAKUM_SKETCH = 17584;
	private static final int ENCHANT_WEAPON_D = 955;
	
	// Misc
	private static final int MIN_LEVEL = 27;
	private static final int MAX_LEVEL = 40;
	
	// Rewards
	private static final int EXP_REWARD = 500000;
	private static final int SP_REWARD = 120;
	private static final int ADENA_REWARD = 100000;
	private static final int ENCHANT_WEAPON_REWARD = 3;
	
	public Q10336_DividedSakumKanilov()
	{
		super(10336);
		addStartNpc(ZENATH);
		addTalkId(ZENATH, ADVENTURE_GUILDSMAN);
		addKillId(KANILOV);
		registerQuestItems(SAKUM_SKETCH);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33509-08.html");
		addCondCompletedQuest(Q10333_DisappearedSakum.class.getSimpleName(), "33509-08.html");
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
			case "33509-02.htm":
			case "31795-05.html":
			{
				htmltext = event;
				break;
			}
			case "33509-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoStateEx(KANILOV, 0);
				htmltext = event;
				break;
			}
			case "31795-06.html":
			{
				if (qs.isCond(3))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					giveItems(player, ENCHANT_WEAPON_D, ENCHANT_WEAPON_REWARD);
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
				htmltext = npc.getId() == ZENATH ? "33509-01.htm" : "31795-02.html";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = npc.getId() == ZENATH ? "33509-04.html" : "31795-01.html";
						break;
					}
					case 2:
					{
						if (npc.getId() == ZENATH)
						{
							qs.setCond(3);
							giveItems(player, SAKUM_SKETCH, 1);
							htmltext = "33509-05.html";
						}
						else
						{
							htmltext = "31795-03.html";
						}
						break;
					}
					case 3:
					{
						htmltext = npc.getId() == ZENATH ? "33509-06.html" : "31795-04.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = npc.getId() == ZENATH ? "33509-07.html" : "31795-07.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			qs.setMemoStateEx(KANILOV, 1);
			qs.setCond(2, true);
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(KANILOV, false, qs.getMemoStateEx(KANILOV)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
