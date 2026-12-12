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
package quests.Q00985_AdventureGuildsSpecialRequestLv1;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Adventure Guilds Special Request Lv1 (985)
 * @author Dmitri, Mobius
 */
public class Q00985_AdventureGuildsSpecialRequestLv1 extends Quest
{
	// NPCs
	private static final int ADVENTURE_GUILDSMAN = 33946;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		19216, // Altar of Evil Spirit Offering Box
		23162, // Corpse Devourer
		23163, // Corpse Absorber
		23164, // Corpse Shredder
		23165, // Plagueworm
		23166, // Contaminated Rotten Root
		23167, // Decayed Spore
		23168, // Swamp Tracker
		23169, // Swamp Assassin
		23170, // Swamp Watcher
		23171, // Corpse Collector
		23172, // Delegate of Blood
		23173, // Blood Aide
		23174, // Arbitor of Darkness
		23175, // Altar of Evil Spirit Offering Box
		23176, // Mutated Cerberos
		23177, // Dartanion
		23178, // Insane Phion
		23179, // Dimensional Rifter
		23180, // Hellgate Fighting Dog
	};
	
	// Misc
	private static final int MIN_LEVEL = 85;
	private static final int MAX_LEVEL = 89;
	private static final boolean PARTY_QUEST = true;
	
	// Reward
	private static final int PC_CAFE_POINTS = 14559;
	
	public Q00985_AdventureGuildsSpecialRequestLv1()
	{
		super(985);
		addStartNpc(ADVENTURE_GUILDSMAN);
		addTalkId(ADVENTURE_GUILDSMAN);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33946-00.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "33946-02.htm":
			case "33946-03.htm":
			case "33946-04.htm":
			case "33946-08.html":
			{
				htmltext = event;
				break;
			}
			case "33946-05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33946-09.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				giveItems(player, PC_CAFE_POINTS, 1);
				addExpAndSp(player, 2108117571L, 2529741);
				qs.exitQuest(QuestFinishType.DAILY, true);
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
				htmltext = "33946-01.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "33946-06.html";
				}
				else
				{
					htmltext = "33946-07.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				if (qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
					htmltext = "33946-01.htm";
				}
				else
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.DAILY);
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = PARTY_QUEST ? getRandomPartyMemberState(killer, -1, 3, npc) : getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			final int killedGhosts = qs.getInt("AncientGhosts") + 1;
			qs.set("AncientGhosts", killedGhosts);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			
			if (killedGhosts >= 200)
			{
				qs.setCond(2, true);
			}
			
			sendNpcLogList(killer);
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>();
			holder.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTER.getId(), true, qs.getInt("AncientGhosts")));
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
