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
package quests.Q00338_AlligatorHunter;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Alligator Hunter (338)
 * @author malyelfik, Mobius
 */
public class Q00338_AlligatorHunter extends Quest
{
	// NPC
	private static final int ENVERUN = 30892;
	
	// Monster
	private static final int ALLIGATOR = 20135;
	
	// Items
	private static final int ALLIGATOR_LEATHER = 4337;
	private static final int BLUE_BACK_ALLIGATOR_LEATHER = 4338;
	private static final int JEWEL_STUDDED_ALLIGATOR_LEATHER = 4339;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	private static final int SECOND_CHANCE = 19;
	
	public Q00338_AlligatorHunter()
	{
		super(338, "Alligator Hunter");
		addStartNpc(ENVERUN);
		addTalkId(ENVERUN);
		addKillId(ALLIGATOR);
		
		registerQuestItems(ALLIGATOR_LEATHER, BLUE_BACK_ALLIGATOR_LEATHER, JEWEL_STUDDED_ALLIGATOR_LEATHER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "trader_enverun_q0338_03.htm":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "trader_enverun_q0338_06.html":
			{
				final long common = getQuestItemsCount(player, ALLIGATOR_LEATHER);
				final long blueBack = getQuestItemsCount(player, BLUE_BACK_ALLIGATOR_LEATHER);
				final long jewelStudded = getQuestItemsCount(player, JEWEL_STUDDED_ALLIGATOR_LEATHER);
				if ((common + blueBack + jewelStudded) == 0)
				{
					return "trader_enverun_q0338_05.html";
				}
				
				// Retail weighs the rarer hides before testing the ten-hide bonus.
				long amount = (common * 60) + (blueBack * 900) + (jewelStudded * 5500);
				if ((common + (blueBack * 20) + (jewelStudded * 200)) >= 10)
				{
					amount += 3430;
				}
				
				giveAdena(player, amount, true);
				takeItems(player, -1, ALLIGATOR_LEATHER, BLUE_BACK_ALLIGATOR_LEATHER, JEWEL_STUDDED_ALLIGATOR_LEATHER);
				break;
			}
			case "trader_enverun_q0338_16.html":
			{
				qs.exitQuest(true, true);
				break;
			}
			case "trader_enverun_q0338_11.html":
			case "trader_enverun_q0338_12.html":
			case "trader_enverun_q0338_15.html":
			{
				break;
			}
			default:
			{
				htmltext = null;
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
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "trader_enverun_q0338_02.htm" : "trader_enverun_q0338_01.htm";
		}
		else if (qs.isStarted())
		{
			htmltext = "trader_enverun_q0338_04.html";
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, false))
		{
			return;
		}
		
		giveItems(player, ALLIGATOR_LEATHER, 1);
		if (getRandom(100) < SECOND_CHANCE)
		{
			giveItems(player, ALLIGATOR_LEATHER, 1);
		}
		
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
