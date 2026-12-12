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
package quests.Q10506_DianasRequest;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Diana's Request (10506)
 * @author Altur
 */
public class Q10506_DianasRequest extends Quest
{
	// NPC
	private static final int DIANA = 8625;
	
	// Monsters
	private static final int DEMON_KNIGHT = 23054; // Tower of Insolence
	private static final int HOMUNCULUS = 21303; // Wall of Argos
	private static final int SPIKED_STAKATO_SORCERER = 22623; // Stakato Nest
	
	// Items
	private static final int EARRING_OF_DIANA = 27531;
	private static final int RING_OF_DIANA = 27532;
	private static final int NECKLACE_OF_DIANA = 27533;
	private static final int RECOMMENDATION_OF_DIANA = 27534;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	public Q10506_DianasRequest()
	{
		super(10506);
		addStartNpc(DIANA);
		addTalkId(DIANA);
		addKillId(DEMON_KNIGHT, HOMUNCULUS, SPIKED_STAKATO_SORCERER);
		addCondMinLevel(MIN_LEVEL, "ev_missmr_diana_q10506_02.htm");
		registerQuestItems(EARRING_OF_DIANA, RING_OF_DIANA, NECKLACE_OF_DIANA);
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
			case "ev_missmr_diana_q10506_03.htm":
			case "ev_missmr_diana_q10506_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "ev_missmr_diana_q10506_05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "ev_missmr_diana_q10506_10.htm":
			{
				if (!qs.isCond(4))
				{
					break;
				}
				
				giveItems(player, RECOMMENDATION_OF_DIANA, 1);
				qs.exitQuest(false, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		switch (npc.getId())
		{
			case DEMON_KNIGHT:
			{
				final QuestState qs = getRandomPartyMemberState(killer, 1, 3, npc);
				if (qs != null)
				{
					giveItems(qs.getPlayer(), EARRING_OF_DIANA, 1);
					qs.setCond(2, true);
				}
				break;
			}
			case HOMUNCULUS:
			{
				final QuestState qs = getRandomPartyMemberState(killer, 2, 3, npc);
				if (qs != null)
				{
					giveItems(qs.getPlayer(), RING_OF_DIANA, 1);
					qs.setCond(3, true);
				}
				break;
			}
			case SPIKED_STAKATO_SORCERER:
			{
				final QuestState qs = getRandomPartyMemberState(killer, 3, 3, npc);
				if (qs != null)
				{
					giveItems(qs.getPlayer(), NECKLACE_OF_DIANA, 1);
					qs.setCond(4, true);
				}
				break;
			}
		}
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
				htmltext = "ev_missmr_diana_q10506_01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "ev_missmr_diana_q10506_06.htm";
						break;
					}
					case 2:
					{
						htmltext = "ev_missmr_diana_q10506_07.htm";
						break;
					}
					case 3:
					{
						htmltext = "ev_missmr_diana_q10506_08.htm";
						break;
					}
					case 4:
					{
						htmltext = "ev_missmr_diana_q10506_09.htm";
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
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(4))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>(1);
			holder.add(new NpcLogListHolder(NpcStringId.TALK_TO_DIANA.getId(), true, 0));
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
