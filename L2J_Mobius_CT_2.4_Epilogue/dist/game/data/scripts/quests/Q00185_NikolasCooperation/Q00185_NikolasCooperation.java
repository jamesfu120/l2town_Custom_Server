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
package quests.Q00185_NikolasCooperation;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00183_RelicExploration.Q00183_RelicExploration;
import quests.Q00184_ArtOfPersuasion.Q00184_ArtOfPersuasion;

/**
 * Nikola's Cooperation (185)
 * @author ivantotov, Mobius
 */
public class Q00185_NikolasCooperation extends Quest
{
	// NPCs
	private static final int MAESTRO_NIKOLA = 30621;
	private static final int RESEARCHER_LORAIN = 30673;
	private static final int DESTROYED_DEVICE = 32366;
	private static final int ALARM_OF_GIANT = 32367;
	
	// Items
	private static final int METALLOGRAPH = 10363;
	private static final int BROKEN_METAL_PIECES = 10364;
	private static final int NIKOLAS_MAP = 10365;
	
	// Reward
	private static final int LORAINES_CERTIFICATE = 10362;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	private static final int MAX_LEVEL_FOR_EXP_SP = 46;
	
	public Q00185_NikolasCooperation()
	{
		super(185, "Nikola's Cooperation");
		addStartNpc(MAESTRO_NIKOLA);
		addTalkId(MAESTRO_NIKOLA, RESEARCHER_LORAIN, DESTROYED_DEVICE);
		registerQuestItems(METALLOGRAPH, BROKEN_METAL_PIECES, NIKOLAS_MAP);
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
			case "maestro_nikola_q0185_06.htm":
			{
				if (qs.isCreated())
				{
					qs.startQuest();
					qs.setMemoState(1);
					giveItems(player, NIKOLAS_MAP, 1);
					htmltext = event;
				}
				break;
			}
			case "maestro_nikola_q0185_03.htm":
			{
				htmltext = player.getLevel() >= MIN_LEVEL ? event : "maestro_nikola_q0185_03a.htm";
				break;
			}
			case "maestro_nikola_q0185_04.htm":
			case "maestro_nikola_q0185_05.htm":
			{
				htmltext = event;
				break;
			}
			case "researcher_lorain_q0185_02.html":
			{
				if (qs.isMemoState(1))
				{
					htmltext = event;
				}
				break;
			}
			case "researcher_lorain_q0185_03.html":
			{
				if (qs.isMemoState(1))
				{
					takeItems(player, NIKOLAS_MAP, -1);
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "researcher_lorain_q0185_05.html":
			{
				if (qs.isMemoState(2))
				{
					qs.setMemoState(3);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "researcher_lorain_q0185_08.html":
			{
				if (qs.isMemoState(6))
				{
					htmltext = event;
				}
				break;
			}
			case "researcher_lorain_q0185_09.html":
			{
				if (qs.isMemoState(6))
				{
					if (hasQuestItems(player, METALLOGRAPH))
					{
						giveItems(player, LORAINES_CERTIFICATE, 1);
						qs.exitQuest(false, true);
						htmltext = event;
					}
					else
					{
						htmltext = "researcher_lorain_q0185_10.html";
						qs.exitQuest(false, true);
					}
					
					giveAdena(player, 72527, true);
					if (player.getLevel() < MAX_LEVEL_FOR_EXP_SP)
					{
						addExpAndSp(player, 203717, 14032);
					}
				}
				break;
			}
			case "broken_controller_q0185_03.html":
			{
				if (qs.isMemoState(3) && !npc.getVariables().getBoolean("SPAWNED", false))
				{
					npc.getVariables().set("SPAWNED", true);
					npc.getVariables().set("PLAYER_ID", player.getObjectId());
					final Npc alarm = addSpawn(ALARM_OF_GIANT, player.getX() + 80, player.getY() + 60, player.getZ(), 16384, false, 0);
					alarm.getVariables().set("player0", player);
					alarm.getVariables().set("npc0", npc);
				}
				break;
			}
			case "broken_controller_q0185_06.html":
			{
				if (qs.isMemoState(4))
				{
					giveItems(player, METALLOGRAPH, 1);
					qs.setMemoState(6);
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "broken_controller_q0185_08.html":
			{
				if (qs.isMemoState(5))
				{
					giveItems(player, BROKEN_METAL_PIECES, 1);
					qs.setMemoState(6);
					qs.setCond(5, true);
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
		final int memoState = qs.getMemoState();
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (npc.getId() == MAESTRO_NIKOLA)
			{
				final QuestState q183 = player.getQuestState(Q00183_RelicExploration.class.getSimpleName());
				final QuestState q184 = player.getQuestState(Q00184_ArtOfPersuasion.class.getSimpleName());
				final QuestState q185 = player.getQuestState(Q00185_NikolasCooperation.class.getSimpleName());
				if ((q183 != null) && q183.isCompleted() && (q184 != null) && (q185 != null))
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "maestro_nikola_q0185_01.htm" : "maestro_nikola_q0185_02.htm";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case MAESTRO_NIKOLA:
				{
					if (memoState == 1)
					{
						htmltext = "maestro_nikola_q0185_07.html";
					}
					break;
				}
				case RESEARCHER_LORAIN:
				{
					if (memoState == 1)
					{
						htmltext = "researcher_lorain_q0185_01.html";
					}
					else if (memoState == 2)
					{
						htmltext = "researcher_lorain_q0185_04.html";
					}
					else if ((memoState >= 3) && (memoState <= 5))
					{
						htmltext = "researcher_lorain_q0185_06.html";
					}
					else if (memoState == 6)
					{
						htmltext = "researcher_lorain_q0185_07.html";
					}
					break;
				}
				case DESTROYED_DEVICE:
				{
					if (memoState == 3)
					{
						if (!npc.getVariables().getBoolean("SPAWNED", false))
						{
							htmltext = "broken_controller_q0185_01.html";
						}
						else if (npc.getVariables().getInt("PLAYER_ID") == player.getObjectId())
						{
							htmltext = "broken_controller_q0185_03.html";
						}
						else
						{
							htmltext = "broken_controller_q0185_04.html";
						}
					}
					else if (memoState == 4)
					{
						htmltext = "broken_controller_q0185_05.html";
					}
					else if (memoState == 5)
					{
						htmltext = "broken_controller_q0185_07.html";
					}
					break;
				}
			}
		}
		else if (qs.isCompleted() && (npc.getId() == MAESTRO_NIKOLA))
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		
		return htmltext;
	}
}
