/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package quests.Q10742_AFurryFriend;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.taskmanagers.WalkingTaskManager;

/**
 * A Furry Friend (10742)
 * @author Sdw
 */
public class Q10742_AFurryFriend extends Quest
{
	// NPCs
	private static final int LEIRA = 33952;
	private static final int RICKY = 19552;
	private static final int KIKU_S_CAVE = 33995;
	
	// Monster
	private static final int KIKU = 23453;
	
	// Location
	private static final Location RICKY_SPAWN = new Location(-78119, 237377, -3536);
	
	// Misc
	private static final int MIN_LEVEL = 11;
	private static final int MAX_LEVEL = 20;
	
	public Q10742_AFurryFriend()
	{
		super(10742);
		addStartNpc(LEIRA);
		addTalkId(LEIRA, KIKU_S_CAVE);
		addFirstTalkId(KIKU_S_CAVE);
		addRouteFinishedId(RICKY);
		
		addCondRace(Race.ERTHEIA, "");
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33952-00.htm");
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
			case "33952-02.htm":
			case "33952-05.html":
			{
				htmltext = event;
				break;
			}
			case "33952-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.set("cave", getRandom(3));
				showOnScreenMsg(player, NpcStringId.FOLLOW_RICKY, ExShowScreenMessage.TOP_CENTER, 10000);
				final Npc ricky = addSpawn(RICKY, RICKY_SPAWN, false, 180000);
				ricky.setSummoner(player);
				ricky.setTitle(player.getName());
				htmltext = event;
				break;
			}
			case "spawn_ricky":
			{
				if (qs.isStarted() && qs.isCond(1))
				{
					final int caveId = npc.getParameters().getInt("caveId");
					if (qs.getInt("cave") != caveId) // Wrong cave
					{
						addAttackPlayerDesire(addSpawn(KIKU, player.getLocation(), true, 120000), player);
						showOnScreenMsg(player, NpcStringId.RICKY_IS_NOT_HERE_NTRY_SEARCHING_ANOTHER_KIKU_S_CAVE, ExShowScreenMessage.TOP_CENTER, 8000);
						htmltext = "33995-02.html";
					}
					else if (World.getFirstVisibleObjectInRange(player, Npc.class, 500, n -> (n.getId() == RICKY) && (n.getSummoner() == player)) == null)
					{
						showOnScreenMsg(player, NpcStringId.TAKE_RICKY_TO_LEIRA_IN_UNDER_2_MINUTES, ExShowScreenMessage.MIDDLE_CENTER, 5000);
						player.sendPacket(new ExSendUIEvent(player, false, false, 120, 0, NpcStringId.REMAINING_TIME));
						
						// Spawn Ricky
						final Npc ricky = addSpawn(RICKY, player, true, 120000);
						ricky.setSummoner(player);
						ricky.setTitle(player.getName());
						ricky.setRunning();
						ricky.getAI().setIntentionFollow(player);
						startScriptTimer("CHECK_RICKY_DISTANCE", 2500, ricky, player);
					}
					else // Already have Ricky
					{
						htmltext = "33995-03.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.startsWith("DELETE_"))
		{
			npc.deleteMe();
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		switch (event)
		{
			case "CHECK_RICKY_DISTANCE":
			{
				if (player == null)
				{
					startScriptTimer("DESPAWN_RICKY", 2000, npc);
				}
				else if ((npc != null) && !npc.isDecayed())
				{
					// Follow was breaking sometimes, making sure it doesn't happen.
					npc.getAI().setIntentionFollow(player);
					
					// Check Ricky position
					final double distanceToRicky = player.calculateDistance2D(npc);
					if (distanceToRicky > 350)
					{
						showOnScreenMsg(player, NpcStringId.YOU_ARE_FAR_FROM_RICKY, ExShowScreenMessage.TOP_CENTER, 5000);
						if (distanceToRicky > 650)
						{
							player.sendPacket(new ExSendUIEvent(player, false, false, 0, 0, NpcStringId.REMAINING_TIME));
							startScriptTimer("DESPAWN_RICKY", 1000, npc, player);
						}
						else
						{
							startScriptTimer("CHECK_RICKY_DISTANCE", 2500, npc, player);
						}
					}
					else
					{
						final Npc leira = World.getFirstVisibleObjectInRange(npc, Npc.class, 300, n -> n.getId() == LEIRA);
						if (leira != null)
						{
							qs.setCond(2, true);
							player.sendPacket(new ExSendUIEvent(player, false, false, 0, 0, NpcStringId.REMAINING_TIME));
							showOnScreenMsg(player, NpcStringId.RICKY_HAS_FOUND_LEIRA, ExShowScreenMessage.MIDDLE_CENTER, 10000);
							startScriptTimer("DESPAWN_RICKY", 1000, npc, player);
						}
						else
						{
							startScriptTimer("CHECK_RICKY_DISTANCE", 2500, npc, player);
						}
					}
				}
				break;
			}
			case "DESPAWN_RICKY":
			{
				if ((npc != null) && !npc.isDecayed())
				{
					npc.deleteMe();
				}
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (npc.getId() == LEIRA)
		{
			switch (qs.getState())
			{
				case State.CREATED:
				{
					htmltext = "33952-01.htm";
					break;
				}
				case State.STARTED:
				{
					if (qs.isCond(1))
					{
						htmltext = "33952-06.html";
					}
					else if (qs.isCond(2))
					{
						giveAdena(player, 2500, true);
						addExpAndSp(player, 52516, 5);
						qs.exitQuest(false, true);
						htmltext = "33952-04.html";
					}
					break;
				}
				case State.COMPLETED:
				{
					htmltext = getAlreadyCompletedMsg(player);
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		return ((qs != null) && qs.isCond(1)) ? "33995-01.html" : "33995.html";
	}
	
	@Override
	public void onRouteFinished(Npc npc)
	{
		WalkingTaskManager.getInstance().cancelMoving(npc);
		startScriptTimer("DELETE_" + npc.getObjectId(), 1000, npc);
	}
}
