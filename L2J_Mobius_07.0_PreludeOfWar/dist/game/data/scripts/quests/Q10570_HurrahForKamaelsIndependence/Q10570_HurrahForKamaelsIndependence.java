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
package quests.Q10570_HurrahForKamaelsIndependence;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Faction;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10569_DeclarationOfWar.Q10569_DeclarationOfWar;
import quests.Q10853_ToWeakenTheGiants.Q10853_ToWeakenTheGiants;

/**
 * Hurrah for Kamael's Independence (10570)
 * @author Altur
 */
public class Q10570_HurrahForKamaelsIndependence extends Quest
{
	// NPC
	private static final int KEKROPUS = 34222;
	
	// Bosses
	private static final int HELIOS = 29305;
	private static final int RAMONA = 26143;
	private static final int ENHANCED_MIMIR = 26148;
	private static final int ENHANCED_CORE = 26152;
	private static final int ENHANCED_HARNAK = 26157;
	
	// Quest items
	private static final int HUGE_GIANTS_APOSTLE = 48269;
	private static final int GIANT_QUEENS_APOSTLE = 48270;
	private static final int ENHANCED_GIANTS_APOSTLE = 48271;
	
	// Rewards
	private static final int IMMORTAL_SCROLL_CHAPTER_1 = 46153;
	private static final int RUNE_STONE = 39738;
	private static final int HUNTERS_AMULET = 47739;
	
	// Misc
	private static final int MIN_LEVEL = 102;
	private static final int FACTION_LEVEL = 10;
	
	public Q10570_HurrahForKamaelsIndependence()
	{
		super(10570);
		addStartNpc(KEKROPUS);
		addTalkId(KEKROPUS);
		addKillId(HELIOS, RAMONA, ENHANCED_MIMIR, ENHANCED_CORE, ENHANCED_HARNAK);
		registerQuestItems(HUGE_GIANTS_APOSTLE, GIANT_QUEENS_APOSTLE, ENHANCED_GIANTS_APOSTLE);
		addCondMinLevel(MIN_LEVEL, "leader_kekrops_q10570_02.htm");
		addCondCompletedQuest(Q10853_ToWeakenTheGiants.class.getSimpleName(), "leader_kekrops_q10570_02.htm");
		addCondCompletedQuest(Q10569_DeclarationOfWar.class.getSimpleName(), "leader_kekrops_q10570_02.htm");
		addFactionLevel(Faction.GIANT_TRACKERS, FACTION_LEVEL, "");
	}
	
	@Override
	public String getStartConditionHtml(Player player, Npc npc)
	{
		if (super.getStartConditionHtml(player, npc) == null)
		{
			return null;
		}
		
		final boolean hasDeclaredWar = isCompleted(player, Q10569_DeclarationOfWar.class.getSimpleName());
		final boolean isHighEnough = player.getLevel() >= MIN_LEVEL;
		// Retail only offers the refusal when the level or one of the two quests is missing, so a player short only on amity is given no page at all.
		if (isHighEnough && hasDeclaredWar && isCompleted(player, Q10853_ToWeakenTheGiants.class.getSimpleName()))
		{
			return "";
		}
		
		// Retail serves a second wording of the page when the level is already high enough and only the amity level and the Declaration of War quest are missing.
		if (isHighEnough && !hasDeclaredWar && (player.getFactionLevel(Faction.GIANT_TRACKERS) < FACTION_LEVEL))
		{
			return "leader_kekrops_q10570_02a.htm";
		}
		
		return "leader_kekrops_q10570_02.htm";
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
			case "leader_kekrops_q10570_03.htm":
			case "leader_kekrops_q10570_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "leader_kekrops_q10570_05.htm";
				break;
			}
			case "leader_kekrops_q10570_09.htm":
			{
				if (!qs.isStarted() || !qs.isCond(2))
				{
					break;
				}
				
				// Retail rechecks the minimum level before it pays the reward.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				addExpAndSp(player, 66664283850L, 66664080);
				giveItems(player, IMMORTAL_SCROLL_CHAPTER_1, 1);
				giveItems(player, RUNE_STONE, 1);
				giveItems(player, HUNTERS_AMULET, 1);
				qs.exitQuest(false, true);
				htmltext = event;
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
				htmltext = "leader_kekrops_q10570_01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "leader_kekrops_q10570_06.htm" : "leader_kekrops_q10570_08.htm";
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
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		executeForEachPlayer(player, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		if (npc.getId() == HELIOS)
		{
			giveItems(player, HUGE_GIANTS_APOSTLE, 1);
			qs.setCond(2, true);
			return;
		}
		
		final boolean isQueen = npc.getId() == RAMONA;
		final int reward = isQueen ? GIANT_QUEENS_APOSTLE : ENHANCED_GIANTS_APOSTLE;
		final int counterpart = isQueen ? ENHANCED_GIANTS_APOSTLE : GIANT_QUEENS_APOSTLE;
		if (hasQuestItems(player, reward))
		{
			return;
		}
		
		// The two halves merge into the Huge Giant's Apostle the moment the player already holds the other one.
		if (hasQuestItems(player, counterpart))
		{
			takeItems(player, counterpart, -1);
			giveItems(player, HUGE_GIANTS_APOSTLE, 1);
			qs.setCond(2, true);
		}
		else
		{
			giveItems(player, reward, 1);
		}
	}
	
	private static boolean isCompleted(Player player, String questName)
	{
		final QuestState qs = player.getQuestState(questName);
		return (qs != null) && qs.isCompleted();
	}
}
