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
package quests.Q00271_ProofOfValor;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Proof of Valor (271)
 * @author xban1x, Mobius
 */
public class Q00271_ProofOfValor extends Quest
{
	// NPC
	private static final int RUKAIN = 30577;
	
	// Items
	private static final int KASHA_WOLF_FANG = 1473;
	
	// Monsters
	private static final int KASHA_WOLF = 20475;
	
	// Rewards
	private static final int HEALING_POTION = 1061;
	private static final int NECKLACE_OF_COURAGE = 1506;
	private static final int NECKLACE_OF_VALOR = 1507;
	
	// Misc
	private static final int MIN_LEVEL = 4;
	private static final int REQUIRED_FANGS = 50;
	
	public Q00271_ProofOfValor()
	{
		super(271, "Proof of Valor");
		addStartNpc(RUKAIN);
		addTalkId(RUKAIN);
		addKillId(KASHA_WOLF);
		registerQuestItems(KASHA_WOLF_FANG);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equalsIgnoreCase("30577-04.htm") || !qs.isCreated() || (player.getRace() != Race.ORC) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		return hasAtLeastOneQuestItem(player, NECKLACE_OF_VALOR, NECKLACE_OF_COURAGE) ? "30577-08.html" : event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			if (player.getRace() != Race.ORC)
			{
				return "30577-01.htm";
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return "30577-02.htm";
			}
			
			return hasAtLeastOneQuestItem(player, NECKLACE_OF_VALOR, NECKLACE_OF_COURAGE) ? "30577-07.htm" : "30577-03.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on the fang count alone, not on the cond.
		if (getQuestItemsCount(player, KASHA_WOLF_FANG) < REQUIRED_FANGS)
		{
			return "30577-05.html";
		}
		
		if (getRandom(100) <= 13)
		{
			rewardItems(player, NECKLACE_OF_VALOR, 1);
			giveItems(player, HEALING_POTION, 10);
		}
		else
		{
			rewardItems(player, NECKLACE_OF_COURAGE, 1);
		}
		
		takeItems(player, KASHA_WOLF_FANG, -1);
		qs.exitQuest(true, true);
		return "30577-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail hands the fangs to one party member near the kill who still needs them.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		final long count = getQuestItemsCount(member, KASHA_WOLF_FANG);
		final int amount = ((count < (REQUIRED_FANGS - 1)) && (getRandom(100) <= 25)) ? 2 : 1;
		giveItems(member, KASHA_WOLF_FANG, amount);
		if ((count + amount) >= REQUIRED_FANGS)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
