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
package quests.Q00101_SwordOfSolidarity;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Sword of Solidarity (101)
 * @author Mobius
 */
public class Q00101_SwordOfSolidarity extends Quest
{
	// NPCs
	private static final int ROIEN = 30008;
	private static final int ALTRAN = 30283;
	
	// Monsters
	private static final int TUNATH_ORC_MARKSMAN = 20361;
	private static final int TUNATH_ORC_WARRIOR = 20362;
	
	// Items
	private static final int BROKEN_SWORD_HANDLE = 739;
	private static final int BROKEN_BLADE_BOTTOM = 740;
	private static final int BROKEN_BLADE_TOP = 741;
	private static final int ROIENS_LETTER = 796;
	private static final int DIR_TO_RUINS = 937;
	private static final int ALTRANS_NOTE = 742;
	
	// Reward
	private static final int SWORD_OF_SOLIDARITY = 738;
	
	// Misc
	private static final int MIN_LEVEL = 9;
	private static final int BLADE_CHANCE = 5;
	
	public Q00101_SwordOfSolidarity()
	{
		super(101, "Sword of Solidarity");
		registerQuestItems(BROKEN_SWORD_HANDLE, BROKEN_BLADE_BOTTOM, BROKEN_BLADE_TOP, ROIENS_LETTER, DIR_TO_RUINS, ALTRANS_NOTE);
		addStartNpc(ROIEN);
		addTalkId(ROIEN, ALTRAN);
		addKillId(TUNATH_ORC_MARKSMAN, TUNATH_ORC_WARRIOR);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "30008-02a.htm":
			case "30008-02b.htm":
			{
				return event;
			}
			case "30008-03.htm":
			{
				if (!qs.isCreated() || (player.getRace() != Race.HUMAN) || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, ROIENS_LETTER, 1);
				return event;
			}
			case "30283-02.htm":
			{
				if (!qs.isCond(1) || !hasQuestItems(player, ROIENS_LETTER))
				{
					return null;
				}
				
				qs.setCond(2, true);
				takeItems(player, ROIENS_LETTER, -1);
				giveItems(player, DIR_TO_RUINS, 1);
				return event;
			}
			case "30283-06.htm":
			{
				// Retail hands the sword over on the dialogue choice, this page is a plain client side link.
				return event;
			}
			default:
			{
				return null;
			}
		}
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
				if (player.getRace() != Race.HUMAN)
				{
					htmltext = "30008-01a.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30008-01.htm";
				}
				else
				{
					htmltext = "30008-02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final boolean hasTop = hasQuestItems(player, BROKEN_BLADE_TOP);
				final boolean hasBottom = hasQuestItems(player, BROKEN_BLADE_BOTTOM);
				if (npc.getId() == ROIEN)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "30008-04.htm";
							break;
						}
						case 2:
						case 3:
						{
							if (hasTop && hasBottom)
							{
								htmltext = "30008-06.htm";
							}
							else if (hasTop || hasBottom)
							{
								htmltext = "30008-06a.htm";
							}
							else
							{
								htmltext = "30008-03a.htm";
							}
							break;
						}
						case 4:
						{
							if (!hasQuestItems(player, ALTRANS_NOTE))
							{
								break;
							}
							
							htmltext = "30008-05.htm";
							qs.setCond(5, true);
							takeItems(player, ALTRANS_NOTE, -1);
							giveItems(player, BROKEN_SWORD_HANDLE, 1);
							break;
						}
						case 5:
						{
							htmltext = "30008-05a.htm";
							break;
						}
						default:
						{
							break;
						}
					}
				}
				else
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "30283-01.htm";
							break;
						}
						case 2:
						case 3:
						{
							if (hasTop && hasBottom)
							{
								htmltext = "30283-04.htm";
								qs.setCond(4, true);
								takeItems(player, DIR_TO_RUINS, -1);
								takeItems(player, BROKEN_BLADE_TOP, -1);
								takeItems(player, BROKEN_BLADE_BOTTOM, -1);
								giveItems(player, ALTRANS_NOTE, 1);
							}
							else if (hasTop || hasBottom)
							{
								htmltext = "30283-03a.htm";
							}
							else
							{
								htmltext = "30283-03.htm";
							}
							break;
						}
						case 4:
						{
							htmltext = "30283-04a.htm";
							break;
						}
						case 5:
						{
							if (!hasQuestItems(player, BROKEN_SWORD_HANDLE))
							{
								break;
							}
							
							htmltext = "30283-05.htm";
							takeItems(player, BROKEN_SWORD_HANDLE, -1);
							giveItems(player, SWORD_OF_SOLIDARITY, 1);
							qs.exitQuest(false, true);
							break;
						}
						default:
						{
							break;
						}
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
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !hasQuestItems(killer, DIR_TO_RUINS))
		{
			return;
		}
		
		if (!hasQuestItems(killer, BROKEN_BLADE_TOP))
		{
			if (getRandom(BLADE_CHANCE) == 0)
			{
				giveItems(killer, BROKEN_BLADE_TOP, 1);
				if (hasQuestItems(killer, BROKEN_BLADE_BOTTOM))
				{
					qs.setCond(3, true);
				}
				else
				{
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
			}
		}
		else if (!hasQuestItems(killer, BROKEN_BLADE_BOTTOM) && (getRandom(BLADE_CHANCE) == 0))
		{
			giveItems(killer, BROKEN_BLADE_BOTTOM, 1);
			qs.setCond(3, true);
		}
	}
}
