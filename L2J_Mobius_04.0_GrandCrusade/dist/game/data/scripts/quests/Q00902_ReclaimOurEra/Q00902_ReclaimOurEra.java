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
package quests.Q00902_ReclaimOurEra;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Reclaim Our Era (902)
 * @author Mobius
 */
public class Q00902_ReclaimOurEra extends Quest
{
	// Npc
	private static final int MATHIAS = 31340;
	
	// Items
	private static final int SHATTERED_BONES = 21997;
	private static final int CANNIBALISTIC_STAKATO_LDR_CLAW = 21998;
	private static final int ANAIS_SCROLL = 21999;
	private static final int PROOF_OF_CHALLENGE = 21750;
	
	// Monsters
	// Mathias sets one of three hunts, and only the raid he named leaves a trophy.
	private static final Map<Integer, int[]> RAIDS = new HashMap<>();
	static
	{
		RAIDS.put(25309, new int[]
		{
			SHATTERED_BONES,
			2
		}); // Varka's Hero Shadith
		// RAIDS.put(25312, new int[]
		// {
		// SHATTERED_BONES,
		// 2
		// }); // Varka's Commander Mos
		// RAIDS.put(25315, new int[]
		// {
		// SHATTERED_BONES,
		// 2
		// }); // Varka's Chief Horus
		RAIDS.put(25299, new int[]
		{
			SHATTERED_BONES,
			2
		}); // Ketra's Hero Hekaton
		// RAIDS.put(25302, new int[]
		// {
		// SHATTERED_BONES,
		// 2
		// }); // Ketra's Commander Tayr
		// RAIDS.put(25305, new int[]
		// {
		// SHATTERED_BONES,
		// 2
		// }); // Ketra's Chief Brakki
		RAIDS.put(25667, new int[]
		{
			CANNIBALISTIC_STAKATO_LDR_CLAW,
			3
		}); // Cannibalistic Stakato Chief
		RAIDS.put(25668, new int[]
		{
			CANNIBALISTIC_STAKATO_LDR_CLAW,
			3
		}); // Cannibalistic Stakato Chief
		RAIDS.put(25669, new int[]
		{
			CANNIBALISTIC_STAKATO_LDR_CLAW,
			3
		}); // Cannibalistic Stakato Chief
		RAIDS.put(25670, new int[]
		{
			CANNIBALISTIC_STAKATO_LDR_CLAW,
			3
		}); // Cannibalistic Stakato Chief
		RAIDS.put(25701, new int[]
		{
			ANAIS_SCROLL,
			4
		}); // Anais - Master of Splendor
	}
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	public Q00902_ReclaimOurEra()
	{
		super(902);
		addStartNpc(MATHIAS);
		addTalkId(MATHIAS);
		addKillId(RAIDS.keySet());
		registerQuestItems(SHATTERED_BONES, CANNIBALISTIC_STAKATO_LDR_CLAW, ANAIS_SCROLL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "31340-04.htm":
			{
				return qs.isCreated() ? event : null;
			}
			case "31340-05.html":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "31340-06.html":
			{
				return chooseHunt(qs, 2, event);
			}
			case "31340-07.html":
			{
				return chooseHunt(qs, 3, event);
			}
			case "31340-08.html":
			{
				return chooseHunt(qs, 4, event);
			}
			case "31340-10.html":
			{
				return qs.isCond(1) ? event : null;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted())
		{
			if (!qs.isNowAvailable())
			{
				return "31340-02.htm";
			}
			
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated())
		{
			return player.getLevel() >= MIN_LEVEL ? "31340-01.htm" : "31340-03.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		switch (qs.getCond())
		{
			case 1:
			{
				return "31340-09.html";
			}
			case 2:
			{
				return "31340-11.html";
			}
			case 3:
			{
				return "31340-12.html";
			}
			case 4:
			{
				return "31340-13.html";
			}
			case 5:
			{
				return payTrophy(qs, player);
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int[] drop = RAIDS.get(npc.getId());
		final Party party = killer.getParty();
		if (party == null)
		{
			giveTrophy(npc, killer, drop);
			return;
		}
		
		for (Player member : party.getMembers())
		{
			giveTrophy(npc, member, drop);
		}
	}
	
	private void giveTrophy(Npc npc, Player player, int[] drop)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(drop[1]) || hasQuestItems(player, drop[0]) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, true))
		{
			return;
		}
		
		giveItems(player, drop[0], 1);
		qs.setCond(5, true);
	}
	
	private String chooseHunt(QuestState qs, int cond, String page)
	{
		if (!qs.isCond(1))
		{
			return null;
		}
		
		qs.setCond(cond, true);
		return page;
	}
	
	private String payTrophy(QuestState qs, Player player)
	{
		if (hasQuestItems(player, SHATTERED_BONES))
		{
			giveItems(player, PROOF_OF_CHALLENGE, 1);
			giveAdena(player, 134038, true);
		}
		else if (hasQuestItems(player, CANNIBALISTIC_STAKATO_LDR_CLAW))
		{
			giveItems(player, PROOF_OF_CHALLENGE, 3);
			giveAdena(player, 210119, true);
		}
		else if (hasQuestItems(player, ANAIS_SCROLL))
		{
			giveItems(player, PROOF_OF_CHALLENGE, 3);
			giveAdena(player, 348155, true);
		}
		else
		{
			// The trophy is gone, so there is nothing to trade and nothing to close.
			return getNoQuestMsg(player);
		}
		
		qs.exitQuest(QuestFinishType.DAILY, true);
		return "31340-14.html";
	}
}
