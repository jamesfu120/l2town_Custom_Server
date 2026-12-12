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
package quests.Q00277_GatekeepersOffering;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Gatekeeper's Offering (277)
 * @author malyelfik, Mobius
 */
public class Q00277_GatekeepersOffering extends Quest
{
	// NPC
	private static final int TAMIL = 30576;
	
	// Monster
	private static final int GREYSTONE_GOLEM = 20333;
	
	// Items
	private static final int STARSTONE = 1572;
	private static final int GATEKEEPER_CHARM = 1658;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	private static final int STARSTONE_COUNT = 20;
	
	public Q00277_GatekeepersOffering()
	{
		super(277, "Gatekeeper's Offering");
		addStartNpc(TAMIL);
		addTalkId(TAMIL);
		addKillId(GREYSTONE_GOLEM);
		registerQuestItems(STARSTONE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equalsIgnoreCase("30576-03.htm"))
		{
			return null;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated())
		{
			return null;
		}
		
		// Retail shows the offer to anyone and only refuses on accept, so the level page belongs here.
		if (player.getLevel() < MIN_LEVEL)
		{
			return "30576-01.htm";
		}
		
		qs.startQuest();
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return "30576-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on the starstone count alone, not on the cond.
		if (getQuestItemsCount(player, STARSTONE) < STARSTONE_COUNT)
		{
			return "30576-04.html";
		}
		
		giveItems(player, GATEKEEPER_CHARM, 2);
		qs.exitQuest(true, true);
		return "30576-05.html";
	}
	
	@Override
	public boolean checkPartyMember(QuestState qs, Npc npc)
	{
		// Retail registers only members still under the starstone cap, so a capped one cannot consume the drop.
		return getQuestItemsCount(qs.getPlayer(), STARSTONE) < STARSTONE_COUNT;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(2) != 0)
		{
			return;
		}
		
		// Retail hands the starstone to one party member near the kill who is still under the cap.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, STARSTONE, 1);
		if (getQuestItemsCount(member, STARSTONE) >= STARSTONE_COUNT)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
