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
package quests.Q00108_JumbleTumbleDiamondFuss;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Jumble, Tumble, Diamond Fuss (108)
 * @author Mobius
 */
public class Q00108_JumbleTumbleDiamondFuss extends Quest
{
	// NPCs
	private static final int GOUPH = 30523;
	private static final int REEP = 30516;
	private static final int MURDOC = 30521;
	private static final int AIRY = 30522;
	private static final int BRUNON = 30526;
	private static final int MARON = 30529;
	private static final int TOROCCO = 30555;
	
	// Monsters
	private static final int GOBLIN_BRIGAND_LEADER = 20323;
	private static final int GOBLIN_BRIGAND_LIEUTENANT = 20324;
	private static final int BLADE_BAT = 20480;
	
	// Items
	private static final int GOUPH_CONTRACT = 1559;
	private static final int REEP_CONTRACT = 1560;
	private static final int ELVEN_WINE = 1561;
	private static final int BRUNON_DICE = 1562;
	private static final int BRUNON_CONTRACT = 1563;
	private static final int AQUAMARINE = 1564;
	private static final int CHRYSOBERYL = 1565;
	private static final int GEM_BOX = 1566;
	private static final int COAL_PIECE = 1567;
	private static final int BRUNON_LETTER = 1568;
	private static final int BERRY_TART = 1569;
	private static final int BAT_DIAGRAM = 1570;
	private static final int STAR_DIAMOND = 1571;
	
	// Reward
	private static final int SILVERSMITH_HAMMER = 1511;
	
	// Misc
	private static final int MIN_LEVEL = 10;
	private static final int MAX_GEM_COUNT = 10;
	
