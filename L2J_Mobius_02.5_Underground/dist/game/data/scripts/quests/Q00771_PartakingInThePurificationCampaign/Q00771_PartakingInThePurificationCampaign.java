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
package quests.Q00771_PartakingInThePurificationCampaign;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Partaking in the Purification Campaign (771)
 * @author Altur
 */
public class Q00771_PartakingInThePurificationCampaign extends Quest
{
	// NPC
	private static final int ATRA = 32647;
	
	// Monsters
	private static final int MUCROKIAN_FANATIC = 22650;
	private static final int MUCROKIAN_ASCETIC = 22651;
	private static final int MUCROKIAN_SAVIOR = 22652;
	private static final int MUCROKIAN_PROPHET = 22653;
	private static final int CONTAMINATED_MUCROKIAN = 22654;
	private static final int AWAKENED_MUCROKIAN = 22655;
	
	// Items -- this branch's own ids (stats/items/36700-36799.xml: 36704 "Mucrokian Hide", 36705 "Quality Mucrokian Hide", flavor text on both explicitly names Apprentice Atra as the NPC to bring them to, and the sibling quest 770 already ships in this branch using the adjacent pair, 36702/36703, for the exact same item names). 14873/14874 also exist in this branch under the same item names ("Mucrokian Hide"/"Fallen Mucrokian Hide", stats/items/14800-14899.xml) but their own flavor text names Priestess Athenia (32643, the NPC for the already-implemented Q00239/Q00237 chain) as the turn-in instead of Atra; verified no script in this branch's quests/ references either id, so they are an unused, wrong-NPC duplicate pair, not this quest's items
	private static final int MUCROKIAN_HIDE = 36704;
	private static final int FALLEN_MUCROKIAN_HIDE = 36705; // counts double toward the trade-in value (off_771_block.txt lines 525, 748)
	private static final int RP_SEALED_DYNASTY_EARRING = 9985;
	private static final int RP_SEALED_DYNASTY_NECKLACE = 9986;
	private static final int RP_SEALED_DYNASTY_RING = 9987;
	private static final int RP_SEALED_DYNASTY_SIGIL = 10115;
	
	// Random Moirai recipe, one of nine (off_771_block.txt lines 636-663)
	private static final int[] MOIRAI_RECIPES =
	{
		15777, // Recipe: Sealed Moirai Circlet (60%)
		15780, // Recipe: Sealed Moirai Tunic (60%)
		15783, // Recipe: Sealed Moirai Stockings (60%)
		15786, // Recipe: Sealed Moirai Gloves (60%)
		15789, // Recipe: Sealed Moirai Shoes (60%)
		15790, // Recipe: Sealed Moirai Sigil (60%)
		15812, // Recipe: Sealed Moirai Ring (70%)
		15813, // Recipe: Sealed Moirai Earring (70%)
		15814 // Recipe: Sealed Moirai Necklace (70%)
	};
	
	// Random Moirai piece, five draws with repeats allowed, one of nine (off_771_block.txt lines 694-721)
	private static final int[] MOIRAI_PIECES =
	{
		15647, // Sealed Moirai Circlet Piece
		15650, // Sealed Moirai Tunic Piece
		15653, // Sealed Moirai Stockings Piece
		15656, // Sealed Moirai Gloves Piece
		15659, // Sealed Moirai Shoes Piece
		15692, // Sealed Moirai Sigil Piece
		15772, // Sealed Moirai Ring Gem
		15773, // Sealed Moirai Earring Gem
		15774 // Sealed Moirai Necklace Gem
	};
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int PIECES_DRAWN = 5;
	
	// Trade-in value thresholds (Mucrokian Hide count + Fallen Mucrokian Hide count * 2), q239 completed (off_771_block.txt lines 521-741)
	private static final int DISCOUNT_EARRING = 192;
	private static final int DISCOUNT_NECKLACE = 256;
	private static final int DISCOUNT_RING = 128;
	private static final int DISCOUNT_SIGIL = 206;
	private static final int DISCOUNT_RECIPE = 180;
	private static final int DISCOUNT_PIECES = 100;
	
