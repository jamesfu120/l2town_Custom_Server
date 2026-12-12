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
package quests.Q00716_PathToBecomingALordRune;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

import quests.Q00021_HiddenTruth.Q00021_HiddenTruth;
import quests.Q00025_HidingBehindTheTruth.Q00025_HidingBehindTheTruth;

/**
 * Path to Becoming a Lord - Rune (716)
 * @author Mobius
 */
public class Q00716_PathToBecomingALordRune extends Quest
{
	// NPCs
	private static final int FREDERICK = 35509;
	private static final int AGRIPEL = 31348;
	private static final int INNOCENTIN = 31328;
	
	// Monsters
	// Every pagan in the temple counts, plus the one guard posted outside it.
	private static final int[] PAGANS = new int[(22176 - 22136) + 2];
	static
	{
		for (int i = 0; i < (PAGANS.length - 1); i++)
		{
			PAGANS[i] = 22136 + i;
		}
		
		PAGANS[PAGANS.length - 1] = 22194; // Penance Guard
	}
	
	// Misc
	private static final int RUNE_CASTLE = 8;
	private static final int RUNE_FORT = 110; // Swamp Fortress
	private static final int PAGAN_COUNT = 100;
	
	public Q00716_PathToBecomingALordRune()
	{
		super(716);
		addStartNpc(FREDERICK);
		addKillId(PAGANS);
		addTalkId(FREDERICK, AGRIPEL, INNOCENTIN);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Player castleOwner = getCastleOwner();
		if (castleOwner == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "35509-02.html":
			{
				return qs.isCreated() && (castleOwner == player) ? event : null;
			}
			case "35509-03.html":
			{
				if (!qs.isCreated() || (castleOwner != player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "31348-02.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "31348-03.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				qs.setCond(3);
				return event;
			}
			case "35509-08.html":
			{
				final QuestState lordState = getLordState(qs, castleOwner, 4);
				if (lordState == null)
				{
					return "35509-07a.html";
				}
				
				// The lord carries the quest, the confidant only runs the errands.
				lordState.set("confidant", String.valueOf(player.getObjectId()));
				lordState.setCond(5);
				qs.setState(State.STARTED);
				return event;
			}
			case "31328-02.html":
			{
				return getLordState(qs, castleOwner, 5) == null ? "31328-00a.html" : event;
			}
			case "31328-03.html":
			{
				final QuestState lordState = getLordState(qs, castleOwner, 5);
				if (lordState == null)
				{
					return "31328-00a.html";
				}
				
				lordState.setCond(6);
				return event;
			}
			case "31348-05.html":
			case "31348-06.html":
			{
				return qs.isCond(7) ? event : null;
			}
			case "31348-08.html":
			{
				// Agripel counts the dead himself before he speaks for anyone.
				if (!qs.isCond(7) || (qs.getInt("paganCount") < PAGAN_COUNT))
				{
					return null;
				}
				
				qs.setCond(8);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final Player castleOwner = getCastleOwner();
		if (castleOwner == null)
		{
			return getNoQuestMsg(player);
		}
		
		final QuestState qs = getQuestState(player, true);
		switch (npc.getId())
		{
			case FREDERICK:
			{
				return talkToFrederick(npc, player, qs, castleOwner);
			}
			case AGRIPEL:
			{
				if (qs.isCond(2))
				{
					return "31348-01.html";
				}
				
				if (qs.isCond(7))
				{
					return qs.getInt("paganCount") >= PAGAN_COUNT ? "31348-07.html" : "31348-04.html";
				}
				
				return qs.isCond(8) ? "31348-09.html" : getNoQuestMsg(player);
			}
			case INNOCENTIN:
			{
				if (!qs.isStarted() || !qs.isCond(0))
				{
					return getNoQuestMsg(player);
				}
				
				final QuestState lordState = getLordState(qs, castleOwner, 5);
				if (lordState == null)
				{
					return "31328-00a.html";
				}
				
				return lordState.getInt("confidant") == player.getObjectId() ? "31328-01.html" : "31328-00.html";
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted() || !qs.isCond(0))
		{
			return;
		}
		
		final Player castleOwner = getCastleOwner();
		if (castleOwner == null)
		{
			return;
		}
		
		// The confidant hunts, the lord keeps the tally.
		final QuestState lordState = getLordState(qs, castleOwner, 7);
		if (lordState == null)
		{
			return;
		}
		
		final int slain = lordState.getInt("paganCount");
		if (slain < PAGAN_COUNT)
		{
			lordState.set("paganCount", String.valueOf(slain + 1));
		}
	}
	
	private String talkToFrederick(Npc npc, Player player, QuestState qs, Player castleOwner)
	{
		switch (qs.getCond())
		{
			case 1:
			{
				if (!isCompleted(player, Q00025_HidingBehindTheTruth.class.getSimpleName()) || !isCompleted(player, Q00021_HiddenTruth.class.getSimpleName()))
				{
					return "35509-03.html";
				}
				
				qs.setCond(2);
				return "35509-04.html";
			}
			case 2:
			{
				return "35509-04a.html";
			}
			case 3:
			{
				qs.setCond(4);
				return "35509-05.html";
			}
			case 4:
			{
				return "35509-06.html";
			}
			case 5:
			{
				return "35509-09.html";
			}
			case 6:
			{
				qs.setCond(7);
				return "35509-10.html";
			}
			case 7:
			{
				return "35509-11.html";
			}
			case 8:
			{
				return crownLord(npc, player, qs, castleOwner);
			}
		}
		
		if (castleOwner == player)
		{
			return "35509-01.html";
		}
		
		// A clan mate can volunteer as the lord's confidant, but only face to face.
		if (getLordState(qs, castleOwner, 4) != null)
		{
			return castleOwner.calculateDistance2D(npc) <= 200 ? "35509-07.html" : "35509-07a.html";
		}
		
		if (qs.isStarted())
		{
			return "35509-00b.html";
		}
		
		qs.exitQuest(true);
		return "35509-00a.html";
	}
	
	private String crownLord(Npc npc, Player player, QuestState qs, Player castleOwner)
	{
		if (castleOwner != player)
		{
			return getNoQuestMsg(player);
		}
		
		if (CastleManager.getInstance().getCastleById(RUNE_CASTLE).getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
		{
			return "35509-13.html";
		}
		
		if (hasIndependentFort())
		{
			return "35509-14.html";
		}
		
		final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_THE_LORD_OF_THE_TOWN_OF_RUNE_MAY_THERE_BE_GLORY_IN_THE_TERRITORY_OF_RUNE);
		packet.addStringParameter(player.getName());
		npc.broadcastPacket(packet);
		qs.exitQuest(true, true);
		return "35509-12.html";
	}
	
	// The lord's own state, but only while he waits on the cond this errand answers.
	private QuestState getLordState(QuestState qs, Player castleOwner, int cond)
	{
		if (castleOwner == qs.getPlayer())
		{
			return null;
		}
		
		final QuestState lordState = castleOwner.getQuestState(getName());
		return ((lordState != null) && lordState.isCond(cond)) ? lordState : null;
	}
	
	private static boolean isCompleted(Player player, String questName)
	{
		final QuestState qs = player.getQuestState(questName);
		return (qs != null) && qs.isCompleted();
	}
	
	private static Player getCastleOwner()
	{
		final Clan owner = CastleManager.getInstance().getCastleById(RUNE_CASTLE).getOwner();
		if (owner == null)
		{
			return null;
		}
		
		final ClanMember leader = owner.getLeader();
		return leader == null ? null : leader.getPlayer();
	}
	
	// Frederick will not crown anyone while Rune's fort stands alone.
	private static boolean hasIndependentFort()
	{
		final Fort fort = FortManager.getInstance().getFortById(RUNE_FORT);
		return (fort != null) && (fort.getContractedCastleId() != RUNE_CASTLE);
	}
}
