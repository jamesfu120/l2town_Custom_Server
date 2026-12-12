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
package quests.Q10441_ChasingMeccadan;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import quests.Q10440_TheSealOfPunishmentTheFields.Q10440_TheSealOfPunishmentTheFields;

/**
 * Chasing Meccadan (10441)
 * @URL https://l2wiki.com/Chasing_Meccadan
 * @author Gigi, Trevor The Third, Mobius
 */
public class Q10441_ChasingMeccadan extends Quest
{
	// NPCs
	private static final int HELVETICA = 32641;
	private static final int ATHENIA = 32643;
	private static final int DIMENSIONAL_DOOR = 33869;
	private static final int AWAKENING_MECCADEN = 27505;
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	
	// Rewards
	private static final int EXP_REWARD = 14120400;
	private static final int SP_REWARD = 3388;
	private static final int GUILD_COINS_REWARD = 30;
	
	public Q10441_ChasingMeccadan()
	{
		super(10441);
		addStartNpc(HELVETICA, ATHENIA);
		addTalkId(HELVETICA, ATHENIA, DIMENSIONAL_DOOR);
		addKillId(AWAKENING_MECCADEN);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.MAGE_GROUP, "conditions.htm");
		addCondCompletedQuest(Q10440_TheSealOfPunishmentTheFields.class.getSimpleName(), "conditions.htm");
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
			case "32641-02.htm":
			case "32641-03.htm":
			case "32641-07.html":
			case "32643-02.htm":
			case "32643-03.htm":
			case "32643-07.html":
			{
				htmltext = event;
				break;
			}
			case "32641-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				htmltext = event;
				break;
			}
			case "32643-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(2);
				htmltext = event;
				break;
			}
			case "spawn":
			{
				final Npc maccaden = addSpawn(AWAKENING_MECCADEN, npc.getX() + 80, npc.getY() + 80, npc.getZ(), npc.getHeading(), false, 120000, true);
				maccaden.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.COVETING_THE_POWER_OF_THE_SEAL_HUH_SUCH_COURAGE_SHOULD_BE_REWARDED_WITH_DEATH);
				addAttackPlayerDesire(maccaden, player);
				break;
			}
			case "32641-08.html":
			case "32643-08.html":
			{
				if (qs.isCond(2) || qs.isCond(3))
				{
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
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
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == HELVETICA)
				{
					htmltext = "32641-01.htm";
				}
				else if (npc.getId() == ATHENIA)
				{
					htmltext = "32643-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						if (npc.getId() == HELVETICA)
						{
							htmltext = "32641-05.html";
						}
						else if (npc.getId() == ATHENIA)
						{
							htmltext = "32643-05.html";
						}
						else if (npc.getId() == DIMENSIONAL_DOOR)
						{
							htmltext = "33869-01.html";
						}
						break;
					}
					case 2:
					{
						if (npc.getId() == HELVETICA)
						{
							htmltext = "32641-06.html";
						}
						else if (npc.getId() == ATHENIA)
						{
							htmltext = "32643-09.html";
						}
						break;
					}
					case 3:
					{
						if (npc.getId() == ATHENIA)
						{
							htmltext = "32643-06.html";
						}
						else if (npc.getId() == HELVETICA)
						{
							htmltext = "32641-09.html";
						}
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
			npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.FOOLS_YOU_HAVE_ALSO_BEEN_USED_BY_SHILEN_ARGH_EVEN_IF_I_DIE_THE_SEAL_OF_PUNISHMENT_WILL_ARGHHH);
			
			if (qs.isMemoState(1))
			{
				qs.setCond(2, true);
			}
			else if (qs.isMemoState(2))
			{
				qs.setCond(3, true);
			}
		}
	}
}
