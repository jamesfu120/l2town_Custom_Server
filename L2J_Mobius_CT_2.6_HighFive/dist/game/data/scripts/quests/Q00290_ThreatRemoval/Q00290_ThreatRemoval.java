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
package quests.Q00290_ThreatRemoval;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00251_NoSecrets.Q00251_NoSecrets;

/**
 * Threat Removal (290)
 * @author Adry_85, Mobius
 */
public class Q00290_ThreatRemoval extends Quest
{
	// NPC
	private static final int PINAPS = 30201;
	
	// Items
	private static final int ENCHANT_WEAPON_S = 959;
	private static final int ENCHANT_ARMOR_S = 960;
	private static final int FIRE_CRYSTAL = 9552;
	private static final int SEL_MAHUM_ID_TAG = 15714;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int TAG_COUNT = 400;
	
	// The training officer is the one that yields a tag outright before the roll for a second.
	private static final int SEL_MAHUM_TRAINING_OFFICER = 22776;
	private static final Map<Integer, Integer> MOBS_TAG = new HashMap<>();
	static
	{
		MOBS_TAG.put(22775, 932); // Sel Mahum Drill Sergeant
		MOBS_TAG.put(SEL_MAHUM_TRAINING_OFFICER, 397); // Sel Mahum Training Officer
		MOBS_TAG.put(22777, 932); // Sel Mahum Drill Sergeant
		MOBS_TAG.put(22778, 932); // Sel Mahum Drill Sergeant
		MOBS_TAG.put(22780, 363); // Sel Mahum Recruit
		MOBS_TAG.put(22781, 483); // Sel Mahum Soldier
		MOBS_TAG.put(22782, 363); // Sel Mahum Recruit
		MOBS_TAG.put(22783, 352); // Sel Mahum Soldier
		MOBS_TAG.put(22784, 363); // Sel Mahum Recruit
		MOBS_TAG.put(22785, 169); // Sel Mahum Soldier
	}
	
	public Q00290_ThreatRemoval()
	{
		super(290);
		addStartNpc(PINAPS);
		addTalkId(PINAPS);
		addKillId(MOBS_TAG.keySet());
		registerQuestItems(SEL_MAHUM_ID_TAG);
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
			case "30201-02.html":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					break;
				}
				
				qs.startQuest();
				return event;
			}
			case "30201-06.html":
			{
				if (!qs.isCond(1) || (getQuestItemsCount(player, SEL_MAHUM_ID_TAG) < TAG_COUNT))
				{
					break;
				}
				
				takeItems(player, SEL_MAHUM_ID_TAG, TAG_COUNT);
				switch (getRandom(10))
				{
					case 0:
					{
						rewardItems(player, ENCHANT_WEAPON_S, 1);
						break;
					}
					case 1:
					case 2:
					case 3:
					{
						rewardItems(player, ENCHANT_ARMOR_S, 1);
						break;
					}
					case 4:
					case 5:
					{
						rewardItems(player, ENCHANT_ARMOR_S, 2);
						break;
					}
					case 6:
					{
						rewardItems(player, ENCHANT_ARMOR_S, 3);
						break;
					}
					case 7:
					case 8:
					{
						rewardItems(player, FIRE_CRYSTAL, 1);
						break;
					}
					default:
					{
						rewardItems(player, FIRE_CRYSTAL, 2);
						break;
					}
				}
				
				return event;
			}
			case "30201-07.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				return event;
			}
			case "exit":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				if (hasQuestItems(player, SEL_MAHUM_ID_TAG))
				{
					return "30201-08.html";
				}
				
				qs.exitQuest(true, true);
				return "30201-09.html";
			}
			case "30201-10.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return canStart(player) ? "30201-01.htm" : "30201-03.html";
		}
		
		if (!qs.isCond(1))
		{
			return getNoQuestMsg(player);
		}
		
		return (getQuestItemsCount(player, SEL_MAHUM_ID_TAG) < TAG_COUNT) ? "30201-04.html" : "30201-05.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail registers the killer twice at the top of MY_DYING plus once in the party loop, then picks one within 1500.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		final Player member = qs.getPlayer();
		if (npcId == SEL_MAHUM_TRAINING_OFFICER)
		{
			giveItems(member, SEL_MAHUM_ID_TAG, 1);
		}
		
		// Only the rolled tag carries the sound in retail, the outright one is silent.
		if (getRandom(1000) < MOBS_TAG.get(npcId).intValue())
		{
			giveItems(member, SEL_MAHUM_ID_TAG, 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	private static boolean canStart(Player player)
	{
		if (player.getLevel() < MIN_LEVEL)
		{
			return false;
		}
		
		final QuestState prev = player.getQuestState(Q00251_NoSecrets.class.getSimpleName());
		return (prev != null) && prev.isCompleted();
	}
}
