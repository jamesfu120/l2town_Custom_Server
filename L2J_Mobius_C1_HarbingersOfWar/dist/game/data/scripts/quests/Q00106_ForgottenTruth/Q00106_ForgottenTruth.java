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
package quests.Q00106_ForgottenTruth;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Forgotten Truth (106)
 * @author Mobius
 */
public class Q00106_ForgottenTruth extends Quest
{
	// NPCs
	private static final int THIFIELL = 30358;
	private static final int KARTIA = 30133;
	
	// Monster
	private static final int TUMRAN_ORC_BRIGAND = 27070;
	
	// Items
	private static final int ONYX_TALISMAN_1 = 984;
	private static final int ONYX_TALISMAN_2 = 985;
	private static final int ANCIENT_SCROLL = 986;
	private static final int ANCIENT_CLAY_TABLET = 987;
	private static final int KARTIA_TRANSLATION = 988;
	
	// Reward
	private static final int ELDRITCH_DAGGER = 989;
	
	// Misc
	private static final int MIN_LEVEL = 10;
	
	public Q00106_ForgottenTruth()
	{
		super(106, "Forgotten Truth");
		registerQuestItems(ONYX_TALISMAN_1, ONYX_TALISMAN_2, ANCIENT_SCROLL, ANCIENT_CLAY_TABLET, KARTIA_TRANSLATION);
		addStartNpc(THIFIELL);
		addTalkId(THIFIELL, KARTIA);
		addKillId(TUMRAN_ORC_BRIGAND);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("30358-04.htm"))
		{
			return event;
		}
		
		if (!event.equals("30358-05.htm") || !qs.isCreated() || (player.getRace() != Race.DARK_ELF) || (player.getLevel() < MIN_LEVEL))
		{
			return null;
		}
		
		qs.startQuest();
		giveItems(player, ONYX_TALISMAN_1, 1);
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (player.getRace() != Race.DARK_ELF)
				{
					htmltext = "30358-00.htm";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "30358-02.htm";
				}
				else
				{
					htmltext = "30358-03.htm";
				}
				break;
			}
			case State.STARTED:
			{
				// Retail reads the carried items rather than the journal step, in this exact order.
				if (npc.getId() == THIFIELL)
				{
					if (hasQuestItems(player, KARTIA_TRANSLATION))
					{
						htmltext = "30358-07.htm";
						takeItems(player, KARTIA_TRANSLATION, -1);
						giveItems(player, ELDRITCH_DAGGER, 1);
						qs.exitQuest(false, true);
					}
					else if (hasAtLeastOneQuestItem(player, ONYX_TALISMAN_1, ONYX_TALISMAN_2))
					{
						htmltext = "30358-06.htm";
					}
				}
				else
				{
					if (hasQuestItems(player, ONYX_TALISMAN_1))
					{
						htmltext = "30133-01.htm";
						qs.setCond(2, true);
						takeItems(player, ONYX_TALISMAN_1, -1);
						giveItems(player, ONYX_TALISMAN_2, 1);
					}
					else if (hasQuestItems(player, ANCIENT_SCROLL, ANCIENT_CLAY_TABLET))
					{
						htmltext = "30133-03.htm";
						qs.setCond(4, true);
						takeItems(player, ONYX_TALISMAN_2, -1);
						takeItems(player, ANCIENT_SCROLL, -1);
						takeItems(player, ANCIENT_CLAY_TABLET, -1);
						giveItems(player, KARTIA_TRANSLATION, 1);
					}
					else if (hasQuestItems(player, ONYX_TALISMAN_2))
					{
						htmltext = "30133-02.htm";
					}
					else if (hasQuestItems(player, KARTIA_TRANSLATION))
					{
						htmltext = "30133-04.htm";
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
		if ((qs == null) || !qs.isStarted() || !hasQuestItems(killer, ONYX_TALISMAN_2) || (getRandom(100) >= 20))
		{
			return;
		}
		
		if (!hasQuestItems(killer, ANCIENT_SCROLL))
		{
			giveItems(killer, ANCIENT_SCROLL, 1);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		}
		else if (!hasQuestItems(killer, ANCIENT_CLAY_TABLET))
		{
			giveItems(killer, ANCIENT_CLAY_TABLET, 1);
			qs.setCond(3, true);
		}
	}
}
