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
package quests.Q20011_AcquiringTranscendentPower;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestDialogType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.newquest.NewQuest;
import org.l2jmobius.gameserver.mechanics.script.newquest.QuestCondType;
import org.l2jmobius.gameserver.network.serverpackets.quest.ExQuestDialog;
import org.l2jmobius.gameserver.network.serverpackets.quest.ExQuestNotification;

/**
 * Acquiring Transcendent Power: kill 50 monsters in transcendent instance zones.
 * @author Galagard
 */
public class Q20011_AcquiringTranscendentPower extends Quest
{
	private static final int QUEST_ID = 20011;
	// @formatter:off
	private static final int[] MONSTERS =
	{
		22107, 22108, 22109, // monsters_40_49
		22110, 22111, 22112, // monsters_50_59
		22113, 22114, 22115, // monsters_60_69
		22116, 22117, 22118, // monsters_70_79
		22147, 22148, 22149, // monsters_80_84
		22275, 22276, 22277, // monsters_85_89
		22411, 22412,        // monsters_90_99
		// Stages 2 to 10 normal wave mobs
		22956, 22957, 22958, 22959, 22960, 22961, 22962, 22963, 22964, 22965, 22966, 22967, 22968, 22969, 22970, 22971, 22972, 22973,
		// Transcendent specimens (Bosses - Stages 1 to 10)
		23193, 23194, 23195, 23196, 23197, 23198, 23199, 23200, 23201, 23202, 23203, 23204, 23205, 23206, 23207, 23208, 23209, 23210, 23211, 23212, 23213
	};
	// @formatter:on
	
	public Q20011_AcquiringTranscendentPower()
	{
		super(QUEST_ID);
		addKillId(MONSTERS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("ACCEPT"))
		{
			if (canStartQuest(player))
			{
				final QuestState questState = getQuestState(player, true);
				if (!questState.isStarted() && !questState.isCompleted())
				{
					questState.startQuest();
				}
			}
		}
		else if (event.equals("COMPLETE"))
		{
			final QuestState questState = getQuestState(player, false);
			if (questState == null)
			{
				return null;
			}
			
			if (questState.isCond(QuestCondType.DONE) && !questState.isCompleted())
			{
				questState.exitQuest(false, true);
				rewardPlayer(player);
			}
			
			if (player.getQuestState("Q20031_1stTranscendentChallenge") == null)
			{
				player.sendPacket(new ExQuestDialog(20031, QuestDialogType.ACCEPT));
			}
		}
		
		return null;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final QuestState questState = getQuestState(player, false);
		if ((questState != null) && !questState.isCompleted())
		{
			if ((questState.getCount() == 0) && questState.isCond(QuestCondType.NONE))
			{
				player.sendPacket(new ExQuestDialog(QUEST_ID, QuestDialogType.START));
			}
			else if (questState.isCond(QuestCondType.DONE))
			{
				player.sendPacket(new ExQuestDialog(QUEST_ID, QuestDialogType.END));
			}
		}
		
		npc.showChatWindow(player);
		return null;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState questState = getQuestState(killer, false);
		if ((questState != null) && questState.isCond(QuestCondType.STARTED))
		{
			final NewQuest data = getQuestData();
			if (data != null)
			{
				final int goalCount = data.getGoal().getCount();
				final int currentCount = questState.getCount();
				if (currentCount < goalCount)
				{
					questState.setCount(currentCount + 1);
				}
				
				if (questState.getCount() >= goalCount)
				{
					questState.setCond(QuestCondType.DONE);
					killer.sendPacket(new ExQuestNotification(questState));
				}
			}
		}
	}
}
