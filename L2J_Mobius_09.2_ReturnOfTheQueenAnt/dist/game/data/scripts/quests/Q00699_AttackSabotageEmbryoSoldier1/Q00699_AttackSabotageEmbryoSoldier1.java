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
package quests.Q00699_AttackSabotageEmbryoSoldier1;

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
 * |Attack| Sabotage Embryo Soldier - 1 (699)
 * @author Altur
 */
public class Q00699_AttackSabotageEmbryoSoldier1 extends Quest
{
	// NPC
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	
	// Monsters
	private static final int EMBRYO_RAIDER = 24024;
	private static final int EMBRYO_PASSIONATE_SOLDIER = 24025;
	private static final int EMBRYO_DARK_WIZARD = 24028;
	private static final int EMBRYO_FLAME_MASTER = 24029;
	
	// Reward
	private static final int HIGH_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47730;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	
	public Q00699_AttackSabotageEmbryoSoldier1()
	{
		super(699);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
		addKillId(EMBRYO_RAIDER, EMBRYO_PASSIONATE_SOLDIER, EMBRYO_DARK_WIZARD, EMBRYO_FLAME_MASTER);
	}
	
	private int getRequiredCount(int npcId)
	{
		switch (npcId)
		{
			case EMBRYO_RAIDER:
			case EMBRYO_PASSIONATE_SOLDIER:
			{
				return 7;
			}
			case EMBRYO_DARK_WIZARD:
			case EMBRYO_FLAME_MASTER:
			{
				return 6;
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
		if ((qs.getInt(Integer.toString(EMBRYO_RAIDER)) >= getRequiredCount(EMBRYO_RAIDER)) && (qs.getInt(Integer.toString(EMBRYO_PASSIONATE_SOLDIER)) >= getRequiredCount(EMBRYO_PASSIONATE_SOLDIER)) && (qs.getInt(Integer.toString(EMBRYO_DARK_WIZARD)) >= getRequiredCount(EMBRYO_DARK_WIZARD)) && (qs.getInt(Integer.toString(EMBRYO_FLAME_MASTER)) >= getRequiredCount(EMBRYO_FLAME_MASTER)))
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
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(4);
			npcLogList.add(new NpcLogListHolder(EMBRYO_RAIDER, false, qs.getInt(Integer.toString(EMBRYO_RAIDER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_PASSIONATE_SOLDIER, false, qs.getInt(Integer.toString(EMBRYO_PASSIONATE_SOLDIER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_DARK_WIZARD, false, qs.getInt(Integer.toString(EMBRYO_DARK_WIZARD))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_FLAME_MASTER, false, qs.getInt(Integer.toString(EMBRYO_FLAME_MASTER))));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
