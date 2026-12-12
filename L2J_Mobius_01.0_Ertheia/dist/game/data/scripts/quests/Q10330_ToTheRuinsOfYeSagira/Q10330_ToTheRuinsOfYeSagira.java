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
package quests.Q10330_ToTheRuinsOfYeSagira;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import quests.Q10329_BackupSeekers.Q10329_BackupSeekers;

/**
 * To the Ruins of Ye Sagira (10330)
 * @author Gladicek, Trevor The Third
 */
public class Q10330_ToTheRuinsOfYeSagira extends Quest
{
	// NPCs
	private static final int ATRAN = 33448;
	private static final int LAKCIS = 32977;
	
	// Items
	private static final int LEATHER_SHIRT = 22;
	private static final int LEATHER_PANTS = 29;
	
	// Misc
	private static final int MIN_LEVEL = 8;
	private static final int MAX_LEVEL = 20;
	
	// Rewards
	private static final int EXP_REWARD = 23000;
	private static final int SP_REWARD = 5;
	private static final int ADENA_REWARD = 62000;
	private static final int SHIRT_REWARD = 1;
	private static final int PANTS_REWARD = 1;
	
	public Q10330_ToTheRuinsOfYeSagira()
	{
		super(10330);
		addStartNpc(ATRAN);
		addTalkId(ATRAN, LAKCIS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33448-05.html");
		addCondCompletedQuest(Q10329_BackupSeekers.class.getSimpleName(), "33448-05.html");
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
			case "33448-02.htm":
			case "32977-02.html":
			{
				htmltext = event;
				break;
			}
			case "33448-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				htmltext = event;
				break;
			}
			case "32977-03.html":
			{
				if (qs.isStarted())
				{
					showOnScreenMsg(player, NpcStringId.ARMOR_HAS_BEEN_ADDED_TO_YOUR_INVENTORY, ExShowScreenMessage.TOP_CENTER, 4500);
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					giveItems(player, LEATHER_SHIRT, SHIRT_REWARD);
					giveItems(player, LEATHER_PANTS, PANTS_REWARD);
					qs.exitQuest(false, true);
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
		String htmltext = null;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = npc.getId() == ATRAN ? "33448-01.htm" : "32977-04.html";
				break;
			}
			case State.STARTED:
			{
				htmltext = npc.getId() == ATRAN ? "33448-04.html" : "32977-01.html";
				break;
			}
			case State.COMPLETED:
			{
				htmltext = npc.getId() == ATRAN ? "33448-06.html" : "32977-05.html";
				break;
			}
		}
		
		return htmltext;
	}
}
