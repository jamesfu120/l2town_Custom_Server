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
package quests.Q01901_StormIsleFurtiveDeal;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Storm Isle - Furtive Deal (1901)
 * @author Altur
 */
public class Q01901_StormIsleFurtiveDeal extends Quest
{
	// NPC
	private static final int HORA = 34528;
	
	// Monsters (source pack: Nuevos/Homunculus questdata.txt lines 89093-89252.
	// No branch-specific pack exists for this rama.
	// Every id and name confirmed present in this branch's own npc stats file below.
	// Also matches this branch's own client journal dump, line 13.)
	private static final int[] MONSTERS =
	{
		24359, // ios_cat_a
		24360, // ios_cat_b
		24362, // ios_cat_c
		24361, // ios_syhlph_a
		24363, // ios_syhlph_b
		24364, // ios_harpy_a
	};
	
	// Items
	private static final int FREYA_LUCKY_ROD = 80631; // bm_18_freya, confirmed in this branch's data/stats/items/80600-80699.xml (line 349, "Freya's Fortune Stick")
	
	// Misc
	private static final int MIN_LEVEL = 99; // confirmed against this branch's own client journal dump, line 5 ("level 99-0")
	private static final int KILL_COUNT = 200; // confirmed against this branch's own client journal dump, line 7 (goal 190110 x 200)
	private static final String VAR_KILLED = "killed_190110";
	
	// Freya Lucky Rod count required per level tier (questdata.txt lines 88921-88926).
	// Confirmed by the OwnItemCount(...) thresholds in the block.
	// Also confirmed against this branch's own NpcStringId.java:13931-13944:
	// NpcStringId 190120-190124 resolve to "7"/"10"/"15"/"24"/"38", the same values %freyaReward% resolves to below.
	private static final int FREYA_COUNT_99_100 = 7;
	private static final int FREYA_COUNT_101_102 = 10;
	private static final int FREYA_COUNT_103_104 = 15;
	private static final int FREYA_COUNT_105_106 = 24;
	private static final int FREYA_COUNT_107_PLUS = 38;
	
	// Base EXP reward per level tier (questdata.txt lines 88940-88944, reply == 1001)
	private static final long BASE_EXP_99_100 = 229427393892L;
	private static final long BASE_EXP_101_102 = 458854787784L;
	private static final long BASE_EXP_103_104 = 688282181676L;
	private static final long BASE_EXP_105_106 = 1835419151135L;
	private static final long BASE_EXP_107_PLUS = 4037922132497L;
	
	// Bonus EXP reward per level tier, replaces the base reward (questdata.txt lines 88954-89073, reply == 1002)
	private static final long BONUS_EXP_99_100 = 2753128726704L;
	private static final long BONUS_EXP_101_102 = 5506257453408L;
	private static final long BONUS_EXP_103_104 = 8259386180112L;
	private static final long BONUS_EXP_105_106 = 22025029813620L;
	private static final long BONUS_EXP_107_PLUS = 48455065589964L;
	
	public Q01901_StormIsleFurtiveDeal()
	{
		super(1901);
		addStartNpc(HORA);
		addTalkId(HORA);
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
		
		String htmltext = event;
		switch (event)
		{
			// reply == 1 (questdata.txt lines 88900-88906): re-checks the same offer condition as page 01
			case "ios_enter_q1901_03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !player.hasPremiumStatus())
				{
					return null;
				}
				break;
			}
			
			// reply == 2 (questdata.txt lines 88907-88915).
			// Retail's <?quest_id?> only parameterizes retail's own shared bypass handler.
			// The button below already targets this class directly.
			// The token is dropped instead of substituted.
			case "ios_enter_q1901_04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !player.hasPremiumStatus())
				{
					return null;
				}
				break;
			}
			
