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
package quests.Q10366_RuinsStatusUpdate;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import quests.Q10365_SeekerEscort.Q10365_SeekerEscort;

/**
 * Ruins Status Update (10366)
 * @author Gladicek, Trevor The Third
 */
public class Q10366_RuinsStatusUpdate extends Quest
{
	// NPCs
	private static final int SEBION = 32978;
	private static final int FRANCO = 32153;
	private static final int RIVIAN = 32147;
	private static final int DEVON = 32160;
	private static final int TOOK = 32150;
	private static final int MOKA = 32157;
	private static final int VALFAR = 32146;
	
	// Misc
	private static final int MIN_LEVEL = 16;
	private static final int MAX_LEVEL = 25;
	
	// Rewards
	private static final int EXP_REWARD = 150000;
	private static final int SP_REWARD = 36;
	private static final int ADENA_REWARD = 75000;
	
	public Q10366_RuinsStatusUpdate()
	{
		super(10366);
		addStartNpc(SEBION);
		addTalkId(SEBION, FRANCO, RIVIAN, DEVON, TOOK, MOKA, VALFAR);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "32978-10.html");
		addCondCompletedQuest(Q10365_SeekerEscort.class.getSimpleName(), "32978-10.html");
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
			case "check_race":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				switch (player.getRace())
				{
					case HUMAN:
					{
						qs.startQuest();
						qs.setCond(2);
						htmltext = "32978-03.html";
						showOnScreenMsg(player, NpcStringId.USE_THE_ESCAPE_SCROLL_IN_YOUR_INVENTORY_TO_GO_TO_THE_ADMINISTRATIVE_OFFICE_IN_TALKING_ISLAND, ExShowScreenMessage.TOP_CENTER, 4500);
						break;
					}
					case ELF:
					{
						qs.startQuest();
						qs.setCond(3);
						htmltext = "32978-04.html";
						showOnScreenMsg(player, NpcStringId.USE_THE_ESCAPE_SCROLL_IN_YOUR_INVENTORY_TO_GO_TO_THE_ADMINISTRATIVE_OFFICE_IN_TALKING_ISLAND, ExShowScreenMessage.TOP_CENTER, 4500);
						break;
					}
					case DARK_ELF:
					{
						qs.startQuest();
						qs.setCond(4);
						htmltext = "32978-05.html";
						showOnScreenMsg(player, NpcStringId.USE_THE_ESCAPE_SCROLL_IN_YOUR_INVENTORY_TO_GO_TO_THE_ADMINISTRATIVE_OFFICE_IN_TALKING_ISLAND, ExShowScreenMessage.TOP_CENTER, 4500);
						break;
					}
					case ORC:
					{
						qs.startQuest();
						qs.setCond(5);
						htmltext = "32978-06.html";
						showOnScreenMsg(player, NpcStringId.USE_THE_ESCAPE_SCROLL_IN_YOUR_INVENTORY_TO_GO_TO_THE_ADMINISTRATIVE_OFFICE_IN_TALKING_ISLAND, ExShowScreenMessage.TOP_CENTER, 4500);
						break;
					}
					case DWARF:
					{
						qs.startQuest();
						qs.setCond(6);
						htmltext = "32978-07.html";
						showOnScreenMsg(player, NpcStringId.USE_THE_ESCAPE_SCROLL_IN_YOUR_INVENTORY_TO_GO_TO_THE_ADMINISTRATIVE_OFFICE_IN_TALKING_ISLAND, ExShowScreenMessage.TOP_CENTER, 4500);
						break;
					}
					case KAMAEL:
					{
						qs.startQuest();
						qs.setCond(7);
						htmltext = "32978-08.html";
						showOnScreenMsg(player, NpcStringId.USE_THE_ESCAPE_SCROLL_IN_YOUR_INVENTORY_TO_GO_TO_THE_ADMINISTRATIVE_OFFICE_IN_TALKING_ISLAND, ExShowScreenMessage.TOP_CENTER, 4500);
						break;
					}
				}
				break;
			}
			case "32978-02.htm":
			case "32146-02.html":
			case "32147-02.html":
			case "32150-02.html":
			case "32153-02.html":
			case "32157-02.html":
			case "32160-02.html":
			{
				htmltext = event;
				break;
			}
			case "32146-03.html":
			case "32147-03.html":
			case "32150-03.html":
			case "32153-03.html":
			case "32157-03.html":
			case "32160-03.html":
			{
				if ((qs.getCond() >= 2) && (qs.getCond() <= 7))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
				}
				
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
				if (npc.getId() == SEBION)
				{
					htmltext = "32978-01.htm";
					break;
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case SEBION:
					{
						switch (qs.getCond())
						{
							case 2:
							{
								htmltext = "32978-03.html";
								break;
							}
							case 3:
							{
								htmltext = "32978-04.html";
								break;
							}
							case 4:
							{
								htmltext = "32978-05.html";
								break;
							}
							case 5:
							{
								htmltext = "32978-06.html";
								break;
							}
							case 6:
							{
								htmltext = "32978-07.html";
								break;
							}
							case 7:
							{
								htmltext = "32978-08.html";
								break;
							}
						}
						break;
					}
					case FRANCO:
					{
						if (player.getRace() == Race.HUMAN)
						{
							if ((qs.isCond(2)))
							{
								htmltext = "32153-01.html";
								break;
							}
						}
						
						htmltext = "32153-04.html";
						break;
					}
					case RIVIAN:
					{
						if (player.getRace() == Race.ELF)
						{
							if ((qs.isCond(3)))
							{
								htmltext = "32147-01.html";
								break;
							}
						}
						
						htmltext = "32147-04.html";
						break;
					}
					case DEVON:
					{
						if (player.getRace() == Race.DARK_ELF)
						{
							if ((qs.isCond(4)))
							{
								htmltext = "32160-01.html";
								break;
							}
						}
						
						htmltext = "32160-04.html";
						break;
					}
					case TOOK:
					{
						if (player.getRace() == Race.ORC)
						{
							if ((qs.isCond(5)))
							{
								htmltext = "32150-01.html";
								break;
							}
						}
						
						htmltext = "32150-04.html";
						break;
					}
					case MOKA:
					{
						if (player.getRace() == Race.DWARF)
						{
							if ((qs.isCond(6)))
							{
								htmltext = "32157-01.html";
								break;
							}
						}
						
						htmltext = "32157-04.html";
						break;
					}
					case VALFAR:
					{
						if (player.getRace() == Race.KAMAEL)
						{
							if ((qs.isCond(7)))
							{
								htmltext = "32146-01.html";
								break;
							}
						}
						
						htmltext = "32146-04.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				switch (npc.getId())
				{
					case SEBION:
					{
						htmltext = "32978-09.html";
						break;
					}
					case FRANCO:
					case RIVIAN:
					case DEVON:
					case TOOK:
					case MOKA:
					case VALFAR:
					{
						htmltext = npc.getId() + "-05.html";
						break;
					}
				}
			}
		}
		
		return htmltext;
	}
}
