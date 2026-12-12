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
package quests.Q00791_RedLibraRequestFairySettlement;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Red Libra Request - Fairy Settlement (791)
 * @author Altur
 */
public class Q00791_RedLibraRequestFairySettlement extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		22863, // Fairy Warrior
		22864, // Fairy Warrior - Wicked
		22865, // Fairy Warrior - Mature
		22866, // Fairy Warrior - Imperfect
		22867, // Fairy Warrior - Violent
		22868, // Fairy Warrior - Brutal
		22869, // Fairy Warrior - Fully Enraged
		22870, // Fairy Warrior - Slightly Enraged
		22871, // Fairy Rogue
		22872, // Fairy Rogue - Wicked
		22873, // Fairy Rogue - Mature
		22874, // Fairy Rogue - Imperfect
		22875, // Fairy Rogue - Violent
		22876, // Fairy Rogue - Brutal
		22877, // Fairy Rogue - Fully Enraged
		22878, // Fairy Rogue - Slightly Enraged
		22879, // Fairy Knight
		22880, // Fairy Knight - Wicked
		22881, // Fairy Knight - Mature
		22882, // Fairy Knight - Imperfect
		22883, // Fairy Knight - Violent
		22884, // Fairy Knight - Brutal
		22885, // Fairy Knight - Fully Enraged
		22886, // Fairy Knight - Slightly Enraged
		22887, // Satyr Wizard
		22888, // Satyr Wizard - Wicked
		22889, // Satyr Wizard - Mature
		22890, // Satyr Wizard - Imperfect
		22891, // Satyr Wizard - Violent
		22892, // Satyr Wizard - Brutal
		22893, // Satyr Wizard - Fully Enraged
		22894, // Satyr Wizard - Slightly Enraged
		22895, // Satyr Summoner
		22896, // Satyr Summoner - Wicked
		22897, // Satyr Summoner - Mature
		22898, // Satyr Summoner - Imperfect
		22899, // Satyr Summoner - Violent
		22900, // Satyr Summoner - Brutal
		22901, // Satyr Summoner - Fully Enraged
		22902, // Satyr Summoner - Slightly Enraged
		22903, // Satyr Witch
		22904, // Satyr Witch - Wicked
		22905, // Satyr Witch - Mature
		22906, // Satyr Witch - Imperfect
		22907, // Satyr Witch - Violent
		22908, // Satyr Witch - Brutal
		22909, // Satyr Witch - Fully Enraged
		22910, // Satyr Witch - Slightly Enraged
		23762, // Fairy Knight
		23763, // Fairy Knight - Enraged
		23764, // Fairy Rogue
		23765, // Fairy Rogue - Enraged
		23766, // Fairy Warrior
		23767, // Fairy Warrior - Enraged
		23768, // Satyr Summoner
		23769, // Satyr Summoner - Enraged
		23770, // Satyr Witch
		23771, // Satyr Witch - Enraged
		23772, // Satyr Wizard
		23773 // Satyr Wizard - Enraged
	};
	
	// Items
	private static final int RED_LIBRA_REQUEST = 47765; // Red Libra Request - Fairy Settlement, the paper that starts the request
	private static final int RED_LIBRA_REQUEST_ACCEPTED = 47777; // Red Libra Request - Fairy Settlement, the paper held while the request is under way
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 85;
	private static final int MAX_LEVEL = 95;
	private static final int MONSTER_COUNT = 250;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final int ADENA_COUNT = 5000000;
	
	// This branch's own client reward rows give 3513529286 EXP, 3513529 SP for the base payout.
	private static final long EXP_REWARD = 3513529286L;
	private static final int SP_REWARD = 3513529;
	
	// The Adena option pays 1.5 times the base pair (the retail NASC ratio), rounded half up.
	private static final long EXP_REWARD_BONUS = 5270293929L;
	private static final int SP_REWARD_BONUS = 5270294;
	
	public Q00791_RedLibraRequestFairySettlement()
	{
		super(791);
		addTalkId(BLUE);
		addItemTalkId(RED_LIBRA_REQUEST);
		addKillId(MONSTERS);
		registerQuestItems(RED_LIBRA_REQUEST_ACCEPTED);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		boolean startQuest = false;
		final byte state = qs.getState();
		if (state == State.CREATED)
		{
			startQuest = true;
		}
		else if (state == State.COMPLETED)
		{
			if (qs.isNowAvailable())
			{
				qs.setState(State.CREATED);
				startQuest = true;
			}
			else
			{
				htmltext = getAlreadyCompletedMsg(player, QUEST_TYPE);
			}
		}
		
		if (startQuest)
		{
			final int level = player.getLevel();
			if (!hasQuestItems(player, RED_LIBRA_REQUEST))
			{
				htmltext = "ev_libra_blue_qdaily_01.htm";
			}
			else if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
			{
				htmltext = "ev_libra_blue_qdaily_02.htm";
			}
			else
			{
				qs.startQuest();
				takeItems(player, RED_LIBRA_REQUEST, 1);
				giveItems(player, RED_LIBRA_REQUEST_ACCEPTED, 1);
				htmltext = "ev_libra_blue_qdaily_03.htm";
			}
		}
		
		return htmltext;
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
			case "ev_libra_blue_qdaily_06_q0791.htm":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "reward_basic":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				takeItems(player, RED_LIBRA_REQUEST_ACCEPTED, -1);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
				break;
			}
			case "reward_bonus":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				if (player.getAdena() < ADENA_COUNT)
				{
					htmltext = "ev_libra_blue_qdaily_07_q0791.htm";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, ADENA_COUNT);
				takeItems(player, RED_LIBRA_REQUEST_ACCEPTED, -1);
				addExpAndSp(player, EXP_REWARD_BONUS, SP_REWARD_BONUS);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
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
		if (qs.isStarted())
		{
			htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0791.htm";
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, RED_LIBRA_REQUEST_ACCEPTED) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		final int killCount = qs.getInt(KILL_COUNT_VAR) + 1;
		if (killCount >= MONSTER_COUNT)
		{
			qs.set(KILL_COUNT_VAR, MONSTER_COUNT);
			qs.setCond(2, true);
		}
		else
		{
			qs.set(KILL_COUNT_VAR, killCount);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		
		sendNpcLogList(player);
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_IN_THE_FAIRY_SETTLEMENT, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
