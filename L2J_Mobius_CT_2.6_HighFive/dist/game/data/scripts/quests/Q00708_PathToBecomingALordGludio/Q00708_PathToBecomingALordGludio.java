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
package quests.Q00708_PathToBecomingALordGludio;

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
 * Path to Becoming a Lord - Gludio (708)
 * @author Mobius
 */
public class Q00708_PathToBecomingALordGludio extends Quest
{
	// NPCs
	private static final int SAYRES = 35100;
	private static final int PINTER = 30298;
	private static final int BATHIS = 30332;
	
	// Monsters
	private static final int HEADLESS_KNIGHT = 20280;
	private static final int[] MOBS =
	{
		20045, // Skeleton Scout
		20051, // Skeleton Bowman
		20099, // Skeleton
		HEADLESS_KNIGHT
	};
	
	// Items
	private static final int COKES = 1879;
	private static final int IRON_ORE = 1869;
	private static final int ANIMAL_SKIN = 1867;
	private static final int VARNISH = 1865;
	private static final int HEADLESS_KNIGHT_ARMOR = 13848;
	
	// Misc
	private static final int GLUDIO_CASTLE = 1;
	
	// Saius will not crown anyone while either of Gludio's forts stands alone.
	private static final int[] GLUDIO_FORTS =
	{
		101, // Shanty Fortress
		102 // Southern Fortress
	};
	
	public Q00708_PathToBecomingALordGludio()
	{
		super(708);
		addStartNpc(SAYRES);
		addKillId(MOBS);
		addTalkId(SAYRES, PINTER, BATHIS);
		registerQuestItems(HEADLESS_KNIGHT_ARMOR);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final Castle castle = CastleManager.getInstance().getCastleById(GLUDIO_CASTLE);
		final Player castleOwner = getCastleOwner(castle);
		if (castleOwner == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "35100-02.html":
			{
				return qs.isCreated() && (castleOwner == player) ? event : null;
			}
			case "35100-03.html":
			{
				if (!qs.isCreated() || (castleOwner != player))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "35100-05.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				qs.setCond(2);
				return event;
			}
			case "35100-08.html":
			{
				if (!isLordAvailable(2, qs, castleOwner))
				{
					return "35100-05a.html";
				}
				
				// The lord carries the quest, the confidant only runs the errands.
				final QuestState lordState = castleOwner.getQuestState(getName());
				lordState.set("confidant", String.valueOf(player.getObjectId()));
				lordState.setCond(3);
				qs.setState(State.STARTED);
				return event;
			}
			case "30298-02.html":
			{
				return isLordAvailable(3, qs, castleOwner) ? event : "30298-03a.html";
			}
			case "30298-03.html":
			{
				if (!isLordAvailable(3, qs, castleOwner))
				{
					return "30298-03a.html";
				}
				
				castleOwner.getQuestState(getName()).setCond(4);
				return event;
			}
			case "30332-02.html":
			{
				if (!qs.isCond(5))
				{
					return null;
				}
				
				qs.setCond(6);
				return event;
			}
			case "30332-05.html":
			{
				if (!qs.isCond(7) || !hasQuestItems(player, HEADLESS_KNIGHT_ARMOR))
				{
					return null;
				}
				
				takeItems(player, HEADLESS_KNIGHT_ARMOR, -1);
				qs.setCond(8);
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.LISTEN_YOU_VILLAGERS_OUR_LIEGE_WHO_WILL_SOON_BECOME_A_LORD_HAS_DEFEATED_THE_HEADLESS_KNIGHT_YOU_CAN_NOW_REST_EASY));
				return event;
			}
			case "30298-05.html":
			{
				if (!isLordAvailable(8, qs, castleOwner))
				{
					return "30298-03a.html";
				}
				
				if (!hasSupplies(player))
				{
					return "30298-04a.html";
				}
				
				takeItems(player, ANIMAL_SKIN, 100);
				takeItems(player, VARNISH, 100);
				takeItems(player, IRON_ORE, 100);
				takeItems(player, COKES, 50);
				castleOwner.getQuestState(getName()).setCond(9);
				return event;
			}
			case "35100-12.html":
			{
				if (!qs.isCond(9) || (castleOwner != player))
				{
					return null;
				}
				
				if (castle.getSiege().isInProgress() || TerritoryWarManager.getInstance().isTWInProgress())
				{
					return "35100-13.html";
				}
				
				if (hasIndependentFort())
				{
					return "35100-14.html";
				}
				
				final NpcSay packet = new NpcSay(npc.getObjectId(), ChatType.NPC_SHOUT, npc.getId(), NpcStringId.S1_HAS_BECOME_LORD_OF_THE_TOWN_OF_GLUDIO_LONG_MAY_HE_REIGN);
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
		final Player castleOwner = getCastleOwner(CastleManager.getInstance().getCastleById(GLUDIO_CASTLE));
		if (castleOwner == null)
		{
			return getNoQuestMsg(talker);
		}
		
		final QuestState qs = getQuestState(talker, true);
		switch (npc.getId())
		{
			case SAYRES:
			{
				return talkToSayres(npc, talker, qs, castleOwner);
			}
			case PINTER:
			{
				return talkToPinter(talker, qs, castleOwner);
			}
			case BATHIS:
			{
				if (qs.isCond(5))
				{
					return "30332-01.html";
				}
				
				if (qs.isCond(6))
				{
					return "30332-03.html";
				}
				
				return qs.isCond(7) ? "30332-04.html" : getNoQuestMsg(talker);
			}
		}
		
		return getNoQuestMsg(talker);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isCond(6))
		{
			return;
		}
		
