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
package quests.Q00340_SubjugationOfLizardmen;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Subjugation Of Lizardmen (340)
 * @author ivantotov, Mobius
 */
public class Q00340_SubjugationOfLizardmen extends Quest
{
	// NPCs
	private static final int HIGH_PRIESTESS_LEVIAN = 30037;
	private static final int PRIEST_ADONIUS = 30375;
	private static final int GUARD_WEISZ = 30385;
	private static final int CHEST_OF_BIFRONS = 30989;
	
	// Items
	private static final int TRADE_CARGO = 4255;
	private static final int AGNESS_HOLY_SYMBOL = 4256;
	private static final int AGNESS_ROSARY = 4257;
	private static final int SINISTER_TOTEM = 4258;
	
	// Monster
	private static final int FELIM_LIZARDMAN = 20008;
	private static final int FELIM_LIZARDMAN_SCOUT = 20010;
	private static final int FELIM_LIZARDMAN_WARRIOR = 20014;
	private static final int LANGK_LIZARDMAN_WARRIOR = 20024;
	private static final int LANGK_LIZARDMAN_SCOUT = 20027;
	private static final int LANGK_LIZARDMAN = 20030;
	
	// Raid Boss
	private static final int SERPENT_DEMON_BIFRONS = 25146;
	
	// Misc
	private static final int MIN_LEVEL = 17;
	
