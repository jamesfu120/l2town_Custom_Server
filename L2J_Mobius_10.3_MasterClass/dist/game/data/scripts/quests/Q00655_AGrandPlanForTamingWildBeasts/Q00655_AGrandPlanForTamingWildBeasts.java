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
package quests.Q00655_AGrandPlanForTamingWildBeasts;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * A Grand Plan for Taming Wild Beasts (655)
 * @author Altur
 */
public class Q00655_AGrandPlanForTamingWildBeasts extends Quest
{
	// NPC
	private static final int HERALD = 35627;
	
	// Items
	private static final int CRYSTAL_OF_PURITY = 8084;
	private static final int TRAINER_LICENSE = 8293;
	
	// Misc
	private static final int REQUIRED_CRYSTALS = 10;
	private static final int MIN_CLAN_LEVEL = 5;
	
	public Q00655_AGrandPlanForTamingWildBeasts()
	{
		super(655);
		addStartNpc(HERALD);
		addTalkId(HERALD);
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
			case "quest_accept":
			{
				if (qs.isCreated() && canApply(player))
				{
					qs.startQuest();
					htmltext = "farm_messenger_q0655_06.htm";
				}
				break;
			}
			case "farm_messenger_q0655_06a.htm":
			{
				htmltext = event;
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
			final Clan clan = player.getClan();
			if ((clan == null) || (clan.getLevel() < MIN_CLAN_LEVEL))
			{
				htmltext = "farm_messenger_q0655_03.htm";
			}
			else if (!player.isClanLeader())
			{
				htmltext = "farm_messenger_q0655_05.htm";
			}
			else if (clan.getHideoutId() > 0)
			{
				htmltext = "farm_messenger_q0655_04.htm";
			}
			else if (getQuestItemsCount(player, TRAINER_LICENSE) > 0)
			{
				htmltext = "farm_messenger_q0655_09.htm";
			}
			else if (getQuestItemsCount(player, CRYSTAL_OF_PURITY) > 0)
			{
				takeItems(player, CRYSTAL_OF_PURITY, -1);
				htmltext = "farm_messenger_q0655_07.htm";
			}
			else
			{
				htmltext = "farm_messenger_q0655_01.htm";
			}
		}
		else if (qs.isStarted())
		{
			if (getQuestItemsCount(player, CRYSTAL_OF_PURITY) < REQUIRED_CRYSTALS)
			{
				htmltext = "farm_messenger_q0655_08.htm";
			}
			else
			{
				takeItems(player, CRYSTAL_OF_PURITY, REQUIRED_CRYSTALS);
				giveItems(player, TRAINER_LICENSE, 1);
				qs.exitQuest(QuestFinishType.REPEATABLE, true);
				htmltext = "farm_messenger_q0655_10.htm";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Grants a Crystal of Purity to a clan member who has just tamed a beast, while the quest is still collecting them.
	 * @param player the player who tamed the beast
	 */
	public static void checkCrystalOfPurity(Player player)
	{
		final QuestState qs = player.getQuestState(Q00655_AGrandPlanForTamingWildBeasts.class.getSimpleName());
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final long count = getQuestItemsCount(player, CRYSTAL_OF_PURITY);
		if (count < REQUIRED_CRYSTALS)
		{
			giveItems(player, CRYSTAL_OF_PURITY, 1);
			if ((count + 1) >= REQUIRED_CRYSTALS)
			{
				qs.setCond(2, true);
			}
		}
	}
	
	private boolean canApply(Player player)
	{
		final Clan clan = player.getClan();
		return (clan != null) && (clan.getLevel() >= MIN_CLAN_LEVEL) && player.isClanLeader() && (clan.getHideoutId() <= 0);
	}
}
