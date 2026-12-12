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
package quests.Q10333_DisappearedSakum;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Disappeared Sakum (10333)
 * @author St3eT, Trevor The Third
 */
public class Q10333_DisappearedSakum extends Quest
{
	// NPCs
	private static final int BATHIS = 30332;
	private static final int VENT = 33176;
	private static final int SCHUNAIN = 33508;
	private static final int VUKU_ORC_WARRIOR = 20017;
	private static final int LANGK_LIZARDMEN = 20030;
	private static final int GIANT_VENOMOUS_SPIDER = 23021;
	private static final int POISONOUS_SPIDER = 23094;
	private static final int ARACHNID_PREDATOR = 23095;
	
	// Items
	private static final int SUSPICIOUS_BADGE = 17583;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	private static final int MAX_LEVEL = 40;
	
	// Rewards
	private static final int EXP_REWARD = 216000;
	private static final int SP_REWARD = 43;
	private static final int ADENA_REWARD = 80000;
	
	public Q10333_DisappearedSakum()
	{
		super(10333);
		addStartNpc(BATHIS);
		addTalkId(BATHIS, VENT, SCHUNAIN);
		addKillId(LANGK_LIZARDMEN, VUKU_ORC_WARRIOR, GIANT_VENOMOUS_SPIDER, POISONOUS_SPIDER, ARACHNID_PREDATOR);
		registerQuestItems(SUSPICIOUS_BADGE);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "30332-10.html");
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
			case "30332-02.htm":
			case "30332-03.htm":
			case "30332-04.htm":
			case "33176-02.html":
			case "33508-02.html":
			{
				htmltext = event;
				break;
			}
			case "30332-05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				htmltext = event;
				break;
			}
			case "33176-03.html":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
					qs.setCond(2, true);
					qs.setMemoStateEx(LANGK_LIZARDMEN, 0);
					qs.setMemoStateEx(VUKU_ORC_WARRIOR, 0);
				}
				break;
			}
			case "33508-03.html":
			{
				if (qs.isCond(3))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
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
				if (npc.getId() == BATHIS)
				{
					htmltext = "30332-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case BATHIS:
					{
						htmltext = qs.isCond(0) ? "30332-06.html" : "30332-07.html";
						break;
					}
					case VENT:
					{
						if (qs.isCond(1))
						{
							htmltext = "33176-01.html";
						}
						else if (qs.isCond(2))
						{
							htmltext = "33176-04.html";
						}
						else if (qs.isCond(3))
						{
							htmltext = "33176-05.html";
						}
						break;
					}
					case SCHUNAIN:
					{
						if (qs.isCond(3))
						{
							htmltext = "33508-01.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				switch (npc.getId())
				{
					case BATHIS:
					{
						htmltext = "30332-08.html";
						break;
					}
					case VENT:
					{
						htmltext = "33176-06.html";
						break;
					}
					case SCHUNAIN:
					{
						htmltext = "33508-04.html";
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(2))
		{
			switch (npc.getId())
			{
				case LANGK_LIZARDMEN:
				{
					final int killedLizardmen = qs.getMemoStateEx(LANGK_LIZARDMEN);
					if (killedLizardmen < 7)
					{
						qs.setMemoStateEx(LANGK_LIZARDMEN, killedLizardmen + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case VUKU_ORC_WARRIOR:
				{
					final int killedVakuOrc = qs.getMemoStateEx(VUKU_ORC_WARRIOR);
					if (killedVakuOrc < 5)
					{
						qs.setMemoStateEx(VUKU_ORC_WARRIOR, killedVakuOrc + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case GIANT_VENOMOUS_SPIDER:
				case POISONOUS_SPIDER:
				case ARACHNID_PREDATOR:
				{
					if ((getQuestItemsCount(killer, SUSPICIOUS_BADGE) < 5) && getRandomBoolean())
					{
						giveItems(killer, SUSPICIOUS_BADGE, 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedLizardmens = qs.getMemoStateEx(LANGK_LIZARDMEN);
			final int killedVakuOrcs = qs.getMemoStateEx(VUKU_ORC_WARRIOR);
			
			if ((getQuestItemsCount(killer, SUSPICIOUS_BADGE) == 5) && (killedLizardmens == 7) && (killedVakuOrcs == 5))
			{
				qs.setCond(3, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(2))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(2);
			npcLogList.add(new NpcLogListHolder(LANGK_LIZARDMEN, false, qs.getMemoStateEx(LANGK_LIZARDMEN)));
			npcLogList.add(new NpcLogListHolder(VUKU_ORC_WARRIOR, false, qs.getMemoStateEx(VUKU_ORC_WARRIOR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
