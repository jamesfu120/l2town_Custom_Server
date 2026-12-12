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
package quests.Q10365_SeekerEscort;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.ExRotation;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q10364_ObligationsOfTheSeeker.Q10364_ObligationsOfTheSeeker;

/**
 * Seeker Escort (10365)
 * @author Gladicek, Trevor The Third
 */
public class Q10365_SeekerEscort extends Quest
{
	// NPCs
	private static final int DEP = 33453;
	private static final int BLOODHOUND = 32988;
	private static final int SEBION = 32978;
	
	// Misc
	private static final int MIN_LEVEL = 16;
	private static final int MAX_LEVEL = 25;
	
	// Locations
	private static final Location BLOODHOUND_SPAWN_1 = new Location(-110624, 238369, -2920);
	private static final Location BLOODHOUND_SPAWN_2 = new Location(-112660, 233942, -3072);
	private static final Location[] BLOODHOUND_LOC_1 =
	{
		new Location(-110574, 238972, -2920),
		new Location(-110723, 239275, -2920),
		new Location(-110981, 239500, -2920),
		new Location(-111077, 239726, -2920),
		new Location(-111000, 239978, -2920),
		new Location(-111766, 240211, -2920),
		new Location(-111774, 240549, -2920),
		new Location(-111018, 240584, -2920),
		new Location(-111281, 240378, -2920),
		new Location(-111630, 239878, -2920),
		new Location(-111921, 239728, -2920),
		new Location(-112279, 239804, -2920),
		new Location(-112623, 239904, -2920),
		new Location(-112711, 240227, -2920),
		new Location(-112470, 240536, -2920),
		new Location(-112119, 240511, -2920),
		new Location(-112042, 240290, -2920),
		new Location(-112199, 240141, -2920),
		new Location(-112291, 240201, -2920),
	};
	private static final Location[] BLOODHOUND_LOC_2 =
	{
		new Location(-112403, 233676, -3096),
		new Location(-112174, 233487, -3120),
		new Location(-112135, 233107, -3120),
		new Location(-112424, 233910, -3096),
		new Location(-112739, 232540, -3072),
		new Location(-112558, 232070, -3080),
		new Location(-112236, 232098, -3120),
		new Location(-112054, 232356, -3136),
		new Location(-111729, 232600, -3158),
		new Location(-111194, 232727, -3224),
		new Location(-110776, 232459, -3256),
		new Location(-111194, 231841, -3224),
		new Location(-111487, 232013, -3200),
		new Location(-111681, 231967, -3168),
		new Location(-111707, 231828, -3168),
	};
	
	// Rewards
	private static final int EXP_REWARD = 120000;
	private static final int SP_REWARD = 28;
	private static final int ADENA_REWARD = 65000;
	
