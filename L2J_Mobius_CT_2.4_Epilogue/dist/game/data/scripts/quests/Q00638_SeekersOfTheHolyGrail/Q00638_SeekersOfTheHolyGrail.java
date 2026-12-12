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
package quests.Q00638_SeekersOfTheHolyGrail;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Seekers Of The Holy Grail (638)
 * @author Mobius
 */
public class Q00638_SeekersOfTheHolyGrail extends Quest
{
	// NPC
	private static final int INNOCENTIN = 31328;
	
	// Items
	private static final int TOTEM = 8068;
	private static final int ANTEROOM_KEY = 8273;
	private static final int CHAPEL_KEY = 8274;
	private static final int KEY_OF_DARKNESS = 8275;
	
	// Misc
	private static final int MIN_LEVEL = 73;
	private static final int TOTEMS_REQUIRED_COUNT = 2000;
	
	// Rewards
	private static final int SCROLL_ENCHANT_W_S = 959;
	private static final int SCROLL_ENCHANT_A_S = 960;
	
	// The chance out of 100 of the totem dropping.
	private static final Map<Integer, Integer> TOTEM_CHANCES = new HashMap<>();
	
	// The key that drops beside it: item, chance out of 100, then how many.
	private static final Map<Integer, int[]> KEY_DROPS = new HashMap<>();
	static
	{
		TOTEM_CHANCES.put(22136, 55); // Gatekeeper Zombie
		TOTEM_CHANCES.put(22137, 6); // Penance Guard
		TOTEM_CHANCES.put(22138, 6); // Chapel Guard
		TOTEM_CHANCES.put(22139, 54); // Old Aristocrat's Soldier
		TOTEM_CHANCES.put(22140, 54); // Zombie Worker
		TOTEM_CHANCES.put(22141, 55); // Forgotten Victim
		TOTEM_CHANCES.put(22142, 54); // Triol's Layperson
		TOTEM_CHANCES.put(22143, 62); // Triol's Believer
		TOTEM_CHANCES.put(22144, 54); // Resurrected Temple Knight
		TOTEM_CHANCES.put(22145, 53); // Ritual Sacrifice
		TOTEM_CHANCES.put(22146, 54); // Triol's Priest
		TOTEM_CHANCES.put(22147, 55); // Ritual Offering
		TOTEM_CHANCES.put(22148, 45); // Triol's Believer
		TOTEM_CHANCES.put(22149, 54); // Ritual Offering
		TOTEM_CHANCES.put(22150, 46); // Triol's Believer
		TOTEM_CHANCES.put(22151, 62); // Triol's Priest
		TOTEM_CHANCES.put(22152, 55); // Temple Guard
		TOTEM_CHANCES.put(22153, 54); // Temple Guard Captain
		TOTEM_CHANCES.put(22154, 53); // Ritual Sacrifice
		TOTEM_CHANCES.put(22155, 75); // Triol's High Priest
		TOTEM_CHANCES.put(22156, 67); // Triol's Priest
		TOTEM_CHANCES.put(22157, 66); // Triol's Priest
		TOTEM_CHANCES.put(22158, 67); // Triol's Believer
		TOTEM_CHANCES.put(22159, 75); // Triol's High Priest
		TOTEM_CHANCES.put(22160, 67); // Triol's Priest
		TOTEM_CHANCES.put(22161, 78); // Ritual Sacrifice
		TOTEM_CHANCES.put(22162, 67); // Triol's Believer
		TOTEM_CHANCES.put(22163, 87); // Triol's High Priest
		TOTEM_CHANCES.put(22164, 67); // Triol's Believer
		TOTEM_CHANCES.put(22165, 66); // Triol's Priest
		TOTEM_CHANCES.put(22166, 66); // Triol's Believer
		TOTEM_CHANCES.put(22167, 75); // Triol's High Priest
		TOTEM_CHANCES.put(22168, 66); // Triol's Priest
		TOTEM_CHANCES.put(22169, 78); // Ritual Sacrifice
		TOTEM_CHANCES.put(22170, 67); // Triol's Believer
		TOTEM_CHANCES.put(22171, 87); // Triol's High Priest
		TOTEM_CHANCES.put(22172, 78); // Ritual Sacrifice
		TOTEM_CHANCES.put(22173, 66); // Triol's Priest
		TOTEM_CHANCES.put(22174, 67); // Triol's Priest
		TOTEM_CHANCES.put(22175, 3); // Andreas' Captain of the Royal Guard
		TOTEM_CHANCES.put(22176, 3); // Andreas' Royal Guards
		TOTEM_CHANCES.put(22194, 6); // Penance Guard
		
		KEY_DROPS.put(22140, new int[]
		{
			ANTEROOM_KEY,
			100,
			6
		}); // Zombie Worker
		KEY_DROPS.put(22142, new int[]
		{
			CHAPEL_KEY,
			100,
			1
		}); // Triol's Layperson
		KEY_DROPS.put(22143, new int[]
		{
			CHAPEL_KEY,
			100,
			1
		}); // Triol's Believer
		KEY_DROPS.put(22146, new int[]
		{
			KEY_OF_DARKNESS,
			10,
			1
		}); // Triol's Priest
		KEY_DROPS.put(22149, new int[]
		{
			ANTEROOM_KEY,
			100,
			6
		}); // Ritual Offering
		KEY_DROPS.put(22151, new int[]
		{
			KEY_OF_DARKNESS,
			10,
			1
		}); // Triol's Priest
	}
	
	public Q00638_SeekersOfTheHolyGrail()
	{
		super(638, "Seekers of the Holy Grail");
		addStartNpc(INNOCENTIN);
		addTalkId(INNOCENTIN);
		addKillId(TOTEM_CHANCES.keySet());
		registerQuestItems(TOTEM);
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
			case "31328-03.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "31328-06.html":
			{
				if (qs.isStarted())
				{
					htmltext = event;
				}
				break;
			}
			case "reward":
			{
				if (qs.isStarted() && (getQuestItemsCount(player, TOTEM) >= TOTEMS_REQUIRED_COUNT))
				{
					if (getRandom(100) < 80)
					{
						if (getRandomBoolean())
						{
							giveItems(player, SCROLL_ENCHANT_A_S, 1);
						}
						else
						{
							giveItems(player, SCROLL_ENCHANT_W_S, 1);
						}
						
						htmltext = "31328-07.html";
					}
					else
					{
						giveAdena(player, 3576000, true);
						htmltext = "31328-08.html";
					}
					
					takeItems(player, TOTEM, TOTEMS_REQUIRED_COUNT);
				}
				break;
			}
			case "31328-09.html":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(true, true);
					htmltext = "31328-09.html";
				}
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
			htmltext = ((player.getLevel() >= MIN_LEVEL) ? "31328-01.htm" : "31328-02.htm");
		}
		else if (qs.isStarted())
		{
			htmltext = ((getQuestItemsCount(player, TOTEM) >= TOTEMS_REQUIRED_COUNT) ? "31328-04.html" : "31328-05.html");
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		final Integer npcId = npc.getId();
		giveItemRandomly(member, npc, TOTEM, 1, 0, TOTEM_CHANCES.get(npcId) / 100.0, true);
		
		// The key rolls on its own and falls beside the corpse rather than into the bag.
		final int[] key = KEY_DROPS.get(npcId);
		if ((key != null) && (getRandom(100) < key[1]))
		{
			npc.dropItem(member, key[0], key[2]);
		}
	}
}
