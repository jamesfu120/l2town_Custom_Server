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
package quests.Q00626_ADarkTwilight;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * A Dark Twilight (626)
 * @author Mobius
 */
public class Q00626_ADarkTwilight extends Quest
{
	// NPCs
	private static final int HIERARCH = 31517;
	
	// Items
	private static final int BLOOD_OF_SAINT = 7169;
	
	// Monsters
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(21520, 641); // Eye of Splendor
		MONSTERS.put(21523, 648); // Flash of Splendor
		MONSTERS.put(21524, 692); // Blade of Splendor
		MONSTERS.put(21525, 710); // Blade of Splendor
		MONSTERS.put(21526, 772); // Wisdom of Splendor
		MONSTERS.put(21529, 639); // Soul of Splendor
		MONSTERS.put(21530, 683); // Victory of Splendor
		MONSTERS.put(21531, 767); // Punishment of Splendor
		MONSTERS.put(21532, 795); // Shout of Splendor
		MONSTERS.put(21535, 802); // Signet of Splendor
		MONSTERS.put(21536, 774); // Crown of Splendor
		MONSTERS.put(21539, 848); // Wailing of Splendor
		MONSTERS.put(21540, 880); // Wailing of Splendor
		MONSTERS.put(21658, 790); // Punishment of Splendor
	}
	
	// Misc
	private static final int MIN_LEVEL_REQUIRED = 60;
	private static final int ITEMS_COUNT_REQUIRED = 300;
	
	public Q00626_ADarkTwilight()
	{
		super(626, "A Dark Twilight");
		addStartNpc(HIERARCH);
		addTalkId(HIERARCH);
		addKillId(MONSTERS.keySet());
		registerQuestItems(BLOOD_OF_SAINT);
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
			case "31517-05.html":
			{
				break;
			}
			case "31517-02.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL_REQUIRED))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "Exp":
			{
				if (!qs.isStarted() || (getQuestItemsCount(player, BLOOD_OF_SAINT) < ITEMS_COUNT_REQUIRED))
				{
					return "31517-06.html";
				}
				
				addExpAndSp(player, 162773, 12500);
				qs.exitQuest(true, true);
				htmltext = "31517-07.html";
				break;
			}
			case "Adena":
			{
				if (!qs.isStarted() || (getQuestItemsCount(player, BLOOD_OF_SAINT) < ITEMS_COUNT_REQUIRED))
				{
					return "31517-06.html";
				}
				
				giveAdena(player, 100000, true);
				qs.exitQuest(true, true);
				htmltext = "31517-07.html";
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
			htmltext = (player.getLevel() >= MIN_LEVEL_REQUIRED) ? "31517-01.htm" : "31517-00.htm";
		}
		else if (qs.isCond(1))
		{
			htmltext = "31517-03.html";
		}
		else if (qs.isCond(2))
		{
			htmltext = "31517-04.html";
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(killer, 1);
		if ((partyMember == null) || (getRandom(1000) >= MONSTERS.get(npc.getId())))
		{
			return;
		}
		
		giveItems(partyMember, BLOOD_OF_SAINT, 1);
		if (getQuestItemsCount(partyMember, BLOOD_OF_SAINT) < ITEMS_COUNT_REQUIRED)
		{
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			return;
		}
		
		getQuestState(partyMember, false).setCond(2, true);
	}
}