	// Same six rewards, q239 not completed (off_771_block.txt lines 744-964)
	private static final int FULL_EARRING = 230;
	private static final int FULL_NECKLACE = 308;
	private static final int FULL_RING = 154;
	private static final int FULL_SIGIL = 248;
	private static final int FULL_RECIPE = 216;
	private static final int FULL_PIECES = 120;
	
	public Q00771_PartakingInThePurificationCampaign()
	{
		super(771);
		addStartNpc(ATRA);
		addTalkId(ATRA);
		addKillId(MUCROKIAN_FANATIC, MUCROKIAN_ASCETIC, MUCROKIAN_SAVIOR, MUCROKIAN_PROPHET, CONTAMINATED_MUCROKIAN, AWAKENED_MUCROKIAN);
		registerQuestItems(MUCROKIAN_HIDE, FALLEN_MUCROKIAN_HIDE);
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
			case "pro_agitator_q0309_05.htm":
			case "pro_agitator_q0309_06.htm":
			case "pro_agitator_q0309_07.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "pro_agitator_q0309_10.htm":
			{
				// Retail: ShowPage(talker, "pro_agitator_q0309_10.htm") from the reward-list "Back" button (off_771_block.txt lines 460, 472), same page and same gate onTalk uses below.
				if (qs.isStarted() && hasQuestItems(player, MUCROKIAN_HIDE))
				{
					htmltext = event;
				}
				break;
			}
			case "atra_greet":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "pro_agitator_q0309_03.htm" : "pro_agitator_q0309_04.htm";
				break;
			}
			case "quest_accept":
			{
				// Retail rechecks the level and the field-business faction lock (off_771_block.txt lines 347-359); on failure it shows nothing at all, same as here.
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || hasJoinedFieldBusiness(player))
				{
					break;
				}
				
