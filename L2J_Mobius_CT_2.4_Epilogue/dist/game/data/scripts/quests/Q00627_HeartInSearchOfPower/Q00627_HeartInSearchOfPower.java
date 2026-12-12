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
package quests.Q00627_HeartInSearchOfPower;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Heart in Search of Power (627)
 * @author Mobius
 */
public class Q00627_HeartInSearchOfPower extends Quest
{
	// NPCs
	private static final int MYSTERIOUS_NECROMANCER = 31518;
	private static final int ENFEUX = 31519;
	
	// Items
	private static final int SEAL_OF_LIGHT = 7170;
	private static final int BEAD_OF_OBEDIENCE = 7171;
	private static final int GEM_OF_SAINTS = 7172;
	
	// Monsters
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(21520, 661); // Eye of Splendor
		MONSTERS.put(21523, 668); // Flash of Splendor
		MONSTERS.put(21524, 714); // Blade of Splendor
		MONSTERS.put(21525, 714); // Blade of Splendor
		MONSTERS.put(21526, 796); // Wisdom of Splendor
		MONSTERS.put(21529, 659); // Soul of Splendor
		MONSTERS.put(21530, 704); // Victory of Splendor
		MONSTERS.put(21531, 791); // Punishment of Splendor
		MONSTERS.put(21532, 820); // Shout of Splendor
		MONSTERS.put(21535, 827); // Signet of Splendor
		MONSTERS.put(21536, 798); // Crown of Splendor
		MONSTERS.put(21539, 875); // Wailing of Splendor
		MONSTERS.put(21540, 875); // Wailing of Splendor
		MONSTERS.put(21658, 791); // Punishment of Splendor
	}
	
	// Misc
	private static final int MIN_LEVEL_REQUIRED = 60;
	private static final int BEAD_OF_OBEDIENCE_COUNT_REQUIRED = 300;
	
	// Rewards ID's
	private static final int ASOFE = 4043;
	private static final int THONS = 4044;
	private static final int ENRIA = 4042;
	private static final int MOLD_HARDENER = 4041;
	
	public Q00627_HeartInSearchOfPower()
	{
		super(627, "Heart in Search of Power");
		addStartNpc(MYSTERIOUS_NECROMANCER);
		addTalkId(MYSTERIOUS_NECROMANCER, ENFEUX);
		addKillId(MONSTERS.keySet());
		registerQuestItems(SEAL_OF_LIGHT, BEAD_OF_OBEDIENCE, GEM_OF_SAINTS);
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
			case "31518-02.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL_REQUIRED))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "31518-06.html":
			{
				if (!qs.isCond(2) || (getQuestItemsCount(player, BEAD_OF_OBEDIENCE) < BEAD_OF_OBEDIENCE_COUNT_REQUIRED))
				{
					return "31518-05.html";
				}
				
				giveItems(player, SEAL_OF_LIGHT, 1);
				takeItems(player, BEAD_OF_OBEDIENCE, -1);
				qs.setCond(3, true);
				break;
			}
			case "Adena":
			case "Asofes":
			case "Thons":
			case "Enrias":
			case "Mold_Hardener":
			{
				if (!qs.isCond(4) || !hasQuestItems(player, GEM_OF_SAINTS))
				{
					return "31518-11.html";
				}
				
				switch (event)
				{
					case "Adena":
					{
						giveAdena(player, 100000, true);
						break;
					}
					case "Asofes":
					{
						giveItems(player, ASOFE, 13);
						giveAdena(player, 6400, true);
						break;
					}
					case "Thons":
					{
						giveItems(player, THONS, 13);
						giveAdena(player, 6400, true);
						break;
					}
					case "Enrias":
					{
						giveItems(player, ENRIA, 6);
						giveAdena(player, 13600, true);
						break;
					}
					case "Mold_Hardener":
					{
						giveItems(player, MOLD_HARDENER, 3);
						giveAdena(player, 17200, true);
						break;
					}
				}
				
				htmltext = "31518-10.html";
				qs.exitQuest(true);
				break;
			}
			case "31519-02.html":
			{
				if (hasQuestItems(player, SEAL_OF_LIGHT) && qs.isCond(3))
				{
					giveItems(player, GEM_OF_SAINTS, 1);
					takeItems(player, SEAL_OF_LIGHT, -1);
					qs.setCond(4, true);
				}
				else
				{
					htmltext = getNoQuestMsg(player);
				}
				break;
			}
			case "31518-09.html":
			{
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
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			if (npc.getId() == MYSTERIOUS_NECROMANCER)
			{
				htmltext = (player.getLevel() >= MIN_LEVEL_REQUIRED) ? "31518-01.htm" : "31518-00.htm";
			}
		}
		else if (qs.isStarted())
		{
			if (npc.getId() == MYSTERIOUS_NECROMANCER)
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "31518-03.html";
						break;
					}
					case 2:
					{
						htmltext = "31518-04.html";
						break;
					}
					case 3:
					{
						htmltext = "31518-07.html";
						break;
					}
					case 4:
					{
						htmltext = "31518-08.html";
						break;
					}
				}
			}
			else if (qs.isCond(3))
			{
				htmltext = "31519-01.html";
			}
			else if (qs.isCond(4))
			{
				htmltext = "31519-03.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(killer, 1);
		if ((partyMember == null) || (getRandom(1000) >= MONSTERS.get(npc.getId())))
		{
			return;
		}
		
		giveItems(partyMember, BEAD_OF_OBEDIENCE, 1);
		if (getQuestItemsCount(partyMember, BEAD_OF_OBEDIENCE) < BEAD_OF_OBEDIENCE_COUNT_REQUIRED)
		{
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			return;
		}
		
		getQuestState(partyMember, false).setCond(2, true);
	}
}
