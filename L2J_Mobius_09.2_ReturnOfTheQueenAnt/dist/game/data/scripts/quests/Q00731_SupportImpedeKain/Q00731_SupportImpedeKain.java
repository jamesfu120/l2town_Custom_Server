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
package quests.Q00731_SupportImpedeKain;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * |Support| Impede Kain (731)
 * @author Altur
 */
public class Q00731_SupportImpedeKain extends Quest
{
	// NPC
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	
	// Items
	private static final int DEFENSIVE_BATTERY_CANNONBALL = 47720;
	private static final int LOW_GRADE_KEUCEREUS_DEFENSE_SUCCESS_REWARD_BOX = 47731;
	
	// Misc
	private static final int MIN_LEVEL = 95;
	private static final int MAX_LEVEL = 99;
	
	public Q00731_SupportImpedeKain()
	{
		super(731);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
		registerQuestItems(DEFENSIVE_BATTERY_CANNONBALL);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		// Retail ships no dialogue for this mission.
		// The Keucereus mission window accepts it on this invisible NPC once the daily is available again and the player is level 95 to 99.
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted() && qs.isNowAvailable())
		{
			qs.setState(State.CREATED);
		}
		
		final int level = player.getLevel();
		if (qs.isCreated() && (level >= MIN_LEVEL) && (level <= MAX_LEVEL))
		{
			qs.startQuest();
			
			// Retail hands the support role 5 Defensive Battery Cannonballs on accept; loading them into the Keucereus Defense Battery on the 2nd floor is what damages Kain.
			giveItems(player, DEFENSIVE_BATTERY_CANNONBALL, 5);
			showOnScreenMsg(player, NpcStringId.YOU_RECEIVED_THE_CANNON_DEDICATED_TO_THE_DEFENSE_BATTERY_NUSE_THE_DEFENSE_BATTERY_IN_THE_2ND_FLOOR_TO_INFLICT_CRITICAL_DAMAGE_ON_KAIN_NOPEN_THE_QUEST_WINDOW_AND_CHECK_OUT_THE_MISSION, ExShowScreenMessage.TOP_CENTER, 10000);
		}
		
		return null;
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return null;
		}
		
		// Retail clears this mission when the Keucereus Alliance Base defense event defeats Kain, closing its seventh and final stage, there is no turn in step.
		// The stage owner notifies the quest, same label already used by this branch's sibling 729 so one stage-owner script can notify all three Impede Kain missions the same way.
		if (event.equals("NOTIFY_STAGE_CLEARED"))
		{
			addExpAndSp(player, 11870231184L, 23740462);
			giveItems(player, LOW_GRADE_KEUCEREUS_DEFENSE_SUCCESS_REWARD_BOX, 1);
			qs.exitQuest(QuestFinishType.DAILY, true);
		}
		
		return null;
	}
}
