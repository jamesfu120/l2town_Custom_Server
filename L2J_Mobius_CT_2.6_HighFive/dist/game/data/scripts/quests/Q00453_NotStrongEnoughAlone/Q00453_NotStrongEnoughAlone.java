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
package quests.Q00453_NotStrongEnoughAlone;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.ExQuestNpcLogList;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q10282_ToTheSeedOfAnnihilation.Q10282_ToTheSeedOfAnnihilation;

/**
 * Not Strong Enough Alone (453)
 * @author malyelfik, Mobius
 */
public class Q00453_NotStrongEnoughAlone extends Quest
{
	// NPC
	private static final int KLEMIS = 32734;
	private static final int[] MONSTER1 =
	{
		22746,
		22747,
		22748,
		22749,
		22750,
		22751,
		22752,
		22753
	};
	private static final int[] MONSTER2 =
	{
		22754,
		22755,
		22756,
		22757,
		22758,
		22759
	};
	private static final int[] MONSTER3 =
	{
		22760,
		22761,
		22762,
		22763,
		22764,
		22765
	};
	
	// Reward
	private static final int[][] REWARD =
	{
		// @formatter:off
		{ 15815, 15816, 15817, 15818, 15819, 15820, 15821, 15822, 15823, 15824, 15825 },
		{ 15634, 15635, 15636, 15637, 15638, 15639, 15640, 15641, 15642, 15643, 15644 }
		// @formatter:on
	};
	
