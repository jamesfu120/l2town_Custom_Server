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
package quests.Q00262_TradeWithTheIvoryTower;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Trade With The Ivory Tower (262)
 * @author ivantotov, Mobius
 */
public class Q00262_TradeWithTheIvoryTower extends Quest
{
	// NPCs
	private static final int VOLLODOS = 30137;
	
	// Items
	private static final int SPORE_SAC = 707;
	
	// Misc
	private static final int MIN_LEVEL = 8;
	private static final int REQUIRED_ITEM_COUNT = 10;
	
	// Monsters
	private static final Map<Integer, Integer> MOBS_SAC = new HashMap<>();
	static
	{
		MOBS_SAC.put(20007, 3); // Green Fungus
		MOBS_SAC.put(20400, 4); // Blood Fungus
	}
	
	public Q00262_TradeWithTheIvoryTower()
	{
		super(262, "Trade with the Ivory Tower");
		addStartNpc(VOLLODOS);
		addTalkId(VOLLODOS);
		addKillId(MOBS_SAC.keySet());
		registerQuestItems(SPORE_SAC);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equalsIgnoreCase("30137-03.htm") || !qs.isCreated() || (player.getLevel() < MIN_LEVEL))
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
			return (player.getLevel() >= MIN_LEVEL) ? "30137-02.htm" : "30137-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on the sac count alone, not on the cond.
		if (getQuestItemsCount(player, SPORE_SAC) < REQUIRED_ITEM_COUNT)
		{
			return "30137-04.html";
		}
		
		giveAdena(player, 3000, true);
		qs.exitQuest(true, true);
		return "30137-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		if (getRandom(10) >= MOBS_SAC.get(npc.getId()).intValue())
		{
			return;
		}
		
		// Retail hands the sac to one party member near the kill who still needs one.
		final QuestState qs = getRandomPartyMemberState(player, 1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, SPORE_SAC, 1);
		if (getQuestItemsCount(member, SPORE_SAC) >= REQUIRED_ITEM_COUNT)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