	public Q10365_SeekerEscort()
	{
		super(10365);
		addStartNpc(DEP);
		addTalkId(DEP, SEBION);
		addSpawnId(BLOODHOUND);
		addMoveFinishedId(BLOODHOUND);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33453-06.html");
		addCondCompletedQuest(Q10364_ObligationsOfTheSeeker.class.getSimpleName(), "33453-06.html");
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
			case "33453-02.htm":
			{
				htmltext = event;
				break;
			}
			case "33453-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				final Npc bloodhound = addSpawn(BLOODHOUND, BLOODHOUND_SPAWN_1, false, 300000);
				bloodhound.setSummoner(player);
				bloodhound.setTitle(player.getName());
				startScriptTimer("MOVE_DELAY", 500, bloodhound, player);
				htmltext = event;
				break;
			}
			case "32978-02.html":
			{
				if (qs.isCond(2))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			case "TELEPORT_TO_NEXT_STAGE":
			{
				qs.setMemoState(2);
				player.teleToLocation(BLOODHOUND_SPAWN_2);
				final Npc bloodhound = addSpawn(BLOODHOUND, BLOODHOUND_SPAWN_2, false, 300000);
				bloodhound.setTitle(player.getName());
				bloodhound.setSummoner(player);
				bloodhound.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.RUFF_RUFF_RRRRRR);
				startScriptTimer("MOVE_DELAY", 500, bloodhound, player);
				break;
			}
			case "SPAWN_KING":
			{
				qs.setMemoState(1);
				final Npc bloodhound = addSpawn(BLOODHOUND, BLOODHOUND_SPAWN_1, false, 300000);
				bloodhound.setTitle(player.getName());
				bloodhound.setSummoner(player);
				startScriptTimer("MOVE_DELAY", 500, bloodhound, player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return;
		}
		
		switch (event)
		{
			case "CHECK_PLAYER":
			{
				final Player owner = npc.getSummoner().asPlayer();
				if (owner != null)
				{
					if (npc.calculateDistance2D(owner) < 180)
					{
						npc.getVariables().set("FAIL_COUNT", 0);
						final int loc_index = npc.getVariables().getInt("MOVE_INDEX", -1) + 1;
						if (loc_index > 0)
						{
							if (qs.isMemoState(1))
							{
								if (loc_index == 19)
								{
									showOnScreenMsg(player, NpcStringId.YOU_MUST_MOVE_TO_EXPLORATION_AREA_5_IN_ORDER_TO_CONTINUE, ExShowScreenMessage.TOP_CENTER, 4500);
									startScriptTimer("DELETE_NPC", 8000, npc, owner);
									break;
								}
								
								npc.getVariables().set("MOVE_INDEX", loc_index);
								addMoveToDesire(npc, BLOODHOUND_LOC_1[loc_index], 0);
							}
							else if (qs.isMemoState(2))
							{
								if (loc_index == 15)
								{
									qs.setCond(2);
									startScriptTimer("DELETE_NPC", 2000, npc, owner);
									break;
								}
								
								npc.getVariables().set("MOVE_INDEX", loc_index);
								addMoveToDesire(npc, BLOODHOUND_LOC_2[loc_index], 0);
							}
						}
					}
					else
					{
						final int failCount = npc.getVariables().getInt("FAIL_COUNT", 0) + 1;
						npc.getVariables().set("FAIL_COUNT", failCount);
						if (failCount >= 50)
						{
							// Use maybe something else than memostate to check if npc is spawned?!
							qs.setMemoState(0);
							showOnScreenMsg(player, NpcStringId.KING_HAS_RETURNED_TO_DEF_RETURN_TO_DEF_AND_START_AGAIN, ExShowScreenMessage.TOP_CENTER, 4500);
							npc.deleteMe();
							break;
						}
						
						startScriptTimer("CHECK_PLAYER", 1000, npc, owner);
						if (getRandom(100) < 10)
						{
							npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.RUFF_RUFF_RRRRRR);
						}
					}
				}
				else
				{
					npc.deleteMe();
				}
				break;
			}
			case "MOVE_DELAY":
			{
				if (qs.isMemoState(1))
				{
					npc.setRunning();
					npc.broadcastInfo();
					addMoveToDesire(npc, BLOODHOUND_LOC_1[0], 0);
					npc.getVariables().set("MOVE_INDEX", 0);
					break;
				}
				else if (qs.isMemoState(2))
				{
					npc.setRunning();
					npc.broadcastInfo();
					addMoveToDesire(npc, BLOODHOUND_LOC_2[0], 0);
					npc.getVariables().set("MOVE_INDEX", 0);
					break;
				}
				break;
			}
			case "DELETE_NPC":
			{
				npc.deleteMe();
				break;
			}
		}
	}
	
	@Override
	public void onMoveFinished(Npc npc)
	{
		final Player owner = npc.getSummoner().asPlayer();
		if (owner != null)
		{
			showOnScreenMsg(owner, NpcStringId.CATCH_UP_TO_KING_HE_S_WAITING, ExShowScreenMessage.TOP_CENTER, 4500);
			npc.setHeading(LocationUtil.calculateHeadingFrom(npc, owner));
			npc.broadcastPacket(new ExRotation(npc.getObjectId(), npc.getHeading()));
			startScriptTimer("CHECK_PLAYER", 1000, npc, owner);
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == DEP)
				{
					htmltext = "33453-01.htm";
					break;
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == DEP)
				{
					if (qs.isCond(1))
					{
						// Use maybe something else than memostate to check if npc is spawned?!
						htmltext = qs.isMemoState(0) ? "33453-04.html" : "33453-05.html";
						break;
					}
					break;
				}
				else if (npc.getId() == SEBION)
				{
					if (qs.isCond(2))
					{
						htmltext = "32978-01.html";
					}
					break;
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = npc.getId() == DEP ? "33453-04.html" : "32978-03.html";
				break;
			}
		}
		
		return htmltext;
	}
}
