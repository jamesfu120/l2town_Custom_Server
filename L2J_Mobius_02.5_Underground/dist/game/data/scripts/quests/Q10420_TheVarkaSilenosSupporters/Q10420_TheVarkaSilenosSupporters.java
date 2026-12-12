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
package quests.Q10420_TheVarkaSilenosSupporters;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.util.ArrayUtil;

/**
 * The Varka Silenos Supporters (10420)
 * @author St3eT, Trevor The Third
 */
public class Q10420_TheVarkaSilenosSupporters extends Quest
{
	// NPCs
	private static final int HANSEN = 33853;
	private static final int VARKA_SILENOS_FOOTMAN = 21351;
	private static final int VARKA_SILENOS_HUNTER = 21354;
	private static final int VARKA_SILENOS_WARRIOR = 21358;
	private static final int VARKA_SILENOS_SHAMAN = 21355;
	private static final int VARKA_SILENOS_PRIEST = 21357;
	private static final int VARKA_SILENOS_MEDIUM = 21360;
	private static final int VARKA_BACKUP_SHOOTER = 27514;
	private static final int VARKA_BACKUP_WIZARD = 27515;
	private static final int[] SHOOTER_SPAWN_TRIGGER =
	{
		VARKA_SILENOS_FOOTMAN,
		VARKA_SILENOS_HUNTER,
		VARKA_SILENOS_WARRIOR,
	};
	private static final int[] WIZARD_SPAWN_TRIGGER =
	{
		VARKA_SILENOS_SHAMAN,
		VARKA_SILENOS_PRIEST,
		VARKA_SILENOS_MEDIUM,
	};
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 76;
	private static final int MAX_LEVEL = 80;
	
	// Rewards
	private static final int EXP_REWARD = 22997520;
	private static final int SP_REWARD = 5519;
	private static final int GUILD_COINS_REWARD = 89;
	
	public Q10420_TheVarkaSilenosSupporters()
	{
		super(10420);
		addStartNpc(HANSEN);
		addTalkId(HANSEN);
		addKillId(SHOOTER_SPAWN_TRIGGER);
		addKillId(WIZARD_SPAWN_TRIGGER);
		addKillId(VARKA_BACKUP_SHOOTER, VARKA_BACKUP_WIZARD);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33853-08.htm");
		addCondInCategory(CategoryType.FIGHTER_GROUP, "33853-08.htm");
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
			case "33853-02.htm":
			case "33853-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33853-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33853-07.html":
			{
				if (qs.isCond(2))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = null;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "33853-01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "33853-05.html" : "33853-06.html";
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			final int shooterCount = qs.getInt("KillCount_" + VARKA_BACKUP_SHOOTER);
			final int wizardCount = qs.getInt("KillCount_" + VARKA_BACKUP_WIZARD);
			
			if (ArrayUtil.contains(SHOOTER_SPAWN_TRIGGER, npc.getId()) && (shooterCount < 50))
			{
				final Npc embryo = addSpawn(VARKA_BACKUP_SHOOTER, npc, false, 60000);
				addAttackPlayerDesire(embryo, killer);
				embryo.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_DARE_INTERFERE_WITH_EMBRYO_SURELY_YOU_WISH_FOR_DEATH);
			}
			else if (ArrayUtil.contains(WIZARD_SPAWN_TRIGGER, npc.getId()) && (wizardCount < 50))
			{
				final Npc embryo = addSpawn(VARKA_BACKUP_WIZARD, npc, false, 60000);
				addAttackPlayerDesire(embryo, killer);
				embryo.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_DARE_INTERFERE_WITH_EMBRYO_SURELY_YOU_WISH_FOR_DEATH);
			}
			else if (npc.getId() == VARKA_BACKUP_SHOOTER)
			{
				if (shooterCount < 50)
				{
					qs.set("KillCount_" + VARKA_BACKUP_SHOOTER, shooterCount + 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
			}
			else if (npc.getId() == VARKA_BACKUP_WIZARD)
			{
				if (wizardCount < 50)
				{
					qs.set("KillCount_" + VARKA_BACKUP_WIZARD, wizardCount + 1);
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
			}
			
			if ((shooterCount >= 50) && (wizardCount >= 50))
			{
				qs.setCond(2, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(2);
			npcLogList.add(new NpcLogListHolder(VARKA_BACKUP_SHOOTER, false, qs.getInt("KillCount_" + VARKA_BACKUP_SHOOTER)));
			npcLogList.add(new NpcLogListHolder(VARKA_BACKUP_WIZARD, false, qs.getInt("KillCount_" + VARKA_BACKUP_WIZARD)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
