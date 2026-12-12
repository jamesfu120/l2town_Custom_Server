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
package quests.Q10434_TheSealOfPunishmentSelMahumTrainingGrounds;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * The Seal of Punishment: Sel Mahum Training Grounds (10434)
 * @author Stayway, Trevor The Third
 */
public class Q10434_TheSealOfPunishmentSelMahumTrainingGrounds extends Quest
{
	// NPCs
	private static final int RUA = 33841;
	private static final int SEL_MAHUM_CHEF = 18908;
	private static final int SEL_MAHUM_DRILL_SERGEANT_WIZARD = 22775;
	private static final int SEL_MAHUM_TRAINING_OFFICER = 22776;
	private static final int SEL_MAHUM_DRILL_SERGEANT_WARRIOR = 22777;
	private static final int SEL_MAHUM_DRILL_SERGEANT_ARCHER = 22778;
	private static final int SEL_MAHUM_WARRIOR = 22779;
	private static final int SEL_MAHUM_RECRUIT_WIZARD = 22780;
	private static final int SEL_MAHUM_SOLDIER_WIZARD = 22781;
	private static final int SEL_MAHUM_RECRUIT_WARRIOR = 22782;
	private static final int SEL_MAHUM_SOLDIER_WARRIOR = 22783;
	private static final int SEL_MAHUM_RECRUIT_ARCHER = 22784;
	private static final int SEL_MAHUM_SOLDIER_ARCHER = 22785;
	private static final int SEL_MAHUM__SQUAD_LEADER_WIZARD = 22786;
	private static final int SEL_MAHUM_SQUAD_LEADER_WARRIOR = 22787;
	private static final int SEL_MAHUM_SQUAD_LEADER_ARCHER = 22788;
	private static final int[] MONSTERS =
	{
		SEL_MAHUM_CHEF,
		SEL_MAHUM_DRILL_SERGEANT_WIZARD,
		SEL_MAHUM_TRAINING_OFFICER,
		SEL_MAHUM_DRILL_SERGEANT_WARRIOR,
		SEL_MAHUM_DRILL_SERGEANT_ARCHER,
		SEL_MAHUM_WARRIOR,
		SEL_MAHUM_RECRUIT_WIZARD,
		SEL_MAHUM_SOLDIER_WIZARD,
		SEL_MAHUM_RECRUIT_WARRIOR,
		SEL_MAHUM_SOLDIER_WARRIOR,
		SEL_MAHUM_RECRUIT_ARCHER,
		SEL_MAHUM_SOLDIER_ARCHER,
		SEL_MAHUM__SQUAD_LEADER_WIZARD,
		SEL_MAHUM_SQUAD_LEADER_WARRIOR,
		SEL_MAHUM_SQUAD_LEADER_ARCHER,
	};
	
	// Items
	private static final int EVIDENCE_OF_CONSPIRACY = 36692;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	private static final Set<Integer> REGARDING_SEAL_CATEGORY = new HashSet<>();
	static
	{
		REGARDING_SEAL_CATEGORY.add(PlayerClass.DREADNOUGHT.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.TITAN.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.FORTUNE_SEEKER.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.MAESTRO.getId());
	}
	
	// Rewards
	private static final int EXP_REWARD = 28240800;
	private static final int SP_REWARD = 282408;
	private static final int GUILD_COINS_REWARD = 60;
	
	public Q10434_TheSealOfPunishmentSelMahumTrainingGrounds()
	{
		super(10434);
		addStartNpc(RUA);
		addTalkId(RUA);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondStart(p -> REGARDING_SEAL_CATEGORY.contains(p.getPlayerClass().getId()), "conditions.htm");
		registerQuestItems(EVIDENCE_OF_CONSPIRACY);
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
			case "33841-02.htm":
			{
				htmltext = event;
				break;
			}
			case "33841-03.htm":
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
			case "33841-06.html":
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
				if (npc.getId() == RUA)
				{
					htmltext = "33841-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if ((qs.isCond(1)) && (npc.getId() == RUA))
				{
					htmltext = "33841-04.html";
					break;
				}
				else if (qs.isCond(2))
				{
					htmltext = "33841-05.html";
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
			if (giveItemRandomly(player, EVIDENCE_OF_CONSPIRACY, 1, 50, 1, true))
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
