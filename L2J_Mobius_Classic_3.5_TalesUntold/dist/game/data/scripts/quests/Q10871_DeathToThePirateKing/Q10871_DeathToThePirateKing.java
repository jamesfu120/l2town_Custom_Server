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
package quests.Q10871_DeathToThePirateKing;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Death to the Pirate King! (10871)<br>
 * This branch's own {@code script/questdata.txt} carries a single live block for this id, byte- identical (only the extractor's source-file header comment differs) to the SecretOfEmpire- sourced material already on file for this quest, so there is no wrong-era contamination to correct here. That block gates the whole quest behind a one-time flag named {@code @truth_or_dare}; that symbol is not 10871's own, it is quest 10870's internal quest_name, confirmed straight from this branch's own {@code script/questdata.txt} ({@code quest_id = 10870} / {@code quest_name = [truth_or_dare]}). This branch's own unfinished stub for this same quest ({@code scripts/quests/not_done/Q10871_DeathToThePirateKing.java}) independently confirms the dependency with an {@code addCondCompletedQuest(Q10870_UnfinishedDevice...)} line. Quest 10870 is referenced by class-name string rather than by class reference because it is a separate port outside this file's own scope and is not guaranteed to exist in every build of this datapack; this branch's own delivery does include a working {@code Q10870_UnfinishedDevice} (data/scripts/quests/Q10870_UnfinishedDevice/), which exits via {@code QuestFinishType.ONE_TIME}, so {@code getQuestState(PREREQUISITE_QUEST).isCompleted()} resolves correctly once both are registered in QuestMasterHandler.<br>
 * The my_dying_event on {@code zaken} in {@code questdata.txt} is commented out and hands out q_poor_necklace (15524), an item this quest never checks for - a leftover from a recycled id, not a live path (see TRASPASO.md section 7). The actual live kill trigger lives in a sibling file the extractor does not read, this branch's own {@code script/UserQuestData.txt}: a npc_die_event on zaken (condition_target_type mpcc_all, event_range 8000) that fires while memo_state 1 is active and q_zaken_detector_fin2 is held, hands out q_blood_of_zaken (90754) and takes back exactly 1 q_zaken_detector_fin2 (90753) - not the whole stack. That atomic give/take/advance is what onKill below ports; it also matches the client's own step 1 goal ({@code goal_id={90754}}). The same file's journal_begin block auto-promotes memo_state to 2 once q_blood_of_zaken >= 1 is held, which is exactly what setCond(2) below reproduces.<br>
 * Both quest_accept sound and the cond 1-to-2 "quest_middle" sound are commented out in the retail source with a note that userquestdata plays them automatically; QuestState#startQuest and QuestState#setCond(int, boolean) do exactly that in this engine, so neither is played manually here. The finish sound is not commented out in the source (it sits outside the journal_begin/journal_end block, so the engine does not auto-play it there); exitQuest with playExitQuest=true reproduces it.<br>
 * Page 04's own "decline" button links to aegis_ain_q10871_04a.htm, which does not exist in any of the retail packs that carry this quest (Tales Untold's own pack included, nor Kamael's, nor anywhere in this branch's own datapack); the button is kept literal rather than invented a destination. All 8 own pages below are byte-identical between this branch's own retail pack and the Kamael pack, so no era drift applies to this particular quest's text.
 * @author Altur
 */
public class Q10871_DeathToThePirateKing extends Quest
{
	// NPC
	private static final int EIN = 34017;
	
	// Monster
	private static final int ZAKEN = 29022;
	
	// Items
	private static final int ZAKEN_DETECTOR = 90753; // Zaken Tracking Device
	private static final int BLOOD_OF_ZAKEN = 90754; // Zaken's Blood
	private static final int SEALED_ZAKEN_CLOAK = 21713; // Zaken's Sealed Cloak
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final int EVENT_RANGE = 8000;
	private static final long EXP_REWARD = 900000;
	private static final int SP_REWARD = 27000;
	private static final String PREREQUISITE_QUEST = "Q10870_UnfinishedDevice";
	
	public Q10871_DeathToThePirateKing()
	{
		super(10871);
		addStartNpc(EIN);
		addTalkId(EIN);
		addKillId(ZAKEN);
		registerQuestItems(ZAKEN_DETECTOR, BLOOD_OF_ZAKEN);
		setQuestNameNpcStringId(NpcStringId.LV_70_DEATH_TO_THE_PIRATE_KING);
	}
	
	private boolean isEligible(Player player)
	{
		return (player.getLevel() >= MIN_LEVEL) && player.hasQuestState(PREREQUISITE_QUEST) && player.getQuestState(PREREQUISITE_QUEST).isCompleted();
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
			case "reply_1":
			{
				if (qs.isCreated() && isEligible(player))
				{
					htmltext = "aegis_ain_q10871_03.htm";
				}
				break;
			}
			case "reply_2":
			{
				if (qs.isCreated() && isEligible(player))
				{
					htmltext = "aegis_ain_q10871_04.htm";
				}
				break;
			}
			case "accept":
			{
				if (qs.isCreated() && isEligible(player))
				{
					giveItems(player, ZAKEN_DETECTOR, 1);
					qs.startQuest();
					htmltext = "aegis_ain_q10871_05.htm";
				}
				break;
			}
			case "reply_10":
			{
				if (qs.isCond(2))
				{
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					giveItems(player, SEALED_ZAKEN_CLOAK, 1);
					takeItems(player, BLOOD_OF_ZAKEN, -1);
					qs.exitQuest(QuestFinishType.ONE_TIME, true);
					htmltext = "aegis_ain_q10871_08.htm";
				}
				break;
			}
			default:
			{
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
				htmltext = isEligible(player) ? "aegis_ain_q10871_01.htm" : "aegis_ain_q10871_02.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(1))
				{
					htmltext = "aegis_ain_q10871_06.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "aegis_ain_q10871_07.htm";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player, QuestFinishType.ONE_TIME);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, true);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !player.isInsideRadius3D(npc, EVENT_RANGE))
		{
			return;
		}
		
		giveItems(player, BLOOD_OF_ZAKEN, 1);
		takeItems(player, ZAKEN_DETECTOR, 1);
		qs.setCond(2, true);
	}
}
