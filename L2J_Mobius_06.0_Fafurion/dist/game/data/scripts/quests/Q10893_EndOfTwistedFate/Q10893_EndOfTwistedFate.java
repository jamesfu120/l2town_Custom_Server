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
package quests.Q10893_EndOfTwistedFate;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Faction;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10459_ASickAmbition.Q10459_ASickAmbition;
import quests.Q10892_RevengeOneStepAtATime.Q10892_RevengeOneStepAtATime;

/**
 * End of Twisted Fate (10893)
 * @author Altur
 */
public class Q10893_EndOfTwistedFate extends Quest
{
	// NPCs
	private static final int LEONA_ONE_HAND = 34425;
	private static final int LEONA_NEW_HAND = 34426;
	
	// Monsters
	private static final int ATELIA_YUYURINA = 24159;
	private static final int ATELIA_POPOBENA = 24160;
	
	// Boss
	private static final int ETIS_VAN_ETINA = 26328;
	
	// Rewards
	private static final int IMMORTAL_SCROLL_CHAPTER_1 = 46153;
	private static final int RUNE_STONE = 39738;
	private static final int HUNTERS_AMULET = 47739;
	
	// Misc
	private static final int MIN_LEVEL = 103;
	private static final int FACTION_LEVEL = 10;
	private static final int MONSTER_COUNT = 10;
	private static final String YUYURINA_COUNT_VAR = "KillCount" + ATELIA_YUYURINA;
	private static final String POPOBENA_COUNT_VAR = "KillCount" + ATELIA_POPOBENA;
	
	public Q10893_EndOfTwistedFate()
	{
		super(10893);
		addStartNpc(LEONA_ONE_HAND);
		addTalkId(LEONA_ONE_HAND, LEONA_NEW_HAND);
		addKillId(ATELIA_YUYURINA, ATELIA_POPOBENA, ETIS_VAN_ETINA);
		addCondMinLevel(MIN_LEVEL, "at_liona_onehand_q10893_02.htm");
		addFactionLevel(Faction.BLACKBIRD_CLAN, FACTION_LEVEL, "at_liona_onehand_q10893_02.htm");
		addCondCompletedQuest(Q10892_RevengeOneStepAtATime.class.getSimpleName(), "at_liona_onehand_q10893_02a.htm");
		addCondCompletedQuest(Q10459_ASickAmbition.class.getSimpleName(), "at_liona_onehand_q10893_02a.htm");
	}
	
	@Override
	public String getStartConditionHtml(Player player, Npc npc)
	{
		if (super.getStartConditionHtml(player, npc) == null)
		{
			return null;
		}
		
		// Retail answers with the second page whenever one of the two required quests is missing, whatever the level and the amity are.
		if (!isCompleted(player, Q10892_RevengeOneStepAtATime.class.getSimpleName()) || !isCompleted(player, Q10459_ASickAmbition.class.getSimpleName()))
		{
			return "at_liona_onehand_q10893_02a.htm";
		}
		
		return "at_liona_onehand_q10893_02.htm";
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
			case "at_liona_onehand_q10893_03.htm":
			case "at_liona_onehand_q10893_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "at_liona_onehand_q10893_05.htm";
				break;
			}
			case "reward":
			{
				if (!qs.isCond(5) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, 108766499040L, 108766440);
				giveItems(player, IMMORTAL_SCROLL_CHAPTER_1, 1);
				giveItems(player, RUNE_STONE, 1);
				giveItems(player, HUNTERS_AMULET, 1);
				qs.exitQuest(false, true);
				htmltext = "at_liona_newhand_q10893_05.htm";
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
				if (npc.getId() == LEONA_ONE_HAND)
				{
					htmltext = "at_liona_onehand_q10893_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case LEONA_ONE_HAND:
					{
						if (qs.isCond(1))
						{
							htmltext = "at_liona_onehand_q10893_06.htm";
						}
						else if (!qs.isCond(5))
						{
							if (qs.isCond(2))
							{
								qs.setCond(3, true);
							}
							
							htmltext = "at_liona_onehand_q10893_07.htm";
						}
						break;
					}
					case LEONA_NEW_HAND:
					{
						if (qs.isCond(1))
						{
							htmltext = "at_liona_newhand_q10893_01.htm";
						}
						else if (qs.isCond(2) || qs.isCond(3))
						{
							qs.setCond(4, true);
							htmltext = "at_liona_newhand_q10893_02.htm";
						}
						else if (qs.isCond(4))
						{
							htmltext = "at_liona_newhand_q10893_03.htm";
						}
						else if (qs.isCond(5))
						{
							htmltext = "at_liona_newhand_q10893_04.htm";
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
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		executeForEachPlayer(player, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		if (npc.getId() == ETIS_VAN_ETINA)
		{
			if (qs.isCond(4))
			{
				qs.setCond(5, true);
			}
			
			return;
		}
		
		if (!qs.isCond(1))
		{
			return;
		}
		
		final String variable = (npc.getId() == ATELIA_YUYURINA) ? YUYURINA_COUNT_VAR : POPOBENA_COUNT_VAR;
		final int killCount = qs.getInt(variable);
		if (killCount >= MONSTER_COUNT)
		{
			return;
		}
		
		qs.set(variable, killCount + 1);
		if ((qs.getInt(YUYURINA_COUNT_VAR) >= MONSTER_COUNT) && (qs.getInt(POPOBENA_COUNT_VAR) >= MONSTER_COUNT))
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			sendNpcLogList(player);
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(2);
			npcLogList.add(new NpcLogListHolder(ATELIA_YUYURINA, false, qs.getInt(YUYURINA_COUNT_VAR)));
			npcLogList.add(new NpcLogListHolder(ATELIA_POPOBENA, false, qs.getInt(POPOBENA_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
	
	private static boolean isCompleted(Player player, String questName)
	{
		final QuestState qs = player.getQuestState(questName);
		return (qs != null) && qs.isCompleted();
	}
}
