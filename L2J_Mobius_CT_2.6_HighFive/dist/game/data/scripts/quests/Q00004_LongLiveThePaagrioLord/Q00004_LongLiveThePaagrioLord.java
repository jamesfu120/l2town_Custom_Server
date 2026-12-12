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
package quests.Q00004_LongLiveThePaagrioLord;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * Long Live the Pa'agrio Lord (4)
 * @author Mobius
 */
public class Q00004_LongLiveThePaagrioLord extends Quest
{
	// NPCs
	private static final int KUNAI = 30559;
	private static final int USKA = 30560;
	private static final int GROOKIN = 30562;
	private static final int VARKEES = 30566;
	private static final int NAKUSIN = 30578;
	private static final int HESTUI = 30585;
	private static final int URUTU = 30587;
	
	// Items
	private static final int CLUB = 4;
	private static final int HONEY_KHANDAR = 1541;
	private static final int BEAR_FUR_CLOAK = 1542;
	private static final int BLOODY_AXE = 1543;
	private static final int ANCESTOR_SKULL = 1544;
	private static final int SPIDER_DUST = 1545;
	private static final int DEEP_SEA_ORB = 1546;
	
	// Misc
	private static final int MIN_LEVEL = 2;
	private static final int MIN_GIFTS = 5;
	private static final int GUIDE_MISSION = 41;
	
	public Q00004_LongLiveThePaagrioLord()
	{
		super(4);
		addStartNpc(NAKUSIN);
		addTalkId(NAKUSIN, VARKEES, URUTU, HESTUI, KUNAI, USKA, GROOKIN);
		registerQuestItems(HONEY_KHANDAR, BEAR_FUR_CLOAK, BLOODY_AXE, ANCESTOR_SKULL, SPIDER_DUST, DEEP_SEA_ORB);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("30578-05.html"))
		{
			return event;
		}
		
		if (!event.equals("30578-03.htm"))
		{
			return null;
		}
		
		if (!qs.isCreated() || (player.getRace() != Race.ORC) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case NAKUSIN:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getRace() != Race.ORC) ? "30578-00.htm" : (player.getLevel() >= MIN_LEVEL) ? "30578-02.htm" : "30578-01.htm";
						break;
					}
					case State.STARTED:
					{
						if (!hasQuestItems(player, getRegisteredItemIds()))
						{
							htmltext = "30578-04.html";
							break;
						}
						
						giveItems(player, CLUB, 1);
						addExpAndSp(player, 4254, 335);
						giveAdena(player, 1850, true);
						qs.exitQuest(false, true);
						
						// Newbie Guide.
						final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
						if (newbieGuide != null)
						{
							final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
							if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
							{
								setNRMemo(newbieGuideQs, GUIDE_MISSION);
								setNRMemoState(newbieGuideQs, GUIDE_MISSION, 1);
								showOnScreenMsg(player, NpcStringId.DELIVERY_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
							}
							else if ((getNRMemoState(newbieGuideQs, GUIDE_MISSION) % 10) != 1)
							{
								setNRMemo(newbieGuideQs, GUIDE_MISSION);
								setNRMemoState(newbieGuideQs, GUIDE_MISSION, getNRMemoState(newbieGuideQs, GUIDE_MISSION) + 1);
								showOnScreenMsg(player, NpcStringId.DELIVERY_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
							}
						}
						
						htmltext = "30578-06.html";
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
			case VARKEES:
			{
				htmltext = giveItem(player, qs, npc.getId(), HONEY_KHANDAR);
				break;
			}
			case URUTU:
			{
				htmltext = giveItem(player, qs, npc.getId(), DEEP_SEA_ORB);
				break;
			}
			case HESTUI:
			{
				htmltext = giveItem(player, qs, npc.getId(), BEAR_FUR_CLOAK);
				break;
			}
			case KUNAI:
			{
				htmltext = giveItem(player, qs, npc.getId(), SPIDER_DUST);
				break;
			}
			case USKA:
			{
				htmltext = giveItem(player, qs, npc.getId(), ANCESTOR_SKULL);
				break;
			}
			case GROOKIN:
			{
				htmltext = giveItem(player, qs, npc.getId(), BLOODY_AXE);
				break;
			}
		}
		
		return htmltext;
	}
	
	private String giveItem(Player player, QuestState qs, int npcId, int itemId)
	{
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		else if (hasQuestItems(player, itemId))
		{
			return npcId + "-02.html";
		}
		
		giveItems(player, itemId, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		if (getQuestItemsCount(player, getRegisteredItemIds()) >= MIN_GIFTS)
		{
			qs.setCond(2, true);
		}
		
		return npcId + "-01.html";
	}
}
