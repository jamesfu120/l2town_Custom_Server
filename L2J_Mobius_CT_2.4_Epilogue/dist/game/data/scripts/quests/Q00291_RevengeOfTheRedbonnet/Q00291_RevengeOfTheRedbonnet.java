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
package quests.Q00291_RevengeOfTheRedbonnet;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Revenge of the Redbonnet (291).
 * @author xban1x, Mobius
 */
public class Q00291_RevengeOfTheRedbonnet extends Quest
{
	// NPC
	private static final int MARYSE_REDBONNET = 30553;
	
	// Item
	private static final ItemHolder BLACK_WOLF_PELT = new ItemHolder(1482, 40);
	
	// Monster
	private static final int BLACK_WOLF = 20317;
	
	// Rewards
	private static final int SCROLL_OF_ESCAPE = 736;
	private static final int GRANDMAS_PEARL = 1502;
	private static final int GRANDMAS_MIRROR = 1503;
	private static final int GRANDMAS_NECKLACE = 1504;
	private static final int GRANDMAS_HAIRPIN = 1505;
	
	// Misc
	private static final int MIN_LEVEL = 4;
	
	public Q00291_RevengeOfTheRedbonnet()
	{
		super(291, "Revenge of the Redbonnet");
		addStartNpc(MARYSE_REDBONNET);
		addTalkId(MARYSE_REDBONNET);
		addKillId(BLACK_WOLF);
		registerQuestItems(BLACK_WOLF_PELT.getId());
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equals("30553-03.htm"))
		{
			return null;
		}
		
		// Retail reaches this branch only with no memo held, and only ever offers it from the level gated page.
		if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
		{
			return null;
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
			return (player.getLevel() >= MIN_LEVEL) ? "30553-02.htm" : "30553-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (!qs.isCond(2) || !hasItem(player, BLACK_WOLF_PELT))
		{
			return "30553-04.html";
		}
		
		takeItem(player, BLACK_WOLF_PELT);
		final int chance = getRandom(100);
		if (chance <= 2)
		{
			giveItems(player, GRANDMAS_PEARL, 1);
		}
		else if (chance <= 20)
		{
			giveItems(player, GRANDMAS_MIRROR, 1);
		}
		else if (chance <= 45)
		{
			giveItems(player, GRANDMAS_NECKLACE, 1);
		}
		else
		{
			giveItems(player, GRANDMAS_HAIRPIN, 1);
			giveItems(player, SCROLL_OF_ESCAPE, 1);
		}
		
		qs.exitQuest(true, true);
		return "30553-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The party loop in this mob registers quest 426, not 291, so the pelt goes to the killer alone.
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1) && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true) && giveItemRandomly(killer, npc, BLACK_WOLF_PELT.getId(), 1, BLACK_WOLF_PELT.getCount(), 1, true))
		{
			qs.setCond(2);
		}
	}
}
