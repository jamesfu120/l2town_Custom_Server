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
package quests.Q10861_MonsterArenaTheBirthOfAWarrior;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Monster Arena - The Birth of a Warrior (10861)<br>
 * This branch's own retail source ({@code Tales Untold/questdata.txt}) is byte-identical to the sibling chronicles' block: every talk_selected_event and the quest_accepted_event condition are kept live, but each one swaps its real page (still present in the block, commented out) for "monster_battle_officer001_stop.htm", whose own retail text reads "Lau: This is currently unavailable. I'll come back to you soon with good news." Level (60+) comes from the block itself, and reward item 90023 (still unreachable, see below) is confirmed against this branch's own item stats; unlike SecretOfEmpire/Antharas/Zaken/2.9.5 Saviors (whose own client dumps carry 2 full journal steps with goals and rewards for 10861), but like TheKamael, this branch's own client dump ships zero journal rows for 10861, consistent with the quest still being fully redirected to the stop page here too. The my_dying_event progress marker on the four Monster/Elite Monster Arena mobs below is separate, live, uncommented retail code, so it is ported as-is even though nothing in the block currently routes a player past the redirect to ever reach cond 1 and exercise it. Siblings 10862-10865 carry the identical redirect but no equivalent my_dying_event for their own goal counters in the available material, so they stay unported.
 * @author Altur
 */
public class Q10861_MonsterArenaTheBirthOfAWarrior extends Quest
{
	// NPC
	private static final int LAU = 34277;
	
	// Monsters
	private static final int MA_MONSTER_25 = 23834;
	private static final int MA_MONSTER_2E = 23839;
	private static final int HMA_MONSTER_25 = 23892;
	private static final int HMA_MONSTER_2E = 23897;
	
	public Q10861_MonsterArenaTheBirthOfAWarrior()
	{
		super(10861);
		addStartNpc(LAU);
		addTalkId(LAU);
		addKillId(MA_MONSTER_25, MA_MONSTER_2E, HMA_MONSTER_25, HMA_MONSTER_2E);
		setQuestNameNpcStringId(NpcStringId.LEVEL_60_OR_HIGHER_MONSTER_ARENA_THE_BIRTH_OF_A_WARRIOR);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated() || qs.isStarted())
		{
			// Retail shows one of four pages here, chosen by level and by quest state.
			// The live block redirects all four choices to the page returned below.
			htmltext = "monster_battle_officer001_stop.htm";
		}
		else if (qs.isCompleted())
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			qs.setCond(2, true);
		}
	}
}
