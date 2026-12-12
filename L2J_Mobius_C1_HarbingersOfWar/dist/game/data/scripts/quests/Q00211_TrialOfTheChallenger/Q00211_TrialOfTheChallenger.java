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
package quests.Q00211_TrialOfTheChallenger;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Trial of the Challenger (211)
 * @author Mobius
 */
public class Q00211_TrialOfTheChallenger extends Quest
{
	// NPCs
	private static final int FILAUR = 30535;
	private static final int KASH = 30644;
	private static final int MARTIEN = 30645;
	private static final int RALDO = 30646;
	private static final int CHEST_OF_SHYSLASSYS = 30647;
	
	// Monsters
	private static final int SHYSLASSYS = 27110;
	private static final int GORR = 27112;
	private static final int BARAHAM = 27113;
	private static final int SUCCUBUS_QUEEN = 27114;
	
	// Items
	private static final int LETTER_OF_KASH = 2628;
	private static final int WATCHER_EYE_1 = 2629;
	private static final int WATCHER_EYE_2 = 2630;
	private static final int SCROLL_OF_SHYSLASSYS = 2631;
	private static final int BROKEN_KEY = 2632;
	
	// Rewards
	private static final int ELVEN_NECKLACE_BEADS = 1904;
	private static final int WHITE_TUNIC_PATTERN = 1936;
	private static final int IRON_BOOTS_DESIGN = 1940;
	private static final int MANTICOR_SKIN_GAITERS_PATTERN = 1943;
	private static final int RIP_GAUNTLETS_PATTERN = 1946;
	private static final int TOME_OF_BLOOD_PAGE = 2030;
	private static final int MITHRIL_SCALE_GAITERS_MATERIAL = 2918;
	private static final int BRIGANDINE_GAUNTLETS_PATTERN = 2927;
	private static final int MARK_OF_CHALLENGER = 2627;
	
	// Misc
	private static final int MIN_LEVEL = 35;
	private static final int FILAUR_LEVEL = 36;
	
