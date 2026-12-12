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
package quests.Q00176_StepsForHonor;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Steps for Honor (176)
 * @author malyelfik, Mobius
 */
public class Q00176_StepsForHonor extends Quest
{
	// NPC
	private static final int RAPIDUS = 36479;
	
	// Item
	private static final int CLOAK = 14603;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	public Q00176_StepsForHonor()
	{
		super(176, "Steps for honor");
		addStartNpc(RAPIDUS);
		addTalkId(RAPIDUS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && event.equalsIgnoreCase("pvp_merchant_lepidus_q0176_04.html"))
		{
			qs.startQuest();
			return event;
		}
		
		return null;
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
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "pvp_merchant_lepidus_q0176_03.html" : "pvp_merchant_lepidus_q0176_02.html";
				break;
			}
			case State.STARTED:
			{
				if (TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "pvp_merchant_lepidus_q0176_05.html";
				}
				
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "pvp_merchant_lepidus_q0176_06.html";
						break;
					}
					case 2:
					{
						qs.setCond(3, true);
						htmltext = "pvp_merchant_lepidus_q0176_07.html";
						break;
					}
					case 3:
					{
						htmltext = "pvp_merchant_lepidus_q0176_08.html";
						break;
					}
					case 4:
					{
						qs.setCond(5, true);
						htmltext = "pvp_merchant_lepidus_q0176_09.html";
						break;
					}
					case 5:
					{
						htmltext = "pvp_merchant_lepidus_q0176_10.html";
						break;
					}
					case 6:
					{
						qs.setCond(7, true);
						htmltext = "pvp_merchant_lepidus_q0176_11.html";
						break;
					}
					case 7:
					{
						htmltext = "pvp_merchant_lepidus_q0176_12.html";
						break;
					}
					case 8:
					{
						giveItems(player, CLOAK, 1);
						qs.exitQuest(false, true);
						htmltext = "pvp_merchant_lepidus_q0176_13.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "pvp_merchant_lepidus_q0176_01.html";
				break;
			}
		}
		
		return htmltext;
	}
}
