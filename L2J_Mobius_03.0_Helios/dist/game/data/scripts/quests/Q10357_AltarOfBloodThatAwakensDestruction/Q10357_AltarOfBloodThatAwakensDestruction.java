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
package quests.Q10357_AltarOfBloodThatAwakensDestruction;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Altar of Blood that Awakens Destruction (10357)
 * @author Altur
 */
public class Q10357_AltarOfBloodThatAwakensDestruction extends Quest
{
	// NPCs
	private static final int AGENT_GEORGIO = 33515;
	private static final int ELCADIA_FIRST_FLOOR = 33474;
	private static final int ELCADIA_SECOND_FLOOR = 33475;
	
	// Monsters
	private static final int MALISS = 25876;
	private static final int ISADORA = 25877;
	
	// Items
	private static final int SYNTHETIC_COKES = 36563;
	private static final int SCROLL_ENCHANT_ARMOR_R = 17527;
	private static final int INGREDIENT_AND_HARDENER_POUCH_R = 34861;
	
	// Misc
	private static final int MIN_LEVEL = 95;
	
	public Q10357_AltarOfBloodThatAwakensDestruction()
	{
		super(10357);
		addStartNpc(AGENT_GEORGIO);
		addTalkId(AGENT_GEORGIO, ELCADIA_FIRST_FLOOR, ELCADIA_SECOND_FLOOR);
		addKillId(MALISS, ISADORA);
		addCondMinLevel(MIN_LEVEL, "ssq25_agent_dusk_q10357_04.htm");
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
			case "ssq25_agent_dusk_q10357_02.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "ssq25_agent_dusk_q10357_12.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "seal_of_silen_elcardia1_q10357_02.htm":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "ssq25_agent_dusk_q10357_09.htm":
			{
				if (qs.isCond(3))
				{
					giveItems(player, SYNTHETIC_COKES, 8);
					rewardPlayer(qs, player);
					htmltext = event;
				}
				break;
			}
			case "ssq25_agent_dusk_q10357_10.htm":
			{
				if (qs.isCond(3))
				{
					giveItems(player, SCROLL_ENCHANT_ARMOR_R, 2);
					rewardPlayer(qs, player);
					htmltext = event;
				}
				break;
			}
			case "ssq25_agent_dusk_q10357_11.htm":
			{
				if (qs.isCond(3))
				{
					giveItems(player, INGREDIENT_AND_HARDENER_POUCH_R, 2);
					rewardPlayer(qs, player);
					htmltext = event;
				}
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
		if ((qs == null) || !qs.isCond(2) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		qs.set("killed_" + npc.getId(), 1);
		if ((qs.getInt("killed_" + MALISS) > 0) && (qs.getInt("killed_" + ISADORA) > 0))
		{
			qs.setCond(3, true);
		}
		else
		{
			sendNpcLogList(player);
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(2))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>(2);
			holder.add(new NpcLogListHolder(MALISS, false, qs.getInt("killed_" + MALISS)));
			holder.add(new NpcLogListHolder(ISADORA, false, qs.getInt("killed_" + ISADORA)));
			return holder;
		}
		
		return super.getNpcLogList(player);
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
				if (npc.getId() == AGENT_GEORGIO)
				{
					htmltext = "ssq25_agent_dusk_q10357_01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case AGENT_GEORGIO:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "ssq25_agent_dusk_q10357_06.htm";
								break;
							}
							case 2:
							{
								htmltext = "ssq25_agent_dusk_q10357_07.htm";
								break;
							}
							case 3:
							{
								htmltext = "ssq25_agent_dusk_q10357_08.htm";
								break;
							}
						}
						break;
					}
					case ELCADIA_FIRST_FLOOR:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "seal_of_silen_elcardia1_q10357_01.htm";
								break;
							}
							case 2:
							{
								htmltext = "seal_of_silen_elcardia1_q10357_03.htm";
								break;
							}
							case 3:
							{
								htmltext = "seal_of_silen_elcardia1_q10357_04.htm";
								break;
							}
						}
						break;
					}
					case ELCADIA_SECOND_FLOOR:
					{
						if (qs.isCond(2))
						{
							htmltext = "seal_of_silen_elcardia2_q10357_01.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "seal_of_silen_elcardia2_q10357_02.htm";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = npc.getId() == AGENT_GEORGIO ? "ssq25_agent_dusk_q10357_05.htm" : getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	private void rewardPlayer(QuestState qs, Player player)
	{
		addExpAndSp(player, 11000000, 2640);
		qs.exitQuest(false, true);
	}
}
