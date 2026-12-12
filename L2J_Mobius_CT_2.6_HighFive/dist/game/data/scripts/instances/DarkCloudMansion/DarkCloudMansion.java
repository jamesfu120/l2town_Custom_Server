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
package instances.DarkCloudMansion;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * This class handles the logic for the {@code DarkCloudMansion} instance.<br>
 * It manages the scripts and events specific to this dungeon area.
 */
public class DarkCloudMansion extends InstanceScript
{
	// NPCs
	private static int YIYEN = 32282;
	private static int SOFaith = 32288; // Symbol of Faith
	private static int SOAdversity = 32289; // Symbol of Adversity
	private static int SOAdventure = 32290; // Symbol of Adventure
	private static int SOTruth = 32291; // Symbol of Truth
	private static int BSM = 32324; // Black Stone Monolith
	private static int SC = 22402; // Shadow Column
	
	// Mobs
	private static int[] CCG =
	{
		18369,
		18370
	}; // Chromatic Crystal Golem
	private static int[] BM =
	{
		22272,
		22273,
		22274
	}; // Beleth's Minions
	private static int[] HG =
	{
		22264,
		22264
	}; // [22318,22319] #Hall Guards
	private static int[] BS =
	{
		18371,
		18372,
		18373,
		18374,
		18375,
		18376,
		18377
	}; // Beleth's Samples
	private static int[] TOKILL =
	{
		18371,
		18372,
		18373,
		18374,
		18375,
		18376,
		18377,
		// 22318,
		// 22319,
		22272,
		22273,
		22274,
		18369,
		18370,
		22402,
		22264
	};
	
	// Items
	private static int CC = 9690; // Contaminated Crystal
	
	// Misc
	private static final int TEMPLATE_ID = 9;
	private static int D1 = 24230001; // Starting Room
	private static int D2 = 24230002; // First Room
	private static int D3 = 24230005; // Second Room
	private static int D4 = 24230003; // Third Room
	private static int D5 = 24230004; // Forth Room
	private static int D6 = 24230006; // Fifth Room
	private static int W1 = 24230007; // Wall 1
	// Wall IDs for walls 2 through 7.
	private static boolean noRndWalk = true;
	private static NpcStringId[] _spawnChat =
	{
		NpcStringId.I_M_THE_REAL_ONE,
		NpcStringId.PICK_ME,
		NpcStringId.TRUST_ME,
		NpcStringId.NOT_THAT_DUDE_I_M_THE_REAL_ONE,
		NpcStringId.DON_T_BE_FOOLED_DON_T_BE_FOOLED_I_M_THE_REAL_ONE
	};
	private static NpcStringId[] _decayChat =
	{
		NpcStringId.I_M_THE_REAL_ONE_PHEW,
		NpcStringId.CAN_T_YOU_EVEN_FIND_OUT,
		NpcStringId.FIND_ME
	};
	private static NpcStringId[] _successChat =
	{
		NpcStringId.HUH_HOW_DID_YOU_KNOW_IT_WAS_ME,
		NpcStringId.EXCELLENT_CHOICE_TEEHEE,
		NpcStringId.YOU_VE_DONE_WELL,
		NpcStringId.OH_VERY_SENSIBLE
	};
	private static NpcStringId[] _faildChat =
	{
		NpcStringId.YOU_VE_BEEN_FOOLED,
		NpcStringId.SORRY_BUT_I_M_THE_FAKE_ONE
	};
	// @formatter:off
	// Second room - random monolith order
	private static int[][] MonolithOrder = new int[][]
	{
		{1, 2, 3, 4, 5, 6},
		{6, 5, 4, 3, 2, 1},
		{4 ,5, 6, 3, 2, 1},
		{2, 6, 3, 5, 1, 4},
		{4, 1, 5, 6, 2, 3},
		{3, 5, 1, 6, 2, 4},
		{6, 1, 3, 4, 5, 2},
		{5, 6, 1, 2, 4, 3},
		{5, 2, 6, 3, 4, 1},
		{1, 5, 2, 6, 3, 4},
		{1, 2, 3, 6, 5, 4},
		{6, 4, 3, 1, 5, 2},
		{3, 5, 2, 4, 1, 6},
		{3, 2, 4, 5, 1, 6},
		{5, 4, 3, 1, 6, 2},
	};
	
	// Second room - golem spawn locatons - random
	private static int[][] GolemSpawn = new int[][]
	{
		{CCG[0], 148060, 181389},
		{CCG[1], 147910, 181173},
		{CCG[0], 147810, 181334},
		{CCG[1], 147713, 181179},
		{CCG[0], 147569, 181410},
		{CCG[1], 147810, 181517},
		{CCG[0], 147805, 181281},
	};
	
