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
package quests.Q00168_DeliverSupplies;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Deliver Supplies (168)
 * @author xban1x, Mobius
 */
public class Q00168_DeliverSupplies extends Quest
{
	// NPCs
	private static final int JENNA = 30349;
	private static final int ROSELYN = 30355;
	private static final int KRISTIN = 30357;
	private static final int HARANT = 30360;
	
	// Items
	private static final int JENNAS_LETTER = 1153;
	private static final int SENTRY_BLADE1 = 1154;
	private static final int SENTRY_BLADE2 = 1155;
	private static final int SENTRY_BLADE3 = 1156;
	private static final int OLD_BRONZE_SWORD = 1157;
	
	// Misc
	private static final int MIN_LEVEL = 3;
	
	public Q00168_DeliverSupplies()
	{
		super(168, "Deliver Supplies");
		addStartNpc(JENNA);
		addTalkId(JENNA, ROSELYN, KRISTIN, HARANT);
		registerQuestItems(JENNAS_LETTER, SENTRY_BLADE1, SENTRY_BLADE2, SENTRY_BLADE3, OLD_BRONZE_SWORD);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equals("sentry_jenine_q0325_03.htm"))
		{
			return null;
		}
		
		qs.startQuest();
		giveItems(player, JENNAS_LETTER, 1);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		String htmltext = getNoQuestMsg(player);
		switch (npcId)
		{
			case JENNA:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getRace() == Race.DARK_ELF) ? (player.getLevel() >= MIN_LEVEL) ? "sentry_jenine_q0325_02.htm" : "sentry_jenine_q0325_01.htm" : "sentry_jenine_q0325_00.htm";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								if (hasQuestItems(player, JENNAS_LETTER))
								{
									htmltext = "sentry_jenine_q0325_04.html";
								}
								break;
							}
							case 2:
							{
								if (hasQuestItems(player, SENTRY_BLADE1, SENTRY_BLADE2, SENTRY_BLADE3))
								{
									takeItems(player, SENTRY_BLADE1, -1);
									qs.setCond(3, true);
									htmltext = "sentry_jenine_q0325_05.html";
								}
								break;
							}
							case 3:
							{
								if (hasAtLeastOneQuestItem(player, SENTRY_BLADE2, SENTRY_BLADE3))
								{
									htmltext = "sentry_jenine_q0325_07.html";
								}
								break;
							}
							case 4:
							{
								if (getQuestItemsCount(player, OLD_BRONZE_SWORD) >= 2)
								{
									giveAdena(player, 820, true);
									qs.exitQuest(false, true);
									htmltext = "sentry_jenine_q0325_06.html";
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
				break;
			}
			case HARANT:
			{
				if (qs.isCond(1) && hasQuestItems(player, JENNAS_LETTER))
				{
					takeItems(player, JENNAS_LETTER, -1);
					giveItems(player, SENTRY_BLADE1, 1);
					giveItems(player, SENTRY_BLADE2, 1);
					giveItems(player, SENTRY_BLADE3, 1);
					qs.setCond(2, true);
					htmltext = "master_harant_q0325_01.html";
				}
				else if (qs.isCond(2))
				{
					htmltext = "master_harant_q0325_02.html";
				}
				break;
			}
			case ROSELYN:
			case KRISTIN:
			{
				final int bladeId = (npcId == ROSELYN) ? SENTRY_BLADE2 : SENTRY_BLADE3;
				if (qs.isCond(3) && hasQuestItems(player, bladeId))
				{
					takeItems(player, bladeId, -1);
					giveItems(player, OLD_BRONZE_SWORD, 1);
					if (getQuestItemsCount(player, OLD_BRONZE_SWORD) >= 2)
					{
						qs.setCond(4, true);
					}
					
					htmltext = npcId + "-01.html";
				}
				else if (!hasQuestItems(player, bladeId) && hasQuestItems(player, OLD_BRONZE_SWORD))
				{
					htmltext = npcId + "-02.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
}
