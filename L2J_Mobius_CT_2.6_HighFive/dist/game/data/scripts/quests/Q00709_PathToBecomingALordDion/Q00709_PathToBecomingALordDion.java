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
package quests.Q00709_PathToBecomingALordDion;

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
import org.l2jmobius.gameserver.util.ArrayUtil;

/**
 * Path to Becoming a Lord - Dion (709)
 * @author Mobius
 */
public class Q00709_PathToBecomingALordDion extends Quest
{
	// NPCs
	private static final int CROSBY = 35142;
	private static final int ROUKE = 31418;
	private static final int SOPHYA = 30735;
	
	// Monsters
	private static final int BLOODY_AXE_AIDE = 27392;
	private static final int[] OL_MAHUMS =
	{
		20208, // Ol Mahum Raider
		20209, // Ol Mahum Marksman
		20210, // Ol Mahum Sergeant
		20211, // Ol Mahum Captain
		BLOODY_AXE_AIDE
	};
	
	private static final int[] MANDRAGORAS =
	{
		20154, // Mandragora Sprout
		20155, // Mandragora Sapling
		20156 // Mandragora Blossom
	};
	
	// Items
	private static final int MANDRAGORA_ROOT = 13849;
	private static final int BLOODY_AXE_BLACK_EPAULETTE = 13850;
	
	// Misc
	private static final int DION_CASTLE = 2;
	private static final int DION_FORT = 103; // Hive Fortress
	private static final int ROOT_COUNT = 100;
	
