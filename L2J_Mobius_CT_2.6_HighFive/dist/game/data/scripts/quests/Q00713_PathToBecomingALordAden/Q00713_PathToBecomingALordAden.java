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
package quests.Q00713_PathToBecomingALordAden;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

/**
 * Path to Becoming a Lord - Aden (713)
 * @author Mobius
 */
public class Q00713_PathToBecomingALordAden extends Quest
{
	// NPCs
	private static final int LOGAN = 35274;
	private static final int ORVEN = 30857;
	
	// Monsters
	private static final int[] MOBS =
	{
		20666, // Taik Orc Seeker
		20669, // Taik Orc Supply Leader
		21345, // Ketra's Head Shaman
		21371 // Varka's Head Magus
	};
	
	// Misc
	private static final int ADEN_CASTLE = 5;
	private static final int KILL_COUNT = 100;
	
	// Logan will not crown anyone while either of Aden's forts stands alone.
	private static final int[] ADEN_FORTS =
	{
		106, // Narsell Fortress
		107 // Bayou Fortress
	};
	
	public Q00713_PathToBecomingALordAden()
	{
		super(713);
		addStartNpc(LOGAN);
		addKillId(MOBS);
		addTalkId(LOGAN, ORVEN);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(ADEN_CASTLE);
		if (getCastleOwner(castle) != player)
		{
			return null;
		}
		
		switch (event)
		{
			case "35274-02.html":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30857-02.html":
			{
				return qs.isCond(1) ? event : null;
			}
			case "30857-03.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2);
				return event;
			}
			case "35274-05.html":
			{
				if (!qs.isCond(7))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35274-06.html";
				}
				
				if (hasIndependentFort())
				{
					return "35274-07.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_THE_LORD_OF_THE_TOWN_OF_ADEN_MAY_THERE_BE_GLORY_IN_THE_TERRITORY_OF_ADEN);
				packet.addStringParameter(player.getName());
				npc.broadcastPacket(packet);
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(ADEN_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(player);
		}
		
		final QuestState qs = getQuestState(player, true);
		if (npc.getId() == ORVEN)
		{
			if (qs.isCond(1))
			{
				return "30857-01.html";
			}
			
			if (qs.isCond(2))
			{
				return "30857-04.html";
			}
			
			return qs.isCond(7) ? "30857-06.html" : getNoQuestMsg(player);
		}
		
		if (qs.isCond(1))
		{
			return "35274-03.html";
		}
		
		if (qs.isCond(7))
		{
			return "35274-04.html";
		}
		
		if (!qs.isCond(0))
		{
			return getNoQuestMsg(player);
		}
		
		if (castleOwner == player)
		{
			return "35274-01.html";
		}
		
		qs.exitQuest(true);
		return "35274-00a.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(2))
		{
			return;
		}
		
		final int kills = qs.getInt("mobs") + 1;
		qs.set("mobs", String.valueOf(kills));
		if (kills >= KILL_COUNT)
		{
			qs.setCond(7);
		}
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
	
	private static boolean hasIndependentFort()
	{
		for (int fortId : ADEN_FORTS)
		{
			final Fort fort = FortManager.getInstance().getFortById(fortId);
			if ((fort != null) && (fort.getContractedCastleId() != ADEN_CASTLE))
			{
				return true;
			}
		}
		
		return false;
	}
}
