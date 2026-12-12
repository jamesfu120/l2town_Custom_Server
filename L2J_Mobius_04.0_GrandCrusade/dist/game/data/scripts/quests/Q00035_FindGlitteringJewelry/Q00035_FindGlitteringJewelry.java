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
package quests.Q00035_FindGlitteringJewelry;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Find Glittering Jewelry (35)
 * @author malyelfik, Mobius
 */
public class Q00035_FindGlitteringJewelry extends Quest
{
	// NPCs
	private static final int ELLIE = 30091;
	private static final int FELTON = 30879;
	
	// Monster
	private static final int ALLIGATOR = 20135;
	
	// Items
	private static final int ACCESSORY_GEM = 36556;
	private static final int IRON_ORE = 36521;
	private static final int ARMOR_FRAGMENT = 36551;
	private static final int JEWEL_BOX = 7077;
	private static final int ROUGH_JEWEL = 7162;
	
	// Misc
	private static final int MIN_LEVEL = 85;
	private static final int JEWEL_COUNT = 10;
	private static final int IRON_ORE_COUNT = 95;
	private static final int ACCESSORY_GEM_COUNT = 385;
	private static final int ARMOR_FRAGMENT_COUNT = 405;
	
	public Q00035_FindGlitteringJewelry()
	{
		super(35);
		addStartNpc(ELLIE);
		addTalkId(ELLIE, FELTON);
		addKillId(ALLIGATOR);
		registerQuestItems(ROUGH_JEWEL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "30091-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				break;
			}
			case "30879-02.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				break;
			}
			case "30091-07.html":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				if (getQuestItemsCount(player, ROUGH_JEWEL) < JEWEL_COUNT)
				{
					return "30091-08.html";
				}
				
				takeItems(player, ROUGH_JEWEL, -1);
				qs.setCond(4, true);
				break;
			}
			case "30091-11.html":
			{
				if (!qs.isCond(4))
				{
					break;
				}
				
				if ((getQuestItemsCount(player, IRON_ORE) >= IRON_ORE_COUNT) && (getQuestItemsCount(player, ACCESSORY_GEM) >= ACCESSORY_GEM_COUNT) && (getQuestItemsCount(player, ARMOR_FRAGMENT) >= ARMOR_FRAGMENT_COUNT))
				{
					takeItems(player, IRON_ORE, IRON_ORE_COUNT);
					takeItems(player, ACCESSORY_GEM, ACCESSORY_GEM_COUNT);
					takeItems(player, ARMOR_FRAGMENT, ARMOR_FRAGMENT_COUNT);
					giveItems(player, JEWEL_BOX, 1);
					qs.exitQuest(false, true);
				}
				else
				{
					htmltext = "30091-12.html";
				}
				break;
			}
			default:
			{
				htmltext = null;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player member = getRandomPartyMember(player, 2);
		if ((member != null) && getRandomBoolean())
		{
			giveItems(player, ROUGH_JEWEL, 1);
			if (getQuestItemsCount(player, ROUGH_JEWEL) >= JEWEL_COUNT)
			{
				getQuestState(member, false).setCond(3, true);
			}
			else
			{
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (npc.getId())
		{
			case ELLIE:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= MIN_LEVEL) ? "30091-01.htm" : "30091-02.html";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "30091-04.html";
								break;
							}
							case 3:
							{
								htmltext = (getQuestItemsCount(player, ROUGH_JEWEL) >= JEWEL_COUNT) ? "30091-06.html" : "30091-05.html";
								break;
							}
							case 4:
							{
								htmltext = ((getQuestItemsCount(player, IRON_ORE) >= IRON_ORE_COUNT) && (getQuestItemsCount(player, ACCESSORY_GEM) >= ACCESSORY_GEM_COUNT) && (getQuestItemsCount(player, ARMOR_FRAGMENT) >= ARMOR_FRAGMENT_COUNT)) ? "30091-09.html" : "30091-10.html";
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
				break;
			}
			case FELTON:
			{
				if (qs.isStarted())
				{
					if (qs.isCond(1))
					{
						htmltext = "30879-01.html";
					}
					else if (qs.isCond(2))
					{
						htmltext = "30879-03.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
