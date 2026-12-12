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
package quests.Q00336_CoinsOfMagic;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Coins of Magic (336)
 * @author Mobius
 */
public class Q00336_CoinsOfMagic extends Quest
{
	// NPCs
	private static final int PANO = 30078;
	private static final int COLLOB = 30092;
	private static final int RALFORD = 30165;
	private static final int HAGGER = 30183;
	private static final int STAN = 30200;
	private static final int SORINT = 30232;
	private static final int LORAIN = 30673;
	private static final int DUNING = 30688;
	private static final int PAGE = 30696;
	private static final int BERNARD = 30702;
	private static final int FERRIS = 30847;
	
	// Monsters
	private static final int HEADLESS_KNIGHT = 20146;
	private static final int OEL_MAHUM = 20161;
	private static final int SHACKLE = 20235;
	private static final int ROYAL_CAVE_SERVANT = 20240;
	private static final int MALRUK_SUCCUBUS_TUREN = 20245;
	private static final int TIMAK_ORC = 20583;
	private static final int TIMAK_ORC_ARCHER = 20584;
	private static final int TIMAK_ORC_SOLDIER = 20585;
	private static final int TIMAK_ORC_SHAMAN = 20587;
	private static final int FORMOR = 20568;
	private static final int FORMOR_ELDER = 20569;
	private static final int TARLK_BUGBEAR_HIGH_WARRIOR = 20572;
	private static final int OEL_MAHUM_WARRIOR = 20575;
	private static final int LAKIN = 20604;
	private static final int HARIT_LIZARDMAN_SHAMAN = 20644;
	private static final int HARIT_LIZARDMAN_MATRIARCH = 20645;
	private static final int HATAR_HANISHEE = 20663;
	private static final int TORTURED_UNDEAD = 20678;
	private static final int VANOR_SILENOS_SHAMAN = 20685;
	
	// Quest items
	private static final int COIN_DIAGRAM = 3811;
	private static final int KALDIS_COIN = 3812;
	private static final int MEMBERSHIP_1 = 3813;
	private static final int MEMBERSHIP_2 = 3814;
	private static final int MEMBERSHIP_3 = 3815;
	
	// Coins
	private static final int BLOOD_MEDUSA = 3472;
	private static final int BLOOD_WEREWOLF = 3473;
	private static final int BLOOD_BASILISK = 3474;
	private static final int BLOOD_DREVANUL = 3475;
	private static final int BLOOD_SUCCUBUS = 3476;
	private static final int BLOOD_DRAGON = 3477;
	private static final int BERETH_BLOOD_DRAGON = 3478;
	private static final int MANAK_BLOOD_WEREWOLF = 3479;
	private static final int NIA_BLOOD_MEDUSA = 3480;
	private static final int GOLD_DRAGON = 3481;
	private static final int GOLD_WYVERN = 3482;
	private static final int GOLD_KNIGHT = 3483;
	private static final int GOLD_GIANT = 3484;
	private static final int GOLD_DRAKE = 3485;
	private static final int GOLD_WYRM = 3486;
	private static final int BERETH_GOLD_DRAGON = 3487;
	private static final int MANAK_GOLD_GIANT = 3488;
	private static final int NIA_GOLD_WYVERN = 3489;
	private static final int SILVER_UNICORN = 3490;
	private static final int SILVER_FAIRY = 3491;
	private static final int SILVER_DRYAD = 3492;
	private static final int SILVER_DRAGON = 3493;
	private static final int SILVER_GOLEM = 3494;
	private static final int SILVER_UNDINE = 3495;
	private static final int BERETH_SILVER_DRAGON = 3496;
	private static final int MANAK_SILVER_DRYAD = 3497;
	private static final int NIA_SILVER_FAIRY = 3498;
	
	// Prizes
	private static final int POLEAXE = 95;
	private static final int SWORD_OF_LIMIT = 132;
	private static final int INFERNO_STAFF = 198;
	private static final int WOLVERINE_NEEDLE = 230;
	private static final int KNIGHT_SHIELD = 632;
	private static final int MOONSTONE_EARRING = 852;
	private static final int EARRING_OF_PROTECTION = 853;
	private static final int RING_OF_PROTECTION = 884;
	private static final int NECKLACE_OF_PROTECTION = 916;
	private static final int SHINING_CIRCLET = 1149;
	private static final int BOOTS_OF_SEAL = 2433;
	private static final int DWARVEN_CHAIN_GLOVES = 2456;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	
	// The six coins a member has to gather before Sorint raises them one grade.
	private static final int[] GRADE_3_COINS =
	{
		BLOOD_WEREWOLF,
		BLOOD_DREVANUL,
		GOLD_KNIGHT,
		GOLD_DRAKE,
		SILVER_FAIRY,
		SILVER_GOLEM
	};
	private static final int[] GRADE_2_COINS =
	{
		BLOOD_BASILISK,
		BLOOD_SUCCUBUS,
		GOLD_GIANT,
		GOLD_WYRM,
		SILVER_DRYAD,
		SILVER_UNDINE
	};
	
