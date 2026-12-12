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
package quests.Q00265_BondsOfSlavery;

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
 * Bonds of Slavery (265)
 * @author xban1x, Mobius
 */
public class Q00265_BondsOfSlavery extends Quest
{
	// NPC
	private static final int KRISTIN = 30357;
	
	// Monsters
	private static final int IMP = 20004;
	private static final int IMP_ELDER = 20005;
	
	// Items
	private static final int IMP_SHACKLES = 1368;
	private static final ItemHolder SPIRITSHOTS_NO_GRADE_FOR_ROOKIES = new ItemHolder(5790, 3000);
	private static final ItemHolder SOULSHOTS_NO_GRADE_FOR_ROOKIES = new ItemHolder(5789, 6000);
	
	// Misc
	private static final int MIN_LEVEL = 6;
	private static final int GUIDE_MISSION = 41;
	private static final int SOULSHOT_REWARD_FLAG = 57;
	
	public Q00265_BondsOfSlavery()
	{
		super(265);
		addStartNpc(KRISTIN);
		addTalkId(KRISTIN);
		addKillId(IMP, IMP_ELDER);
		registerQuestItems(IMP_SHACKLES);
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
			case "30357-04.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.DARK_ELF) && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					return event;
				}
				break;
			}
			case "30357-07.html":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(true, true);
					return event;
				}
				break;
			}
			case "30357-08.html":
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
			if (player.getRace() != Race.DARK_ELF)
			{
				return "30357-01.html";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "30357-03.htm" : "30357-02.html";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final long shackles = getQuestItemsCount(player, IMP_SHACKLES);
		if (shackles == 0)
		{
			return "30357-05.html";
		}
		
		giveAdena(player, (shackles * 12) + ((shackles >= 10) ? 500 : 0), true);
		takeItems(player, IMP_SHACKLES, -1);
		
		if ((player.getLevel() < 25) && (getOneTimeQuestFlag(player, SOULSHOT_REWARD_FLAG) == 0))
		{
			if (player.isMageClass())
			{
				giveItems(player, SPIRITSHOTS_NO_GRADE_FOR_ROOKIES);
				playSound(player, "tutorial_voice_027");
			}
			else
			{
				giveItems(player, SOULSHOTS_NO_GRADE_FOR_ROOKIES);
				playSound(player, "tutorial_voice_026");
			}
			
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
		
		return "30357-06.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail drops the shackle at 50 percent from the imp and 60 percent from the elder.
		final int npcId = npc.getId();
		if (getRandom(10) >= ((npcId == IMP_ELDER) ? 6 : 5))
		{
			return;
		}
		
		// Retail spreads the imp elder drop over the party, but hands the imp drop to the killer alone.
		final QuestState qs = (npcId == IMP_ELDER) ? getRandomPartyMemberState(killer, -1, 1, npc) : getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, IMP_SHACKLES, 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
