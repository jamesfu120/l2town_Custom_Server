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
package quests.Q10291_FireDragonDestroyer;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Fire Dragon Destroyer (10291)
 * @author Mobius
 */
public class Q10291_FireDragonDestroyer extends Quest
{
	// NPC
	private static final int KLEIN = 31540;
	
	// Monster
	private static final int VALAKAS = 29028;
	
	// Items
	private static final int FLOATING_STONE = 7267;
	private static final int POOR_NECKLACE = 15524;
	private static final int VALOR_NECKLACE = 15525;
	
	private static final int VALAKAS_SLAYER_CIRCLET = 8567;
	
	// Misc
	private static final int MIN_LEVEL = 83;
	
	public Q10291_FireDragonDestroyer()
	{
		super(10291);
		addStartNpc(KLEIN);
		addTalkId(KLEIN);
		addKillId(VALAKAS);
		registerQuestItems(POOR_NECKLACE, VALOR_NECKLACE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		
		// Klein only opens the gate to someone of level and holding a Floating Stone.
		if ((qs == null) || !qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasQuestItems(player, FLOATING_STONE))
		{
			return null;
		}
		
		switch (event)
		{
			case "31540-03.html":
			case "31540-04.htm":
			{
				return event;
			}
			case "31540-05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				giveItems(player, POOR_NECKLACE, 1);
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
					htmltext = "31540-00.htm";
				}
				else
				{
					htmltext = hasQuestItems(player, FLOATING_STONE) ? "31540-02.htm" : "31540-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					if (hasQuestItems(player, POOR_NECKLACE))
					{
						htmltext = "31540-06.html";
					}
					else
					{
						giveItems(player, POOR_NECKLACE, 1);
						htmltext = "31540-07.html";
					}
				}
				else if (qs.isCond(2) && hasQuestItems(player, VALOR_NECKLACE))
				{
					htmltext = "31540-08.html";
					giveAdena(player, 126549, true);
					addExpAndSp(player, 717291, 172);
					giveItems(player, VALAKAS_SLAYER_CIRCLET, 1);
					qs.exitQuest(false, true);
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "31540-09.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	private void rewardMember(Player member, Npc npc)
	{
		final QuestState qs = getQuestState(member, false);
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(member, POOR_NECKLACE))
		{
			return;
		}
		
		if (!LocationUtil.checkIfInRange(8000, npc, member, false))
		{
			return;
		}
		
		takeItems(member, POOR_NECKLACE, -1);
		giveItems(member, VALOR_NECKLACE, 1);
		qs.setCond(2, true);
	}
}
