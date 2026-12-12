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
package quests.Q00117_TheOceanOfDistantStars;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * The Ocean of Distant Stars (117)
 * @author Adry_85, Mobius
 */
public class Q00117_TheOceanOfDistantStars extends Quest
{
	// NPCs
	private static final int OBI = 32052;
	private static final int ABEY = 32053;
	private static final int GHOST_OF_A_RAILROAD_ENGINEER = 32054;
	private static final int GHOST_OF_AN_ANCIENT_RAILROAD_ENGINEER = 32055;
	private static final int BOX = 32076;
	
	// Items
	private static final int ENGRAVED_HAMMER = 8488;
	private static final int BOOK_OF_GREY_STAR = 8495;
	
	// Misc
	private static final int MIN_LEVEL = 39;
	
	// Monsters
	private static final int BANDIT_WARRIOR = 22023;
	private static final int BANDIT_INSPECTOR = 22024;
	private static final Map<Integer, Double> MONSTER_DROP_CHANCES = new HashMap<>();
	static
	{
		MONSTER_DROP_CHANCES.put(BANDIT_WARRIOR, 0.179);
		MONSTER_DROP_CHANCES.put(BANDIT_INSPECTOR, 0.1);
	}
	
	public Q00117_TheOceanOfDistantStars()
	{
		super(117);
		addStartNpc(ABEY);
		addTalkId(ABEY, GHOST_OF_A_RAILROAD_ENGINEER, GHOST_OF_AN_ANCIENT_RAILROAD_ENGINEER, BOX, OBI);
		addKillId(BANDIT_WARRIOR, BANDIT_INSPECTOR);
		registerQuestItems(ENGRAVED_HAMMER, BOOK_OF_GREY_STAR);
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
			case "railman_abu_q0117_0104.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.setMemoState(1);
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "railman_abu_q0117_0401.html":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				if (qs.isMemoState(3))
				{
					qs.setMemoState(4);
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "railman_abu_q0117_0601.html":
			{
				if (!qs.isCond(5))
				{
					break;
				}
				
				if (qs.isMemoState(5) && hasQuestItems(player, ENGRAVED_HAMMER))
				{
					qs.setMemoState(6);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "ghost_of_railroadman_q0117_1001.html":
			{
				if (qs.isMemoState(9))
				{
					htmltext = event;
				}
				break;
			}
			case "ghost_of_railroadman_q0117_1002.html":
			{
				if (qs.isMemoState(9))
				{
					giveAdena(player, 17647, true);
					addExpAndSp(player, 107387, 25);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "ghost_of_railroadman2_q0117_0201.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "ghost_of_railroadman2_q0117_0901.html":
			{
				if (!qs.isCond(9) || !hasQuestItems(player, ENGRAVED_HAMMER))
				{
					break;
				}
				
				if (qs.isMemoState(8))
				{
					if (hasQuestItems(player, ENGRAVED_HAMMER))
					{
						qs.setMemoState(9);
						qs.setCond(10, true);
						takeItems(player, ENGRAVED_HAMMER, -1);
						htmltext = event;
					}
					else
					{
						htmltext = "ghost_of_railroadman2_q0117_0902.html";
					}
				}
				break;
			}
			case "q_box_of_railroad_q0117_0501.html":
			{
				if (!qs.isCond(4))
				{
					break;
				}
				
				if (qs.isMemoState(4))
				{
					qs.setMemoState(5);
					qs.setCond(5, true);
					giveItems(player, ENGRAVED_HAMMER, 1);
					htmltext = event;
				}
				break;
			}
			case "railman_obi_q0117_0301.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if (qs.isMemoState(2))
				{
					qs.setMemoState(3);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "railman_obi_q0117_0701.html":
			{
				if (!qs.isCond(6))
				{
					break;
				}
				
				if (qs.isMemoState(6))
				{
					qs.setMemoState(7);
					qs.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "railman_obi_q0117_0801.html":
			{
				if (!qs.isCond(8) || !hasQuestItems(player, BOOK_OF_GREY_STAR))
				{
					break;
				}
				
				if (qs.isMemoState(7) && hasQuestItems(player, BOOK_OF_GREY_STAR))
				{
					qs.setMemoState(8);
					qs.setCond(9, true);
					takeItems(player, BOOK_OF_GREY_STAR, -1);
					htmltext = event;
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
		if (qs.isCompleted())
		{
			if (npc.getId() == ABEY)
			{
				htmltext = getAlreadyCompletedMsg(player);
			}
		}
		else if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "railman_abu_q0117_0101.htm" : "railman_abu_q0117_0103.htm";
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case ABEY:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = "railman_abu_q0117_0105.html";
							break;
						}
						case 3:
						{
							htmltext = "railman_abu_q0117_0301.html";
							break;
						}
						case 4:
						{
							htmltext = "railman_abu_q0117_0403.html";
							break;
						}
						case 5:
						{
							if (hasQuestItems(player, ENGRAVED_HAMMER))
							{
								htmltext = "railman_abu_q0117_0501.html";
							}
							break;
						}
						case 6:
						{
							htmltext = "railman_abu_q0117_0603.html";
							break;
						}
					}
					break;
				}
				case GHOST_OF_A_RAILROAD_ENGINEER:
				{
					if (qs.isMemoState(9))
					{
						htmltext = "ghost_of_railroadman_q0117_0901.html";
					}
					break;
				}
				case GHOST_OF_AN_ANCIENT_RAILROAD_ENGINEER:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = "ghost_of_railroadman2_q0117_0101.html";
							break;
						}
						case 2:
						{
							htmltext = "ghost_of_railroadman2_q0117_0203.html";
							break;
						}
						case 8:
						{
							htmltext = "ghost_of_railroadman2_q0117_0801.html";
							break;
						}
						case 9:
						{
							htmltext = "ghost_of_railroadman2_q0117_0903.html";
							break;
						}
					}
					break;
				}
				case BOX:
				{
					if (qs.isMemoState(4))
					{
						htmltext = "q_box_of_railroad_q0117_0401.html";
					}
					else if (qs.isMemoState(5))
					{
						htmltext = "q_box_of_railroad_q0117_0503.html";
					}
					break;
				}
				case OBI:
				{
					switch (qs.getMemoState())
					{
						case 2:
						{
							htmltext = "railman_obi_q0117_0201.html";
							break;
						}
						case 3:
						{
							htmltext = "railman_obi_q0117_0303.html";
							break;
						}
						case 6:
						{
							htmltext = "railman_obi_q0117_0601.html";
							break;
						}
						case 7:
						{
							htmltext = hasQuestItems(player, BOOK_OF_GREY_STAR) ? "railman_obi_q0117_0704.html" : "railman_obi_q0117_0705.html";
							break;
						}
						case 8:
						{
							htmltext = "railman_obi_q0117_0803.html";
							break;
						}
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
		final QuestState qs = getRandomPartyMemberState(killer, 7, 3, npc);
		if ((qs == null) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		if (giveItemRandomly(killer, npc, BOOK_OF_GREY_STAR, 1, 1, MONSTER_DROP_CHANCES.get(npc.getId()), true))
		{
			qs.setCond(8);
		}
	}
}
