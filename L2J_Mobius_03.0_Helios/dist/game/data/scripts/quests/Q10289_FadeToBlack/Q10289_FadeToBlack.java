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
package quests.Q10289_FadeToBlack;

import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10288_SecretMission.Q10288_SecretMission;

/**
 * Fade to Black (10289)
 * @author Mobius
 */
public class Q10289_FadeToBlack extends Quest
{
	// NPC
	private static final int GREYMORE = 32757;
	
	// Items
	private static final int MARK_OF_SPLENDOR = 15527;
	private static final int MARK_OF_DARKNESS = 15528;
	
	// Monster
	private static final int ANAYS = 25701;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int FIRST_CHOICE = 11;
	private static final int DARKNESS_EXP = 55983;
	private static final int DARKNESS_SP = 136500;
	
	// The recipes Greymore offers, in the order his page lists them, each with the adena that rides along.
	private static final int[][] RECIPES =
	{
		// @formatter:off
		{ 15775, 420920 }, // Sealed Moirai Helmet
		{ 15776, 420920 }, // Sealed Moirai Leather Helmet
		{ 15777, 420920 }, // Sealed Moirai Circlet
		{ 15778, 0 }, // Sealed Moirai Breastplate
		{ 15779, 168360 }, // Sealed Moirai Leather Breastplate
		{ 15780, 168360 }, // Sealed Moirai Tunic
		{ 15781, 252540 }, // Sealed Moirai Gaiters
		{ 15782, 357780 }, // Sealed Moirai Leather Leggings
		{ 15783, 357780 }, // Sealed Moirai Hose
		{ 15784, 505100 }, // Sealed Moirai Gauntlet
		{ 15785, 505100 }, // Sealed Moirai Leather Glove
		{ 15786, 505100 }, // Sealed Moirai Glove
		{ 15787, 505100 }, // Sealed Moirai Boots
		{ 15788, 505100 }, // Sealed Moirai Leather Boots
		{ 15789, 505100 }, // Sealed Moirai Shoes
		{ 15790, 496680 }, // Sealed Moirai Sickle
		{ 15791, 496680 }, // Sealed Moirai Shield
		{ 15812, 563860 }, // Sealed Moirai Ring
		{ 15813, 509040 }, // Sealed Moirai Earring
		{ 15814, 454240 } // Sealed Moirai Necklace
		// @formatter:on
	};
	
	public Q10289_FadeToBlack()
	{
		super(10289);
		addStartNpc(GREYMORE);
		addTalkId(GREYMORE);
		addKillId(ANAYS);
		registerQuestItems(MARK_OF_SPLENDOR, MARK_OF_DARKNESS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "32757-02.htm":
			{
				return (qs.isCreated() && canStart(player)) ? event : null;
			}
			case "32757-03.htm":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32757-06.html":
			{
				// A mark of splendor buys the recipe list whatever else the hunt turned up.
				if (qs.isCond(3) && hasQuestItems(player, MARK_OF_SPLENDOR))
				{
					return "32757-08.html";
				}
				
				if (qs.isCond(2) && hasQuestItems(player, MARK_OF_DARKNESS))
				{
					return "32757-07.html";
				}
				
				return qs.isStarted() ? event : null;
			}
		}
		
		if (!qs.isCond(3) || !hasQuestItems(player, MARK_OF_SPLENDOR) || !StringUtil.isNumeric(event))
		{
			return null;
		}
		
		final int choice = Integer.parseInt(event) - FIRST_CHOICE;
		if ((choice < 0) || (choice >= RECIPES.length))
		{
			return null;
		}
		
		final int[] recipe = RECIPES[choice];
		rewardItems(player, recipe[0], 1);
		if (recipe[1] > 0)
		{
			giveAdena(player, recipe[1], true);
		}
		
		// Every mark of darkness the hunt left over is paid out in experience.
		final long marksOfDarkness = getQuestItemsCount(player, MARK_OF_DARKNESS);
		if (marksOfDarkness > 0)
		{
			addExpAndSp(player, DARKNESS_EXP * marksOfDarkness, DARKNESS_SP * (int) marksOfDarkness);
		}
		
		qs.exitQuest(false, true);
		return "32757-09.html";
	}
	
	@Override
	public void onKill(Npc anays, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, -1, 3, anays);
		if (qs == null)
		{
			return;
		}
		
		final Party party = qs.getPlayer().getParty();
		if (party == null)
		{
			// Hunting alone means the mark of splendor is his alone.
			rewardPlayer(qs, true);
			return;
		}
		
		// Only one member of the party draws the mark of splendor, the rest take darkness.
		final int lucky = getRandom(party.getMemberCount());
		int index = 0;
		for (Player member : party.getMembers())
		{
			rewardPlayer(getQuestState(member, false), index == lucky);
			index++;
		}
	}
	
	@Override
	public boolean checkPartyMember(QuestState qs, Npc npc)
	{
		return qs.getCond() < 3;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = canStart(player) ? "32757-01.htm" : "32757-00.htm";
		}
		else if (qs.isStarted())
		{
			switch (qs.getCond())
			{
				case 1:
				{
					htmltext = "32757-04.html";
					break;
				}
				case 2:
				case 3:
				{
					htmltext = "32757-05.html";
					break;
				}
			}
		}
		else
		{
			htmltext = "32757-10.html";
		}
		
		return htmltext;
	}
	
	private void rewardPlayer(QuestState qs, boolean isLucky)
	{
		if ((qs != null) && qs.isCond(1))
		{
			giveItems(qs.getPlayer(), isLucky ? MARK_OF_SPLENDOR : MARK_OF_DARKNESS, 1);
			qs.setCond(isLucky ? 3 : 2, true);
		}
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q10288_SecretMission.class.getSimpleName());
		return (player.getLevel() >= MIN_LEVEL) && (previous != null) && previous.isCompleted();
	}
}
