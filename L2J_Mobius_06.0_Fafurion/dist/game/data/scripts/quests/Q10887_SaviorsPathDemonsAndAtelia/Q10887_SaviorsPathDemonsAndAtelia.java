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
package quests.Q10887_SaviorsPathDemonsAndAtelia;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10886_SaviorsPathSearchTheRefinery.Q10886_SaviorsPathSearchTheRefinery;

/**
 * Savior's Path - Demons and Atelia (10887)
 * @author Altur
 */
public class Q10887_SaviorsPathDemonsAndAtelia extends Quest
{
	// NPCs
	private static final int DEVIANNE = 34427;
	private static final int ATELIA_REFINERY_MONSTER = 19725;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		24144, // Death Rogue
		24145, // Death Shooter
		24146, // Death Warrior
		24147, // Death Sorcerer
		24148, // Death Pondus
		24149, // Devil Nightmare
		24150, // Devil Warrior
		24151, // Devil Guardian
		24152, // Devil Sinist
		24153, // Devil Varos
		24154, // Demonic Wizard
		24155, // Demonic Warrior
		24156, // Demonic Archer
		24157, // Demonic Keras
		24158 // Demonic Weiss
	};
	
	// Misc
	private static final int MIN_LEVEL = 103;
	private static final int MONSTER_COUNT = 500;
	private static final String KILL_COUNT_VAR = "KillCount";
	
	public Q10887_SaviorsPathDemonsAndAtelia()
	{
		super(10887);
		addStartNpc(DEVIANNE);
		addTalkId(DEVIANNE);
		addKillId(MONSTERS);
		addCondMinLevel(MIN_LEVEL, "at_liona_onehand_q10887_02.htm");
		addCondCompletedQuest(Q10886_SaviorsPathSearchTheRefinery.class.getSimpleName(), "at_liona_onehand_q10887_02.htm");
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
			case "at_liona_onehand_q10887_03.htm":
			case "at_liona_onehand_q10887_04.htm":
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
				htmltext = "at_liona_onehand_q10887_05.htm";
				break;
			}
			case "at_liona_onehand_q10887_08.htm":
			{
				if (!qs.isCond(2) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, 108766499040L, 108766440);
				giveAdena(player, 12309205, true);
				qs.exitQuest(false, true);
				htmltext = event;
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
				htmltext = "at_liona_onehand_q10887_01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "at_liona_onehand_q10887_06.htm" : "at_liona_onehand_q10887_07.htm";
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
		
		final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
		qs.set(KILL_COUNT_VAR, killCount);
		if (killCount >= MONSTER_COUNT)
		{
			qs.setCond(2, true);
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
			npcLogList.add(new NpcLogListHolder(ATELIA_REFINERY_MONSTER, false, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
