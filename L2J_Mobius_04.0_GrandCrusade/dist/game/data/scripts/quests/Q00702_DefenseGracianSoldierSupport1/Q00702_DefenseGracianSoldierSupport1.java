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
package quests.Q00702_DefenseGracianSoldierSupport1;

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
 * |Defense| Gracian Soldier Support - 1 (702)
 * @author Altur
 */
public class Q00702_DefenseGracianSoldierSupport1 extends Quest
{
	// NPC
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	
	// Monsters
	private static final int EMBRYO_RAIDER = 24024;
	private static final int EMBRYO_PASSIONATE_SOLDIER = 24025;
	private static final int EMBRYO_GUARDIAN_CAPTAIN = 24026;
	private static final int EMBRYO_ELITE_CAPTAIN = 24027;
	private static final int EMBRYO_DARK_WIZARD = 24028;
	private static final int EMBRYO_FLAME_MASTER = 24029;
	private static final int EMBRYO_HIGH_PRIEST = 24030;
	private static final int EMBRYO_ARCHON = 24031;
	
	// Items
	private static final int CERTIFICATION_OF_WAR = 47722;
	
	// Reward
	private static final int HIGH_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47730;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	private static final int REQUIRED_COUNT = 25;
	
	public Q00702_DefenseGracianSoldierSupport1()
	{
		super(702);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
		addKillId(EMBRYO_RAIDER, EMBRYO_PASSIONATE_SOLDIER, EMBRYO_GUARDIAN_CAPTAIN, EMBRYO_ELITE_CAPTAIN, EMBRYO_DARK_WIZARD, EMBRYO_FLAME_MASTER, EMBRYO_HIGH_PRIEST, EMBRYO_ARCHON);
		registerQuestItems(CERTIFICATION_OF_WAR);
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
		
		// Retail credits any of the 8 Embryo types towards the same shared certification count, capped at 25.
		final long certifications = getQuestItemsCount(player, CERTIFICATION_OF_WAR);
		if (certifications < REQUIRED_COUNT)
		{
			giveItems(player, CERTIFICATION_OF_WAR, 1);
		}
		
		if ((certifications + 1) >= REQUIRED_COUNT)
		{
			// Retail pays this mission out engine side, it has no turn in step.
			takeItems(player, CERTIFICATION_OF_WAR, -1);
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
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(CERTIFICATION_OF_WAR, true, (int) getQuestItemsCount(player, CERTIFICATION_OF_WAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
