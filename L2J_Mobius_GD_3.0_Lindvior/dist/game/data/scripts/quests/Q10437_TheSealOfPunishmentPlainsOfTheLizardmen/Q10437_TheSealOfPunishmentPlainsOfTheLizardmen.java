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
package quests.Q10437_TheSealOfPunishmentPlainsOfTheLizardmen;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * The Seal of Punishment: Plains Of The Lizardmen (10437)
 * @author Stayway, Trevor The Third
 */
public class Q10437_TheSealOfPunishmentPlainsOfTheLizardmen extends Quest
{
	// NPCs
	private static final int LAKI = 32742;
	private static final int TANTA_LIZARDMAN_SCOUT = 22768;
	private static final int TANTA_LIZARDMAN_WARRIOR = 22769;
	private static final int TANTA_LIZARDMAN_SOLDIER = 22770;
	private static final int TANTA_LIZARDMAN_BERSERKER = 22771;
	private static final int TANTA_LIZARDMAN_ARCHER = 22772;
	private static final int TANTA_LIZARDMAN_WIZARD = 22773;
	private static final int TANTA_LIZARDMAN_SUMMONER = 22774;
	private static final int[] MONSTERS =
	{
		TANTA_LIZARDMAN_SCOUT,
		TANTA_LIZARDMAN_WARRIOR,
		TANTA_LIZARDMAN_SOLDIER,
		TANTA_LIZARDMAN_BERSERKER,
		TANTA_LIZARDMAN_ARCHER,
		TANTA_LIZARDMAN_WIZARD,
		TANTA_LIZARDMAN_SUMMONER,
	};
	
	// Items
	private static final int EMBRYO_FRAGMENT = 36687;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	
	// Rewards
	private static final int EXP_REWARD = 28240800;
	private static final int SP_REWARD = 282408;
	private static final int GUILD_COINS_REWARD = 60;
	
	public Q10437_TheSealOfPunishmentPlainsOfTheLizardmen()
	{
		super(10437);
		addStartNpc(LAKI);
		addTalkId(LAKI);
		addKillId(MONSTERS);
		registerQuestItems(EMBRYO_FRAGMENT);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.BOW_MASTER, "conditions.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = event;
		switch (event)
		{
			case "32742-02.htm":
			{
				htmltext = event;
				break;
			}
			case "32742-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "32742-06.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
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
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == LAKI)
				{
					htmltext = "32742-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if ((qs.isCond(1)) && (npc.getId() == LAKI))
				{
					htmltext = "32742-04.html";
					break;
				}
				else if (qs.isCond(2))
				{
					htmltext = "32742-05.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getNoQuestMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	private void giveItem(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			if (giveItemRandomly(player, EMBRYO_FRAGMENT, 1, 50, 1, true))
			{
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (killer.isInParty())
		{
			for (Player member : killer.getParty().getMembers())
			{
				if (LocationUtil.checkIfInRange(1500, npc, member, false))
				{
					giveItem(npc, member);
				}
			}
		}
		else
		{
			giveItem(npc, killer);
		}
	}
}
