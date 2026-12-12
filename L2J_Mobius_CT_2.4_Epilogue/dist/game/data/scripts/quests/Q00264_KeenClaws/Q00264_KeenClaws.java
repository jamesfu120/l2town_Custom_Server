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
package quests.Q00264_KeenClaws;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Keen Claws (264)
 * @author xban1x, Mobius
 */
public class Q00264_KeenClaws extends Quest
{
	// Npc
	private static final int PAINT = 30136;
	
	// Item
	private static final int WOLF_CLAW = 1367;
	
	// Rewards
	private static final int ADENA = 57;
	private static final int CLOTH_SHOES = 35;
	private static final int QUICK_STEP_POTION = 734;
	private static final int SWIFT_ATTACK_POTION = 735;
	private static final int SCROLL_OF_RESURRECTION = 737;
	private static final int RED_SOUL_CRYSTAL = 4633;
	private static final int SPIRITSHOT_NO_GRADE = 5140;
	
	// Monster id to claw tiers, tested in order against one roll out of 100.
	private static final Map<Integer, List<ClawDrop>> MONSTER_CHANCES = new HashMap<>();
	
	// Misc
	private static final int MIN_LEVEL = 3;
	private static final int WOLF_CLAW_COUNT = 50;
	static
	{
		MONSTER_CHANCES.put(20003, Arrays.asList(new ClawDrop(25, 2), new ClawDrop(50, 8)));
		MONSTER_CHANCES.put(20456, Arrays.asList(new ClawDrop(80, 1), new ClawDrop(100, 2)));
	}
	
	public Q00264_KeenClaws()
	{
		super(264, "Keen Claws");
		addStartNpc(PAINT);
		addTalkId(PAINT);
		addKillId(MONSTER_CHANCES.keySet());
		registerQuestItems(WOLF_CLAW);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equals("30136-03.htm") || !qs.isCreated() || (player.getLevel() < MIN_LEVEL))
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
			return (player.getLevel() >= MIN_LEVEL) ? "30136-02.htm" : "30136-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// Retail keys the turn-in on the claw count alone, not on the cond.
		if (getQuestItemsCount(player, WOLF_CLAW) < WOLF_CLAW_COUNT)
		{
			return "30136-04.html";
		}
		
		// Retail rolls one reward out of 17, and only the top roll plays the jackpot sound.
		final int chance = getRandom(17);
		if (chance == 0)
		{
			rewardItems(player, RED_SOUL_CRYSTAL, 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_JACKPOT);
		}
		else if (chance < 2)
		{
			rewardItems(player, ADENA, 2000);
		}
		else if (chance < 5)
		{
			rewardItems(player, SPIRITSHOT_NO_GRADE, 1);
		}
		else if (chance < 8)
		{
			rewardItems(player, SWIFT_ATTACK_POTION, 1);
			rewardItems(player, ADENA, 50);
		}
		else if (chance < 11)
		{
			rewardItems(player, SCROLL_OF_RESURRECTION, 1);
		}
		else if (chance < 14)
		{
			rewardItems(player, QUICK_STEP_POTION, 1);
		}
		else
		{
			rewardItems(player, CLOTH_SHOES, 1);
			rewardItems(player, ADENA, 50);
		}
		
		qs.exitQuest(true, true);
		return "30136-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail gives the claws to the killer alone, so no party distribution here.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		final int random = getRandom(100);
		for (ClawDrop drop : MONSTER_CHANCES.get(npc.getId()))
		{
			if (random >= drop.getChance())
			{
				continue;
			}
			
			if (giveItemRandomly(killer, WOLF_CLAW, drop.getCount(), WOLF_CLAW_COUNT, 1, true))
			{
				qs.setCond(2);
			}
			break;
		}
	}
	
	private static class ClawDrop
	{
		private final int _chance;
		private final int _count;
		
		public ClawDrop(int chance, int count)
		{
			_chance = chance;
			_count = count;
		}
		
		public int getChance()
		{
			return _chance;
		}
		
		public int getCount()
		{
			return _count;
		}
	}
}
