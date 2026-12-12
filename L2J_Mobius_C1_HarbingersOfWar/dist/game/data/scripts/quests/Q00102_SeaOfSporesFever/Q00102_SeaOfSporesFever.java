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
package quests.Q00102_SeaOfSporesFever;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Sea of Spores Fever (102)
 * @author Mobius
 */
public class Q00102_SeaOfSporesFever extends Quest
{
	// NPCs
	private static final int ALBERIUS = 30284;
	private static final int COBENDELL = 30156;
	private static final int BERROS = 30217;
	private static final int VELTRESS = 30219;
	private static final int RAYEN = 30221;
	private static final int GARTRANDELL = 30285;
	
	// Monsters
	private static final int DRYAD = 20013;
	private static final int DRYAD_ELDER = 20019;
	
	// Items
	private static final int ALBERIUS_LETTER = 964;
	private static final int EVERGREEN_AMULET = 965;
	private static final int DRYAD_TEARS = 966;
	private static final int ALBERIUS_LIST = 746;
	private static final int COBENDELL_MEDICINE_1 = 1130;
	private static final int COBENDELL_MEDICINE_2 = 1131;
	private static final int COBENDELL_MEDICINE_3 = 1132;
	private static final int COBENDELL_MEDICINE_4 = 1133;
	private static final int COBENDELL_MEDICINE_5 = 1134;
	
	// Rewards
	private static final int SWORD_OF_SENTINEL = 743;
	private static final int STAFF_OF_SENTINEL = 744;
	
	// Misc
	private static final int MIN_LEVEL = 12;
	private static final int TEARS_COUNT = 10;
	
	public Q00102_SeaOfSporesFever()
	{
		super(102, "Sea of Spores Fever");
		registerQuestItems(ALBERIUS_LETTER, EVERGREEN_AMULET, DRYAD_TEARS, COBENDELL_MEDICINE_1, COBENDELL_MEDICINE_2, COBENDELL_MEDICINE_3, COBENDELL_MEDICINE_4, COBENDELL_MEDICINE_5, ALBERIUS_LIST);
		addStartNpc(ALBERIUS);
		addTalkId(ALBERIUS, COBENDELL, BERROS, RAYEN, GARTRANDELL, VELTRESS);
		addKillId(DRYAD, DRYAD_ELDER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equals("30284-02.htm"))
		{
			return null;
		}
		
		if (!qs.isCreated() || (player.getRace() != Race.ELF) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		giveItems(player, ALBERIUS_LETTER, 1);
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
				if (player.getRace() != Race.ELF)
				{
					htmltext = "30284-00.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30284-08.htm";
				}
				else
				{
					htmltext = "30284-07.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = qs.getCond();
				switch (npc.getId())
				{
					case ALBERIUS:
					{
						switch (cond)
						{
							case 1:
							{
								htmltext = "30284-03.htm";
								break;
							}
							case 2:
							case 3:
							{
								htmltext = "30284-09.htm";
								break;
							}
							case 4:
							{
								if (!hasQuestItems(player, COBENDELL_MEDICINE_1))
								{
									break;
								}
								
								htmltext = "30284-04.htm";
								qs.setCond(5, true);
								takeItems(player, COBENDELL_MEDICINE_1, -1);
								giveItems(player, ALBERIUS_LIST, 1);
								break;
							}
							case 5:
							{
								htmltext = "30284-05.htm";
								break;
							}
							case 6:
							{
								if (!hasQuestItems(player, ALBERIUS_LIST))
								{
									break;
								}
								
								htmltext = "30284-06.htm";
								takeItems(player, ALBERIUS_LIST, -1);
								giveItems(player, player.isMageClass() ? STAFF_OF_SENTINEL : SWORD_OF_SENTINEL, 1);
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
					case COBENDELL:
					{
						switch (cond)
						{
							case 1:
							{
								if (!hasQuestItems(player, ALBERIUS_LETTER))
								{
									break;
								}
								
								htmltext = "30156-03.htm";
								qs.setCond(2, true);
								takeItems(player, ALBERIUS_LETTER, -1);
								giveItems(player, EVERGREEN_AMULET, 1);
								break;
							}
							case 2:
							{
								htmltext = "30156-04.htm";
								break;
							}
							case 3:
							{
								if (getQuestItemsCount(player, DRYAD_TEARS) < TEARS_COUNT)
								{
									break;
								}
								
								htmltext = "30156-05.htm";
								qs.setCond(4, true);
								takeItems(player, DRYAD_TEARS, -1);
								takeItems(player, EVERGREEN_AMULET, -1);
								giveItems(player, COBENDELL_MEDICINE_1, 1);
								giveItems(player, COBENDELL_MEDICINE_2, 1);
								giveItems(player, COBENDELL_MEDICINE_3, 1);
								giveItems(player, COBENDELL_MEDICINE_4, 1);
								giveItems(player, COBENDELL_MEDICINE_5, 1);
								break;
							}
							case 4:
							{
								htmltext = "30156-06.htm";
								break;
							}
							case 5:
							{
								htmltext = "30156-07.htm";
								break;
							}
							default:
							{
								break;
							}
						}
						break;
					}
					case BERROS:
					{
						if ((cond == 5) && deliverMedicine(qs, player, COBENDELL_MEDICINE_2))
						{
							htmltext = "30217-01.htm";
						}
						break;
					}
					case VELTRESS:
					{
						if ((cond == 5) && deliverMedicine(qs, player, COBENDELL_MEDICINE_3))
						{
							htmltext = "30219-01.htm";
						}
						break;
					}
					case RAYEN:
					{
						if ((cond == 5) && deliverMedicine(qs, player, COBENDELL_MEDICINE_4))
						{
							htmltext = "30221-01.htm";
						}
						break;
					}
					case GARTRANDELL:
					{
						if ((cond == 5) && deliverMedicine(qs, player, COBENDELL_MEDICINE_5))
						{
							htmltext = "30285-01.htm";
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
		if ((qs == null) || !qs.isCond(2) || (getRandom(10) >= 3))
		{
			return;
		}
		
		giveItems(killer, DRYAD_TEARS, 1);
		if (getQuestItemsCount(killer, DRYAD_TEARS) < TEARS_COUNT)
		{
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		else
		{
			qs.setCond(3, true);
		}
	}
	
	/**
	 * Hands one medicine over to a sentinel and moves the quest on once the list is empty.
	 * @param qs the quest state of the delivering player
	 * @param player the delivering player
	 * @param itemId the medicine this sentinel is waiting for
	 * @return true when the medicine was delivered, false when the player does not carry it
	 */
	private boolean deliverMedicine(QuestState qs, Player player, int itemId)
	{
		if (!hasQuestItems(player, itemId) || !hasQuestItems(player, ALBERIUS_LIST))
		{
			return false;
		}
		
		takeItems(player, itemId, 1);
		if (!hasAtLeastOneQuestItem(player, COBENDELL_MEDICINE_2, COBENDELL_MEDICINE_3, COBENDELL_MEDICINE_4, COBENDELL_MEDICINE_5))
		{
			qs.setCond(6, true);
		}
		
		return true;
	}
}
