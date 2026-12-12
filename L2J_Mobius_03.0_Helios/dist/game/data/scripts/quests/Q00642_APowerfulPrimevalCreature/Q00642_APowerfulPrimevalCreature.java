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
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * A Powerful Primeval Creature (642)
 * @author Adry_85, Mobius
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
	
	// Mobs
	private static final int ANCIENT_EGG = 18344;
	
	private static final Map<Integer, Double> MOBS_TISSUE = new HashMap<>();
	static
	{
		MOBS_TISSUE.put(22196, 0.309); // Velociraptor
		MOBS_TISSUE.put(22197, 0.309); // Velociraptor
		MOBS_TISSUE.put(22198, 0.309); // Velociraptor
		MOBS_TISSUE.put(22199, 0.309); // Pterosaur
		MOBS_TISSUE.put(22215, 0.988); // Tyrannosaurus
		MOBS_TISSUE.put(22216, 0.988); // Tyrannosaurus
		MOBS_TISSUE.put(22217, 0.988); // Tyrannosaurus
		MOBS_TISSUE.put(22218, 0.309); // Velociraptor
		MOBS_TISSUE.put(22223, 0.309); // Velociraptor
	}
	
	public Q00642_APowerfulPrimevalCreature()
	{
		super(642);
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
		
		String htmltext = event;
		switch (event)
		{
			case "32105-05.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "32105-06.htm":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				qs.exitQuest(QuestFinishType.REPEATABLE);
				break;
			}
			case "32105-09.html":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				if (hasQuestItems(player, DINOSAUR_TISSUE))
				{
					giveAdena(player, 5000 * getQuestItemsCount(player, DINOSAUR_TISSUE), true);
					takeItems(player, DINOSAUR_TISSUE, -1);
				}
				else
				{
					htmltext = "32105-14.html";
				}
				break;
			}
			case "exit":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				if (hasQuestItems(player, DINOSAUR_TISSUE))
				{
					giveAdena(player, 5000 * getQuestItemsCount(player, DINOSAUR_TISSUE), true);
					qs.exitQuest(true, true);
					htmltext = "32105-12.html";
				}
				else
				{
					qs.exitQuest(true, true);
					htmltext = "32105-13.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getRandomPartyMemberState(killer, -1, 3, npc);
		if (qs == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		final Double tissueChance = MOBS_TISSUE.get(npcId);
		if (tissueChance != null)
		{
			giveItemRandomly(qs.getPlayer(), npc, DINOSAUR_TISSUE, 1, 0, tissueChance, true);
		}
		else
		{
			giveItemRandomly(qs.getPlayer(), npc, DINOSAUR_EGG, 1, 0, 1, true);
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = player.getLevel() < MIN_LEVEL ? "32105-01.htm" : "32105-02.htm";
		}
		else if (qs.isStarted())
		{
			htmltext = hasAtLeastOneQuestItem(player, DINOSAUR_TISSUE, DINOSAUR_EGG) ? "32105-08.html" : "32105-07.html";
		}
		
		return htmltext;
	}
}
