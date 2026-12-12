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
package quests.Q00239_WontYouJoinUs;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00237_WindsOfChange.Q00237_WindsOfChange;

/**
 * Won't You Join Us (239)
 * @author Joxit, Mobius
 */
public class Q00239_WontYouJoinUs extends Quest
{
	// NPC
	private static final int ATHENIA = 32643;
	
	// Mobs
	private static final int WASTE_LANDFILL_MACHINE = 18805;
	private static final int SUPPRESSOR = 22656;
	private static final int EXTERMINATOR = 22657;
	
	// Items
	private static final int SUPPORT_CERTIFICATE = 14866;
	private static final int DESTROYED_MACHINE_PIECE = 14869;
	private static final int ENCHANTED_GOLEM_FRAGMENT = 14870;
	
	// Misc
	private static final int ENCHANTED_GOLEM_FRAGMENT_NEEDED = 20;
	private static final int DESTROYED_MACHINE_PIECE_NEEDED = 10;
	private static final int MIN_LEVEL = 82;
	
	public Q00239_WontYouJoinUs()
	{
		super(239, "Won't You Join Us?");
		addStartNpc(ATHENIA);
		addTalkId(ATHENIA);
		addKillId(WASTE_LANDFILL_MACHINE, SUPPRESSOR, EXTERMINATOR);
		registerQuestItems(DESTROYED_MACHINE_PIECE, ENCHANTED_GOLEM_FRAGMENT);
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
		switch (event)
		{
			case "minehr_q0239_05.htm":
			{
				htmltext = event;
				break;
			}
			case "minehr_q0239_06.html":
			{
				final QuestState q237 = player.getQuestState(Q00237_WindsOfChange.class.getSimpleName());
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (q237 != null) && q237.isCompleted() && hasQuestItems(player, SUPPORT_CERTIFICATE))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "minehr_q0239_11.html":
			{
				if (qs.isCond(2))
				{
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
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
			case State.COMPLETED:
			{
				htmltext = "minehr_q0239_04.html";
				break;
			}
			case State.CREATED:
			{
				final QuestState q237 = player.getQuestState(Q00237_WindsOfChange.class.getSimpleName());
				if ((q237 != null) && q237.isCompleted() && (player.getLevel() >= MIN_LEVEL))
				{
					htmltext = hasQuestItems(player, SUPPORT_CERTIFICATE) ? "minehr_q0239_01.htm" : "minehr_q0239_02.html";
				}
				else
				{
					htmltext = "minehr_q0239_03.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = hasQuestItems(player, DESTROYED_MACHINE_PIECE) ? "minehr_q0239_08.html" : "minehr_q0239_07.html";
						break;
					}
					case 2:
					{
						if (getQuestItemsCount(player, DESTROYED_MACHINE_PIECE) >= DESTROYED_MACHINE_PIECE_NEEDED)
						{
							htmltext = "minehr_q0239_10.html";
							takeItems(player, DESTROYED_MACHINE_PIECE, -1);
						}
						break;
					}
					case 3:
					{
						htmltext = hasQuestItems(player, ENCHANTED_GOLEM_FRAGMENT) ? "minehr_q0239_13.html" : "minehr_q0239_12.html";
						break;
					}
					case 4:
					{
						if (getQuestItemsCount(player, ENCHANTED_GOLEM_FRAGMENT) >= ENCHANTED_GOLEM_FRAGMENT_NEEDED)
						{
							htmltext = "minehr_q0239_14.html";
							giveAdena(player, 283346, true);
							takeItems(player, SUPPORT_CERTIFICATE, -1);
							addExpAndSp(player, 1319736, 103553);
							qs.exitQuest(false, true);
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final boolean machine = npc.getId() == WASTE_LANDFILL_MACHINE;
		final Player partyMember = getRandomPartyMember(killer, machine ? 1 : 3);
		if (partyMember == null)
		{
			return;
		}
		
		// Retail drops an enchanted golem fragment on 80 percent of kills.
		if (!machine && (getRandom(100) >= 80))
		{
			return;
		}
		
		final int item = machine ? DESTROYED_MACHINE_PIECE : ENCHANTED_GOLEM_FRAGMENT;
		final int needed = machine ? DESTROYED_MACHINE_PIECE_NEEDED : ENCHANTED_GOLEM_FRAGMENT_NEEDED;
		if (getQuestItemsCount(partyMember, item) >= needed)
		{
			return;
		}
		
		giveItems(partyMember, item, 1);
		if (getQuestItemsCount(partyMember, item) >= needed)
		{
			getQuestState(partyMember, false).setCond(machine ? 2 : 4, true);
		}
		else
		{
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
