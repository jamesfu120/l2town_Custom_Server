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
package quests.Q00327_RecoverTheFarmland;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Recover the Farmland (327).
 * @author GKR, Mobius
 */

public class Q00327_RecoverTheFarmland extends Quest
{
	// NPCs
	private static final int IRIS = 30034;
	private static final int ASHA = 30313;
	private static final int NESTLE = 30314;
	private static final int LEIKAN = 30382;
	private static final int PIOTUR = 30597;
	private static final int TUREK_ORK_WARLORD = 20495;
	private static final int TUREK_ORK_ARCHER = 20496;
	private static final int TUREK_ORK_SKIRMISHER = 20497;
	private static final int TUREK_ORK_SUPPLIER = 20498;
	private static final int TUREK_ORK_FOOTMAN = 20499;
	private static final int TUREK_ORK_SENTINEL = 20500;
	private static final int TUREK_ORK_SHAMAN = 20501;
	
	// Items
	private static final int TUREK_DOG_TAG = 1846;
	private static final int TUREK_MEDALLION = 1847;
	private static final int LEIKANS_LETTER = 5012;
	private static final int CLAY_URN_FRAGMENT = 1848;
	private static final int BRASS_TRINKET_PIECE = 1849;
	private static final int BRONZE_MIRROR_PIECE = 1850;
	private static final int JADE_NECKLACE_BEAD = 1851;
	private static final int ANCIENT_CLAY_URN = 1852;
	private static final int ANCIENT_BRASS_TIARA = 1853;
	private static final int ANCIENT_BRONZE_MIRROR = 1854;
	private static final int ANCIENT_JADE_NECKLACE = 1855;
	private static final int QUICK_STEP_POTION = 734;
	private static final int SWIFT_ATTACK_POTION = 735;
	private static final int SCROLL_OF_ESCAPE = 736;
	private static final int SCROLL_OF_RESURRECTION = 737;
	private static final int HEALING_POTION = 1061;
	private static final int SOULSHOT_D = 1463;
	private static final int SPIRITSHOT_D = 2510;
	
	// Misc
	private static final int MIN_LEVEL = 25;
	private static final Map<String, ItemHolder> FRAGMENTS_REWARD_DATA = new HashMap<>(4);
	private static final Map<Integer, Integer> FRAGMENTS_DROP_PROB = new HashMap<>(7);
	private static final ItemHolder[] FULL_REWARD_DATA =
	{
		new ItemHolder(ANCIENT_CLAY_URN, 2766),
		new ItemHolder(ANCIENT_BRASS_TIARA, 3227),
		new ItemHolder(ANCIENT_BRONZE_MIRROR, 3227),
		new ItemHolder(ANCIENT_JADE_NECKLACE, 3919)
	};
	static
	{
		FRAGMENTS_REWARD_DATA.put("iris_q0327_03.html", new ItemHolder(CLAY_URN_FRAGMENT, 307));
		FRAGMENTS_REWARD_DATA.put("iris_q0327_04.html", new ItemHolder(BRASS_TRINKET_PIECE, 368));
		FRAGMENTS_REWARD_DATA.put("iris_q0327_05.html", new ItemHolder(BRONZE_MIRROR_PIECE, 368));
		FRAGMENTS_REWARD_DATA.put("iris_q0327_06.html", new ItemHolder(JADE_NECKLACE_BEAD, 430));
		
		FRAGMENTS_DROP_PROB.put(TUREK_ORK_ARCHER, 21);
		FRAGMENTS_DROP_PROB.put(TUREK_ORK_FOOTMAN, 19);
		FRAGMENTS_DROP_PROB.put(TUREK_ORK_SENTINEL, 18);
		FRAGMENTS_DROP_PROB.put(TUREK_ORK_SHAMAN, 22);
		FRAGMENTS_DROP_PROB.put(TUREK_ORK_SKIRMISHER, 21);
		FRAGMENTS_DROP_PROB.put(TUREK_ORK_SUPPLIER, 20);
		FRAGMENTS_DROP_PROB.put(TUREK_ORK_WARLORD, 26);
	}
	
