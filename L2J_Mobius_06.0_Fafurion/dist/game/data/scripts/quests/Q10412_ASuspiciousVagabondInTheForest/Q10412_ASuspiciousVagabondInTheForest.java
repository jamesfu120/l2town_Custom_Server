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
package quests.Q10412_ASuspiciousVagabondInTheForest;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * A Suspicious Vagabond in the Forest (10412)
 * @author St3eT, Trevor The Third
 */
public class Q10412_ASuspiciousVagabondInTheForest extends Quest
{
	// NPCs
	private static final int HATUBA = 33849;
	private static final int ENDAGERED_SUSPICIOUS_VAGABOND = 33850;
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 65;
	private static final int MAX_LEVEL = 70;
	
	// Rewards
	private static final int EXP_REWARD = 9049824;
	private static final int SP_REWARD = 226;
	private static final int GUILD_COINS_REWARD = 3;
	
	public Q10412_ASuspiciousVagabondInTheForest()
	{
		super(10412);
		addStartNpc(HATUBA);
		addTalkId(HATUBA, ENDAGERED_SUSPICIOUS_VAGABOND);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33849-09.htm");
		addCondInCategory(CategoryType.MAGE_GROUP, "33849-09.htm");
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
			case "33849-02.htm":
			case "33849-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33849-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33849-07.html":
			{
				if (qs.isCond(2))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == HATUBA)
				{
					htmltext = "33849-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == HATUBA)
				{
					htmltext = qs.isCond(1) ? "33849-05.html" : "33849-06.html";
				}
				else if ((npc.getId() == ENDAGERED_SUSPICIOUS_VAGABOND) && qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = "33850-01.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == HATUBA)
				{
					htmltext = getAlreadyCompletedMsg(player);
				}
				break;
			}
		}
		
		return htmltext;
	}
}