			// quest_accepted_event (questdata.txt lines 88853-88871).
			// The GetCurrentTick()/quest_last_reward_time tick guard is not ported.
			// The state mutation below already prevents a double accept.
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !player.hasPremiumStatus())
				{
					return null;
				}
				
				qs.startQuest(); // SetMemo + SoundEffect(quest_accept) + SetMemoState(...,1), QuestState.java:683-696
				htmltext = "ios_enter_q1901_05.htm";
				break;
			}
			
			// reply == 3 (questdata.txt lines 88916-88929): tiered freya_reward token, turn-in menu only
			case "ios_enter_q1901_08.htm":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				final int freyaCount = getFreyaCount(player.getLevel());
				htmltext = getHtm(player, event).replace("%freyaReward%", String.valueOf(freyaCount));
				break;
			}
			
			// reply == 1001 (questdata.txt lines 88938-88951): base reward
			case "ios_enter_q1901_10.htm":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				final int level = player.getLevel();
				if (level < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player); // questdata.txt line 89080 (q_lowlevel.htm)
					break;
				}
				
				addExpAndSp(player, getBaseExp(level), 0);
				qs.exitQuest(QuestFinishType.DAILY, true);
				break;
			}
			
			// reply == 1002 (questdata.txt lines 88952-89073): bonus reward, consumes Freya Lucky Rods
			case "ios_enter_q1901_11.htm":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				final int level = player.getLevel();
				if (level < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player); // questdata.txt line 89080 (q_lowlevel.htm)
					break;
				}
				
				final int freyaCount = getFreyaCount(level);
				if (getQuestItemsCount(player, FREYA_LUCKY_ROD) < freyaCount)
				{
					htmltext = "ios_enter_q1901_09.htm";
					break;
				}
				
				takeItems(player, FREYA_LUCKY_ROD, freyaCount);
				addExpAndSp(player, getBonusExp(level), 0);
				qs.exitQuest(QuestFinishType.DAILY, true);
				break;
			}
			
			default:
			{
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
		
		if (qs.isCompleted())
		{
			if (!qs.isNowAvailable())
			{
				return getAlreadyCompletedMsg(player, QuestFinishType.DAILY); // questdata.txt lines 88843-88849 (q_flag_onetime.htm)
			}
			
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated())
		{
			// questdata.txt lines 88803-88839: offer to start, gated on level and PC Cafe status.
			// IsPCCafeUser has no confirmed Mobius equivalent.
			// The 07.0_PreludeOfWar delivery of this same quest already mapped it to hasPremiumStatus()
			// (PcCafePointsManager.java:65), the engine's own PC-Cafe-tied flag.
			// Confirmed against this branch's own PcCafePointsManager.java, same line.
			// This is an interpretive choice, not retail-confirmed.
			final boolean pcCafe = player.hasPremiumStatus();
			final boolean eligibleLevel = player.getLevel() >= MIN_LEVEL;
			if (eligibleLevel && pcCafe)
			{
				htmltext = "ios_enter_q1901_01.htm";
			}
			else if (!pcCafe)
			{
				htmltext = "ios_enter_q1901_02a.htm";
			}
			else if (!eligibleLevel)
			{
				htmltext = "ios_enter_q1901_02b.htm";
			}
			else
			{
				htmltext = "ios_enter_q1901_02.htm";
			}
		}
		else if (qs.isStarted())
		{
			if (qs.isCond(1))
			{
				htmltext = "ios_enter_q1901_06.htm";
			}
			else if (qs.isCond(2))
			{
				htmltext = "ios_enter_q1901_07.htm";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Party party = killer.getParty();
		if (party != null)
		{
			for (Player member : party.getMembers())
			{
				onKill(npc, member);
			}
		}
		else
		{
			onKill(npc, killer);
		}
	}
	
	private void onKill(Npc npc, Player killer)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(1) || (npc.calculateDistance3D(killer) > 1000))
		{
			return;
		}
		
		int killCount = qs.getInt(VAR_KILLED);
		if (killCount >= KILL_COUNT)
		{
			return;
		}
		
		killCount++;
		qs.set(VAR_KILLED, killCount);
		sendNpcLogList(killer);
		
		if (killCount >= KILL_COUNT)
		{
			qs.setCond(2, true); // plays ItemSound.quest_middle, QuestState.java:571-575
		}
		else
		{
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>();
			holder.add(new NpcLogListHolder(NpcStringId.ERADICATE_MONSTERS_ON_STORM_ISLE_2, qs.getInt(VAR_KILLED)));
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onLogin(OnPlayerLogin event)
	{
		sendNpcLogList(event.getPlayer());
	}
	
	private static int getFreyaCount(int level)
	{
		if (level <= 100)
		{
			return FREYA_COUNT_99_100;
		}
		else if (level <= 102)
		{
			return FREYA_COUNT_101_102;
		}
		else if (level <= 104)
		{
			return FREYA_COUNT_103_104;
		}
		else if (level <= 106)
		{
			return FREYA_COUNT_105_106;
		}
		
		return FREYA_COUNT_107_PLUS;
	}
	
	private static long getBaseExp(int level)
	{
		if (level <= 100)
		{
			return BASE_EXP_99_100;
		}
		else if (level <= 102)
		{
			return BASE_EXP_101_102;
		}
		else if (level <= 104)
		{
			return BASE_EXP_103_104;
		}
		else if (level <= 106)
		{
			return BASE_EXP_105_106;
		}
		
		return BASE_EXP_107_PLUS;
	}
	
	private static long getBonusExp(int level)
	{
		if (level <= 100)
		{
			return BONUS_EXP_99_100;
		}
		else if (level <= 102)
		{
			return BONUS_EXP_101_102;
		}
		else if (level <= 104)
		{
			return BONUS_EXP_103_104;
		}
		else if (level <= 106)
		{
			return BONUS_EXP_105_106;
		}
		
		return BONUS_EXP_107_PLUS;
	}
}