	public Q00327_RecoverTheFarmland()
	{
		super(327, "Recover the Farmland");
		addStartNpc(LEIKAN, PIOTUR);
		addTalkId(LEIKAN, PIOTUR, IRIS, ASHA, NESTLE);
		addKillId(TUREK_ORK_WARLORD, TUREK_ORK_ARCHER, TUREK_ORK_SKIRMISHER, TUREK_ORK_SUPPLIER, TUREK_ORK_FOOTMAN, TUREK_ORK_SENTINEL, TUREK_ORK_SHAMAN);
		registerQuestItems(TUREK_DOG_TAG, TUREK_MEDALLION, LEIKANS_LETTER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String html = null;
		
		switch (event)
		{
			case "iris_q0327_01.html":
			case "trader_acellopy_q0327_01.html":
			case "trader_nestle_q0327_02.html":
			case "trader_nestle_q0327_08.html":
			case "trader_nestle_q0327_09.html":
			case "guard_leikan_q0327_05a.html":
			case "guard_leikan_q0327_05b.html":
			case "piotur_q0327_03.html":
			case "piotur_q0327_07.html":
			{
				html = event;
				break;
			}
			case "guard_leikan_q0327_03.htm":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				giveItems(player, LEIKANS_LETTER, 1);
				qs.setCond(2);
				html = event;
				break;
			}
			case "piotur_q0327_03.htm":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				html = event;
				break;
			}
			case "piotur_q0327_06.html":
			{
				qs.exitQuest(true, true);
				html = event;
				break;
			}
			case "iris_q0327_03.html":
			case "iris_q0327_04.html":
			case "iris_q0327_05.html":
			case "iris_q0327_06.html":
			{
				final ItemHolder item = FRAGMENTS_REWARD_DATA.get(event);
				final int fragmentId = item.getId();
				if (!hasQuestItems(player, fragmentId))
				{
					html = "iris_q0327_02.html";
				}
				else
				{
					addExpAndSp(player, getQuestItemsCount(player, fragmentId) * item.getCount(), 0);
					takeItems(player, fragmentId, -1);
					playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					html = event;
				}
				break;
			}
			case "iris_q0327_07.html":
			{
				boolean rewarded = false;
				for (ItemHolder it : FULL_REWARD_DATA)
				{
					final int relicId = it.getId();
					if (hasQuestItems(player, relicId))
					{
						addExpAndSp(player, getQuestItemsCount(player, relicId) * it.getCount(), 0);
						takeItems(player, relicId, -1);
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						rewarded = true;
					}
				}
				
				html = rewarded ? event : "iris_q0327_02.html";
				break;
			}
			case "trader_acellopy_q0327_03.html":
			{
				if (getQuestItemsCount(player, CLAY_URN_FRAGMENT) < 5)
				{
					html = "trader_acellopy_q0327_02.html";
				}
				else
				{
					takeItems(player, CLAY_URN_FRAGMENT, 5);
					if (getRandom(6) < 5)
					{
						giveItems(player, ANCIENT_CLAY_URN, 1);
						html = event;
					}
					else
					{
						html = "trader_acellopy_q0327_10.html";
					}
				}
				break;
			}
			case "trader_acellopy_q0327_05.html":
			{
				if (getQuestItemsCount(player, BRASS_TRINKET_PIECE) < 5)
				{
					html = "trader_acellopy_q0327_04.html";
				}
				else
				{
					takeItems(player, BRASS_TRINKET_PIECE, 5);
					if (getRandom(7) < 6)
					{
						giveItems(player, ANCIENT_BRASS_TIARA, 1);
						html = event;
					}
					else
					{
						html = "trader_acellopy_q0327_10.html";
					}
				}
				break;
			}
			case "trader_acellopy_q0327_07.html":
			{
				if (getQuestItemsCount(player, BRONZE_MIRROR_PIECE) < 5)
				{
					html = "trader_acellopy_q0327_06.html";
				}
				else
				{
					takeItems(player, BRONZE_MIRROR_PIECE, 5);
					if (getRandom(7) < 6)
					{
						giveItems(player, ANCIENT_BRONZE_MIRROR, 1);
						html = event;
					}
					else
					{
						html = "trader_acellopy_q0327_10.html";
					}
				}
				break;
			}
			case "trader_acellopy_q0327_09.html":
			{
				if (getQuestItemsCount(player, JADE_NECKLACE_BEAD) < 5)
				{
					html = "trader_acellopy_q0327_08.html";
				}
				else
				{
					takeItems(player, JADE_NECKLACE_BEAD, 5);
					if (getRandom(8) < 7)
					{
						giveItems(player, ANCIENT_JADE_NECKLACE, 1);
						html = event;
					}
					else
					{
						html = "trader_acellopy_q0327_10.html";
					}
				}
				break;
			}
			case "trader_nestle_q0327_03.html":
			{
				if (!hasQuestItems(player, ANCIENT_CLAY_URN))
				{
					html = "trader_nestle_q0327_07.html";
				}
				else
				{
					rewardItems(player, SOULSHOT_D, getRandom(70, 110));
					takeItems(player, ANCIENT_CLAY_URN, 1);
					html = event;
				}
				break;
			}
			case "trader_nestle_q0327_04.html":
			{
				if (!hasQuestItems(player, ANCIENT_BRASS_TIARA))
				{
					html = "trader_nestle_q0327_07.html";
				}
				else
				{
					final int rnd = getRandom(100);
					if (rnd < 40)
					{
						rewardItems(player, HEALING_POTION, 1);
					}
					else if (rnd < 84)
					{
						rewardItems(player, QUICK_STEP_POTION, 1);
					}
					else
					{
						rewardItems(player, SWIFT_ATTACK_POTION, 1);
					}
					
					takeItems(player, ANCIENT_BRASS_TIARA, 1);
					html = event;
				}
				break;
			}
			case "trader_nestle_q0327_05.html":
			{
				if (!hasQuestItems(player, ANCIENT_BRONZE_MIRROR))
				{
					html = "trader_nestle_q0327_07.html";
				}
				else
				{
					rewardItems(player, (getRandom(100) < 59) ? SCROLL_OF_ESCAPE : SCROLL_OF_RESURRECTION, 1);
					takeItems(player, ANCIENT_BRONZE_MIRROR, 1);
					html = event;
				}
				break;
			}
			case "trader_nestle_q0327_06.html":
			{
				if (!hasQuestItems(player, ANCIENT_JADE_NECKLACE))
				{
					html = "trader_nestle_q0327_07.html";
				}
				else
				{
					rewardItems(player, SPIRITSHOT_D, getRandom(50, 90));
					takeItems(player, ANCIENT_JADE_NECKLACE, 1);
					html = event;
				}
				break;
			}
		}
		
