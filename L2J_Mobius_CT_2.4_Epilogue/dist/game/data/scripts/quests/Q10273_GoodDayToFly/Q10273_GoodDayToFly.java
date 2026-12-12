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
package quests.Q10273_GoodDayToFly;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Good Day to Fly (10273)
 * @author Mobius
 */
public class Q10273_GoodDayToFly extends Quest
{
	// NPC
	private static final int LEKON = 32557;
	
	// Monsters
	private static final int[] MOBS =
	{
		22614, // Vulture Rider
		22615 // Vulture Rider
	};
	
	// Items
	private static final int MARK = 13856;
	private static final int FALCON_OCARINA = 13553;
	private static final int OWL_OCARINA = 13554;
	private static final int SEED_OF_LIFE = 13857;
	
	// Skills
	private static final SkillHolder AURA_BIRD_FALCON = new SkillHolder(5982, 1);
	private static final SkillHolder AURA_BIRD_OWL = new SkillHolder(5983, 1);
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int MARK_COUNT = 5;
	private static final int FALCON = 1;
	private static final int OWL = 2;
	
	public Q10273_GoodDayToFly()
	{
		super(10273, "Good Day to Fly");
		addStartNpc(LEKON);
		addTalkId(LEKON);
		addKillId(MOBS);
		registerQuestItems(MARK);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "32557-02.htm":
			case "32557-03.htm":
			case "32557-04.htm":
			case "32557-05.htm":
			{
				return qs.isCreated() && (player.getLevel() >= MIN_LEVEL) ? event : null;
			}
			case "32557-06.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32557-08.html":
			case "32557-12.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "32557-09.html":
			{
				return transform(qs, player, FALCON, event);
			}
			case "32557-10.html":
			{
				return transform(qs, player, OWL, event);
			}
			case "32557-13.html":
			{
				// The bird form runs out long before five riders do.
				final int bird = qs.getInt("transform");
				if (!qs.isCond(1) || (bird == 0))
				{
					return null;
				}
				
				if (player.hasSummon())
				{
					return "32557-15.html";
				}
				
				castBird(player, bird);
				return event;
			}
		}
		
		return null;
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
			return player.getLevel() < MIN_LEVEL ? "32557-00.html" : "32557-01.htm";
		}
		
		final int bird = qs.getInt("transform");
		if (getQuestItemsCount(player, MARK) < MARK_COUNT)
		{
			return bird == 0 ? "32557-07.html" : "32557-11.html";
		}
		
		if (bird == FALCON)
		{
			giveItems(player, FALCON_OCARINA, 1);
		}
		else if (bird == OWL)
		{
			giveItems(player, OWL_OCARINA, 1);
		}
		
		giveItems(player, SEED_OF_LIFE, 1);
		addExpAndSp(player, 25160, 2525);
		qs.exitQuest(false, true);
		return "32557-14.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Only a rider on the wing can take a rider, so the bird form is the real gate.
		final QuestState qs = getRandomPartyMemberState(killer, 1, 2, npc);
		if ((qs == null) || (qs.getInt("transform") == 0))
		{
			return;
		}
		
		final Player winner = qs.getPlayer();
		final long marks = getQuestItemsCount(winner, MARK);
		if (marks >= MARK_COUNT)
		{
			return;
		}
		
		giveItems(winner, MARK, 1);
		if (marks == (MARK_COUNT - 1))
		{
			qs.setCond(2, true);
			return;
		}
		
		playSound(winner, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private String transform(QuestState qs, Player player, int bird, String page)
	{
		if (!qs.isCond(1))
		{
			return null;
		}
		
		// Lekon will not send anyone flying while a pet is left standing on the ground.
		if (player.hasSummon())
		{
			return "32557-15.html";
		}
		
		qs.set("transform", String.valueOf(bird));
		castBird(player, bird);
		return page;
	}
	
	private static void castBird(Player player, int bird)
	{
		(bird == FALCON ? AURA_BIRD_FALCON : AURA_BIRD_OWL).getSkill().applyEffects(player, player);
	}
}
