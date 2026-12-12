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
package instances.TaintedDimension;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This class defines the logic for the {@code TaintedDimension} instance zone.<br>
 * It handles the scripts and behaviors specific to this area.
 * @author St3eT
 */
public class TaintedDimension extends InstanceScript
{
	// NPCs
	private static final int MYSTERIOUS_PRIEST = 33361;
	private static final int WARD = 33137;
	private static final int HUMAN_1 = 33365;
	private static final int HUMAN_2 = 33366;
	private static final int HUMAN_3 = 33367;
	private static final int HUMAN_4 = 33369;
	private static final int MONSTER_1 = 19117;
	private static final int MONSTER_2 = 19118;
	private static final int[] VICTIMS =
	{
		33364,
		33365,
		33366,
		33367,
		33368,
		33369,
		33370,
		33371,
		33372,
	};
	private static final int[] CORPSES =
	{
		33373,
		33374,
		33375,
		33376,
		33377,
	};
	
	// Skills
	private static final SkillHolder REVIVE_SKILL = new SkillHolder(14265, 1);
	private static final SkillHolder LEADER_KILL_SKILL = new SkillHolder(14497, 1);
	private static final SkillHolder WARD_BOOM_SKILL = new SkillHolder(14496, 1);
	private static final SkillHolder WARD_BIG_BOOM_SKILL = new SkillHolder(14501, 1);
	
	// Locations
	private static final Location[] WARD_LOCATIONS =
	{
		new Location(183914, 85930, -7748),
		new Location(183848, 85976, -7759),
		new Location(183976, 85928, -7759),
		new Location(183848, 85896, -7759),
		new Location(183912, 85864, -7759),
		new Location(183928, 85992, -7759),
	};
	
	// Misc
	private static final NpcStringId[] MONSTER_SAY =
	{
		NpcStringId.UH_AH_AH_AH_AH,
		NpcStringId.AH_UH_AH_UH_AH,
		NpcStringId.KRRRR_2,
		NpcStringId.AH_AH_AH_UH_UH_3,
	};
	private static final int TEMPLATE_ID = 192;
	
	/**
	 * Initializes the {@code TaintedDimension} instance script.<br>
	 * This constructor sets up the required spawn IDs and event listeners.<br>
	 * It registers the corpses, NPCs, and specific ward events for the zone.
	 */
	public TaintedDimension()
	{
		super(TEMPLATE_ID);
		addSpawnId(CORPSES);
		addSpawnId(MYSTERIOUS_PRIEST, HUMAN_1, HUMAN_2, HUMAN_3, HUMAN_4, MONSTER_1, MONSTER_2);
		addEventReceivedId(WARD, MYSTERIOUS_PRIEST);
	}
	