	public Q00453_NotStrongEnoughAlone()
	{
		super(453);
		addStartNpc(KLEMIS);
		addTalkId(KLEMIS);
		addKillId(MONSTER1);
		addKillId(MONSTER2);
		addKillId(MONSTER3);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String htmltext = event;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		if (event.equalsIgnoreCase("clemis_q0453_06.htm"))
		{
			qs.startQuest();
		}
		else if (event.equalsIgnoreCase("clemis_q0453_07.html"))
		{
			qs.setCond(2, true);
		}
		else if (event.equalsIgnoreCase("clemis_q0453_08.html"))
		{
			qs.setCond(3, true);
		}
		else if (event.equalsIgnoreCase("clemis_q0453_09.html"))
		{
			qs.setCond(4, true);
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final QuestState prev = player.getQuestState(Q10282_ToTheSeedOfAnnihilation.class.getSimpleName());
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if ((player.getLevel() >= 84) && (prev != null) && prev.isCompleted())
				{
					htmltext = "clemis_q0453_01.htm";
				}
				else
				{
					htmltext = "clemis_q0453_03.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "clemis_q0453_10.html";
						break;
					}
					case 2:
					{
						htmltext = "clemis_q0453_11.html";
						break;
					}
					case 3:
					{
						htmltext = "clemis_q0453_12.html";
						break;
					}
					case 4:
					{
						htmltext = "clemis_q0453_13.html";
						break;
					}
					case 5:
					{
						// Retail ladder out of 100: steps of 9 below 36 and from 38 to 91; 36, 37 and 92-99 give the last reward.
						final int roll = getRandom(100);
						int index = REWARD[0].length - 1;
						if (roll < 36)
						{
							index = roll / 9;
						}
						else if ((roll >= 38) && (roll < 92))
						{
							index = ((roll - 38) / 9) + 4;
						}
						
						giveItems(player, getRandomEntry(REWARD)[index], 1);
						qs.exitQuest(QuestFinishType.DAILY, true);
						htmltext = "clemis_q0453_14.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = "clemis_q0453_02.htm";
				}
				else
				{
					qs.setState(State.CREATED);
					if ((player.getLevel() >= 84) && (prev != null) && (prev.getState() == State.COMPLETED))
					{
						htmltext = "clemis_q0453_01.htm";
					}
					else
					{
						htmltext = "clemis_q0453_03.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Party party = player.getParty();
		if (party != null)
		{
			for (Player member : party.getMembers())
			{
				increaseKill(member, npc);
			}
		}
		else
		{
			increaseKill(player, npc);
		}
	}
	
	private void increaseKill(Player player, Npc npc)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		int npcId = npc.getId();
		if (LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, false))
		{
			final ExQuestNpcLogList log = new ExQuestNpcLogList(getId());
			if (ArrayUtil.contains(MONSTER1, npcId) && qs.isCond(2))
			{
				if (npcId == MONSTER1[4])
				{
					npcId = MONSTER1[0];
				}
				else if (npcId == MONSTER1[5])
				{
					npcId = MONSTER1[1];
				}
				else if (npcId == MONSTER1[6])
				{
					npcId = MONSTER1[2];
				}
				else if (npcId == MONSTER1[7])
				{
					npcId = MONSTER1[3];
				}
				
				final int i = qs.getInt(String.valueOf(npcId));
				if (i < 15)
				{
					qs.set(Integer.toString(npcId), Integer.toString(i + 1));
					playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				
				checkProgress(qs, 15, MONSTER1[0], MONSTER1[1], MONSTER1[2], MONSTER1[3]);
				log.addNpc(MONSTER1[0], qs.getInt(String.valueOf(MONSTER1[0])));
				log.addNpc(MONSTER1[1], qs.getInt(String.valueOf(MONSTER1[1])));
				log.addNpc(MONSTER1[2], qs.getInt(String.valueOf(MONSTER1[2])));
				log.addNpc(MONSTER1[3], qs.getInt(String.valueOf(MONSTER1[3])));
			}
			else if (ArrayUtil.contains(MONSTER2, npcId) && qs.isCond(3))
			{
				if (npcId == MONSTER2[3])
				{
					npcId = MONSTER2[0];
				}
				else if (npcId == MONSTER2[4])
				{
					npcId = MONSTER2[1];
				}
				else if (npcId == MONSTER2[5])
				{
					npcId = MONSTER2[2];
				}
				
				final int i = qs.getInt(String.valueOf(npcId));
				if (i < 20)
				{
					qs.set(Integer.toString(npcId), Integer.toString(i + 1));
					playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				
				checkProgress(qs, 20, MONSTER2[0], MONSTER2[1], MONSTER2[2]);
				log.addNpc(MONSTER2[0], qs.getInt(String.valueOf(MONSTER2[0])));
				log.addNpc(MONSTER2[1], qs.getInt(String.valueOf(MONSTER2[1])));
				log.addNpc(MONSTER2[2], qs.getInt(String.valueOf(MONSTER2[2])));
			}
			else if (ArrayUtil.contains(MONSTER3, npcId) && qs.isCond(4))
			{
				if (npcId == MONSTER3[3])
				{
					npcId = MONSTER3[0];
				}
				else if (npcId == MONSTER3[4])
				{
					npcId = MONSTER3[1];
				}
				else if (npcId == MONSTER3[5])
				{
					npcId = MONSTER3[2];
				}
				
				final int i = qs.getInt(String.valueOf(npcId));
				if (i < 20)
				{
					qs.set(Integer.toString(npcId), Integer.toString(i + 1));
					playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				
				checkProgress(qs, 20, MONSTER3[0], MONSTER3[1], MONSTER3[2]);
				log.addNpc(MONSTER3[0], qs.getInt(String.valueOf(MONSTER3[0])));
				log.addNpc(MONSTER3[1], qs.getInt(String.valueOf(MONSTER3[1])));
				log.addNpc(MONSTER3[2], qs.getInt(String.valueOf(MONSTER3[2])));
			}
			
			player.sendPacket(log);
		}
	}
	
	private void checkProgress(QuestState qs, int count, int... mobs)
	{
		for (int mob : mobs)
		{
			if (qs.getInt(String.valueOf(mob)) < count)
			{
				return;
			}
		}
		
		qs.setCond(5, true);
	}
}
