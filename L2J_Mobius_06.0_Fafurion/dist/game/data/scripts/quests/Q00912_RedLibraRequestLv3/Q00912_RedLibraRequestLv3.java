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
package quests.Q00912_RedLibraRequestLv3;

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
 * Red Libra Request - Lv. 3 (912)
 * @author Altur
 */
public class Q00912_RedLibraRequestLv3 extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		19409, // Triol's High Priest
		19410, // Triol's High Priest
		19455, // Aden Raider
		19456, // Te Ochdumann
		19457, // Travis
		22139, // Old Aristocrat's Soldier
		22140, // Resurrected Worker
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
		23497, // Blazing Saurus
		23498, // Blazing Wizard
		23499, // Flame Preta
		23500, // Flame Crow
		23501, // Flame Rael
		23502, // Flame Salamander
		23503, // Flame Drake
		23504 // Flame Votis
	};
	
	// Items
	private static final int REQUEST_PAPER = 47768; // Red Libra Request - Monsters from Three Areas, the request the player double clicks
	private static final int RED_LIBRA_REQUEST_MONSTERS_FROM_THREE_AREAS = 47780; // Red Libra Request - Monsters from Three Areas, handed out when the request is accepted
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 95;
	private static final int MAX_LEVEL = 101;
	private static final int MONSTER_COUNT = 250;
	private static final int ADENA_COUNT = 5000000;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 32972864400L;
	private static final int SP_REWARD = 32972863;
	// The Adena option pays 1.5 times the base pair, the ratio the retail block uses between its own two reward pairs.
	private static final long EXP_REWARD_ADENA = 49459296600L;
	private static final int SP_REWARD_ADENA = 49459295;
	
	public Q00912_RedLibraRequestLv3()
	{
		super(912);
		addTalkId(BLUE);
		addItemTalkId(REQUEST_PAPER);
		addKillId(MONSTERS);
		registerQuestItems(RED_LIBRA_REQUEST_MONSTERS_FROM_THREE_AREAS);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		boolean startQuest = false;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				startQuest = true;
				break;
			}
			case State.COMPLETED:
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
				break;
			}
		}
		
		if (startQuest)
		{
			if (!hasQuestItems(player, REQUEST_PAPER))
			{
				htmltext = "ev_libra_blue_qdaily_01.htm";
			}
			else if ((player.getLevel() < MIN_LEVEL) || (player.getLevel() > MAX_LEVEL))
			{
				htmltext = "ev_libra_blue_qdaily_02.htm";
			}
			else
			{
				qs.startQuest();
				takeItems(player, REQUEST_PAPER, 1);
				giveItems(player, RED_LIBRA_REQUEST_MONSTERS_FROM_THREE_AREAS, 1);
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
			case "ev_libra_blue_qdaily_06_q0912.htm":
			{
				if (qs.isCond(2))
				{
					htmltext = event;
				}
				break;
			}
			case "reward_normal":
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
				
				takeItems(player, RED_LIBRA_REQUEST_MONSTERS_FROM_THREE_AREAS, -1);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
				break;
			}
			case "reward_adena":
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
					htmltext = "ev_libra_blue_qdaily_07_q0912.htm";
					break;
				}
				
				takeItems(player, Inventory.ADENA_ID, ADENA_COUNT);
				takeItems(player, RED_LIBRA_REQUEST_MONSTERS_FROM_THREE_AREAS, -1);
				addExpAndSp(player, EXP_REWARD_ADENA, SP_REWARD_ADENA);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_libra_blue_qdaily_05.htm";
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
			htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0912.htm";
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
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, RED_LIBRA_REQUEST_MONSTERS_FROM_THREE_AREAS) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_FROM_THREE_AREAS, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