		if (npc.getId() != HEADLESS_KNIGHT)
		{
			if (getRandom(9) == 0)
			{
				addSpawn(HEADLESS_KNIGHT, npc, true, 300000);
			}
			
			return;
		}
		
		giveItems(killer, HEADLESS_KNIGHT_ARMOR, 1);
		qs.setCond(7);
	}
	
	private String talkToSayres(Npc npc, Player talker, QuestState qs, Player castleOwner)
	{
		if (qs.isCond(1))
		{
			return "35100-04.html";
		}
		
		if (qs.isCond(2))
		{
			return "35100-06.html";
		}
		
		if (qs.isCond(4))
		{
			qs.setCond(5);
			return "35100-09.html";
		}
		
		if (qs.isCond(5))
		{
			return "35100-10.html";
		}
		
		if (qs.isCond(9))
		{
			return "35100-11.html";
		}
		
		final int cond = qs.getCond();
		if ((cond > 5) && (cond < 9))
		{
			return "35100-08.html";
		}
		
		if (cond != 0)
		{
			return getNoQuestMsg(talker);
		}
		
		if (castleOwner == talker)
		{
			return "35100-01.html";
		}
		
		// A clan mate can volunteer as the lord's confidant, but only face to face.
		if (isLordAvailable(2, qs, castleOwner))
		{
			return castleOwner.calculateDistance2D(npc) <= 200 ? "35100-07.html" : "35100-05a.html";
		}
		
		if (qs.isStarted())
		{
			return "35100-08a.html";
		}
		
		qs.exitQuest(true);
		return "35100-00a.html";
	}
	
	private String talkToPinter(Player talker, QuestState qs, Player castleOwner)
	{
		if (!qs.isStarted() || !qs.isCond(0))
		{
			return getNoQuestMsg(talker);
		}
		
		if (isLordAvailable(3, qs, castleOwner))
		{
			return castleOwner.getQuestState(getName()).getInt("confidant") == talker.getObjectId() ? "30298-01.html" : getNoQuestMsg(talker);
		}
		
		if (isLordAvailable(8, qs, castleOwner))
		{
			return hasSupplies(talker) ? "30298-04.html" : "30298-04a.html";
		}
		
		return isLordAvailable(9, qs, castleOwner) ? "30298-06.html" : getNoQuestMsg(talker);
	}
	
	private boolean isLordAvailable(int cond, QuestState qs, Player castleOwner)
	{
		final Player player = qs.getPlayer();
		if ((castleOwner == player) || (CastleManager.getInstance().getCastleById(GLUDIO_CASTLE).getOwner() != player.getClan()))
		{
			return false;
		}
		
		final QuestState lordState = castleOwner.getQuestState(getName());
		return (lordState != null) && lordState.isCond(cond);
	}
	
	private boolean hasSupplies(Player player)
	{
		return (getQuestItemsCount(player, ANIMAL_SKIN) >= 100) && (getQuestItemsCount(player, VARNISH) >= 100) && (getQuestItemsCount(player, IRON_ORE) >= 100) && (getQuestItemsCount(player, COKES) >= 50);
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
		for (int fortId : GLUDIO_FORTS)
		{
			final Fort fort = FortManager.getInstance().getFortById(fortId);
			if ((fort != null) && (fort.getContractedCastleId() != GLUDIO_CASTLE))
			{
				return true;
			}
		}
		
		return false;
	}
}
