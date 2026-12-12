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
package quests.Q00770_MaintainingTheFieldBusiness;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00238_SuccessFailureOfBusiness.Q00238_SuccessFailureOfBusiness;

/**
 * Maintaining the Field Business (770)
 * @author Altur
 */
public class Q00770_MaintainingTheFieldBusiness extends Quest
{
	// NPC
	private static final int KATENSA = 32646;
	
	// Monsters
	private static final int MURCROKIAN_FANATIC = 22650;
	private static final int MURCROKIAN_ASCETIC = 22651;
	private static final int MURCROKIAN_SAVIOR = 22652;
	private static final int MURCROKIAN_PREACHER = 22653; // npcs/22600-22699.xml: "Mucrokian Preacher" in this branch's own data (Ertheia's data names the same id "Prophet" instead; the delivered quest text says "Preacher" either way, verified against off_770_block.txt/retail).
	private static final int MURCROKIAN_CORRUPTED = 22654;
	private static final int MURCROKIAN_AWAKENED = 22655;
	
	// Items
	private static final int MURCROKIAN_HIDE = 36702;
	private static final int QUALITY_MURCROKIAN_HIDE = 36703;
	
	// Reward recipes (Dynasty, single fixed item)
	private static final int DYNASTY_EARRING_RECIPE = 9985;
	private static final int DYNASTY_NECKLACE_RECIPE = 9986;
	private static final int DYNASTY_RING_RECIPE = 9987;
	private static final int DYNASTY_SIGIL_RECIPE = 10115;
	
	// Reward recipes (Moirai, one random full ingredient item out of the nine)
	private static final int[] MOIRAI_FULL_RECIPES =
	{
		15777, // Circlet
		15780, // Tunic
		15783, // Stockings
		15786, // Gloves
		15789, // Shoes
		15790, // Sigil
		15812, // Ring
		15813, // Earring
		15814, // Necklace
	};
	
	// Reward recipes (Moirai, five random pieces out of the nine, repeats allowed)
	private static final int[] MOIRAI_PIECE_RECIPES =
	{
		15647, // Circlet piece
		15650, // Tunic piece
		15653, // Stockings piece
		15656, // Gloves piece
		15659, // Shoes piece
		15692, // Sigil piece
		15772, // Ring gem
		15773, // Earring gem
		15774, // Necklace gem
	};
	
	// Hide cost thresholds (Quality Mucrokian Hide counts double), preferred rate: player has completed Q00238
	private static final int TIER_EARRING_PREFERRED = 192;
	private static final int TIER_NECKLACE_PREFERRED = 256;
	private static final int TIER_RING_PREFERRED = 128;
	private static final int TIER_SIGIL_PREFERRED = 206;
	private static final int TIER_FULL_RECIPE_PREFERRED = 180;
	private static final int TIER_PIECES_PREFERRED = 100;
	
	// Hide cost thresholds, standard rate: player has not completed Q00238
	private static final int TIER_EARRING_STANDARD = 230;
	private static final int TIER_NECKLACE_STANDARD = 308;
	private static final int TIER_RING_STANDARD = 154;
	private static final int TIER_SIGIL_STANDARD = 248;
	private static final int TIER_FULL_RECIPE_STANDARD = 216;
	private static final int TIER_PIECES_STANDARD = 120;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int PIECES_DRAW_COUNT = 5;
	
	// Quest 771 (Partaking in the Purification Campaign) is mutually exclusive with this quest.
	// It is delivered in this branch too, at quests/Q00771_PartakingInThePurificationCampaign.
	// Looked up by name instead of imported, so delivery order between the two files never breaks compilation.
	// Quest 771 uses the same name-lookup convention for its own reference back here.
	// The source uses an "active now" check (HaveMemo) for the dialogue routing.
	// The accept guard instead uses a persistent "one-time flag" (GetOneTimeQuestFlag).
	// Both are simplified here to "currently active" (QuestState#isStarted()), matching 771's own approximation.
	private static final String RIVAL_QUEST_NAME = "Q00771_PartakingInThePurificationCampaign";
	