	public Q00709_PathToBecomingALordDion()
	{
		super(709);
		addStartNpc(CROSBY);
		addKillId(OL_MAHUMS);
		addKillId(MANDRAGORAS);
		addTalkId(CROSBY, SOPHYA, ROUKE);
		registerQuestItems(BLOODY_AXE_BLACK_EPAULETTE, MANDRAGORA_ROOT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(DION_CASTLE);
		final Player castleOwner = getCastleOwner(castle);
		if (castleOwner == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "35142-02.html":
			{
				return qs.isCreated() && (castleOwner == player) ? event : null;
			}
			case "35142-03.html":
			{
				if (!qs.isCreated() || (castleOwner != player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "35142-06.html":
			{
				if (!isLordAvailable(2, qs, castleOwner))
				{
					return "35142-05a.html";
				}
				
				// The lord carries the quest, the confidant only runs the errands.
				final QuestState lordState = castleOwner.getQuestState(getName());
				lordState.set("confidant", String.valueOf(player.getObjectId()));
				lordState.setCond(3);
				qs.setState(State.STARTED);
				return event;
			}
			case "31418-02.html":
			{
				return isLordAvailable(3, qs, castleOwner) ? event : "35142-05a.html";
			}
			case "31418-03.html":
			{
				if (!isLordAvailable(3, qs, castleOwner))
				{
					return "35142-05a.html";
				}
				
				castleOwner.getQuestState(getName()).setCond(4);
				return event;
			}
			case "30735-02.html":
			{
				if (!qs.isCond(5))
				{
					return null;
				}
				
				qs.setCond(6);
				return event;
			}
			case "30735-05.html":
			{
				if (!qs.isCond(7) || !hasQuestItems(player, BLOODY_AXE_BLACK_EPAULETTE))
				{
					return null;
				}
				
				takeItems(player, BLOODY_AXE_BLACK_EPAULETTE, -1);
				qs.setCond(8);
				return event;
			}
			case "31418-05.html":
			{
				if (!isLordAvailable(8, qs, castleOwner))
				{
					return "35142-05a.html";
				}
				
				if (getQuestItemsCount(player, MANDRAGORA_ROOT) < ROOT_COUNT)
				{
					return "31418-04a.html";
				}
				
				takeItems(player, MANDRAGORA_ROOT, -1);
				castleOwner.getQuestState(getName()).setCond(9);
				return event;
			}
			case "35142-10.html":
			{
				if (!qs.isCond(9) || (castleOwner != player))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35142-11.html";
				}
				
				if (hasIndependentFort())
				{
					return "35142-12.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_LORD_OF_THE_TOWN_OF_DION_LONG_MAY_HE_REIGN);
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
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(DION_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(talker);
		}
		
		final QuestState qs = getQuestState(talker, true);
		switch (npc.getId())
		{
			case CROSBY:
			{
				return talkToCrosby(npc, talker, qs, castleOwner);
			}
			case ROUKE:
			{
				return talkToRouke(talker, qs, castleOwner);
			}
			case SOPHYA:
			{
				if (qs.isCond(5))
				{
					return "30735-01.html";
				}
				
				if (qs.isCond(6))
				{
					return "30735-03.html";
				}
				
				if (qs.isCond(7))
				{
					return "30735-04.html";
				}
				
				return qs.isCond(8) ? "30735-06.html" : getNoQuestMsg(talker);
			}
		}
		
		return getNoQuestMsg(talker);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if (qs == null)
		{
			return;
		}
		
		final int npcId = npc.getId();
		if (qs.isCond(6) && ArrayUtil.contains(OL_MAHUMS, npcId))
		{
			if (npcId != BLOODY_AXE_AIDE)
			{
				if (getRandom(9) == 0)
				{
					addSpawn(BLOODY_AXE_AIDE, npc, true, 300000);
				}
				
				return;
			}
			
			giveItems(killer, BLOODY_AXE_BLACK_EPAULETTE, 1);
			qs.setCond(7);
			return;
		}
		
		// The confidant gathers the roots while the lord waits on cond 8.
		if (!qs.isStarted() || !qs.isCond(0) || !ArrayUtil.contains(MANDRAGORAS, npcId))
		{
			return;
		}
		
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(DION_CASTLE));
		if ((castleOwner == null) || !isLordAvailable(8, qs, castleOwner) || (getQuestItemsCount(killer, MANDRAGORA_ROOT) >= ROOT_COUNT))
		{
			return;
		}
		
		giveItems(killer, MANDRAGORA_ROOT, 1);
	}
	
	private String talkToCrosby(Npc npc, Player talker, QuestState qs, Player castleOwner)
	{
		if (qs.isCond(1))
		{
			qs.setCond(2);
			return "35142-04.html";
		}
		
		if (qs.isCond(2) || qs.isCond(3))
		{
			return "35142-04a.html";
		}
		
		if (qs.isCond(4))
		{
			qs.setCond(5);
			return "35142-07.html";
		}
		
		if (qs.isCond(5))
		{
			return "35142-07.html";
		}
		
		if (qs.isCond(9))
		{
			return "35142-09.html";
		}
		
		final int cond = qs.getCond();
		if ((cond > 5) && (cond < 9))
		{
			return "35142-08.html";
		}
		
		if (cond != 0)
		{
			return getNoQuestMsg(talker);
		}
		
		if (castleOwner == talker)
		{
			return "35142-01.html";
		}
		
		// A clan mate can volunteer as the lord's confidant, but only face to face.
		if (isLordAvailable(2, qs, castleOwner))
		{
			return castleOwner.calculateDistance2D(npc) <= 200 ? "35142-05.html" : "35142-05a.html";
		}
		
		// A confidant already on an errand keeps his marker.
		if (qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		qs.exitQuest(true);
		return "35142-00a.html";
	}
	
	private String talkToRouke(Player talker, QuestState qs, Player castleOwner)
	{
		if (!qs.isStarted() || !qs.isCond(0))
		{
			return getNoQuestMsg(talker);
		}
		
		if (isLordAvailable(3, qs, castleOwner))
		{
			return castleOwner.getQuestState(getName()).getInt("confidant") == talker.getObjectId() ? "31418-01.html" : getNoQuestMsg(talker);
		}
		
		if (isLordAvailable(8, qs, castleOwner))
		{
			return getQuestItemsCount(talker, MANDRAGORA_ROOT) >= ROOT_COUNT ? "31418-04.html" : "31418-04a.html";
		}
		
		return isLordAvailable(9, qs, castleOwner) ? "31418-06.html" : getNoQuestMsg(talker);
	}
	
	private boolean isLordAvailable(int cond, QuestState qs, Player castleOwner)
	{
		final Player player = qs.getPlayer();
		if ((castleOwner == player) || (CastleManager.getInstance().getCastleById(DION_CASTLE).getOwner() != player.getClan()))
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
	
	// Crosby will not crown anyone while Dion's fort stands alone.
	private static boolean hasIndependentFort()
	{
		final Fort fort = FortManager.getInstance().getFortById(DION_FORT);
		return (fort != null) && (fort.getContractedCastleId() != DION_CASTLE);
	}
}
