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
package quests.Q10375_SuccubusDisciples;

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
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

import quests.Q10374_ThatPlaceSuccubus.Q10374_ThatPlaceSuccubus;

/**
 * Succubus Discipless (10375)
 * @URL https://l2wiki.com/Succubus_Disciples
 * @author Gigi, Trevor The Third, Mobius
 */
public class Q10375_SuccubusDisciples extends Quest
{
	// NPCs
	private static final int ZENYA = 32140;
	private static final int SUCCUBUS_OF_DEATH = 23191;
	private static final int SUCCUBUS_OF_DARKNESS = 23192;
	private static final int SUCCUBUS_OF_LUNACY = 23197;
	private static final int SUCCUBUS_OF_SILENCE = 23198;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	// Reward
	private static final int EXP_REWARD = 24782300;
	private static final int SP_REWARD = 5947;
	private static final int ADENA_REWARD = 498700;
	
	public Q10375_SuccubusDisciples()
	{
		super(10375);
		addStartNpc(ZENYA);
		addTalkId(ZENYA);
		addKillId(SUCCUBUS_OF_DEATH, SUCCUBUS_OF_DARKNESS, SUCCUBUS_OF_SILENCE, SUCCUBUS_OF_LUNACY);
		addCondMinLevel(MIN_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.FOURTH_CLASS_GROUP, "conditions.htm");
		addCondCompletedQuest(Q10374_ThatPlaceSuccubus.class.getSimpleName(), "conditions.htm");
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
			case "32140-02.htm":
			{
				htmltext = event;
				break;
			}
			case "32140-06.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoStateEx(SUCCUBUS_OF_DEATH, 0);
				qs.setMemoStateEx(SUCCUBUS_OF_DARKNESS, 0);
				htmltext = event;
				break;
			}
			case "32140-04.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				qs.setCond(3, true);
				qs.setMemoStateEx(SUCCUBUS_OF_SILENCE, 0);
				qs.setMemoStateEx(SUCCUBUS_OF_LUNACY, 0);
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
		String htmltext = getNoQuestMsg(player);
		if (qs.isCompleted())
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "32140-01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "32140-07.html";
						break;
					}
					case 2:
					{
						htmltext = "32140-03.html";
						break;
					}
					case 4:
					{
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.YOU_ARE_TRULY_AMAZING_FOR_DEFEATING_THE_SUCCUBUS_DISCIPLES));
						qs.exitQuest(false, true);
						htmltext = "32140-05.html";
						break;
					}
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
		if ((qs != null) && qs.isCond(1))
		{
			switch (npc.getId())
			{
				case SUCCUBUS_OF_DEATH:
				{
					final int killedSuccubusOfDeath = qs.getMemoStateEx(SUCCUBUS_OF_DEATH);
					if (killedSuccubusOfDeath < 5)
					{
						qs.setMemoStateEx(SUCCUBUS_OF_DEATH, killedSuccubusOfDeath + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case SUCCUBUS_OF_DARKNESS:
				{
					final int killedSuccubusOfDarkness = qs.getMemoStateEx(SUCCUBUS_OF_DARKNESS);
					if (killedSuccubusOfDarkness < 5)
					{
						qs.setMemoStateEx(SUCCUBUS_OF_DARKNESS, killedSuccubusOfDarkness + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedPhantomSoldiers = qs.getMemoStateEx(SUCCUBUS_OF_DEATH);
			final int killedPhantomWarriors = qs.getMemoStateEx(SUCCUBUS_OF_DARKNESS);
			
			if ((killedPhantomSoldiers == 5) && (killedPhantomWarriors == 5))
			{
				qs.setCond(2, true);
				playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
			}
		}
		else if ((qs != null) && qs.isCond(3))
		{
			switch (npc.getId())
			{
				case SUCCUBUS_OF_SILENCE:
				{
					final int killedSuccubusOfSilence = qs.getMemoStateEx(SUCCUBUS_OF_SILENCE);
					if (killedSuccubusOfSilence < 5)
					{
						qs.setMemoStateEx(SUCCUBUS_OF_SILENCE, killedSuccubusOfSilence + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case SUCCUBUS_OF_LUNACY:
				{
					final int killedSuccubusOfLunacy = qs.getMemoStateEx(SUCCUBUS_OF_LUNACY);
					if (killedSuccubusOfLunacy < 5)
					{
						qs.setMemoStateEx(SUCCUBUS_OF_LUNACY, killedSuccubusOfLunacy + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedSuccubusesOfSilence = qs.getMemoStateEx(SUCCUBUS_OF_SILENCE);
			final int killedSuccubusesOfLunacy = qs.getMemoStateEx(SUCCUBUS_OF_LUNACY);
			
			if ((killedSuccubusesOfSilence == 5) && (killedSuccubusesOfLunacy == 5))
			{
				qs.setCond(4);
				playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(2);
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_OF_DEATH, false, qs.getMemoStateEx(SUCCUBUS_OF_DEATH)));
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_OF_DARKNESS, false, qs.getMemoStateEx(SUCCUBUS_OF_DARKNESS)));
			return npcLogList;
		}
		else if ((qs != null) && qs.isCond(3))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(2);
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_OF_SILENCE, false, qs.getMemoStateEx(SUCCUBUS_OF_SILENCE)));
			npcLogList.add(new NpcLogListHolder(SUCCUBUS_OF_LUNACY, false, qs.getMemoStateEx(SUCCUBUS_OF_LUNACY)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
