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
package quests.Q00293_TheHiddenVeins;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * The Hidden Veins (293)
 * @author xban1x, Mobius
 */
public class Q00293_TheHiddenVeins extends Quest
{
	// NPCs
	private static final int FILAUR = 30535;
	private static final int CHICHIRIN = 30539;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		20446,
		20447,
		20448,
	};
	
	// Items
	private static final int CHRYSOLITE_ORE = 1488;
	private static final int TORN_MAP_FRAGMENT = 1489;
	private static final int HIDDEN_ORE_MAP = 1490;
	private static final ItemHolder SOULSHOTS_NO_GRADE_FOR_ROOKIES = new ItemHolder(5789, 6000);
	
	// Misc
	private static final int MIN_LEVEL = 6;
	private static final int REQUIRED_TORN_MAP_FRAGMENT = 4;
	private static final int GUIDE_MISSION = 41;
	private static final int SOULSHOT_REWARD_FLAG = 57;
	
	public Q00293_TheHiddenVeins()
	{
		super(293);
		addStartNpc(FILAUR);
		addTalkId(FILAUR, CHICHIRIN);
		addKillId(MONSTERS);
		registerQuestItems(CHRYSOLITE_ORE, TORN_MAP_FRAGMENT, HIDDEN_ORE_MAP);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "30535-04.htm":
			{
				if (!qs.isCreated() || (player.getRace() != Race.DWARF) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				return event;
			}
			case "30535-07.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
			case "30535-08.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				return event;
			}
			case "30539-03.html":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (getQuestItemsCount(player, TORN_MAP_FRAGMENT) < REQUIRED_TORN_MAP_FRAGMENT)
				{
					return "30539-02.html";
				}
				
				giveItems(player, HIDDEN_ORE_MAP, 1);
				takeItems(player, TORN_MAP_FRAGMENT, REQUIRED_TORN_MAP_FRAGMENT);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == CHICHIRIN)
		{
			return qs.isStarted() ? "30539-01.html" : getNoQuestMsg(player);
		}
		
		if (qs.isCreated())
		{
			if (player.getRace() != Race.DWARF)
			{
				return "30535-01.htm";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "30535-03.htm" : "30535-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (!hasAtLeastOneQuestItem(player, CHRYSOLITE_ORE, HIDDEN_ORE_MAP))
		{
			return "30535-05.html";
		}
		
		final long ores = getQuestItemsCount(player, CHRYSOLITE_ORE);
		final long maps = getQuestItemsCount(player, HIDDEN_ORE_MAP);
		
		// Retail never sums the two for the bonus: the ore only branch tests the ores, the other two test the maps.
		giveAdena(player, (ores * 5) + (maps * 500) + (((maps > 0) ? (maps >= 10) : (ores >= 10)) ? 2000 : 0), true);
		takeItems(player, -1, CHRYSOLITE_ORE, HIDDEN_ORE_MAP);
		rewardNewbieSupport(player);
		return (ores > 0) ? ((maps > 0) ? "30535-10.html" : "30535-06.html") : "30535-09.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The party loop in these mobs registers quest 426, not 293, so the ore goes to the killer alone.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final int chance = getRandom(100);
		if (chance > 50)
		{
			giveItems(killer, CHRYSOLITE_ORE, 1);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		else if (chance < 5)
		{
			giveItems(killer, TORN_MAP_FRAGMENT, 1);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	/**
	 * Hands the rookie shots and the Newbie Guide nudge that every turn-in carries.
	 * @param player the player being paid
	 */
	private void rewardNewbieSupport(Player player)
	{
		// Retail burns the flag only when the shots are actually handed over, so a mage keeps it for later.
		if ((player.getLevel() < 25) && !player.isMageClass() && (getOneTimeQuestFlag(player, SOULSHOT_REWARD_FLAG) == 0))
		{
			giveItems(player, SOULSHOTS_NO_GRADE_FOR_ROOKIES);
			playSound(player, "tutorial_voice_026");
			setOneTimeQuestFlag(player, SOULSHOT_REWARD_FLAG, 1);
		}
		
		// Newbie Guide.
		final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
		if (newbieGuide == null)
		{
			return;
		}
		
		final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
		if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
		{
			setNRMemo(newbieGuideQs, GUIDE_MISSION);
			setNRMemoState(newbieGuideQs, GUIDE_MISSION, 1000);
		}
		else
		{
			final int memoState = getNRMemoState(newbieGuideQs, GUIDE_MISSION);
			if (((memoState % 10000) / 1000) == 1)
			{
				return;
			}
			
			setNRMemoState(newbieGuideQs, GUIDE_MISSION, memoState + 1000);
		}
		
		showOnScreenMsg(player, NpcStringId.ACQUISITION_OF_SOULSHOT_FOR_BEGINNERS_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
	}
}
