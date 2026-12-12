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
package quests.Q00274_SkirmishWithTheWerewolves;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Skirmish with the Werewolves (274)
 * @author xban1x, Mobius
 */
public class Q00274_SkirmishWithTheWerewolves extends Quest
{
	// NPC
	private static final int BRUKURSE = 30569;
	
	// Monsters
	private static final int MARAKU_WEREWOLF = 20363;
	private static final int MARAKU_WEREWOLF_CHIEFTAIN = 20364;
	
	// Items
	private static final int NECKLACE_OF_COURAGE = 1506;
	private static final int NECKLACE_OF_VALOR = 1507;
	private static final int WEREWOLF_HEAD = 1477;
	private static final int WEREWOLF_TOTEM = 1501;
	
	// Misc
	private static final int MIN_LEVEL = 9;
	private static final int REQUIRED_HEADS = 40;
	
	public Q00274_SkirmishWithTheWerewolves()
	{
		super(274, "Skirmish with the Werewolves");
		addStartNpc(BRUKURSE);
		addTalkId(BRUKURSE);
		addKillId(MARAKU_WEREWOLF, MARAKU_WEREWOLF_CHIEFTAIN);
		registerQuestItems(WEREWOLF_HEAD, WEREWOLF_TOTEM);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		// Retail offers this quest only to an orc of level 9 already carrying a necklace from Proof of Valor.
		if (!event.equalsIgnoreCase("30569-04.htm") || (player.getRace() != Race.ORC) || (player.getLevel() < MIN_LEVEL) || !hasAtLeastOneQuestItem(player, NECKLACE_OF_VALOR, NECKLACE_OF_COURAGE))
		{
			return null;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated())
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
			// Retail tests race and level before it looks for the necklace.
			if (player.getRace() != Race.ORC)
			{
				return "30569-01.html";
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return "30569-02.html";
			}
			
			return hasAtLeastOneQuestItem(player, NECKLACE_OF_VALOR, NECKLACE_OF_COURAGE) ? "30569-03.htm" : "30569-08.html";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on the head count alone, not on the cond.
		final long heads = getQuestItemsCount(player, WEREWOLF_HEAD);
		if (heads < REQUIRED_HEADS)
		{
			return "30569-05.html";
		}
		
		final long totems = getQuestItemsCount(player, WEREWOLF_TOTEM);
		giveAdena(player, (heads * 30) + (totems * 600) + 2300, true);
		qs.exitQuest(true, true);
		return (totems > 0) ? "30569-07.html" : "30569-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail spreads the werewolf drop over the party, but the chieftain hands its own to the killer.
		final QuestState qs = (npc.getId() == MARAKU_WEREWOLF_CHIEFTAIN) ? getQuestState(killer, false) : getRandomPartyMemberState(killer, 1, 1, npc);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, WEREWOLF_HEAD, 1);
		if (getRandom(100) <= 5)
		{
			giveItems(member, WEREWOLF_TOTEM, 1);
		}
		
		if (getQuestItemsCount(member, WEREWOLF_HEAD) >= REQUIRED_HEADS)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
