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
package quests.Q00159_ProtectTheWaterSource;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Protect the Water Source (159)
 * @author xban1x, Mobius
 */
public class Q00159_ProtectTheWaterSource extends Quest
{
	// NPC
	private static final int ASTERIOS = 30154;
	
	// Monster
	private static final int PLAGUE_ZOMBIE = 27017;
	
	// Items
	private static final int PLAGUE_DUST = 1035;
	private static final int HYACINTH_CHARM = 1071;
	private static final int HYACINTH_CHARM2 = 1072;
	
	// Misc
	private static final int MIN_LEVEL = 12;
	
	public Q00159_ProtectTheWaterSource()
	{
		super(159, "Protect the Water Source");
		addStartNpc(ASTERIOS);
		addTalkId(ASTERIOS);
		addKillId(PLAGUE_ZOMBIE);
		registerQuestItems(PLAGUE_DUST, HYACINTH_CHARM, HYACINTH_CHARM2);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !event.equals("ozzy_q0310_04.htm"))
		{
			return null;
		}
		
		qs.startQuest();
		if (!hasQuestItems(player, HYACINTH_CHARM))
		{
			giveItems(player, HYACINTH_CHARM, 1);
		}
		
		return event;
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
				htmltext = (player.getRace() == Race.ELF) ? (player.getLevel() >= MIN_LEVEL ? "ozzy_q0310_03.htm" : "ozzy_q0310_02.htm") : "ozzy_q0310_00.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						if (hasQuestItems(player, HYACINTH_CHARM) && !hasQuestItems(player, PLAGUE_DUST))
						{
							htmltext = "ozzy_q0310_05.html";
						}
						break;
					}
					case 2:
					{
						if (hasQuestItems(player, HYACINTH_CHARM, PLAGUE_DUST))
						{
							takeItems(player, HYACINTH_CHARM, -1);
							takeItems(player, PLAGUE_DUST, -1);
							if (!hasQuestItems(player, HYACINTH_CHARM2))
							{
								giveItems(player, HYACINTH_CHARM2, 1);
							}
							
							qs.setCond(3, true);
							htmltext = "ozzy_q0310_06.html";
						}
						break;
					}
					case 3:
					{
						if (hasQuestItems(player, HYACINTH_CHARM2))
						{
							htmltext = "ozzy_q0310_07.html";
						}
						break;
					}
					case 4:
					{
						if (hasQuestItems(player, HYACINTH_CHARM2) && (getQuestItemsCount(player, PLAGUE_DUST) >= 5))
						{
							giveAdena(player, 18250, true);
							qs.exitQuest(false, true);
							htmltext = "ozzy_q0310_08.html";
						}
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
		if (qs == null)
		{
			return;
		}
		
		if (qs.isCond(1))
		{
			if ((getRandom(100) < 40) && hasQuestItems(killer, HYACINTH_CHARM) && !hasQuestItems(killer, PLAGUE_DUST))
			{
				giveItems(killer, PLAGUE_DUST, 1);
				qs.setCond(2, true);
			}
		}
		else if (qs.isCond(3))
		{
			long dust = getQuestItemsCount(killer, PLAGUE_DUST);
			if ((getRandom(100) < 40) && (dust < 5) && hasQuestItems(killer, HYACINTH_CHARM2))
			{
				giveItems(killer, PLAGUE_DUST, 1);
				if ((++dust) >= 5)
				{
					qs.setCond(4, true);
				}
				else
				{
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
			}
		}
	}
}
