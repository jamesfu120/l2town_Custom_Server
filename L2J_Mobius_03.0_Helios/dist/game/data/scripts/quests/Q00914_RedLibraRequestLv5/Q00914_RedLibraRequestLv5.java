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
package quests.Q00914_RedLibraRequestLv5;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Red Libra Request - Lv. 5 (914)
 * @author Altur
 */
public class Q00914_RedLibraRequestLv5 extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		19600, // Flower Bud
		23566, // Nymph Rose
		23567, // Nymph Rose
		23568, // Nymph Lily
		23569, // Nymph Lily
		23570, // Nymph Tulip
		23571, // Nymph Tulip
		23572, // Nymph Cosmos
		23573, // Nymph Cosmos
		23574, // Nymph Rose - Fancy
		23575, // Nymph Lily - Fancy
		23576, // Nymph Tulip - Fancy
		23577, // Nymph Cosmos - Fancy
		23578, // Nymph Guardian - Guardian of the Flower
		23579, // Buoyant Seed
		23580, // Fluttering Seed
		23581, // Apherus - Instilled with life
		23582, // Nymph Rose - Elegant
		23583, // Nymph Lily - Elegant
		23584, // Nymph Tulip - Elegant
		23585, // Nymph Cosmos - Elegant
		23733, // Lesser Giant Warrior
		23734, // Lesser Giant Wizard
		23735, // Captive Familiar Spirit
		23736, // Captive Hell Demon
		23737, // Captive Succubus
		23738, // Captive Phantom
		23739, // Marka - Halisha's Henchman
		23740, // Schlien - Halisha's Henchman
		23741, // Berimah - Halisha's Henchman
		23742, // Naia Bathus - Demons Foreman
		23743, // Naia Karkus - Demons Foreman
		23744, // Naia Kshana - Demons Foreman
		23745, // Naia Lucas - Demons Foreman
		23746, // Recovering Lesser Giant Warrior
		23747, // Recovering Lesser Giant Wizard
		23748, // Lesser Giant Soldier
		23749, // Root of the Lesser Giant
		23752, // Lesser Giant Archer
		23753, // Lesser Giant Support Troop
		23754 // Essence of the Lesser Giant
	};
	
	// Items
	private static final int PROOF_OF_RED = 46642;
	private static final int RED_LIBRA_SUPPLIES = 47383; // Red Libra Supplies Lv. 5
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 100;
	private static final int MONSTER_COUNT = 250;
	private static final int KILL_LOG_ID = 91405;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long ADENA_COUNT = 5000000;
	private static final long EXP_REWARD = 29628570651L;
	private static final int SP_REWARD = 71108570;
	// Handing the adena over pays 1.5 times the base amount, the ratio retail keeps for every step of this daily.
	private static final long BONUS_EXP_REWARD = (EXP_REWARD * 3) / 2;
	private static final int BONUS_SP_REWARD = (SP_REWARD * 3) / 2;
	
	public Q00914_RedLibraRequestLv5()
	{
		super(914);
		addStartNpc(BLUE);
		addTalkId(BLUE);
		addKillId(MONSTERS);
		addCondMinLevel(MIN_LEVEL, getNoQuestMsg(null));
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
			case "ev_libra_blue_qdaily_06_q0914.htm":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "ev_libra_blue_qdaily_05.htm":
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
				
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				giveItems(player, PROOF_OF_RED, 1);
				giveItems(player, RED_LIBRA_SUPPLIES, 1);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = event;
				break;
			}
			case "pay_adena":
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
				
				if (getQuestItemsCount(player, Inventory.ADENA_ID) < ADENA_COUNT)
				{
					htmltext = "ev_libra_blue_qdaily_07_q0914.htm";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, ADENA_COUNT);
				addExpAndSp(player, BONUS_EXP_REWARD, BONUS_SP_REWARD);
				giveItems(player, PROOF_OF_RED, 1);
				giveItems(player, RED_LIBRA_SUPPLIES, 1);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
				break;
			}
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
		if ((qs == null) || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
					htmltext = getAlreadyCompletedMsg(player, QUEST_TYPE);
					break;
				}
				
				qs.setState(State.CREATED);
				qs.startQuest();
				htmltext = "ev_libra_blue_qdaily_04.htm";
				break;
			}
			case State.CREATED:
			{
				qs.startQuest();
				htmltext = "ev_libra_blue_qdaily_04.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0914.htm";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>(1);
			holder.add(new NpcLogListHolder(KILL_LOG_ID, true, qs.getInt(KILL_COUNT_VAR))); // Defeat Monsters in Enchanted Valley and the Upper level of the Giant's Cave
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
