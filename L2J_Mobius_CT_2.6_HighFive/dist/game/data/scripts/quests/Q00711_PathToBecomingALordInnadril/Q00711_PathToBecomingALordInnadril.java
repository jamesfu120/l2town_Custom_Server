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
package quests.Q00711_PathToBecomingALordInnadril;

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
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

/**
 * Path to Becoming a Lord - Innadril (711)
 * @author Mobius
 */
public class Q00711_PathToBecomingALordInnadril extends Quest
{
	// NPCs
	private static final int NEURATH = 35316;
	private static final int IASON_HEINE = 30969;
	
	// Monsters
	private static final int[] MOBS =
	{
		20135, // Alligator
		20791, // Crokian Warrior
		20792, // Farhite
		20804, // Crokian Lad
		20805, // Dailaon Lad
		20806, // Crokian Lad Warrior
		20807, // Farhite Lad
		20808, // Nos Lad
		20991, // Swamp Tribe
		20992, // Swamp Alligator
		20993 // Swamp Warrior
	};
	
	// Misc
	private static final int INNADRIL_CASTLE = 6;
	private static final int INNADRIL_FORT = 108; // White Sands Fortress
	private static final int KILL_COUNT = 100;
	
	public Q00711_PathToBecomingALordInnadril()
	{
		super(711);
		addStartNpc(NEURATH);
		addKillId(MOBS);
		addTalkId(NEURATH, IASON_HEINE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(INNADRIL_CASTLE);
		final Player castleOwner = getCastleOwner(castle);
		if (castleOwner == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "35316-02.html":
			{
				return qs.isCreated() && (castleOwner == player) ? event : null;
			}
			case "35316-03.html":
			{
				if (!qs.isCreated() || (castleOwner != player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "35316-05.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2);
				return event;
			}
			case "35316-08.html":
			{
				if (!isLordAvailable(2, qs, castleOwner))
				{
					return "35316-07a.html";
				}
				
				// The lord carries the quest, the confidant only runs the errands.
				final QuestState lordState = castleOwner.getQuestState(getName());
				lordState.set("confidant", String.valueOf(player.getObjectId()));
				lordState.setCond(3);
				qs.setState(State.STARTED);
				return event;
			}
			case "30969-02.html":
			{
				return isLordAvailable(3, qs, castleOwner) ? event : "30969-00a.html";
			}
			case "30969-03.html":
			{
				if (!isLordAvailable(3, qs, castleOwner))
				{
					return "30969-00a.html";
				}
				
				castleOwner.getQuestState(getName()).setCond(4);
				return event;
			}
			case "35316-12.html":
			{
				if (!qs.isCond(6) || (castleOwner != player))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35316-13.html";
				}
				
				if (hasIndependentFort())
				{
					return "35316-14.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_THE_LORD_OF_THE_TOWN_OF_INNADRIL_MAY_THERE_BE_GLORY_IN_THE_TERRITORY_OF_INNADRIL);
				packet.addStringParameter(player.getName());
				npc.broadcastPacket(packet);
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(INNADRIL_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(talker);
		}
		
		final QuestState qs = getQuestState(talker, true);
		if (npc.getId() == IASON_HEINE)
		{
			return talkToIasonHeine(talker, qs, castleOwner);
		}
		
		return talkToNeurath(npc, talker, qs, castleOwner);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(5))
		{
			return;
		}
		
		final int kills = qs.getInt("mobs") + 1;
		qs.set("mobs", String.valueOf(kills));
		if (kills >= KILL_COUNT)
		{
			qs.setCond(6);
		}
	}
	
	private String talkToNeurath(Npc npc, Player talker, QuestState qs, Player castleOwner)
	{
		if (qs.isCond(1))
		{
			return "35316-04.html";
		}
		
		if (qs.isCond(2))
		{
			return "35316-06.html";
		}
		
		if (qs.isCond(3))
		{
			return "35316-09.html";
		}
		
		if (qs.isCond(4))
		{
			qs.setCond(5);
			return "35316-10.html";
		}
		
		if (qs.isCond(5))
		{
			return "35316-10.html";
		}
		
		if (qs.isCond(6))
		{
			return "35316-11.html";
		}
		
		if (!qs.isCond(0))
		{
			return getNoQuestMsg(talker);
		}
		
		if (castleOwner == talker)
		{
			return "35316-01.html";
		}
		
		// A clan mate can volunteer as the lord's confidant, but only face to face.
		if (isLordAvailable(2, qs, castleOwner))
		{
			return castleOwner.calculateDistance2D(npc) <= 200 ? "35316-07.html" : "35316-07a.html";
		}
		
		if (qs.isStarted())
		{
			return "35316-00b.html";
		}
		
		qs.exitQuest(true);
		return "35316-00a.html";
	}
	
	private String talkToIasonHeine(Player talker, QuestState qs, Player castleOwner)
	{
		if (!qs.isStarted() || !qs.isCond(0))
		{
			return getNoQuestMsg(talker);
		}
		
		final boolean errand = isLordAvailable(3, qs, castleOwner);
		if (!errand && !isLordAvailable(4, qs, castleOwner))
		{
			return "30969-00a.html";
		}
		
		if (castleOwner.getQuestState(getName()).getInt("confidant") != talker.getObjectId())
		{
			return "30969-00.html";
		}
		
		return errand ? "30969-01.html" : "30969-03.html";
	}
	
	private boolean isLordAvailable(int cond, QuestState qs, Player castleOwner)
	{
		final Player player = qs.getPlayer();
		if ((castleOwner == player) || (CastleManager.getInstance().getCastleById(INNADRIL_CASTLE).getOwner() != player.getClan()))
		{
			return false;
		}
		
		final QuestState lordState = castleOwner.getQuestState(getName());
		return (lordState != null) && lordState.isCond(cond);
	}
	
	private static Player getCastleOwner(Castle castle)
	{
		final Clan owner = castle.getOwner();
		if (owner == null)
		{
			return null;
		}
		
		final ClanMember leader = owner.getLeader();
		return leader == null ? null : leader.getPlayer();
	}
	
	// Neurath will not crown anyone while Innadril's fort stands alone.
	private static boolean hasIndependentFort()
	{
		final Fort fort = FortManager.getInstance().getFortById(INNADRIL_FORT);
		return (fort != null) && (fort.getContractedCastleId() != INNADRIL_CASTLE);
	}
}
