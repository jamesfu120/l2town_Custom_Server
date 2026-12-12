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
package quests.Q00270_TheOneWhoEndsSilence;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q10288_SecretMission.Q10288_SecretMission;

/**
 * The One Who Ends Silence (270)
 * @author Zoey76, Mobius
 */
public class Q00270_TheOneWhoEndsSilence extends Quest
{
	// NPC
	private static final int FAKE_GREYMORE = 32757;
	
	// Monsters
	private static final int SEEKER_SOLINA = 22790;
	private static final int SAVIOR_SOLINA = 22791;
	private static final int ASCETIC_SOLINA = 22793;
	private static final int DIVINITY_JUDGE = 22794;
	private static final int DIVINITY_MANAGER = 22795;
	private static final int DIVINITY_SUPERVISOR = 22796;
	private static final int DIVINITY_WORSHIPPER = 22797;
	private static final int DIVINITY_PROTECTOR = 22798;
	private static final int DIVINITY_FIGHTER = 22799;
	private static final int DIVINITY_MAGUS = 22800;
	
	// Items
	private static final int TATTERED_MONK_CLOTHES = 15526;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	public Q00270_TheOneWhoEndsSilence()
	{
		super(270);
		addStartNpc(FAKE_GREYMORE);
		addTalkId(FAKE_GREYMORE);
		addKillId(SEEKER_SOLINA, SAVIOR_SOLINA, ASCETIC_SOLINA, DIVINITY_JUDGE, DIVINITY_MANAGER, DIVINITY_SUPERVISOR, DIVINITY_WORSHIPPER, DIVINITY_PROTECTOR, DIVINITY_FIGHTER, DIVINITY_MAGUS);
		registerQuestItems(TATTERED_MONK_CLOTHES);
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
		final long ragsCount = getQuestItemsCount(player, TATTERED_MONK_CLOTHES);
		switch (event)
		{
			case "32757-02.htm":
			{
				final QuestState qst = player.getQuestState(Q10288_SecretMission.class.getSimpleName());
				if ((player.getLevel() >= MIN_LEVEL) && (qst != null) && qst.isCompleted())
				{
					htmltext = event;
				}
				break;
			}
			case "32757-04.html":
			{
				final QuestState qst = player.getQuestState(Q10288_SecretMission.class.getSimpleName());
				if ((player.getLevel() >= MIN_LEVEL) && (qst != null) && qst.isCompleted())
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "32757-08.html":
			{
				if (qs.isCond(1))
				{
					if (ragsCount == 0)
					{
						htmltext = "32757-06.html";
					}
					else if (ragsCount < 100)
					{
						htmltext = "32757-07.html";
					}
					else
					{
						htmltext = event;
					}
				}
				break;
			}
			case "rags100":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (ragsCount >= 100)
				{
					if (getRandom(10) < 5)
					{
						if (getRandom(1000) < 438)
						{
							giveItems(player, 10373 + getRandom(9), 1);
						}
						else
						{
							giveItems(player, 10397 + getRandom(9), 1);
						}
					}
					else
					{
						rewardScroll(player, 1);
					}
					
					takeItems(player, TATTERED_MONK_CLOTHES, 100);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					htmltext = "32757-09.html";
				}
				else
				{
					htmltext = "32757-10.html";
				}
				break;
			}
			case "rags200":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (ragsCount >= 200)
				{
					if (getRandom(1000) < 549)
					{
						giveItems(player, 10373 + getRandom(9), 1);
					}
					else
					{
						giveItems(player, 10397 + getRandom(9), 1);
					}
					
					rewardScroll(player, 2);
					takeItems(player, TATTERED_MONK_CLOTHES, 200);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					htmltext = "32757-09.html";
				}
				else
				{
					htmltext = "32757-10.html";
				}
				break;
			}
			case "rags300":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (ragsCount >= 300)
				{
					giveItems(player, 10373 + getRandom(9), 1);
					giveItems(player, 10397 + getRandom(9), 1);
					rewardScroll(player, 3);
					takeItems(player, TATTERED_MONK_CLOTHES, 300);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					htmltext = "32757-09.html";
				}
				else
				{
					htmltext = "32757-10.html";
				}
				break;
			}
			case "rags400":
			{
				if (ragsCount >= 400)
				{
					giveItems(player, 10373 + getRandom(9), 1);
					giveItems(player, 10397 + getRandom(9), 1);
					rewardScroll(player, 3);
					if (getRandom(10) < 5)
					{
						if (getRandom(1000) < 438)
						{
							giveItems(player, 10373 + getRandom(9), 1);
						}
						else
						{
							giveItems(player, 10397 + getRandom(9), 1);
						}
					}
					else
					{
						rewardScroll(player, 1);
					}
					
					takeItems(player, TATTERED_MONK_CLOTHES, 400);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					htmltext = "32757-09.html";
				}
				else
				{
					htmltext = "32757-10.html";
				}
				break;
			}
			case "rags500":
			{
				if (ragsCount >= 500)
				{
					giveItems(player, 10373 + getRandom(9), 1);
					giveItems(player, 10397 + getRandom(9), 1);
					rewardScroll(player, 3);
					if (getRandom(1000) < 549)
					{
						giveItems(player, 10373 + getRandom(9), 1);
					}
					else
					{
						giveItems(player, 10397 + getRandom(9), 1);
					}
					
					rewardScroll(player, 2);
					takeItems(player, TATTERED_MONK_CLOTHES, 500);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					htmltext = "32757-09.html";
				}
				else
				{
					htmltext = "32757-10.html";
				}
				break;
			}
			case "exit1":
			{
				if (qs.isCond(1))
				{
					if (ragsCount >= 1)
					{
						htmltext = "32757-12.html";
					}
					else
					{
						qs.exitQuest(true, true);
						htmltext = "32757-13.html";
					}
				}
				break;
			}
			case "exit2":
			{
				if (qs.isCond(1))
				{
					qs.exitQuest(true, true);
					htmltext = "32757-13.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		switch (npc.getId())
		{
			case SEEKER_SOLINA:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 57, false);
				break;
			}
			case SAVIOR_SOLINA:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 55, false);
				break;
			}
			case ASCETIC_SOLINA:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 59, false);
				break;
			}
			case DIVINITY_JUDGE:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 698, false);
				break;
			}
			case DIVINITY_MANAGER:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 735, false);
				break;
			}
			case DIVINITY_SUPERVISOR:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 903, false);
				break;
			}
			case DIVINITY_WORSHIPPER:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 811, false);
				break;
			}
			case DIVINITY_PROTECTOR:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 884, true);
				break;
			}
			case DIVINITY_FIGHTER:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 893, true);
				break;
			}
			case DIVINITY_MAGUS:
			{
				giveItem(getRandomPartyMember(killer, 1), npc, 953, true);
				break;
			}
		}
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
				final QuestState qst = player.getQuestState(Q10288_SecretMission.class.getSimpleName());
				htmltext = ((player.getLevel() >= MIN_LEVEL) && (qst != null) && qst.isCompleted()) ? "32757-01.htm" : "32757-03.html";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "32757-05.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Wrapper for this repetitive reward.
	 * @param player the player.
	 * @param type the type.
	 */
	private void rewardScroll(Player player, int type)
	{
		int chance;
		int scrollId = 5593;
		switch (type)
		{
			case 1:
			{
				chance = getRandom(100);
				if (chance < 1)
				{
					scrollId = 5593;
				}
				else if (chance < 28)
				{
					scrollId = 5594;
				}
				else if (chance < 61)
				{
					scrollId = 5595;
				}
				else
				{
					scrollId = 9898;
				}
				break;
			}
			case 2:
			{
				chance = getRandom(100);
				if (chance < 20)
				{
					scrollId = 5593;
				}
				else if (chance < 40)
				{
					scrollId = 5594;
				}
				else if (chance < 70)
				{
					scrollId = 5595;
				}
				else
				{
					scrollId = 9898;
				}
				break;
			}
			case 3:
			{
				chance = getRandom(1000);
				if (chance < 242)
				{
					scrollId = 5593;
				}
				else if (chance < 486)
				{
					scrollId = 5594;
				}
				else if (chance < 742)
				{
					scrollId = 5595;
				}
				else
				{
					scrollId = 9898;
				}
				break;
			}
		}
		
		giveItems(player, scrollId, 1);
	}
	
	/**
	 * Gives an item to one random party member with the proper condition, for the given parameters.
	 * @param player the random player to reward
	 * @param npc the killed npc
	 * @param chance the reward chance
	 * @param atLeastOne if {@code true} it will reward two items if the chance is meet and one if the chance is not meet, if {@code false} if the chance is not meet doesn't reward, otherwise reward one item
	 */
	private void giveItem(Player player, Npc npc, int chance, boolean atLeastOne)
	{
		if ((player != null) && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, false))
		{
			final int count = ((getRandom(1000) < chance) ? 1 : 0) + (atLeastOne ? 1 : 0);
			if (count > 0)
			{
				giveItems(player, TATTERED_MONK_CLOTHES, count);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
	}
}