	// forth room - random shadow column
	private static int[][] ColumnRows = new int[][]
	{
		{1, 1, 0, 1, 0},
		{0, 1, 1, 0, 1},
		{1, 0, 1, 1, 0},
		{0, 1, 0, 1, 1},
		{1, 0, 1, 0, 1},
	};
	
	// Fifth room - beleth order
	private static int[][] Beleths = new int[][]
	{
		{1, 0, 1, 0, 1, 0, 0},
		{0, 0, 1, 0, 1, 1, 0},
		{0, 0, 0, 1, 0, 1, 1},
		{1, 0, 1, 1, 0, 0, 0},
		{1, 1, 0, 0, 0, 1, 0},
		{0, 1, 0, 1, 0, 1, 0},
		{0, 0, 0, 1, 1, 1, 0},
		{1, 0, 1, 0, 0, 1, 0},
		{0, 1, 1, 0, 0, 0, 1},
	};
	// @formatter:on
	
	/**
	 * Private constructor for the {@code DarkCloudMansion} class.<br>
	 * This constructor initializes the required NPCs and interaction IDs.<br>
	 * It sets up the starting conditions for the instance script.
	 */
	private DarkCloudMansion()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(BSM, SOTruth);
		addStartNpc(YIYEN);
		addTalkId(YIYEN, SOTruth);
		addAttackId(SC);
		addAttackId(BS);
		addAttackId(CCG);
		addKillId(TOKILL);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * This method processes logic for deleting NPCs and broadcasting chat messages.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} object involved in the event.
	 * @param player The {@code Player} object involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (npc == null)
		{
			return;
		}
		
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		final DMCRoom fifthRoom = world.getParameters().getObject("FifthRoom", DMCRoom.class);
		if (fifthRoom != null)
		{
			if (event.equalsIgnoreCase("decayMe"))
			{
				for (DMCNpc mob : fifthRoom.npcList)
				{
					if ((mob.npc == npc) || ((fifthRoom.reset == 0) && (fifthRoom.founded == 3)))
					{
						mob.npc.decayMe();
						mob.count = 2;
					}
				}
				
				if ((fifthRoom.reset == 0) && (fifthRoom.founded == 3))
				{
					endInstance(world);
				}
			}
			else if (event.equalsIgnoreCase("decayBelethSamples"))
			{
				for (DMCNpc mob : fifthRoom.npcList)
				{
					if (mob.count == 0)
					{
						mob.npc.decayMe();
						mob.count = 2;
					}
				}
			}
			else if (event.equalsIgnoreCase("decayChatBelethSamples"))
			{
				for (DMCNpc mob : fifthRoom.npcList)
				{
					if (mob.status == 1)
					{
						mob.npc.broadcastPacket(new NpcSay(mob.npc.getObjectId(), ChatType.NPC_GENERAL, mob.npc.getId(), getRandomEntry(_decayChat)));
					}
				}
			}
			else if (event.equalsIgnoreCase("respawnFifth"))
			{
				spawnFifthRoom(world);
			}
		}
	}
	
	protected static class DMCNpc
	{
		public Npc npc;
		public boolean isDead = false;
		public Npc golem = null;
		public int status = 0;
		public int order = 0;
		public int count = 0;
	}
	
	protected static class DMCRoom
	{
		public List<DMCNpc> npcList = new ArrayList<>();
		public int counter = 0;
		public int reset = 0;
		public int founded = 0;
		public int[] Order;
	}
	
	/**
	 * Verifies if the {@code Player} meets all requirements to enter the instance.<br>
	 * Checks if the player is in a party and is the leader.<br>
	 * Ensures the party size does not exceed 2 members.<br>
	 * Validates that all members are at least level 78 and are nearby.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	private boolean checkConditions(Player player)
	{
		final Party party = player.getParty();
		if (party == null)
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_CURRENTLY_IN_A_PARTY_SO_YOU_CANNOT_ENTER);
			return false;
		}
		
		if (party.getLeader() != player)
		{
			player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
			return false;
		}
		
		if (party.getMemberCount() > 2)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_ENTER_DUE_TO_THE_PARTY_HAVING_EXCEEDED_THE_LIMIT);
			return false;
		}
		
		for (Player partyMember : party.getMembers())
		{
			if (partyMember.getLevel() < 78)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY);
				sm.addPcName(partyMember);
				player.sendPacket(sm);
				return false;
			}
			
			if (!partyMember.isInsideRadius3D(player, 1000))
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED);
				sm.addPcName(partyMember);
				player.sendPacket(sm);
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Handles logic when a player enters the instance.<br>
	 * It initializes the start room and teleports party members if it is their first time.<br>
	 * Otherwise, it simply teleports the player to the default location.
	 * @param player The {@code Player} entering the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		if (firstEnter)
		{
			runStartRoom(instance);
			final Party party = player.getParty();
			if (party != null)
			{
				for (Player partyMember : party.getMembers())
				{
					if (partyMember.getQuestState(getName()) == null)
					{
						newQuestState(partyMember);
					}
					
					instance.addAllowed(partyMember);
					partyMember.teleToLocation(new Location(146534, 180464, -6117), instance);
				}
			}
		}
		else
		{
			player.teleToLocation(new Location(146534, 180464, -6117), instance);
		}
	}
	
	/**
	 * Initializes the starting room of the instance.<br>
	 * This method sets the world status to {@code 0}.<br>
	 * It spawns specific NPCs and adds them to a new {@code DMCRoom} object.<br>
	 * The resulting room is saved into the {@code Instance} parameters.
	 * @param world The {@code Instance} where the start room will be initialized.
	 */
	protected void runStartRoom(Instance world)
	{
		world.setStatus(0);
		final DMCRoom startRoom = new DMCRoom();
		DMCNpc thisNpc;
		thisNpc = new DMCNpc();
		final int worldInstanceId = world.getId();
		thisNpc.npc = addSpawn(BM[0], 146817, 180335, -6117, 0, false, 0, false, worldInstanceId);
		startRoom.npcList.add(thisNpc);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[0], 146741, 180589, -6117, 0, false, 0, false, worldInstanceId);
		startRoom.npcList.add(thisNpc);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		world.setParameter("StartRoom", startRoom);
	}
	
	/**
	 * Spawns the NPCs required for the Hall area.<br>
	 * This method initializes several {@code DMCNpc} entities and adds them to a {@code DMCRoom}.<br>
	 * It also manages the room instance within the {@code Instance} parameters.
	 * @param world The {@code Instance} where the NPCs will be spawned.
	 */
	protected void spawnHall(Instance world)
	{
		final DMCRoom hall = new DMCRoom();
		DMCNpc thisNpc;
		world.getParameters().remove("Hall"); // remove room instance to avoid adding mob every time
		thisNpc = new DMCNpc();
		final int worldInstanceId = world.getId();
		thisNpc.npc = addSpawn(BM[1], 147217, 180112, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[2], 147217, 180209, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[1], 148521, 180112, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[0], 148521, 180209, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[1], 148525, 180910, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[2], 148435, 180910, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[1], 147242, 180910, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BM[2], 147242, 180819, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		hall.npcList.add(thisNpc);
		
		world.setParameter("Hall", hall);
	}
	
	/**
	 * Executes the logic for the hall area.<br>
	 * This method spawns the hall environment and updates the world status.<br>
	 * It also opens the door designated by {@code D1}.
	 * @param world The {@code Instance} where the action takes place.
	 */
	protected void runHall(Instance world)
	{
		spawnHall(world);
		world.setStatus(1);
		world.openCloseDoor(D1, true);
	}
	
	/**
	 * Initializes the content for the first room of the instance.<br>
	 * Spawns specific {@code DMCNpc} entities into the world.<br>
	 * Sets the room parameters and updates the instance status.<br>
	 * Opens the door to the next area.
	 * @param world The {@code Instance} where the actions occur.
	 */
	protected void runFirstRoom(Instance world)
	{
		final DMCRoom firstRoom = new DMCRoom();
		DMCNpc thisNpc;
		thisNpc = new DMCNpc();
		final int worldInstanceId = world.getId();
		thisNpc.npc = addSpawn(HG[1], 147842, 179837, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		firstRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(HG[0], 147711, 179708, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		firstRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(HG[1], 147842, 179552, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		firstRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(HG[0], 147964, 179708, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		firstRoom.npcList.add(thisNpc);
		
		world.setParameter("FirstRoom", firstRoom);
		world.setStatus(2);
		world.openCloseDoor(D2, true);
	}
	
	/**
	 * Executes the logic for the second hall area.<br>
	 * This method spawns a specific NPC and triggers the {@code spawnHall} method.<br>
	 * It also updates the instance status to {@code 3}.
	 * @param world The {@code Instance} where the actions occur.
	 */
	protected void runHall2(Instance world)
	{
		addSpawn(SOFaith, 147818, 179643, -6117, 0, false, 0, false, world.getId());
		spawnHall(world);
		world.setStatus(3);
	}
	
	/**
	 * Initializes and sets up the second room of the instance.<br>
	 * This method spawns the required {@code DMCNpc} entities with randomized orders.<br>
	 * It also updates the {@code Instance} status and opens the next door.
	 * @param world The {@code Instance} where the room is being initialized.
	 */
	protected void runSecondRoom(Instance world)
	{
		final DMCRoom secondRoom = new DMCRoom();
		DMCNpc thisNpc;
		
		// TODO: find a better way to initialize to [1,0,0,0,0,0,0]
		secondRoom.Order = new int[7];
		secondRoom.Order[0] = 1;
		for (int i = 1; i < 7; i++)
		{
			secondRoom.Order[i] = 0;
		}
		
		final int i = getRandom(MonolithOrder.length);
		final int worldInstanceId = world.getId();
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BSM, 147800, 181150, -6117, 0, false, 0, false, worldInstanceId);
		thisNpc.order = MonolithOrder[i][0];
		secondRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BSM, 147900, 181215, -6117, 0, false, 0, false, worldInstanceId);
		thisNpc.order = MonolithOrder[i][1];
		secondRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BSM, 147900, 181345, -6117, 0, false, 0, false, worldInstanceId);
		thisNpc.order = MonolithOrder[i][2];
		secondRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BSM, 147800, 181410, -6117, 0, false, 0, false, worldInstanceId);
		thisNpc.order = MonolithOrder[i][3];
		secondRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BSM, 147700, 181345, -6117, 0, false, 0, false, worldInstanceId);
		thisNpc.order = MonolithOrder[i][4];
		secondRoom.npcList.add(thisNpc);
		
		thisNpc = new DMCNpc();
		thisNpc.npc = addSpawn(BSM, 147700, 181215, -6117, 0, false, 0, false, worldInstanceId);
		thisNpc.order = MonolithOrder[i][5];
		secondRoom.npcList.add(thisNpc);
		
		world.setParameter("SecondRoom", secondRoom);
		world.setStatus(4);
		world.openCloseDoor(D3, true);
	}
	
	/**
	 * Executes the logic for Hall 3 of the instance.<br>
	 * This method spawns the Symbol of Adversity and triggers the {@code spawnHall} method.<br>
	 * It also updates the world status to {@code 5}.
	 * @param world The {@code Instance} where the actions take place.
	 */
	protected void runHall3(Instance world)
	{
		addSpawn(SOAdversity, 147808, 181281, -6117, 16383, false, 0, false, world.getId());
		spawnHall(world);
		world.setStatus(5);
	}
	
	/**
	 * Initializes the content for the third room of the instance.<br>
	 * This method spawns several {@code DMCNpc} entities and sets the world status.<br>
	 * It also opens the door to the next area.
	 * @param world The {@code Instance} where the actions take place.
	 */
	protected void runThirdRoom(Instance world)
	{
		final DMCRoom thirdRoom = new DMCRoom();
		final DMCNpc thisNpc = new DMCNpc();
		thisNpc.isDead = false;
		final int worldInstanceId = world.getId();
		thisNpc.npc = addSpawn(BM[1], 148765, 180450, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[2], 148865, 180190, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[1], 148995, 180190, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[0], 149090, 180450, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[1], 148995, 180705, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[2], 148865, 180705, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		world.setParameter("ThirdRoom", thirdRoom);
		world.setStatus(6);
		world.openCloseDoor(D4, true);
	}
	
	/**
	 * Spawns the NPCs for the second part of the third room.<br>
	 * Sets the {@code ThirdRoom2} parameter in the world.<br>
	 * Updates the instance status to 8.
	 * @param world The {@code Instance} where the entities will be spawned.
	 */
	protected void runThirdRoom2(Instance world)
	{
		final int worldInstanceId = world.getId();
		addSpawn(SOAdventure, 148910, 178397, -6117, 16383, false, 0, false, worldInstanceId);
		final DMCRoom thirdRoom = new DMCRoom();
		final DMCNpc thisNpc = new DMCNpc();
		thisNpc.isDead = false;
		thisNpc.npc = addSpawn(BM[1], 148765, 180450, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[2], 148865, 180190, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[1], 148995, 180190, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[0], 149090, 180450, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[1], 148995, 180705, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		thisNpc.npc = addSpawn(BM[2], 148865, 180705, -6117, 0, false, 0, false, worldInstanceId);
		if (noRndWalk)
		{
			thisNpc.npc.setRandomWalking(false);
		}
		
		thirdRoom.npcList.add(thisNpc);
		world.setParameter("ThirdRoom2", thirdRoom);
		world.setStatus(8);
	}
	
	/**
	 * Initializes and populates the fourth room of the instance.<br>
	 * This method generates a random layout for NPCs within the room.<br>
	 * It sets the room status to 7 and opens the door to the next area.
	 * @param world The {@code Instance} where the room is located.
	 */
	protected void runForthRoom(Instance world)
	{
		final DMCRoom forthRoom = new DMCRoom();
		forthRoom.counter = 0;
		DMCNpc thisNpc;
		final int[] temp = new int[7];
		final int[][] templist = new int[7][5];
		int xx = 0;
		for (int i = 0; i < 7; i++)
		{
			temp[i] = getRandom(ColumnRows.length);
		}
		
		for (int i = 0; i < 7; i++)
		{
			templist[i] = ColumnRows[temp[i]];
		}
		
		for (int x = 148660; x < 149285; x += 125)
		{
			int yy = 0;
			for (int y = 179280; y > 178405; y -= 125)
			{
				thisNpc = new DMCNpc();
				thisNpc.npc = addSpawn(SC, x, y, -6115, 16215, false, 0, false, world.getId());
				thisNpc.npc.disableCoreAI(true);
				thisNpc.status = templist[yy][xx];
				thisNpc.order = yy;
				forthRoom.npcList.add(thisNpc);
				yy++;
			}
			
			xx++;
		}
		
		// TODO: unify this into previous loop
		for (DMCNpc npc : forthRoom.npcList)
		{
			if (npc.status == 0)
			{
				npc.npc.setInvul(true);
			}
		}
		
		world.setParameter("ForthRoom", forthRoom);
		world.setStatus(7);
		world.openCloseDoor(D5, true);
	}
	
	/**
	 * Initializes the fifth room of the instance.<br>
	 * This method spawns the required entities and updates the world status.<br>
	 * It also opens the door for the next area.
	 * @param world The {@code Instance} where the action takes place.
	 */
	protected void runFifthRoom(Instance world)
	{
		spawnFifthRoom(world);
		world.setStatus(9);
		world.openCloseDoor(D6, true);
	}
	
	/**
	 * This method initializes the objects for the fifth room.<br>
	 * It spawns a series of {@code DMCNpc} entities at specific coordinates.<br>
	 * The spawned NPCs are assigned random statuses and added to a {@code DMCRoom} object.<br>
	 * Finally, it saves the room data into the {@code Instance} parameters.
	 * @param world The {@code Instance} where the room will be created.
	 */
	private void spawnFifthRoom(Instance world)
	{
		final DMCRoom fifthRoom = new DMCRoom();
		DMCNpc thisNpc;
		int idx = 0;
		final int[] temp = Beleths[getRandom(Beleths.length)];
		fifthRoom.reset = 0;
		fifthRoom.founded = 0;
		for (int x = 148720; x < 149175; x += 65)
		{
			thisNpc = new DMCNpc();
			thisNpc.npc = addSpawn(BS[idx], x, 182145, -6117, 48810, false, 0, false, world.getId());
			thisNpc.npc.setRandomWalking(false);
			thisNpc.npc.disableCoreAI(true);
			thisNpc.order = idx;
			thisNpc.status = temp[idx];
			thisNpc.count = 0;
			fifthRoom.npcList.add(thisNpc);
			if ((temp[idx] == 1) && (getRandom(100) < 95))
			{
				thisNpc.npc.broadcastPacket(new NpcSay(thisNpc.npc.getObjectId(), ChatType.GENERAL, thisNpc.npc.getId(), getRandomEntry(_spawnChat)));
			}
			else if ((temp[idx] != 1) && (getRandom(100) < 67))
			{
				thisNpc.npc.broadcastPacket(new NpcSay(thisNpc.npc.getObjectId(), ChatType.GENERAL, thisNpc.npc.getId(), getRandomEntry(_spawnChat)));
			}
			
			idx++;
		}
		
		world.setParameter("FifthRoom", fifthRoom);
	}
	
	/**
	 * Checks if all NPCs in a specific room have been defeated.<br>
	 * It marks the provided {@code npc} as dead within the room's list.<br>
	 * Returns {@code true} only if every NPC in the room is now dead.
	 * @param npc The {@code Npc} that was just killed.
	 * @param room The {@code DMCRoom} where the kill occurred.
	 * @return {@code true} if all NPCs are dead, {@code false} otherwise.
	 */
	protected boolean checkKillProgress(Npc npc, DMCRoom room)
	{
		boolean cont = true;
		for (DMCNpc npcobj : room.npcList)
		{
			if (npcobj.npc == npc)
			{
				npcobj.isDead = true;
			}
			
			if (!npcobj.isDead)
			{
				cont = false;
			}
		}
		
		return cont;
	}
	
	/**
	 * Spawns a random golem for a specific {@code DMCNpc}.<br>
	 * This method checks if the golem has already been spawned.<br>
	 * It selects a random location from the {@code GolemSpawn} array.<br>
	 * The new entity is added to the {@code Instance}.
	 * @param world The current instance world where the golem will appear.
	 * @param npc The {@code DMCNpc} that triggers the golem spawn.
	 */
	protected void spawnRndGolem(Instance world, DMCNpc npc)
	{
		if (npc.golem != null)
		{
			return;
		}
		
		final int i = getRandom(GolemSpawn.length);
		final int mobId = GolemSpawn[i][0];
		final int x = GolemSpawn[i][1];
		final int y = GolemSpawn[i][2];
		npc.golem = addSpawn(mobId, x, y, -6117, 0, false, 0, false, world.getId());
		if (noRndWalk)
		{
			npc.golem.setRandomWalking(false);
		}
	}
	
	/**
	 * Validates the sequence of stone interactions.<br>
	 * Checks if the current {@code Npc} matches the required order.<br>
	 * Updates the progress and triggers a visual effect if correct.<br>
	 * Spawns a random golem if the conditions are not met.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param order An array tracking the completion status of each step.
	 * @param npcObj The {@code DMCNpc} object containing state data.
	 * @param world The current {@code Instance} context.
	 */
	protected void checkStone(Npc npc, int[] order, DMCNpc npcObj, Instance world)
	{
		for (int i = 1; i < 7; i++)
		{
			// if there is a non zero value in the precedent step, the sequence is ok
			if ((order[i] == 0) && (order[i - 1] != 0) && (npcObj.order == i) && (npcObj.status == 0))
			{
				order[i] = 1;
				npcObj.status = 1;
				npcObj.isDead = true;
				npc.broadcastPacket(new MagicSkillUse(npc, npc, 5441, 1, 1, 0));
				return;
			}
		}
		
		spawnRndGolem(world, npcObj);
	}
	
	/**
	 * Finalizes the instance and prepares it for completion.<br>
	 * Sets the world status to {@code 10}.<br>
	 * Spawns the Symbol of Truth object.<br>
	 * Removes all room parameters from the world configuration.
	 * @param world The {@code Instance} being modified.
	 */
	protected void endInstance(Instance world)
	{
		world.setStatus(10);
		addSpawn(SOTruth, 148911, 181940, -6117, 16383, false, 0, false, world.getId());
		world.getParameters().remove("StartRoom");
		world.getParameters().remove("Hall");
		world.getParameters().remove("FirstRoom");
		world.getParameters().remove("SecondRoom");
		world.getParameters().remove("ThirdRoom");
		world.getParameters().remove("ForthRoom");
		world.getParameters().remove("FifthRoom");
	}
	
	/**
	 * Checks the status of a Beleth sample in the fifth room.<br>
	 * This method handles the logic for successful or failed interactions with an {@code Npc}.<br>
	 * It updates the room progress and starts the appropriate quest timers based on the result.
	 * @param world The current {@code Instance} where the action occurs.
	 * @param npc The {@code Npc} being interacted with by the player.
	 * @param player The {@code Player} who triggered the interaction.
	 */
	protected void checkBelethSample(Instance world, Npc npc, Player player)
	{
		final DMCRoom fifthRoom = world.getParameters().getObject("FifthRoom", DMCRoom.class);
		for (DMCNpc mob : fifthRoom.npcList)
		{
			if (mob.npc == npc)
			{
				if (mob.count == 0)
				{
					mob.count = 1;
					if (mob.status == 1)
					{
						mob.npc.broadcastPacket(new NpcSay(mob.npc.getObjectId(), ChatType.NPC_GENERAL, mob.npc.getId(), getRandomEntry(_successChat)));
						fifthRoom.founded += 1;
						startScriptTimer("decayMe", 1500, npc, player);
					}
					else
					{
						fifthRoom.reset = 1;
						mob.npc.disableCoreAI(false);
						mob.npc.getAI().setIntentionAttack(player);
						mob.npc.broadcastPacket(new NpcSay(mob.npc.getObjectId(), ChatType.NPC_GENERAL, mob.npc.getId(), getRandomEntry(_faildChat)));
						startScriptTimer("decayChatBelethSamples", 4000, npc, player);
						startScriptTimer("decayBelethSamples", 4500, npc, player);
					}
				}
				else
				{
					return;
				}
			}
		}
	}
	
	/**
	 * Handles the logic for when a sample is killed in the fifth room.<br>
	 * It updates the count of decayed samples and checks if the instance should end.<br>
	 * If all conditions are met, it may start a respawn timer or finish the instance.
	 * @param world The {@code Instance} where the action occurs.
	 * @param npc The {@code Npc} that was just killed.
	 */
	protected void killedBelethSample(Instance world, Npc npc)
	{
		int decayedSamples = 0;
		final DMCRoom fifthRoom = world.getParameters().getObject("FifthRoom", DMCRoom.class);
		for (DMCNpc mob : fifthRoom.npcList)
		{
			if (mob.npc == npc)
			{
				decayedSamples += 1;
				mob.count = 2;
			}
			else
			{
				if (mob.count == 2)
				{
					decayedSamples += 1;
				}
			}
		}
		
		if (fifthRoom.reset == 1)
		{
			for (DMCNpc mob : fifthRoom.npcList)
			{
				if ((mob.count == 0) || ((mob.status == 1) && (mob.count != 2)))
				{
					decayedSamples += 1;
					mob.npc.decayMe();
					mob.count = 2;
				}
			}
			
			if (decayedSamples == 7)
			{
				startScriptTimer("respawnFifth", 6000, npc);
			}
		}
		else
		{
			if ((fifthRoom.reset == 0) && (fifthRoom.founded == 3))
			{
				for (DMCNpc mob : fifthRoom.npcList)
				{
					mob.npc.decayMe();
				}
				
				endInstance(world);
			}
		}
	}
	
	/**
	 * Checks if all stones in the second room have been collected.<br>
	 * It iterates through the list of NPCs in the {@code SecondRoom}.<br>
	 * If any NPC is still alive, it returns {@code false}.<br>
	 * Otherwise, it returns {@code true}.
	 * @param world The {@code Instance} containing the room parameters.
	 * @return {@code true} if all stones are done, {@code false} otherwise.
	 */
	protected boolean allStonesDone(Instance world)
	{
		final DMCRoom secondRoom = world.getParameters().getObject("SecondRoom", DMCRoom.class);
		for (DMCNpc mob : secondRoom.npcList)
		{
			if (mob.isDead)
			{
				continue;
			}
			
			return false;
		}
		
		return true;
	}
	
	/**
	 * Removes the monoliths from the second room.<br>
	 * This method iterates through all NPCs in the {@code SecondRoom}.<br>
	 * It calls {@code decayMe()} on each NPC to remove them from the world.
	 * @param world The {@code Instance} containing the instance parameters.
	 */
	protected void removeMonoliths(Instance world)
	{
		final DMCRoom secondRoom = world.getParameters().getObject("SecondRoom", DMCRoom.class);
		for (DMCNpc mob : secondRoom.npcList)
		{
			mob.npc.decayMe();
		}
	}
	
	/**
	 * Checks if a specific {@code Npc} should trigger a door opening.<br>
	 * This method verifies the kill order of mobs in the fourth room.<br>
	 * It opens doors sequentially and proceeds to the next area when all are met.
	 * @param world The current {@code Instance} context.
	 * @param npc The {@code Npc} being checked for its specific order.
	 */
	protected void chkShadowColumn(Instance world, Npc npc)
	{
		final DMCRoom forthRoom = world.getParameters().getObject("ForthRoom", DMCRoom.class);
		for (DMCNpc mob : forthRoom.npcList)
		{
			if (mob.npc == npc)
			{
				for (int i = 0; i < 7; i++)
				{
					if ((mob.order == i) && (forthRoom.counter == i))
					{
						world.openCloseDoor(W1 + i, true);
						forthRoom.counter += 1;
						if (forthRoom.counter == 7)
						{
							runThirdRoom2(world);
						}
					}
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It checks the current instance status and triggers progression events.<br>
	 * Progression includes spawning new groups, opening doors, or changing room statuses.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			final int status = world.getStatus();
			if (status == 0)
			{
				if (checkKillProgress(npc, world.getParameters().getObject("StartRoom", DMCRoom.class)))
				{
					runHall(world);
				}
			}
			
			if (status == 1)
			{
				if (checkKillProgress(npc, world.getParameters().getObject("Hall", DMCRoom.class)))
				{
					runFirstRoom(world);
				}
			}
			
			if (status == 2)
			{
				if (checkKillProgress(npc, world.getParameters().getObject("FirstRoom", DMCRoom.class)))
				{
					runHall2(world);
				}
			}
			
			if (status == 3)
			{
				if (checkKillProgress(npc, world.getParameters().getObject("Hall", DMCRoom.class)))
				{
					runSecondRoom(world);
				}
			}
			
			if (status == 4)
			{
				final DMCRoom secondRoom = world.getParameters().getObject("SecondRoom", DMCRoom.class);
				for (DMCNpc mob : secondRoom.npcList)
				{
					if (mob.golem == npc)
					{
						mob.golem = null;
					}
				}
			}
			
			if (status == 5)
			{
				if (checkKillProgress(npc, world.getParameters().getObject("Hall", DMCRoom.class)))
				{
					runThirdRoom(world);
				}
			}
			
			if (status == 6)
			{
				if (checkKillProgress(npc, world.getParameters().getObject("ThirdRoom", DMCRoom.class)))
				{
					runForthRoom(world);
				}
			}
			
			if (status == 7)
			{
				chkShadowColumn(world, npc);
			}
			
			if (status == 8)
			{
				if (checkKillProgress(npc, world.getParameters().getObject("ThirdRoom2", DMCRoom.class)))
				{
					runFifthRoom(world);
				}
			}
			
			if (status == 9)
			{
				killedBelethSample(world, npc);
			}
		}
	}
	
	/**
	 * Handles the logic when a player attacks an {@code Npc}.<br>
	 * This method updates AI intentions and handles specific room triggers.<br>
	 * It also manages special spawns based on world status.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the target.
	 * @param isSummon Whether the attack was performed by a summoned entity.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			final int status = world.getStatus();
			if (status == 7)
			{
				final DMCRoom forthRoom = world.getParameters().getObject("ForthRoom", DMCRoom.class);
				for (DMCNpc mob : forthRoom.npcList)
				{
					if (mob.npc == npc)
					{
						if (mob.npc.isCoreAIDisabled())
						{
							mob.npc.disableCoreAI(false);
							mob.npc.getAI().setIntentionAttack(attacker);
						}
						
						if (mob.npc.isInvul() && (getRandom(100) < 12) && !mob.npc.getVariables().getBoolean("DCM_GUARD_SPAWNED", false))
						{
							mob.npc.getVariables().set("DCM_GUARD_SPAWNED", true);
							addSpawn(getRandomEntry(BM), attacker.getX(), attacker.getY(), attacker.getZ(), 0, false, 0, false, world.getId());
						}
					}
				}
			}
			
			if (status == 9)
			{
				checkBelethSample(world, npc, attacker);
			}
		}
	}
	
	/**
	 * Handles the logic for when a player talks to an NPC for the first time.<br>
	 * This method triggers specific events based on the {@code Npc} ID.<br>
	 * It can open doors, spawn mobs, or give items to the {@code Player}.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code null} value after processing the logic.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			if (world.getStatus() == 4)
			{
				final DMCRoom secondRoom = world.getParameters().getObject("SecondRoom", DMCRoom.class);
				for (DMCNpc mob : secondRoom.npcList)
				{
					if (mob.npc == npc)
					{
						checkStone(npc, secondRoom.Order, mob, world);
					}
				}
				
				final boolean allStonesDone = allStonesDone(world);
				if (allStonesDone)
				{
					removeMonoliths(world);
					runHall3(world);
				}
			}
			
			if ((npc.getId() == SOTruth) && (world.getStatus() == 10))
			{
				npc.showChatWindow(player);
				
				if (!hasQuestItems(player, CC))
				{
					giveItems(player, CC, 1);
				}
			}
		}
		
		return "";
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to an {@code Npc}.<br>
	 * If the NPC is {@code YIYEN}, the player enters the instance.<br>
	 * If the NPC is {@code SOTruth}, the player is teleported out of the instance.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the talk.
	 * @return A {@code String} value, which is usually empty.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if (npcId == YIYEN)
		{
			if (checkConditions(player))
			{
				enterInstance(player, npc, TEMPLATE_ID);
			}
		}
		else if (npcId == SOTruth)
		{
			final Instance world = npc.getInstanceWorld();
			if (world != null)
			{
				teleportPlayerOut(player, world);
			}
		}
		
		return "";
	}
	
	/**
	 * This is the main entry point for the {@code DarkCloudMansion} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DarkCloudMansion();
	}
}
