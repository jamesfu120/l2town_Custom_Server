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
package quests.Q00273_InvadersOfTheHolyLand;

import java.util.HashMap;
import java.util.Map;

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
 * Invaders of the Holy Land (273)
 * @author xban1x, Mobius
 */
public class Q00273_InvadersOfTheHolyLand extends Quest
{
	// NPC
	private static final int VARKEES = 30566;
	
	// Monsters
	private static final int RAKECLAW_IMP = 20311;
	private static final int RAKECLAW_IMP_HUNTER = 20312;
	private static final int RAKECLAW_IMP_CHIEFTAIN = 20313;
	
	// Monster id to black soulstone chance out of 100; the remainder yields a red one.
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(RAKECLAW_IMP, 90);
		MONSTERS.put(RAKECLAW_IMP_HUNTER, 87);
		MONSTERS.put(RAKECLAW_IMP_CHIEFTAIN, 77);
	}
	
	// Items
	private static final int BLACK_SOULSTONE = 1475;
	private static final int RED_SOULSTONE = 1476;
	private static final ItemHolder SOULSHOTS_NO_GRADE_FOR_ROOKIES = new ItemHolder(5789, 6000);
	
	// Misc
	private static final int MIN_LEVEL = 6;
	private static final int GUIDE_MISSION = 41;
	private static final int SOULSHOT_REWARD_FLAG = 57;
	private static final int BONUS_COUNT = 10;
	
	public Q00273_InvadersOfTheHolyLand()
	{
		super(273);
		addStartNpc(VARKEES);
		addTalkId(VARKEES);
		addKillId(MONSTERS.keySet());
		registerQuestItems(BLACK_SOULSTONE, RED_SOULSTONE);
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
			case "30566-04.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.ORC) && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					return event;
				}
				break;
			}
			case "30566-08.html":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(true, true);
					return event;
				}
				break;
			}
			case "30566-09.html":
			{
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
			if (player.getRace() != Race.ORC)
			{
				return "30566-01.htm";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "30566-03.htm" : "30566-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final long black = getQuestItemsCount(player, BLACK_SOULSTONE);
		final long red = getQuestItemsCount(player, RED_SOULSTONE);
		if ((black + red) == 0)
		{
			return "30566-05.html";
		}
		
		// Retail pays the 1800 bonus on ten red stones alone, and the 1500 one only when no red was brought.
		final long bonus;
		if (red >= BONUS_COUNT)
		{
			bonus = 1800;
		}
		else if ((red == 0) && (black >= BONUS_COUNT))
		{
			bonus = 1500;
		}
		else
		{
			bonus = 0;
		}
		
		giveAdena(player, (red * 10) + (black * 3) + bonus, true);
		takeItems(player, -1, BLACK_SOULSTONE, RED_SOULSTONE);
		
		if ((player.getLevel() < 25) && (getOneTimeQuestFlag(player, SOULSHOT_REWARD_FLAG) == 0))
		{
			giveItems(player, SOULSHOTS_NO_GRADE_FOR_ROOKIES);
			playSound(player, "tutorial_voice_026");
			setOneTimeQuestFlag(player, SOULSHOT_REWARD_FLAG, 1);
		}
		
		// Newbie Guide.
		final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
		if (newbieGuide != null)
		{
			final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
			if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
			{
				setNRMemo(newbieGuideQs, GUIDE_MISSION);
				setNRMemoState(newbieGuideQs, GUIDE_MISSION, 1000);
				showOnScreenMsg(player, NpcStringId.ACQUISITION_OF_SOULSHOT_FOR_BEGINNERS_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
			}
			else
			{
				final int memoState = getNRMemoState(newbieGuideQs, GUIDE_MISSION);
				if (((memoState % 10000) / 1000) != 1)
				{
					setNRMemoState(newbieGuideQs, GUIDE_MISSION, memoState + 1000);
					showOnScreenMsg(player, NpcStringId.ACQUISITION_OF_SOULSHOT_FOR_BEGINNERS_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
				}
			}
		}
		
		return (red > 0) ? "30566-07.html" : "30566-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail spreads the hunter and chieftain drops over the party, the plain imp goes to the killer alone.
		final int npcId = npc.getId();
		final QuestState qs = (npcId == RAKECLAW_IMP) ? getQuestState(killer, false) : getRandomPartyMemberState(killer, -1, 1, npc);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, (getRandom(100) <= MONSTERS.get(npcId).intValue()) ? BLACK_SOULSTONE : RED_SOULSTONE, 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
