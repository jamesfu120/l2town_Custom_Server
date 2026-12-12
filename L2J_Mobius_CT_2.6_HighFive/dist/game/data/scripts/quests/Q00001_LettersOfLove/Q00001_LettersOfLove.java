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
package quests.Q00001_LettersOfLove;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * Letters of Love (1)
 * @author Mobius
 */
public class Q00001_LettersOfLove extends Quest
{
	// NPCs
	private static final int DARIN = 30048;
	private static final int ROXXY = 30006;
	private static final int BAULRO = 30033;
	
	// Items
	private static final int DARINS_LETTER = 687;
	private static final int ROXXYS_KERCHIEF = 688;
	private static final int DARINS_RECEIPT = 1079;
	private static final int BAULROS_POTION = 1080;
	private static final int NECKLACE_OF_KNOWLEDGE = 906;
	
	// Misc
	private static final int MIN_LEVEL = 2;
	private static final int GUIDE_MISSION = 41;
	
	public Q00001_LettersOfLove()
	{
		super(1);
		addStartNpc(DARIN);
		addTalkId(DARIN, ROXXY, BAULRO);
		registerQuestItems(DARINS_LETTER, ROXXYS_KERCHIEF, DARINS_RECEIPT, BAULROS_POTION);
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
			case "30048-03.html":
			case "30048-04.html":
			case "30048-05.html":
			{
				htmltext = event;
				break;
			}
			case "30048-06.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					giveItems(player, DARINS_LETTER, 1);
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
				htmltext = (player.getLevel() < MIN_LEVEL) ? "30048-01.html" : "30048-02.html";
				break;
			}
			case State.STARTED:
			{
				final int npcId = npc.getId();
				switch (qs.getCond())
				{
					case 1:
					{
						if (npcId == DARIN)
						{
							htmltext = "30048-07.html";
						}
						else if (npcId == ROXXY)
						{
							if (hasQuestItems(player, DARINS_LETTER) && !hasQuestItems(player, ROXXYS_KERCHIEF))
							{
								takeItems(player, DARINS_LETTER, -1);
								giveItems(player, ROXXYS_KERCHIEF, 1);
								qs.setCond(2, true);
								htmltext = "30006-01.html";
							}
						}
						break;
					}
					case 2:
					{
						if (npcId == DARIN)
						{
							if (hasQuestItems(player, ROXXYS_KERCHIEF))
							{
								takeItems(player, ROXXYS_KERCHIEF, -1);
								giveItems(player, DARINS_RECEIPT, 1);
								qs.setCond(3, true);
								htmltext = "30048-08.html";
							}
						}
						else if (npcId == ROXXY)
						{
							if (hasQuestItems(player, ROXXYS_KERCHIEF))
							{
								htmltext = "30006-02.html";
							}
						}
						break;
					}
					case 3:
					{
						switch (npcId)
						{
							case DARIN:
							{
								htmltext = hasQuestItems(player, DARINS_RECEIPT) ? "30048-09.html" : "30048-07.html";
								break;
							}
							case ROXXY:
							{
								if (hasQuestItems(player, DARINS_RECEIPT) || hasQuestItems(player, BAULROS_POTION))
								{
									htmltext = "30006-03.html";
								}
								break;
							}
							case BAULRO:
							{
								if (hasQuestItems(player, DARINS_RECEIPT))
								{
									takeItems(player, DARINS_RECEIPT, -1);
									giveItems(player, BAULROS_POTION, 1);
									qs.setCond(4, true);
									htmltext = "30033-01.html";
								}
								else if (hasQuestItems(player, BAULROS_POTION))
								{
									htmltext = "30033-02.html";
								}
								break;
							}
						}
						break;
					}
					case 4:
					{
						switch (npcId)
						{
							case DARIN:
							{
								if (!hasQuestItems(player, BAULROS_POTION))
								{
									htmltext = "30048-07.html";
									break;
								}
								
								// Newbie Guide.
								final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
								if (newbieGuide != null)
								{
									final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
									if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
									{
										setNRMemo(newbieGuideQs, GUIDE_MISSION);
										setNRMemoState(newbieGuideQs, GUIDE_MISSION, 1);
										showOnScreenMsg(player, NpcStringId.DELIVERY_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
									}
									else
									{
										final int memoState = getNRMemoState(newbieGuideQs, GUIDE_MISSION);
										if ((memoState % 10) != 1)
										{
											setNRMemo(newbieGuideQs, GUIDE_MISSION);
											setNRMemoState(newbieGuideQs, GUIDE_MISSION, memoState + 1);
											showOnScreenMsg(player, NpcStringId.DELIVERY_DUTY_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
										}
									}
								}
								
								giveItems(player, NECKLACE_OF_KNOWLEDGE, 1);
								addExpAndSp(player, 5672, 446);
								giveAdena(player, 2466, false);
								qs.exitQuest(false, true);
								htmltext = "30048-10.html";
								break;
							}
							case BAULRO:
							{
								if (hasQuestItems(player, BAULROS_POTION))
								{
									htmltext = "30033-02.html";
								}
								break;
							}
							case ROXXY:
							{
								if (hasQuestItems(player, BAULROS_POTION))
								{
									htmltext = "30006-03.html";
								}
								break;
							}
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
