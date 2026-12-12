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

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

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
		switch (event)
		{
			case "32757-02.htm":
			{
				if (qs.isCreated() && canStart(player))
				{
					htmltext = event;
				}
				break;
			}
			case "32757-04.html":
			{
				if (qs.isCreated() && canStart(player))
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
					final long ragsCount = getQuestItemsCount(player, TATTERED_MONK_CLOTHES);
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
				htmltext = exchangeRags(player, qs, 100);
				break;
			}
			case "rags200":
			{
				htmltext = exchangeRags(player, qs, 200);
				break;
			}
			case "rags300":
			{
				htmltext = exchangeRags(player, qs, 300);
				break;
			}
			case "rags400":
			{
				htmltext = exchangeRags(player, qs, 400);
				break;
			}
			case "rags500":
			{
				htmltext = exchangeRags(player, qs, 500);
				break;
			}
			case "exit1":
			{
				if (qs.isCond(1))
				{
					if (hasQuestItems(player, TATTERED_MONK_CLOTHES))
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
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return canStart(player) ? "32757-01.htm" : "32757-03.html";
		}
		
		if (qs.isCond(1))
		{
			return "32757-05.html";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer three times against one entry per party member, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		switch (npc.getId())
		{
			case SEEKER_SOLINA:
			{
				giveRags(member, 57, false);
				break;
			}
			case SAVIOR_SOLINA:
			{
				giveRags(member, 55, false);
				break;
			}
			case ASCETIC_SOLINA:
			{
				giveRags(member, 59, false);
				break;
			}
			case DIVINITY_JUDGE:
			{
				giveRags(member, 698, false);
				break;
			}
			case DIVINITY_MANAGER:
			{
				giveRags(member, 735, false);
				break;
			}
			case DIVINITY_SUPERVISOR:
			{
				giveRags(member, 903, false);
				break;
			}
			case DIVINITY_WORSHIPPER:
			{
				giveRags(member, 811, false);
				break;
			}
			case DIVINITY_PROTECTOR:
			{
				giveRags(member, 884, true);
				break;
			}
			case DIVINITY_FIGHTER:
			{
				giveRags(member, 893, true);
				break;
			}
			case DIVINITY_MAGUS:
			{
				giveRags(member, 953, true);
				break;
			}
		}
	}
	
	/**
	 * Retail opens this quest only to a level 82 character who already finished Secret Mission.
	 * @param player the player to check
	 * @return {@code true} when the player meets both gates
	 */
	private static boolean canStart(Player player)
	{
		if (player.getLevel() < MIN_LEVEL)
		{
			return false;
		}
		
		final QuestState secretMission = player.getQuestState(Q10288_SecretMission.class.getSimpleName());
		return (secretMission != null) && secretMission.isCompleted();
	}
	
	/**
	 * Hands over one exchange tier, then takes the rags and confirms.
	 * @param player the player exchanging
	 * @param qs the player's quest state
	 * @param required the rag count this tier costs
	 * @return the page to show
	 */
	private String exchangeRags(Player player, QuestState qs, int required)
	{
		if (!qs.isCond(1) || (getQuestItemsCount(player, TATTERED_MONK_CLOTHES) < required))
		{
			return "32757-10.html";
		}
		
		// Retail builds the upper tiers out of the lower ones: 400 is 300 plus 100, 500 is 300 plus 200.
		if (required >= 300)
		{
			giveItems(player, 10373 + getRandom(9), 1);
			giveItems(player, 10397 + getRandom(9), 1);
			rewardScroll(player, 3);
		}
		
		if ((required == 100) || (required == 400))
		{
			if (getRandom(10) < 5)
			{
				giveWeapon(player, 438);
			}
			else
			{
				rewardScroll(player, 1);
			}
		}
		else if ((required == 200) || (required == 500))
		{
			giveWeapon(player, 549);
			rewardScroll(player, 2);
		}
		
		takeItems(player, TATTERED_MONK_CLOTHES, required);
		playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		return "32757-09.html";
	}
	
	/**
	 * Gives one weapon out of the two sets, the roll deciding which set.
	 * @param player the player to reward
	 * @param chance the odds out of 1000 of drawing from the first set
	 */
	private void giveWeapon(Player player, int chance)
	{
		giveItems(player, ((getRandom(1000) < chance) ? 10373 : 10397) + getRandom(9), 1);
	}
	
	/**
	 * Gives one enchant scroll, the tier deciding the odds.
	 * @param player the player to reward
	 * @param tier the exchange tier, 1 the poorest and 3 the richest
	 */
	private void rewardScroll(Player player, int tier)
	{
		final int scrollId;
		if (tier == 1)
		{
			final int chance = getRandom(100);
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
		}
		else if (tier == 2)
		{
			final int chance = getRandom(100);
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
		}
		else
		{
			final int chance = getRandom(1000);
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
		}
		
		giveItems(player, scrollId, 1);
	}
	
	/**
	 * Gives the rags to the already chosen party member.
	 * @param player the player to reward
	 * @param chance the reward chance out of 1000
	 * @param atLeastOne if {@code true} the mob always yields one rag and the chance decides a second
	 */
	private void giveRags(Player player, int chance, boolean atLeastOne)
	{
		final int count = ((getRandom(1000) < chance) ? 1 : 0) + (atLeastOne ? 1 : 0);
		if (count > 0)
		{
			giveItems(player, TATTERED_MONK_CLOTHES, count);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
