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
package quests.Q00152_ShardsOfGolem;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Shards of Golem (152)
 * @author xban1x, Mobius
 */
public class Q00152_ShardsOfGolem extends Quest
{
	// NPCs
	private static final int HARRYS = 30035;
	private static final int ALTRAN = 30283;
	
	// Monster
	private static final int STONE_GOLEM = 20016;
	
	// Items
	private static final int WOODEN_BREASTPLATE = 23;
	private static final int HARRYS_1ST_RECIEPT = 1008;
	private static final int HARRYS_2ND_RECIEPT = 1009;
	private static final int GOLEM_SHARD = 1010;
	private static final int TOOL_BOX = 1011;
	
	// Misc
	private static final int MIN_LEVEL = 10;
	
	public Q00152_ShardsOfGolem()
	{
		super(152, "Shards of Golem");
		addStartNpc(HARRYS);
		addTalkId(HARRYS, ALTRAN);
		addKillId(STONE_GOLEM);
		registerQuestItems(HARRYS_1ST_RECIEPT, HARRYS_2ND_RECIEPT, GOLEM_SHARD, TOOL_BOX);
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
		if (event.equals("harry_q0301_04.htm"))
		{
			qs.startQuest();
			if (!hasQuestItems(player, HARRYS_1ST_RECIEPT))
			{
				giveItems(player, HARRYS_1ST_RECIEPT, 1);
			}
			
			htmltext = event;
		}
		else if (event.equals("blacksmith_alltran_q0301_02.html") && qs.isCond(1) && hasQuestItems(player, HARRYS_1ST_RECIEPT))
		{
			takeItems(player, HARRYS_1ST_RECIEPT, -1);
			giveItems(player, HARRYS_2ND_RECIEPT, 1);
			qs.setCond(2, true);
			htmltext = event;
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (npc.getId() == ALTRAN)
		{
			switch (qs.getCond())
			{
				case 1:
				{
					if (hasQuestItems(player, HARRYS_1ST_RECIEPT))
					{
						htmltext = "blacksmith_alltran_q0301_01.html";
					}
					break;
				}
				case 2:
				{
					if (hasQuestItems(player, HARRYS_2ND_RECIEPT) && (getQuestItemsCount(player, GOLEM_SHARD) < 5))
					{
						htmltext = "blacksmith_alltran_q0301_03.html";
					}
					break;
				}
				case 3:
				{
					if (hasQuestItems(player, HARRYS_2ND_RECIEPT) && (getQuestItemsCount(player, GOLEM_SHARD) >= 5))
					{
						takeItems(player, GOLEM_SHARD, -1);
						giveItems(player, TOOL_BOX, 1);
						qs.setCond(4, true);
						htmltext = "blacksmith_alltran_q0301_04.html";
					}
					break;
				}
				case 4:
				{
					if (hasQuestItems(player, HARRYS_2ND_RECIEPT, TOOL_BOX))
					{
						htmltext = "blacksmith_alltran_q0301_05.html";
					}
					break;
				}
			}
			
			return htmltext;
		}
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = player.getLevel() >= MIN_LEVEL ? "harry_q0301_03.htm" : "harry_q0301_02.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						if (hasQuestItems(player, HARRYS_1ST_RECIEPT))
						{
							htmltext = "harry_q0301_05a.html";
						}
						break;
					}
					case 2:
					case 3:
					{
						if (hasQuestItems(player, HARRYS_2ND_RECIEPT))
						{
							htmltext = "harry_q0301_05.html";
						}
						break;
					}
					case 4:
					{
						if (hasQuestItems(player, HARRYS_2ND_RECIEPT, TOOL_BOX))
						{
							giveItems(player, WOODEN_BREASTPLATE, 1);
							addExpAndSp(player, 5000, 0);
							qs.exitQuest(false, true);
							htmltext = "harry_q0301_06.html";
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
		if ((qs != null) && qs.isCond(2) && (getRandom(100) < 30) && (getQuestItemsCount(killer, GOLEM_SHARD) < 5))
		{
			giveItems(killer, GOLEM_SHARD, 1);
			if (getQuestItemsCount(killer, GOLEM_SHARD) >= 5)
			{
				qs.setCond(3, true);
			}
			else
			{
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
	}
}