		return html;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String html = getNoQuestMsg(player);
		
		switch (npc.getId())
		{
			case LEIKAN:
			{
				if (qs.isCreated())
				{
					html = ((player.getLevel() >= MIN_LEVEL) ? "guard_leikan_q0327_02.htm" : "guard_leikan_q0327_01.htm");
				}
				else if (qs.isStarted())
				{
					if (hasQuestItems(player, LEIKANS_LETTER))
					{
						html = "guard_leikan_q0327_04.html";
					}
					else
					{
						html = "guard_leikan_q0327_05.html";
						qs.setCond(5, true);
					}
				}
				break;
			}
			case PIOTUR:
			{
				if (qs.isCreated())
				{
					html = ((player.getLevel() >= MIN_LEVEL) ? "piotur_q0327_02.htm" : "piotur_q0327_01.htm");
				}
				else if (qs.isStarted())
				{
					if (hasQuestItems(player, LEIKANS_LETTER))
					{
						html = "piotur_q0327_03a.htm";
						takeItems(player, LEIKANS_LETTER, -1);
						qs.setCond(3, true);
					}
					else if (!hasQuestItems(player, TUREK_DOG_TAG) && !hasQuestItems(player, TUREK_MEDALLION))
					{
						html = "piotur_q0327_04.html";
					}
					else
					{
						html = "piotur_q0327_05.html";
						final long dogTags = getQuestItemsCount(player, TUREK_DOG_TAG);
						final long medallions = getQuestItemsCount(player, TUREK_MEDALLION);
						giveAdena(player, (dogTags * 40) + (medallions * 50) + (((dogTags + medallions) >= 10) ? 619 : 0), true);
						takeItems(player, TUREK_DOG_TAG, -1);
						takeItems(player, TUREK_MEDALLION, -1);
						qs.setCond(4, true);
					}
				}
				break;
			}
			case IRIS:
			{
				if (qs.isStarted())
				{
					html = "iris_q0327_01.html";
				}
				break;
			}
			case ASHA:
			{
				if (qs.isStarted())
				{
					html = "trader_acellopy_q0327_01.html";
				}
				break;
			}
			case NESTLE:
			{
				if (qs.isStarted())
				{
					html = "trader_nestle_q0327_01.html";
				}
				break;
			}
		}
		
		return html;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, false))
		{
			return;
		}
		
		final int npcId = npc.getId();
		giveItems(killer, ((npcId == TUREK_ORK_SHAMAN) || (npcId == TUREK_ORK_WARLORD)) ? TUREK_MEDALLION : TUREK_DOG_TAG, 1);
		if (getRandom(100) < FRAGMENTS_DROP_PROB.get(npcId))
		{
			giveItems(killer, getRandom(CLAY_URN_FRAGMENT, JADE_NECKLACE_BEAD), 1);
		}
	}
}