	public Q00211_TrialOfTheChallenger()
	{
		super(211, "Trial of the Challenger");
		registerQuestItems(LETTER_OF_KASH, WATCHER_EYE_1, WATCHER_EYE_2, SCROLL_OF_SHYSLASSYS, BROKEN_KEY);
		addStartNpc(KASH);
		addTalkId(FILAUR, KASH, MARTIEN, RALDO, CHEST_OF_SHYSLASSYS);
		addKillId(SHYSLASSYS, GORR, BARAHAM, SUCCUBUS_QUEEN);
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
			case "30644-04.htm":
			case "30645-06a.htm":
			case "30645-06b.htm":
			case "30646-02.htm":
			case "30646-03.htm":
			{
				return event;
			}
			case "30644-05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30645-02.htm":
			{
				if (!hasQuestItems(player, LETTER_OF_KASH))
				{
					return null;
				}
				
				qs.setCond(4, true);
				takeItems(player, LETTER_OF_KASH, -1);
				return event;
			}
			case "30646-04.htm":
			case "30646-06.htm":
			{
				if (!hasQuestItems(player, WATCHER_EYE_2))
				{
					return null;
				}
				
				qs.setCond(8, true);
				takeItems(player, WATCHER_EYE_2, -1);
				return event;
			}
			case "30647-04.htm":
			{
				return openChest(player);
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
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				final PlayerClass playerClass = player.getPlayerClass();
				if ((playerClass != PlayerClass.WARRIOR) && (playerClass != PlayerClass.ELVEN_KNIGHT) && (playerClass != PlayerClass.PALUS_KNIGHT) && (playerClass != PlayerClass.ORC_RAIDER) && (playerClass != PlayerClass.ORC_MONK))
				{
					htmltext = "30644-02.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30644-01.htm";
				}
				else
				{
					htmltext = "30644-03.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = qs.getCond();
				switch (npc.getId())
				{
					case KASH:
					{
						switch (cond)
						{
							case 1:
							{
								htmltext = "30644-06.htm";
								break;
							}
							case 2:
							{
								if (!hasQuestItems(player, SCROLL_OF_SHYSLASSYS))
								{
									break;
								}
								
								htmltext = "30644-07.htm";
								qs.setCond(3, true);
								takeItems(player, SCROLL_OF_SHYSLASSYS, -1);
								giveItems(player, LETTER_OF_KASH, 1);
								break;
							}
							case 3:
							{
								htmltext = "30644-08.htm";
								break;
							}
							default:
							{
								if (cond >= 8)
								{
									htmltext = "30644-09.htm";
								}
								break;
							}
						}
						break;
					}
					case CHEST_OF_SHYSLASSYS:
					{
						htmltext = "30647-01.htm";
						break;
					}
					case MARTIEN:
					{
						switch (cond)
						{
							case 3:
							{
								htmltext = "30645-01.htm";
								break;
							}
							case 4:
							{
								htmltext = "30645-03.htm";
								break;
							}
							case 5:
							{
								if (!hasQuestItems(player, WATCHER_EYE_1))
								{
									break;
								}
								
								htmltext = "30645-04.htm";
								qs.setCond(6, true);
								takeItems(player, WATCHER_EYE_1, -1);
								break;
							}
							case 6:
							{
								htmltext = "30645-05.htm";
								break;
							}
							case 7:
							{
								htmltext = "30645-07.htm";
								break;
							}
							default:
							{
								if (cond >= 8)
								{
									htmltext = "30645-06.htm";
								}
								break;
							}
						}
						break;
					}
					case RALDO:
					{
						switch (cond)
						{
							case 7:
							{
								htmltext = "30646-01.htm";
								break;
							}
							case 8:
							{
								htmltext = "30646-06a.htm";
								break;
							}
							case 10:
							{
								htmltext = "30646-07.htm";
								takeItems(player, BROKEN_KEY, -1);
								giveItems(player, MARK_OF_CHALLENGER, 1);
								addExpAndSp(player, 26000, 3100);
								qs.exitQuest(false, true);
								break;
							}
							default:
							{
								break;
							}
						}
						break;
					}
					case FILAUR:
					{
						switch (cond)
						{
							case 8:
							{
								if (player.getLevel() < FILAUR_LEVEL)
								{
									htmltext = "30535-03.htm";
								}
								else
								{
									htmltext = "30535-01.htm";
									qs.setCond(9, true);
								}
								break;
							}
							case 9:
							{
								htmltext = "30535-02.htm";
								break;
							}
							case 10:
							{
								htmltext = "30535-04.htm";
								break;
							}
							default:
							{
								break;
							}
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
		}
		
		return htmltext;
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
			case SHYSLASSYS:
			{
				if (qs.isCond(1) && !hasAtLeastOneQuestItem(killer, SCROLL_OF_SHYSLASSYS, BROKEN_KEY))
				{
					giveItems(killer, SCROLL_OF_SHYSLASSYS, 1);
					giveItems(killer, BROKEN_KEY, 1);
					addSpawn(CHEST_OF_SHYSLASSYS, npc, false, 200000);
					qs.setCond(2, true);
				}
				break;
			}
			case GORR:
			{
				if (qs.isCond(4) && !hasQuestItems(killer, WATCHER_EYE_1))
				{
					giveItems(killer, WATCHER_EYE_1, 1);
					qs.setCond(5, true);
				}
				break;
			}
			case BARAHAM:
			{
				if (qs.isCond(6) && !hasQuestItems(killer, WATCHER_EYE_2))
				{
					giveItems(killer, WATCHER_EYE_2, 1);
					qs.setCond(7, true);
				}
				
				addSpawn(RALDO, npc, false, 100000);
				break;
			}
			case SUCCUBUS_QUEEN:
			{
				if (qs.isCond(9))
				{
					qs.setCond(10, true);
				}
				
				addSpawn(RALDO, npc, false, 100000);
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * Spends one broken key on the box of Shyslassys.
	 * @param player the player opening the box
	 * @return the page describing what the box held
	 */
	private String openChest(Player player)
	{
		if (!hasQuestItems(player, BROKEN_KEY))
		{
			return "30647-04.htm";
		}
		
		takeItems(player, BROKEN_KEY, 1);
		if (getRandom(10) >= 2)
		{
			giveAdena(player, getRandom(1, 1000), true);
			return "30647-02.htm";
		}
		
		playSound(player, QuestSound.ITEMSOUND_QUEST_JACKPOT);
		final int chance = getRandom(100);
		if (chance > 90)
		{
			giveItems(player, MITHRIL_SCALE_GAITERS_MATERIAL, 1);
			giveItems(player, BRIGANDINE_GAUNTLETS_PATTERN, 1);
			giveItems(player, MANTICOR_SKIN_GAITERS_PATTERN, 1);
			giveItems(player, RIP_GAUNTLETS_PATTERN, 1);
			giveItems(player, IRON_BOOTS_DESIGN, 1);
		}
		else if (chance > 70)
		{
			giveItems(player, TOME_OF_BLOOD_PAGE, 1);
			giveItems(player, ELVEN_NECKLACE_BEADS, 1);
		}
		else if (chance > 40)
		{
			giveItems(player, WHITE_TUNIC_PATTERN, 1);
		}
		else
		{
			giveItems(player, IRON_BOOTS_DESIGN, 1);
		}
		
		return "30647-03.htm";
	}
}
