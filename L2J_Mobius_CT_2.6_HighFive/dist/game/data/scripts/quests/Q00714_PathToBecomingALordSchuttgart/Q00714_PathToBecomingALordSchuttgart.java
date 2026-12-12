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
package quests.Q00714_PathToBecomingALordSchuttgart;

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

import quests.Q00114_ResurrectionOfAnOldManager.Q00114_ResurrectionOfAnOldManager;
import quests.Q00120_PavelsLastResearch.Q00120_PavelsLastResearch;
import quests.Q00121_PavelTheGiant.Q00121_PavelTheGiant;

/**
 * Path to Becoming a Lord - Schuttgart (714)
 * @author Mobius
 */
public class Q00714_PathToBecomingALordSchuttgart extends Quest
{
	// NPCs
	private static final int AUGUST = 35555;
	private static final int NEWYEAR = 31961;
	private static final int YASHENI = 31958;
	
	// Monsters
	private static final int[] MOBS =
	{
		22809, // Guard Golem
		22810, // Micro Scout Golem
		22811, // Great Chaos Golem
		22812 // Boom Golem
	};
	
	// Item
	private static final int GOLEM_SHARD_PIECE = 17162;
	
	// Misc
	private static final int SCHUTTGART_CASTLE = 9;
	private static final int SCHUTTGART_FORT = 111; // Cloud Mountain Fortress
	private static final int SHARD_COUNT = 300;
	
	public Q00714_PathToBecomingALordSchuttgart()
	{
		super(714);
		addStartNpc(AUGUST);
		addTalkId(AUGUST, NEWYEAR, YASHENI);
		addKillId(MOBS);
		registerQuestItems(GOLEM_SHARD_PIECE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(SCHUTTGART_CASTLE);
		if (getCastleOwner(castle) != player)
		{
			return null;
		}
		
		switch (event)
		{
			case "35555-02.html":
			{
				return qs.isCreated() ? event : null;
			}
			case "35555-03.html":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "35555-05.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2);
				return event;
			}
			case "31961-02.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "31961-03.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				qs.setCond(3);
				return event;
			}
			case "31958-02.html":
			{
				if (!qs.isCond(4))
				{
					return null;
				}
				
				qs.setCond(5);
				return event;
			}
			case "35555-08.html":
			{
				if (!qs.isCond(7))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35555-09.html";
				}
				
				if (hasIndependentFort())
				{
					return "35555-10.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_THE_LORD_OF_THE_TOWN_OF_SCHUTTGART_MAY_THERE_BE_GLORY_IN_THE_TERRITORY_OF_SCHUTTGART);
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
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(SCHUTTGART_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(player);
		}
		
		final QuestState qs = getQuestState(player, true);
		switch (npc.getId())
		{
			case AUGUST:
			{
				return talkToAugust(player, qs, castleOwner);
			}
			case NEWYEAR:
			{
				if (qs.isCond(2))
				{
					return "31961-01.html";
				}
				
				return qs.isCond(3) ? checkPavelChain(player, qs) : getNoQuestMsg(player);
			}
			case YASHENI:
			{
				return talkToYasheni(player, qs);
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(5) || (getQuestItemsCount(killer, GOLEM_SHARD_PIECE) >= SHARD_COUNT))
		{
			return;
		}
		
		giveItems(killer, GOLEM_SHARD_PIECE, 1);
		if (getQuestItemsCount(killer, GOLEM_SHARD_PIECE) >= SHARD_COUNT)
		{
			qs.setCond(6);
		}
	}
	
	private String talkToAugust(Player player, QuestState qs, Player castleOwner)
	{
		if (qs.isCond(1))
		{
			return "35555-04.html";
		}
		
		if (qs.isCond(2))
		{
			return "35555-06.html";
		}
		
		if (qs.isCond(7))
		{
			return "35555-07.html";
		}
		
		if (!qs.isCond(0))
		{
			return getNoQuestMsg(player);
		}
		
		if (castleOwner == player)
		{
			return "35555-01.html";
		}
		
		qs.exitQuest(true);
		return "35555-00a.html";
	}
	
	private String talkToYasheni(Player player, QuestState qs)
	{
		if (qs.isCond(4))
		{
			return "31958-01.html";
		}
		
		if (qs.isCond(5))
		{
			return "31958-03.html";
		}
		
		if (!qs.isCond(6) || (getQuestItemsCount(player, GOLEM_SHARD_PIECE) < SHARD_COUNT))
		{
			return getNoQuestMsg(player);
		}
		
		takeItems(player, GOLEM_SHARD_PIECE, -1);
		qs.setCond(7);
		return "31958-04.html";
	}
	
	// Newyear wants the whole Pavel story finished before he speaks for anyone.
	private String checkPavelChain(Player player, QuestState qs)
	{
		if (!isCompleted(player, Q00121_PavelTheGiant.class.getSimpleName()))
		{
			return "31961-04c.html";
		}
		
		if (!isCompleted(player, Q00114_ResurrectionOfAnOldManager.class.getSimpleName()))
		{
			return "31961-04b.html";
		}
		
		if (!isCompleted(player, Q00120_PavelsLastResearch.class.getSimpleName()))
		{
			return "31961-04a.html";
		}
		
		qs.setCond(4);
		return "31961-04.html";
	}
	
	private static boolean isCompleted(Player player, String questName)
	{
		final QuestState qs = player.getQuestState(questName);
		return (qs != null) && qs.isCompleted();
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
	
	// August will not crown anyone while Schuttgart's fort stands alone.
	private static boolean hasIndependentFort()
	{
		final Fort fort = FortManager.getInstance().getFortById(SCHUTTGART_FORT);
		return (fort != null) && (fort.getContractedCastleId() != SCHUTTGART_CASTLE);
	}
}
