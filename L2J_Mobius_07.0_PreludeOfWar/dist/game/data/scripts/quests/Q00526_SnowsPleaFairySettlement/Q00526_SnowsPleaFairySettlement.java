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
package quests.Q00526_SnowsPleaFairySettlement;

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
 * Snow's Plea - Fairy Settlement (526)
 * @author Altur
 */
public class Q00526_SnowsPleaFairySettlement extends Quest
{
	// NPC
	private static final int BRIGHT_SNOW = 34497;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		22863, // Fairy Warrior
		22864, // Fairy Warrior Touched by Darkness
		22865, // Fairy Warrior, Transformation Complete
		22866, // Fairy Warrior, Transformation Interrupted
		22871, // Fairy Slasher
		22872, // Fairy Slasher Touched by Darkness
		22873, // Fairy Slasher, Transformation Complete
		22874, // Fairy Slasher, Transformation Interrupted
		22879, // Fairy Avenger
		22880, // Fairy Avenger Touched by Darkness
		22881, // Fairy Avenger, Transformation Complete
		22882, // Fairy Avenger, Transformation Interrupted
		22887, // Satyr Wizard
		22888, // Satyr Wizard Touched by Darkness
		22889, // Satyr Wizard, Transformation Complete
		22890, // Satyr Wizard, Transformation Interrupted
		22895, // Satyr Summoner
		22896, // Satyr Summoner Touched by Darkness
		22897, // Satyr Summoner, Transformation Complete
		22898, // Satyr Summoner, Transformation Interrupted
		22903, // Satyr Witch
		22904, // Satyr Witch Touched by Darkness
		22905, // Satyr Witch, Transformation Complete
		22906, // Satyr Witch, Transformation Interrupted
		22867, // Savage Fairy Warrior
		22868, // Savage Fairy Warrior Touched by Darkness
		22869, // Savage Fairy Warrior, Transformation Complete
		22870, // Savage Fairy Warrior, Transformation Interrupted
		22875, // Savage Fairy Slasher
		22876, // Savage Fairy Slasher Touched by Darkness
		22877, // Savage Fairy Slasher, Transformation Complete
		22878, // Savage Fairy Slasher, Transformation Interrupted
		22883, // Savage Fairy Avenger
		22884, // Savage Fairy Avenger Touched by Darkness
		22885, // Savage Fairy Avenger, Transformation Complete
		22886, // Savage Fairy Avenger, Transformation Interrupted
		22891, // Savage Satyr Wizard
		22892, // Savage Satyr Wizard Touched by Darkness
		22893, // Savage Satyr Wizard, Transformation Complete
		22894, // Savage Satyr Wizard, Transformation Interrupted
		22899, // Savage Satyr Summoner
		22900, // Savage Satyr Summoner Touched by Darkness
		22901, // Savage Satyr Summoner, Transformation Complete
		22902, // Savage Satyr Summoner, Transformation Interrupted
		22907, // Savage Satyr Witch
		22908, // Savage Satyr Witch Touched by Darkness
		22909, // Savage Satyr Witch, Transformation Complete
		22910, // Savage Satyr Witch, Transformation Interrupted
		23762, // Fairy Avenger, credit twin (not actually spawned)
		23763, // Savage Fairy Avenger, credit twin (not actually spawned)
		23764, // Fairy Slasher, credit twin (not actually spawned)
		23765, // Savage Fairy Slasher, credit twin (not actually spawned)
		23766, // Fairy Warrior, credit twin (not actually spawned)
		23767, // Savage Fairy Warrior, credit twin (not actually spawned)
		23768, // Satyr Summoner, credit twin (not actually spawned)
		23769, // Savage Satyr Summoner, credit twin (not actually spawned)
		23770, // Satyr Witch, credit twin (not actually spawned)
		23771, // Savage Satyr Witch, credit twin (not actually spawned)
		23772, // Satyr Wizard, credit twin (not actually spawned)
		23773, // Savage Satyr Wizard, credit twin (not actually spawned)
	};
	
	// Items
	private static final int SNOWS_PLEA = 80545; // Snow's Plea for Help - Fairy Settlement, the paper that starts the request
	private static final int SNOWS_PLEA_ACCEPTED = 80571; // Snow's Plea for Help - Fairy Settlement, the paper held while the request is under way
	private static final int FIRECRACKER_BOX = 80609; // 15th Anniversary Firecracker Box
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 85;
	private static final int MAX_LEVEL = 95;
	private static final int MONSTER_COUNT = 250;
	private static final int FIRECRACKER_BOX_COUNT = 1;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long EXP_REWARD = 4391911607L;
	private static final int SP_REWARD = 3952720;
	
	public Q00526_SnowsPleaFairySettlement()
	{
		super(526);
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
			npcLogList.add(new NpcLogListHolder(NpcStringId.DEFEAT_MONSTERS_IN_THE_FAIRY_SETTLEMENT, qs.getInt(KILL_COUNT_VAR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
