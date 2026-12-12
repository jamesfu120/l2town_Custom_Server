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
package quests.Q10290_LandDragonConqueror;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Land Dragon Conqueror (10290)
 * @author Mobius
 */
public class Q10290_LandDragonConqueror extends Quest
{
	// NPC
	private static final int THEODRIC = 30755;
	
	// Monster
	private static final int ANTHARAS = 29068;
	
	// Items
	private static final int PORTAL_STONE = 3865;
	private static final int SHABBY_NECKLACE = 15522;
	private static final int MIRACLE_NECKLACE = 15523;
	
	// Reward
	private static final int ANTHARAS_SLAYER_CIRCLET = 8568;
	
	// Misc
	private static final int MIN_LEVEL = 83;
	
	public Q10290_LandDragonConqueror()
	{
		super(10290);
		addStartNpc(THEODRIC);
		addTalkId(THEODRIC);
		addKillId(ANTHARAS);
		registerQuestItems(MIRACLE_NECKLACE, SHABBY_NECKLACE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		
		// Theodric only opens the gate to someone of level and holding a Portal Stone.
		if ((qs == null) || !qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasQuestItems(player, PORTAL_STONE))
		{
			return null;
		}
		
		switch (event)
		{
			case "30755-03.html":
			case "30755-04.htm":
			{
				return event;
			}
			case "30755-05.htm":
			{
				qs.startQuest();
				giveItems(player, SHABBY_NECKLACE, 1);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		// Retail walks the command channel that brought the dragon down, nothing smaller.
		final Party party = player.getParty();
		if ((party == null) || !party.isInCommandChannel())
		{
			return;
		}
		
		party.getCommandChannel().forEachMember(member ->
		{
			rewardMember(member, npc);
			return true;
		});
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30755-00.htm";
				}
				else
				{
					htmltext = hasQuestItems(player, PORTAL_STONE) ? "30755-02.htm" : "30755-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					if (hasQuestItems(player, SHABBY_NECKLACE))
					{
						htmltext = "30755-06.html";
					}
					else
					{
						giveItems(player, SHABBY_NECKLACE, 1);
						htmltext = "30755-07.html";
					}
				}
				else if (qs.isCond(2) && hasQuestItems(player, MIRACLE_NECKLACE))
				{
					htmltext = "30755-08.html";
					giveAdena(player, 131236, true);
					addExpAndSp(player, 702557, 76334);
					giveItems(player, ANTHARAS_SLAYER_CIRCLET, 1);
					qs.exitQuest(false, true);
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "30755-09.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	private void rewardMember(Player member, Npc npc)
	{
		final QuestState qs = getQuestState(member, false);
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(member, SHABBY_NECKLACE))
		{
			return;
		}
		
		if (!LocationUtil.checkIfInRange(8000, npc, member, false))
		{
			return;
		}
		
		takeItems(member, SHABBY_NECKLACE, -1);
		giveItems(member, MIRACLE_NECKLACE, 1);
		qs.setCond(2, true);
	}
}
