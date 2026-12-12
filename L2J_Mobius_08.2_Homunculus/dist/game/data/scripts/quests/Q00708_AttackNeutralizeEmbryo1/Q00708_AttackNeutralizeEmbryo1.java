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
package quests.Q00708_AttackNeutralizeEmbryo1;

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
 * |Attack| Neutralize Embryo - 1 (708)
 * @author Altur
 */
public class Q00708_AttackNeutralizeEmbryo1 extends Quest
{
	// NPC
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	
	// Monsters
	private static final int EMBRYO_DARK_WIZARD = 24028;
	private static final int EMBRYO_FLAME_MASTER = 24029;
	private static final int EMBRYO_SOUL_REAPER = 24032;
	private static final int EMBRYO_SLAUGHTERER = 24033;
	private static final int EMBRYO_SOUL_PATHFINDER = 24034;
	
	// Reward
	private static final int HIGH_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47730;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	private static final int KILL_COUNT = 5;
	
	public Q00708_AttackNeutralizeEmbryo1()
	{
		super(708);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
		addKillId(EMBRYO_DARK_WIZARD, EMBRYO_FLAME_MASTER, EMBRYO_SOUL_REAPER, EMBRYO_SLAUGHTERER, EMBRYO_SOUL_PATHFINDER);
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
		
		final String variable = Integer.toString(npc.getId());
		final int killed = qs.getInt(variable);
		if (killed >= KILL_COUNT)
		{
			return;
		}
		
		qs.set(variable, killed + 1);
		if ((qs.getInt(Integer.toString(EMBRYO_DARK_WIZARD)) >= KILL_COUNT) && (qs.getInt(Integer.toString(EMBRYO_FLAME_MASTER)) >= KILL_COUNT) && (qs.getInt(Integer.toString(EMBRYO_SOUL_REAPER)) >= KILL_COUNT) && (qs.getInt(Integer.toString(EMBRYO_SLAUGHTERER)) >= KILL_COUNT) && (qs.getInt(Integer.toString(EMBRYO_SOUL_PATHFINDER)) >= KILL_COUNT))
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
			npcLogList.add(new NpcLogListHolder(EMBRYO_DARK_WIZARD, false, qs.getInt(Integer.toString(EMBRYO_DARK_WIZARD))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_FLAME_MASTER, false, qs.getInt(Integer.toString(EMBRYO_FLAME_MASTER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_SOUL_REAPER, false, qs.getInt(Integer.toString(EMBRYO_SOUL_REAPER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_SLAUGHTERER, false, qs.getInt(Integer.toString(EMBRYO_SLAUGHTERER))));
			npcLogList.add(new NpcLogListHolder(EMBRYO_SOUL_PATHFINDER, false, qs.getInt(Integer.toString(EMBRYO_SOUL_PATHFINDER))));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