	// Coin sets Sorint asks for in exchange for each prize, as item id and count pairs.
	private static final int[] INFERNO_STAFF_COST =
	{
		BERETH_BLOOD_DRAGON,
		1,
		GOLD_DRAGON,
		2,
		SILVER_UNDINE,
		2
	};
	private static final int[] WOLVERINE_NEEDLE_COST =
	{
		BERETH_SILVER_DRAGON,
		1,
		MANAK_BLOOD_WEREWOLF,
		2,
		MANAK_SILVER_DRYAD,
		1
	};
	private static final int[] POLEAXE_COST =
	{
		BERETH_SILVER_DRAGON,
		1,
		BLOOD_DRAGON,
		2,
		SILVER_DRAGON,
		2
	};
	private static final int[] SWORD_OF_LIMIT_COST =
	{
		BERETH_BLOOD_DRAGON,
		1,
		BERETH_SILVER_DRAGON,
		1,
		BERETH_GOLD_DRAGON,
		1
	};
	private static final int[] BOOTS_OF_SEAL_COST =
	{
		BLOOD_BASILISK,
		1,
		SILVER_UNDINE,
		1
	};
	private static final int[] KNIGHT_SHIELD_COST =
	{
		GOLD_WYRM,
		1,
		BLOOD_SUCCUBUS,
		1,
		NIA_SILVER_FAIRY,
		1
	};
	private static final int[] DWARVEN_CHAIN_GLOVES_COST =
	{
		GOLD_GIANT,
		1,
		SILVER_DRYAD,
		1,
		NIA_GOLD_WYVERN,
		1
	};
	private static final int[] SHINING_CIRCLET_COST =
	{
		MANAK_BLOOD_WEREWOLF,
		1,
		MANAK_GOLD_GIANT,
		1,
		MANAK_SILVER_DRYAD,
		1
	};
	private static final int[] MOONSTONE_EARRING_COST =
	{
		NIA_BLOOD_MEDUSA,
		1,
		BLOOD_WEREWOLF,
		6,
		SILVER_GOLEM,
		6
	};
	private static final int[] EARRING_OF_PROTECTION_COST =
	{
		NIA_GOLD_WYVERN,
		1,
		BLOOD_DREVANUL,
		8,
		SILVER_FAIRY,
		7
	};
	private static final int[] RING_OF_PROTECTION_COST =
	{
		NIA_SILVER_FAIRY,
		1,
		GOLD_KNIGHT,
		5,
		GOLD_DRAKE,
		4
	};
	private static final int[] NECKLACE_OF_PROTECTION_COST =
	{
		NIA_BLOOD_MEDUSA,
		3,
		NIA_GOLD_WYVERN,
		4,
		NIA_SILVER_FAIRY,
		3
	};
	
