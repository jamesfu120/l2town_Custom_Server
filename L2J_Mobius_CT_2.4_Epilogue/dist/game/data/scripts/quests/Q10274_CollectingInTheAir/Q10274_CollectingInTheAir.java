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
package quests.Q10274_CollectingInTheAir;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

import quests.Q10273_GoodDayToFly.Q10273_GoodDayToFly;

/**
 * Collecting in the Air (10274)
 * @author Mobius
 */
public class Q10274_CollectingInTheAir extends Quest
{
	// NPC
	private static final int LEKON = 32557;
	
	// Items
	private static final int SCROLL = 13844;
	private static final int RED = 13858;
	private static final int BLUE = 13859;
	private static final int GREEN = 13860;
	private static final int SEED_OF_DESTRUCTION = 13728;
	
	// Monsters
	// Each star stone yields the extraction stone of its own colour.
	private static final Map<Integer, Integer> STAR_STONES = new HashMap<>();
	static
	{
		STAR_STONES.put(18684, RED); // Red Star Stone
		STAR_STONES.put(18685, RED); // Red Star Stone
		STAR_STONES.put(18686, RED); // Red Star Stone
		STAR_STONES.put(18687, BLUE); // Blue Star Stone
		STAR_STONES.put(18688, BLUE); // Blue Star Stone
		STAR_STONES.put(18689, BLUE); // Blue Star Stone
		STAR_STONES.put(18690, GREEN); // Green Star Stone
		STAR_STONES.put(18691, GREEN); // Green Star Stone
		STAR_STONES.put(18692, GREEN); // Green Star Stone
	}
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int STONE_COUNT = 8;
	private static final int COLLECT_SKILL = 2630;
	
	public Q10274_CollectingInTheAir()
	{
		super(10274, "Collecting in the Air");
		addStartNpc(LEKON);
		addTalkId(LEKON);
		addSkillSeeId(STAR_STONES.keySet());
		registerQuestItems(SCROLL, RED, BLUE, GREEN);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated() || !canStart(player))
		{
			return null;
		}
		
		if (event.equals("32557-02.htm"))
		{
			return event;
		}
		
		if (!event.equals("32557-03.html"))
		{
			return null;
		}
		
		qs.startQuest();
		giveItems(player, SCROLL, STONE_COUNT);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted())
		{
			return "32557-0a.html";
		}
		
		if (qs.isCreated())
		{
			return canStart(player) ? "32557-01.htm" : "32557-00.html";
		}
		
		final long stones = getQuestItemsCount(player, RED, BLUE, GREEN);
		if (stones < STONE_COUNT)
		{
			// Lekon scolds an empty handed collector differently from a slow one.
			return stones == 0 ? "32557-04.html" : "32557-06.html";
		}
		
		giveItems(player, SEED_OF_DESTRUCTION, 1);
		addExpAndSp(player, 25160, 2525);
		qs.exitQuest(false, true);
		return "32557-05.html";
	}
	
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, List<WorldObject> targets, boolean isSummon)
	{
		final QuestState qs = getQuestState(caster, false);
		if ((qs == null) || !qs.isCond(1) || (skill.getId() != COLLECT_SKILL))
		{
			return;
		}
		
		giveItems(caster, STAR_STONES.get(npc.getId()), 1);
		playSound(caster, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		npc.doDie(caster);
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q10273_GoodDayToFly.class.getSimpleName());
		return (player.getLevel() >= MIN_LEVEL) && (previous != null) && previous.isCompleted();
	}
}
