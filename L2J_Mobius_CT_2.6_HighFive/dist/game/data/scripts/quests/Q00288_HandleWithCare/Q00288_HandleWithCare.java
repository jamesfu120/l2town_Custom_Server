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
package quests.Q00288_HandleWithCare;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Handle With Care (288)
 * @author Zoey76, Mobius
 */
public class Q00288_HandleWithCare extends Quest
{
	// NPC
	private static final int ANKUMI = 32741;
	
	// Items
	private static final int HIGH_GRADE_LIZARD_SCALE = 15497;
	private static final int MIDDLE_GRADE_LIZARD_SCALE = 15498;
	private static final int SCROLL_ENCHANT_WEAPON_S_GRADE = 959;
	private static final int SCROLL_ENCHANT_ARMOR_S_GRADE = 960;
	private static final int HOLY_CRYSTAL = 9557;
	private static final ItemHolder[] SCROLL_REWARDS =
	{
		new ItemHolder(SCROLL_ENCHANT_WEAPON_S_GRADE, 1),
		new ItemHolder(SCROLL_ENCHANT_ARMOR_S_GRADE, 1),
		new ItemHolder(SCROLL_ENCHANT_ARMOR_S_GRADE, 2),
		new ItemHolder(SCROLL_ENCHANT_ARMOR_S_GRADE, 3)
	};
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	public Q00288_HandleWithCare()
	{
		super(288);
		addStartNpc(ANKUMI);
		addTalkId(ANKUMI);
		registerQuestItems(HIGH_GRADE_LIZARD_SCALE, MIDDLE_GRADE_LIZARD_SCALE);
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
			case "32741-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				return event;
			}
			case "32741-04.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				return event;
			}
			case "32741-08.html":
			{
				if (!qs.isCond(2) && !qs.isCond(3))
				{
					break;
				}
				
				if (hasQuestItems(player, HIGH_GRADE_LIZARD_SCALE))
				{
					takeItems(player, HIGH_GRADE_LIZARD_SCALE, -1);
					
					// Retail rolls the scroll tier one in ten and always adds a single holy crystal on top.
					final int roll = getRandom(10);
					if (roll == 0)
					{
						giveItems(player, SCROLL_REWARDS[0]);
					}
					else if (roll < 5)
					{
						giveItems(player, SCROLL_REWARDS[1]);
					}
					else if (roll < 8)
					{
						giveItems(player, SCROLL_REWARDS[2]);
					}
					else
					{
						giveItems(player, SCROLL_REWARDS[3]);
					}
					
					giveItems(player, HOLY_CRYSTAL, 1);
				}
				else if (hasQuestItems(player, MIDDLE_GRADE_LIZARD_SCALE))
				{
					takeItems(player, MIDDLE_GRADE_LIZARD_SCALE, -1);
					
					// Retail rolls only one in six here, so the richer tiers its ladder still lists can never come up.
					final int roll = getRandom(6);
					if (roll == 0)
					{
						giveItems(player, SCROLL_REWARDS[0]);
					}
					else if (roll < 4)
					{
						giveItems(player, SCROLL_REWARDS[1]);
					}
					else
					{
						giveItems(player, SCROLL_REWARDS[2]);
					}
				}
				else
				{
					break;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return (player.getLevel() < MIN_LEVEL) ? "32741-01.html" : "32741-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (qs.isCond(2) && hasQuestItems(player, MIDDLE_GRADE_LIZARD_SCALE))
		{
			return "32741-06.html";
		}
		
		if (qs.isCond(3) && hasQuestItems(player, HIGH_GRADE_LIZARD_SCALE))
		{
			return "32741-07.html";
		}
		
		return qs.isCond(1) ? "32741-05.html" : getNoQuestMsg(player);
	}
}
