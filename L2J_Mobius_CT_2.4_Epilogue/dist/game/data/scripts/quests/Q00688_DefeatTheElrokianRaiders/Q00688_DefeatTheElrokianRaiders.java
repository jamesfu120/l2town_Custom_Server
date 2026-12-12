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
package quests.Q00688_DefeatTheElrokianRaiders;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Defeat the Elrokian Raiders! (688)
 * @author Mobius
 */
public class Q00688_DefeatTheElrokianRaiders extends Quest
{
	// NPCs
	private static final int ELROKI = 22214;
	private static final int DINN = 32105;
	
	// Item
	private static final int DINOSAUR_FANG_NECKLACE = 8785;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int DROP_RATE = 448;
	private static final int ADENA_PER_NECKLACE = 3000;
	private static final int DONATION_COUNT = 100;
	
	public Q00688_DefeatTheElrokianRaiders()
	{
		super(688, "Defeat the Elrokian Raiders!");
		addStartNpc(DINN);
		addTalkId(DINN);
		addKillId(ELROKI);
		registerQuestItems(DINOSAUR_FANG_NECKLACE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32105-02.htm") || event.equals("32105-03.html"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			// The first page only puts the case; the accept lands on the second.
			if (event.equals("32105-03.html"))
			{
				qs.startQuest();
			}
			
			return event;
		}
		
		if (!qs.isStarted())
		{
			return null;
		}
		
		switch (event)
		{
			case "32105-10.html":
			{
				return event;
			}
			case "32105-06.html":
			{
				final long necklaces = getQuestItemsCount(player, DINOSAUR_FANG_NECKLACE);
				if (necklaces == 0)
				{
					return null;
				}
				
				giveAdena(player, ADENA_PER_NECKLACE * necklaces, true);
				takeItems(player, DINOSAUR_FANG_NECKLACE, -1);
				return event;
			}
			case "donation":
			{
				if (getQuestItemsCount(player, DINOSAUR_FANG_NECKLACE) < DONATION_COUNT)
				{
					return "32105-07.html";
				}
				
				// The merchants scrape together whatever they can, so the bounty is a coin toss.
				final boolean generous = getRandom(1000) < 500;
				giveAdena(player, generous ? 450000 : 150000, true);
				takeItems(player, DINOSAUR_FANG_NECKLACE, DONATION_COUNT);
				return generous ? "32105-08.html" : "32105-09.html";
			}
			case "32105-11.html":
			{
				final long necklaces = getQuestItemsCount(player, DINOSAUR_FANG_NECKLACE);
				if (necklaces > 0)
				{
					giveAdena(player, ADENA_PER_NECKLACE * necklaces, true);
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
			return player.getLevel() >= MIN_LEVEL ? "32105-01.htm" : "32105-04.html";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		return hasQuestItems(player, DINOSAUR_FANG_NECKLACE) ? "32105-05.html" : "32105-12.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		if (getRandom(1000) >= DROP_RATE)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, DINOSAUR_FANG_NECKLACE, 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
