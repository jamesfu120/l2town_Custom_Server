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
package quests.Q00238_SuccessFailureOfBusiness;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00237_WindsOfChange.Q00237_WindsOfChange;

/**
 * Success/Failure Of Business (238)
 * @author Joxit, Mobius
 */
public class Q00238_SuccessFailureOfBusiness extends Quest
{
	// NPCs
	private static final int HELVETICA = 32641;
	
	// Mobs
	private static final int BRAZIER_OF_PURITY = 18806;
	private static final int EVIL_SPIRITS = 22658;
	private static final int GUARDIAN_SPIRITS = 22659;
	
	// Items
	private static final int VICINITY_OF_FOS = 14865;
	private static final int BROKEN_PIECE_OF_MAGIC_FORCE = 14867;
	private static final int GUARDIAN_SPIRIT_FRAGMENT = 14868;
	
	// Misc
	private static final int BROKEN_PIECE_OF_MAGIC_FORCE_NEEDED = 10;
	private static final int GUARDIAN_SPIRIT_FRAGMENT_NEEDED = 20;
	private static final int MIN_LEVEL = 82;
	
	public Q00238_SuccessFailureOfBusiness()
	{
		super(238, "Success/Failure of Business");
		addStartNpc(HELVETICA);
		addTalkId(HELVETICA);
		addKillId(BRAZIER_OF_PURITY, EVIL_SPIRITS, GUARDIAN_SPIRITS);
		registerQuestItems(BROKEN_PIECE_OF_MAGIC_FORCE, GUARDIAN_SPIRIT_FRAGMENT);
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
			case "gakka_q0238_05.htm":
			{
				htmltext = event;
				break;
			}
			case "gakka_q0238_06.html":
			{
				final QuestState q237 = player.getQuestState(Q00237_WindsOfChange.class.getSimpleName());
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (q237 != null) && q237.isCompleted() && hasQuestItems(player, VICINITY_OF_FOS))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "gakka_q0238_11.html":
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
				htmltext = "gakka_q0238_04.html";
				break;
			}
			case State.CREATED:
			{
				final QuestState q237 = player.getQuestState(Q00237_WindsOfChange.class.getSimpleName());
				if ((q237 != null) && q237.isCompleted() && (player.getLevel() >= MIN_LEVEL))
				{
					htmltext = hasQuestItems(player, VICINITY_OF_FOS) ? "gakka_q0238_01.htm" : "gakka_q0238_02.html";
				}
				else
				{
					htmltext = "gakka_q0238_03.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "gakka_q0238_07.html";
						break;
					}
					case 2:
					{
						if (getQuestItemsCount(player, BROKEN_PIECE_OF_MAGIC_FORCE) >= BROKEN_PIECE_OF_MAGIC_FORCE_NEEDED)
						{
							htmltext = "gakka_q0238_09.html";
							takeItems(player, BROKEN_PIECE_OF_MAGIC_FORCE, -1);
						}
						break;
					}
					case 3:
					{
						htmltext = "gakka_q0238_12.html";
						break;
					}
					case 4:
					{
						if (getQuestItemsCount(player, GUARDIAN_SPIRIT_FRAGMENT) >= GUARDIAN_SPIRIT_FRAGMENT_NEEDED)
						{
							htmltext = "gakka_q0238_14.html";
							giveAdena(player, 283346, true);
							takeItems(player, VICINITY_OF_FOS, -1);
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
		final boolean brazier = npc.getId() == BRAZIER_OF_PURITY;
		final Player partyMember = getRandomPartyMember(killer, brazier ? 1 : 3);
		if (partyMember == null)
		{
			return;
		}
		
		// Retail drops a guardian spirit fragment on 80 percent of kills.
		if (!brazier && (getRandom(100) >= 80))
		{
			return;
		}
		
		final int item = brazier ? BROKEN_PIECE_OF_MAGIC_FORCE : GUARDIAN_SPIRIT_FRAGMENT;
		final int needed = brazier ? BROKEN_PIECE_OF_MAGIC_FORCE_NEEDED : GUARDIAN_SPIRIT_FRAGMENT_NEEDED;
		if (getQuestItemsCount(partyMember, item) >= needed)
		{
			return;
		}
		
		giveItems(partyMember, item, 1);
		if (getQuestItemsCount(partyMember, item) >= needed)
		{
			getQuestState(partyMember, false).setCond(brazier ? 2 : 4, true);
		}
		else
		{
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
