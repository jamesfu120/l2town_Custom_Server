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
package quests.Q00375_WhisperOfDreamsPart2;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

public class Q00375_WhisperOfDreamsPart2 extends Quest
{
	// NPCs
	private static final int MANAKIA = 30515;
	
	// Monsters
	private static final int KARIK = 20629;
	private static final int CAVE_HOWLER = 20624;
	
	// Items
	private static final int MYSTERIOUS_STONE = 5887;
	private static final int SEALED_MYSTERIOUS_STONE = 5886;
	private static final int KARIK_HORN = 5888;
	private static final int CAVE_HOWLER_SKULL = 5889;
	
	// Rewards : A grade robe recipes
	private static final int RECIPE_SEALED_DARK_CRYSTAL_ROBE = 5348;
	private static final int RECIPE_SEALED_ROBE_OF_NIGHTMARE = 5350;
	private static final int RECIPE_SEALED_MAJESTIC_ROBE = 5352;
	
	public Q00375_WhisperOfDreamsPart2()
	{
		super(375, "Whisper of Dreams, Part 2");
		registerQuestItems(KARIK_HORN, CAVE_HOWLER_SKULL);
		addStartNpc(MANAKIA);
		addTalkId(MANAKIA);
		addKillId(KARIK, CAVE_HOWLER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return htmltext;
		}
		
		// Manakia
		if (event.equals("30515-03.htm"))
		{
			st.startQuest();
		}
		else if (event.equals("30515-07.htm"))
		{
			st.exitQuest(true, true);
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState st = getQuestState(player, true);
		
		switch (st.getState())
		{
			case State.CREATED:
			{
				htmltext = (!hasQuestItems(player, MYSTERIOUS_STONE) || (player.getLevel() < 60)) ? "30515-01.htm" : "30515-02.htm";
				break;
			}
			case State.STARTED:
			{
				if ((getQuestItemsCount(player, KARIK_HORN) >= 100) && (getQuestItemsCount(player, CAVE_HOWLER_SKULL) >= 100))
				{
					htmltext = "30515-05.htm";
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					
					final int random = getRandom(100);
					if (random < 34)
					{
						giveItems(player, RECIPE_SEALED_DARK_CRYSTAL_ROBE, 1);
					}
					else if (random < 67)
					{
						giveItems(player, RECIPE_SEALED_MAJESTIC_ROBE, 1);
					}
					else
					{
						giveItems(player, RECIPE_SEALED_ROBE_OF_NIGHTMARE, 1);
					}
					
					takeItems(player, KARIK_HORN, -1);
					takeItems(player, CAVE_HOWLER_SKULL, -1);
					takeItems(player, MYSTERIOUS_STONE, -1);
					takeItems(player, SEALED_MYSTERIOUS_STONE, -1);
				}
				else
				{
					htmltext = "30515-04.htm";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Drop horn or skull to anyone.
		final Player partyMember = getRandomPartyMemberState(killer, State.STARTED);
		if (partyMember == null)
		{
			return;
		}
		
		switch (npc.getId())
		{
			case KARIK:
			{
				giveDrop(partyMember, KARIK_HORN, 25);
				break;
			}
			case CAVE_HOWLER:
			{
				giveDrop(partyMember, CAVE_HOWLER_SKULL, 20);
				break;
			}
		}
	}
	
	private void giveDrop(Player player, int itemId, int doubleChance)
	{
		final long count = getQuestItemsCount(player, itemId);
		if (count >= 100)
		{
			return;
		}
		
		if (count == 99)
		{
			giveItems(player, itemId, 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		}
		else
		{
			giveItems(player, itemId, (getRandom(100) < doubleChance) ? 2 : 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
