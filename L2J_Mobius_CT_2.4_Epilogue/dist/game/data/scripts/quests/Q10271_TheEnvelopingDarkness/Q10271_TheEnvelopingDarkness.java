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
package quests.Q10271_TheEnvelopingDarkness;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * The Enveloping Darkness (10271)
 * @author Mobius
 */
public class Q10271_TheEnvelopingDarkness extends Quest
{
	// NPCs
	private static final int ORBYU = 32560;
	private static final int EL = 32556;
	private static final int MEDIBAL_CORPSE = 32528;
	
	// Item
	private static final int MEDIBAL_DOCUMENT = 13852;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	public Q10271_TheEnvelopingDarkness()
	{
		super(10271, "The Enveloping Darkness");
		addStartNpc(ORBYU);
		addTalkId(ORBYU, EL, MEDIBAL_CORPSE);
		registerQuestItems(MEDIBAL_DOCUMENT);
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
			case "32560-04.htm":
			{
				return qs.isCreated() && (player.getLevel() >= MIN_LEVEL) ? event : null;
			}
			case "32560-05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32556-03.html":
			case "32556-04.html":
			case "32556-05.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "32556-06.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2, true);
				return event;
			}
			case "32556-09.html":
			{
				// El reads the document and hands it straight back, Orbyu wants to see it too.
				if (!qs.isCond(3) || !hasQuestItems(player, MEDIBAL_DOCUMENT))
				{
					return null;
				}
				
				qs.setCond(4, true);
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
			case ORBYU:
			{
				if (qs.isCompleted())
				{
					return "32560-03.html";
				}
				
				if (qs.isCreated())
				{
					return player.getLevel() >= MIN_LEVEL ? "32560-01.htm" : "32560-02.html";
				}
				
				if (qs.isCond(1))
				{
					return "32560-06.html";
				}
				
				if (qs.isCond(2) || qs.isCond(3))
				{
					return "32560-07.html";
				}
				
				if (!qs.isCond(4) || !hasQuestItems(player, MEDIBAL_DOCUMENT))
				{
					return getNoQuestMsg(player);
				}
				
				giveAdena(player, 62516, true);
				addExpAndSp(player, 377403, 37867);
				qs.exitQuest(false, true);
				return "32560-08.html";
			}
			case EL:
			{
				if (qs.isCompleted())
				{
					return "32556-02.html";
				}
				
				if (qs.isCond(1))
				{
					return "32556-01.html";
				}
				
				if (qs.isCond(2))
				{
					return "32556-07.html";
				}
				
				if (qs.isCond(3))
				{
					return hasQuestItems(player, MEDIBAL_DOCUMENT) ? "32556-08.html" : getNoQuestMsg(player);
				}
				
				return qs.isCond(4) ? "32556-09.html" : getNoQuestMsg(player);
			}
			case MEDIBAL_CORPSE:
			{
				if (qs.isCompleted())
				{
					return "32528-02.html";
				}
				
				if (qs.isCond(3) || qs.isCond(4))
				{
					return "32528-03.html";
				}
				
				if (!qs.isCond(2))
				{
					return getNoQuestMsg(player);
				}
				
				qs.setCond(3, true);
				giveItems(player, MEDIBAL_DOCUMENT, 1);
				return "32528-01.html";
			}
		}
		
		return getNoQuestMsg(player);
	}
}
