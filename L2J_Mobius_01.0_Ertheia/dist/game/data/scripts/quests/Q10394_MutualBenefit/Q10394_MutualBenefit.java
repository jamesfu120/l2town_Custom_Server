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
package quests.Q10394_MutualBenefit;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Mutual Benefit (10394)
 * @author St3eT, Trevor The Third
 */
public class Q10394_MutualBenefit extends Quest
{
	// NPCs
	private static final int KELIOS = 33862;
	private static final int HUNTER_GARGOYLE = 20241;
	private static final int TARLK_BASILISK = 20573;
	private static final int ELDER_TARLK_BASILISK = 20574;
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 46;
	private static final int MAX_LEVEL = 52;
	
	// Rewards
	private static final int EXP_REWARD = 3151312;
	private static final int SP_REWARD = 756;
	private static final int GUILD_COINS_REWARD = 26;
	
	public Q10394_MutualBenefit()
	{
		super(10394);
		addStartNpc(KELIOS);
		addTalkId(KELIOS);
		addKillId(HUNTER_GARGOYLE, TARLK_BASILISK, ELDER_TARLK_BASILISK);
		addCondNotRace(Race.ERTHEIA, "33862-09.html");
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33862-08.htm");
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
			case "33862-02.htm":
			case "33862-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33862-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoStateEx(HUNTER_GARGOYLE, 0);
				qs.setMemoStateEx(TARLK_BASILISK, 0);
				qs.setMemoStateEx(ELDER_TARLK_BASILISK, 0);
				htmltext = event;
				break;
			}
			case "33862-07.html":
			{
				if (qs.isCond(2))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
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
				htmltext = "33862-01.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "33862-05.html";
				}
				else if (qs.isCond(2))
				{
					htmltext = "33862-06.html";
				}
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
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			switch (npc.getId())
			{
				case HUNTER_GARGOYLE:
				{
					final int killedGargoyle = qs.getMemoStateEx(HUNTER_GARGOYLE);
					if (killedGargoyle < 15)
					{
						qs.setMemoStateEx(HUNTER_GARGOYLE, killedGargoyle + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case TARLK_BASILISK:
				{
					final int killedBasilisk = qs.getMemoStateEx(TARLK_BASILISK);
					if (killedBasilisk < 20)
					{
						qs.setMemoStateEx(TARLK_BASILISK, killedBasilisk + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case ELDER_TARLK_BASILISK:
				{
					final int killedElderBasilisk = qs.getMemoStateEx(ELDER_TARLK_BASILISK);
					if (killedElderBasilisk < 20)
					{
						qs.setMemoStateEx(ELDER_TARLK_BASILISK, killedElderBasilisk + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedGargoyles = qs.getMemoStateEx(HUNTER_GARGOYLE);
			final int killedBasilisks = qs.getMemoStateEx(TARLK_BASILISK);
			final int killedElderBasilisks = qs.getMemoStateEx(ELDER_TARLK_BASILISK);
			
			if ((killedGargoyles == 15) && (killedBasilisks == 20) && (killedElderBasilisks == 20))
			{
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isStarted() && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(3);
			npcLogList.add(new NpcLogListHolder(HUNTER_GARGOYLE, false, qs.getMemoStateEx(HUNTER_GARGOYLE)));
			npcLogList.add(new NpcLogListHolder(TARLK_BASILISK, false, qs.getMemoStateEx(TARLK_BASILISK)));
			npcLogList.add(new NpcLogListHolder(ELDER_TARLK_BASILISK, false, qs.getMemoStateEx(ELDER_TARLK_BASILISK)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