	public Q00336_CoinsOfMagic()
	{
		super(336, "Coins of Magic");
		registerQuestItems(COIN_DIAGRAM, KALDIS_COIN, MEMBERSHIP_1, MEMBERSHIP_2, MEMBERSHIP_3);
		addStartNpc(SORINT);
		addTalkId(SORINT, BERNARD, PAGE, HAGGER, STAN, RALFORD, FERRIS, COLLOB, PANO, DUNING, LORAIN);
		addKillId(HEADLESS_KNIGHT, OEL_MAHUM, SHACKLE, ROYAL_CAVE_SERVANT, MALRUK_SUCCUBUS_TUREN, TIMAK_ORC, TIMAK_ORC_ARCHER, TIMAK_ORC_SOLDIER, TIMAK_ORC_SHAMAN, FORMOR, FORMOR_ELDER, TARLK_BUGBEAR_HIGH_WARRIOR, OEL_MAHUM_WARRIOR, LAKIN, HARIT_LIZARDMAN_SHAMAN, HARIT_LIZARDMAN_MATRIARCH, HATAR_HANISHEE, TORTURED_UNDEAD, VANOR_SILENOS_SHAMAN);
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
			case "30232-03.htm":
			case "30232-08.htm":
			case "30232-09.htm":
			case "30232-18.htm":
			case "30232-19.htm":
			case "30232-19a.htm":
			case "30232-19b.htm":
			case "30232-19c.htm":
			case "30232-19d.htm":
			case "30232-20.htm":
			case "30232-20a.htm":
			case "30232-20b.htm":
			case "30232-20c.htm":
			case "30232-20d.htm":
			case "30232-21.htm":
			case "30232-21a.htm":
			case "30232-21b.htm":
			case "30232-21c.htm":
			case "30232-21d.htm":
			case "30232-22.htm":
			case "30232-23.htm":
			case "30702-02.htm":
			case "30702-06.htm":
			{
				return event;
			}
			case "30232-05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, COIN_DIAGRAM, 1);
				return event;
			}
			case "30232-04.htm":
			{
				return qs.isCreated() ? event : null;
			}
			case "30232-18a.htm":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				qs.exitQuest(true);
				playSound(player, QuestSound.ITEMSOUND_QUEST_GIVEUP);
				return event;
			}
			case "30702-03.htm":
			case "30702-04.htm":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2, true);
				return event;
			}
			case "raise":
			{
				return promote(player);
			}
			case "trade20":
			{
				return trade(player, INFERNO_STAFF, INFERNO_STAFF_COST);
			}
			case "trade21":
			{
				return trade(player, WOLVERINE_NEEDLE, WOLVERINE_NEEDLE_COST);
			}
			case "trade22":
			{
				return trade(player, POLEAXE, POLEAXE_COST);
			}
			case "trade23":
			{
				return trade(player, SWORD_OF_LIMIT, SWORD_OF_LIMIT_COST);
			}
			case "trade24":
			{
				return trade(player, BOOTS_OF_SEAL, BOOTS_OF_SEAL_COST);
			}
			case "trade25":
			{
				return trade(player, KNIGHT_SHIELD, KNIGHT_SHIELD_COST);
			}
			case "trade26":
			{
				return trade(player, DWARVEN_CHAIN_GLOVES, DWARVEN_CHAIN_GLOVES_COST);
			}
			case "trade27":
			{
				return trade(player, SHINING_CIRCLET, SHINING_CIRCLET_COST);
			}
			case "trade28":
			{
				return trade(player, MOONSTONE_EARRING, MOONSTONE_EARRING_COST);
			}
			case "trade29":
			{
				return trade(player, EARRING_OF_PROTECTION, EARRING_OF_PROTECTION_COST);
			}
			case "trade30":
			{
				return trade(player, RING_OF_PROTECTION, RING_OF_PROTECTION_COST);
			}
			case "trade31":
			{
				return trade(player, NECKLACE_OF_PROTECTION, NECKLACE_OF_PROTECTION_COST);
			}
			default:
			{
				return null;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		if (qs.isCreated())
		{
			return npcId == SORINT ? (player.getLevel() < MIN_LEVEL ? "30232-01.htm" : "30232-02.htm") : getNoQuestMsg(player);
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final int grade = getGrade(player);
		switch (npcId)
		{
			case SORINT:
			{
				if (hasQuestItems(player, COIN_DIAGRAM))
				{
					if (!hasQuestItems(player, KALDIS_COIN))
					{
						return "30232-06.htm";
					}
					
					takeItems(player, COIN_DIAGRAM, -1);
					takeItems(player, KALDIS_COIN, -1);
					giveItems(player, MEMBERSHIP_3, 1);
					qs.setCond(3, true);
					return "30232-07.htm";
				}
				
				switch (grade)
				{
					case 3:
					{
						return "30232-10.htm";
					}
					case 2:
					{
						return "30232-11.htm";
					}
					case 1:
					{
						return "30232-12.htm";
					}
					default:
					{
						return getNoQuestMsg(player);
					}
				}
			}
			case BERNARD:
			{
				if (qs.isCond(1) && hasQuestItems(player, COIN_DIAGRAM))
				{
					return "30702-01.htm";
				}
				
				if (grade > 0)
				{
					return "30702-05.htm";
				}
				
				return qs.isCond(2) ? "30702-02a.htm" : getNoQuestMsg(player);
			}
			case PAGE:
			case LORAIN:
			case HAGGER:
			{
				// The three grade 3 traders deal with every member.
				return grade > 0 ? npcId + "-01.htm" : getNoQuestMsg(player);
			}
			case RALFORD:
			case STAN:
			case DUNING:
			{
				if (grade == 0)
				{
					return getNoQuestMsg(player);
				}
				
				return grade <= 2 ? npcId + "-01.htm" : npcId + "-54.htm";
			}
			case FERRIS:
			case COLLOB:
			case PANO:
			{
				if (grade == 0)
				{
					return getNoQuestMsg(player);
				}
				
				return grade == 1 ? npcId + "-01.htm" : npcId + "-54.htm";
			}
			default:
			{
				return getNoQuestMsg(player);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		switch (npc.getId())
		{
			case HARIT_LIZARDMAN_MATRIARCH:
			case HARIT_LIZARDMAN_SHAMAN:
			{
				if (qs.isCond(2) && !hasQuestItems(killer, KALDIS_COIN) && (getRandom(2) == 1))
				{
					giveItems(killer, KALDIS_COIN, 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			case TIMAK_ORC:
			case TIMAK_ORC_ARCHER:
			case TIMAK_ORC_SOLDIER:
			case LAKIN:
			case TORTURED_UNDEAD:
			case HATAR_HANISHEE:
			{
				dropCoin(qs, killer, BLOOD_MEDUSA);
				break;
			}
			case TIMAK_ORC_SHAMAN:
			case SHACKLE:
			case HEADLESS_KNIGHT:
			case ROYAL_CAVE_SERVANT:
			case MALRUK_SUCCUBUS_TUREN:
			{
				dropCoin(qs, killer, GOLD_WYVERN);
				break;
			}
			case FORMOR:
			case FORMOR_ELDER:
			case VANOR_SILENOS_SHAMAN:
			case TARLK_BUGBEAR_HIGH_WARRIOR:
			case OEL_MAHUM:
			case OEL_MAHUM_WARRIOR:
			{
				dropCoin(qs, killer, SILVER_UNICORN);
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * Drops one basic coin for a guild member. Retail pays the same one in ten on every coin monster.
	 * @param qs the quest state of the killer
	 * @param player the killer
	 * @param itemId the coin this monster carries
	 */
	private void dropCoin(QuestState qs, Player player, int itemId)
	{
		if (!qs.isCond(3) || (getRandom(10) >= 1))
		{
			return;
		}
		
		giveItems(player, itemId, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	/**
	 * Reads the membership grade off the card the player carries.
	 * @param player the talking player
	 * @return 1, 2 or 3 for a member, 0 for somebody who has not joined yet
	 */
	private int getGrade(Player player)
	{
		if (hasQuestItems(player, MEMBERSHIP_1))
		{
			return 1;
		}
		
		if (hasQuestItems(player, MEMBERSHIP_2))
		{
			return 2;
		}
		
		return hasQuestItems(player, MEMBERSHIP_3) ? 3 : 0;
	}
	
	/**
	 * Trades a full set of six coins for the next membership card up.
	 * @param player the talking player
	 * @return the page Sorint answers with
	 */
	private String promote(Player player)
	{
		final int grade = getGrade(player);
		if (grade == 1)
		{
			return "30232-15.htm";
		}
		
		if (grade == 0)
		{
			return null;
		}
		
		final int[] coins = grade == 3 ? GRADE_3_COINS : GRADE_2_COINS;
		for (int coin : coins)
		{
			if (!hasQuestItems(player, coin))
			{
				return grade == 3 ? "30232-13.htm" : "30232-14.htm";
			}
		}
		
		for (int coin : coins)
		{
			takeItems(player, coin, 1);
		}
		
		takeItems(player, grade == 3 ? MEMBERSHIP_3 : MEMBERSHIP_2, -1);
		giveItems(player, grade == 3 ? MEMBERSHIP_2 : MEMBERSHIP_1, 1);
		return grade == 3 ? "30232-16.htm" : "30232-17.htm";
	}
	
	/**
	 * Trades a set of coins for one of Sorint's prize items.
	 * @param player the talking player
	 * @param rewardId the prize asked for
	 * @param cost coin id and count pairs the prize is worth
	 * @return the page Sorint answers with
	 */
	private String trade(Player player, int rewardId, int[] cost)
	{
		for (int i = 0; i < cost.length; i += 2)
		{
			if (getQuestItemsCount(player, cost[i]) < cost[i + 1])
			{
				return "30232-24.htm";
			}
		}
		
		for (int i = 0; i < cost.length; i += 2)
		{
			takeItems(player, cost[i], cost[i + 1]);
		}
		
		giveItems(player, rewardId, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		return "30232-24a.htm";
	}
}
