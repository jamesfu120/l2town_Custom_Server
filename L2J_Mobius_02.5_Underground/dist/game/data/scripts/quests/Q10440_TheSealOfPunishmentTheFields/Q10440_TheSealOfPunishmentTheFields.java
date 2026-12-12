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
package quests.Q10440_TheSealOfPunishmentTheFields;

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

/**
 * The Seal of Punishment: The Fields (10440)
 * @author Stayway, Trevor The Third, Mobius
 */
public class Q10440_TheSealOfPunishmentTheFields extends Quest
{
	// NPCs
	private static final int HELVETICA = 32641;
	private static final int ATHENIA = 32643;
	private static final int MUCROKIAN_FANATIC = 22650;
	private static final int MUCROKIAN_ASCETIC = 22651;
	private static final int MUCROKIAN_SAVIOR = 22652;
	private static final int MUCROKIAN_PROPHET = 22653;
	private static final int CONTAMINATED_MUCROKIAN = 22654;
	private static final int AWAKENED_MUCROKIAN = 22655;
	private static final int[] MONSTERS =
	{
		MUCROKIAN_FANATIC,
		MUCROKIAN_ASCETIC,
		MUCROKIAN_SAVIOR,
		MUCROKIAN_PROPHET,
		CONTAMINATED_MUCROKIAN,
		AWAKENED_MUCROKIAN,
	};
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	
	// Rewards
	private static final int EXP_REWARD = 28240800;
	private static final int SP_REWARD = 6777;
	private static final int GUILD_COINS_REWARD = 60;
	
	public Q10440_TheSealOfPunishmentTheFields()
	{
		super(10440);
		addStartNpc(HELVETICA, ATHENIA);
		addTalkId(HELVETICA, ATHENIA);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.MAGE_GROUP, "conditions.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = event;
		switch (event)
		{
			case "32641-02.htm":
			case "32641-03.htm":
			case "32643-02.htm":
			case "32643-03.htm":
			{
				htmltext = event;
				break;
			}
			case "32641-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				htmltext = event;
				break;
			}
			case "32643-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(2);
				htmltext = event;
				break;
			}
			case "32641-07.html":
			case "32643-07.html":
			{
				if (!qs.isCond(2) && !qs.isCond(3))
				{
					break;
				}
				
				giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				htmltext = event;
				qs.exitQuest(false, true);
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
			case State.CREATED:
			{
				htmltext = npc.getId() == HELVETICA ? "32641-01.htm" : "32643-01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = npc.getId() == HELVETICA ? "32641-05.htm" : "32643-05.html";
						break;
					}
					case 2:
					{
						htmltext = npc.getId() == HELVETICA ? "32641-06.html" : "32643-08.html";
						break;
					}
					case 3:
					{
						htmltext = npc.getId() == ATHENIA ? "32643-06.html" : "32641-08.html";
						break;
					}
				}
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
		if ((qs != null) && (qs.isCond(1)))
		{
			final int killedMonsters = qs.getInt("killed_" + MONSTERS);
			
			if (killedMonsters < 50)
			{
				qs.set("killed_" + MONSTERS, killedMonsters + 1);
				playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			
			if ((killedMonsters == 50) && (qs.isMemoState(1)))
			{
				qs.setCond(2, true);
			}
			else if ((killedMonsters == 50) && (qs.isMemoState(2)))
			{
				qs.setCond(3, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && (qs.isCond(1)))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>();
			npcLogList.add(new NpcLogListHolder(NpcStringId.ELIMINATING_THE_MUCROKIANS, qs.getInt("killed_" + MONSTERS)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
