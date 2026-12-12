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
package quests.Q00715_PathToBecomingALordGoddard;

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
 * Path to Becoming a Lord - Goddard (715)
 * @author Mobius
 */
public class Q00715_PathToBecomingALordGoddard extends Quest
{
	// NPC
	private static final int ALFRED = 35363;
	
	// Monsters
	private static final int WATER_SPIRIT_ASHUTAR = 25316;
	private static final int FIRE_SPIRIT_NASTRON = 25306;
	
	// Misc
	private static final int GODDARD_CASTLE = 7;
	private static final int GODDARD_FORT = 109; // Tanor Fortress
	
	public Q00715_PathToBecomingALordGoddard()
	{
		super(715);
		addStartNpc(ALFRED);
		addKillId(WATER_SPIRIT_ASHUTAR, FIRE_SPIRIT_NASTRON);
		addTalkId(ALFRED);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(GODDARD_CASTLE);
		if (getCastleOwner(castle) != player)
		{
			return null;
		}
		
		switch (event)
		{
			case "35363-02.html":
			{
				return qs.isCreated() ? event : null;
			}
			case "35363-03.html":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "35363-04a.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(3);
				return event;
			}
			case "35363-04b.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2);
				return event;
			}
			case "35363-08.html":
			{
				if (!qs.isCond(8) && !qs.isCond(9))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35363-09.html";
				}
				
				if (hasIndependentFort())
				{
					return "35363-10.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_THE_LORD_OF_THE_TOWN_OF_GODDARD_MAY_THERE_BE_GLORY_IN_THE_TERRITORY_OF_GODDARD);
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
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(GODDARD_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(talker);
		}
		
		final QuestState qs = getQuestState(talker, true);
		if (qs.isCond(1))
		{
			return "35363-03.html";
		}
		
		if (qs.isCond(2))
		{
			return "35363-05b.html";
		}
		
		if (qs.isCond(3))
		{
			return "35363-05a.html";
		}
		
		// One spirit down, Alfred names the other.
		if (qs.isCond(4))
		{
			qs.setCond(6);
			return "35363-06b.html";
		}
		
		if (qs.isCond(5))
		{
			qs.setCond(7);
			return "35363-06a.html";
		}
		
		if (qs.isCond(6))
		{
			return "35363-06b.html";
		}
		
		if (qs.isCond(7))
		{
			return "35363-06a.html";
		}
		
		if (qs.isCond(8) || qs.isCond(9))
		{
			return "35363-07.html";
		}
		
		if (!qs.isCond(0))
		{
			return getNoQuestMsg(talker);
		}
		
		if (castleOwner == talker)
		{
			return "35363-01.html";
		}
		
		qs.exitQuest(true);
		return "35363-00a.html";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if (qs == null)
		{
			return;
		}
		
		// Either spirit can be taken first, and each has its own cond on the way out.
		if (npc.getId() == FIRE_SPIRIT_NASTRON)
		{
			if (qs.isCond(2))
			{
				qs.setCond(4);
			}
			else if (qs.isCond(7))
			{
				qs.setCond(8);
			}
			
			return;
		}
		
		if (qs.isCond(3))
		{
			qs.setCond(5);
		}
		else if (qs.isCond(6))
		{
			qs.setCond(9);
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
	
	// Alfred will not crown anyone while Goddard's fort stands alone.
	private static boolean hasIndependentFort()
	{
		final Fort fort = FortManager.getInstance().getFortById(GODDARD_FORT);
		return (fort != null) && (fort.getContractedCastleId() != GODDARD_CASTLE);
	}
}
