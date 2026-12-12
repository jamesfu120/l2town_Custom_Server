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
package quests.Q00347_GoGetTheCalculator;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Go Get the Calculator (347)
 * @author Mobius
 */
public class Q00347_GoGetTheCalculator extends Quest
{
	// NPCs
	private static final int BRUNON = 30526;
	private static final int SILVERA = 30527;
	private static final int SPIRON = 30532;
	private static final int BALANKI = 30533;
	
	// Items
	private static final int STOLEN_CALCULATOR = 4285;
	private static final int GEMSTONE = 4286;
	
	// Monster
	private static final int GEMSTONE_BEAST = 20540;
	
	// Reward
	private static final int CALCULATOR = 4393;
	private static final int ADENA = 1500;
	
	// Misc
	private static final int MIN_LEVEL = 12;
	private static final int REQUIRED_GEMSTONES = 10;
	private static final int INFORMATION_PRICE = 100;
	
	// The memo state accumulates the steps taken, which is what lets the two guild elders be visited in either order.
	private static final int STARTED = 100;
	private static final int BALANKI_WEIGHT = 100;
	private static final int SPIRON_WEIGHT = 200;
	private static final int BOTH_ELDERS = 400;
	private static final int GEMSTONES_WANTED = 500;
	private static final int CALCULATOR_TAKEN = 600;
	private static final int CALCULATOR_DELIVERED = 700;
	
	public Q00347_GoGetTheCalculator()
	{
		super(347, "Go Get the Calculator");
		addStartNpc(BRUNON);
		addTalkId(BRUNON, SILVERA, SPIRON, BALANKI);
		addKillId(GEMSTONE_BEAST);
		registerQuestItems(STOLEN_CALCULATOR, GEMSTONE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		String htmltext = null;
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "30526-03.htm":
			case "30526-04.htm":
			case "30526-05.htm":
			case "30526-06.htm":
			case "30526-07.htm":
			case "30532-03.html":
			case "30532-04.html":
			{
				htmltext = event;
				break;
			}
			case "30526-08.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					qs.setMemoState(STARTED);
					htmltext = event;
				}
				break;
			}
			case "30526-10.html":
			{
				if (qs.getMemoState() >= CALCULATOR_DELIVERED)
				{
					rewardItems(player, CALCULATOR, 1);
					qs.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
			case "30526-11.html":
			{
				if (qs.getMemoState() >= CALCULATOR_DELIVERED)
				{
					giveAdena(player, ADENA, true);
					qs.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
			case "30532-02.html":
			{
				final int memoState = qs.getMemoState();
				if ((memoState != STARTED) && (memoState != (STARTED + BALANKI_WEIGHT)))
				{
					break;
				}
				
				qs.setMemoState(memoState + SPIRON_WEIGHT);
				qs.setCond((memoState == STARTED) ? 3 : 4, true);
				htmltext = event;
				break;
			}
			case "30533-02.html":
			{
				final int memoState = qs.getMemoState();
				if ((memoState != STARTED) && (memoState != (STARTED + SPIRON_WEIGHT)))
				{
					break;
				}
				
				if (player.getAdena() < INFORMATION_PRICE)
				{
					htmltext = "30533-03.html";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, INFORMATION_PRICE);
				qs.setMemoState(memoState + BALANKI_WEIGHT);
				qs.setCond((memoState == STARTED) ? 2 : 4, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		String htmltext = getNoQuestMsg(talker);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == BRUNON)
				{
					htmltext = (talker.getLevel() >= MIN_LEVEL) ? "30526-01.htm" : "30526-02.html";
				}
				break;
			}
			case State.STARTED:
			{
				final int memoState = qs.getMemoState();
				switch (npc.getId())
				{
					case BRUNON:
					{
						// Brunon takes the calculator on sight, then offers the two rewards.
						if (hasQuestItems(talker, STOLEN_CALCULATOR))
						{
							takeItems(talker, STOLEN_CALCULATOR, -1);
							qs.setMemoState(CALCULATOR_DELIVERED);
							htmltext = "30526-09.html";
						}
						else if (memoState >= CALCULATOR_DELIVERED)
						{
							htmltext = "30526-12.html";
						}
						else if (memoState >= BOTH_ELDERS)
						{
							htmltext = "30526-15.html";
						}
						else if (memoState > STARTED)
						{
							htmltext = "30526-14.html";
						}
						else
						{
							htmltext = "30526-13.html";
						}
						break;
					}
					case SPIRON:
					{
						htmltext = ((memoState == STARTED) || (memoState == (STARTED + BALANKI_WEIGHT))) ? "30532-01.html" : "30532-05.html";
						break;
					}
					case BALANKI:
					{
						htmltext = ((memoState == STARTED) || (memoState == (STARTED + SPIRON_WEIGHT))) ? "30533-01.html" : "30533-04.html";
						break;
					}
					case SILVERA:
					{
						if (memoState < BOTH_ELDERS)
						{
							htmltext = "30527-01.html";
						}
						else if (memoState == BOTH_ELDERS)
						{
							qs.setMemoState(GEMSTONES_WANTED);
							qs.setCond(5, true);
							htmltext = "30527-02.html";
						}
						else if (memoState == GEMSTONES_WANTED)
						{
							if (getQuestItemsCount(talker, GEMSTONE) >= REQUIRED_GEMSTONES)
							{
								takeItems(talker, GEMSTONE, -1);
								giveItems(talker, STOLEN_CALCULATOR, 1);
								qs.setMemoState(CALCULATOR_TAKEN);
								qs.setCond(6, true);
								htmltext = "30527-03.html";
							}
							else
							{
								htmltext = "30527-04.html";
							}
						}
						else
						{
							htmltext = "30527-05.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(talker);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail rolls for the killer alone and leaves the journal step where it is.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isMemoState(GEMSTONES_WANTED) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, false))
		{
			return;
		}
		
		long gemstones = getQuestItemsCount(killer, GEMSTONE);
		if ((gemstones < REQUIRED_GEMSTONES) && (getRandom(10) <= 4))
		{
			giveItems(killer, GEMSTONE, 1);
			playSound(killer, ((++gemstones) < REQUIRED_GEMSTONES) ? QuestSound.ITEMSOUND_QUEST_ITEMGET : QuestSound.ITEMSOUND_QUEST_MIDDLE);
		}
	}
}
