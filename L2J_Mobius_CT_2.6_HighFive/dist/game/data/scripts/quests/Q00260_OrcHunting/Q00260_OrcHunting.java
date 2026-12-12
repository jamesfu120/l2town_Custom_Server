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
package quests.Q00260_OrcHunting;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;

import ai.others.NewbieGuide.NewbieGuide;

/**
 * Orc Hunting (260)
 * @author xban1x, Mobius
 */
public class Q00260_OrcHunting extends Quest
{
	// NPC
	private static final int RAYEN = 30221;
	
	// Items
	private static final int ORC_AMULET = 1114;
	private static final int ORC_NECKLACE = 1115;
	private static final ItemHolder SPIRITSHOTS_NO_GRADE_FOR_ROOKIES = new ItemHolder(5790, 3000);
	private static final ItemHolder SOULSHOTS_NO_GRADE_FOR_ROOKIES = new ItemHolder(5789, 6000);
	
	// Monsters
	private static final Map<Integer, Integer> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(20468, ORC_AMULET); // Kaboo Orc
		MONSTERS.put(20469, ORC_AMULET); // Kaboo Orc Archer
		MONSTERS.put(20470, ORC_AMULET); // Kaboo Orc Grunt
		MONSTERS.put(20471, ORC_NECKLACE); // Kaboo Orc Fighter
		MONSTERS.put(20472, ORC_NECKLACE); // Kaboo Orc Fighter Leader
		MONSTERS.put(20473, ORC_NECKLACE); // Kaboo Orc Fighter Lieutenant
	}
	
	// Misc
	private static final int MIN_LEVEL = 6;
	private static final int GUIDE_MISSION = 41;
	
	public Q00260_OrcHunting()
	{
		super(260);
		addStartNpc(RAYEN);
		addTalkId(RAYEN);
		addKillId(MONSTERS.keySet());
		registerQuestItems(ORC_AMULET, ORC_NECKLACE);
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
			case "30221-04.htm":
			{
				if (qs.isCreated() && (player.getRace() == Race.ELF) && (player.getLevel() >= MIN_LEVEL))
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "30221-07.html":
			{
				if (qs.isStarted())
				{
					qs.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
			case "30221-08.html":
			{
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			if (player.getRace() != Race.ELF)
			{
				return "30221-01.html";
			}
			
			return (player.getLevel() >= MIN_LEVEL) ? "30221-03.htm" : "30221-02.html";
		}
		
		if (qs.isStarted())
		{
			final int[] itemIds = getRegisteredItemIds();
			if (!hasAtLeastOneQuestItem(player, itemIds))
			{
				return "30221-05.html";
			}
			
			final long amulets = getQuestItemsCount(player, ORC_AMULET);
			final long necklaces = getQuestItemsCount(player, ORC_NECKLACE);
			giveAdena(player, ((amulets * 12) + (necklaces * 30) + (((amulets + necklaces) >= 10) ? 1000 : 0)), true);
			takeItems(player, -1, itemIds);
			
			if ((player.getLevel() < 25) && (getOneTimeQuestFlag(player, 57) == 0))
			{
				if (player.isMageClass())
				{
					giveItems(player, SPIRITSHOTS_NO_GRADE_FOR_ROOKIES);
					playSound(player, "tutorial_voice_027");
				}
				else
				{
					giveItems(player, SOULSHOTS_NO_GRADE_FOR_ROOKIES);
					playSound(player, "tutorial_voice_026");
				}
				
				setOneTimeQuestFlag(player, 57, 1);
			}
			
			// Newbie Guide.
			final Quest newbieGuide = ScriptManager.getInstance().getScript(NewbieGuide.class.getSimpleName());
			if (newbieGuide != null)
			{
				final QuestState newbieGuideQs = newbieGuide.getQuestState(player, true);
				if (!haveNRMemo(newbieGuideQs, GUIDE_MISSION))
				{
					setNRMemo(newbieGuideQs, GUIDE_MISSION);
					setNRMemoState(newbieGuideQs, GUIDE_MISSION, 1000);
					showOnScreenMsg(player, NpcStringId.ACQUISITION_OF_SOULSHOT_FOR_BEGINNERS_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
				}
				else
				{
					final int memoState = getNRMemoState(newbieGuideQs, GUIDE_MISSION);
					if (((memoState % 10000) / 1000) != 1)
					{
						setNRMemo(newbieGuideQs, GUIDE_MISSION);
						setNRMemoState(newbieGuideQs, GUIDE_MISSION, memoState + 1000);
						showOnScreenMsg(player, NpcStringId.ACQUISITION_OF_SOULSHOT_FOR_BEGINNERS_COMPLETE_N_GO_FIND_THE_NEWBIE_GUIDE, 2, 5000);
					}
				}
			}
			
			return "30221-06.html";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail hands the proof to one party member near the kill who is on the quest.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 1, npc);
		if ((qs == null) || (getRandom(10) <= 4))
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, MONSTERS.get(npc.getId()), 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
