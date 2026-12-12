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
package quests.Q00721_DefenseEliminateEmbryoCaptain2;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * |Defense| Eliminate Embryo Captain - 2 (721)
 * @author Altur
 */
public class Q00721_DefenseEliminateEmbryoCaptain2 extends Quest
{
	// NPC
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	
	// Monsters
	private static final int EMBRYO_SOUL_REAPER = 24032;
	private static final int EMBRYO_SLAUGHTERER = 24033;
	private static final int EMBRYO_SOUL_PATHFINDER = 24034;
	private static final int EMBRYO_SQUAD_LEADER = 24035;
	private static final int EMBRYO_DARK_JUDGE = 24036;
	
	// Reward
	private static final int HIGH_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47730;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	
	public Q00721_DefenseEliminateEmbryoCaptain2()
	{
		super(721);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
		addKillId(EMBRYO_SOUL_REAPER, EMBRYO_SLAUGHTERER, EMBRYO_SOUL_PATHFINDER, EMBRYO_SQUAD_LEADER, EMBRYO_DARK_JUDGE);
	}
	
	private int getRequiredCount(int npcId)
	{
		switch (npcId)
		{
			case EMBRYO_SOUL_REAPER:
			case EMBRYO_SLAUGHTERER:
			case EMBRYO_SOUL_PATHFINDER:
			{
				return 6;
			}
			case EMBRYO_SQUAD_LEADER:
			case EMBRYO_DARK_JUDGE:
			{
				return 3;
			}
			default:
			{
				return 0;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		// Retail ships no dialogue for this mission.
		// The Keucereus mission window accepts it on this invisible NPC once the daily is available again and the player is level 100 or above.
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted() && qs.isNowAvailable())
		{
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
		}
		
		return null;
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
		if ((qs == null) || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		final int npcId = npc.getId();
		final int requiredCount = getRequiredCount(npcId);
		final String variable = Integer.toString(npcId);
		final int killed = qs.getInt(variable);
		if (killed >= requiredCount)
		{
			return;
		}
		
		qs.set(variable, killed + 1);
		if ((qs.getInt(Integer.toString(EMBRYO_SOUL_REAPER)) >= getRequiredCount(EMBRYO_SOUL_REAPER)) && (qs.getInt(Integer.toString(EMBRYO_SLAUGHTERER)) >= getRequiredCount(EMBRYO_SLAUGHTERER)) && (qs.getInt(Integer.toString(EMBRYO_SOUL_PATHFINDER)) >= getRequiredCount(EMBRYO_SOUL_PATHFINDER)) && (qs.getInt(Integer.toString(EMBRYO_SQUAD_LEADER)) >= getRequiredCount(EMBRYO_SQUAD_LEADER)) && (qs.getInt(Integer.toString(EMBRYO_DARK_JUDGE)) >= getRequiredCount(EMBRYO_DARK_JUDGE)))
		{
			// Retail pays this mission out engine side, it has no turn in step.
			addExpAndSp(player, 7777499796L, 15555000);
			giveItems(player, HIGH_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX, 1);
			qs.exitQuest(QuestFinishType.DAILY, true);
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
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(5);
			npcLogList.add(new NpcLogListHolder(EMBRYO_SOUL_REAPER, false, qs.getInt(Integer.toString(EMBRYO_SOUL_REAPER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_SLAUGHTERER, false, qs.getInt(Integer.toString(EMBRYO_SLAUGHTERER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_SOUL_PATHFINDER, false, qs.getInt(Integer.toString(EMBRYO_SOUL_PATHFINDER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_SQUAD_LEADER, false, qs.getInt(Integer.toString(EMBRYO_SQUAD_LEADER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_DARK_JUDGE, false, qs.getInt(Integer.toString(EMBRYO_DARK_JUDGE))));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
