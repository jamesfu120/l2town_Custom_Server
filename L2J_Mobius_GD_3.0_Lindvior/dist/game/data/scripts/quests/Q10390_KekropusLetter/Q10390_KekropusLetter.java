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
package quests.Q10390_KekropusLetter;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;

import quests.Q10360_CertificationOfFate.Q10360_CertificationOfFate;

/**
 * Kekropus' Letter (10390)
 * @author St3eT, Trevor The Third
 */
public class Q10390_KekropusLetter extends Quest
{
	// NPCs
	private static final int RAYMOND = 30289;
	private static final int RAINS = 30288;
	private static final int TOBIAS = 30297;
	private static final int DRIKUS = 30505;
	private static final int MENDIO = 30504;
	private static final int GERSHWIN = 32196;
	private static final int ESRANDELL = 30158;
	private static final int ELLENIA = 30155;
	private static final int BATHIS = 30332;
	private static final int GOSTA = 30916;
	private static final int ELI = 33858;
	
	// Items
	private static final int KEKROPUS_LETTER = 36706;
	private static final int SOE_HAINE = 37112;
	private static final int SOE_ALLIGATOR_ISLAND = 37025;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 40;
	private static final int MAX_LEVEL = 45;
	
	// Rewards
	private static final int EXP_REWARD = 370440;
	private static final int SP_REWARD = 3704;
	private static final int GUILD_COINS_REWARD = 21;
	
	public Q10390_KekropusLetter()
	{
		super(10390);
		addStartNpc(RAYMOND, RAINS, TOBIAS, DRIKUS, MENDIO, GERSHWIN, ESRANDELL, ELLENIA);
		addTalkId(RAYMOND, RAINS, TOBIAS, DRIKUS, MENDIO, GERSHWIN, ESRANDELL, ELLENIA, BATHIS, GOSTA, ELI);
		addCondCompletedQuest(Q10360_CertificationOfFate.class.getSimpleName(), "");
		registerQuestItems(KEKROPUS_LETTER, SOE_HAINE, SOE_ALLIGATOR_ISLAND);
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
			case "30289-03.htm":
			case "30288-03.htm":
			case "30297-03.htm":
			case "30505-03.htm":
			case "30504-03.htm":
			case "32196-03.htm":
			case "30158-03.htm":
			case "30155-03.htm":
			case "30916-02.html":
			{
				htmltext = event;
				break;
			}
			case "30289-04.htm":
			case "30288-04.htm":
			case "30297-04.htm":
			case "30505-04.htm":
			case "30504-04.htm":
			case "32196-04.htm":
			case "30158-04.htm":
			case "30155-04.htm":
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
			case "30332-09.html":
			{
				if (qs.isCond(1))
				{
					giveItems(player, KEKROPUS_LETTER, 1);
					htmltext = event;
				}
				break;
			}
			case "popup-letter.html":
			{
				if (qs.isCond(1))
				{
					player.sendPacket(new TutorialShowHtml(getHtm(player, event)));
					player.sendPacket(new PlaySound(3, "Npcdialog1.kekrops_quest_1", 0, 0, 0, 0, 0));
					qs.setCond(2);
					htmltext = "30332-10.html";
				}
				break;
			}
			case "30332-11.html":
			{
				if (qs.isCond(2))
				{
					takeItems(player, KEKROPUS_LETTER, -1);
					giveItems(player, SOE_HAINE, 1);
					qs.setCond(3);
					htmltext = event;
				}
				break;
			}
			case "30916-03.html":
			{
				if (qs.isCond(3))
				{
					giveItems(player, SOE_ALLIGATOR_ISLAND, 1);
					qs.setCond(4);
					htmltext = event;
				}
				break;
			}
			case "33858-02.html":
			{
				if (qs.isCond(4))
				{
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				switch (npc.getId())
				{
					case RAYMOND:
					case ESRANDELL:
					case RAINS:
					case ELLENIA:
					case TOBIAS:
					case DRIKUS:
					case MENDIO:
					case GERSHWIN:
					{
						if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
						{
							htmltext = npc.getId() + "-06.html";
						}
						else
						{
							htmltext = isRightMaster(npc, player) ? npc.getId() + "-02.htm" : npc.getId() + "-01.htm";
						}
						break;
					}
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case RAYMOND:
					case ESRANDELL:
					case RAINS:
					case ELLENIA:
					case TOBIAS:
					case DRIKUS:
					case MENDIO:
					case GERSHWIN:
					{
						if (qs.isCond(1))
						{
							htmltext = npc.getId() + "-05.html";
						}
						break;
					}
					case BATHIS:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								switch (player.getRace())
								{
									case HUMAN:
									{
										htmltext = player.isMageClass() ? "30332-01.html" : "30332-02.html";
										break;
									}
									case DARK_ELF:
									{
										htmltext = "30332-03.html";
										break;
									}
									case ORC:
									{
										htmltext = "30332-04.html";
										break;
									}
									case DWARF:
									{
										htmltext = "30332-05.html";
										break;
									}
									case KAMAEL:
									{
										htmltext = "30332-06.html";
										break;
									}
									case ELF:
									{
										htmltext = player.isMageClass() ? "30332-08.html" : "30332-07.html";
										break;
									}
								}
								break;
							}
							case 2:
							{
								htmltext = "30332-10.html";
								break;
							}
							case 3:
							{
								htmltext = "30332-11.html";
								break;
							}
						}
						break;
					}
					case GOSTA:
					{
						if (qs.isCond(3))
						{
							htmltext = "30916-01.html";
						}
						else if (qs.isCond(4))
						{
							htmltext = "30916-04.html";
						}
						break;
					}
					case ELI:
					{
						if (qs.isCond(4))
						{
							htmltext = "33858-01.html";
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	private boolean isRightMaster(Npc npc, Player player)
	{
		switch (npc.getId())
		{
			case RAYMOND:
			case ESRANDELL:
			{
				if ((npc.getRace() == player.getRace()) && player.isMageClass())
				{
					return true;
				}
				break;
			}
			case RAINS:
			case ELLENIA:
			{
				if ((npc.getRace() == player.getRace()) && !player.isMageClass())
				{
					return true;
				}
				break;
			}
			case TOBIAS:
			case DRIKUS:
			case MENDIO:
			case GERSHWIN:
			{
				if (npc.getRace() == player.getRace())
				{
					return true;
				}
				break;
			}
		}
		
		return false;
	}
}
