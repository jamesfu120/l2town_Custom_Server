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
package quests;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestDialogType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.newquest.QuestCondType;
import org.l2jmobius.gameserver.network.serverpackets.quest.ExQuestDialog;
import org.l2jmobius.gameserver.network.serverpackets.quest.ExQuestNotification;

/**
 * Base class of the Transcendent Challenge quests (20031-20040).<br>
 * Killing the quest's specimen, or a later one of the chain, completes it.
 * @author Galagard
 */
public abstract class TranscendentChallengeQuest extends Quest
{
	private static final int[] BOSS_IDS =
	{
		23194, // Headless Knight
		23195, // Combat Dragon
		23196, // Liangma
		23197, // Sel Mahum Knight
		23198, // Turek Orc Scout
		23199, // Tailed Warrior
		23200, // Mutated Fighter
		23201, // Gorde Warrior
		23202, // Lesser Warrior
		23203, // Xilenos Spearman
		23204, // Baron's Puncher
		23205, // Xilenos Warrior
		23206, // Frosty Knight
		23207, // Fortress Praetorian
		23208, // Triol's Fanatic
		23209, // Morgos' Officer
		23210, // Morgos' Commander
		23211, // Immortal Bodyguard
		23212, // Lava Kerberos
		23213, // Lava Slayer
	};
	
	// Script names of the challenge quests 20031 to 20040, in order.
	private static final String[] NEXT_QUEST_NAMES =
	{
		"1stTranscendentChallenge",
		"2ndTranscendentChallenge",
		"3rdTranscendentChallenge",
		"4thTranscendentChallenge",
		"5thTranscendentChallenge",
		"6thTranscendentChallenge",
		"7thTranscendentChallenge",
		"8thTranscendentChallenge",
		"9thTranscendentChallenge",
		"10thTranscendentChallenge",
	};
	
	private final int _bossId;
	private final int _nextQuestId;
	
	public TranscendentChallengeQuest(int questId, int bossId, int nextQuestId)
	{
		super(questId);
		_bossId = bossId;
		_nextQuestId = nextQuestId;
		addKillId(BOSS_IDS);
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
			
			if ((_nextQuestId > 0) && (player.getQuestState("Q" + _nextQuestId + "_" + NEXT_QUEST_NAMES[_nextQuestId - 20031]) == null))
			{
				player.sendPacket(new ExQuestDialog(_nextQuestId, QuestDialogType.ACCEPT));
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
				player.sendPacket(new ExQuestDialog(getId(), QuestDialogType.START));
			}
			else if (questState.isCond(QuestCondType.DONE))
			{
				player.sendPacket(new ExQuestDialog(getId(), QuestDialogType.END));
			}
		}
		
		npc.showChatWindow(player);
		return null;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		int requiredIndex = -1;
		int killedIndex = -1;
		for (int i = 0; i < BOSS_IDS.length; i++)
		{
			if (BOSS_IDS[i] == _bossId)
			{
				requiredIndex = i;
			}
			
			if (BOSS_IDS[i] == npc.getId())
			{
				killedIndex = i;
			}
		}
		
		if ((requiredIndex != -1) && (killedIndex >= requiredIndex))
		{
			final QuestState questState = getQuestState(killer, false);
			if ((questState != null) && questState.isCond(QuestCondType.STARTED))
			{
				if (getQuestData() != null)
				{
					questState.setCount(1);
					questState.setCond(QuestCondType.DONE);
					killer.sendPacket(new ExQuestNotification(questState));
				}
			}
		}
	}
}
