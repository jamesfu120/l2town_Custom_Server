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
package quests.Q00710_PathToBecomingALordGiran;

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
 * Path to Becoming a Lord - Giran (710)
 * @author Mobius
 */
public class Q00710_PathToBecomingALordGiran extends Quest
{
	// NPCs
	private static final int SAUL = 35184;
	private static final int GESTO = 30511;
	private static final int FELTON = 30879;
	private static final int CARGO_BOX = 32243;
	
	// Monsters
	private static final int[] MOBS =
	{
		20832, // Zaken's Pikeman
		20833, // Zaken's Archer
		20835, // Zaken's Seer
		21602, // Zaken's Pikeman
		21603, // Zaken's Pikeman
		21604, // Zaken's Elite Pikeman
		21605, // Zaken's Archer
		21606, // Zaken's Archer
		21607, // Zaken's Elite Archer
		21608, // Zaken's Watchman
		21609 // Zaken's Watchman
	};
	
	// Items
	private static final int FREIGHT_CHESTS_SEAL = 13014;
	private static final int GESTOS_BOX = 13013;
	
	// Misc
	private static final int GIRAN_CASTLE = 3;
	private static final int GIRAN_FORT = 104; // Valley Fortress
	private static final int BOX_COUNT = 300;
	
	public Q00710_PathToBecomingALordGiran()
	{
		super(710);
		addStartNpc(SAUL);
		addKillId(MOBS);
		addTalkId(SAUL, GESTO, FELTON, CARGO_BOX);
		registerQuestItems(FREIGHT_CHESTS_SEAL, GESTOS_BOX);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(GIRAN_CASTLE);
		if (getCastleOwner(castle) != player)
		{
			return null;
		}
		
		switch (event)
		{
			case "35184-02.html":
			{
				return qs.isCreated() ? event : null;
			}
			case "35184-03.html":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30511-02.html":
			{
				return qs.isCond(2) ? event : null;
			}
			case "30511-03.html":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				qs.setCond(3);
				return event;
			}
			case "30879-02.html":
			{
				if (!qs.isCond(3))
				{
					return null;
				}
				
				qs.setCond(4);
				return event;
			}
			case "35184-07.html":
			{
				if (!qs.isCond(9))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35184-08.html";
				}
				
				if (hasIndependentFort())
				{
					return "35184-09.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_THE_LORD_OF_THE_TOWN_OF_GIRAN_MAY_THERE_BE_GLORY_IN_THE_TERRITORY_OF_GIRAN);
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
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(GIRAN_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(talker);
		}
		
		final QuestState qs = getQuestState(talker, true);
		switch (npc.getId())
		{
			case SAUL:
			{
				return talkToSaul(talker, qs, castleOwner);
			}
			case GESTO:
			{
				return talkToGesto(talker, qs);
			}
			case FELTON:
			{
				if (qs.isCond(3))
				{
					return "30879-01.html";
				}
				
				return qs.isCond(4) ? "30879-03.html" : getNoQuestMsg(talker);
			}
			case CARGO_BOX:
			{
				if (!qs.isCond(4))
				{
					return qs.isCond(5) ? "32243-02.html" : getNoQuestMsg(talker);
				}
				
				qs.setCond(5);
				giveItems(talker, FREIGHT_CHESTS_SEAL, 1);
				return "32243-01.html";
			}
		}
		
		return getNoQuestMsg(talker);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(7) || (getQuestItemsCount(killer, GESTOS_BOX) >= BOX_COUNT))
		{
			return;
		}
		
		giveItems(killer, GESTOS_BOX, 1);
		if (getQuestItemsCount(killer, GESTOS_BOX) >= BOX_COUNT)
		{
			qs.setCond(8);
		}
	}
	
	private String talkToSaul(Player talker, QuestState qs, Player castleOwner)
	{
		if (qs.isCond(1))
		{
			qs.setCond(2);
			return "35184-04.html";
		}
		
		if (qs.isCond(2))
		{
			return "35184-05.html";
		}
		
		if (qs.isCond(9))
		{
			return "35184-06.html";
		}
		
		if (!qs.isCond(0))
		{
			return getNoQuestMsg(talker);
		}
		
		if (castleOwner != talker)
		{
			qs.exitQuest(true);
			return "35184-00a.html";
		}
		
		return "35184-01.html";
	}
	
	private String talkToGesto(Player talker, QuestState qs)
	{
		if (qs.isCond(2))
		{
			return "30511-01.html";
		}
		
		if (qs.isCond(3) || qs.isCond(4))
		{
			return "30511-04.html";
		}
		
		if (qs.isCond(5))
		{
			if (!hasQuestItems(talker, FREIGHT_CHESTS_SEAL))
			{
				return getNoQuestMsg(talker);
			}
			
			takeItems(talker, FREIGHT_CHESTS_SEAL, -1);
			qs.setCond(7);
			return "30511-05.html";
		}
		
		if (qs.isCond(7))
		{
			return "30511-06.html";
		}
		
		if (qs.isCond(9))
		{
			return "30511-07.html";
		}
		
		if (!qs.isCond(8))
		{
			return getNoQuestMsg(talker);
		}
		
		// Gesto counts the boxes himself before he calls the job done.
		if (getQuestItemsCount(talker, GESTOS_BOX) < BOX_COUNT)
		{
			return "30511-06.html";
		}
		
		takeItems(talker, GESTOS_BOX, -1);
		qs.setCond(9);
		return "30511-07.html";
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
	
	// Saul will not crown anyone while Giran's fort stands alone.
	private static boolean hasIndependentFort()
	{
		final Fort fort = FortManager.getInstance().getFortById(GIRAN_FORT);
		return (fort != null) && (fort.getContractedCastleId() != GIRAN_CASTLE);
	}
}
