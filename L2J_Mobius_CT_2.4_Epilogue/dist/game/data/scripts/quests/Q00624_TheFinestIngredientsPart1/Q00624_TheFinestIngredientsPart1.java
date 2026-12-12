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
package quests.Q00624_TheFinestIngredientsPart1;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * The Finest Ingredients - Part 1.
 * @author Mobius
 */
public class Q00624_TheFinestIngredientsPart1 extends Quest
{
	// NPC
	private static final int JEREMY = 31521;
	
	// Items
	private static final int TRUNK_OF_NEPENTHES = 7202;
	private static final int FOOT_OF_BANDERSNATCHLING = 7203;
	private static final int SECRET_SPICE = 7204;
	
	// Rewards
	private static final int ICE_CRYSTAL = 7080;
	private static final int SOY_SAUCE_JAR = 7205;
	
	// Misc
	private static final int MIN_LEVEL = 73;
	private static final Map<Integer, Integer> MONSTER_DROPS = new HashMap<>();
	static
	{
		MONSTER_DROPS.put(21314, FOOT_OF_BANDERSNATCHLING); // Hot Springs Bandersnatchling
		MONSTER_DROPS.put(21317, SECRET_SPICE); // Hot Springs Atroxspawn
		MONSTER_DROPS.put(21319, TRUNK_OF_NEPENTHES); // Hot Springs Nepenthes
		MONSTER_DROPS.put(21321, SECRET_SPICE); // Hot Springs Atrox
	}
	
	public Q00624_TheFinestIngredientsPart1()
	{
		super(624, "The Finest Ingredients - Part 1");
		addStartNpc(JEREMY);
		addTalkId(JEREMY);
		addKillId(MONSTER_DROPS.keySet());
		registerQuestItems(TRUNK_OF_NEPENTHES, FOOT_OF_BANDERSNATCHLING, SECRET_SPICE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("31521-02.htm"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (!event.equals("31521-05.html"))
		{
			return null;
		}
		
		if (!qs.isCond(2) || (getQuestItemsCount(player, getRegisteredItemIds()) != 150))
		{
			return "31521-06.html";
		}
		
		giveItems(player, ICE_CRYSTAL, 1);
		giveItems(player, SOY_SAUCE_JAR, 1);
		qs.exitQuest(true, true);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "31521-01.htm" : "31521-00.htm";
		}
		else if (qs.isCond(1))
		{
			htmltext = "31521-03.html";
		}
		else if (qs.isCond(2))
		{
			htmltext = "31521-04.html";
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(killer, 1);
		if ((partyMember == null) || !partyMember.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		final Integer item = MONSTER_DROPS.get(npc.getId());
		if (getQuestItemsCount(partyMember, item) >= 50)
		{
			return;
		}
		
		giveItems(partyMember, item, 1);
		
		// Retail keeps the plain pickup sound until the third ingredient is the one that lands.
		if (getQuestItemsCount(partyMember, getRegisteredItemIds()) == 150)
		{
			getQuestState(partyMember, false).setCond(2, true);
			return;
		}
		
		playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
