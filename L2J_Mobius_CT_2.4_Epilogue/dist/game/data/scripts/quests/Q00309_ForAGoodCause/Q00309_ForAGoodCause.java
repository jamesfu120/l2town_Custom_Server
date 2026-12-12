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
package quests.Q00309_ForAGoodCause;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00239_WontYouJoinUs.Q00239_WontYouJoinUs;
import quests.Q00308_ReedFieldMaintenance.Q00308_ReedFieldMaintenance;

/**
 * For A Good Cause (309)
 * @author nonom, Zoey76, Joxit, Mobius
 * @version 2011/09/30 based on official server Naia
 */
public class Q00309_ForAGoodCause extends Quest
{
	// NPC
	private static final int ATRA = 32647;
	
	// Mobs
	private static final int CORRUPTED_MUCROKIAN = 22654;
	private static final Map<Integer, Integer> MUCROKIANS = new HashMap<>();
	static
	{
		MUCROKIANS.put(22650, 218); // Mucrokian Fanatic
		MUCROKIANS.put(22651, 258); // Mucrokian Ascetic
		MUCROKIANS.put(22652, 248); // Mucrokian Savior
		MUCROKIANS.put(22653, 290); // Mucrokian Preacher
		MUCROKIANS.put(22654, 124); // Contaminated Mucrokian
		MUCROKIANS.put(22655, 220); // Awakened Mucrokian
	}
	
	// Items
	private static final int MUCROKIAN_HIDE = 14873;
	private static final int FALLEN_MUCROKIAN_HIDE = 14874;
	
	// Rewards
	private static final int REC_DYNASTY_EARRINGS_70 = 9985;
	private static final int REC_DYNASTY_NECKLACE_70 = 9986;
	private static final int REC_DYNASTY_RING_70 = 9987;
	private static final int REC_DYNASTY_SIGIL_60 = 10115;
	
	private static final int[] MOIRAI_RECIPES =
	{
		15777,
		15780,
		15783,
		15786,
		15789,
		15790,
		15814,
		15813,
		15812
	};
	
	private static final int[] MOIRAI_PIECES =
	{
		15647,
		15650,
		15653,
		15656,
		15659,
		15692,
		15772,
		15773,
		15774
	};
	
	// Misc
	private static final int MIN_LEVEL = 82;
	
	public Q00309_ForAGoodCause()
	{
		super(309, "For a Good Cause");
		addStartNpc(ATRA);
		addTalkId(ATRA);
		addKillId(MUCROKIANS.keySet());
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
			case "pro_agitator_q0309_03.htm":
			case "pro_agitator_q0309_05.htm":
			case "pro_agitator_q0309_06.htm":
			case "pro_agitator_q0309_08.html":
			case "pro_agitator_q0309_07.html":
			{
				final QuestState qs308 = player.getQuestState(Q00308_ReedFieldMaintenance.class.getSimpleName());
				if (!qs.isCreated() || ((qs308 != null) && qs308.isCompleted()))
				{
					break;
				}
				
				// The level is checked on the reply, not on the first talk.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "pro_agitator_q0309_04.html";
					break;
				}
				
				if (event.equals("pro_agitator_q0309_08.html"))
				{
					qs.startQuest();
				}
				
				htmltext = event;
				break;
			}
			case "pro_agitator_q0309_10.html":
			case "pro_agitator_q0309_13.html":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "pro_agitator_q0309_22.html":
			{
				if (qs.isCond(1) && hasAnyHide(player) && !hasCompletedPurificationQuest(player))
				{
					htmltext = event;
				}
				break;
			}
			case "pro_agitator_q0309_14.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				// Retail ends the task on the spot when there is nothing left to hand in.
				if (!hasAnyHide(player))
				{
					qs.exitQuest(true, true);
					htmltext = "pro_agitator_q0309_16.html";
					break;
				}
				
