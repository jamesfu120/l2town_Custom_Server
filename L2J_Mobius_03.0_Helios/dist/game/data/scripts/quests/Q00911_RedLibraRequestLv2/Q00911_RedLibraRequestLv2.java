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
package quests.Q00911_RedLibraRequestLv2;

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
 * Red Libra Request - Lv. 2 (911)
 * @author Altur
 */
public class Q00911_RedLibraRequestLv2 extends Quest
{
	// NPC
	private static final int BLUE = 34214;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		18972, // Treekin Defender - Scout
		18973, // Treekin Defender - Experienced Scout
		18974, // Centaur Archer - Scout
		18975, // Centaur Archer - Experienced Scout
		18976, // Beorning Berserker - Scout
		18977, // Beorning Berserker - Experienced Scout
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
		23041 // Pan Direm
	};
	
	// Items
	private static final int PROOF_OF_RED = 46642;
	private static final int RED_LIBRA_SUPPLIES = 46645; // Red Libra Supplies Lv. 2
	
	// Misc
	private static final QuestFinishType QUEST_TYPE = QuestFinishType.DAILY;
	private static final int MIN_LEVEL = 90;
	private static final int MAX_LEVEL = 93;
	private static final int MONSTER_COUNT = 250;
	private static final int KILL_LOG_ID = 91105;
	private static final String KILL_COUNT_VAR = "KillCount";
	private static final long ADENA_COUNT = 5000000;
	private static final long EXP_REWARD = 4773210120L;
	private static final int SP_REWARD = 6348369;
	// Handing the adena over pays 1.5 times the base amount, the ratio retail keeps for every step of this daily.
	private static final long BONUS_EXP_REWARD = (EXP_REWARD * 3) / 2;
	private static final int BONUS_SP_REWARD = (SP_REWARD * 3) / 2;
	
	public Q00911_RedLibraRequestLv2()
	{
		super(911);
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
			case "ev_libra_blue_qdaily_06_q0911.htm":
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
					htmltext = "ev_libra_blue_qdaily_07_q0911.htm";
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
				htmltext = qs.isCond(1) ? "ev_libra_blue_qdaily_04.htm" : "ev_libra_blue_qdaily_06_q0911.htm";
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
			holder.add(new NpcLogListHolder(KILL_LOG_ID, true, qs.getInt(KILL_COUNT_VAR))); // Defeat Monsters in Fairy Settlement
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
