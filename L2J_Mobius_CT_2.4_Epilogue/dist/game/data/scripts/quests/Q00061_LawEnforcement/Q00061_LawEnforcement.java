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
package quests.Q00061_LawEnforcement;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Law Enforcement (61)
 * @author Adry_85, Mobius
 */
public class Q00061_LawEnforcement extends Quest
{
	// NPCs
	private static final int LIANE = 32222;
	private static final int KEKROPUS = 32138;
	private static final int EINDBURGH = 32469;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	
	public Q00061_LawEnforcement()
	{
		super(61, "Law Enforcement");
		addStartNpc(LIANE);
		addTalkId(LIANE, KEKROPUS, EINDBURGH);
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
			case "32222-02.htm":
			{
				htmltext = event;
				break;
			}
			case "32222-03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (player.getPlayerClass() == PlayerClass.INSPECTOR))
				{
					qs.setMemoState(1);
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "32138-01.html":
			case "32138-02.html":
			{
				if (qs.isMemoState(1))
				{
					htmltext = event;
				}
				break;
			}
			case "32138-03.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					htmltext = event;
				}
				break;
			}
			case "32138-04.html":
			case "32138-05.html":
			case "32138-06.html":
			case "32138-07.html":
			{
				if (qs.isMemoState(2) || qs.isMemoState(3))
				{
					htmltext = event;
				}
				break;
			}
			case "32138-08.html":
			{
				if (qs.isMemoState(2) || qs.isMemoState(3))
				{
					qs.setMemoState(4);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "32138-09.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(3);
					htmltext = event;
				}
				break;
			}
			case "32469-02.html":
			{
				if (qs.isMemoState(4))
				{
					qs.setMemoState(5);
					htmltext = event;
				}
				break;
			}
			case "32469-03.html":
			case "32469-04.html":
			case "32469-05.html":
			case "32469-06.html":
			case "32469-07.html":
			{
				if (qs.isMemoState(5))
				{
					htmltext = event;
				}
				break;
			}
			case "32469-08.html":
			case "32469-09.html":
			{
				if (qs.isMemoState(5) && (player.getPlayerClass() == PlayerClass.INSPECTOR))
				{
					player.setPlayerClass(136);
					
					// SystemMessage and cast skill is done by setClassId
					player.broadcastUserInfo();
					giveAdena(player, 26000, true);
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
		final int npcId = npc.getId();
		String htmltext = getNoQuestMsg(player);
		if (qs.isCompleted() && (npcId == LIANE))
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		else if (qs.isCreated())
		{
			if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = "32222-05.htm";
			}
			else if (player.getPlayerClass() == PlayerClass.INSPECTOR)
			{
				return getHtm(player, "32222-01.htm").replace("%name%", player.getName());
			}
			else
			{
				htmltext = "32222-04.htm";
			}
		}
		else if (qs.isStarted())
		{
			switch (npcId)
			{
				case LIANE:
				{
					if (qs.isMemoState(1))
					{
						htmltext = "32222-06.html";
					}
					break;
				}
				case KEKROPUS:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = "32138-01.html";
							break;
						}
						case 2:
						{
							htmltext = "32138-03.html";
							break;
						}
						case 3:
						{
							htmltext = "32138-10.html";
							break;
						}
						case 4:
						{
							htmltext = "32138-10.html";
							break;
						}
					}
					break;
				}
				case EINDBURGH:
				{
					if (qs.isMemoState(4))
					{
						return getHtm(player, "32469-01.html").replace("%name%", player.getName());
					}
					
					if (qs.isMemoState(5))
					{
						htmltext = "32469-02.html";
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
}
