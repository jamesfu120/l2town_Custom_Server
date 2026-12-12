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
package quests.Q00251_NoSecrets;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * No Secrets (251)
 * @author Dumpster, Mobius
 */
public class Q00251_NoSecrets extends Quest
{
	private static final int PINAPS = 30201;
	private static final int DIARY = 15508;
	private static final int TABLE = 15509;
	
	// Misc
	private static final int MIN_LEVEL = 82;
	private static final int DIARY_COUNT = 10;
	private static final int TABLE_COUNT = 5;
	
	// Xel recruits drop the diary, xel trainers drop the table. Chances are per 1000 kills.
	private static final Map<Integer, Integer> DIARY_MOBS = new HashMap<>();
	private static final Map<Integer, Integer> TABLE_MOBS = new HashMap<>();
	static
	{
		DIARY_MOBS.put(22780, 484); // xel_recruit_mage
		DIARY_MOBS.put(22781, 643); // xel_recruit_high_mage
		DIARY_MOBS.put(22782, 484); // xel_recruit_warrior
		DIARY_MOBS.put(22783, 469); // xel_recruit_high_warrior
		DIARY_MOBS.put(22784, 484); // xel_recruit_sniper
		DIARY_MOBS.put(22785, 226); // xel_recruit_high_sniper
		
		TABLE_MOBS.put(22775, 870); // xel_trainer_mage
		TABLE_MOBS.put(22777, 870); // xel_trainer_warrior
		TABLE_MOBS.put(22778, 870); // xel_trainer_sniper
	}
	
	public Q00251_NoSecrets()
	{
		super(251);
		addStartNpc(PINAPS);
		addTalkId(PINAPS);
		addKillId(DIARY_MOBS.keySet());
		addKillId(TABLE_MOBS.keySet());
		registerQuestItems(DIARY, TABLE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if ("pinaps_q0251_04.htm".equals(event))
		{
			return event;
		}
		
		if ("pinaps_q0251_05.htm".equals(event) && qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
			return event;
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = (player.getLevel() >= MIN_LEVEL) ? "pinaps_q0251_01.htm" : "pinaps_q0251_02.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "pinaps_q0251_06.htm";
				}
				else if ((qs.isCond(2)) && (getQuestItemsCount(player, DIARY) >= DIARY_COUNT) && (getQuestItemsCount(player, TABLE) >= TABLE_COUNT))
				{
					htmltext = "pinaps_q0251_07.htm";
					giveAdena(player, 313355, true);
					addExpAndSp(player, 56787, 160578);
					qs.exitQuest(false, true);
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "pinaps_q0251_03.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public boolean checkPartyMember(Player member, Npc npc)
	{
		final QuestState qs = getQuestState(member, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return false;
		}
		
		return DIARY_MOBS.containsKey(npc.getId()) ? (getQuestItemsCount(member, DIARY) < DIARY_COUNT) : (getQuestItemsCount(member, TABLE) < TABLE_COUNT);
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player member = getRandomPartyMember(player, npc);
		if (member == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		final Integer diaryChance = DIARY_MOBS.get(npcId);
		if (diaryChance != null)
		{
			if (getRandom(1000) >= diaryChance.intValue())
			{
				return;
			}
			
			giveItems(member, DIARY, 1);
		}
		else
		{
			if (getRandom(1000) >= TABLE_MOBS.get(npcId).intValue())
			{
				return;
			}
			
			giveItems(member, TABLE, 1);
		}
		
		if ((getQuestItemsCount(member, DIARY) >= DIARY_COUNT) && (getQuestItemsCount(member, TABLE) >= TABLE_COUNT))
		{
			getQuestState(member, false).setCond(2, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
