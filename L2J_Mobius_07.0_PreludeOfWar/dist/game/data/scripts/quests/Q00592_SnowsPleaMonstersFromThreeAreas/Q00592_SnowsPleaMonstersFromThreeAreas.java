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
package quests.Q00592_SnowsPleaMonstersFromThreeAreas;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Snow's Plea - Monsters from Three Areas (592)
 * @author Altur
 */
public class Q00592_SnowsPleaMonstersFromThreeAreas extends Quest
{
	// NPC
	private static final int BRIGHT_SNOW = 34497;
	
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
	private static final int SNOWS_PLEA = 80548; // Snow's Plea for Help - Monsters from Three Areas, the paper that starts the request
	private static final int SNOWS_PLEA_ACCEPTED = 80574; // Snow's Plea for Help - Monsters from Three Areas, the paper held while the request is under way
	private static final int FIRECRACKER_BOX = 80609; // 15th Anniversary Firecracker Box
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 95;
	private static final int MAX_LEVEL = 101;
	private static final int MONSTER_COUNT = 250;
	private static final int FIRECRACKER_BOX_COUNT = 3;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 27477387000L;
	private static final int SP_REWARD = 24729648;
	
	public Q00592_SnowsPleaMonstersFromThreeAreas()
	{
		super(592);
		addTalkId(BRIGHT_SNOW);
		addItemTalkId(SNOWS_PLEA);
		addKillId(MONSTERS);
		registerQuestItems(SNOWS_PLEA_ACCEPTED);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		boolean startQuest = false;
		if (qs.getState() == State.CREATED)
		{
			startQuest = true;
		}
		else if (qs.getState() == State.COMPLETED)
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
			if (!hasQuestItems(player, SNOWS_PLEA))
			{
				htmltext = "ev_15th_main_qdaily_01.htm";
			}
			else if ((level < MIN_LEVEL) || (level > MAX_LEVEL))
			{
				htmltext = "ev_15th_main_qdaily_02.htm";
			}
			else
			{
				qs.startQuest();
				takeItems(player, SNOWS_PLEA, 1);
				giveItems(player, SNOWS_PLEA_ACCEPTED, 1);
				htmltext = "ev_15th_main_qdaily_03.htm";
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
			if (qs.isCond(1))
			{
				htmltext = "ev_15th_main_qdaily_04.htm";
			}
			else if (player.getLevel() < MIN_LEVEL)
			{
				htmltext = getNoQuestLevelRewardMsg(player);
			}
			else
			{
				takeItems(player, SNOWS_PLEA_ACCEPTED, -1);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				giveItems(player, FIRECRACKER_BOX, FIRECRACKER_BOX_COUNT);
				qs.exitQuest(QUEST_TYPE, true);
				htmltext = "ev_15th_main_qdaily_05.htm";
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
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(player, SNOWS_PLEA_ACCEPTED) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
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