	public Q00108_JumbleTumbleDiamondFuss()
	{
		super(108, "Jumble, Tumble, Diamond Fuss");
		registerQuestItems(GOUPH_CONTRACT, REEP_CONTRACT, ELVEN_WINE, BRUNON_DICE, BRUNON_CONTRACT, AQUAMARINE, CHRYSOBERYL, GEM_BOX, COAL_PIECE, BRUNON_LETTER, BERRY_TART, BAT_DIAGRAM, STAR_DIAMOND);
		addStartNpc(GOUPH);
		addTalkId(GOUPH, REEP, MURDOC, AIRY, BRUNON, MARON, TOROCCO);
		addKillId(GOBLIN_BRIGAND_LEADER, GOBLIN_BRIGAND_LIEUTENANT, BLADE_BAT);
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
			case "30523-03.htm":
			{
				if (!qs.isCreated() || (player.getRace() != Race.DWARF) || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				giveItems(player, GOUPH_CONTRACT, 1);
				return event;
			}
			case "30555-02.htm":
			{
				if (!hasQuestItems(player, REEP_CONTRACT))
				{
					return null;
				}
				
				qs.setCond(3, true);
				takeItems(player, REEP_CONTRACT, -1);
				giveItems(player, ELVEN_WINE, 1);
				return event;
			}
			case "30526-02.htm":
			{
				if (!hasQuestItems(player, BRUNON_DICE))
				{
					return null;
				}
				
				qs.setCond(5, true);
				takeItems(player, BRUNON_DICE, -1);
				giveItems(player, BRUNON_CONTRACT, 1);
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
				if (player.getRace() != Race.DWARF)
				{
					htmltext = "30523-00.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30523-01.htm";
				}
				else
				{
					htmltext = "30523-02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				htmltext = getStartedPage(npc.getId(), qs, player);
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
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		switch (npc.getId())
		{
			case GOBLIN_BRIGAND_LEADER:
			case GOBLIN_BRIGAND_LIEUTENANT:
			{
				if (!hasQuestItems(killer, BRUNON_CONTRACT))
				{
					break;
				}
				
				// Retail rolls the two gems separately, so a single kill can drop both.
				final int chance = npc.getId() == GOBLIN_BRIGAND_LEADER ? 8 : 6;
				boolean dropped = giveGem(killer, AQUAMARINE, chance);
				
				// Both gems roll on every kill, so this second call must not be short circuited away.
				dropped |= giveGem(killer, CHRYSOBERYL, chance);
				if (!dropped)
				{
					break;
				}
				
				if ((getQuestItemsCount(killer, AQUAMARINE) + getQuestItemsCount(killer, CHRYSOBERYL)) < (MAX_GEM_COUNT * 2))
				{
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				else
				{
					qs.setCond(6, true);
				}
				break;
			}
			case BLADE_BAT:
			{
				if (!hasQuestItems(killer, BAT_DIAGRAM) || hasQuestItems(killer, STAR_DIAMOND) || (getRandom(10) >= 2))
				{
					break;
				}
				
				takeItems(killer, BAT_DIAGRAM, -1);
				giveItems(killer, STAR_DIAMOND, 1);
				qs.setCond(12, true);
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * Picks the page an npc serves while the quest runs. Retail reads the carried items rather than the journal step.
	 * @param npcId the npc being talked to
	 * @param qs the quest state of the talking player
	 * @param player the talking player
	 * @return the page to serve, or the no quest message when this npc has nothing to say
	 */
	private String getStartedPage(int npcId, QuestState qs, Player player)
	{
		switch (npcId)
		{
			case GOUPH:
			{
				if (hasQuestItems(player, GOUPH_CONTRACT))
				{
					return "30523-04.htm";
				}
				
				if (hasAtLeastOneQuestItem(player, REEP_CONTRACT, ELVEN_WINE, BRUNON_DICE, BRUNON_CONTRACT))
				{
					return "30523-05.htm";
				}
				
				if (hasQuestItems(player, GEM_BOX))
				{
					qs.setCond(8, true);
					takeItems(player, GEM_BOX, -1);
					giveItems(player, COAL_PIECE, 1);
					return "30523-06.htm";
				}
				
				if (hasAtLeastOneQuestItem(player, BRUNON_LETTER, COAL_PIECE, BERRY_TART, BAT_DIAGRAM))
				{
					return "30523-07.htm";
				}
				
				if (hasQuestItems(player, STAR_DIAMOND))
				{
					takeItems(player, STAR_DIAMOND, -1);
					giveItems(player, SILVERSMITH_HAMMER, 1);
					qs.exitQuest(false, true);
					return "30523-08.htm";
				}
				break;
			}
			case REEP:
			{
				if (hasQuestItems(player, GOUPH_CONTRACT) && !hasQuestItems(player, REEP_CONTRACT))
				{
					qs.setCond(2, true);
					takeItems(player, GOUPH_CONTRACT, -1);
					giveItems(player, REEP_CONTRACT, 1);
					return "30516-01.htm";
				}
				
				return "30516-02.htm";
			}
			case TOROCCO:
			{
				if (hasQuestItems(player, REEP_CONTRACT))
				{
					return "30555-01.htm";
				}
				
				if (hasQuestItems(player, ELVEN_WINE))
				{
					return "30555-03.htm";
				}
				
				if (hasQuestItems(player, GEM_BOX))
				{
					return "30555-04.htm";
				}
				
				return "30555-05.htm";
			}
			case MARON:
			{
				if (hasQuestItems(player, ELVEN_WINE) && !hasQuestItems(player, BRUNON_DICE))
				{
					qs.setCond(4, true);
					takeItems(player, ELVEN_WINE, -1);
					giveItems(player, BRUNON_DICE, 1);
					return "30529-01.htm";
				}
				
				if (hasQuestItems(player, BRUNON_DICE))
				{
					return "30529-02.htm";
				}
				
				return "30529-03.htm";
			}
			case BRUNON:
			{
				if (hasQuestItems(player, BRUNON_DICE))
				{
					return "30526-01.htm";
				}
				
				if (hasQuestItems(player, BRUNON_CONTRACT))
				{
					if ((getQuestItemsCount(player, AQUAMARINE) + getQuestItemsCount(player, CHRYSOBERYL)) < (MAX_GEM_COUNT * 2))
					{
						return "30526-03.htm";
					}
					
					qs.setCond(7, true);
					takeItems(player, BRUNON_CONTRACT, -1);
					takeItems(player, AQUAMARINE, -1);
					takeItems(player, CHRYSOBERYL, -1);
					giveItems(player, GEM_BOX, 1);
					return "30526-04.htm";
				}
				
				if (hasQuestItems(player, GEM_BOX))
				{
					return "30526-05.htm";
				}
				
				if (hasQuestItems(player, COAL_PIECE))
				{
					qs.setCond(9, true);
					takeItems(player, COAL_PIECE, -1);
					giveItems(player, BRUNON_LETTER, 1);
					return "30526-06.htm";
				}
				
				if (hasQuestItems(player, BRUNON_LETTER))
				{
					return "30526-07.htm";
				}
				
				if (hasAtLeastOneQuestItem(player, BERRY_TART, BAT_DIAGRAM, STAR_DIAMOND))
				{
					return "30526-08.htm";
				}
				break;
			}
			case MURDOC:
			{
				if (hasQuestItems(player, BRUNON_LETTER) && !hasQuestItems(player, BERRY_TART))
				{
					qs.setCond(10, true);
					takeItems(player, BRUNON_LETTER, -1);
					giveItems(player, BERRY_TART, 1);
					return "30521-01.htm";
				}
				
				if (hasQuestItems(player, BERRY_TART))
				{
					return "30521-02.htm";
				}
				
				return "30521-03.htm";
			}
			case AIRY:
			{
				if (hasQuestItems(player, BERRY_TART) && !hasAtLeastOneQuestItem(player, BAT_DIAGRAM, STAR_DIAMOND))
				{
					qs.setCond(11, true);
					takeItems(player, BERRY_TART, -1);
					giveItems(player, BAT_DIAGRAM, 1);
					return "30522-01.htm";
				}
				
				if (hasQuestItems(player, BAT_DIAGRAM))
				{
					return "30522-02.htm";
				}
				
				if (hasQuestItems(player, STAR_DIAMOND))
				{
					return "30522-03.htm";
				}
				
				return "30522-04.htm";
			}
			default:
			{
				break;
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	/**
	 * Rolls one gem drop for a slain goblin brigand.
	 * @param player the killer
	 * @param itemId the gem to roll for
	 * @param chance the number of favourable outcomes out of ten
	 * @return true when the gem was handed over
	 */
	private boolean giveGem(Player player, int itemId, int chance)
	{
		if ((getRandom(10) >= chance) || (getQuestItemsCount(player, itemId) >= MAX_GEM_COUNT))
		{
			return false;
		}
		
		giveItems(player, itemId, 1);
		return true;
	}
}
