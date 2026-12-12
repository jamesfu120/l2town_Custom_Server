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
package quests.Q10888_SaviorsPathDefeatTheEmbryo;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.util.ArrayUtil;

import quests.Q10887_SaviorsPathDemonsAndAtelia.Q10887_SaviorsPathDemonsAndAtelia;
import quests.Q10889_SaviorsPathFallenEmperorsThrone.Q10889_SaviorsPathFallenEmperorsThrone;

/**
 * Savior's Path - Defeat the Embryo (10888)
 * @author Altur
 */
public class Q10888_SaviorsPathDefeatTheEmbryo extends Quest
{
	// NPC
	private static final int DEVIANNE = 34427;
	
	// Monsters
	private static final int[] FOCUS_AREA_MONSTERS =
	{
		24144, // Death Rogue
		24145, // Death Shooter
		24146, // Death Warrior
		24147, // Death Sorcerer
		24148 // Death Pondus
	};
	private static final int[] MELEE_AREA_MONSTERS =
	{
		24149, // Devil Nightmare
		24150, // Devil Warrior
		24151, // Devil Guardian
		24152, // Devil Sinist
		24153 // Devil Varos
	};
	private static final int[] MAGIC_AREA_MONSTERS =
	{
		24154, // Demonic Wizard
		24155, // Demonic Warrior
		24156, // Demonic Archer
		24157, // Demonic Keras
		24158 // Demonic Weiss
	};
	
	// Item
	private static final int ATELIA_IN_EXTRACTION = 48547;
	
	// Misc
	private static final int MIN_LEVEL = 103;
	private static final int ATELIA_COUNT = 200;
	private static final double FOCUS_AREA_CHANCE = 0.8;
	private static final double MELEE_AREA_CHANCE = 0.5;
	private static final double MAGIC_AREA_CHANCE = 0.4;
	
	public Q10888_SaviorsPathDefeatTheEmbryo()
	{
		super(10888);
		addStartNpc(DEVIANNE);
		addTalkId(DEVIANNE);
		addKillId(FOCUS_AREA_MONSTERS);
		addKillId(MELEE_AREA_MONSTERS);
		addKillId(MAGIC_AREA_MONSTERS);
		registerQuestItems(ATELIA_IN_EXTRACTION);
		addCondMinLevel(MIN_LEVEL, "at_liona_onehand_q10888_02.htm");
		addCondCompletedQuest(Q10887_SaviorsPathDemonsAndAtelia.class.getSimpleName(), "at_liona_onehand_q10888_02.htm");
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
			case "at_liona_onehand_q10888_03.htm":
			case "at_liona_onehand_q10888_04.htm":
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
				htmltext = "at_liona_onehand_q10888_05.htm";
				break;
			}
			case "reward":
			{
				if (!qs.isCond(2) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, 108766499040L, 108766440);
				giveAdena(player, 12309205, true);
				qs.exitQuest(false, true);
				playMovie(player, Movie.EP5_ASTATINE_QST_END);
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
				htmltext = "at_liona_onehand_q10888_01.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "at_liona_onehand_q10888_06.htm";
				}
				else if (hasCompletedFallenEmperorsThrone(player))
				{
					htmltext = "at_liona_onehand_q10888_08.htm";
				}
				else
				{
					htmltext = "at_liona_onehand_q10888_07.htm";
				}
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
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return;
		}
		
		final int npcId = npc.getId();
		double chance = MAGIC_AREA_CHANCE;
		if (ArrayUtil.contains(FOCUS_AREA_MONSTERS, npcId))
		{
			chance = FOCUS_AREA_CHANCE;
		}
		else if (ArrayUtil.contains(MELEE_AREA_MONSTERS, npcId))
		{
			chance = MELEE_AREA_CHANCE;
		}
		
		if (giveItemRandomly(killer, npc, ATELIA_IN_EXTRACTION, 1, ATELIA_COUNT, chance, true))
		{
			qs.setCond(2, true);
		}
	}
	
	private boolean hasCompletedFallenEmperorsThrone(Player player)
	{
		final String name = Q10889_SaviorsPathFallenEmperorsThrone.class.getSimpleName();
		return player.hasQuestState(name) && player.getQuestState(name).isCompleted();
	}
}
