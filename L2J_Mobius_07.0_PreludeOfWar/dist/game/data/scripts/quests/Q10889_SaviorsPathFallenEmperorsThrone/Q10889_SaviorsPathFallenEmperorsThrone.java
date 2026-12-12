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
package quests.Q10889_SaviorsPathFallenEmperorsThrone;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import quests.Q10888_SaviorsPathDefeatTheEmbryo.Q10888_SaviorsPathDefeatTheEmbryo;

/**
 * Savior's Path - Fallen Emperor's Throne (10889)
 * @author Altur
 */
public class Q10889_SaviorsPathFallenEmperorsThrone extends Quest
{
	// NPCs
	private static final int LEONA = 34425;
	private static final int KEKROPUS = 34222;
	
	// Boss
	private static final int HELIOS = 26335;
	
	// Item
	private static final int ORIGIN_OF_GIANTS = 48548;
	
	// Misc
	private static final int MIN_LEVEL = 103;
	private static final int ORIGIN_COUNT = 5;
	
	public Q10889_SaviorsPathFallenEmperorsThrone()
	{
		super(10889);
		addStartNpc(LEONA);
		addTalkId(LEONA, KEKROPUS);
		addKillId(HELIOS);
		registerQuestItems(ORIGIN_OF_GIANTS);
		addCondMinLevel(MIN_LEVEL, "at_liona_onehand_q10889_02.htm");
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
			case "at_liona_onehand_q10889_03.htm":
			case "at_liona_onehand_q10889_04.htm":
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
				htmltext = "at_liona_onehand_q10889_05.htm";
				break;
			}
			case "show_result":
			{
				if (!qs.isCond(2) || (getQuestItemsCount(player, ORIGIN_OF_GIANTS) < ORIGIN_COUNT))
				{
					break;
				}
				
				htmltext = hasCompletedDefeatTheEmbryo(player) ? "at_liona_onehand_q10889_08.htm" : "at_liona_onehand_q10889_08a.htm";
				break;
			}
			case "reward":
			{
				if (!qs.isCond(2) || (getQuestItemsCount(player, ORIGIN_OF_GIANTS) < ORIGIN_COUNT) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, 271916247600L, 271916100);
				giveAdena(player, 30773010, true);
				qs.exitQuest(false, true);
				playMovie(player, Movie.EP5_HELIOS_QST_END);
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
				if (npc.getId() == LEONA)
				{
					htmltext = "at_liona_onehand_q10889_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final boolean gathered = qs.isCond(2) && (getQuestItemsCount(player, ORIGIN_OF_GIANTS) >= ORIGIN_COUNT);
				switch (npc.getId())
				{
					case LEONA:
					{
						htmltext = gathered ? "at_liona_onehand_q10889_07.htm" : "at_liona_onehand_q10889_06.htm";
						break;
					}
					case KEKROPUS:
					{
						htmltext = gathered ? "leader_kekrops_q10889_02.htm" : "leader_kekrops_q10889_01.htm";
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
		if ((qs == null) || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		if (giveItemRandomly(player, npc, ORIGIN_OF_GIANTS, 1, ORIGIN_COUNT, 1.0, true))
		{
			qs.setCond(2, true);
			showOnScreenMsg(player, NpcStringId.YOU_DISCOVERED_THE_ORIGIN_OF_GIANTS_BELOW_THE_THRONE_OF_HELIOS_NRETURN_TO_ATELIA_REFINERY_AND_TALK_TO_LEONA_BLACKBIRD, ExShowScreenMessage.TOP_CENTER, 5000);
		}
		else
		{
			showOnScreenMsg(player, NpcStringId.YOU_DISCOVERED_THE_ORIGIN_OF_GIANTS_BELOW_THE_THRONE_OF_HELIOS, ExShowScreenMessage.TOP_CENTER, 5000);
		}
	}
	
	private boolean hasCompletedDefeatTheEmbryo(Player player)
	{
		final String name = Q10888_SaviorsPathDefeatTheEmbryo.class.getSimpleName();
		return player.hasQuestState(name) && player.getQuestState(name).isCompleted();
	}
}
