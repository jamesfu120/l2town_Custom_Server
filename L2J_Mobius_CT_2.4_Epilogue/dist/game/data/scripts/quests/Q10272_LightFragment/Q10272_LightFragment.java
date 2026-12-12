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
package quests.Q10272_LightFragment;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10271_TheEnvelopingDarkness.Q10271_TheEnvelopingDarkness;

/**
 * Light Fragment (10272)
 * @author Mobius
 */
public class Q10272_LightFragment extends Quest
{
	// NPCs
	private static final int ORBYU = 32560;
	private static final int ARTIUS = 32559;
	private static final int GINBY = 32566;
	private static final int LELRIKIA = 32567;
	private static final int LEKON = 32557;
	
	// Monsters
	// Every draconian leaves powder, the roll only decides how much.
	// One row per mob: chance, hit spread, hit base, miss spread, miss base.
	private static final Map<Integer, int[]> MOBS = new HashMap<>();
	// @formatter:off
	static
	{
		MOBS.put(22536, new int[]{348, 5, 4, 3, 4}); // Royal Guard Captain
		MOBS.put(22537, new int[]{133, 3, 1, 1, 1}); // Dragon Steed Troop Grand Magician
		MOBS.put(22538, new int[]{548, 3, 1, 1, 1}); // Dragon Steed Troop Commander
		MOBS.put(22539, new int[]{600, 3, 1, 1, 1}); // Dragon Steed Troops No 1 Battalion Commander
		MOBS.put(22540, new int[]{250, 3, 1, 1, 1}); // White Dragon Leader
		MOBS.put(22541, new int[]{293, 3, 1, 1, 1}); // Dragon Steed Troop Infantry
		MOBS.put(22542, new int[]{323, 3, 3, 3, 2}); // Dragon Steed Troop Magic Leader
		MOBS.put(22543, new int[]{355, 3, 1, 1, 1}); // Dragon Steed Troop Magician
		MOBS.put(22544, new int[]{476, 3, 1, 1, 1}); // Dragon Steed Troop Magic Soldier
		MOBS.put(22547, new int[]{  7, 3, 1, 1, 1}); // Dragon Steed Troop Healer
		MOBS.put(22596, new int[]{423, 3, 1, 1, 1}); // White Dragon Leader
	}
	// @formatter:on
	
	// Items
	private static final int FRAGMENT_POWDER = 13853;
	private static final int LIGHT_FRAGMENT_POWDER = 13854;
	private static final int LIGHT_FRAGMENT = 13855;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int POWDER_COUNT = 100;
	private static final int GINBY_FEE = 10000;
	
