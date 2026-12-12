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
package quests.Q00405_PathOfTheCleric;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Path Of The Cleric (405)
 * @author ivantotov, Mobius
 */
public class Q00405_PathOfTheCleric extends Quest
{
	// NPCs
	private static final int GALLINT = 30017;
	private static final int ZIGAUNT = 30022;
	private static final int VIVYAN = 30030;
	private static final int TRADER_SIMPLON = 30253;
	private static final int GUARD_PRAGA = 30333;
	private static final int LIONEL = 30408;
	
	// Items
	private static final int LETTER_OF_ORDER_1ST = 1191;
	private static final int LETTER_OF_ORDER_2ND = 1192;
	private static final int LIONELS_BOOK = 1193;
	private static final int BOOK_OF_VIVYAN = 1194;
	private static final int BOOK_OF_SIMPLON = 1195;
	private static final int BOOK_OF_PRAGA = 1196;
	private static final int CERTIFICATE_OF_GALLINT = 1197;
	private static final int PENDANT_OF_MOTHER = 1198;
	private static final int NECKLACE_OF_MOTHER = 1199;
	private static final int LEMONIELLS_COVENANT = 1200;
	
	// Reward
	private static final int MARK_OF_FAITH = 1201;
	
	// Monster
	private static final int RUIN_ZOMBIE = 20026;
	private static final int RUIN_ZOMBIE_LEADER = 20029;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	
	public Q00405_PathOfTheCleric()
	{
		super(405, "Path of the Cleric");
		addStartNpc(ZIGAUNT);
		addTalkId(ZIGAUNT, GALLINT, VIVYAN, TRADER_SIMPLON, GUARD_PRAGA, LIONEL);
		addKillId(RUIN_ZOMBIE, RUIN_ZOMBIE_LEADER);
		registerQuestItems(LETTER_OF_ORDER_1ST, LETTER_OF_ORDER_2ND, LIONELS_BOOK, BOOK_OF_VIVYAN, BOOK_OF_SIMPLON, BOOK_OF_PRAGA, CERTIFICATE_OF_GALLINT, PENDANT_OF_MOTHER, NECKLACE_OF_MOTHER, LEMONIELLS_COVENANT);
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
			case "ACCEPT":
			{
				if (player.getPlayerClass() == PlayerClass.MAGE)
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						if (hasQuestItems(player, MARK_OF_FAITH))
						{
							htmltext = "gigon_q0405_04.htm";
						}
						else
						{
							qs.startQuest();
							giveItems(player, LETTER_OF_ORDER_1ST, 1);
							htmltext = "gigon_q0405_05.htm";
						}
					}
					else
					{
						htmltext = "gigon_q0405_03.htm";
					}
				}
				else if (player.getPlayerClass() == PlayerClass.CLERIC)
				{
					htmltext = "gigon_q0405_02a.htm";
				}
				else
				{
					htmltext = "gigon_q0405_02.htm";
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
		if (qs.isCreated() || qs.isCompleted())
		{
			if (npc.getId() == ZIGAUNT)
			{
				if (!hasQuestItems(player, MARK_OF_FAITH))
				{
					htmltext = "gigon_q0405_01.htm";
				}
				else
				{
					htmltext = "gigon_q0405_04.htm";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case ZIGAUNT:
				{
					if (!hasQuestItems(player, LEMONIELLS_COVENANT) && hasQuestItems(player, LETTER_OF_ORDER_2ND))
					{
						htmltext = "gigon_q0405_07.html";
					}
					else if (hasQuestItems(player, LETTER_OF_ORDER_2ND, LEMONIELLS_COVENANT))
					{
						giveAdena(player, 163800, true);
						takeItems(player, LETTER_OF_ORDER_2ND, -1);
						takeItems(player, LEMONIELLS_COVENANT, -1);
						giveItems(player, MARK_OF_FAITH, 1);
						final int level = player.getLevel();
						if (level >= 20)
						{
							addExpAndSp(player, 320534, 23152);
						}
						else if (level == 19)
						{
							addExpAndSp(player, 456128, 28630);
						}
						else
						{
							addExpAndSp(player, 591724, 35328);
						}
						
						qs.exitQuest(false, true);
						player.sendPacket(new SocialAction(player.getObjectId(), 3));
						htmltext = "gigon_q0405_09.html";
					}
					else if (hasQuestItems(player, LETTER_OF_ORDER_1ST))
					{
						if (hasQuestItems(player, BOOK_OF_VIVYAN, BOOK_OF_SIMPLON, BOOK_OF_PRAGA))
						{
							takeItems(player, LETTER_OF_ORDER_1ST, -1);
							giveItems(player, LETTER_OF_ORDER_2ND, 1);
							takeItems(player, BOOK_OF_VIVYAN, -1);
							takeItems(player, BOOK_OF_SIMPLON, -1);
							takeItems(player, BOOK_OF_PRAGA, -1);
							qs.setCond(3, true);
							htmltext = "gigon_q0405_08.html";
						}
						else
						{
							htmltext = "gigon_q0405_06.html";
						}
					}
					break;
				}
				case GALLINT:
				{
					if (!hasQuestItems(player, LEMONIELLS_COVENANT) && hasQuestItems(player, LETTER_OF_ORDER_2ND))
					{
						if (!hasQuestItems(player, CERTIFICATE_OF_GALLINT) && hasQuestItems(player, LIONELS_BOOK))
						{
							takeItems(player, LIONELS_BOOK, -1);
							giveItems(player, CERTIFICATE_OF_GALLINT, 1);
							qs.setCond(5, true);
							htmltext = "gallin_q0405_01.html";
						}
						else
						{
							htmltext = "gallin_q0405_02.html";
						}
					}
					break;
				}
				case VIVYAN:
				{
					if (hasQuestItems(player, LETTER_OF_ORDER_1ST))
					{
						if (!hasQuestItems(player, BOOK_OF_VIVYAN))
						{
							giveItems(player, BOOK_OF_VIVYAN, 1);
							if ((getQuestItemsCount(player, BOOK_OF_SIMPLON) >= 3) && (getQuestItemsCount(player, BOOK_OF_VIVYAN) >= 0) && (getQuestItemsCount(player, BOOK_OF_PRAGA) >= 1))
							{
								qs.setCond(2, true);
							}
							
							htmltext = "vivi_q0405_01.html";
						}
						else
						{
							htmltext = "vivi_q0405_02.html";
						}
					}
					break;
				}
				case TRADER_SIMPLON:
				{
					if (hasQuestItems(player, LETTER_OF_ORDER_1ST))
					{
						if (!hasQuestItems(player, BOOK_OF_SIMPLON))
						{
							giveItems(player, BOOK_OF_SIMPLON, 3);
							if ((getQuestItemsCount(player, BOOK_OF_SIMPLON) >= 0) && (getQuestItemsCount(player, BOOK_OF_VIVYAN) >= 1) && (getQuestItemsCount(player, BOOK_OF_PRAGA) >= 1))
							{
								qs.setCond(2, true);
							}
							
							htmltext = "trader_simplon_q0405_01.html";
						}
						else
						{
							htmltext = "trader_simplon_q0405_02.html";
						}
					}
					break;
				}
				case GUARD_PRAGA:
				{
					if (hasQuestItems(player, LETTER_OF_ORDER_1ST))
					{
						if (!hasAtLeastOneQuestItem(player, BOOK_OF_PRAGA, NECKLACE_OF_MOTHER))
						{
							giveItems(player, NECKLACE_OF_MOTHER, 1);
							htmltext = "guard_praga_q0405_01.html";
						}
						else if (!hasAtLeastOneQuestItem(player, BOOK_OF_PRAGA, PENDANT_OF_MOTHER) && hasQuestItems(player, NECKLACE_OF_MOTHER))
						{
							htmltext = "guard_praga_q0405_02.html";
						}
						else if (!hasQuestItems(player, BOOK_OF_PRAGA) && hasQuestItems(player, NECKLACE_OF_MOTHER, PENDANT_OF_MOTHER))
						{
							giveItems(player, BOOK_OF_PRAGA, 1);
							takeItems(player, PENDANT_OF_MOTHER, -1);
							takeItems(player, NECKLACE_OF_MOTHER, -1);
							if ((getQuestItemsCount(player, BOOK_OF_SIMPLON) >= 3) && (getQuestItemsCount(player, BOOK_OF_VIVYAN) >= 1) && (getQuestItemsCount(player, BOOK_OF_PRAGA) >= 0))
							{
								qs.setCond(2, true);
							}
							
							htmltext = "guard_praga_q0405_03.html";
						}
						else if (hasQuestItems(player, BOOK_OF_PRAGA))
						{
							htmltext = "guard_praga_q0405_04.html";
						}
					}
					break;
				}
				case LIONEL:
				{
					if (!hasQuestItems(player, LETTER_OF_ORDER_2ND))
					{
						htmltext = "lemoniell_q0405_02.html";
					}
					else if (!hasAtLeastOneQuestItem(player, LIONELS_BOOK, LEMONIELLS_COVENANT, CERTIFICATE_OF_GALLINT) && hasQuestItems(player, LETTER_OF_ORDER_2ND))
					{
						giveItems(player, LIONELS_BOOK, 1);
						qs.setCond(4, true);
						htmltext = "lemoniell_q0405_01.html";
					}
					else if (!hasAtLeastOneQuestItem(player, LEMONIELLS_COVENANT, CERTIFICATE_OF_GALLINT) && hasQuestItems(player, LETTER_OF_ORDER_2ND, LIONELS_BOOK))
					{
						htmltext = "lemoniell_q0405_03.html";
					}
					else if (!hasAtLeastOneQuestItem(player, LIONELS_BOOK, LEMONIELLS_COVENANT) && hasQuestItems(player, LETTER_OF_ORDER_2ND, CERTIFICATE_OF_GALLINT))
					{
						takeItems(player, CERTIFICATE_OF_GALLINT, -1);
						giveItems(player, LEMONIELLS_COVENANT, 1);
						qs.setCond(6, true);
						htmltext = "lemoniell_q0405_04.html";
					}
					else if (!hasAtLeastOneQuestItem(player, LIONELS_BOOK, CERTIFICATE_OF_GALLINT) && hasQuestItems(player, LETTER_OF_ORDER_2ND, LEMONIELLS_COVENANT))
					{
						htmltext = "lemoniell_q0405_05.html";
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true) && hasQuestItems(killer, NECKLACE_OF_MOTHER) && !hasQuestItems(killer, PENDANT_OF_MOTHER))
		{
			giveItems(killer, PENDANT_OF_MOTHER, 1);
			playSound(qs.getPlayer(), QuestSound.ITEMSOUND_QUEST_MIDDLE);
		}
	}
}
