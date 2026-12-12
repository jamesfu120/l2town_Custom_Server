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
package quests.Q00362_BardsMandolin;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Bard's Mandolin (362)
 * @author Adry_85, Mobius
 */
public class Q00362_BardsMandolin extends Quest
{
	// NPCs
	private static final int WOODROW = 30837;
	private static final int NANARIN = 30956;
	private static final int SWAN = 30957;
	private static final int GALION = 30958;
	
	// Items
	private static final int SWANS_FLUTE = 4316;
	private static final int SWANS_LETTER = 4317;
	private static final int THEME_OF_JOURNEY = 4410;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	
	public Q00362_BardsMandolin()
	{
		super(362, "Bard's Mandolin");
		addStartNpc(SWAN);
		addTalkId(SWAN, GALION, WOODROW, NANARIN);
		registerQuestItems(SWANS_FLUTE, SWANS_LETTER);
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
			case "swan_q0362_03.htm":
			{
				qs.startQuest();
				qs.setMemoState(1);
				htmltext = event;
				break;
			}
			case "swan_q0362_07.html":
			case "swan_q0362_08.html":
			{
				if (qs.isMemoState(5))
				{
					giveAdena(player, 10000, true);
					rewardItems(player, THEME_OF_JOURNEY, 1);
					qs.exitQuest(true, true);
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
				if (npc.getId() == SWAN)
				{
					htmltext = (player.getLevel() >= MIN_LEVEL) ? "swan_q0362_01.htm" : "swan_q0362_02.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case SWAN:
					{
						switch (qs.getMemoState())
						{
							case 1:
							case 2:
							{
								htmltext = "swan_q0362_04.html";
								break;
							}
							case 3:
							{
								qs.setCond(4, true);
								qs.setMemoState(4);
								giveItems(player, SWANS_LETTER, 1);
								htmltext = "swan_q0362_05.html";
								break;
							}
							case 4:
							{
								htmltext = "swan_q0362_05.html";
								break;
							}
							case 5:
							{
								htmltext = "swan_q0362_06.html";
								break;
							}
						}
						break;
					}
					case GALION:
					{
						if (qs.isMemoState(2))
						{
							qs.setMemoState(3);
							qs.setCond(3, true);
							giveItems(player, SWANS_FLUTE, 1);
							htmltext = "galion_q0362_01.html";
						}
						else if (qs.getMemoState() >= 3)
						{
							htmltext = "galion_q0362_02.html";
						}
						break;
					}
					case WOODROW:
					{
						if (qs.isMemoState(1))
						{
							qs.setMemoState(2);
							qs.setCond(2, true);
							htmltext = "woodrow_q0362_01.html";
						}
						else if (qs.isMemoState(2))
						{
							htmltext = "woodrow_q0362_02.html";
						}
						else if (qs.getMemoState() >= 3)
						{
							htmltext = "woodrow_q0362_03.html";
						}
						break;
					}
					case NANARIN:
					{
						if (qs.isMemoState(4) && hasQuestItems(player, SWANS_FLUTE, SWANS_LETTER))
						{
							qs.setMemoState(5);
							qs.setCond(5, true);
							takeItems(player, SWANS_FLUTE, -1);
							takeItems(player, SWANS_LETTER, -1);
							htmltext = "nanarin_q0362_01.html";
						}
						else if (qs.getMemoState() >= 5)
						{
							htmltext = "nanarin_q0362_02.html";
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
