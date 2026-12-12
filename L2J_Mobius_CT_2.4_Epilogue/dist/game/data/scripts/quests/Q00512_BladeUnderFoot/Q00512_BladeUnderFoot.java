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
package quests.Q00512_BladeUnderFoot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Blade Under Foot (512)
 * @author Mobius
 */
public class Q00512_BladeUnderFoot extends Quest
{
	// NPCs
	private static final int[] WARDEN =
	{
		36403, // Gludio
		36404, // Dion
		36405, // Giran
		36406, // Oren
		36407, // Aden
		36408, // Innadril
		36409, // Goddard
		36410, // Rune
		36411, // Schuttgart
	};
	
	// Misc
	private static final int MIN_LEVEL = 70;
	
	// Item
	private static final int FRAGMENT_OF_THE_DUNGEON_LEADER_MARK = 9798;
	
	// Reward
	private static final int KNIGHTS_EPAULETTE = 9912;
	
	// Raid Bosses: the solo fragment amount, then the pool a party shares.
	private static final Map<Integer, int[]> RAID_BOSSES = new HashMap<>();
	static
	{
		RAID_BOSSES.put(25563, new int[]
		{
			175,
			1443
		}); // Beautiful Atrielle
		RAID_BOSSES.put(25566, new int[]
		{
			176,
			1447
		}); // Nagen the Tomboy
		RAID_BOSSES.put(25569, new int[]
		{
			177,
			1450
		}); // Jax the Destroyer
	}
	
	public Q00512_BladeUnderFoot()
	{
		super(512, "Awl Under Foot");
		addStartNpc(WARDEN);
		addTalkId(WARDEN);
		addKillId(RAID_BOSSES.keySet());
		registerQuestItems(FRAGMENT_OF_THE_DUNGEON_LEADER_MARK);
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
			case "36403-02.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				if (!ownsThisCastle(npc, player))
				{
					htmltext = "36403-03.htm";
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "36403-04.html":
			case "36403-05.html":
			case "36403-06.html":
			case "36403-07.html":
			case "36403-10.html":
			{
				htmltext = event;
				break;
			}
			case "36403-11.html":
			{
				qs.exitQuest(true, true);
				htmltext = event;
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
		if (qs.isCreated())
		{
			if (player.getLevel() >= MIN_LEVEL)
			{
				htmltext = ownsThisCastle(npc, player) ? "36403-01.htm" : "36403-03.htm";
			}
			else
			{
				htmltext = "36403-08.htm";
			}
		}
		else if (qs.isStarted())
		{
			if (hasQuestItems(player, FRAGMENT_OF_THE_DUNGEON_LEADER_MARK))
			{
				giveItems(player, KNIGHTS_EPAULETTE, getQuestItemsCount(player, FRAGMENT_OF_THE_DUNGEON_LEADER_MARK));
				takeItems(player, FRAGMENT_OF_THE_DUNGEON_LEADER_MARK, -1);
				htmltext = "36403-09.html";
			}
			else
			{
				htmltext = "36403-12.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final int[] marks = RAID_BOSSES.get(npc.getId());
		final Party party = player.getParty();
		if (party == null)
		{
			giveItems(player, FRAGMENT_OF_THE_DUNGEON_LEADER_MARK, marks[0]);
			playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
			return;
		}
		
		// Retail shares the pool between the members that carry the quest, not the whole party.
		final List<Player> members = party.getMembers();
		int questing = 0;
		for (Player member : members)
		{
			final QuestState memberQs = getQuestState(member, false);
			if ((memberQs != null) && memberQs.isStarted())
			{
				questing++;
			}
		}
		
		// The killer is started and is one of the members, so the divisor is never zero.
		final int itemCount = marks[1] / questing;
		for (Player member : members)
		{
			final QuestState memberQs = getQuestState(member, false);
			if ((memberQs != null) && memberQs.isStarted() && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, member, false))
			{
				giveItems(member, FRAGMENT_OF_THE_DUNGEON_LEADER_MARK, itemCount);
				playSound(member, QuestSound.ITEMSOUND_QUEST_MIDDLE);
			}
		}
	}
	
	/**
	 * @param npc the warden that was talked to
	 * @param player the talking player
	 * @return {@code true} when the player is the lord of this castle or belongs to the clan that owns it
	 */
	private static boolean ownsThisCastle(Npc npc, Player player)
	{
		if (npc.isMyLord(player))
		{
			return true;
		}
		
		final Clan clan = player.getClan();
		if (clan == null)
		{
			return false;
		}
		
		final int castleId = clan.getCastleId();
		return (castleId > 0) && (castleId == npc.getCastle().getResidenceId());
	}
}