	/**
	 * Handles specific logic when a timer event is triggered.<br>
	 * This method executes actions based on the {@code event} string name.<br>
	 * It manages NPC behaviors, skill casts, and instance progression.
	 * @param event The unique identifier for the timer event to process.
	 * @param npc The {@code Npc} entity that triggered the timer.
	 * @param player The {@code Player} entity involved in the event, if any.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (event)
			{
				case "LEADER_ACTION_1":
				{
					addSkillCastDesire(npc, npc, REVIVE_SKILL, 23);
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.GREAT_GODDESS_OF_DESTRUCTION);
					startScriptTimer("LEADER_ACTION_2", 3000, npc);
					break;
				}
				case "LEADER_ACTION_2":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DRINK_THE_SACRIFICE_OF_BLOOD_THAT_WE_HAVE);
					startScriptTimer("LEADER_ACTION_3", 3000, npc);
					break;
				}
				case "LEADER_ACTION_3":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.AND_BRING_DOWN_THE_HAMMER_OF_JUSTICE);
					npc.broadcastEvent("SCE_ARKAN_RUMBLE", 3000, null);
					startScriptTimer("LEADER_ACTION_4", 4000, npc);
					break;
				}
				case "LEADER_ACTION_4":
				{
					npc.broadcastSocialAction(1);
					startScriptTimer("LEADER_ACTION_5", 6000, npc);
					break;
				}
				case "LEADER_ACTION_5":
				{
					addSkillCastDesire(npc, npc, LEADER_KILL_SKILL, 23);
					instance.getAliveNpcs(VICTIMS).forEach(victim -> victim.doDie(null));
					npc.broadcastEvent("SCE_COMPLETED", 3000, null);
					break;
				}
				case "WARD_SKILL_TIMER":
				{
					addSkillCastDesire(npc, npc, WARD_BOOM_SKILL, 23);
					break;
				}
				case "WARD_BOOM_TIMER":
				{
					addSkillCastDesire(npc, npc, WARD_BIG_BOOM_SKILL, 23);
					break;
				}
				case "WARD_MONSTER_TIMER":
				{
					final int x = npc.getX();
					final int y = npc.getY();
					final int z = npc.getZ();
					final int instanceId = instance.getId();
					for (int i = 0; i < 4; i++)
					{
						addSpawn(MONSTER_1, (x + getRandom(-200, 200)), (y + getRandom(-200, 200)), z, 0, false, 0, false, instanceId);
					}
					
					for (int i = 0; i < 3; i++)
					{
						addSpawn(MONSTER_2, (x + getRandom(-200, 200)), (y + getRandom(-200, 200)), z, 0, false, 0, false, instanceId);
					}
					
					startScriptTimer("INSTANCE_FINISH", 6000, npc);
					break;
				}
				case "MONSTER_SAY":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(MONSTER_SAY));
					break;
				}
				case "HUMAN_1_SAY":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.PLEASE_LET_US_GO);
					break;
				}
				case "HUMAN_2_SAY":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_DON_T_WANNA_DIE);
					break;
				}
				case "HUMAN_3_SAY":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.OH_EINHASAD);
					break;
				}
				case "HUMAN_4_SAY":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DIRTY_SHILEN_S_DOGS);
					break;
				}
				case "INSTANCE_FINISH":
				{
					instance.finishInstance(0);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * This method checks for the {@code enterInstance} event to initiate entry logic.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} object associated with the event.
	 * @param player The {@code Player} object involved in the event.
	 * @return The result of the super class {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("enterInstance"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
		}
		
		return null;
	}
	
	/**
	 * This method is called when an {@code Npc} spawns in the instance.<br>
	 * It initializes specific behaviors and timers based on the NPC ID.<br>
	 * For example, it sets up leader actions or speech timers for various NPCs.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (npc.getId())
			{
				case MYSTERIOUS_PRIEST:
				{
					if (npc.getParameters().getBoolean("isLeader", false))
					{
						startScriptTimer("LEADER_ACTION_1", 10000, npc);
						int actionId = 0;
						for (Location loc : WARD_LOCATIONS)
						{
							final Npc ward = addSpawn(WARD, loc, false, 0, false, instance.getId());
							ward.getVariables().set("ACTION_ID", actionId);
							actionId++;
						}
					}
					break;
				}
				case HUMAN_1:
				{
					startScriptTimer("HUMAN_1_SAY", getRandom(10, 14) * 1000, npc);
					break;
				}
				case HUMAN_2:
				{
					startScriptTimer("HUMAN_2_SAY", getRandom(6, 10) * 1000, npc);
					break;
				}
				case HUMAN_3:
				{
					startScriptTimer("HUMAN_3_SAY", getRandom(6, 11) * 1000, npc);
					break;
				}
				case HUMAN_4:
				{
					startScriptTimer("HUMAN_4_SAY", getRandom(5, 9) * 1000, npc);
					break;
				}
				case MONSTER_1:
				case MONSTER_2:
				{
					startScriptTimer("MONSTER_SAY", getRandom(15, 18) * 1000, npc);
					break;
				}
				default:
				{
					npc.setRandomAnimation(false);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles events received by an {@code Npc} within the instance.<br>
	 * This method processes specific logic for the {@code WARD} and {@code MYSTERIOUS_PRIEST} NPCs.<br>
	 * It manages timers and dialogue based on incoming event types.
	 * @param event The name of the event being triggered.
	 * @param sender The {@code Npc} that sent the event.
	 * @param receiver The {@code Npc} receiving the event.
	 * @param reference The {@code WorldObject} associated with the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEventReceived(String event, Npc sender, Npc receiver, WorldObject reference)
	{
		final Instance instance = receiver.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (receiver.getId())
			{
				case WARD:
				{
					if (event.equals("SCE_ARKAN_RUMBLE"))
					{
						final int actionId = receiver.getVariables().getInt("ACTION_ID", -1);
						if (actionId >= 0)
						{
							if (actionId == 0)
							{
								startScriptTimer("WARD_BOOM_TIMER", 7000, receiver);
								startScriptTimer("WARD_MONSTER_TIMER", 20000, receiver);
							}
							else
							{
								startScriptTimer("WARD_SKILL_TIMER", actionId * 1000, receiver);
							}
						}
					}
					break;
				}
				case MYSTERIOUS_PRIEST:
				{
					if (event.equals("SCE_ARKAN_RUMBLE"))
					{
						receiver.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.FOR_THE_DESTRUCTION_AND_RESURRECTION);
					}
					else if (event.equals("SCE_COMPLETED"))
					{
						receiver.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DEAR_THE_GODDESS_OF_DESTRUCTION_THE_LIGHT_AND_THEIR_CREATURES_FEAR_YOU);
						receiver.broadcastSocialAction(1);
					}
					break;
				}
			}
		}
		
		return super.onEventReceived(event, sender, receiver, reference);
	}
	
	/**
	 * This is the main entry point for the {@code TaintedDimension} class.<br>
	 * It initializes a new instance of the class to start the script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new TaintedDimension();
	}
}
