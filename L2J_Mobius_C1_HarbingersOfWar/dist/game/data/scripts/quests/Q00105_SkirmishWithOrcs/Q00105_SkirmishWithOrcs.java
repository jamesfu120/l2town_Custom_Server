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
package quests.Q00105_SkirmishWithOrcs;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Skirmish with the Orcs (105)
 * @author Mobius
 */
public class Q00105_SkirmishWithOrcs extends Quest
{
	// NPC
	private static final int KENDELL = 30218;
	
	// Monsters
	private static final int KABOO_CHIEF_UOPH = 27059;
	private static final int KABOO_CHIEF_KRACHA = 27060;
	private static final int KABOO_CHIEF_BATOH = 27061;
	private static final int KABOO_CHIEF_TANUKIA = 27062;
	private static final int KABOO_CHIEF_TUREL = 27064;
	private static final int KABOO_CHIEF_ROKO = 27065;
	private static final int KABOO_CHIEF_KAMUT = 27067;
	private static final int KABOO_CHIEF_MURTIKA = 27068;
	
	// Items
	private static final int KENDELL_ORDER_1 = 1836;
	private static final int KENDELL_ORDER_2 = 1837;
	private static final int KENDELL_ORDER_3 = 1838;
	private static final int KENDELL_ORDER_4 = 1839;
	private static final int KENDELL_ORDER_5 = 1840;
	private static final int KENDELL_ORDER_6 = 1841;
	private static final int KENDELL_ORDER_7 = 1842;
	private static final int KENDELL_ORDER_8 = 1843;
	private static final int KABOO_CHIEF_TORC_1 = 1844;
	private static final int KABOO_CHIEF_TORC_2 = 1845;
	
	// Rewards
	private static final int RED_SUNSET_STAFF = 754;
	private static final int RED_SUNSET_SWORD = 981;
	
	// Misc
	private static final int MIN_LEVEL = 10;
	
	public Q00105_SkirmishWithOrcs()
	{
		super(105, "Skirmish with the Orcs");
		registerQuestItems(KENDELL_ORDER_1, KENDELL_ORDER_2, KENDELL_ORDER_3, KENDELL_ORDER_4, KENDELL_ORDER_5, KENDELL_ORDER_6, KENDELL_ORDER_7, KENDELL_ORDER_8, KABOO_CHIEF_TORC_1, KABOO_CHIEF_TORC_2);
		addStartNpc(KENDELL);
		addTalkId(KENDELL);
		addKillId(KABOO_CHIEF_UOPH, KABOO_CHIEF_KRACHA, KABOO_CHIEF_BATOH, KABOO_CHIEF_TANUKIA, KABOO_CHIEF_TUREL, KABOO_CHIEF_ROKO, KABOO_CHIEF_KAMUT, KABOO_CHIEF_MURTIKA);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("30218-04.htm"))
		{
			return event;
		}
		
		if (!event.equals("30218-03.htm") || !qs.isCreated() || (player.getRace() != Race.ELF) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		giveItems(player, getRandom(KENDELL_ORDER_1, KENDELL_ORDER_4), 1);
		return event;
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
				if (player.getRace() != Race.ELF)
				{
					htmltext = "30218-00.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30218-01.htm";
				}
				else
				{
					htmltext = "30218-02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				// Retail reads the carried items rather than the journal step, in this exact order.
				if (hasQuestItems(player, KABOO_CHIEF_TORC_1))
				{
					htmltext = "30218-06.htm";
					takeItems(player, KABOO_CHIEF_TORC_1, -1);
					takeItems(player, KENDELL_ORDER_1, 1);
					takeItems(player, KENDELL_ORDER_2, 1);
					takeItems(player, KENDELL_ORDER_3, 1);
					takeItems(player, KENDELL_ORDER_4, 1);
					giveItems(player, getRandom(KENDELL_ORDER_5, KENDELL_ORDER_8), 1);
					qs.setCond(3, true);
				}
				else if (hasAtLeastOneQuestItem(player, KENDELL_ORDER_1, KENDELL_ORDER_2, KENDELL_ORDER_3, KENDELL_ORDER_4))
				{
					htmltext = "30218-05.htm";
				}
				else if (hasQuestItems(player, KABOO_CHIEF_TORC_2))
				{
					htmltext = "30218-08.htm";
					takeItems(player, KABOO_CHIEF_TORC_2, -1);
					takeItems(player, KENDELL_ORDER_5, 1);
					takeItems(player, KENDELL_ORDER_6, 1);
					takeItems(player, KENDELL_ORDER_7, 1);
					takeItems(player, KENDELL_ORDER_8, 1);
					giveItems(player, player.isMageClass() ? RED_SUNSET_STAFF : RED_SUNSET_SWORD, 1);
					qs.exitQuest(false, true);
				}
				else if (hasAtLeastOneQuestItem(player, KENDELL_ORDER_5, KENDELL_ORDER_6, KENDELL_ORDER_7, KENDELL_ORDER_8))
				{
					htmltext = "30218-07.htm";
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
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		switch (npc.getId())
		{
			case KABOO_CHIEF_UOPH:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_1, KABOO_CHIEF_TORC_1, 2);
				break;
			}
			case KABOO_CHIEF_KRACHA:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_2, KABOO_CHIEF_TORC_1, 2);
				break;
			}
			case KABOO_CHIEF_BATOH:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_3, KABOO_CHIEF_TORC_1, 2);
				break;
			}
			case KABOO_CHIEF_TANUKIA:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_4, KABOO_CHIEF_TORC_1, 2);
				break;
			}
			case KABOO_CHIEF_TUREL:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_5, KABOO_CHIEF_TORC_2, 4);
				break;
			}
			case KABOO_CHIEF_ROKO:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_6, KABOO_CHIEF_TORC_2, 4);
				break;
			}
			case KABOO_CHIEF_KAMUT:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_7, KABOO_CHIEF_TORC_2, 4);
				break;
			}
			case KABOO_CHIEF_MURTIKA:
			{
				rewardTorc(qs, killer, KENDELL_ORDER_8, KABOO_CHIEF_TORC_2, 4);
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * Hands out the torc of a slain Kaboo chief when the killer carries the matching order.
	 * @param qs the quest state of the killer
	 * @param player the killer
	 * @param orderId the order naming this chief
	 * @param torcId the torc this chief carries
	 * @param cond the journal step reached once the torc is taken
	 */
	private void rewardTorc(QuestState qs, Player player, int orderId, int torcId, int cond)
	{
		if (!hasQuestItems(player, orderId) || hasQuestItems(player, torcId))
		{
			return;
		}
		
		giveItems(player, torcId, 1);
		qs.setCond(cond, true);
	}
}
