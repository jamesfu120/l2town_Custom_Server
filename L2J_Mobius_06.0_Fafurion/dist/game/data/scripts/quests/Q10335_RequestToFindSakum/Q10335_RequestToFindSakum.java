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
package quests.Q10335_RequestToFindSakum;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Request To Find Sakum (10335)
 * @author St3eT, Trevor The Third
 */
public class Q10335_RequestToFindSakum extends Quest
{
	// NPCs
	private static final int BATHIS = 30332;
	private static final int KALLESIN = 33177;
	private static final int ZENATH = 33509;
	private static final int SKELETON_TRACKER = 20035;
	private static final int SKELETON_BOWMAN = 20051;
	private static final int RUIN_SPARTOI = 20054;
	private static final int RUIN_ZOMBIE = 20026;
	private static final int RUIN_ZOMBIE_LEADER = 20029;
	
	// Misc
	private static final int MIN_LEVEL = 23;
	private static final int MAX_LEVEL = 40;
	
	// Rewards
	private static final int EXP_REWARD = 420000;
	private static final int SP_REWARD = 84;
	private static final int ADENA_REWARD = 90000;
	
	public Q10335_RequestToFindSakum()
	{
		super(10335);
		addStartNpc(BATHIS);
		addTalkId(BATHIS, KALLESIN, ZENATH);
		addKillId(SKELETON_TRACKER, SKELETON_BOWMAN, RUIN_SPARTOI, RUIN_ZOMBIE, RUIN_ZOMBIE_LEADER);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "30332-07.html");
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
			case "30332-02.htm":
			case "33509-03.html":
			{
				htmltext = event;
				break;
			}
			case "30332-03.html":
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
			case "33177-02.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2);
					qs.setMemoStateEx(SKELETON_TRACKER, 0);
					qs.setMemoStateEx(SKELETON_BOWMAN, 0);
					qs.setMemoStateEx(RUIN_SPARTOI, 0);
					qs.setMemoStateEx(RUIN_ZOMBIE, 0);
					htmltext = event;
				}
				break;
			}
			case "33509-04.html":
			{
				if (qs.isCond(3))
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
				if (npc.getId() == BATHIS)
				{
					htmltext = "30332-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case BATHIS:
					{
						htmltext = qs.isCond(1) ? "30332-04.html" : "30332-05.html";
						break;
					}
					case KALLESIN:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "33177-01.html";
								break;
							}
							case 2:
							{
								htmltext = "33177-03.html";
								break;
							}
							case 3:
							{
								htmltext = "33177-04.html";
								break;
							}
						}
						break;
					}
					case ZENATH:
					{
						switch (qs.getCond())
						{
							case 1:
							case 2:
							{
								htmltext = "33509-01.html";
								break;
							}
							case 3:
							{
								htmltext = "33509-02.html";
								break;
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
					case BATHIS:
					{
						htmltext = "30332-06.html";
						break;
					}
					case KALLESIN:
					{
						htmltext = "33177-05.html";
						break;
					}
					case ZENATH:
					{
						htmltext = "33509-05.html";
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
			switch (npc.getId())
			{
				case SKELETON_TRACKER:
				{
					final int killedTracker = qs.getMemoStateEx(SKELETON_TRACKER);
					if (killedTracker < 10)
					{
						qs.setMemoStateEx(SKELETON_TRACKER, killedTracker + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case SKELETON_BOWMAN:
				{
					final int killedBowman = qs.getMemoStateEx(SKELETON_BOWMAN);
					if (killedBowman < 10)
					{
						qs.setMemoStateEx(SKELETON_BOWMAN, killedBowman + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case RUIN_SPARTOI:
				{
					final int killedRuinSpartoi = qs.getMemoStateEx(RUIN_SPARTOI);
					if (killedRuinSpartoi < 15)
					{
						qs.setMemoStateEx(RUIN_SPARTOI, killedRuinSpartoi + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case RUIN_ZOMBIE:
				case RUIN_ZOMBIE_LEADER:
				{
					final int killedZombie = qs.getMemoStateEx(RUIN_ZOMBIE);
					if (killedZombie < 15)
					{
						qs.setMemoStateEx(RUIN_ZOMBIE, killedZombie + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedTrackers = qs.getMemoStateEx(SKELETON_TRACKER);
			final int killedBowmans = qs.getMemoStateEx(SKELETON_BOWMAN);
			final int killedRuinSpartois = qs.getMemoStateEx(RUIN_SPARTOI);
			final int killedZombies = qs.getMemoStateEx(RUIN_ZOMBIE);
			
			if ((killedTrackers == 10) && (killedBowmans == 10) && (killedRuinSpartois == 15) && (killedZombies == 15))
			{
				qs.setCond(3, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(2))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(4);
			npcLogList.add(new NpcLogListHolder(SKELETON_TRACKER, false, qs.getMemoStateEx(SKELETON_TRACKER)));
			npcLogList.add(new NpcLogListHolder(SKELETON_BOWMAN, false, qs.getMemoStateEx(SKELETON_BOWMAN)));
			npcLogList.add(new NpcLogListHolder(RUIN_SPARTOI, false, qs.getMemoStateEx(RUIN_SPARTOI)));
			npcLogList.add(new NpcLogListHolder(RUIN_ZOMBIE, false, qs.getMemoStateEx(RUIN_ZOMBIE)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
