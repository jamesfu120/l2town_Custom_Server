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
package quests.Q10337_SakumsImpact;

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
 * Sakum's Impact (10337)
 * @author St3eT, Trevor The Third
 */
public class Q10337_SakumsImpact extends Quest
{
	// NPCs
	private static final int ADVENTURE_GUILDSMAN = 31795;
	private static final int SILVAN = 33178;
	private static final int LEF = 33510;
	private static final int SKELETON_WARRIOR = 23022;
	private static final int RUIN_IMP = 20506;
	private static final int RUIN_IMP_ELDER = 20507;
	private static final int RUIN_BAT = 23023;
	private static final int SCAVENGER_BAT = 20411;
	
	// Misc
	private static final int MIN_LEVEL = 28;
	private static final int MAX_LEVEL = 40;
	
	// Rewards
	private static final int EXP_REWARD = 1000000;
	private static final int SP_REWARD = 156;
	private static final int ADENA_REWARD = 103000;
	
	public Q10337_SakumsImpact()
	{
		super(10337);
		addStartNpc(ADVENTURE_GUILDSMAN);
		addTalkId(ADVENTURE_GUILDSMAN, SILVAN, LEF);
		addKillId(SKELETON_WARRIOR, RUIN_IMP, RUIN_IMP_ELDER, SCAVENGER_BAT, RUIN_BAT);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "31795-06.html");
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
			case "33178-02.html":
			{
				htmltext = event;
				break;
			}
			case "31795-03.html":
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
			case "33178-03.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2);
					qs.setMemoStateEx(SKELETON_WARRIOR, 0);
					qs.setMemoStateEx(RUIN_IMP, 0);
					qs.setMemoStateEx(SCAVENGER_BAT, 0);
					htmltext = event;
				}
				break;
			}
			case "33510-04.html":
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
				if (npc.getId() == ADVENTURE_GUILDSMAN)
				{
					htmltext = "31795-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						switch (npc.getId())
						{
							case ADVENTURE_GUILDSMAN:
							{
								htmltext = "31795-04.html";
								break;
							}
							case SILVAN:
							{
								htmltext = "33178-01.html";
								break;
							}
							case LEF:
							{
								htmltext = "33510-01.html";
								break;
							}
						}
						break;
					}
					case 2:
					{
						switch (npc.getId())
						{
							case ADVENTURE_GUILDSMAN:
							{
								htmltext = "31795-04.html";
								break;
							}
							case SILVAN:
							{
								htmltext = "33178-04.html";
								break;
							}
							case LEF:
							{
								htmltext = "33510-02.html";
								break;
							}
						}
						break;
					}
					case 3:
					{
						switch (npc.getId())
						{
							case ADVENTURE_GUILDSMAN:
							{
								htmltext = "31795-04.html";
								break;
							}
							case SILVAN:
							{
								htmltext = "33178-05.html";
								break;
							}
							case LEF:
							{
								htmltext = "33510-03.html";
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
					case ADVENTURE_GUILDSMAN:
					{
						htmltext = "31795-05.html";
						break;
					}
					case SILVAN:
					{
						htmltext = "33178-06.html";
						break;
					}
					case LEF:
					{
						htmltext = "33510-05.html";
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
				case SKELETON_WARRIOR:
				{
					final int killedWarrior = qs.getMemoStateEx(SKELETON_WARRIOR);
					if (killedWarrior < 15)
					{
						qs.setMemoStateEx(SKELETON_WARRIOR, killedWarrior + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case RUIN_IMP:
				case RUIN_IMP_ELDER:
				{
					final int killedImp = qs.getMemoStateEx(RUIN_IMP);
					if (killedImp < 20)
					{
						qs.setMemoStateEx(RUIN_IMP, killedImp + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case RUIN_BAT:
				case SCAVENGER_BAT:
				{
					final int killedBat = qs.getMemoStateEx(SCAVENGER_BAT);
					if (killedBat < 25)
					{
						qs.setMemoStateEx(SCAVENGER_BAT, killedBat + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedWarriors = qs.getMemoStateEx(SKELETON_WARRIOR);
			final int killedImps = qs.getMemoStateEx(RUIN_IMP);
			final int killedBats = qs.getMemoStateEx(SCAVENGER_BAT);
			
			if ((killedWarriors == 15) && (killedImps == 20) && (killedBats == 25))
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
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(3);
			npcLogList.add(new NpcLogListHolder(SKELETON_WARRIOR, false, qs.getMemoStateEx(SKELETON_WARRIOR)));
			npcLogList.add(new NpcLogListHolder(RUIN_IMP, false, qs.getMemoStateEx(RUIN_IMP)));
			npcLogList.add(new NpcLogListHolder(27458, false, qs.getMemoStateEx(SCAVENGER_BAT))); // NOTE: Somehow quest log react on bad ID, maybe client bug
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
