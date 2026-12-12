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
package quests.Q10275_ContainingTheAttributePower;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.item.holders.Elementals;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Containing the Attribute Power (10275)
 * @author Mobius
 */
public class Q10275_ContainingTheAttributePower extends Quest
{
	// NPCs
	private static final int HOLLY = 30839;
	private static final int WEBER = 31307;
	private static final int YIN = 32325;
	private static final int YANG = 32326;
	private static final int WATER = 27380;
	private static final int AIR = 27381;
	
	// Items
	private static final int YINSWORD = 13845;
	private static final int YANGSWORD = 13881;
	private static final int SOULPIECEWATER = 13861;
	private static final int SOULPIECEAIR = 13862;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int SOUL_PIECE_COUNT = 6;
	private static final int SOUL_PIECE_CHANCE = 766;
	private static final int SOUL_RANGE = 1500;
	
	// The six ores, in the order the reward page offers them.
	private static final int[] ORES =
	{
		10521, // Coarse Ore Fire
		10522, // Coarse Ore Water
		10523, // Coarse Ore Earth
		10524, // Coarse Ore Wind
		10525, // Coarse Ore Infernal
		10526 // Coarse Ore Divinity
	};
	
	// Skills
	private static final SkillHolder BLESSING_OF_FIRE = new SkillHolder(2635, 1);
	private static final SkillHolder BLESSING_OF_EARTH = new SkillHolder(2636, 1);
	
