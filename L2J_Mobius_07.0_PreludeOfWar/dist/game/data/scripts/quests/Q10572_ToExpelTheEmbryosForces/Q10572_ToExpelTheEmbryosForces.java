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
package quests.Q10572_ToExpelTheEmbryosForces;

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
import org.l2jmobius.gameserver.network.NpcStringId;

import quests.Q10854_ToSeizeTheFortress.Q10854_ToSeizeTheFortress;

/**
 * To Expel the Embryo's Forces (10572)
 * @author Altur
 */
public class Q10572_ToExpelTheEmbryosForces extends Quest
{
	// NPC
	private static final int VAN_DYKE = 34235;
	
	// Bosses
	private static final int KELBIM = 26124;
	private static final int BURNSTEIN = 26136;
	private static final int MALISS = 25876;
	private static final int ISADORA = 25877;
	
	// Rewards
	private static final int IMMORTAL_SCROLL_CHAPTER_1 = 46153;
	private static final int RUNE_STONE = 39738;
	private static final int HUNTERS_AMULET = 47739;
	
	// Misc
	private static final int MIN_LEVEL = 101;
	private static final int FACTION_LEVEL = 10;
	private static final int APOSTLES_REQUIRED = 2;
	private static final String KILL_COUNT_VAR = "KilledApostles";
	
	public Q10572_ToExpelTheEmbryosForces()
	{
		super(10572);
		addStartNpc(VAN_DYKE);
		addTalkId(VAN_DYKE);
		addKillId(KELBIM, BURNSTEIN, MALISS, ISADORA);
		addCondMinLevel(MIN_LEVEL, "royal_maestre_q10572_02.htm");
		addCondCompletedQuest(Q10854_ToSeizeTheFortress.class.getSimpleName(), "royal_maestre_q10572_02.htm");
		addFactionLevel(Faction.KINGDOM_ROYAL_GUARDS, FACTION_LEVEL, "");
	}
	
	@Override
	public String getStartConditionHtml(Player player, Npc npc)
	{
		if (super.getStartConditionHtml(player, npc) == null)
		{
			return null;
		}
		
		// Retail only offers the refusal page when the level or the prerequisite quest is missing, so a player short only on amity is given no page at all.
		if ((player.getLevel() >= MIN_LEVEL) && isCompleted(player, Q10854_ToSeizeTheFortress.class.getSimpleName()))
		{
			return "";
		}
		
		return "royal_maestre_q10572_02.htm";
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
			case "royal_maestre_q10572_03.htm":
			case "royal_maestre_q10572_04.htm":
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
				htmltext = "royal_maestre_q10572_05.htm";
				break;
			}
			case "royal_maestre_q10572_08.htm":
			{
				if (!qs.isStarted() || !qs.isCond(2))
				{
					break;
				}
				
				// Retail rechecks the minimum level before it pays the reward.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				addExpAndSp(player, 36311508720L, 36311400);
				giveItems(player, IMMORTAL_SCROLL_CHAPTER_1, 1);
				giveItems(player, RUNE_STONE, 1);
				giveItems(player, HUNTERS_AMULET, 1);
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
				htmltext = "royal_maestre_q10572_01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "royal_maestre_q10572_06.htm" : "royal_maestre_q10572_07.htm";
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
		// Retail credits the whole command channel for Kelbim and only the party for the other three apostles.
		executeForEachPlayer(player, npc, isSummon, true, npc.getId() == KELBIM);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		int kills = qs.getInt(KILL_COUNT_VAR);
		if (kills >= APOSTLES_REQUIRED)
		{
			return;
		}
		
		kills++;
		qs.set(KILL_COUNT_VAR, kills);
		if (kills >= APOSTLES_REQUIRED)
		{
			qs.setCond(2, true);
		}
		else
		{
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		
		sendNpcLogList(player);
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>();
			holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_THE_EMBRYO_S_APOSTLE, qs.getInt(KILL_COUNT_VAR)));
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
	
	private static boolean isCompleted(Player player, String questName)
	{
		final QuestState qs = player.getQuestState(questName);
		return (qs != null) && qs.isCompleted();
	}
}
