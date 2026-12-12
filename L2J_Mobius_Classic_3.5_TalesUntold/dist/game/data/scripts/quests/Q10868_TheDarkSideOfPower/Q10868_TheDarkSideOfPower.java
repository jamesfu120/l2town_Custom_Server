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
package quests.Q10868_TheDarkSideOfPower;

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
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Dark Side of Power (10868)
 * @author Altur
 */
public class Q10868_TheDarkSideOfPower extends Quest
{
	// NPCs
	private static final int PIRATE_GHOST_1 = 34022;
	private static final int PIRATE_GHOST_2 = 34023;
	private static final int NIKIA = 34020;
	private static final int EIGIS_EIN = 34017;
	private static final int GAROM = 34021;
	private static final int SOMBRIE_DAY = 34028;
	private static final int SOMBRIE_NIGHT = 34029;
	private static final int RISSUOS_DAY = 34030;
	private static final int RISSUOS_NIGHT = 34031;
	private static final int GALLU_DAY = 34032;
	private static final int GALLU_NIGHT = 34033;
	private static final int KUKONI_DAY = 34034;
	private static final int KUKONI_NIGHT = 34035;
	
	// Items
	private static final int VENGEFUL_SPIRITS_NOTE_1 = 90738;
	private static final int VENGEFUL_SPIRITS_NOTE_2 = 90739;
	private static final int EIGIS_EIN_ORDERS_1 = 90740;
	private static final int EIGIS_EIN_ORDERS_2 = 90741;
	private static final int SOMBRIES_PROOF = 90742;
	private static final int RISSUOS_PROOF = 90743;
	private static final int GALLUS_PROOF = 90744;
	private static final int KUKONIS_PROOF = 90745;
	private static final int ZAKENS_RELIC = 90746; // Unidentified. Not granted anywhere in this quest's own block - see the note below.
	private static final int ZAKENS_RELIC_ORIGINAL = 90747;
	private static final int ZAKENS_RELIC_IMITATION = 90748;
	private static final int SCROLL_OF_ESCAPE_DEVILS_ISLE = 90766;
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final int MAX_ACTIVE_QUESTS = 40;
	private static final int REQUIRED_RELICS = 10;
	private static final long EXP_REWARD = 4200000;
	private static final int SP_REWARD = 126000;
	private static final int ADENA_REWARD = 100000;
	private static final int SCROLL_REWARD_COUNT = 5;
	private static final String GONE_MISSING_QUEST = "Q10867_GoneMissing";
	
	public Q10868_TheDarkSideOfPower()
	{
		super(10868);
		addStartNpc(PIRATE_GHOST_1, PIRATE_GHOST_2);
		addTalkId(PIRATE_GHOST_1, PIRATE_GHOST_2, NIKIA, EIGIS_EIN, GAROM, SOMBRIE_DAY, SOMBRIE_NIGHT, RISSUOS_DAY, RISSUOS_NIGHT, GALLU_DAY, GALLU_NIGHT, KUKONI_DAY, KUKONI_NIGHT);
		registerQuestItems(VENGEFUL_SPIRITS_NOTE_1, VENGEFUL_SPIRITS_NOTE_2, EIGIS_EIN_ORDERS_1, EIGIS_EIN_ORDERS_2, SOMBRIES_PROOF, RISSUOS_PROOF, GALLUS_PROOF, KUKONIS_PROOF, ZAKENS_RELIC, ZAKENS_RELIC_ORIGINAL, ZAKENS_RELIC_IMITATION);
	}
	
	// ZAKENS_RELIC (90746) is never granted by this quest's own block; its "monster handling" section is empty.
	// The item comes from Quest 664 (QuarrelsTime) instead, granted by each of the four di_*_day NPCs' daily reward handler,
	// while this quest sits at memo state 6 (soe/script/ai/src/npc_class1.ai, e.g. lines 392113-392116 for Sombrie).
	// This quest only implements the consumer side below (Garom's appraisal); Quest 664 needs that same grant for step 7 here to ever be completable.
	
	private boolean hasCompletedGoneMissing(Player player)
	{
		final QuestState goneMissing = player.getQuestState(GONE_MISSING_QUEST);
		return (goneMissing != null) && goneMissing.isCompleted();
	}
	