				htmltext = event;
				break;
			}
			case "claimreward":
			{
				if (qs.isCond(1) && hasAnyHide(player))
				{
					htmltext = hasCompletedPurificationQuest(player) ? "pro_agitator_q0309_23.html" : "pro_agitator_q0309_12.html";
				}
				break;
			}
			case "100":
			{
				htmltext = onPieceExchangeRequest(player, qs, 100, true);
				break;
			}
			case "120":
			{
				htmltext = onPieceExchangeRequest(player, qs, 120, false);
				break;
			}
			case "192":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_EARRINGS_70, 192, true);
				break;
			}
			case "230":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_EARRINGS_70, 230, false);
				break;
			}
			case "256":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_NECKLACE_70, 256, true);
				break;
			}
			case "308":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_NECKLACE_70, 308, false);
				break;
			}
			case "128":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_RING_70, 128, true);
				break;
			}
			case "154":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_RING_70, 154, false);
				break;
			}
			case "206":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_SIGIL_60, 206, true);
				break;
			}
			case "248":
			{
				htmltext = onItemExchangeRequest(player, qs, REC_DYNASTY_SIGIL_60, 248, false);
				break;
			}
			case "180":
			{
				htmltext = onItemExchangeRequest(player, qs, getRandomEntry(MOIRAI_RECIPES), 180, true);
				break;
			}
			case "216":
			{
				htmltext = onItemExchangeRequest(player, qs, getRandomEntry(MOIRAI_RECIPES), 216, false);
				break;
			}
			case "pro_agitator_q0309_16.html":
			{
				if (qs.isCond(1))
				{
					qs.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		if (getQuestState(talker, true).isStarted())
		{
			return hasAnyHide(talker) ? "pro_agitator_q0309_10.html" : "pro_agitator_q0309_09.html";
		}
		
		final QuestState qs308 = talker.getQuestState(Q00308_ReedFieldMaintenance.class.getSimpleName());
		if ((qs308 != null) && qs308.isStarted())
		{
			return "pro_agitator_q0309_02.html";
		}
		
		return "pro_agitator_q0309_01.htm";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(killer, 1);
		if (partyMember == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		if (getRandom(1000) < MUCROKIANS.get(npcId))
		{
			giveItems(partyMember, (npcId == CORRUPTED_MUCROKIAN) ? FALLEN_MUCROKIAN_HIDE : MUCROKIAN_HIDE, 1);
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	private static boolean hasAnyHide(Player player)
	{
		return hasQuestItems(player, MUCROKIAN_HIDE) || hasQuestItems(player, FALLEN_MUCROKIAN_HIDE);
	}
	
	private static boolean hasCompletedPurificationQuest(Player player)
	{
		final QuestState qs = player.getQuestState(Q00239_WontYouJoinUs.class.getSimpleName());
		return (qs != null) && qs.isCompleted();
	}
	
	private boolean canGiveItem(Player player, int quanty)
	{
		final long fallen = getQuestItemsCount(player, FALLEN_MUCROKIAN_HIDE);
		if (fallen >= (quanty / 2))
		{
			takeItems(player, FALLEN_MUCROKIAN_HIDE, (quanty / 2));
			return true;
		}
		
		final long mucrokian = getQuestItemsCount(player, MUCROKIAN_HIDE);
		if (fallen > 0)
		{
			if (mucrokian >= (quanty - (fallen * 2)))
			{
				takeItems(player, FALLEN_MUCROKIAN_HIDE, fallen);
				takeItems(player, MUCROKIAN_HIDE, (quanty - (fallen * 2)));
				return true;
			}
		}
		else if (mucrokian >= quanty)
		{
			takeItems(player, MUCROKIAN_HIDE, quanty);
			return true;
		}
		
		return false;
	}
	
	private String onItemExchangeRequest(Player player, QuestState qs, int item, int quanty, boolean afterPurificationQuest)
	{
		if (!canExchange(player, qs, afterPurificationQuest))
		{
			return null;
		}
		
		if (!canGiveItem(player, quanty))
		{
			return "pro_agitator_q0309_21.html";
		}
		
		giveItems(player, item, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
		return "pro_agitator_q0309_24.html";
	}
	
	private String onPieceExchangeRequest(Player player, QuestState qs, int quanty, boolean afterPurificationQuest)
	{
		if (!canExchange(player, qs, afterPurificationQuest))
		{
			return null;
		}
		
		if (!canGiveItem(player, quanty))
		{
			return "pro_agitator_q0309_21.html";
		}
		
		// Retail rolls the piece anew for each of the five items it hands over.
		for (int i = 0; i < 5; i++)
		{
			giveItems(player, getRandomEntry(MOIRAI_PIECES), 1);
		}
		
		playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
		return "pro_agitator_q0309_24.html";
	}
	
	private static boolean canExchange(Player player, QuestState qs, boolean afterPurificationQuest)
	{
		return qs.isCond(1) && hasAnyHide(player) && (afterPurificationQuest == hasCompletedPurificationQuest(player));
	}
}
