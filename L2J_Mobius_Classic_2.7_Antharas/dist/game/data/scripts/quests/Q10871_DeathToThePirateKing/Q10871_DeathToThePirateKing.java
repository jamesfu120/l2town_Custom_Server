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
 * The retail block (soe/questdata.txt, shared verbatim by this branch - confirmed by material_any.py, both {@code off_10871_block.txt} extractions carry the identical {@code fuente: soe/questdata.txt} line) gates the whole quest behind a one-time flag named {@code @truth_or_dare}. That symbol is not quest 10871's own; it is quest 10870's internal quest_name, confirmed by this branch's own unfinished stub for this same quest ({@code scripts/quests/not_done/Q10871_DeathToThePirateKing.java}) and by this branch's own already-ported {@code Q10870_UnfinishedDevice}, and by page 02 below, whose retail text names the prerequisite "Truth or Dare" even though the quest carrying that flag is titled "Unfinished Device" in this branch's client - an in-universe naming drift kept as-is, not silently corrected, since the dialogue is quoted, not paraphrased. Quest 10870 is referenced by class-name string rather than by class reference because it is outside this port's scope and is not guaranteed to exist in every build of this datapack.<br>
 * The my_dying_event on {@code zaken} in questdata.txt is commented out and hands out q_poor_necklace (15524, cited from the retail block only - this branch's own {@code data/stats/items/} carries no 15500-15599 range file at all, so the id is documented, not used), an item this quest never checks for - a leftover from a recycled id, not a live path (see TRASPASO.md section 7). The actual live kill trigger lives in a sibling file the extractor does not read, {@code soe/script/UserQuestData.txt}: a npc_die_event on zaken (mpcc_all, event_range 8000) that fires while cond 1 is active, hands out q_blood_of_zaken (90754) and takes back q_zaken_detector_fin2 (90753). That atomic give/take/advance is what onKill below ports; it also matches this branch's own client step 1 goal ({@code goal_id=
 * {90754}}, client_Classic_2.7_Antharas_10871.txt).<br>
 * Both quest_accept sound and the cond 1-to-2 "quest_middle" sound are commented out in the retail source with a note that userquestdata plays them automatically; QuestState#startQuest and QuestState#setCond(int, boolean) do exactly that in this engine, so neither is played manually here. The finish sound is not commented out in the source (it sits outside the journal_begin/journal_end block, so the engine does not auto-play it there); exitQuest with playExitQuest=true reproduces it.<br>
 * Page 04's own "decline" button links to aegis_ain_q10871_04a.htm, which does not exist in any retail pack that carries this quest; the button is kept literal rather than invented a destination.<br>
 * All npc/item ids below re-verified directly against this branch's own {@code C:\l2x\Classic_2.7_Antharas\data\stats\}: npc 34017 (Eigis Ein, npcs/34000-34099.xml), npc 29022 (Zaken, npcs/29000-29099.xml), item 90753 and 90754 (items/90700-90799.xml), item 21713 (items/21700-21799.xml). {@code NpcStringId.LV_70_DEATH_TO_THE_PIRATE_KING} confirmed present in this branch's own NpcStringId.java.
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