	private boolean hasAllSpiritTokens(Player player)
	{
		return (getQuestItemsCount(player, SOMBRIES_PROOF) >= 1) && (getQuestItemsCount(player, RISSUOS_PROOF) >= 1) && (getQuestItemsCount(player, GALLUS_PROOF) >= 1) && (getQuestItemsCount(player, KUKONIS_PROOF) >= 1);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		final int npcId = npc.getId();
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if ((npcId == PIRATE_GHOST_1) || (npcId == PIRATE_GHOST_2))
				{
					final String prefix = (npcId == PIRATE_GHOST_2) ? "pirate_ghost2" : "pirate_ghost1";
					if ((player.getLevel() >= MIN_LEVEL) && hasCompletedGoneMissing(player))
					{
						htmltext = (player.getAllActiveQuests().size() < MAX_ACTIVE_QUESTS) ? (prefix + "_q10868_01.htm") : "data/html/fullquest.html";
					}
					else
					{
						htmltext = prefix + "_q10868_02.htm";
					}
				}
				break;
			}
			case State.STARTED:
			{
				switch (npcId)
				{
					case PIRATE_GHOST_1:
					case PIRATE_GHOST_2:
					{
						if (qs.isMemoState(1))
						{
							htmltext = ((npcId == PIRATE_GHOST_2) ? "pirate_ghost2" : "pirate_ghost1") + "_q10868_06.htm";
						}
						break;
					}
					case NIKIA:
					{
						if (qs.isMemoState(1) && (getQuestItemsCount(player, VENGEFUL_SPIRITS_NOTE_1) >= 1))
						{
							htmltext = "investgator_nikia_q10868_01.htm";
						}
						else if (qs.isMemoState(2))
						{
							htmltext = "investgator_nikia_q10868_04.htm";
						}
						else if (qs.isMemoState(3) && (getQuestItemsCount(player, EIGIS_EIN_ORDERS_1) >= 1))
						{
							htmltext = "investgator_nikia_q10868_05.htm";
						}
						else if (qs.isMemoState(4))
						{
							htmltext = "investgator_nikia_q10868_08.htm";
						}
						break;
					}
					case EIGIS_EIN:
					{
						if (qs.isMemoState(2) && (getQuestItemsCount(player, VENGEFUL_SPIRITS_NOTE_2) >= 1))
						{
							htmltext = "aegis_ain_q10868_01.htm";
						}
						else if (qs.isMemoState(3))
						{
							htmltext = "aegis_ain_q10868_04.htm";
						}
						break;
					}
					case GAROM:
					{
						if (qs.isMemoState(4) && (getQuestItemsCount(player, EIGIS_EIN_ORDERS_2) >= 1))
						{
							htmltext = "investgator_garom_q10868_01.htm";
						}
						else if (qs.isMemoState(5) && !hasAllSpiritTokens(player))
						{
							htmltext = "investgator_garom_q10868_04.htm";
						}
						else if (qs.isMemoState(5) && hasAllSpiritTokens(player))
						{
							htmltext = "investgator_garom_q10868_05.htm";
						}
						else if (qs.isMemoState(6) && (getQuestItemsCount(player, ZAKENS_RELIC) == 0))
						{
							htmltext = "investgator_garom_q10868_07.htm";
						}
						else if (qs.isMemoState(6) && (getQuestItemsCount(player, ZAKENS_RELIC) >= 1) && (getQuestItemsCount(player, ZAKENS_RELIC_ORIGINAL) < REQUIRED_RELICS))
						{
							htmltext = "investgator_garom_q10868_08.htm";
						}
						else if (qs.isMemoState(7))
						{
							htmltext = "investgator_garom_q10868_12.htm";
						}
						break;
					}
					case SOMBRIE_DAY:
					{
						final String result = getDaySpiritHtml(qs, player, "di_sombri_day", SOMBRIES_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					case SOMBRIE_NIGHT:
					{
						final String result = getNightSpiritHtml(qs, player, "di_sombri_night", SOMBRIES_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					case RISSUOS_DAY:
					{
						final String result = getDaySpiritHtml(qs, player, "di_lithous_day", RISSUOS_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					case RISSUOS_NIGHT:
					{
						final String result = getNightSpiritHtml(qs, player, "di_lithous_night", RISSUOS_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					case GALLU_DAY:
					{
						final String result = getDaySpiritHtml(qs, player, "di_galu_day", GALLUS_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					case GALLU_NIGHT:
					{
						final String result = getNightSpiritHtml(qs, player, "di_galu_night", GALLUS_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					case KUKONI_DAY:
					{
						final String result = getDaySpiritHtml(qs, player, "di_kukoni_day", KUKONIS_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					case KUKONI_NIGHT:
					{
						final String result = getNightSpiritHtml(qs, player, "di_kukoni_night", KUKONIS_PROOF);
						if (result != null)
						{
							htmltext = result;
						}
						break;
					}
					default:
					{
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	// Day spirits (memo state 5) only ever show two idle pages: the offer (no proof handed over yet) and the "already proven, ready to trade" idle line.
	private String getDaySpiritHtml(QuestState qs, Player player, String prefix, int tokenId)
	{
		if (!qs.isMemoState(5))
		{
			return null;
		}
		
		return (getQuestItemsCount(player, tokenId) == 0) ? (prefix + "_q10868_01.htm") : (prefix + "_q10868_04.htm");
	}
	
	// Night spirits are cursed and never hand anything over directly; they only differ between "still cursed, no proof yet" and "cursed, but proof was already obtained by day".
	private String getNightSpiritHtml(QuestState qs, Player player, String prefix, int tokenId)
	{
		if (!qs.isMemoState(5))
		{
			return null;
		}
		
		return (getQuestItemsCount(player, tokenId) == 0) ? (prefix + "_q10868_01.htm") : (prefix + "_q10868_03.htm");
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
		if (event.equals("quest_accept"))
		{
			// The retail handler also guards with GetCurrentTick()-talker.quest_last_reward_time>1 against a double-click.
			// Not ported: qs.isCreated() below already fails on a second click, since startQuest() moves the state to STARTED.
			if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && hasCompletedGoneMissing(player))
			{
				qs.startQuest();
				qs.setMemoState(1);
				giveItems(player, VENGEFUL_SPIRITS_NOTE_1, 1);
				htmltext = ((npc.getId() == PIRATE_GHOST_2) ? "pirate_ghost2" : "pirate_ghost1") + "_q10868_05.htm";
			}
		}
		
		return htmltext;
	}
	
	@RegisterEvent(EventType.ON_NPC_MENU_SELECT)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(
	{
		PIRATE_GHOST_1,
		PIRATE_GHOST_2,
		NIKIA,
		EIGIS_EIN,
		GAROM,
		SOMBRIE_DAY,
		SOMBRIE_NIGHT,
		RISSUOS_DAY,
		RISSUOS_NIGHT,
		GALLU_DAY,
		GALLU_NIGHT,
		KUKONI_DAY,
		KUKONI_NIGHT
	})
	public void onNpcMenuSelect(OnNpcMenuSelect event)
	{
		if (event.getAsk() != 10868)
		{
			return;
		}
		
		final Player player = event.getTalker();
		final Npc npc = event.getNpc();
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		final int reply = event.getReply();
		String htmltext = null;
		switch (npc.getId())
		{
			case PIRATE_GHOST_1:
			case PIRATE_GHOST_2:
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && hasCompletedGoneMissing(player))
				{
					final String prefix = (npc.getId() == PIRATE_GHOST_2) ? "pirate_ghost2" : "pirate_ghost1";
					if (reply == 1)
					{
						htmltext = prefix + "_q10868_03.htm";
					}
					else if (reply == 2)
					{
						htmltext = prefix + "_q10868_04.htm";
					}
				}
				break;
			}
			case NIKIA:
			{
				if (reply == 1)
				{
					if (qs.isMemoState(1) && (getQuestItemsCount(player, VENGEFUL_SPIRITS_NOTE_1) >= 1))
					{
						htmltext = "investgator_nikia_q10868_02.htm";
					}
					else if (qs.isMemoState(3) && (getQuestItemsCount(player, EIGIS_EIN_ORDERS_1) >= 1))
					{
						htmltext = "investgator_nikia_q10868_06.htm";
					}
				}
				else if (reply == 2)
				{
					if (qs.isMemoState(1) && (getQuestItemsCount(player, VENGEFUL_SPIRITS_NOTE_1) >= 1))
					{
						giveItems(player, VENGEFUL_SPIRITS_NOTE_2, 1);
						takeItems(player, VENGEFUL_SPIRITS_NOTE_1, -1);
						qs.setMemoState(2);
						qs.setCond(2, true);
						htmltext = "investgator_nikia_q10868_03.htm";
					}
					else if (qs.isMemoState(3) && (getQuestItemsCount(player, EIGIS_EIN_ORDERS_1) >= 1))
					{
						giveItems(player, EIGIS_EIN_ORDERS_2, 1);
						takeItems(player, EIGIS_EIN_ORDERS_1, -1);
						qs.setMemoState(4);
						qs.setCond(4, true);
						htmltext = "investgator_nikia_q10868_07.htm";
					}
				}
				break;
			}
			case EIGIS_EIN:
			{
				if (reply == 1)
				{
					if (qs.isMemoState(2) && (getQuestItemsCount(player, VENGEFUL_SPIRITS_NOTE_2) >= 1))
					{
						htmltext = "aegis_ain_q10868_02.htm";
					}
				}
				else if (reply == 2)
				{
					if (qs.isMemoState(2) && (getQuestItemsCount(player, VENGEFUL_SPIRITS_NOTE_2) >= 1))
					{
						giveItems(player, EIGIS_EIN_ORDERS_1, 1);
						takeItems(player, VENGEFUL_SPIRITS_NOTE_2, -1);
						qs.setMemoState(3);
						qs.setCond(3, true);
						htmltext = "aegis_ain_q10868_03.htm";
					}
				}
				break;
			}
			case GAROM:
			{
				switch (reply)
				{
					case 1:
					{
						if (qs.isMemoState(4) && (getQuestItemsCount(player, EIGIS_EIN_ORDERS_2) >= 1))
						{
							htmltext = "investgator_garom_q10868_02.htm";
						}
						break;
					}
					case 2:
					{
						if (qs.isMemoState(4) && (getQuestItemsCount(player, EIGIS_EIN_ORDERS_2) >= 1))
						{
							takeItems(player, EIGIS_EIN_ORDERS_2, -1);
							qs.setMemoState(5);
							qs.setCond(5, true);
							htmltext = "investgator_garom_q10868_03.htm";
						}
						break;
					}
					case 3:
					{
						if (qs.isMemoState(5) && hasAllSpiritTokens(player) && (player.getLevel() >= MIN_LEVEL))
						{
							takeItems(player, SOMBRIES_PROOF, -1);
							takeItems(player, RISSUOS_PROOF, -1);
							takeItems(player, GALLUS_PROOF, -1);
							takeItems(player, KUKONIS_PROOF, -1);
							qs.setMemoState(6);
							
							// Retail jumps the journal straight to step 7 here, even though the memo state is only 6.
							qs.setCond(7, true);
							htmltext = "investgator_garom_q10868_06.htm";
						}
						break;
					}
					case 4:
					{
						if (qs.isMemoState(6) && (getQuestItemsCount(player, ZAKENS_RELIC) >= 1) && (getQuestItemsCount(player, ZAKENS_RELIC_ORIGINAL) < REQUIRED_RELICS))
						{
							// The relic is appraised; the more imitations already held, the better the odds (base 50%, +5% per imitation already owned - retail's own comment and formula).
							if (getRandom(1000) < (500 + ((int) getQuestItemsCount(player, ZAKENS_RELIC_IMITATION) * 50)))
							{
								takeItems(player, ZAKENS_RELIC, 1);
								giveItems(player, ZAKENS_RELIC_ORIGINAL, 1);
								if (getQuestItemsCount(player, ZAKENS_RELIC_ORIGINAL) >= REQUIRED_RELICS)
								{
									qs.setMemoState(7);
									qs.setCond(8, true);
									htmltext = "investgator_garom_q10868_11.htm";
								}
								else
								{
									htmltext = "investgator_garom_q10868_10.htm";
								}
							}
							else
							{
								takeItems(player, ZAKENS_RELIC, 1);
								giveItems(player, ZAKENS_RELIC_IMITATION, 1);
								htmltext = "investgator_garom_q10868_09.htm";
							}
						}
						break;
					}
					case 5:
					{
						if (qs.isMemoState(7) && (player.getLevel() >= MIN_LEVEL))
						{
							// Retail's second AddLog call here records the completion in the adventurer's log, a feature this branch does not expose to scripts, so it is left out.
							addExpAndSp(player, EXP_REWARD, SP_REWARD);
							giveItems(player, Inventory.ADENA_ID, ADENA_REWARD);
							giveItems(player, SCROLL_OF_ESCAPE_DEVILS_ISLE, SCROLL_REWARD_COUNT);
							takeItems(player, ZAKENS_RELIC, -1);
							takeItems(player, ZAKENS_RELIC_ORIGINAL, -1);
							takeItems(player, ZAKENS_RELIC_IMITATION, -1);
							qs.exitQuest(QuestFinishType.ONE_TIME, true);
							htmltext = "investgator_garom_q10868_13.htm";
						}
						break;
					}
					default:
					{
						break;
					}
				}
				break;
			}
			case SOMBRIE_DAY:
			{
				htmltext = handleDaySpiritMenu(qs, player, reply, "di_sombri_day", SOMBRIES_PROOF, RISSUOS_PROOF, GALLUS_PROOF, KUKONIS_PROOF);
				break;
			}
			case SOMBRIE_NIGHT:
			{
				htmltext = handleNightSpiritMenu(qs, player, reply, "di_sombri_night", SOMBRIES_PROOF);
				break;
			}
			case RISSUOS_DAY:
			{
				htmltext = handleDaySpiritMenu(qs, player, reply, "di_lithous_day", RISSUOS_PROOF, SOMBRIES_PROOF, GALLUS_PROOF, KUKONIS_PROOF);
				break;
			}
			case RISSUOS_NIGHT:
			{
				htmltext = handleNightSpiritMenu(qs, player, reply, "di_lithous_night", RISSUOS_PROOF);
				break;
			}
			case GALLU_DAY:
			{
				htmltext = handleDaySpiritMenu(qs, player, reply, "di_galu_day", GALLUS_PROOF, SOMBRIES_PROOF, RISSUOS_PROOF, KUKONIS_PROOF);
				break;
			}
			case GALLU_NIGHT:
			{
				htmltext = handleNightSpiritMenu(qs, player, reply, "di_galu_night", GALLUS_PROOF);
				break;
			}
			case KUKONI_DAY:
			{
				htmltext = handleDaySpiritMenu(qs, player, reply, "di_kukoni_day", KUKONIS_PROOF, SOMBRIES_PROOF, RISSUOS_PROOF, GALLUS_PROOF);
				break;
			}
			case KUKONI_NIGHT:
			{
				htmltext = handleNightSpiritMenu(qs, player, reply, "di_kukoni_night", KUKONIS_PROOF);
				break;
			}
			default:
			{
				break;
			}
		}
		
		if (htmltext != null)
		{
			showResult(player, htmltext, npc);
		}
	}
	
	// reply 1: shows the "prove yourself" page, no side effect. reply 2: hands the token over; if the other three were already held, the journal jumps ahead to "return to Garom" even though the memo state itself stays at 5.
	private String handleDaySpiritMenu(QuestState qs, Player player, int reply, String prefix, int ownTokenId, int otherToken1, int otherToken2, int otherToken3)
	{
		if (!qs.isMemoState(5) || (getQuestItemsCount(player, ownTokenId) >= 1))
		{
			return null;
		}
		
		if (reply == 1)
		{
			return prefix + "_q10868_02.htm";
		}
		
		if (reply == 2)
		{
			giveItems(player, ownTokenId, 1);
			if ((getQuestItemsCount(player, otherToken1) >= 1) && (getQuestItemsCount(player, otherToken2) >= 1) && (getQuestItemsCount(player, otherToken3) >= 1))
			{
				qs.setCond(6, true);
			}
			
			return prefix + "_q10868_03.htm";
		}
		
		return null;
	}
	
	// The cursed night form only ever answers reply 1, and only with flavor text - no item changes hands after dark.
	private String handleNightSpiritMenu(QuestState qs, Player player, int reply, String prefix, int ownTokenId)
	{
		if ((reply == 1) && qs.isMemoState(5) && (getQuestItemsCount(player, ownTokenId) == 0))
		{
			return prefix + "_q10868_02.htm";
		}
		
		return null;
	}
}
