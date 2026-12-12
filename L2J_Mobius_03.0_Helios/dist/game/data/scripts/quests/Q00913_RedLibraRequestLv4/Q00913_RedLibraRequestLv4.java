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
package quests.Q00913_RedLibraRequestLv4;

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
 * Red Libra Request - Lv. 4 (913)
 * @author Altur
 */
public class Q00913_RedLibraRequestLv4 extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		19409, // Triol's High Priest
		19410, // Triol's High Priest
		19455, // Aden Raider
		19456, // Te Ochdumann - Commander
		19457, // Travis - Deceased King
		22139, // Old Aristocrat's Soldier
		22140, // Zombie Worker
		22141, // Forgotten Victim
		22142, // Triol's Layperson
		22143, // Triol's Believer
		22144, // Resurrected Temple Knight
		22145, // Ritual Sacrifice
		22146, // Triol's Priest
		22147, // Ritual Offering
		22148, // Triol's Believer
		22149, // Ritual Offering
		22150, // Triol's Believer
		22151, // Triol's Priest
		22152, // Temple Guard
		22153, // Temple Guard Captain
		22154, // Ritual Sacrifice
		22155, // Triol's High Priest
		22156, // Triol's Priest
		22157, // Triol's Priest
		22158, // Triol's Believer
		22159, // Triol's High Priest
		22160, // Triol's Priest
		22161, // Ritual Sacrifice
		22162, // Triol's Believer
		22163, // Triol's High Priest
		22164, // Triol's Believer
		22165, // Triol's Priest
		22166, // Triol's Believer
		22167, // Triol's High Priest
		22168, // Triol's Priest
		22169, // Ritual Sacrifice
		22170, // Triol's Believer
		22171, // Triol's High Priest
		22172, // Ritual Sacrifice
		22173, // Triol's Priest
		22174, // Triol's Priest
		22190, // Ritual Sacrifice
		22195, // Ritual Sacrifice
		23277, // Ritual Offering
		23278, // Triol's Layperson
		23279, // Triol's Priest
		23280, // Temple Guard
		23281, // Temple Guard Captain
		23282, // Ritual Offering
		23283, // Triol's Believer
		23284, // Ritual Sacrifice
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
		23497, // Blazing Saurus - Flaming Stigma
		23498, // Blazing Wizard - Flaming Stigma
		23499, // Flame Preta
		23500, // Flame Crow
		23501, // Flame Rael
		23502, // Flame Salamander
		23503, // Flame Drake
		23504 // Flame Votis
	};
	
	// Items
	private static final int PROOF_OF_RED = 46642;
	private static final int RED_LIBRA_SUPPLIES = 46647; // Red Libra Supplies Lv. 4
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 97;
	private static final int MAX_LEVEL = 99;
	private static final int MONSTER_COUNT = 250;
	private static final int KILL_LOG_ID = 91305;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long ADENA_COUNT = 5000000;
	private static final long EXP_REWARD = 16151319926L;
	private static final int SP_REWARD = 38763168;
	// Handing the adena over pays 1.5 times the base amount, the ratio retail keeps for every step of this daily.
	private static final long BONUS_EXP_REWARD = (EXP_REWARD * 3) / 2;
	private static final int BONUS_SP_REWARD = (SP_REWARD * 3) / 2;
	
	public Q00913_RedLibraRequestLv4()
	{
		super(913);
		addStartNpc(BLUE);
		addTalkId(BLUE);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, getNoQuestMsg(null));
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
			case "ev_libra_blue_qdaily_06_q0913.htm":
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
					htmltext = "ev_libra_blue_qdaily_07_q0913.htm";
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
				htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0913.htm";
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
			holder.add(new NpcLogListHolder(KILL_LOG_ID, true, qs.getInt(KILL_COUNT_VAR))); // Defeat Monsters in Pagan Temple, Blazing Swamp, and the Cemetery
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
