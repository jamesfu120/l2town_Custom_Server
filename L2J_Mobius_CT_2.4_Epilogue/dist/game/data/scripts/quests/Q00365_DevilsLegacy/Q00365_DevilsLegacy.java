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
package quests.Q00365_DevilsLegacy;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Devil's Legacy (365)
 * @author Adry_85, Mobius
 */
public class Q00365_DevilsLegacy extends Quest
{
	// NPCs
	private static final int COLLOB = 30092;
	private static final int RANDOLF = 30095;
	
	// Item
	private static final int PIRATES_TREASURE_CHEST = 5873;
	
	// Rewards
	private static final int ENCHANT_WEAPON_C = 951;
	private static final int ENCHANT_ARMOR_C = 952;
	private static final int ENCHANT_WEAPON_D = 955;
	private static final int ENCHANT_ARMOR_D = 956;
	private static final int THREAD = 1868;
	private static final int ANIMAL_BONE = 1872;
	private static final int COKES = 1879;
	private static final int STEEL = 1880;
	private static final int COARSE_BONE_POWDER = 1881;
	private static final int LEATHER = 1882;
	private static final int CORD = 1884;
	
	// Misc
	private static final int MIN_LEVEL = 39;
	
	// Skill
	private static final SkillHolder POISON = new SkillHolder(4035, 2);
	
	// Mobs
	private static final Map<Integer, Double> MOBS = new HashMap<>();
	static
	{
		MOBS.put(20836, 0.47); // pirates_zombie
		MOBS.put(20845, 0.40); // pirates_zombie_captain
		MOBS.put(21629, 0.40); // pirates_zombie_captain_1
		MOBS.put(21630, 0.40); // pirates_zombie_captain_2
	}
	
	public Q00365_DevilsLegacy()
	{
		super(365, "Devil's Legacy");
		addStartNpc(RANDOLF);
		addTalkId(RANDOLF, COLLOB);
		addKillId(MOBS.keySet());
		registerQuestItems(PIRATES_TREASURE_CHEST);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		String htmltext = null;
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "landolf_q0365_03.htm":
			{
				qs.startQuest();
				qs.setMemoState(1);
				htmltext = event;
				break;
			}
			case "landolf_q0365_06.html":
			{
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
			case "landolf_q0365_07.html":
			{
				htmltext = event;
				break;
			}
			case "REWARD":
			{
				if (!qs.isMemoState(1))
				{
					htmltext = "collob_q0365_05.html";
				}
				else if (!hasQuestItems(player, PIRATES_TREASURE_CHEST))
				{
					htmltext = "collob_q0365_03.html";
				}
				else if (player.getAdena() < 600)
				{
					htmltext = "collob_q0365_04.html";
				}
				else
				{
					final int itemId;
					final int chance;
					if (getRandom(100) < 80)
					{
						chance = getRandom(100);
						if (chance < 1)
						{
							itemId = ENCHANT_WEAPON_D;
						}
						else if (chance < 4)
						{
							itemId = ENCHANT_ARMOR_D;
						}
						else if (chance < 36)
						{
							itemId = THREAD;
						}
						else if (chance < 68)
						{
							itemId = CORD;
						}
						else
						{
							itemId = ANIMAL_BONE;
						}
						
						htmltext = "collob_q0365_06.html";
					}
					else
					{
						chance = getRandom(1000);
						if (chance < 10)
						{
							itemId = ENCHANT_WEAPON_C;
						}
						else if (chance < 40)
						{
							itemId = ENCHANT_ARMOR_C;
						}
						else if (chance < 60)
						{
							itemId = ENCHANT_WEAPON_D;
						}
						else if (chance < 260)
						{
							itemId = ENCHANT_ARMOR_D;
						}
						else if (chance < 445)
						{
							itemId = COKES;
						}
						else if (chance < 630)
						{
							itemId = STEEL;
						}
						else if (chance < 815)
						{
							itemId = LEATHER;
						}
						else
						{
							itemId = COARSE_BONE_POWDER;
						}
						
						npc.setTarget(player);
						npc.doCast(POISON.getSkill());
						npc.setCurrentMp(npc.getMaxMp());
						qs.setMemoState(2);
						htmltext = "collob_q0365_07.html";
					}
					
					takeItems(player, PIRATES_TREASURE_CHEST, 1);
					takeItems(player, Inventory.ADENA_ID, 600);
					rewardItems(player, itemId, 1);
				}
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
		switch (npc.getId())
		{
			case RANDOLF:
			{
				if (qs.isCreated())
				{
					htmltext = ((player.getLevel() >= MIN_LEVEL) ? "landolf_q0365_01.htm" : "landolf_q0365_02.html");
				}
				else if (qs.isStarted())
				{
					if (hasQuestItems(player, PIRATES_TREASURE_CHEST))
					{
						final long chestCount = getQuestItemsCount(player, PIRATES_TREASURE_CHEST);
						giveAdena(player, (chestCount * 400) + 19800, true);
						takeItems(player, PIRATES_TREASURE_CHEST, -1);
						htmltext = "landolf_q0365_05.html";
					}
					else
					{
						htmltext = "landolf_q0365_04.html";
					}
				}
				break;
			}
			case COLLOB:
			{
				if (qs.isStarted())
				{
					htmltext = (qs.isMemoState(1) ? "collob_q0365_01.html" : "collob_q0365_02.html");
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(player, -1, 3, npc);
		if (qs != null)
		{
			giveItemRandomly(qs.getPlayer(), npc, PIRATES_TREASURE_CHEST, 1, 0, MOBS.get(npc.getId()), true);
		}
	}
}
