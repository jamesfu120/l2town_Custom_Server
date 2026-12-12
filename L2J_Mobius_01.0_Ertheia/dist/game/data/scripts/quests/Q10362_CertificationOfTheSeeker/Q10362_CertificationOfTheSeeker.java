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
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import quests.Q10361_RolesOfTheSeeker.Q10361_RolesOfTheSeeker;

/**
 * Certification of The Seeker (10362)
 * @author Gladicek, Trevor The Third
 */
public class Q10362_CertificationOfTheSeeker extends Quest
{
	// NPCs
	private static final int CHESHA = 33449;
	private static final int NAGEL = 33450;
	private static final int STALKER = 22992;
	private static final int CRAWLER = 22991;
	
	// Items
	private static final int GLOVES = 49;
	private static final int HEALING_POTION = 1060;
	
	// Misc
	private static final int MIN_LEVEL = 10;
	private static final int MAX_LEVEL = 20;
	
	// Rewards
	private static final int EXP_REWARD = 50000;
	private static final int SP_REWARD = 12;
	private static final int ADENA_REWARD = 43000;
	private static final int GLOVES_REWARD = 1;
	private static final int HEALING_POTION_REWARD = 50;
	
	public Q10362_CertificationOfTheSeeker()
	{
		super(10362);
		addStartNpc(CHESHA);
		addTalkId(CHESHA, NAGEL);
		addKillId(STALKER, CRAWLER);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33449-07.html");
		addCondCompletedQuest(Q10361_RolesOfTheSeeker.class.getSimpleName(), "33449-07.html");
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
			case "33449-02.htm":
			case "33450-02.html":
			{
				htmltext = event;
				break;
			}
			case "33449-03.html":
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
			case "33450-03.html":
			{
				if (qs.isCond(3))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					giveItems(player, HEALING_POTION, HEALING_POTION_REWARD);
					giveItems(player, GLOVES, GLOVES_REWARD);
					qs.exitQuest(false, true);
					htmltext = event;
					break;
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
				if (npc.getId() == CHESHA)
				{
					htmltext = "33449-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == CHESHA)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "33449-04.html";
							break;
						}
						case 2:
						{
							showOnScreenMsg(player, NpcStringId.USE_THE_YE_SAGIRA_TELEPORT_DEVICE_TO_GO_TO_EXPLORATION_AREA_2, ExShowScreenMessage.TOP_CENTER, 4500);
							qs.setCond(3, true);
							htmltext = "33449-05.html";
							break;
						}
						case 3:
						{
							htmltext = "33449-06.html";
							break;
						}
					}
				}
				else if (npc.getId() == NAGEL)
				{
					if (qs.isCond(3))
					{
						htmltext = "33450-01.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = npc.getId() == CHESHA ? "33449-08.html" : "33450-04.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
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
					if (killedCrawler < 5)
					{
						qs.setMemoStateEx(CRAWLER, killedCrawler + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedStalkers = qs.getMemoStateEx(STALKER);
			final int killedCrawlers = qs.getMemoStateEx(CRAWLER);
			
			if ((killedStalkers == 10) && (killedCrawlers == 5))
			{
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(2);
			npcLogList.add(new NpcLogListHolder(STALKER, false, qs.getMemoStateEx(STALKER)));
			npcLogList.add(new NpcLogListHolder(CRAWLER, false, qs.getMemoStateEx(CRAWLER)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
