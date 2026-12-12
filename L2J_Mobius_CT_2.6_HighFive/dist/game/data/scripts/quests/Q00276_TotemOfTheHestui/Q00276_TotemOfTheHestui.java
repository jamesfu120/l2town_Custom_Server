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
package quests.Q00276_TotemOfTheHestui;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.util.LocationUtil;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * Totem of the Hestui (276)
 * @author xban1x, Mobius
 */
public class Q00276_TotemOfTheHestui extends Quest
{
	// NPC
	private static final int TANAPI = 30571;
	
	// Items
	private static final int KASHA_PARASITE = 1480;
	private static final int KASHA_CRYSTAL = 1481;
	
	// Monsters
	private static final int KASHA_BEAR = 20479;
	private static final int KASHA_BEAR_TOTEM = 27044;
	
	// Rewards
	private static final int[] REWARDS =
	{
		29,
		1500,
	};
	
	// Parasites carried and the inclusive Rand(100) ceiling that spawns the totem, tested in order.
	private static final TotemChance[] SPAWN_CHANCES =
	{
		new TotemChance(79, 100),
		new TotemChance(69, 20),
		new TotemChance(59, 15),
		new TotemChance(49, 10),
		new TotemChance(39, 2),
	};
	
	// Misc
	private static final int MIN_LEVEL = 15;
	private static final int GUIDE_MISSION = 41;
	
	public Q00276_TotemOfTheHestui()
	{
		super(276);
		addStartNpc(TANAPI);
		addTalkId(TANAPI);
		addKillId(KASHA_BEAR, KASHA_BEAR_TOTEM);
		registerQuestItems(KASHA_PARASITE, KASHA_CRYSTAL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equals("30571-03.htm") || (player.getRace() != Race.ORC) || (player.getLevel() < MIN_LEVEL))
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
			if (player.getRace() != Race.ORC)
			{
				return "30571-00.htm";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "30571-02.htm" : "30571-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on holding the crystal, not on the cond.
		if (!hasQuestItems(player, KASHA_CRYSTAL))
		{
			return "30571-04.html";
		}
		
		// Newbie Guide.
		final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
		if (newbieGuide != null)
		{
			final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
			if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
			{
				setNRMemo(newbieGuideQs, GUIDE_MISSION);
				setNRMemoState(newbieGuideQs, GUIDE_MISSION, 100000);
				showOnScreenMsg(player, NpcStringId.LAST_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
			}
			else
			{
				final int memoState = getNRMemoState(newbieGuideQs, GUIDE_MISSION);
				if (((memoState % 100000000) / 10000000) != 1)
				{
					setNRMemoState(newbieGuideQs, GUIDE_MISSION, memoState + 10000000);
					showOnScreenMsg(player, NpcStringId.LAST_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
				}
			}
			
			newbieGuideQs.setState(State.COMPLETED);
		}
		
		for (int reward : REWARDS)
		{
			rewardItems(player, reward, 1);
		}
		
		qs.exitQuest(true, true);
		return "30571-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail resolves the receiver through the last attacker on both mobs, so no party distribution here.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, killer, npc, true))
		{
			return;
		}
		
		if (npc.getId() == KASHA_BEAR_TOTEM)
		{
			if (giveItemRandomly(killer, KASHA_CRYSTAL, 1, 1, 1, true))
			{
				qs.setCond(2);
			}
			return;
		}
		
		// The more parasites carried the likelier the totem appears; the first tier that fits wins.
		final long parasites = getQuestItemsCount(killer, KASHA_PARASITE);
		final int roll = getRandom(100);
		for (TotemChance spawn : SPAWN_CHANCES)
		{
			if ((parasites >= spawn.getParasites()) && (roll <= spawn.getChance()))
			{
				addSpawn(KASHA_BEAR_TOTEM, killer);
				takeItems(killer, KASHA_PARASITE, -1);
				return;
			}
		}
		
		giveItemRandomly(killer, KASHA_PARASITE, 1, 0, 1, true);
	}
	
	private static class TotemChance
	{
		private final int _parasites;
		private final int _chance;
		
		public TotemChance(int parasites, int chance)
		{
			_parasites = parasites;
			_chance = chance;
		}
		
		public int getParasites()
		{
			return _parasites;
		}
		
		public int getChance()
		{
			return _chance;
		}
	}
}
