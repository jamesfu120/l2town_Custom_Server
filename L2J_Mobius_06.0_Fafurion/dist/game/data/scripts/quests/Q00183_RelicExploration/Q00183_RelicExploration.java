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
package quests.Q00183_RelicExploration;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00184_ArtOfPersuasion.Q00184_ArtOfPersuasion;
import quests.Q00185_NikolasCooperation.Q00185_NikolasCooperation;

/**
 * Relic Exploration (183)
 * @author ivantotov, Mobius
 */
public class Q00183_RelicExploration extends Quest
{
	// NPCs
	private static final int HEAD_BLACKSMITH_KUSTO = 30512;
	private static final int MAESTRO_NIKOLA = 30621;
	private static final int RESEARCHER_LORAIN = 30673;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	private static final int MAX_LEVEL_FOR_EXP_SP = 46;
	
	public Q00183_RelicExploration()
	{
		super(183);
		addStartNpc(HEAD_BLACKSMITH_KUSTO);
		addTalkId(HEAD_BLACKSMITH_KUSTO, RESEARCHER_LORAIN, MAESTRO_NIKOLA);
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
			case "head_blacksmith_kusto_q0183_04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				htmltext = event;
				break;
			}
			case "head_blacksmith_kusto_q0183_02.htm":
			{
				htmltext = event;
				break;
			}
			case "maestro_nikola_q0183_02.html":
			{
				if (qs.isMemoState(2))
				{
					giveAdena(player, 26866, true);
					if (player.getLevel() < MAX_LEVEL_FOR_EXP_SP)
					{
						addExpAndSp(player, 60000, 3000);
					}
					
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "researcher_lorain_q0183_02.html":
			case "researcher_lorain_q0183_03.html":
			{
				if (qs.isMemoState(1))
				{
					htmltext = event;
				}
				break;
			}
			case "researcher_lorain_q0183_04.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "Contract":
			{
				final QuestState qs184 = player.getQuestState(Q00184_ArtOfPersuasion.class.getSimpleName());
				final QuestState qs185 = player.getQuestState(Q00185_NikolasCooperation.class.getSimpleName());
				final Quest quest = ScriptManager.getInstance().getScript(Q00184_ArtOfPersuasion.class.getSimpleName());
				if ((quest != null) && (qs184 == null) && (qs185 == null))
				{
					quest.notifyEvent("maestro_nikola_q0184_03.htm", npc, player);
				}
				break;
			}
			case "Consideration":
			{
				final QuestState qs184 = player.getQuestState(Q00184_ArtOfPersuasion.class.getSimpleName());
				final QuestState qs185 = player.getQuestState(Q00185_NikolasCooperation.class.getSimpleName());
				final Quest quest = ScriptManager.getInstance().getScript(Q00185_NikolasCooperation.class.getSimpleName());
				if ((quest != null) && (qs184 == null) && (qs185 == null))
				{
					quest.notifyEvent("maestro_nikola_q0185_03.htm", npc, player);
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
		if (qs.isCreated())
		{
			if (npc.getId() == HEAD_BLACKSMITH_KUSTO)
			{
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "head_blacksmith_kusto_q0183_01.htm" : "head_blacksmith_kusto_q0183_03.html";
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case HEAD_BLACKSMITH_KUSTO:
				{
					htmltext = "head_blacksmith_kusto_q0183_05.html";
					break;
				}
				case MAESTRO_NIKOLA:
				{
					if (qs.isMemoState(2))
					{
						htmltext = "maestro_nikola_q0183_01.html";
					}
					break;
				}
				case RESEARCHER_LORAIN:
				{
					if (qs.isMemoState(1))
					{
						htmltext = "researcher_lorain_q0183_01.html";
					}
					else if (qs.isMemoState(2))
					{
						htmltext = "researcher_lorain_q0183_05.html";
					}
					break;
				}
			}
		}
		else if (qs.isCompleted())
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		
		return htmltext;
	}
}
