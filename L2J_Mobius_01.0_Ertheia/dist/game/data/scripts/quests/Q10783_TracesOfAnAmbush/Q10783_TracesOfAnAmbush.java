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
package quests.Q10783_TracesOfAnAmbush;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * Traces of an Ambush (10783)
 * @author malyelfik, Mobius
 */
public class Q10783_TracesOfAnAmbush extends Quest
{
	// NPC
	private static final int NOVAIN = 33866;
	
	// Monsters
	private static final int EMBRYO_PREDATOR = 27539;
	private static final int[] MONSTERS =
	{
		20679, // Marsh Stalker
		20680, // Marsh Drake
		21017, // Fallen Orc
		21018, // Ancient Gargoyle
		21019, // Fallen Orc Archer
		21020, // Fallen Orc Shaman
		21021, // Sharp Talon Tiger
		21022, // Fallen Orc Captain
		21258, // Fallen Orc Shaman
		21259, // Fallen Orc Shaman
	};
	
	// Items
	private static final int MISSIVE_SCRAPS = 39722;
	private static final int ENCHANT_ARMOR_B = 948;
	
	// Messages
	private static final NpcStringId[] MESSAGES =
	{
		NpcStringId.I_WILL_GIVE_YOU_DEATH,
		NpcStringId.BACK_FOR_MORE_HUH,
		NpcStringId.YOU_LITTLE_PUNK_TAKE_THAT
	};
	
	// Misc
	private static final int MIN_LEVEL = 58;
	private static final int MAX_LEVEL = 61;
	private static final int SPAWN_RATE = 70;
	private static final int DROP_RATE = 80;
	
	public Q10783_TracesOfAnAmbush()
	{
		super(10783);
		addStartNpc(NOVAIN);
		addTalkId(NOVAIN);
		addKillId(MONSTERS);
		addKillId(EMBRYO_PREDATOR);
		
		addCondRace(Race.ERTHEIA, "33866-00.html");
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33866-01.htm");
		registerQuestItems(MISSIVE_SCRAPS);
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
			case "33866-03.htm":
			case "33866-04.htm":
			{
				break;
			}
			case "33866-05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				break;
			}
			case "33866-08.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				giveItems(player, ENCHANT_ARMOR_B, 5);
				giveStoryQuestReward(player, 34);
				addExpAndSp(player, 5482574, 1315);
				qs.exitQuest(false, true);
				break;
			}
			default:
			{
				htmltext = null;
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
				htmltext = "33866-02.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = (qs.isCond(1)) ? "33866-06.html" : "33866-07.html";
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
		if ((qs != null) && qs.isCond(1))
		{
			if (npc.getId() == EMBRYO_PREDATOR)
			{
				if (getRandom(100) < DROP_RATE)
				{
					giveItems(killer, MISSIVE_SCRAPS, 1);
					if (getQuestItemsCount(killer, MISSIVE_SCRAPS) >= 10)
					{
						qs.setCond(2, true);
					}
					else
					{
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
			}
			else if (getRandom(100) < SPAWN_RATE)
			{
				final Npc mob = addSpawn(EMBRYO_PREDATOR, npc, false, 120000);
				addAttackPlayerDesire(mob, killer);
				mob.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(MESSAGES));
			}
		}
	}
}
