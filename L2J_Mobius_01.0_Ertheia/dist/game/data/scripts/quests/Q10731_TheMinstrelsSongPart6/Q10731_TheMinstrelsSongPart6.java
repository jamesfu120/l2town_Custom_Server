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
package quests.Q10731_TheMinstrelsSongPart6;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Minstrel's Song, Part 6 (10731)
 * @author Altur
 */
public class Q10731_TheMinstrelsSongPart6 extends Quest
{
	// NPCs
	private static final int TULESIR = 33958;
	private static final int KARGOS = 33821;
	private static final int VANGUARD_MEMBER = 33165;
	private static final int HARP_ZU_HESTUI = 34014;
	
	// Items
	private static final int MINSTREL_TELEPORT_SCROLL = 40224;
	private static final int STEEL_DOOR_GUILD_COIN = 37045;
	
	// Locations
	private static final Location RUNE_TOWNSHIP = new Location(40325, -48453, -768, 39955);
	private static final Location NATIONAL_CEMETERY = new Location(185732, 20407, -3336, 0);
	private static final Location BLAZING_SWAMP = new Location(152806, -15156, -4384, 17477);
	private static final Location ADEN = new Location(147041, 25644, -2008, 56848);
	
	// Misc
	private static final int MIN_LEVEL = 97;
	private static final int MAX_LEVEL = 99;
	
	public Q10731_TheMinstrelsSongPart6()
	{
		super(10731);
		addStartNpc(TULESIR);
		addTalkId(TULESIR, KARGOS, VANGUARD_MEMBER, HARP_ZU_HESTUI);
		registerQuestItems(MINSTREL_TELEPORT_SCROLL);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, getNoQuestMsg(null));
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
			case "troubadour_borematue_q10731_02.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // Journal step 1 is the invitation itself, granted outside this quest, so it opens on step 2.
				htmltext = event;
				break;
			}
			case "troubadour_borematue_q10731_03.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(2))
				{
					player.teleToLocation(RUNE_TOWNSHIP);
				}
				break;
			}
			case "kargos_q10731_02.htm":
			{
				if (!qs.isCond(2) || (player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				qs.setCond(3, true);
				htmltext = event;
				break;
			}
			case "kargos_q10731_03.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(3))
				{
					player.teleToLocation(NATIONAL_CEMETERY);
				}
				break;
			}
			case "sol_3rd_enter_q10731_02.htm":
			{
				if (!qs.isCond(3) || (player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				qs.setCond(4, true);
				htmltext = event;
				break;
			}
			case "sol_3rd_enter_q10731_03.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(4))
				{
					player.teleToLocation(BLAZING_SWAMP);
				}
				break;
			}
			case "harpe_zu_hestui_q10731_02.htm":
			{
				if (!qs.isCond(4) || (player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				qs.setCond(5, true);
				htmltext = event;
				break;
			}
			case "harpe_zu_hestui_q10731_03.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(5))
				{
					player.teleToLocation(ADEN);
				}
				break;
			}
			case "troubadour_borematue_q10731_05.htm":
			{
				if (!qs.isStarted() || !qs.isCond(5) || (player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				// The block extracted for this quest comes from a later chronicle pack (fafurion), which pays
				// 100506183 exp / 241212 sp / 65136 adena / 5x each of three teleport scrolls (items 47061-47063).
				// None of those three teleport scroll items exist anywhere in this branch's own item data, and
				// this branch's own client quest dump (client_01.0_Ertheia_10731.txt) lists a different reward
				// for the same quest id: 30252600 exp, 7260 sp and 30x Steel Door Guild Coin, with no adena and
				// no teleport scrolls. This branch's own client rules, so that is what is granted here.
				addExpAndSp(player, 30252600, 7260);
				giveItems(player, STEEL_DOOR_GUILD_COIN, 30);
				takeItems(player, MINSTREL_TELEPORT_SCROLL, -1);
				qs.exitQuest(false, true);
				htmltext = event;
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
				if (npc.getId() == TULESIR)
				{
					htmltext = "troubadour_borematue_q10731_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case TULESIR:
					{
						if (qs.isCond(2))
						{
							htmltext = "troubadour_borematue_q10731_03.htm";
						}
						else if (qs.isCond(5) && (player.getLevel() >= MIN_LEVEL) && (player.getLevel() <= MAX_LEVEL))
						{
							htmltext = "troubadour_borematue_q10731_04.htm";
						}
						break;
					}
					case KARGOS:
					{
						if (qs.isCond(2) && (player.getLevel() >= MIN_LEVEL) && (player.getLevel() <= MAX_LEVEL))
						{
							htmltext = "kargos_q10731_01.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "kargos_q10731_03.htm";
						}
						break;
					}
					case VANGUARD_MEMBER:
					{
						if (qs.isCond(3) && (player.getLevel() >= MIN_LEVEL) && (player.getLevel() <= MAX_LEVEL))
						{
							htmltext = "sol_3rd_enter_q10731_01.htm";
						}
						else if (qs.isCond(4))
						{
							htmltext = "sol_3rd_enter_q10731_03.htm";
						}
						break;
					}
					case HARP_ZU_HESTUI:
					{
						if (qs.isCond(4) && (player.getLevel() >= MIN_LEVEL) && (player.getLevel() <= MAX_LEVEL))
						{
							htmltext = "harpe_zu_hestui_q10731_01.htm";
						}
						else if (qs.isCond(5))
						{
							htmltext = "harpe_zu_hestui_q10731_03.htm";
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
}
