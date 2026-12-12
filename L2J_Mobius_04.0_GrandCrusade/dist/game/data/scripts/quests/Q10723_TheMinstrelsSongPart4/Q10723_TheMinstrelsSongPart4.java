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
package quests.Q10723_TheMinstrelsSongPart4;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * The Minstrel's Song, Part 4 (10723)
 * @author Altur
 */
public class Q10723_TheMinstrelsSongPart4 extends Quest
{
	// NPCs
	private static final int MARMIE = 33957;
	private static final int TAPOY = 30499;
	
	// Item
	private static final int ISLE_OF_SOULS_TELEPORT_SCROLL = 47059;
	
	// Location
	private static final Location GLUDIN_VILLAGE = new Location(-82954, 155618, -3180);
	
	// Misc
	private static final int MIN_LEVEL = 93;
	private static final int MAX_LEVEL = 94;
	
	public Q10723_TheMinstrelsSongPart4()
	{
		super(10723);
		addStartNpc(MARMIE);
		addTalkId(MARMIE, TAPOY);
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
		
		final boolean questCreated = qs.isCreated();
		final int playerLevel = player.getLevel();
		final boolean levelInBand = (playerLevel >= MIN_LEVEL) && (playerLevel <= MAX_LEVEL);
		
		String htmltext = null;
		switch (event)
		{
			case "troubadour_mermel_q10723_02.htm":
			{
				// Retail serves this page on every visit while the memo state is unchanged, not only on the first one.
				if (!questCreated && !qs.isCond(1))
				{
					break;
				}
				
				if (!levelInBand)
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				if (questCreated)
				{
					qs.startQuest();
				}
				
				htmltext = event;
				break;
			}
			case "troubadour_mermel_q10723_03.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (!levelInBand)
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "troubadour_mermel_q10723_04.htm":
			{
				// Retail only teleports on this reply, it does not send a page back.
				if (qs.isCond(2))
				{
					player.teleToLocation(GLUDIN_VILLAGE);
				}
				break;
			}
			case "head_blacksmith_tapoy_q10723_02.htm":
			{
				if (!qs.isStarted() || !qs.isCond(2))
				{
					break;
				}
				
				if (!levelInBand)
				{
					htmltext = getNoQuestMsg(player);
					break;
				}
				
				addExpAndSp(player, 44549961, 44547);
				giveAdena(player, 58707, true);
				giveItems(player, ISLE_OF_SOULS_TELEPORT_SCROLL, 5);
				qs.exitQuest(false, true);
				htmltext = event;
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int playerLevel = player.getLevel();
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == MARMIE)
				{
					htmltext = "troubadour_mermel_q10723_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				// Retail gates the pages of this state on the same level band as the start condition.
				if ((playerLevel < MIN_LEVEL) || (playerLevel > MAX_LEVEL))
				{
					break;
				}
				
				if (npc.getId() == MARMIE)
				{
					htmltext = qs.isCond(1) ? "troubadour_mermel_q10723_01.htm" : "troubadour_mermel_q10723_04.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "head_blacksmith_tapoy_q10723_01.htm";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
}
