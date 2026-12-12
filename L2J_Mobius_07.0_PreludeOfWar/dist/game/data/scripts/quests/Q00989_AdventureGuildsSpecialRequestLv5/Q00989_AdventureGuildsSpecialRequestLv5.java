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
package quests.Q00989_AdventureGuildsSpecialRequestLv5;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
 * Adventure Guild's Special Request - Lv. 5 (989)
 * @author Altur
 */
public class Q00989_AdventureGuildsSpecialRequestLv5 extends Quest
{
	// NPC
	private static final int ADVENTURE_GUILDSMAN = 33946;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		23566, // Nymph Rose
		23567, // Nymph Rose
		23568, // Nymph Lily
		23569, // Nymph Lily
		23570, // Nymph Tulip
		23571, // Nymph Tulip
		23572, // Nymph Cosmos
		23573, // Nymph Cosmos
		23582, // Nymph Rose
		23583, // Nymph Lily
		23584, // Nymph Tulip
		23585, // Nymph Cosmos
		23574, // Nymph Rose
		23575, // Nymph Lily
		23576, // Nymph Tulip
		23577, // Nymph Cosmos
		23786, // Nymph Rose
		23787, // Nymph Lily
		23788, // Nymph Tulip
		23789, // Nymph Cosmos
		23578, // Nymph Guardian
		23581, // Apherus
		23790, // Kimerian's Shadows
		23749, // Root of the Lesser Giant
		23754, // Essence of the Lesser Giant
		23735, // Captive Familiar Spirit
		23736, // Captive Hell Demon
		23737, // Captive Succubus
		23738, // Captive Phantom
		23733, // Lesser Giant Warrior
		23734, // Lesser Giant Wizard
		23752, // Lesser Giant Archer
		23753, // Lesser Giant Support Troop
		23746, // Recovering Lesser Giant Warrior
		23747, // Recovering Lesser Giant Wizard
		23791, // Bathus
		23792, // Carcass
		23793, // Kshana
		23794, // Lucas
		23742, // Naia Bathus
		23743, // Naia Carcass
		23744, // Naia Kshana
		23745, // Naia Lucas
		23739, // Marka
		23740, // Schlien
		23741, // Berimah
	};
	
	// Items
	private static final int PA_POINTS = 14559;
	private static final int FREYAS_FROZEN_SCROLL = 40227;
	private static final int FREYAS_FROZEN_SCROLL_EVENT = 40231;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	private static final int REQUIRED_KILL_COUNT = 200;
	private static final int KILLING_NPCSTRING_ID = 98905;
	private static final int MAX_ACTIVE_QUESTS = 40;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 29628570651L;
	private static final int SP_REWARD = 71108570;
	private static final long BONUS_EXP_REWARD = 38517141846L;
	private static final int BONUS_SP_REWARD = 92441141;
	
	public Q00989_AdventureGuildsSpecialRequestLv5()
	{
		super(989);
		addStartNpc(ADVENTURE_GUILDSMAN);
		addTalkId(ADVENTURE_GUILDSMAN);
		addKillId(MONSTERS);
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
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "adventurer_agent_qdaily_03.htm";
				break;
			}
			case "adventurer_agent_qdaily_06d.htm":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "reward_default":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				// Level down or class change, the reward is refused.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				giveItems(player, PA_POINTS, 1);
				qs.exitQuest(QuestFinishType.DAILY, true);
				htmltext = "adventurer_agent_qdaily_05.htm";
				break;
			}
			case "reward_scroll":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				// Level down or class change, the reward is refused.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				if (hasQuestItems(player, FREYAS_FROZEN_SCROLL))
				{
					takeItems(player, FREYAS_FROZEN_SCROLL, 1);
				}
				else if (hasQuestItems(player, FREYAS_FROZEN_SCROLL_EVENT))
				{
					takeItems(player, FREYAS_FROZEN_SCROLL_EVENT, 1);
				}
				else
				{
					htmltext = "adventurer_agent_qdaily_07d.htm";
					break;
				}
				
				addExpAndSp(player, BONUS_EXP_REWARD, BONUS_SP_REWARD);
				giveItems(player, PA_POINTS, 1);
				qs.exitQuest(QuestFinishType.DAILY, true);
				htmltext = "adventurer_agent_qdaily_05.htm";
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
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = "adventurer_agent_q_flag_daily.htm";
					break;
				}
				
				qs.setState(State.CREATED);
				// fallthrou
			}
			case State.CREATED:
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "adventurer_agent_qdaily_02.htm";
				}
				else if (player.getAllActiveQuests().size() >= MAX_ACTIVE_QUESTS)
				{
					htmltext = "adventurer_agent_fullquest.htm";
				}
				else
				{
					htmltext = "adventurer_agent_qdaily_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(2) ? "adventurer_agent_qdaily_06d.htm" : "adventurer_agent_qdaily_04.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		List<Player> members = new ArrayList<>();
		if (killer.getParty() != null)
		{
			members = killer.getParty().getMembers();
		}
		else
		{
			members.add(killer);
		}
		
		for (Player member : members)
		{
			final QuestState qs = getQuestState(member, false);
			if ((qs == null) || !qs.isCond(1) || !member.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
			{
				continue;
			}
			
			final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
			if (killCount > REQUIRED_KILL_COUNT)
			{
				continue;
			}
			
			qs.set(KILL_COUNT_VAR, killCount);
			if (killCount >= REQUIRED_KILL_COUNT)
			{
				qs.setCond(2, true);
			}
			else
			{
				playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				sendNpcLogList(member);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>();
			holder.add(new NpcLogListHolder(KILLING_NPCSTRING_ID, true, qs.getInt(KILL_COUNT_VAR)));
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
