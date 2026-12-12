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
package quests.Q00988_AdventureGuildsSpecialRequestLv4;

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
 * Adventure Guild's Special Request - Lv. 4 (988)
 * @author Altur
 */
public class Q00988_AdventureGuildsSpecialRequestLv4 extends Quest
{
	// NPC
	private static final int ADVENTURE_GUILDSMAN = 33946;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		22140, // Resurrected Worker
		22144, // Resurrected Temple Knight
		22153, // Temple Guard Captain
		23281, // Temple Guard Captain
		22152, // Temple Guard
		23280, // Temple Guard
		22139, // Old Aristocrat's Soldier
		22141, // Forgotten Victim
		22145, // Ritual Sacrifice
		22154, // Ritual Sacrifice
		22161, // Ritual Sacrifice
		22169, // Ritual Sacrifice
		22172, // Ritual Sacrifice
		22190, // Ritual Sacrifice
		22195, // Ritual Sacrifice
		23284, // Ritual Sacrifice
		22147, // Ritual Offering
		22149, // Ritual Offering
		23277, // Ritual Offering
		23282, // Ritual Offering
		22155, // Triol's High Priest
		22159, // Triol's High Priest
		22163, // Triol's High Priest
		22167, // Triol's High Priest
		22171, // Triol's High Priest
		19409, // Triol's High Priest
		19410, // Triol's High Priest
		22146, // Triol's Priest
		22151, // Triol's Priest
		22156, // Triol's Priest
		22157, // Triol's Priest
		22160, // Triol's Priest
		22165, // Triol's Priest
		22168, // Triol's Priest
		22173, // Triol's Priest
		22174, // Triol's Priest
		23279, // Triol's Priest
		22143, // Triol's Believer
		22148, // Triol's Believer
		22150, // Triol's Believer
		22158, // Triol's Believer
		22162, // Triol's Believer
		22164, // Triol's Believer
		22166, // Triol's Believer
		22170, // Triol's Believer
		23283, // Triol's Believer
		22142, // Triol's Layperson
		23278, // Triol's Layperson
		23487, // Magma Ailith
		23488, // Magma Apophis
		23489, // Lava Wyrm
		23490, // Lava Drake
		23491, // Lava Wendigo
		23492, // Lava Stone Golem
		23493, // Lava Leviah
		23494, // Magma Salamander
		23495, // Magma Dre Vanul
		23496, // Magma Ifrit
		23497, // Blazing Saurus
		23498, // Blazing Wizard
		23499, // Flame Preta
		23500, // Flame Crow
		23501, // Flame Rael
		23502, // Flame Salamander
		23503, // Flame Drake
		23504, // Flame Votis
		23290, // Royal Knight
		23291, // Personal Magician
		23292, // Royal Guard
		23293, // Royal Guard Captain
		23294, // Chief Magician
		23295, // Operations Manager
		23296, // Chief Quartermaster
		23297, // Escort
		23298, // Royal Quartermaster
		23299, // Operations Chief of the 7th Division
		23300, // Commander of Operations
		19455, // Aden Raider
		19456, // Te Ochdumann
		19457, // Travis
	};
	
	// Items
	private static final int PA_POINTS = 14559;
	private static final int FREYAS_FROZEN_SCROLL = 40227;
	private static final int FREYAS_FROZEN_SCROLL_EVENT = 40231;
	
	// Misc
	private static final int MIN_LEVEL = 97;
	private static final int MAX_LEVEL = 99;
	private static final int REQUIRED_KILL_COUNT = 200;
	private static final int KILLING_NPCSTRING_ID = 98805;
	private static final int MAX_ACTIVE_QUESTS = 40;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 16151319926L;
	private static final int SP_REWARD = 38763168;
	private static final long BONUS_EXP_REWARD = 20996715904L;
	private static final int BONUS_SP_REWARD = 50392118;
	
	public Q00988_AdventureGuildsSpecialRequestLv4()
	{
		super(988);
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
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "adventurer_agent_qdaily_03.htm";
				break;
			}
			case "adventurer_agent_qdaily_06c.htm":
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
					htmltext = "adventurer_agent_qdaily_07c.htm";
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
				else if (player.getLevel() > MAX_LEVEL)
				{
					htmltext = "adventurer_agent_q_toohighlevel.htm";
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
				htmltext = qs.isCond(2) ? "adventurer_agent_qdaily_06c.htm" : "adventurer_agent_qdaily_04.htm";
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
