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
package quests.Q10371_GraspThyPower;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10370_MenacingTimes.Q10370_MenacingTimes;

/**
 * Grasp Thy Power (10371)
 * @URL https://l2wiki.com/Grasp_Thy_Power
 * @author Gigi, Trevor The Third, Mobius
 */
public class Q10371_GraspThyPower extends Quest
{
	// NPCs
	private static final int GERKENSHTEIN = 33648;
	private static final int SUCCUBUS_SOLDIER = 23181;
	private static final int SUCCUBUS_WARRIOR = 23182;
	private static final int SUCCUBUS_ARCHER = 23183;
	private static final int SUCCUBUS_SHAMAN = 23184;
	private static final int BLOODY_SUCCUBUS = 23185;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int MAX_LEVEL = 81;
	
	// Rewards
	private static final int EXP_REWARD = 22641900;
	private static final int SP_REWARD = 5434;
	private static final int ADENA_REWARD = 484990;
	
	public Q10371_GraspThyPower()
	{
		super(10371);
		addStartNpc(GERKENSHTEIN);
		addTalkId(GERKENSHTEIN);
		addKillId(SUCCUBUS_SOLDIER, SUCCUBUS_WARRIOR, SUCCUBUS_ARCHER, SUCCUBUS_SHAMAN, BLOODY_SUCCUBUS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.FOURTH_CLASS_GROUP, "conditions.htm");
		addCondCompletedQuest(Q10370_MenacingTimes.class.getSimpleName(), "conditions.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "33648-02.htm":
			case "33648-03.htm":
			case "33648-07.html":
			{
				htmltext = event;
				break;
			}
			case "33648-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoStateEx(SUCCUBUS_SOLDIER, 0);
				qs.setMemoStateEx(SUCCUBUS_WARRIOR, 0);
				qs.setMemoStateEx(SUCCUBUS_ARCHER, 0);
				qs.setMemoStateEx(SUCCUBUS_SHAMAN, 0);
				qs.setMemoStateEx(BLOODY_SUCCUBUS, 0);
				htmltext = event;
				break;
			}
			case "33648-08.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				giveAdena(player, ADENA_REWARD, true);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				qs.exitQuest(false, true);
				htmltext = event;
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
				htmltext = "33648-01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = (qs.isCond(1)) ? "33648-05.htm" : "33648-06.html";
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "complete.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			switch (npc.getId())
			{
				case SUCCUBUS_SOLDIER:
				{
					final int killedSuccubusSoldier = qs.getMemoStateEx(SUCCUBUS_SOLDIER);
					if (killedSuccubusSoldier < 12)
					{
						qs.setMemoStateEx(SUCCUBUS_SOLDIER, killedSuccubusSoldier + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case SUCCUBUS_WARRIOR:
				{
					final int killedSuccubusWarrior = qs.getMemoStateEx(SUCCUBUS_WARRIOR);
					if (killedSuccubusWarrior < 12)
					{
						qs.setMemoStateEx(SUCCUBUS_WARRIOR, killedSuccubusWarrior + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case SUCCUBUS_ARCHER:
				{
					final int killedSuccubusArcher = qs.getMemoStateEx(SUCCUBUS_ARCHER);
					if (killedSuccubusArcher < 8)
					{
						qs.setMemoStateEx(SUCCUBUS_ARCHER, killedSuccubusArcher + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case SUCCUBUS_SHAMAN:
				{
					final int killedSuccubusShaman = qs.getMemoStateEx(SUCCUBUS_SHAMAN);
					if (killedSuccubusShaman < 8)
					{
						qs.setMemoStateEx(SUCCUBUS_SHAMAN, killedSuccubusShaman + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case BLOODY_SUCCUBUS:
				{
					final int killedBloodySuccubus = qs.getMemoStateEx(BLOODY_SUCCUBUS);
					if (killedBloodySuccubus < 5)
					{
						qs.setMemoStateEx(BLOODY_SUCCUBUS, killedBloodySuccubus + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedSuccubusSoldiers = qs.getMemoStateEx(SUCCUBUS_SOLDIER);
			final int killedSuccubusWarriors = qs.getMemoStateEx(SUCCUBUS_WARRIOR);
			final int killedSuccubusArchers = qs.getMemoStateEx(SUCCUBUS_ARCHER);
			final int killedSuccubusShamans = qs.getMemoStateEx(SUCCUBUS_SHAMAN);
			final int killedBloodySuccubuses = qs.getMemoStateEx(BLOODY_SUCCUBUS);
			
			if ((killedSuccubusSoldiers == 12) && (killedSuccubusWarriors == 12) && (killedSuccubusArchers == 8) && (killedSuccubusShamans == 8) && (killedBloodySuccubuses == 5))
			{
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(5);
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_SOLDIER, false, qs.getMemoStateEx(SUCCUBUS_SOLDIER)));
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_WARRIOR, false, qs.getMemoStateEx(SUCCUBUS_WARRIOR)));
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_ARCHER, false, qs.getMemoStateEx(SUCCUBUS_ARCHER)));
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_SHAMAN, false, qs.getMemoStateEx(SUCCUBUS_SHAMAN)));
			npcLogList.add(new NpcLogListHolder(BLOODY_SUCCUBUS, false, qs.getMemoStateEx(BLOODY_SUCCUBUS)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