	public Q00770_MaintainingTheFieldBusiness()
	{
		super(770);
		addStartNpc(KATENSA);
		addTalkId(KATENSA);
		addKillId(MURCROKIAN_FANATIC, MURCROKIAN_ASCETIC, MURCROKIAN_SAVIOR, MURCROKIAN_PREACHER, MURCROKIAN_CORRUPTED, MURCROKIAN_AWAKENED);
		registerQuestItems(MURCROKIAN_HIDE, QUALITY_MURCROKIAN_HIDE);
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
			case "listen":
			{
				if (qs.isCreated() && !isOnRivalQuest(player))
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "contract_worker_q0770_03.htm" : "contract_worker_q0770_04.htm";
				}
				break;
			}
			case "consider":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && !isOnRivalQuest(player))
				{
					htmltext = "contract_worker_q0770_06.htm";
				}
				break;
			}
			case "quest_accept":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && !isOnRivalQuest(player))
				{
					qs.startQuest();
					qs.setCond(1, true);
					playSound(player, QuestSound.ITEMSOUND_QUEST_ACCEPT);
					htmltext = "contract_worker_q0770_08.htm";
				}
				break;
			}
			case "show_proof":
			{
				if (qs.isStarted() && hasAtLeastOneQuestItem(player, MURCROKIAN_HIDE, QUALITY_MURCROKIAN_HIDE))
				{
					htmltext = hasCompletedFateOfBusiness(player) ? "contract_worker_q0770_11.htm" : "contract_worker_q0770_12.htm";
				}
				break;
			}
			case "claim_now":
			{
				if (qs.isStarted() && hasAtLeastOneQuestItem(player, MURCROKIAN_HIDE, QUALITY_MURCROKIAN_HIDE) && !hasCompletedFateOfBusiness(player))
				{
					htmltext = "contract_worker_q0770_11a.htm";
				}
				break;
			}
			case "contract_worker_q0770_10.htm":
			{
				// "Back" link from pages 11 and 11a.
				if (qs.isStarted())
				{
					htmltext = event;
				}
				break;
			}
			case "continue_hunting":
			{
				if (qs.isStarted())
				{
					htmltext = "contract_worker_q0770_13.htm";
				}
				break;
			}
			case "stop_hunting":
			{
				if (qs.isStarted())
				{
					if (hasAtLeastOneQuestItem(player, MURCROKIAN_HIDE, QUALITY_MURCROKIAN_HIDE))
					{
						htmltext = "contract_worker_q0770_14.htm";
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
						qs.exitQuest(QuestFinishType.REPEATABLE, true);
						htmltext = "contract_worker_q0770_15.htm";
					}
				}
				break;
			}
			case "finish":
			{
				if (qs.isStarted())
				{
					playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
					qs.exitQuest(QuestFinishType.REPEATABLE, true);
					htmltext = "contract_worker_q0770_16.htm";
				}
				break;
			}
			
			// The following twelve exchange tiers are all sourced from the .ai block.
			// Thresholds and item ids are verified against this branch's own data/stats/items.
			// In retail all twelve sit behind a "Check reward list" screen (bypass ask=-303).
			// That screen is a client-only widget with no server-side page of its own.
			// Pages 11 and 11a expose all twelve as explicit buttons instead of that widget.
			// Quest 771 shares this same reward pool in the source and uses the same adaptation in its own delivery in this branch (see RIVAL_QUEST_NAME above).
			case "exchange_earring_preferred":
			{
				if (qs.isStarted() && hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_EARRING_PREFERRED, DYNASTY_EARRING_RECIPE);
				}
				break;
			}
			case "exchange_necklace_preferred":
			{
				if (qs.isStarted() && hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_NECKLACE_PREFERRED, DYNASTY_NECKLACE_RECIPE);
				}
				break;
			}
			case "exchange_ring_preferred":
			{
				if (qs.isStarted() && hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_RING_PREFERRED, DYNASTY_RING_RECIPE);
				}
				break;
			}
			case "exchange_sigil_preferred":
			{
				if (qs.isStarted() && hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_SIGIL_PREFERRED, DYNASTY_SIGIL_RECIPE);
				}
				break;
			}
			case "exchange_full_recipe_preferred":
			{
				if (qs.isStarted() && hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForRandomItem(player, TIER_FULL_RECIPE_PREFERRED, MOIRAI_FULL_RECIPES);
				}
				break;
			}
			case "exchange_pieces_preferred":
			{
				if (qs.isStarted() && hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForRandomPieces(player, TIER_PIECES_PREFERRED, MOIRAI_PIECE_RECIPES);
				}
				break;
			}
			case "exchange_earring_standard":
			{
				if (qs.isStarted() && !hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_EARRING_STANDARD, DYNASTY_EARRING_RECIPE);
				}
				break;
			}
			case "exchange_necklace_standard":
			{
				if (qs.isStarted() && !hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_NECKLACE_STANDARD, DYNASTY_NECKLACE_RECIPE);
				}
				break;
			}
			case "exchange_ring_standard":
			{
				if (qs.isStarted() && !hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_RING_STANDARD, DYNASTY_RING_RECIPE);
				}
				break;
			}
			case "exchange_sigil_standard":
			{
				if (qs.isStarted() && !hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForFixedItem(player, TIER_SIGIL_STANDARD, DYNASTY_SIGIL_RECIPE);
				}
				break;
			}
			case "exchange_full_recipe_standard":
			{
				if (qs.isStarted() && !hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForRandomItem(player, TIER_FULL_RECIPE_STANDARD, MOIRAI_FULL_RECIPES);
				}
				break;
			}
			case "exchange_pieces_standard":
			{
				if (qs.isStarted() && !hasCompletedFateOfBusiness(player))
				{
					htmltext = exchangeForRandomPieces(player, TIER_PIECES_STANDARD, MOIRAI_PIECE_RECIPES);
				}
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
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		String htmltext = getNoQuestMsg(talker);
		if (qs.isCreated())
		{
			htmltext = isOnRivalQuest(talker) ? "contract_worker_q0770_02.htm" : "contract_worker_q0770_01.htm";
		}
		else if (qs.isStarted())
		{
			htmltext = hasAtLeastOneQuestItem(talker, MURCROKIAN_HIDE, QUALITY_MURCROKIAN_HIDE) ? "contract_worker_q0770_10.htm" : "contract_worker_q0770_09.htm";
		}
		
		return htmltext;
	}
	
	// Retail also grants a bonus hide per hit while the target carries a specific herb effect.
	// The source checks it via GetAbnormalLevel and Skill_GetAbnormalType against a symbol named s_primal_herb1.
	// No skill or effect by that name exists in this branch's data.
	// The raw pack ids for it are also inconsistent between packs, as documented in symbols_770.txt.
	// That per-hit bonus is intentionally left out here; only the on-kill rewards below are implemented.
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(killer, 1);
		if (partyMember == null)
		{
			return;
		}
		
		switch (npc.getId())
		{
			case MURCROKIAN_FANATIC:
			{
				giveHideWithBonus(partyMember, MURCROKIAN_HIDE, 218);
				break;
			}
			case MURCROKIAN_ASCETIC:
			{
				giveHideWithBonus(partyMember, MURCROKIAN_HIDE, 258);
				break;
			}
			case MURCROKIAN_SAVIOR:
			{
				giveHideWithBonus(partyMember, MURCROKIAN_HIDE, 248);
				break;
			}
			case MURCROKIAN_PREACHER:
			{
				giveHideWithBonus(partyMember, MURCROKIAN_HIDE, 290);
				break;
			}
			case MURCROKIAN_CORRUPTED:
			{
				// Unlike the other five, the corrupted variant has no guaranteed drop on kill in the source.
				// Only the chance roll below applies here.
				if (getRandom(1000) < 220)
				{
					giveItems(partyMember, MURCROKIAN_HIDE, 1);
					playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				break;
			}
			case MURCROKIAN_AWAKENED:
			{
				giveHideWithBonus(partyMember, QUALITY_MURCROKIAN_HIDE, 124);
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * Grants one guaranteed hide, plus a chance at a second one.
	 * @param partyMember the player to reward
	 * @param itemId the hide item to give
	 * @param bonusChancePerMille the chance, out of 1000, of the second hide
	 */
	private void giveHideWithBonus(Player partyMember, int itemId, int bonusChancePerMille)
	{
		giveItems(partyMember, itemId, 1);
		if (getRandom(1000) < bonusChancePerMille)
		{
			giveItems(partyMember, itemId, 1);
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	/**
	 * Consumes hides for a single fixed reward item.
	 * @param talker the player trading hides in
	 * @param threshold the hide cost, in Mucrokian Hide units (Quality Mucrokian Hide counts double)
	 * @param rewardItem the item to give
	 * @return the resulting page name
	 */
	private String exchangeForFixedItem(Player talker, int threshold, int rewardItem)
	{
		if (!hasEnoughHides(talker, threshold))
		{
			return "contract_worker_q0770_21.htm";
		}
		
		takeHides(talker, threshold);
		giveItems(talker, rewardItem, 1);
		return "contract_worker_q0770_20.htm";
	}
	
	/**
	 * Consumes hides for one random reward item out of the given pool.
	 * @param talker the player trading hides in
	 * @param threshold the hide cost, in Mucrokian Hide units (Quality Mucrokian Hide counts double)
	 * @param pool the possible reward items
	 * @return the resulting page name
	 */
	private String exchangeForRandomItem(Player talker, int threshold, int[] pool)
	{
		if (!hasEnoughHides(talker, threshold))
		{
			return "contract_worker_q0770_21.htm";
		}
		
		takeHides(talker, threshold);
		giveItems(talker, getRandomEntry(pool), 1);
		return "contract_worker_q0770_20.htm";
	}
	
	/**
	 * Consumes hides for five random reward items out of the given pool, repeats allowed.
	 * @param talker the player trading hides in
	 * @param threshold the hide cost, in Mucrokian Hide units (Quality Mucrokian Hide counts double)
	 * @param pool the possible reward items
	 * @return the resulting page name
	 */
	private String exchangeForRandomPieces(Player talker, int threshold, int[] pool)
	{
		if (!hasEnoughHides(talker, threshold))
		{
			return "contract_worker_q0770_21.htm";
		}
		
		takeHides(talker, threshold);
		for (int i = 0; i < PIECES_DRAW_COUNT; i++)
		{
			giveItems(talker, getRandomEntry(pool), 1);
		}
		
		return "contract_worker_q0770_20.htm";
	}
	
	/**
	 * Checks whether the player's hides meet the threshold, with Quality Mucrokian Hide counting double.
	 * @param talker the player to check
	 * @param threshold the hide cost, in Mucrokian Hide units
	 * @return {@code true} if the player has enough
	 */
	private boolean hasEnoughHides(Player talker, int threshold)
	{
		return (getQuestItemsCount(talker, MURCROKIAN_HIDE) + (getQuestItemsCount(talker, QUALITY_MURCROKIAN_HIDE) * 2)) >= threshold;
	}
	
	/**
	 * Takes the hides for a purchase, spending Quality Mucrokian Hide first (it counts double).
	 * @param talker the player to take hides from
	 * @param threshold the hide cost, in Mucrokian Hide units
	 */
	private void takeHides(Player talker, int threshold)
	{
		final long qualityCount = getQuestItemsCount(talker, QUALITY_MURCROKIAN_HIDE);
		final long qualityNeeded = threshold / 2;
		if (qualityCount >= qualityNeeded)
		{
			takeItems(talker, QUALITY_MURCROKIAN_HIDE, qualityNeeded);
		}
		else
		{
			final long remaining = threshold - (qualityCount * 2);
			takeItems(talker, QUALITY_MURCROKIAN_HIDE, qualityCount);
			takeItems(talker, MURCROKIAN_HIDE, remaining);
		}
	}
	
	private boolean hasCompletedFateOfBusiness(Player player)
	{
		final QuestState qs238 = player.getQuestState(Q00238_SuccessFailureOfBusiness.class.getSimpleName());
		return (qs238 != null) && qs238.isCompleted();
	}
	
	private boolean isOnRivalQuest(Player player)
	{
		final QuestState qs771 = player.getQuestState(RIVAL_QUEST_NAME);
		return (qs771 != null) && qs771.isStarted();
	}
}