				qs.startQuest();
				playSound(player, QuestSound.ITEMSOUND_QUEST_ACCEPT);
				htmltext = "pro_agitator_q0309_08.htm";
				break;
			}
			case "receive_reward":
			{
				if (!qs.isStarted() || !hasQuestItems(player, MUCROKIAN_HIDE))
				{
					break;
				}
				
				htmltext = isRedeemedDiscount(player) ? "pro_agitator_q0309_11.htm" : "pro_agitator_q0309_12.htm";
				break;
			}
			case "settle_now":
			{
				if (!qs.isStarted() || !hasQuestItems(player, MUCROKIAN_HIDE) || isRedeemedDiscount(player))
				{
					break;
				}
				
				htmltext = "pro_agitator_q0309_11a.htm";
				break;
			}
			case "continue_hunting":
			{
				if (qs.isStarted())
				{
					htmltext = "pro_agitator_q0309_13.htm";
				}
				break;
			}
			case "stop_quest":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (hasQuestItems(player, MUCROKIAN_HIDE))
				{
					htmltext = "pro_agitator_q0309_14.htm";
				}
				else
				{
					qs.exitQuest(QuestFinishType.REPEATABLE, true);
					htmltext = "pro_agitator_q0309_15.htm";
				}
				break;
			}
			case "quit_now":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(QuestFinishType.REPEATABLE, true);
					htmltext = "pro_agitator_q0309_16.htm";
				}
				break;
			}
			case "exchange_dynasty_earring":
			{
				htmltext = exchangeReward(player, qs, RP_SEALED_DYNASTY_EARRING, DISCOUNT_EARRING, FULL_EARRING);
				break;
			}
			case "exchange_dynasty_necklace":
			{
				htmltext = exchangeReward(player, qs, RP_SEALED_DYNASTY_NECKLACE, DISCOUNT_NECKLACE, FULL_NECKLACE);
				break;
			}
			case "exchange_dynasty_ring":
			{
				htmltext = exchangeReward(player, qs, RP_SEALED_DYNASTY_RING, DISCOUNT_RING, FULL_RING);
				break;
			}
			case "exchange_dynasty_sigil":
			{
				htmltext = exchangeReward(player, qs, RP_SEALED_DYNASTY_SIGIL, DISCOUNT_SIGIL, FULL_SIGIL);
				break;
			}
			case "exchange_moirai_recipe":
			{
				htmltext = exchangeRandomReward(player, qs, MOIRAI_RECIPES, 1, DISCOUNT_RECIPE, FULL_RECIPE);
				break;
			}
			case "exchange_moirai_pieces":
			{
				htmltext = exchangeRandomReward(player, qs, MOIRAI_PIECES, PIECES_DRAWN, DISCOUNT_PIECES, FULL_PIECES);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, -1, 1, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player target = qs.getPlayer();
		switch (npc.getId())
		{
			case MUCROKIAN_FANATIC:
			{
				dropHide(target, MUCROKIAN_HIDE, true, 218);
				break;
			}
			case MUCROKIAN_ASCETIC:
			{
				dropHide(target, MUCROKIAN_HIDE, true, 258);
				break;
			}
			case MUCROKIAN_SAVIOR:
			{
				dropHide(target, MUCROKIAN_HIDE, true, 248);
				break;
			}
			case MUCROKIAN_PROPHET:
			{
				dropHide(target, MUCROKIAN_HIDE, true, 290);
				break;
			}
			case CONTAMINATED_MUCROKIAN:
			{
				dropHide(target, FALLEN_MUCROKIAN_HIDE, true, 124);
				break;
			}
			case AWAKENED_MUCROKIAN:
			{
				// Unlike the other five, retail gives no guaranteed base hide here, only the chance roll (off_771_block.txt lines 2166-2193).
				dropHide(target, MUCROKIAN_HIDE, false, 220);
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = isDoingFieldBusiness(player) ? "pro_agitator_q0309_02.htm" : "pro_agitator_q0309_01.htm";
		}
		else if (qs.isStarted())
		{
			htmltext = hasQuestItems(player, MUCROKIAN_HIDE) ? "pro_agitator_q0309_10.htm" : "pro_agitator_q0309_09.htm";
		}
		
		return htmltext;
	}
	
	/**
	 * Grants the guaranteed-or-chance base hide and rolls the bonus hide, matching one MY_DYING case of off_771_block.txt.
	 * @param player the player credited with the kill
	 * @param itemId the hide item to grant
	 * @param guaranteedBase {@code true} to grant one hide unconditionally before rolling the bonus
	 * @param bonusChancePerMille the bonus roll, out of 1000
	 */
	private void dropHide(Player player, int itemId, boolean guaranteedBase, int bonusChancePerMille)
	{
		if (guaranteedBase)
		{
			giveItems(player, itemId, 1);
		}
		
		if (getRandom(1000) < bonusChancePerMille)
		{
			giveItems(player, itemId, 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	/**
	 * Trades hides for a fixed reward item, prioritizing Fallen Mucrokian Hide (double value) as retail does.
	 * @param player the trading player
	 * @param qs this quest's state, already confirmed non-null
	 * @param rewardItemId the item granted on success
	 * @param discountCost the value required with the q239 discount
	 * @param fullCost the value required without it
	 * @return the next page to show
	 */
	private String exchangeReward(Player player, QuestState qs, int rewardItemId, int discountCost, int fullCost)
	{
		if (!qs.isStarted())
		{
			return null;
		}
		
		final int cost = isRedeemedDiscount(player) ? discountCost : fullCost;
		if (getHideValue(player) < cost)
		{
			return "pro_agitator_q0309_21.htm";
		}
		
		payWithHides(player, cost);
		giveItems(player, rewardItemId, 1);
		return "pro_agitator_q0309_20.htm";
	}
	
	/**
	 * Trades hides for one or more random draws from a reward pool, prioritizing Fallen Mucrokian Hide as retail does.
	 * @param player the trading player
	 * @param qs this quest's state, already confirmed non-null
	 * @param pool the candidate item pool, one is drawn per iteration with repeats allowed
	 * @param draws how many items to draw
	 * @param discountCost the value required with the q239 discount
	 * @param fullCost the value required without it
	 * @return the next page to show
	 */
	private String exchangeRandomReward(Player player, QuestState qs, int[] pool, int draws, int discountCost, int fullCost)
	{
		if (!qs.isStarted())
		{
			return null;
		}
		
		final int cost = isRedeemedDiscount(player) ? discountCost : fullCost;
		if (getHideValue(player) < cost)
		{
			return "pro_agitator_q0309_21.htm";
		}
		
		payWithHides(player, cost);
		for (int i = 0; i < draws; i++)
		{
			giveItems(player, pool[getRandom(pool.length)], 1);
		}
		
		return "pro_agitator_q0309_20.htm";
	}
	
	/**
	 * Mucrokian Hide plus Fallen Mucrokian Hide counted twice, the trade-in currency off_771_block.txt computes at lines 525, 748 and throughout.
	 * @param player the player to total
	 * @return the combined hide value
	 */
	private static long getHideValue(Player player)
	{
		return getQuestItemsCount(player, MUCROKIAN_HIDE) + (getQuestItemsCount(player, FALLEN_MUCROKIAN_HIDE) * 2);
	}
	
	/**
	 * Spends Fallen Mucrokian Hide first (it is worth two), then Mucrokian Hide for the remainder, matching off_771_block.txt lines 531-540 and every reward branch after it.
	 * @param player the paying player
	 * @param cost the value to remove, always even in this quest's material
	 */
	private static void payWithHides(Player player, int cost)
	{
		final long fallenOwned = getQuestItemsCount(player, FALLEN_MUCROKIAN_HIDE);
		final long fallenNeeded = cost / 2;
		if (fallenOwned >= fallenNeeded)
		{
			takeItems(player, FALLEN_MUCROKIAN_HIDE, fallenNeeded);
		}
		else
		{
			final long remainder = cost - (fallenOwned * 2);
			takeItems(player, FALLEN_MUCROKIAN_HIDE, -1);
			takeItems(player, MUCROKIAN_HIDE, remainder);
		}
	}
	
	/**
	 * Retail: GetOneTimeQuestFlag(talker, @Wont_you_join_us) == 1, off_771_block.txt line 458. Wont_you_join_us is quest 239 (symbols_771.txt line 75); its own onTalk marks it complete with exitQuest(false, true), a persistent state, so isCompleted() is a faithful read. Verified against this branch's own Q00239_WontYouJoinUs.java (NPC 32643, same exitQuest(false, true) pattern).
	 * @param player the player to check
	 * @return {@code true} once the player has completed Won't You Join Us (239)
	 */
	private static boolean isRedeemedDiscount(Player player)
	{
		final QuestState q239 = player.getQuestState("Q00239_WontYouJoinUs");
		return (q239 != null) && q239.isCompleted();
	}
	
	/**
	 * Retail: HaveMemo(talker, @improving_field_of_reeds) == 1, off_771_block.txt lines 54, 65 (improving_field_of_reeds is quest 308 / Mobius 770, symbols_771.txt line 72). Q00770 already ships in this branch's own delivery (verified: quests/Q00770_MaintainingTheFieldBusiness/Q00770_MaintainingTheFieldBusiness.java), looked up by name so this class keeps compiling even if the two are packaged separately.
	 * @param player the player to check
	 * @return {@code true} while the player is actively running Maintaining the Field Business (770)
	 */
	private static boolean isDoingFieldBusiness(Player player)
	{
		final QuestState q770 = player.getQuestState("Q00770_MaintainingTheFieldBusiness");
		return (q770 != null) && q770.isStarted();
	}
	
	/**
	 * Retail: GetOneTimeQuestFlag(talker, @improving_field_of_reeds) == 1, off_771_block.txt line 349 (the SetMemo/quest_accept guard) -- a persistent one-time flag, distinct from the "currently active" HaveMemo check isDoingFieldBusiness() uses above (cross-checked against Q00770's own off_770_block.txt lines 313-397, which reads @participate_in_the_movement the same two ways). Approximated here as "has ever completed 770" via QuestState#isCompleted(). This branch's own Q00770_MaintainingTheFieldBusiness.java exits via QuestFinishType.REPEATABLE (state deleted on quit, never marked COMPLETED, verified in its source), so this currently never returns true -- a real cross-quest gap between the two siblings, not invented, left for whoever gives 770/771 a shared persistent flag.
	 * @param player the player to check
	 * @return {@code true} once the player has completed Maintaining the Field Business (770)
	 */
	private static boolean hasJoinedFieldBusiness(Player player)
	{
		final QuestState q770 = player.getQuestState("Q00770_MaintainingTheFieldBusiness");
		return (q770 != null) && q770.isCompleted();
	}
}
