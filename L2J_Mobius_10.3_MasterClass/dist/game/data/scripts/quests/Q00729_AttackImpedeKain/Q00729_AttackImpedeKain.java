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
package quests.Q00729_AttackImpedeKain;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * |Attack| Impede Kain (729)
 * @author Altur
 */
public class Q00729_AttackImpedeKain extends Quest
{
	// NPC
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	
	// Reward
	private static final int KAIN_KILL_COMMEMORATIVE_REWARD_BOX = 47732;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	
	public Q00729_AttackImpedeKain()
	{
		super(729);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		// Retail ships no dialogue for this mission.
		// The Keucereus mission window accepts it on this invisible NPC once the daily is available again and the player is level 100 or above.
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted() && qs.isNowAvailable())
		{
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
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
		// The stage owner notifies the quest.
		if (event.equals("NOTIFY_STAGE_CLEARED"))
		{
			// This branch's own client dump ships the small pair for this id, not the shared block's raw 26665713586/53331427 -- same correction as sibling 731, confirmed by quest 10905 shipping a genuinely untruncated reward under the same EXP icon.
			addExpAndSp(player, 2666571L, 2400);
			giveItems(player, KAIN_KILL_COMMEMORATIVE_REWARD_BOX, 1);
			qs.exitQuest(QuestFinishType.DAILY, true);
		}
		
		return null;
	}
}
