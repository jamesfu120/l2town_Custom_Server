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
package quests.Q10890_SaviorsPathFallOfEtina;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.enums.Movie;

import quests.Q10888_SaviorsPathDefeatTheEmbryo.Q10888_SaviorsPathDefeatTheEmbryo;
import quests.Q10889_SaviorsPathFallenEmperorsThrone.Q10889_SaviorsPathFallenEmperorsThrone;

/**
 * Savior's Path - Fall of Etina (10890)
 * @author Altur
 */
public class Q10890_SaviorsPathFallOfEtina extends Quest
{
	// NPCs
	private static final int LEONA_ONE_HAND = 34425;
	private static final int LEONA_NEW_HAND = 34426;
	
	// Boss
	private static final int ETIS_VAN_ETINA = 26328;
	
	// Rewards
	private static final int SAVIORS_MASK = 48584;
	private static final int SPECIAL_SCROLL_ENCHANT_SAVIORS_MASK = 48583;
	
	// Misc
	private static final int MIN_LEVEL = 104;
	
	public Q10890_SaviorsPathFallOfEtina()
	{
		super(10890);
		addStartNpc(LEONA_ONE_HAND);
		addTalkId(LEONA_ONE_HAND, LEONA_NEW_HAND);
		addKillId(ETIS_VAN_ETINA);
		addCondMinLevel(MIN_LEVEL, "at_liona_onehand_q10890_02.htm");
		addCondCompletedQuest(Q10888_SaviorsPathDefeatTheEmbryo.class.getSimpleName(), "at_liona_onehand_q10890_02.htm");
		addCondCompletedQuest(Q10889_SaviorsPathFallenEmperorsThrone.class.getSimpleName(), "at_liona_onehand_q10890_02.htm");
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
			case "at_liona_onehand_q10890_03.htm":
			case "at_liona_onehand_q10890_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "at_liona_onehand_q10890_05.htm";
				break;
			}
			case "enter_temple_first":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				playMovie(player, Movie.EP5_ETINA_QST_START_A);
				htmltext = "at_liona_newhand_q10890_02.htm";
				break;
			}
			case "enter_temple":
			{
				// Retail hands the re-entry over to the Fall of Etina instance, which this branch does not have, so the page is served again instead of leaving the dialogue dead.
				htmltext = "at_liona_newhand_q10890_03.htm";
				break;
			}
			case "reward":
			{
				if (!qs.isCond(3) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, 376172418240L, 345208219);
				giveItems(player, SAVIORS_MASK, 1);
				giveItems(player, SPECIAL_SCROLL_ENCHANT_SAVIORS_MASK, 1);
				qs.exitQuest(false, true);
				htmltext = "at_liona_newhand_q10890_05.htm";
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == LEONA_ONE_HAND)
				{
					htmltext = "at_liona_onehand_q10890_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case LEONA_ONE_HAND:
					{
						htmltext = qs.isCond(3) ? "at_liona_onehand_q10890_07.htm" : "at_liona_onehand_q10890_06.htm";
						break;
					}
					case LEONA_NEW_HAND:
					{
						if (qs.isCond(1))
						{
							htmltext = "at_liona_newhand_q10890_01.htm";
						}
						else if (qs.isCond(2))
						{
							htmltext = "at_liona_newhand_q10890_03.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "at_liona_newhand_q10890_04.htm";
						}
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
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		executeForEachPlayer(player, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(2) && player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			qs.setCond(3, true);
		}
	}
}
