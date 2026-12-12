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
package quests.Q10305_UnstoppableFutileEfforts;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10302_UnsettlingShadowAndRumors.Q10302_UnsettlingShadowAndRumors;

/**
 * Unstoppable Futile Efforts (10305)
 * @author Gladicek, Mobius
 */
public class Q10305_UnstoppableFutileEfforts extends Quest
{
	// NPCs
	private static final int NOETI_MIMILEAD = 32895;
	private static final int LARGE_COCOON = 32920;
	private static final int COCOON = 32919;
	
	// Misc
	private static final int MIN_LEVEL = 88;
	
	public Q10305_UnstoppableFutileEfforts()
	{
		super(10305);
		addStartNpc(NOETI_MIMILEAD);
		addTalkId(NOETI_MIMILEAD);
		
		addCondMinLevel(MIN_LEVEL, "32895-06.htm");
		addCondCompletedQuest(Q10302_UnsettlingShadowAndRumors.class.getSimpleName(), "32895-06.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "32895-02.htm":
			case "32895-03.htm":
			case "32895-04.htm":
			{
				htmltext = event;
				break;
			}
			case "32895-05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "NOTIFY_Q10305":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				int killedCocoon = qs.getMemoStateEx(LARGE_COCOON);
				killedCocoon++;
				if (killedCocoon < 5)
				{
					qs.setMemoStateEx(LARGE_COCOON, killedCocoon);
					playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				else
				{
					qs.setCond(2, true);
				}
				break;
			}
			default:
			{
				if (event.startsWith("giveReward_") && qs.isCond(2) && (player.getLevel() >= MIN_LEVEL))
				{
					final int itemId = Integer.parseInt(event.replace("giveReward_", ""));
					giveAdena(player, 1_007_735, false);
					giveItems(player, itemId, 15);
					addExpAndSp(player, 34_971_975, 8_393);
					qs.exitQuest(false, true);
					htmltext = "32895-09.html";
				}
				else
				{
					htmltext = getNoQuestLevelRewardMsg(player);
				}
			}
		}
		
		return htmltext;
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
				htmltext = "32895-01.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "32895-07.html";
				}
				else if (qs.isCond(2))
				{
					htmltext = "32895-08.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "32895-10.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(COCOON, false, qs.getMemoStateEx(LARGE_COCOON)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
