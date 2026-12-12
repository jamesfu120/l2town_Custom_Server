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

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q00237_WindsOfChange.Q00237_WindsOfChange;

/**
 * Success/Failure Of Business (238)
 * @author Joxit, Trevor The Third
 */
public class Q00238_SuccessFailureOfBusiness extends Quest
{
	// NPCs
	private static final int HELVETICA = 32641;
	private static final int PURIFYING_MAGIC_CIRCLE = 18806;
	private static final int SENTINEL_WATERSPIRIT = 22658;
	private static final int GUARDIAN_WATERSPIRIT = 22659;
	
	// Items
	private static final int SUPPORT_CERTIFICATE_HELVETICA = 14865;
	private static final int DAMAGED_TORCH_FRAGMENT = 14867;
	private static final int GUARDIAN_SPIRIT_FRAGMENT = 14868;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int DAMAGED_TORCH_FRAGMENT_NEEDED = 10;
	private static final int GUARDIAN_SPIRIT_FRAGMENT_NEEDED = 20;
	private static final double CHANCE_FOR_TORCH_FRAGMENT = 1;
	private static final double CHANCE_FOR_SPIRIT_FRAGMENT = 0.8;
	
	// Rewards
	private static final int EXP_REWARD = 21843270;
	private static final int SP_REWARD = 2508012;
	private static final int ADENA_REWARD = 4498920;
	
	public Q00238_SuccessFailureOfBusiness()
	{
		super(238);
		addStartNpc(HELVETICA);
		addTalkId(HELVETICA);
		addKillId(PURIFYING_MAGIC_CIRCLE, SENTINEL_WATERSPIRIT, GUARDIAN_WATERSPIRIT);
		addCondMinLevel(MIN_LEVEL, "32641-00.htm");
		addCondCompletedQuest(Q00237_WindsOfChange.class.getSimpleName(), "32641-00.htm");
		registerQuestItems(DAMAGED_TORCH_FRAGMENT, GUARDIAN_SPIRIT_FRAGMENT);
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
			case "32641-02.htm":
			{
				htmltext = event;
				break;
			}
			case "32641-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "32641-06.html":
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
	public String onTalk(Npc npc, Player talker)
	{
		String htmltext = getNoQuestMsg(talker);
		final QuestState qs = getQuestState(talker, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = hasQuestItems(talker, SUPPORT_CERTIFICATE_HELVETICA) ? "32641-01.htm" : "32641-10.html";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "32641-04.html";
						break;
					}
					case 2:
					{
						if (getQuestItemsCount(talker, DAMAGED_TORCH_FRAGMENT) >= DAMAGED_TORCH_FRAGMENT_NEEDED)
						{
							htmltext = "32641-05.html";
							takeItems(talker, DAMAGED_TORCH_FRAGMENT, -1);
						}
						break;
					}
					case 3:
					{
						htmltext = "32641-07.html";
						break;
					}
					case 4:
					{
						if (getQuestItemsCount(talker, GUARDIAN_SPIRIT_FRAGMENT) >= GUARDIAN_SPIRIT_FRAGMENT_NEEDED)
						{
							htmltext = "32641-08.html";
							giveAdena(talker, ADENA_REWARD, true);
							takeItems(talker, SUPPORT_CERTIFICATE_HELVETICA, 1);
							addExpAndSp(talker, EXP_REWARD, SP_REWARD);
							qs.exitQuest(false, true);
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "32641-09.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	private void giveItem(Npc npc, Player player, int item, int itemLimit, double dropChance)
	{
		final QuestState qs = getQuestState(player, false);
		final Player member = getRandomPartyMember(player);
		if (LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, member, false))
		{
			if (giveItemRandomly(member, item, 1, itemLimit, dropChance, true))
			{
				qs.setCond(qs.getCond() + 1);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && (qs.isCond(1)))
		{
			if (npc.getId() == PURIFYING_MAGIC_CIRCLE)
			{
				giveItem(npc, killer, DAMAGED_TORCH_FRAGMENT, DAMAGED_TORCH_FRAGMENT_NEEDED, CHANCE_FOR_TORCH_FRAGMENT);
			}
		}
		else if ((qs != null) && (qs.isCond(3)))
		{
			if ((npc.getId() == SENTINEL_WATERSPIRIT) || (npc.getId() == GUARDIAN_WATERSPIRIT))
			{
				giveItem(npc, killer, GUARDIAN_SPIRIT_FRAGMENT, GUARDIAN_SPIRIT_FRAGMENT_NEEDED, CHANCE_FOR_SPIRIT_FRAGMENT);
			}
		}
	}
}
