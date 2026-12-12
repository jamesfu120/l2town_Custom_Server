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
package quests.Q10673_ValentinesDayLucysReply;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Valentine's Day, Lucy's Reply (10673)
 * @author Altur
 */
public class Q10673_ValentinesDayLucysReply extends Quest
{
	// NPCs
	private static final int LUCY = 34511; // Kindhearted Lucy, confirmed start npc: client_07.0_PreludeOfWar_10673.txt and the branch's own quests/not_done/Q10673_ValentinesDayLucysReply.java stub
	private static final int ROK = 34512; // Caring Rok, not spelled out as a numeric id anywhere in off_10673_block_POW.txt (only the symbol ev_2019_valentine_rok); identified from stats/npcs/34500-34599.xml:233 ("Caring Rok"), the entry directly after LUCY (34511) at :214, the same adjacency the branch already uses for the 2018 Christmas pair Lucy/Rok (34506/34507)
	
	// Items
	private static final int CHOCOLATE_BOX_PAPER = 80844; // Lucy's Valentine's Chocolate Box -- stats/items/80800-80899.xml:656, default_action START_QUEST, the paper the player double-clicks to begin (not a quest_items entry in off_10673_block_POW.txt: it is consumed on start, not carried)
	private static final int CHOCOLATE_BOX = 80845; // Lucy's Valentine's Chocolate Box -- stats/items/80800-80899.xml:669, quest item carried while looking for Rok (block symbol ev_2019_valentine_chocolate_lucy2)
	private static final int LETTER = 80846; // Lucy's Opened Letter -- stats/items/80800-80899.xml:679, quest item (block symbol ev_2019_valentine_letter)
	private static final int RETURN_PRESENT = 80847; // Lucy's Return Present -- stats/items/80800-80899.xml:691, final reward (block symbol ev_2019_valentine_box), also the reward id client_07.0_PreludeOfWar_10673.txt gives for both journal steps
	
	// Misc
	private static final int MIN_LEVEL = 100; // off_10673_block_POW.txt: "talker.level>=100"; client_07.0_PreludeOfWar_10673.txt: "level 100-0"
	
	public Q10673_ValentinesDayLucysReply()
	{
		super(10673);
		addItemTalkId(CHOCOLATE_BOX_PAPER);
		addTalkId(LUCY, ROK);
		registerQuestItems(CHOCOLATE_BOX, LETTER);
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		
		if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
			takeItems(player, CHOCOLATE_BOX_PAPER, 1);
			giveItems(player, CHOCOLATE_BOX, 1);
			giveItems(player, LETTER, 1);
			htmltext = "ev_2019_valentine_lucy_q10673_01.htm";
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		
		if (npc.getId() == LUCY)
		{
			if (qs.isCompleted())
			{
				htmltext = "q_flag_onetime.htm";
			}
			else if (qs.isStarted() && qs.isMemoState(0))
			{
				htmltext = "ev_2019_valentine_lucy_q10673_01.htm";
			}
			else if (qs.isStarted() && qs.isMemoState(2))
			{
				htmltext = "ev_2019_valentine_lucy_q10673_02.htm";
			}
		}
		else if (npc.getId() == ROK)
		{
			if (qs.isStarted() && qs.isMemoState(0) && (player.getLevel() >= MIN_LEVEL) && (getQuestItemsCount(player, CHOCOLATE_BOX) >= 1) && (getQuestItemsCount(player, LETTER) >= 1))
			{
				htmltext = "ev_2019_valentine_rok_q10673_01.htm";
			}
			else if (qs.isStarted() && qs.isMemoState(2))
			{
				htmltext = "ev_2019_valentine_rok_q10673_03.htm";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String htmltext = event;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		// reply == 1 on ev_2019_valentine_rok_q10673_01.htm (off_10673_block.txt lines 94-114): hand the chocolate box and the letter to Rok.
		// SoundEffect(talker, "ItemSound.quest_middle") at block line 109 is played explicitly below: setMemoState(2) alone plays no sound (QuestState.java:582-590).
		if (event.equals("ev_2019_valentine_rok_q10673_02.htm"))
		{
			if (!qs.isStarted() || !qs.isMemoState(0))
			{
				return null;
			}
			
			takeItems(player, LETTER, -1);
			takeItems(player, CHOCOLATE_BOX, -1);
			qs.setMemoState(2);
			playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		}
		
		// reply == 10 on ev_2019_valentine_lucy_q10673_02.htm (off_10673_block.txt lines 44-67): claim the reward and close out the quest.
		// The retail tick-guard (line 53, GetCurrentTick() != quest_last_reward_time) is not ported: exitQuest(ONE_TIME) below moves the QuestState to COMPLETED immediately.
		// A near-simultaneous second click already fails isMemoState(2)/isStarted() on its own (_fhtml_pattern_guide.md section 2.2).
		else if (event.equals("ev_2019_valentine_lucy_q10673_03.htm"))
		{
			if (!qs.isStarted() || !qs.isMemoState(2) || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			giveItems(player, RETURN_PRESENT, 1);
			qs.exitQuest(QuestFinishType.ONE_TIME, true);
		}
		
		return htmltext;
	}
}
