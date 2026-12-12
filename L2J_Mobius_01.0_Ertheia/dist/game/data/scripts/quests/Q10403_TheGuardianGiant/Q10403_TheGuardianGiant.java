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
package quests.Q10403_TheGuardianGiant;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import quests.Q10402_NowhereToTurn.Q10402_NowhereToTurn;

/**
 * The Guardian Giant (10403)
 * @author St3eT, Trevor The Third
 */
public class Q10403_TheGuardianGiant extends Quest
{
	// NPCs
	private static final int NOVAIN = 33866;
	private static final int GUARDIAN_GIANT_AKUM = 27504;
	private static final int YINTZU = 20647;
	private static final int PALIOTE = 20648;
	private static final int HAMRUT = 20649;
	private static final int KRANROT = 20650;
	
	// Items
	private static final int GUARDIAN_GIANTS_NUCLEUS_FRAGMENT = 36713;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 58;
	private static final int MAX_LEVEL = 61;
	
	// Rewards
	private static final int EXP_REWARD = 6579090;
	private static final int SP_REWARD = 1578;
	private static final int GUILD_COINS_REWARD = 40;
	
	public Q10403_TheGuardianGiant()
	{
		super(10403);
		addStartNpc(NOVAIN);
		addTalkId(NOVAIN);
		addKillId(YINTZU, PALIOTE, HAMRUT, KRANROT);
		addKillId(GUARDIAN_GIANT_AKUM);
		registerQuestItems(GUARDIAN_GIANTS_NUCLEUS_FRAGMENT);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33866-09.htm");
		addCondCompletedQuest(Q10402_NowhereToTurn.class.getSimpleName(), "33866-09.htm");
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
			case "33866-02.htm":
			case "33866-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33866-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33866-07.html":
			{
				if (qs.isCond(3))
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
				htmltext = "33866-01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					case 2:
					{
						htmltext = "33866-05.html";
						break;
					}
					case 3:
					{
						htmltext = "33866-06.html";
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
		if ((qs != null) && qs.isStarted())
		{
			if (qs.isCond(2) && (npc.getId() == GUARDIAN_GIANT_AKUM))
			{
				qs.setCond(3, true);
				takeItems(killer, GUARDIAN_GIANTS_NUCLEUS_FRAGMENT, -1);
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_WITH_THE_POWER_OF_THE_GODS_CEASE_YOUR_MASQUERADING_AS_OUR_MASTERS_OR_ELSE);
			}
			else if (qs.isCond(1))
			{
				if (giveItemRandomly(killer, GUARDIAN_GIANTS_NUCLEUS_FRAGMENT, 1, 50, 1, true))
				{
					qs.setCond(2, true);
					final Npc akum = addSpawn(GUARDIAN_GIANT_AKUM, npc);
					akum.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WHO_IS_IT_THAT_THREATENS_US_YOU_WITH_THE_POWER_OF_THE_GODS_WHY_DO_YOU_COVET_OUR_POWERS);
					addAttackPlayerDesire(akum, killer);
				}
			}
		}
	}
}