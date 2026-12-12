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
package quests.Q00103_SpiritOfCraftsman;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Spirit of Craftsman (103)
 * @author Mobius
 */
public class Q00103_SpiritOfCraftsman extends Quest
{
	// NPCs
	private static final int KARROD = 30307;
	private static final int CECKTINON = 30132;
	private static final int HARNE = 30144;
	
	// Monsters
	private static final int MARSH_ZOMBIE = 20015;
	private static final int MARSH_ZOMBIE_LORD = 20020;
	private static final int DOOM_SOLDIER = 20455;
	private static final int SKELETON_HUNTER = 20517;
	private static final int SKELETON_HUNTER_ARCHER = 20518;
	
	// Items
	private static final int KARROD_LETTER = 968;
	private static final int CECKTINON_VOUCHER_1 = 969;
	private static final int CECKTINON_VOUCHER_2 = 970;
	private static final int SOUL_CATCHER = 971;
	private static final int PRESERVING_OIL = 972;
	private static final int ZOMBIE_HEAD = 973;
	private static final int STEELBENDER_HEAD = 974;
	private static final int BONE_FRAGMENT = 1107;
	
	// Reward
	private static final int BLOODSABER = 975;
	
	// Misc
	private static final int MIN_LEVEL = 11;
	private static final int BONE_FRAGMENT_COUNT = 10;
	
	public Q00103_SpiritOfCraftsman()
	{
		super(103, "Spirit of Craftsman");
		registerQuestItems(KARROD_LETTER, CECKTINON_VOUCHER_1, CECKTINON_VOUCHER_2, BONE_FRAGMENT, SOUL_CATCHER, PRESERVING_OIL, ZOMBIE_HEAD, STEELBENDER_HEAD);
		addStartNpc(KARROD);
		addTalkId(KARROD, CECKTINON, HARNE);
		addKillId(MARSH_ZOMBIE, MARSH_ZOMBIE_LORD, DOOM_SOLDIER, SKELETON_HUNTER, SKELETON_HUNTER_ARCHER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("30307-04.htm"))
		{
			return event;
		}
		
		if (!event.equals("30307-05.htm") || !qs.isCreated() || (player.getRace() != Race.DARK_ELF) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		giveItems(player, KARROD_LETTER, 1);
		return event;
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
				if (player.getRace() != Race.DARK_ELF)
				{
					htmltext = "30307-00.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30307-02.htm";
				}
				else
				{
					htmltext = "30307-03.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = qs.getCond();
				switch (npc.getId())
				{
					case KARROD:
					{
						// Retail only answers while the player still carries the letter or one of the vouchers.
						if ((cond > 0) && (cond < 5))
						{
							htmltext = "30307-06.htm";
						}
						else if ((cond == 8) && hasQuestItems(player, STEELBENDER_HEAD))
						{
							htmltext = "30307-07.htm";
							takeItems(player, STEELBENDER_HEAD, -1);
							giveItems(player, BLOODSABER, 1);
							qs.exitQuest(false, true);
						}
						break;
					}
					case CECKTINON:
					{
						switch (cond)
						{
							case 1:
							{
								if (!hasQuestItems(player, KARROD_LETTER))
								{
									break;
								}
								
								htmltext = "30132-01.htm";
								qs.setCond(2, true);
								takeItems(player, KARROD_LETTER, -1);
								giveItems(player, CECKTINON_VOUCHER_1, 1);
								break;
							}
							case 2:
							case 3:
							case 4:
							{
								htmltext = "30132-02.htm";
								break;
							}
							case 5:
							{
								if (!hasQuestItems(player, SOUL_CATCHER))
								{
									break;
								}
								
								htmltext = "30132-03.htm";
								qs.setCond(6, true);
								takeItems(player, SOUL_CATCHER, -1);
								giveItems(player, PRESERVING_OIL, 1);
								break;
							}
							case 6:
							{
								htmltext = "30132-04.htm";
								break;
							}
							case 7:
							{
								if (!hasQuestItems(player, ZOMBIE_HEAD))
								{
									break;
								}
								
								htmltext = "30132-05.htm";
								qs.setCond(8, true);
								takeItems(player, ZOMBIE_HEAD, -1);
								giveItems(player, STEELBENDER_HEAD, 1);
								break;
							}
							case 8:
							{
								htmltext = "30132-06.htm";
								break;
							}
							default:
							{
								break;
							}
						}
						break;
					}
					case HARNE:
					{
						switch (cond)
						{
							case 2:
							{
								if (!hasQuestItems(player, CECKTINON_VOUCHER_1))
								{
									break;
								}
								
								htmltext = "30144-01.htm";
								qs.setCond(3, true);
								takeItems(player, CECKTINON_VOUCHER_1, -1);
								giveItems(player, CECKTINON_VOUCHER_2, 1);
								break;
							}
							case 3:
							{
								htmltext = "30144-02.htm";
								break;
							}
							case 4:
							{
								if (getQuestItemsCount(player, BONE_FRAGMENT) < BONE_FRAGMENT_COUNT)
								{
									break;
								}
								
								htmltext = "30144-03.htm";
								qs.setCond(5, true);
								takeItems(player, CECKTINON_VOUCHER_2, -1);
								takeItems(player, BONE_FRAGMENT, BONE_FRAGMENT_COUNT);
								giveItems(player, SOUL_CATCHER, 1);
								break;
							}
							case 5:
							{
								htmltext = "30144-04.htm";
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
		if (qs == null)
		{
			return;
		}
		
		switch (npc.getId())
		{
			case MARSH_ZOMBIE:
			case MARSH_ZOMBIE_LORD:
			{
				if (hasQuestItems(killer, PRESERVING_OIL) && (getRandom(10) < 3))
				{
					takeItems(killer, PRESERVING_OIL, -1);
					giveItems(killer, ZOMBIE_HEAD, 1);
					qs.setCond(7, true);
				}
				break;
			}
			case DOOM_SOLDIER:
			case SKELETON_HUNTER:
			case SKELETON_HUNTER_ARCHER:
			{
				if (hasQuestItems(killer, CECKTINON_VOUCHER_2) && (getQuestItemsCount(killer, BONE_FRAGMENT) < BONE_FRAGMENT_COUNT) && (getRandom(10) < 3))
				{
					giveItems(killer, BONE_FRAGMENT, 1);
					if (getQuestItemsCount(killer, BONE_FRAGMENT) < BONE_FRAGMENT_COUNT)
					{
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					else
					{
						qs.setCond(4, true);
					}
				}
				break;
			}
			default:
			{
				break;
			}
		}
	}
}
