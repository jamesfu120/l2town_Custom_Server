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
package quests.Q10362_CertificationOfTheSeeker;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10330_ToTheRuinsOfYeSagira.Q10330_ToTheRuinsOfYeSagira;

/**
 * Certification of The Seeker (10362)
 * @URL https://l2wiki.com/Certification_of_the_Seeker
 * @author Gladicek, Gigi, Mobius
 */
public class Q10362_CertificationOfTheSeeker extends Quest
{
	// NPCs
	private static final int LAKCIS = 32977;
	private static final int CHESHA = 33449;
	private static final int NAGEL = 33450;
	private static final int STALKER = 22992;
	private static final int CRAWLER = 22991;
	
	// Items
	private static final int GLOVES = 49;
	
	// Misc
	private static final int MIN_LEVEL = 9;
	private static final int MAX_LEVEL = 20;
	
	public Q10362_CertificationOfTheSeeker()
	{
		super(10362);
		addStartNpc(LAKCIS);
		addTalkId(LAKCIS, CHESHA, NAGEL);
		addKillId(STALKER, CRAWLER);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33449-05.html");
		addCondCompletedQuest(Q10330_ToTheRuinsOfYeSagira.class.getSimpleName(), "33449-05.html");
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
			case "32977-02.htm":
			case "32977-03.htm":
			case "33449-02.html":
			{
				htmltext = event;
				break;
			}
			case "32977-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoStateEx(STALKER, 0);
				qs.setMemoStateEx(CRAWLER, 0);
				htmltext = event;
				break;
			}
			case "33449-03.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "33450-02.html":
			{
				if (qs.isCond(3))
				{
					giveItems(player, GLOVES, 1);
					addExpAndSp(player, 40000, 12);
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == LAKCIS)
				{
					htmltext = "32977-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case LAKCIS:
					{
						if (qs.isCond(1))
						{
							htmltext = "32977-05.html";
						}
						break;
					}
					case CHESHA:
					{
						if (qs.isCond(1))
						{
							htmltext = "33449-01.html";
						}
						else if (qs.isCond(2))
						{
							htmltext = "33449-04.html";
						}
						break;
					}
					case NAGEL:
					{
						if (qs.isCond(3))
						{
							htmltext = "33450-01.html";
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
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(2))
		{
			switch (npc.getId())
			{
				case STALKER:
				{
					final int killedStalker = qs.getMemoStateEx(STALKER);
					if (killedStalker < 10)
					{
						qs.setMemoStateEx(STALKER, killedStalker + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case CRAWLER:
				{
					final int killedCrawler = qs.getMemoStateEx(CRAWLER);
					if (killedCrawler < 10)
					{
						qs.setMemoStateEx(CRAWLER, killedCrawler + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedStalkers = qs.getMemoStateEx(STALKER);
			final int killedCrawlers = qs.getMemoStateEx(CRAWLER);
			
			if ((killedStalkers == 10) && (killedCrawlers == 10))
			{
				qs.setCond(0);
				qs.setCond(3, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(2))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(2);
			npcLogList.add(new NpcLogListHolder(STALKER, false, qs.getMemoStateEx(STALKER)));
			npcLogList.add(new NpcLogListHolder(CRAWLER, false, qs.getMemoStateEx(CRAWLER)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
