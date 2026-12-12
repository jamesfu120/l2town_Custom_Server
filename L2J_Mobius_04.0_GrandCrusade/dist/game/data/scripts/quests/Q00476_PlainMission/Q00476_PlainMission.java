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
package quests.Q00476_PlainMission;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Plain Mission (476)
 * @author St3eT, Trevor The Third
 */
public class Q00476_PlainMission extends Quest
{
	// NPCs
	private static final int ADVENTURER = 32327;
	private static final int ANDREI = 31292;
	private static final int ANTELOPE = 21278;
	private static final int ANTELOPE_II = 21279;
	private static final int ANTELOPE_III = 21280;
	private static final int BANDERSNATCH = 21282;
	private static final int BANDERSNATCH_II = 21283;
	private static final int BANDERSNATCH_III = 21284;
	private static final int BUFFALO = 21286;
	private static final int BUFFALO_II = 21287;
	private static final int BUFFALO_III = 21288;
	private static final int GRENDEL = 21290;
	private static final int GRENDEL_II = 21291;
	private static final int GRENDEL_III = 21292;
	
	// Misc
	private static final int MIN_LEVEL = 65;
	private static final int MAX_LEVEL = 69;
	
	// Rewards
	private static final int EXP_REWARD = 4685175;
	private static final int SP_REWARD = 1124;
	private static final int ADENA_REWARD = 142200;
	
	public Q00476_PlainMission()
	{
		super(476);
		addStartNpc(ADVENTURER);
		addTalkId(ADVENTURER, ANDREI);
		addKillId(ANTELOPE, ANTELOPE_II, ANTELOPE_III, BANDERSNATCH, BANDERSNATCH_II, BANDERSNATCH_III, BUFFALO, BUFFALO_II, BUFFALO_III, GRENDEL, GRENDEL_II, GRENDEL_III);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "32327-07.htm");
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
			case "32327-02.htm":
			case "32327-03.htm":
			{
				htmltext = event;
				break;
			}
			case "32327-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoStateEx(ANTELOPE, 0);
				qs.setMemoStateEx(BANDERSNATCH, 0);
				qs.setMemoStateEx(BUFFALO, 0);
				qs.setMemoStateEx(GRENDEL, 0);
				htmltext = event;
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
				if (npc.getId() == ADVENTURER)
				{
					htmltext = "32327-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == ADVENTURER)
				{
					if (qs.isCond(1))
					{
						htmltext = "32327-05.html";
					}
					else if (qs.isCond(2))
					{
						htmltext = "32327-06.html";
					}
				}
				else if (npc.getId() == ANDREI)
				{
					if (qs.isCond(1))
					{
						htmltext = "31292-03.html";
					}
					else if (qs.isCond(2))
					{
						qs.exitQuest(QuestFinishType.DAILY, true);
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						htmltext = "31292-01.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if ((npc.getId() == ADVENTURER) && qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					htmltext = "32327-01.htm";
				}
				else if ((npc.getId() == ANDREI) && qs.isCompleted() && !qs.isNowAvailable())
				{
					htmltext = "31292-02.html";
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
		if ((qs != null) && qs.isCond(1))
		{
			switch (npc.getId())
			{
				case ANTELOPE:
				case ANTELOPE_II:
				case ANTELOPE_III:
				{
					final int killedAntelope = qs.getMemoStateEx(ANTELOPE);
					if (killedAntelope < 12)
					{
						qs.setMemoStateEx(ANTELOPE, killedAntelope + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case BANDERSNATCH:
				case BANDERSNATCH_II:
				case BANDERSNATCH_III:
				{
					final int killedBandersnatch = qs.getMemoStateEx(BANDERSNATCH);
					if (killedBandersnatch < 12)
					{
						qs.setMemoStateEx(BANDERSNATCH, killedBandersnatch + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case BUFFALO:
				case BUFFALO_II:
				case BUFFALO_III:
				{
					final int killedBuffalo = qs.getMemoStateEx(BUFFALO);
					if (killedBuffalo < 12)
					{
						qs.setMemoStateEx(BUFFALO, killedBuffalo + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case GRENDEL:
				case GRENDEL_II:
				case GRENDEL_III:
				{
					final int killedGrendel = qs.getMemoStateEx(GRENDEL);
					if (killedGrendel < 12)
					{
						qs.setMemoStateEx(GRENDEL, killedGrendel + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedAntelopes = qs.getMemoStateEx(ANTELOPE);
			final int killedBandersnatches = qs.getMemoStateEx(BANDERSNATCH);
			final int killedBuffalos = qs.getMemoStateEx(BUFFALO);
			final int killedGrendels = qs.getMemoStateEx(GRENDEL);
			
			if ((killedAntelopes == 45) && (killedBandersnatches == 45) && (killedBuffalos == 45) && (killedGrendels == 45))
			{
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(4);
			npcLogList.add(new NpcLogListHolder(ANTELOPE, false, qs.getMemoStateEx(ANTELOPE)));
			npcLogList.add(new NpcLogListHolder(BANDERSNATCH, false, qs.getMemoStateEx(BANDERSNATCH)));
			npcLogList.add(new NpcLogListHolder(BUFFALO, false, qs.getMemoStateEx(BUFFALO)));
			npcLogList.add(new NpcLogListHolder(GRENDEL, false, qs.getMemoStateEx(GRENDEL)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
