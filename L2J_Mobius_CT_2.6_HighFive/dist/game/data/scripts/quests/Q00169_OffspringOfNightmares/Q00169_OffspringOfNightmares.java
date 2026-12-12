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
package quests.Q00169_OffspringOfNightmares;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * Offspring of Nightmares (169)
 * @author xban1x, Mobius
 */
public class Q00169_OffspringOfNightmares extends Quest
{
	// NPC
	private static final int VLASTY = 30145;
	
	// Monsters
	private static final int LESSER_DARK_HORROR = 20025;
	private static final int DARK_HORROR = 20105;
	
	// Items
	private static final int BONE_GAITERS = 31;
	private static final int CRACKED_SKULL = 1030;
	private static final int PERFECT_SKULL = 1031;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	private static final int GUIDE_MISSION = 41;
	
	public Q00169_OffspringOfNightmares()
	{
		super(169);
		addStartNpc(VLASTY);
		addTalkId(VLASTY);
		addKillId(LESSER_DARK_HORROR, DARK_HORROR);
		registerQuestItems(CRACKED_SKULL, PERFECT_SKULL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("vlasti_q0326_04.htm"))
		{
			qs.startQuest();
			return event;
		}
		
		if (!event.equals("vlasti_q0326_08.html") || !qs.isCond(2) || !hasQuestItems(player, PERFECT_SKULL))
		{
			return null;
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
			else if (((getNRMemoState(newbieGuideQs, GUIDE_MISSION) % 100000000) / 10000000) != 1)
			{
				setNRMemo(newbieGuideQs, GUIDE_MISSION);
				setNRMemoState(newbieGuideQs, GUIDE_MISSION, getNRMemoState(newbieGuideQs, GUIDE_MISSION) + 10000000);
				showOnScreenMsg(player, NpcStringId.LAST_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
			}
			
			newbieGuideQs.setState(State.COMPLETED);
		}
		
		giveItems(player, BONE_GAITERS, 1);
		addExpAndSp(player, 17475, 818);
		giveAdena(player, 17030 + (10 * getQuestItemsCount(player, CRACKED_SKULL)), true);
		qs.exitQuest(false, true);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = (player.getRace() == Race.DARK_ELF) ? (player.getLevel() >= MIN_LEVEL) ? "vlasti_q0326_03.htm" : "vlasti_q0326_02.htm" : "vlasti_q0326_00.htm";
				break;
			}
			case State.STARTED:
			{
				if (hasQuestItems(player, CRACKED_SKULL) && !hasQuestItems(player, PERFECT_SKULL))
				{
					htmltext = "vlasti_q0326_06.html";
				}
				else if (qs.isCond(2) && hasQuestItems(player, PERFECT_SKULL))
				{
					htmltext = "vlasti_q0326_07.html";
				}
				else if (!hasQuestItems(player, CRACKED_SKULL, PERFECT_SKULL))
				{
					htmltext = "vlasti_q0326_05.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		if ((getRandom(10) > 7) && !hasQuestItems(killer, PERFECT_SKULL))
		{
			giveItems(killer, PERFECT_SKULL, 1);
			qs.setCond(2, true);
		}
		else if (getRandom(10) > 4)
		{
			giveItems(killer, CRACKED_SKULL, 1);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
