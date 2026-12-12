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
package quests.Q00379_FantasyWine;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Fantasy Wine (379)
 * @author Adry_85, Mobius
 */
public class Q00379_FantasyWine extends Quest
{
	// NPC
	private static final int HARLAN = 30074;
	
	// Items
	private static final ItemHolder LEAF_OF_EUCALYPTUS = new ItemHolder(5893, 80);
	private static final ItemHolder STONE_OF_CHILL = new ItemHolder(5894, 100);
	private static final int OLD_WINE_15_YEAR = 5956;
	private static final int OLD_WINE_30_YEAR = 5957;
	private static final int OLD_WINE_60_YEAR = 5958;
	
	// Monsters
	private static final int ENKU_ORC_CHAMPION = 20291;
	private static final int ENKU_ORC_SHAMAN = 20292;
	
	// Misc
	private static final int MIN_LEVEL = 20;
	
	public Q00379_FantasyWine()
	{
		super(379, "Fantasy Wine");
		addStartNpc(HARLAN);
		addTalkId(HARLAN);
		addKillId(ENKU_ORC_CHAMPION, ENKU_ORC_SHAMAN);
		registerQuestItems(LEAF_OF_EUCALYPTUS.getId(), STONE_OF_CHILL.getId());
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
			case "hitsran_q0379_03.htm":
			case "hitsran_q0379_04.htm":
			case "hitsran_q0379_05.html":
			{
				htmltext = event;
				break;
			}
			case "hitsran_q0379_06.htm":
			{
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "hitsran_q0379_11.html":
			{
				if (hasAllItems(player, true, LEAF_OF_EUCALYPTUS, STONE_OF_CHILL))
				{
					final int random = getRandom(10);
					final int item;
					if (random < 3)
					{
						item = OLD_WINE_15_YEAR;
						htmltext = event;
					}
					else if (random < 9)
					{
						item = OLD_WINE_30_YEAR;
						htmltext = "hitsran_q0379_12.html";
					}
					else
					{
						item = OLD_WINE_60_YEAR;
						htmltext = "hitsran_q0379_13.html";
					}
					
					giveItems(player, item, 1);
					takeAllItems(player, LEAF_OF_EUCALYPTUS, STONE_OF_CHILL);
					qs.exitQuest(true, true);
				}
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
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "hitsran_q0379_02.htm" : "hitsran_q0379_01.html";
		}
		else if (qs.isStarted())
		{
			final boolean hasLeafOfEucalyptus = hasItem(player, LEAF_OF_EUCALYPTUS);
			final boolean hasStoneOfChill = hasItem(player, STONE_OF_CHILL);
			if (!hasLeafOfEucalyptus && !hasStoneOfChill)
			{
				htmltext = "hitsran_q0379_07.html";
			}
			else if (hasLeafOfEucalyptus && !hasStoneOfChill)
			{
				htmltext = "hitsran_q0379_08.html";
			}
			else if (!hasLeafOfEucalyptus)
			{
				htmltext = "hitsran_q0379_09.html";
			}
			else
			{
				htmltext = "hitsran_q0379_10.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		final ItemHolder dropItem = ((npc.getId() == ENKU_ORC_CHAMPION) ? LEAF_OF_EUCALYPTUS : STONE_OF_CHILL);
		final ItemHolder otherItem = ((dropItem == LEAF_OF_EUCALYPTUS) ? STONE_OF_CHILL : LEAF_OF_EUCALYPTUS);
		giveItemRandomly(killer, npc, dropItem.getId(), 1, dropItem.getCount(), 1, true);
		
		if ((getQuestItemsCount(killer, dropItem.getId()) >= dropItem.getCount()) && hasItem(killer, otherItem))
		{
			qs.setCond(2, true);
		}
	}
}