	public Q00340_SubjugationOfLizardmen()
	{
		super(340, "Subjugation of Lizardmen");
		addStartNpc(GUARD_WEISZ);
		addTalkId(GUARD_WEISZ, HIGH_PRIESTESS_LEVIAN, PRIEST_ADONIUS, CHEST_OF_BIFRONS);
		addKillId(FELIM_LIZARDMAN, FELIM_LIZARDMAN_SCOUT, FELIM_LIZARDMAN_WARRIOR, LANGK_LIZARDMAN_WARRIOR, LANGK_LIZARDMAN_SCOUT, LANGK_LIZARDMAN, SERPENT_DEMON_BIFRONS);
		registerQuestItems(TRADE_CARGO, AGNESS_HOLY_SYMBOL, AGNESS_ROSARY, SINISTER_TOTEM);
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
			case "guard_weisz_q0340_03.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					qs.setMemoState(1);
					htmltext = event;
				}
				break;
			}
			case "guard_weisz_q0340_04.html":
			case "guard_weisz_q0340_08.html":
			{
				htmltext = event;
				break;
			}
			case "guard_weisz_q0340_07.html":
			{
				takeItems(player, TRADE_CARGO, -1);
				qs.setMemoState(2);
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "guard_weisz_q0340_09.html":
			{
				if (getQuestItemsCount(player, TRADE_CARGO) >= 30)
				{
					giveAdena(player, 4090, true);
					takeItems(player, TRADE_CARGO, -1);
					qs.setMemoState(1);
					htmltext = event;
				}
				break;
			}
			case "guard_weisz_q0340_10.html":
			{
				if (getQuestItemsCount(player, TRADE_CARGO) >= 30)
				{
					giveAdena(player, 4090, true);
					takeItems(player, TRADE_CARGO, -1);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "levian_q0340_02.html":
			{
				qs.setMemoState(5);
				qs.setCond(5, true);
				htmltext = event;
				break;
			}
			case "priest_adonius_q0340_02.html":
			{
				qs.setMemoState(3);
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "chest_of_bifrons_q0340_02.html":
			{
				if (qs.isMemoState(5))
				{
					qs.setMemoState(6);
					qs.setCond(6, true);
					giveItems(player, SINISTER_TOTEM, 1);
					htmltext = event;
				}
				else
				{
					htmltext = "chest_of_bifrons_q0340_03.html";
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
		final int memoState = qs.getMemoState();
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (npc.getId() == GUARD_WEISZ)
			{
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "guard_weisz_q0340_02.htm" : "guard_weisz_q0340_01.htm";
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case GUARD_WEISZ:
				{
					if (memoState == 1)
					{
						if (getQuestItemsCount(player, TRADE_CARGO) < 30)
						{
							htmltext = "guard_weisz_q0340_05.html";
						}
						else
						{
							htmltext = "guard_weisz_q0340_06.html";
						}
					}
					else if (memoState == 2)
					{
						htmltext = "guard_weisz_q0340_11.html";
					}
					else if ((memoState >= 3) && (memoState < 7))
					{
						htmltext = "guard_weisz_q0340_12.html";
					}
					else if (memoState == 7)
					{
						giveAdena(player, 14700, true);
						qs.exitQuest(false, true);
						htmltext = "guard_weisz_q0340_13.html";
					}
					break;
				}
				case HIGH_PRIESTESS_LEVIAN:
				{
					if (memoState == 4)
					{
						htmltext = "levian_q0340_01.html";
					}
					else if (memoState == 5)
					{
						htmltext = "levian_q0340_03.html";
					}
					else if (memoState == 6)
					{
						takeItems(player, SINISTER_TOTEM, -1);
						qs.setMemoState(7);
						qs.setCond(7, true);
						htmltext = "levian_q0340_04.html";
					}
					else if (memoState == 7)
					{
						htmltext = "levian_q0340_05.html";
					}
					break;
				}
				case PRIEST_ADONIUS:
				{
					if (memoState == 2)
					{
						htmltext = "priest_adonius_q0340_01.html";
					}
					else if (memoState == 3)
					{
						if (hasQuestItems(player, AGNESS_HOLY_SYMBOL, AGNESS_ROSARY))
						{
							takeItems(player, AGNESS_HOLY_SYMBOL, -1);
							takeItems(player, AGNESS_ROSARY, -1);
							qs.setMemoState(4);
							qs.setCond(4, true);
							htmltext = "priest_adonius_q0340_04.html";
						}
						else
						{
							htmltext = "priest_adonius_q0340_03.html";
						}
					}
					else if (memoState == 4)
					{
						htmltext = "priest_adonius_q0340_05.html";
					}
					else if (memoState >= 5)
					{
						htmltext = "priest_adonius_q0340_06.html";
					}
					break;
				}
				case CHEST_OF_BIFRONS:
				{
					if (memoState == 5)
					{
						htmltext = "chest_of_bifrons_q0340_01.html";
					}
					break;
				}
			}
		}
		else if (qs.isCompleted())
		{
			if (npc.getId() == GUARD_WEISZ)
			{
				htmltext = getAlreadyCompletedMsg(player);
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			switch (npc.getId())
			{
				case FELIM_LIZARDMAN:
				case FELIM_LIZARDMAN_SCOUT:
				{
					if (qs.isMemoState(1))
					{
						giveItemRandomly(killer, npc, TRADE_CARGO, 1, 30, 0.63, true);
					}
					break;
				}
				case FELIM_LIZARDMAN_WARRIOR:
				{
					if (qs.isMemoState(1))
					{
						giveItemRandomly(killer, npc, TRADE_CARGO, 1, 30, 0.68, true);
					}
					break;
				}
				case LANGK_LIZARDMAN_WARRIOR:
				{
					if (qs.isMemoState(3))
					{
						if (!hasQuestItems(killer, AGNESS_HOLY_SYMBOL) && (getRandom(100) <= 19))
						{
							giveItems(killer, AGNESS_HOLY_SYMBOL, 1);
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
						else if (hasQuestItems(killer, AGNESS_HOLY_SYMBOL) && !hasQuestItems(killer, AGNESS_ROSARY) && (getRandom(100) <= 19))
						{
							giveItems(killer, AGNESS_ROSARY, 1);
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					break;
				}
				case LANGK_LIZARDMAN_SCOUT:
				case LANGK_LIZARDMAN:
				{
					if (qs.isMemoState(3))
					{
						if (!hasQuestItems(killer, AGNESS_HOLY_SYMBOL) && (getRandom(100) <= 18))
						{
							giveItems(killer, AGNESS_HOLY_SYMBOL, 1);
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
						else if (hasQuestItems(killer, AGNESS_HOLY_SYMBOL) && !hasQuestItems(killer, AGNESS_ROSARY) && (getRandom(100) <= 18))
						{
							giveItems(killer, AGNESS_ROSARY, 1);
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					break;
				}
				case SERPENT_DEMON_BIFRONS:
				{
					addSpawn(CHEST_OF_BIFRONS, npc, true, 30000);
					break;
				}
			}
		}
	}
}
