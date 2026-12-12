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
package quests.Q00353_PowerOfDarkness;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcMenuSelect;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Power of Darkness (353)
 * @author Altur
 */
public class Q00353_PowerOfDarkness extends Quest
{
	// NPC
	private static final int GAIMAN = 31044;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		20244, // Maluk Succubus
		20283, // Maluk Succubus
		20245, // Maluk Succubus Turen
		20284, // Maluk Succubus Turen
	};
	
	// Items
	private static final int STONE_OF_CONTRACT = 5862;
	
	// Misc
	private static final int MIN_LEVEL = 55;
	
	// Retail's own gate is GetMemoCount(talker) < @MAX_QUEST_NUM, an engine constant not carried in any pack's _pch.txt; 40 is the same cap already used for this same check in Q10868/Q00986-989 of this project.
	private static final int MAX_ACTIVE_QUESTS = 40;
	private static final int ADENA_PER_STONE = 230;
	private static final int ADENA_BASE = 11540;
	private static final int HIGH_DROP_CHANCE = 72;
	private static final int LOW_DROP_CHANCE = 70;
	
	public Q00353_PowerOfDarkness()
	{
		super(353);
		addStartNpc(GAIMAN);
		addTalkId(GAIMAN);
		addKillId(MONSTERS);
		registerQuestItems(STONE_OF_CONTRACT);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		
		if (qs.isCreated())
		{
			if (player.getAllActiveQuests().size() >= MAX_ACTIVE_QUESTS)
			{
				htmltext = "data/html/fullquest.html";
			}
			else if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = "gaiman_q0353_01.htm";
			}
			else
			{
				htmltext = "gaiman_q0353_02.htm";
			}
		}
		else if (qs.isStarted())
		{
			final long stoneCount = getQuestItemsCount(player, STONE_OF_CONTRACT);
			if (stoneCount == 0)
			{
				htmltext = "gaiman_q0353_05.htm";
			}
			else
			{
				// Retail sells every Stone of Contract on the spot, the moment the player talks to Galman again - no menu step in between.
				// Retail's own tick-based double-click guard is not ported: this branch already serializes one player's packets, so onTalk cannot fire twice for the same click.
				// Retail's AddLog(3, ...) adventurer's-log call is omitted for the reason noted in onEvent above.
				giveItems(player, Inventory.ADENA_ID, (stoneCount * ADENA_PER_STONE) + ADENA_BASE);
				takeItems(player, STONE_OF_CONTRACT, -1);
				htmltext = "gaiman_q0353_06.htm";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		if (event.equals("quest_accept") && qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			// Retail's own tick-based double-click guard is redundant here: startQuest() already flips the state to STARTED, so qs.isCreated() alone fails on a second click.
			// Retail's AddLog(1, ...) call records the acceptance in the adventurer's log, a feature this branch does not expose to scripts, so it is left out.
			qs.startQuest();
			htmltext = "gaiman_q0353_04.htm";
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
		
		final int npcId = npc.getId();
		if (getRandom(100) < (((npcId == 20245) || (npcId == 20284)) ? HIGH_DROP_CHANCE : LOW_DROP_CHANCE))
		{
			giveItems(killer, STONE_OF_CONTRACT, 1);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	@RegisterEvent(EventType.ON_NPC_MENU_SELECT)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(GAIMAN)
	public void onNpcMenuSelect(OnNpcMenuSelect event)
	{
		if (event.getAsk() != 353)
		{
			return;
		}
		
		final Player player = event.getTalker();
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		String htmltext = null;
		switch (event.getReply())
		{
			case 1:
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					htmltext = "gaiman_q0353_03.htm";
				}
				break;
			}
			case 2:
			{
				if (qs.isStarted())
				{
					htmltext = "gaiman_q0353_07.htm";
				}
				break;
			}
			case 3:
			{
				if (qs.isStarted())
				{
					// Retail lets the player walk away at any point after accepting, whether or not any Stones of Contract have been sold yet, and the quest can be picked up again from scratch afterwards.
					qs.exitQuest(QuestFinishType.REPEATABLE, true);
					htmltext = "gaiman_q0353_08.htm";
				}
				break;
			}
			default:
			{
				break;
			}
		}
		
		if (htmltext != null)
		{
			showResult(player, htmltext, event.getNpc());
		}
	}
}
