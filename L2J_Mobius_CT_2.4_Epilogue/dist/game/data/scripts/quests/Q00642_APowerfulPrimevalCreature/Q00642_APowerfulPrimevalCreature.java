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
package quests.Q00642_APowerfulPrimevalCreature;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * A Powerful Primeval Creature (642)
 * @author Mobius
 */
public class Q00642_APowerfulPrimevalCreature extends Quest
{
	// NPC
	private static final int DINN = 32105;
	
	// Items
	private static final int DINOSAUR_TISSUE = 8774;
	private static final int DINOSAUR_EGG = 8775;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int ADENA_PER_TISSUE = 5000;
	
	// Mobs
	private static final int ANCIENT_EGG = 18344;
	
	private static final Map<Integer, Double> MOBS_TISSUE = new HashMap<>();
	static
	{
		MOBS_TISSUE.put(22196, 0.72); // Velociraptor
		MOBS_TISSUE.put(22197, 0.314); // Velociraptor
		MOBS_TISSUE.put(22198, 0.72); // Velociraptor
		MOBS_TISSUE.put(22199, 0.23); // Pterosaur
		MOBS_TISSUE.put(22200, 0.326); // Ornithomimus
		MOBS_TISSUE.put(22201, 0.326); // Ornithomimus
		MOBS_TISSUE.put(22202, 0.326); // Ornithomimus
		MOBS_TISSUE.put(22203, 0.321); // Deinonychus
		MOBS_TISSUE.put(22204, 0.313); // Deinonychus
		MOBS_TISSUE.put(22205, 0.321); // Deinonychus
		MOBS_TISSUE.put(22218, 0.296); // Velociraptor
		MOBS_TISSUE.put(22219, 0.297); // Ornithomimus
		MOBS_TISSUE.put(22220, 0.264); // Deinonychus
		MOBS_TISSUE.put(22223, 0.308); // Velociraptor
		MOBS_TISSUE.put(22224, 0.305); // Ornithomimus
		MOBS_TISSUE.put(22225, 0.289); // Deinonychus
	}
	
	public Q00642_APowerfulPrimevalCreature()
	{
		super(642, "A Powerful Primeval Creature");
		addStartNpc(DINN);
		addTalkId(DINN);
		addKillId(ANCIENT_EGG);
		addKillId(MOBS_TISSUE.keySet());
		registerQuestItems(DINOSAUR_TISSUE, DINOSAUR_EGG);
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
			case "32105-03.htm":
			case "32105-04.htm":
			{
				return qs.isCreated() && (player.getLevel() >= MIN_LEVEL) ? event : null;
			}
			case "32105-05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32105-06.htm":
			{
				return qs.isCreated() ? event : null;
			}
			case "32105-09.html":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				final long tissue = getQuestItemsCount(player, DINOSAUR_TISSUE);
				if (tissue == 0)
				{
					return "32105-14.html";
				}
				
				giveAdena(player, ADENA_PER_TISSUE * tissue, true);
				takeItems(player, DINOSAUR_TISSUE, -1);
				return event;
			}
			case "32105-10.html":
			case "32105-11.html":
			{
				return qs.isStarted() ? event : null;
			}
			case "exit":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				// An egg on its own still counts as coming back with something, but only tissue pays.
				final String htmltext = hasAtLeastOneQuestItem(player, DINOSAUR_TISSUE, DINOSAUR_EGG) ? "32105-12.html" : "32105-13.html";
				final long tissue = getQuestItemsCount(player, DINOSAUR_TISSUE);
				if (tissue > 0)
				{
					giveAdena(player, ADENA_PER_TISSUE * tissue, true);
				}
				
				qs.exitQuest(true, true);
				return htmltext;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return player.getLevel() < MIN_LEVEL ? "32105-01.htm" : "32105-02.htm";
		}
		
		if (qs.isStarted())
		{
			return hasAtLeastOneQuestItem(player, DINOSAUR_TISSUE, DINOSAUR_EGG) ? "32105-08.html" : "32105-07.html";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final Double chance = MOBS_TISSUE.get(npc.getId());
		if (chance == null)
		{
			giveItemRandomly(qs.getPlayer(), npc, DINOSAUR_EGG, 1, 0, 1, true);
			return;
		}
		
		giveItemRandomly(qs.getPlayer(), npc, DINOSAUR_TISSUE, 1, 0, chance, true);
	}
}