	public Q10275_ContainingTheAttributePower()
	{
		super(10275, "Containing the Attribute Power");
		addStartNpc(HOLLY, WEBER);
		addTalkId(HOLLY, WEBER, YIN, YANG);
		addKillId(AIR, WATER);
		registerQuestItems(YINSWORD, YANGSWORD, SOULPIECEWATER, SOULPIECEAIR);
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
			case "30839-02.html":
			case "31307-02.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30839-04.html":
			case "31307-04.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "30839-05.html":
			{
				return advance(qs, 1, 2, event);
			}
			case "31307-05.html":
			{
				return advance(qs, 1, 7, event);
			}
			case "32325-02.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "32326-02.html":
			{
				return qs.isCond(7) ? event : null;
			}
			case "32325-03.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				qs.setCond(3, true);
				giveItems(player, YINSWORD, 1, Elementals.FIRE, 10);
				return event;
			}
			case "32326-03.html":
			{
				if (!qs.isCond(7))
				{
					return null;
				}
				
				qs.setCond(8, true);
				giveItems(player, YANGSWORD, 1, Elementals.EARTH, 10);
				return event;
			}
			case "32325-05.html":
			{
				return (qs.isCond(3) || qs.isCond(5)) ? event : null;
			}
			case "32326-05.html":
			{
				return (qs.isCond(8) || qs.isCond(10)) ? event : null;
			}
			case "32325-06.html":
			{
				// Yin forges a fresh sword, and takes back whatever is left of the old one.
				if (!qs.isCond(3) && !qs.isCond(5))
				{
					return null;
				}
				
				final boolean replaced = hasQuestItems(player, YINSWORD);
				if (replaced)
				{
					takeItems(player, YINSWORD, 1);
				}
				
				giveItems(player, YINSWORD, 1, Elementals.FIRE, 10);
				return replaced ? "32325-07.html" : event;
			}
			case "32326-06.html":
			{
				if (!qs.isCond(8) && !qs.isCond(10))
				{
					return null;
				}
				
				final boolean replaced = hasQuestItems(player, YANGSWORD);
				if (replaced)
				{
					takeItems(player, YANGSWORD, 1);
				}
				
				giveItems(player, YANGSWORD, 1, Elementals.EARTH, 10);
				return replaced ? "32326-07.html" : event;
			}
			case "32325-09.html":
			{
				if (!qs.isCond(4))
				{
					return null;
				}
				
				qs.setCond(5, true);
				BLESSING_OF_FIRE.getSkill().applyEffects(player, player);
				giveItems(player, YINSWORD, 1, Elementals.FIRE, 10);
				return event;
			}
			case "32326-09.html":
			{
				if (!qs.isCond(9))
				{
					return null;
				}
				
				qs.setCond(10, true);
				BLESSING_OF_EARTH.getSkill().applyEffects(player, player);
				giveItems(player, YANGSWORD, 1, Elementals.EARTH, 10);
				return event;
			}
		}
		
		// The last page offers six ores by number, and nothing else may be claimed that way.
		if ((event.length() != 1) || !Character.isDigit(event.charAt(0)))
		{
			return null;
		}
		
		final int choice = event.charAt(0) - '0';
		if ((choice < 1) || (choice > ORES.length))
		{
			return null;
		}
		
		// Only the master who set the task pays out, and only once his own half is finished.
		final int npcId = npc.getId();
		if (((npcId != YIN) || !qs.isCond(6)) && ((npcId != YANG) || !qs.isCond(11)))
		{
			return null;
		}
		
		giveItems(player, ORES[choice - 1], 2);
		addExpAndSp(player, 202160, 20375);
		qs.exitQuest(false, true);
		return npcId + "-1" + choice + ".html";
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		switch (npc.getId())
		{
			case HOLLY:
			{
				if (qs.isCompleted())
				{
					return "30839-0a.html";
				}
				
				if (qs.isCreated())
				{
					return (player.getLevel() >= MIN_LEVEL) ? "30839-01.htm" : "30839-00.html";
				}
				
				if (qs.isCond(1))
				{
					return "30839-03.html";
				}
				
				if (qs.isCond(2))
				{
					return "30839-05.html";
				}
				
				break;
			}
			case WEBER:
			{
				if (qs.isCompleted())
				{
					return "31307-0a.html";
				}
				
				if (qs.isCreated())
				{
					return (player.getLevel() >= MIN_LEVEL) ? "31307-01.htm" : "31307-00.html";
				}
				
				if (qs.isCond(1))
				{
					return "31307-03.html";
				}
				
				if (qs.isCond(7))
				{
					return "31307-05.html";
				}
				
				break;
			}
			case YIN:
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				switch (qs.getCond())
				{
					case 2:
					{
						return "32325-01.html";
					}
					case 3:
					case 5:
					{
						return "32325-04.html";
					}
					case 4:
					{
						takeItems(player, YINSWORD, 1);
						takeItems(player, SOULPIECEWATER, -1);
						return "32325-08.html";
					}
					case 6:
					{
						return "32325-10.html";
					}
					case 7:
					{
						// Weber's line was sent to Yang, and Yin turns it away.
						return "32325-17.html";
					}
				}
				
				break;
			}
			case YANG:
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				switch (qs.getCond())
				{
					case 2:
					{
						return "32326-17.html";
					}
					case 7:
					{
						return "32326-01.html";
					}
					case 8:
					case 10:
					{
						return "32326-04.html";
					}
					case 9:
					{
						takeItems(player, YANGSWORD, 1);
						takeItems(player, SOULPIECEAIR, -1);
						return "32326-08.html";
					}
					case 11:
					{
						return "32326-10.html";
					}
				}
				
				break;
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		// Retail reads the weapon that struck the killing blow, so only the killer's blade counts.
		final boolean water = npc.getId() == WATER;
		if ((getItemEquipped(player, Inventory.PAPERDOLL_RHAND) != (water ? YINSWORD : YANGSWORD)) || (getRandom(1000) >= SOUL_PIECE_CHANCE))
		{
			return;
		}
		
		final QuestState qs = getSoulReceiver(player, npc, water ? 3 : 8, water ? 5 : 10);
		if (qs == null)
		{
			return;
		}
		
		final Player receiver = qs.getPlayer();
		final int soulPiece = water ? SOULPIECEWATER : SOULPIECEAIR;
		final boolean last = getQuestItemsCount(receiver, soulPiece) == (SOUL_PIECE_COUNT - 1);
		giveItems(receiver, soulPiece, 1);
		if (last)
		{
			qs.setCond(qs.getCond() + 1, true);
			return;
		}
		
		playSound(receiver, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private static String advance(QuestState qs, int from, int to, String page)
	{
		if (!qs.isCond(from))
		{
			return null;
		}
		
		qs.setCond(to, true);
		return page;
	}
	
	private QuestState getSoulReceiver(Player killer, Npc npc, int firstCond, int secondCond)
	{
		// Retail enters the killer twice before it walks the party, so his own share is double.
		final List<QuestState> candidates = new ArrayList<>();
		final QuestState killerState = getEligibleState(killer, npc, firstCond, secondCond);
		if (killerState != null)
		{
			candidates.add(killerState);
			candidates.add(killerState);
		}
		
		final Party party = killer.getParty();
		if (party == null)
		{
			return getRandomEntry(candidates);
		}
		
		for (Player member : party.getMembers())
		{
			if (member == killer)
			{
				continue;
			}
			
			final QuestState memberState = getEligibleState(member, npc, firstCond, secondCond);
			if (memberState != null)
			{
				candidates.add(memberState);
			}
		}
		
		return getRandomEntry(candidates);
	}
	
	private QuestState getEligibleState(Player player, Npc npc, int firstCond, int secondCond)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || (!qs.isCond(firstCond) && !qs.isCond(secondCond)))
		{
			return null;
		}
		
		return LocationUtil.checkIfInRange(SOUL_RANGE, npc, player, true) ? qs : null;
	}
}
