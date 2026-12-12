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
package quests.Q00351_BlackSwan;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q00345_MethodToRaiseTheDead.Q00345_MethodToRaiseTheDead;

/**
 * Black Swan (351)
 * @author Adry_85, Mobius
 */
public class Q00351_BlackSwan extends Quest
{
	// NPCs
	private static final int ROMAN = 30897;
	private static final int GOSTA = 30916;
	private static final int IASON_HEINE = 30969;
	
	// Items
	private static final int ORDER_OF_GOSTA = 4296;
	private static final int LIZARD_FANG = 4297;
	private static final int BARREL_OF_LEAGUE = 4298;
	private static final int BILL_OF_IASON_HEINE = 4407;
	
	// Misc
	private static final int MIN_LEVEL = 32;
	
	// Monsters
	private static final int TASABA_LIZARDMAN1 = 20784;
	private static final int TASABA_LIZARDMAN_SHAMAN1 = 20785;
	private static final int TASABA_LIZARDMAN2 = 21639;
	private static final int TASABA_LIZARDMAN_SHAMAN2 = 21640;
	private static final Map<Integer, Integer> MONSTER_DROP_CHANCES = new HashMap<>();
	static
	{
		MONSTER_DROP_CHANCES.put(TASABA_LIZARDMAN1, 4);
		MONSTER_DROP_CHANCES.put(TASABA_LIZARDMAN_SHAMAN1, 3);
		MONSTER_DROP_CHANCES.put(TASABA_LIZARDMAN2, 4);
		MONSTER_DROP_CHANCES.put(TASABA_LIZARDMAN_SHAMAN2, 3);
	}
	
	public Q00351_BlackSwan()
	{
		super(351, "Black Swan");
		addStartNpc(GOSTA, ROMAN);
		addTalkId(GOSTA, IASON_HEINE, ROMAN);
		addKillId(TASABA_LIZARDMAN1, TASABA_LIZARDMAN_SHAMAN1, TASABA_LIZARDMAN2, TASABA_LIZARDMAN_SHAMAN2);
		registerQuestItems(ORDER_OF_GOSTA, LIZARD_FANG, BARREL_OF_LEAGUE);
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
			case "captain_gosta_q0351_03.htm":
			case "iason_haine_q0351_06.html":
			{
				htmltext = event;
				break;
			}
			case "captain_gosta_q0351_04.htm":
			{
				giveItems(player, ORDER_OF_GOSTA, 1);
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "iason_haine_q0351_02.html":
			{
				final long lizardFangCount = getQuestItemsCount(player, LIZARD_FANG);
				if (lizardFangCount == 0)
				{
					htmltext = event;
				}
				else
				{
					final long adenaBonus = (lizardFangCount >= 10) ? 3880 : 0;
					giveAdena(player, adenaBonus + (20 * lizardFangCount), true);
					takeItems(player, LIZARD_FANG, -1);
					htmltext = "iason_haine_q0351_03.html";
				}
				break;
			}
			case "iason_haine_q0351_04.html":
			{
				final long barrelOfLeagueCount = getQuestItemsCount(player, BARREL_OF_LEAGUE);
				if (barrelOfLeagueCount == 0)
				{
					htmltext = event;
				}
				else
				{
					giveItems(player, BILL_OF_IASON_HEINE, barrelOfLeagueCount);
					giveAdena(player, 3880, true);
					takeItems(player, BARREL_OF_LEAGUE, -1);
					qs.setCond(2);
					htmltext = "iason_haine_q0351_05.html";
				}
				break;
			}
			case "iason_haine_q0351_07.html":
			{
				htmltext = (!hasQuestItems(player, BARREL_OF_LEAGUE, LIZARD_FANG)) ? event : "iason_haine_q0351_08.html";
				break;
			}
			case "iason_haine_q0351_09.html":
			{
				htmltext = event;
				qs.exitQuest(true, true);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final QuestState qs2 = player.getQuestState(Q00345_MethodToRaiseTheDead.class.getSimpleName());
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case GOSTA:
			{
				if (qs.isCreated())
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "captain_gosta_q0351_02.htm" : "captain_gosta_q0351_01.html";
				}
				else if (qs.isStarted())
				{
					htmltext = "captain_gosta_q0351_05.html";
				}
				break;
			}
			case IASON_HEINE:
			{
				if (qs.isStarted())
				{
					htmltext = "iason_haine_q0351_01.html";
				}
				break;
			}
			case ROMAN:
			{
				if (qs.isStarted() || ((qs2 != null) && qs2.isStarted()))
				{
					htmltext = (hasQuestItems(player, BILL_OF_IASON_HEINE)) ? "head_blacksmith_roman_q0351_01.html" : "head_blacksmith_roman_q0351_02.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail draws the killer alone and only while the order is carried.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || !hasQuestItems(killer, ORDER_OF_GOSTA) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		final int random = getRandom(20);
		if (random < 10)
		{
			giveItemRandomly(killer, npc, LIZARD_FANG, 1, 0, 1, true);
			if (getRandom(20) == 0)
			{
				giveItemRandomly(killer, npc, BARREL_OF_LEAGUE, 1, 0, 1, false);
			}
		}
		else if (random < 15)
		{
			giveItemRandomly(killer, npc, LIZARD_FANG, 2, 0, 1, true);
			if (getRandom(20) == 0)
			{
				giveItemRandomly(killer, npc, BARREL_OF_LEAGUE, 1, 0, 1, false);
			}
		}
		else if (getRandom(100) < MONSTER_DROP_CHANCES.get(npc.getId()))
		{
			giveItemRandomly(killer, npc, BARREL_OF_LEAGUE, 1, 0, 1, true);
		}
	}
}
