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
package quests.Q00712_PathToBecomingALordOren;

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
 * Path to Becoming a Lord - Oren (712)
 * @author Mobius
 */
public class Q00712_PathToBecomingALordOren extends Quest
{
	// NPCs
	private static final int BRASSEUR = 35226;
	private static final int CROOP = 30676;
	private static final int MARTY = 30169;
	private static final int VALLERIA = 30176;
	
	// Monsters
	private static final int[] OEL_MAHUMS =
	{
		20575, // Oel Mahum Warrior
		20576 // Oel Mahum Witch Doctor
	};
	
	// Item
	private static final int NEBULITE_ORB = 13851;
	
	// Misc
	private static final int OREN_CASTLE = 4;
	private static final int OREN_FORT = 105; // Ivory Fortress
	private static final int ORB_COUNT = 300;
	
	public Q00712_PathToBecomingALordOren()
	{
		super(712);
		addStartNpc(BRASSEUR, MARTY);
		addKillId(OEL_MAHUMS);
		addTalkId(BRASSEUR, CROOP, MARTY, VALLERIA);
		registerQuestItems(NEBULITE_ORB);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(OREN_CASTLE);
		final Player castleOwner = getCastleOwner(castle);
		if (castleOwner == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "35226-02.html":
			{
				return qs.isCreated() && (castleOwner == player) ? event : null;
			}
			case "35226-03.html":
			{
				if (!qs.isCreated() || (castleOwner != player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30676-02.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "30676-03.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				qs.setCond(3);
				return event;
			}
			case "30169-02.html":
			{
				if (!isLordAvailable(3, qs, castleOwner))
				{
					return null;
				}
				
				// Marty sends the volunteer on to Valleria, so he keeps a state of his own.
				castleOwner.getQuestState(getName()).setCond(4);
				qs.setState(State.STARTED);
				return event;
			}
			case "30176-02.html":
			{
				if (!isLordAvailable(4, qs, castleOwner))
				{
					return null;
				}
				
				castleOwner.getQuestState(getName()).setCond(5);
				qs.exitQuest(true);
				return event;
			}
			case "30676-05.html":
			{
				if (!qs.isCond(5))
				{
					return null;
				}
				
				qs.setCond(6);
				return event;
			}
			case "30676-07.html":
			{
				if (!qs.isCond(7) || (getQuestItemsCount(player, NEBULITE_ORB) < ORB_COUNT))
				{
					return null;
				}
				
				takeItems(player, NEBULITE_ORB, -1);
				qs.setCond(8);
				return event;
			}
			case "35226-06.html":
			{
				if (!qs.isCond(8) || (castleOwner != player))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35226-07.html";
				}
				
				if (hasIndependentFort())
				{
					return "35226-08.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_THE_LORD_OF_THE_TOWN_OF_OREN_MAY_THERE_BE_GLORY_IN_THE_TERRITORY_OF_OREN);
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
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(OREN_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(talker);
		}
		
		final QuestState qs = getQuestState(talker, true);
		switch (npc.getId())
		{
			case BRASSEUR:
			{
				return talkToBrasseur(talker, qs, castleOwner);
			}
			case CROOP:
			{
				return talkToCroop(talker, qs);
			}
			case MARTY:
			{
				if (!qs.isCond(0))
				{
					return getNoQuestMsg(talker);
				}
				
				return isLordAvailable(3, qs, castleOwner) ? "30169-01.html" : "30169-00.html";
			}
			case VALLERIA:
			{
				return qs.isStarted() && isLordAvailable(4, qs, castleOwner) ? "30176-01.html" : getNoQuestMsg(talker);
			}
		}
		
		return getNoQuestMsg(talker);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(6) || (getQuestItemsCount(killer, NEBULITE_ORB) >= ORB_COUNT))
		{
			return;
		}
		
		giveItems(killer, NEBULITE_ORB, 1);
		if (getQuestItemsCount(killer, NEBULITE_ORB) >= ORB_COUNT)
		{
			qs.setCond(7);
		}
	}
	
	private String talkToBrasseur(Player talker, QuestState qs, Player castleOwner)
	{
		if (qs.isCond(1))
		{
			qs.setCond(2);
			return "35226-04.html";
		}
		
		if (qs.isCond(2))
		{
			return "35226-04.html";
		}
		
		if (qs.isCond(8))
		{
			return "35226-05.html";
		}
		
		if (!qs.isCond(0))
		{
			return getNoQuestMsg(talker);
		}
		
		if (castleOwner == talker)
		{
			return "35226-01.html";
		}
		
		// A volunteer sent on by Marty keeps his own marker.
		if (qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		qs.exitQuest(true);
		return "35226-00a.html";
	}
	
	private String talkToCroop(Player talker, QuestState qs)
	{
		if (qs.isCond(2))
		{
			return "30676-01.html";
		}
		
		if (qs.isCond(3) || qs.isCond(4))
		{
			return "30676-03.html";
		}
		
		if (qs.isCond(5))
		{
			return "30676-04.html";
		}
		
		if (qs.isCond(6))
		{
			return "30676-05.html";
		}
		
		if (qs.isCond(7))
		{
			return "30676-06.html";
		}
		
		return qs.isCond(8) ? "30676-08.html" : getNoQuestMsg(talker);
	}
	
	private boolean isLordAvailable(int cond, QuestState qs, Player castleOwner)
	{
		final Player player = qs.getPlayer();
		if ((castleOwner == player) || (CastleManager.getInstance().getCastleById(OREN_CASTLE).getOwner() != player.getClan()))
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
	
	// Brasseur will not crown anyone while Oren's fort stands alone.
	private static boolean hasIndependentFort()
	{
		final Fort fort = FortManager.getInstance().getFortById(OREN_FORT);
		return (fort != null) && (fort.getContractedCastleId() != OREN_CASTLE);
	}
}
