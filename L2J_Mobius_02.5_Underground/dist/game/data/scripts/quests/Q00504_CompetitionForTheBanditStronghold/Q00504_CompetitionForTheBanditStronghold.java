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
package quests.Q00504_CompetitionForTheBanditStronghold;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Competition for the Bandit Stronghold (504)
 * @author Altur
 */
public class Q00504_CompetitionForTheBanditStronghold extends Quest
{
	// NPC
	private static final int HERALD = 35437;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		20570, // Tarlk Bugbear
		20571, // Tarlk Bugbear Warrior
		20572, // Tarlk Bugbear High Warrior
		20573, // Tarlk Basilisk
		20574, // Elder Tarlk Basilisk
	};
	
	// Items
	private static final int TARLK_AMULET = 4332;
	private static final int TROPHY_OF_ALLIANCE = 5009;
	
	// Misc
	private static final int REQUIRED_AMULETS = 30;
	private static final int MIN_CLAN_LEVEL = 5;
	
	public Q00504_CompetitionForTheBanditStronghold()
	{
		super(504);
		addStartNpc(HERALD);
		addTalkId(HERALD);
		addKillId(MONSTERS);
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
					htmltext = "azit_messenger_q0504_02.htm";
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
			final Clan clan = player.getClan();
			if ((clan == null) || (clan.getLevel() < MIN_CLAN_LEVEL))
			{
				htmltext = "azit_messenger_q0504_04.htm";
			}
			else if (!player.isClanLeader())
			{
				htmltext = "azit_messenger_q0504_05.htm";
			}
			else if (clan.getHideoutId() > 0)
			{
				htmltext = "azit_messenger_q0504_10.htm";
			}
			else if (getQuestItemsCount(player, TROPHY_OF_ALLIANCE) > 0)
			{
				htmltext = "azit_messenger_q0504_07a.htm";
			}
			else if (getQuestItemsCount(player, TARLK_AMULET) > 0)
			{
				takeItems(player, TARLK_AMULET, -1);
				htmltext = "azit_messenger_q0504_06.htm";
			}
			else
			{
				htmltext = "azit_messenger_q0504_01.htm";
			}
		}
		else if (qs.isStarted())
		{
			if (getQuestItemsCount(player, TARLK_AMULET) < REQUIRED_AMULETS)
			{
				htmltext = "azit_messenger_q0504_07.htm";
			}
			else
			{
				takeItems(player, TARLK_AMULET, REQUIRED_AMULETS);
				rewardItems(player, TROPHY_OF_ALLIANCE, 1);
				qs.exitQuest(QuestFinishType.REPEATABLE, true);
				htmltext = "azit_messenger_q0504_08.htm";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Clan quest items only drop for the character's own killing blow, not a pet's or servitor's.
		if (isSummon)
		{
			return;
		}
		
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1) || !killer.isClanLeader())
		{
			return;
		}
		
		if (getQuestItemsCount(killer, TARLK_AMULET) < REQUIRED_AMULETS)
		{
			giveItems(killer, TARLK_AMULET, 1);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	private boolean canApply(Player player)
	{
		final Clan clan = player.getClan();
		return (clan != null) && (clan.getLevel() >= MIN_CLAN_LEVEL) && player.isClanLeader() && (clan.getHideoutId() <= 0);
	}
}
