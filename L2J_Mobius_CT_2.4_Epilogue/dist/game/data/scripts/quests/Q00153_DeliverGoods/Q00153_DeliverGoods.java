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
package quests.Q00153_DeliverGoods;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Deliver Goods (153)
 * @author Zoey76, Mobius
 */
public class Q00153_DeliverGoods extends Quest
{
	// NPCs
	private static final int JACKSON_ID = 30002;
	private static final int SILVIA_ID = 30003;
	private static final int ARNOLD_ID = 30041;
	private static final int RANT_ID = 30054;
	
	// Items
	private static final int DELIVERY_LIST_ID = 1012;
	private static final int HEAVY_WOOD_BOX_ID = 1013;
	private static final int CLOTH_BUNDLE_ID = 1014;
	private static final int CLAY_POT_ID = 1015;
	private static final int JACKSONS_RECEIPT_ID = 1016;
	private static final int SILVIAS_RECEIPT_ID = 1017;
	private static final int RANTS_RECEIPT_ID = 1018;
	
	// Rewards
	private static final int SOULSHOT_NO_GRADE_ID = 1835; // You get 3 Soulshots no grade.
	private static final int RING_OF_KNOWLEDGE_ID = 875;
	
	public Q00153_DeliverGoods()
	{
		super(153, "Deliver Goods");
		addStartNpc(ARNOLD_ID);
		addTalkId(JACKSON_ID, SILVIA_ID, ARNOLD_ID, RANT_ID);
		registerQuestItems(DELIVERY_LIST_ID, HEAVY_WOOD_BOX_ID, CLOTH_BUNDLE_ID, CLAY_POT_ID, JACKSONS_RECEIPT_ID, SILVIAS_RECEIPT_ID, RANTS_RECEIPT_ID);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || (npc.getId() != ARNOLD_ID) || !event.equalsIgnoreCase("arnold_q0302_04.html"))
		{
			return null;
		}
		
		qs.startQuest();
		if (!hasQuestItems(player, DELIVERY_LIST_ID))
		{
			giveItems(player, DELIVERY_LIST_ID, 1);
		}
		
		if (!hasQuestItems(player, HEAVY_WOOD_BOX_ID))
		{
			giveItems(player, HEAVY_WOOD_BOX_ID, 1);
		}
		
		if (!hasQuestItems(player, CLOTH_BUNDLE_ID))
		{
			giveItems(player, CLOTH_BUNDLE_ID, 1);
		}
		
		if (!hasQuestItems(player, CLAY_POT_ID))
		{
			giveItems(player, CLAY_POT_ID, 1);
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		String htmltext = getNoQuestMsg(player);
		if (npcId == ARNOLD_ID)
		{
			switch (qs.getState())
			{
				case State.CREATED:
				{
					htmltext = (player.getLevel() >= 2) ? "arnold_q0302_03.htm" : "arnold_q0302_02.htm";
					break;
				}
				case State.STARTED:
				{
					if (qs.isCond(1))
					{
						htmltext = "arnold_q0302_05.html";
					}
					else if (qs.isCond(2) && hasQuestItems(player, JACKSONS_RECEIPT_ID, SILVIAS_RECEIPT_ID, RANTS_RECEIPT_ID))
					{
						takeItems(player, DELIVERY_LIST_ID, -1);
						takeItems(player, JACKSONS_RECEIPT_ID, -1);
						takeItems(player, SILVIAS_RECEIPT_ID, -1);
						takeItems(player, RANTS_RECEIPT_ID, -1);
						giveItems(player, RING_OF_KNOWLEDGE_ID, 2);
						addExpAndSp(player, 600, 0);
						qs.exitQuest(false);
						htmltext = "arnold_q0302_06.html";
					}
					break;
				}
				case State.COMPLETED:
				{
					htmltext = getAlreadyCompletedMsg(player);
					break;
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npcId)
			{
				case JACKSON_ID:
				{
					if (hasQuestItems(player, HEAVY_WOOD_BOX_ID))
					{
						takeItems(player, HEAVY_WOOD_BOX_ID, -1);
						if (!hasQuestItems(player, JACKSONS_RECEIPT_ID))
						{
							giveItems(player, JACKSONS_RECEIPT_ID, 1);
						}
						
						htmltext = "jackson_q0302_01.html";
					}
					else if (hasQuestItems(player, JACKSONS_RECEIPT_ID))
					{
						htmltext = "jackson_q0302_02.html";
					}
					break;
				}
				case SILVIA_ID:
				{
					if (hasQuestItems(player, CLOTH_BUNDLE_ID))
					{
						takeItems(player, CLOTH_BUNDLE_ID, -1);
						if (!hasQuestItems(player, SILVIAS_RECEIPT_ID))
						{
							giveItems(player, SILVIAS_RECEIPT_ID, 1);
						}
						
						giveItems(player, SOULSHOT_NO_GRADE_ID, 3);
						htmltext = "silvia_q0302_01.html";
					}
					else if (hasQuestItems(player, SILVIAS_RECEIPT_ID))
					{
						htmltext = "silvia_q0302_02.html";
					}
					break;
				}
				case RANT_ID:
				{
					if (hasQuestItems(player, CLAY_POT_ID))
					{
						takeItems(player, CLAY_POT_ID, -1);
						if (!hasQuestItems(player, RANTS_RECEIPT_ID))
						{
							giveItems(player, RANTS_RECEIPT_ID, 1);
						}
						
						htmltext = "rant_q0302_01.html";
					}
					else if (hasQuestItems(player, RANTS_RECEIPT_ID))
					{
						htmltext = "rant_q0302_02.html";
					}
					break;
				}
			}
			
			if (qs.isCond(1) && hasQuestItems(player, JACKSONS_RECEIPT_ID, SILVIAS_RECEIPT_ID, RANTS_RECEIPT_ID))
			{
				qs.setCond(2, true);
			}
		}
		
		return htmltext;
	}
}
