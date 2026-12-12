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
package quests.Q00275_DarkWingedSpies;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Dark Winged Spies (275)
 * @author xban1x, Mobius
 */
public class Q00275_DarkWingedSpies extends Quest
{
	// Npc
	private static final int NERUGA_CHIEF_TANTUS = 30567;
	
	// Items
	private static final int DARKWING_BAT_FANG = 1478;
	private static final int VARANGKAS_PARASITE = 1479;
	
	// Monsters
	private static final int DARKWING_BAT = 20316;
	private static final int VARANGKAS_TRACKER = 27043;
	
	// Misc
	private static final int MIN_LEVEL = 11;
	private static final int FANG_PRICE = 60;
	private static final int MAX_BAT_FANG_COUNT = 70;
	private static final int PARASITE_LIMIT = 66;
	
	public Q00275_DarkWingedSpies()
	{
		super(275, "Dark Winged Spies");
		addStartNpc(NERUGA_CHIEF_TANTUS);
		addTalkId(NERUGA_CHIEF_TANTUS);
		addKillId(DARKWING_BAT, VARANGKAS_TRACKER);
		addCreatureSeeId(VARANGKAS_TRACKER);
		registerQuestItems(DARKWING_BAT_FANG, VARANGKAS_PARASITE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equals("30567-03.htm") || (player.getRace() != Race.ORC) || (player.getLevel() < MIN_LEVEL))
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
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		if (qs.isCreated())
		{
			if (talker.getRace() != Race.ORC)
			{
				return "30567-00.htm";
			}
			
			return (talker.getLevel() >= MIN_LEVEL) ? "30567-02.htm" : "30567-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		// Retail keys the turn-in on the fang count alone, not on the cond, and page 04 is the one that asks for more.
		final long count = getQuestItemsCount(talker, DARKWING_BAT_FANG);
		if (count < MAX_BAT_FANG_COUNT)
		{
			return "30567-04.html";
		}
		
		giveAdena(talker, count * FANG_PRICE, true);
		qs.exitQuest(true, true);
		return "30567-05.html";
	}
	
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (!creature.isPlayer())
		{
			return;
		}
		
		npc.setRunning();
		npc.asAttackable().addDamageHate(creature, 0, 1);
		npc.getAI().setIntentionAttack(creature);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail resolves the receiver through the last attacker on both mobs, so no party distribution here.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		// Retail reads the fang count before the grant, so the parasite window tests the pre-grant total.
		final long count = getQuestItemsCount(killer, DARKWING_BAT_FANG);
		if (npc.getId() == DARKWING_BAT)
		{
			if (giveItemRandomly(killer, DARKWING_BAT_FANG, 1, MAX_BAT_FANG_COUNT, 1, true))
			{
				qs.setCond(2);
			}
			else if ((count > 10) && (count < PARASITE_LIMIT) && (getRandom(100) < 10))
			{
				addSpawn(VARANGKAS_TRACKER, killer);
				giveItems(killer, VARANGKAS_PARASITE, 1);
			}
		}
		else if ((count < PARASITE_LIMIT) && hasQuestItems(killer, VARANGKAS_PARASITE))
		{
			if (giveItemRandomly(killer, DARKWING_BAT_FANG, 5, MAX_BAT_FANG_COUNT, 1, true))
			{
				qs.setCond(2);
			}
			
			takeItems(killer, VARANGKAS_PARASITE, -1);
		}
	}
}
