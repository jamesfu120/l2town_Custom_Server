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
package quests.Q10267_JourneyToGracia;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Journey To Gracia (10267)
 * @author Mobius
 */
public class Q10267_JourneyToGracia extends Quest
{
	// NPCs
	private static final int ORVEN = 30857;
	private static final int KEUCEREUS = 32548;
	private static final int PAPIKU = 32564;
	
	// Item
	private static final int LETTER = 13810;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	public Q10267_JourneyToGracia()
	{
		super(10267, "Journey to Gracia");
		addStartNpc(ORVEN);
		addTalkId(ORVEN, KEUCEREUS, PAPIKU);
		registerQuestItems(LETTER);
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
			case "30857-02.htm":
			case "30857-03.htm":
			case "30857-04.html":
			case "30857-05.htm":
			{
				return qs.isCreated() && (player.getLevel() >= MIN_LEVEL) ? event : null;
			}
			case "30857-06.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, LETTER, 1);
				return event;
			}
			case "32564-02.html":
			{
				// Papiku wants to read the letter before he sends anyone on.
				if (!qs.isCond(1) || !hasQuestItems(player, LETTER))
				{
					return null;
				}
				
				qs.setCond(2, true);
				return event;
			}
			case "32548-02.html":
			{
				if (!qs.isCond(2) || !hasQuestItems(player, LETTER))
				{
					return null;
				}
				
				giveAdena(player, 92500, true);
				addExpAndSp(player, 75480, 7570);
				qs.exitQuest(false, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		switch (npc.getId())
		{
			case ORVEN:
			{
				if (qs.isCompleted())
				{
					return "30857-0a.html";
				}
				
				if (qs.isStarted())
				{
					return "30857-07.html";
				}
				
				return player.getLevel() < MIN_LEVEL ? "30857-00.html" : "30857-01.htm";
			}
			case PAPIKU:
			{
				if (!qs.isStarted())
				{
					return getNoQuestMsg(player);
				}
				
				return qs.isCond(1) && hasQuestItems(player, LETTER) ? "32564-01.html" : "32564-03.html";
			}
			case KEUCEREUS:
			{
				if (qs.isCompleted())
				{
					return "32548-03.html";
				}
				
				return qs.isCond(2) && hasQuestItems(player, LETTER) ? "32548-01.html" : getNoQuestMsg(player);
			}
		}
		
		return getNoQuestMsg(player);
	}
}
