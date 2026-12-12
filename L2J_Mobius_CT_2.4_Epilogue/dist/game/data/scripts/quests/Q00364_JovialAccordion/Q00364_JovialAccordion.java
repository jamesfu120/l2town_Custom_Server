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
package quests.Q00364_JovialAccordion;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Jovial Accordion (364)
 * @author Adry_85, Mobius
 */
public class Q00364_JovialAccordion extends Quest
{
	// NPCs
	private static final int SABRIN = 30060;
	private static final int XABER = 30075;
	private static final int SWAN = 30957;
	private static final int BARBADO = 30959;
	private static final int BEER_CHEST = 30960;
	private static final int CLOTH_CHEST = 30961;
	
	// Items
	private static final int STOLEN_BLACK_BEER = 4321;
	private static final int STOLEN_EVENT_CLOTHES = 4322;
	private static final int CLOTHES_CHEST_KEY = 4323;
	private static final int BEER_CHEST_KEY = 4324;
	private static final int THEME_OF_THE_FEAST = 4421;
	
	// Misc
	private static final int MIN_LEVEL = 15;
	
	public Q00364_JovialAccordion()
	{
		super(364, "Jovial Accordion");
		addStartNpc(BARBADO);
		addTalkId(BARBADO, BEER_CHEST, CLOTH_CHEST, SABRIN, XABER, SWAN);
		registerQuestItems(STOLEN_BLACK_BEER, STOLEN_EVENT_CLOTHES, CLOTHES_CHEST_KEY, BEER_CHEST_KEY);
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
			case "START":
			{
				if (player.getLevel() >= MIN_LEVEL)
				{
					qs.startQuest();
					qs.setMemoState(1);
					htmltext = "barbado_q0364_02.htm";
				}
				else
				{
					htmltext = "barbado_q0364_03.htm";
				}
				break;
			}
			case "OPEN_CHEST":
			{
				if (hasQuestItems(player, BEER_CHEST_KEY))
				{
					if (getRandomBoolean())
					{
						giveItems(player, STOLEN_BLACK_BEER, 1);
						htmltext = "beer_chest_q0364_02.html";
					}
					else
					{
						htmltext = "beer_chest_q0364_04.html";
					}
					
					takeItems(player, BEER_CHEST_KEY, -1);
				}
				else
				{
					htmltext = "beer_chest_q0364_03.html";
				}
				break;
			}
			case "OPEN_CLOTH_CHEST":
			{
				if (hasQuestItems(player, CLOTHES_CHEST_KEY))
				{
					if (getRandomBoolean())
					{
						giveItems(player, STOLEN_EVENT_CLOTHES, 1);
						htmltext = "cloth_chest_q0364_02.html";
					}
					else
					{
						htmltext = "cloth_chest_q0364_04.html";
					}
					
					takeItems(player, CLOTHES_CHEST_KEY, -1);
				}
				else
				{
					htmltext = "cloth_chest_q0364_03.html";
				}
				break;
			}
			case "swan_q0364_02.html":
			{
				giveItems(player, CLOTHES_CHEST_KEY, 1);
				giveItems(player, BEER_CHEST_KEY, 1);
				qs.setMemoState(2);
				qs.setCond(2, true);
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
				if (npc.getId() == BARBADO)
				{
					htmltext = "barbado_q0364_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case BARBADO:
					{
						switch (qs.getMemoState())
						{
							case 1:
							case 2:
							case 3:
							case 4:
							{
								htmltext = "barbado_q0364_04.html";
								break;
							}
							case 5:
							{
								rewardItems(player, THEME_OF_THE_FEAST, 1);
								qs.exitQuest(true, true);
								htmltext = "barbado_q0364_05.html";
								break;
							}
						}
						break;
					}
					case BEER_CHEST:
					{
						htmltext = "beer_chest_q0364_01.html";
						break;
					}
					case CLOTH_CHEST:
					{
						htmltext = "cloth_chest_q0364_01.html";
						break;
					}
					case SABRIN:
					{
						if (hasQuestItems(player, STOLEN_BLACK_BEER))
						{
							takeItems(player, STOLEN_BLACK_BEER, -1);
							htmltext = "sabrin_q0364_01.html";
							if (qs.isMemoState(2))
							{
								qs.setMemoState(3);
							}
							else if (qs.isMemoState(3))
							{
								qs.setMemoState(4);
							}
						}
						else
						{
							htmltext = "sabrin_q0364_02.html";
						}
						break;
					}
					case XABER:
					{
						if (hasQuestItems(player, STOLEN_EVENT_CLOTHES))
						{
							takeItems(player, STOLEN_EVENT_CLOTHES, -1);
							htmltext = "xaber_q0364_01.html";
							if (qs.isMemoState(2))
							{
								qs.setMemoState(3);
							}
							else if (qs.isMemoState(3))
							{
								qs.setMemoState(4);
							}
						}
						else
						{
							htmltext = "xaber_q0364_02.html";
						}
						break;
					}
					case SWAN:
					{
						switch (qs.getMemoState())
						{
							case 1:
							{
								htmltext = "swan_q0364_01.html";
								break;
							}
							case 2:
							case 3:
							{
								if (hasAtLeastOneQuestItem(player, BEER_CHEST_KEY, CLOTHES_CHEST_KEY, STOLEN_BLACK_BEER, STOLEN_EVENT_CLOTHES))
								{
									htmltext = "swan_q0364_03.html";
								}
								else if (!hasQuestItems(player, BEER_CHEST_KEY, CLOTHES_CHEST_KEY, STOLEN_BLACK_BEER, STOLEN_EVENT_CLOTHES))
								{
									if (qs.isMemoState(2))
									{
										playSound(player, QuestSound.ITEMSOUND_QUEST_GIVEUP);
										qs.exitQuest(true, true);
										htmltext = "swan_q0364_06.html";
									}
									else
									{
										qs.setMemoState(5);
										qs.setCond(3, true);
										htmltext = "swan_q0364_05.html";
									}
								}
								break;
							}
							case 4:
							{
								if (!hasQuestItems(player, BEER_CHEST_KEY, CLOTHES_CHEST_KEY, STOLEN_BLACK_BEER, STOLEN_EVENT_CLOTHES))
								{
									qs.setMemoState(5);
									qs.setCond(3, true);
									giveAdena(player, 100, true);
									htmltext = "swan_q0364_04.html";
								}
								break;
							}
							case 5:
							{
								htmltext = "swan_q0364_07.html";
								break;
							}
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