	public Q10272_LightFragment()
	{
		super(10272, "Light Fragment");
		addStartNpc(ORBYU);
		addTalkId(ORBYU, ARTIUS, GINBY, LELRIKIA, LEKON);
		addKillId(MOBS.keySet());
		registerQuestItems(FRAGMENT_POWDER, LIGHT_FRAGMENT_POWDER);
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
			case "32560-05.htm":
			{
				return qs.isCreated() && canStart(player) ? event : null;
			}
			case "32559-02.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "32559-05.html":
			case "32559-06.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "32566-04.html":
			case "32566-06.html":
			case "32567-02.html":
			case "32567-03.html":
			{
				return qs.isCond(3) ? event : null;
			}
			case "32559-11.html":
			{
				return qs.isCond(4) ? event : null;
			}
			case "32557-02.html":
			{
				return qs.isCond(7) ? event : null;
			}
			case "32560-06.html":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32559-03.html":
			{
				return advance(qs, 1, 2, event);
			}
			case "32559-07.html":
			{
				return advance(qs, 2, 3, event);
			}
			case "32567-04.html":
			{
				return advance(qs, 3, 4, event);
			}
			case "32559-12.html":
			{
				return advance(qs, 4, 5, event);
			}
			case "pay":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				
				if (getQuestItemsCount(player, Inventory.ADENA_ID) < GINBY_FEE)
				{
					return "32566-04a.html";
				}
				
				takeItems(player, Inventory.ADENA_ID, GINBY_FEE);
				return "32566-05.html";
			}
			case "32557-03.html":
			{
				if (!qs.isCond(7))
				{
					return null;
				}
				
				if (getQuestItemsCount(player, LIGHT_FRAGMENT_POWDER) < POWDER_COUNT)
				{
					return "32557-04.html";
				}
				
				takeItems(player, LIGHT_FRAGMENT_POWDER, POWDER_COUNT);
				qs.set("wait", "1");
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		switch (npc.getId())
		{
			case ORBYU:
			{
				if (qs.isCompleted())
				{
					return "32560-04.html";
				}
				
				if (qs.isStarted())
				{
					return "32560-06.html";
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					return "32560-03.html";
				}
				
				return canStart(player) ? "32560-01.htm" : "32560-02.html";
			}
			case ARTIUS:
			{
				return talkToArtius(player, qs);
			}
			case GINBY:
			{
				if (qs.isCond(1) || qs.isCond(2))
				{
					return "32566-02.html";
				}
				
				if (qs.isCond(3))
				{
					return "32566-01.html";
				}
				
				if (qs.isCond(4))
				{
					return "32566-09.html";
				}
				
				return qs.isCond(5) || qs.isCond(6) ? "32566-10.html" : getNoQuestMsg(player);
			}
			case LELRIKIA:
			{
				if (qs.isCond(3))
				{
					return "32567-01.html";
				}
				
				return qs.isCond(4) ? "32567-05.html" : getNoQuestMsg(player);
			}
			case LEKON:
			{
				if (qs.isCond(8))
				{
					return "32557-06.html";
				}
				
				if (!qs.isCond(7))
				{
					return getNoQuestMsg(player);
				}
				
				if (qs.getInt("wait") != 1)
				{
					return "32557-01.html";
				}
				
				qs.unset("wait");
				qs.setCond(8, true);
				giveItems(player, LIGHT_FRAGMENT, 1);
				return "32557-05.html";
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, 5, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		// The roll decides how generous the corpse is, never whether it gives at all.
		final int[] drop = MOBS.get(npc.getId());
		final Player winner = qs.getPlayer();
		giveItems(winner, FRAGMENT_POWDER, getRandom(1000) < drop[0] ? getRandom(drop[1]) + drop[2] : getRandom(drop[3]) + drop[4]);
		playSound(winner, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private String talkToArtius(Player player, QuestState qs)
	{
		if (qs.isCompleted())
		{
			return "32559-19.html";
		}
		
		switch (qs.getCond())
		{
			case 1:
			{
				return "32559-01.html";
			}
			case 2:
			{
				return "32559-04.html";
			}
			case 3:
			{
				return "32559-08.html";
			}
			case 4:
			{
				return "32559-10.html";
			}
			case 5:
			{
				if (getQuestItemsCount(player, FRAGMENT_POWDER) < POWDER_COUNT)
				{
					return hasQuestItems(player, FRAGMENT_POWDER) ? "32559-14.html" : "32559-13.html";
				}
				
				qs.setCond(6, true);
				return "32559-15.html";
			}
			case 6:
			{
				if (getQuestItemsCount(player, LIGHT_FRAGMENT_POWDER) < POWDER_COUNT)
				{
					return "32559-16.html";
				}
				
				qs.setCond(7, true);
				return "32559-17.html";
			}
			case 8:
			{
				giveAdena(player, 556980, true);
				addExpAndSp(player, 1009016, 91363);
				qs.exitQuest(false, true);
				return "32559-18.html";
			}
		}
		
		// Cond 7 sends the player to Lekon, and Artius has nothing to add until they return.
		return getNoQuestMsg(player);
	}
	
	private String advance(QuestState qs, int from, int to, String page)
	{
		if (!qs.isCond(from))
		{
			return null;
		}
		
		qs.setCond(to, true);
		return page;
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q10271_TheEnvelopingDarkness.class.getSimpleName());
		return (player.getLevel() >= MIN_LEVEL) && (previous != null) && previous.isCompleted();
	}
}
