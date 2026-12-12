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
package ai.areas.Wastelands;

import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.FriendlyNpc;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the artificial intelligence logic for entities within the Wastelands area.<br>
 * This {@code Script} manages specific behaviors and interactions for NPCs in this region.
 * @author St3eT
 */
public class Wastelands extends Script
{
	// NPCs
	private static final int JOEL = 33516;
	private static final int SCHUAZEN = 33517;
	private static final int COMMANDER = 33434;
	private static final int GUARD = 33437;
	private static final int DECO_GUARD = 19140; // Antharas Decoration 5
	private static final int DECO_GUARD2 = 19163; // Wastelands Decoration 1
	private static final int REGENERATED_KANILOV = 27459;
	private static final int REGENERATED_POSLOF = 27460;
	private static final int SAKUM = 27453;
	private static final int COMMANDO = 19126;
	private static final int COMMANDO_CAPTAIN = 19127;
	
	// Misc
	private static final NpcStringId[] GUARD_SHOUT =
	{
		NpcStringId.ATTACK_2,
		NpcStringId.FOLLOW_ME_3
	};
	
	// Locations
	private static final Location GUARD_POSLOF_LOC = new Location(-29474, 187083, -3912);
	private static final Location[] COMMANDO_SAKUM_LOC =
	{
		new Location(-36525, 192032, -3640),
		new Location(-36160, 191912, -3640),
		new Location(-36371, 191370, -3632),
		new Location(-36765, 191759, -3632),
	};
	private static final Location[] COMMANDO_CAPTAIN_SAKUM_LOC =
	{
		new Location(-36683, 191475, -3632),
		new Location(-36131, 191574, -3632),
	};
	
	/**
	 * Initializes the {@code Wastelands} script.<br>
	 * This constructor registers specific NPC IDs for spawning and interaction events.
	 */
	private Wastelands()
	{
		addKillId(REGENERATED_POSLOF, SAKUM);
		addSpawnId(COMMANDER, GUARD, DECO_GUARD, REGENERATED_KANILOV, REGENERATED_POSLOF, SAKUM);
		addCreatureSeeId(JOEL, SCHUAZEN, COMMANDO, COMMANDO_CAPTAIN);
	}
	
	/**
	 * Handles specific script events for NPCs in the Wastelands area.<br>
	 * This method processes attack behaviors based on the event type.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || !npc.isSpawned())
		{
			return null;
		}
		
		switch (event)
		{
			case "START_ATTACK":
			{
				startAttack(npc);
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific timer events for NPCs in the Wastelands area.<br>
	 * This method processes social actions and attack behaviors based on the event type.
	 * @param event The name of the timer event to trigger.
	 * @param params The {@code StatSet} parameters of the timer.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if ((npc == null) || !npc.isSpawned())
		{
			return;
		}
		
		switch (event)
		{
			case "SOCIAL_SHOW":
			{
				npc.broadcastSocialAction(4);
				npc.broadcastSay(ChatType.NPC_GENERAL, GUARD_SHOUT[getRandom(2)], 1000);
				World.forEachVisibleObjectInRange(npc, Npc.class, 500, guard ->
				{
					if (guard.getId() == GUARD)
					{
						startScriptTimer("SOCIAL_ACTION", getRandom(2500, 3500), guard);
					}
				});
				break;
			}
			case "SOCIAL_ACTION":
			{
				npc.broadcastSocialAction(4);
				break;
			}
			case "START_ATTACK":
			{
				startAttack(npc);
				break;
			}
			case "COMMANDER_ATTACK":
			{
				final Attackable sakum = params.getObject("sakum", Attackable.class);
				if (sakum.isSpawned() && !sakum.isDead() && npc.isSpawned() && !npc.isDead())
				{
					if (params.getBoolean("captain", false))
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HOW_DARE_YOU_ATTACK);
					}
					
					npc.reduceCurrentHp(1, sakum, null); // TODO: Find better way for attack
					sakum.reduceCurrentHp(1, npc, null);
					notifyEvent("START_ATTACK", npc, null);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method checks if the creature is a {@code Player}.<br>
	 * It starts a quest timer if the {@code Npc} is not currently in an attack intention.
	 * @param npc The {@code Npc} that spotted the creature.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer() && (npc.getAI().getIntention() != Intention.ATTACK))
		{
			startScriptTimer("START_ATTACK", 250, npc);
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is spawned into the world.<br>
	 * This method performs specific actions based on the NPC's unique ID.<br>
	 * It manages animations, quest timers, and special spawn events.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		switch (npc.getId())
		{
			case COMMANDER:
			{
				startScriptTimer("SOCIAL_SHOW", 13000, npc, true);
				npc.setRandomAnimation(false);
				break;
			}
			case REGENERATED_KANILOV:
			case REGENERATED_POSLOF:
			{
				final int guardId = npc.getId() == REGENERATED_KANILOV ? JOEL : SCHUAZEN;
				final FriendlyNpc guard = World.getFirstVisibleObjectInRange(npc, FriendlyNpc.class, 500, obj -> obj.getId() == guardId);
				
				if (guard != null)
				{
					final int currentGuardId = guard.getId();
					if (currentGuardId == SCHUAZEN)
					{
						addSpawn(DECO_GUARD2, GUARD_POSLOF_LOC);
					}
					
					guard.broadcastSay(ChatType.NPC_GENERAL, currentGuardId == JOEL ? NpcStringId.AH_REGENERATOR_POSLOF_APPEARED_AGAIN : NpcStringId.AH_REGENERATOR_KANILOV_APPEARED_AGAIN);
					notifyEvent("START_ATTACK", guard, null);
				}
				break;
			}
			case SAKUM:
			{
				manageCommando(npc.asAttackable());
				break;
			}
			case GUARD:
			case DECO_GUARD:
			{
				npc.setRandomAnimation(false);
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles specific logic for removing nearby guards based on the NPC type.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		switch (npcId)
		{
			case REGENERATED_POSLOF:
			{
				World.forEachVisibleObjectInRange(npc, Attackable.class, 1000, guard ->
				{
					if ((guard.getId() == DECO_GUARD2))
					{
						guard.deleteMe();
					}
				});
				break;
			}
			case SAKUM:
			{
				World.forEachVisibleObjectInRange(npc, Attackable.class, 1000, guard ->
				{
					final int guardId = guard.getId();
					if ((guardId == COMMANDO) || (guardId == COMMANDO_CAPTAIN))
					{
						guard.deleteMe();
					}
				});
				break;
			}
		}
	}
	
	/**
	 * Handles logic when a creature dies.<br>
	 * This method checks for nearby {@code SAKUM} objects to manage them.
	 * @param event The {@code OnCreatureDeath} event containing the target.
	 */
	@RegisterEvent(EventType.ON_CREATURE_DEATH)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(COMMANDO)
	@Id(COMMANDO_CAPTAIN)
	public void onCreatureKill(OnCreatureDeath event)
	{
		final Attackable guard = event.getTarget().asAttackable();
		
		final Attackable sakum = World.getFirstVisibleObjectInRange(guard, Attackable.class, 1000, obj -> obj.getId() == SAKUM);
		
		if (sakum != null)
		{
			manageCommando(sakum);
		}
	}
	
	/**
	 * Makes the guard attack its regenerated monster or the commandos of Sakum.<br>
	 * When the monster is not visible yet, the attack is tried again after 5 seconds.
	 * @param npc The guard {@code Npc} that starts the attack.
	 */
	private void startAttack(Npc npc)
	{
		final Attackable guard = npc.asAttackable();
		final int attackId;
		
		final int guardId = guard.getId();
		switch (guardId)
		{
			case JOEL:
			{
				attackId = REGENERATED_KANILOV;
				break;
			}
			case SCHUAZEN:
			{
				attackId = REGENERATED_POSLOF;
				break;
			}
			case COMMANDO:
			case COMMANDO_CAPTAIN:
			{
				attackId = SAKUM;
				break;
			}
			default:
			{
				attackId = 0;
				break;
			}
		}
		
		if (attackId > 0)
		{
			final Monster monster = World.getFirstVisibleObjectInRange(guard, Monster.class, 1000, obj -> obj.getId() == attackId);
			
			if (monster != null)
			{
				World.forEachVisibleObjectInRange(guard, Npc.class, 1000, chars ->
				{
					if (chars.getId() == attackId)
					{
						addAttackDesire(guard, chars);
						return;
					}
				});
				
				if ((guardId != COMMANDO) && (guardId != COMMANDO_CAPTAIN))
				{
					guard.setInvul(true);
				}
				
				if (guardId == SCHUAZEN)
				{
					final FriendlyNpc decoGuard = World.getFirstVisibleObjectInRange(guard, FriendlyNpc.class, 500, obj -> obj.getId() == DECO_GUARD2);
					
					if (decoGuard != null)
					{
						decoGuard.setInvul(true);
					}
				}
			}
			else
			{
				startScriptTimer("START_ATTACK", 5000, guard);
			}
		}
	}
	
	/**
	 * Handles the spawning logic for commando units based on the {@code sakum} state.<br>
	 * It updates the {@code GUARD_COUNT} variable and spawns new enemies when it reaches zero.<br>
	 * This method also manages the transition between standard commandos and captains.
	 * @param sakum The {@code Attackable} entity being managed.
	 */
	private void manageCommando(Attackable sakum)
	{
		int guardCount = sakum.getVariables().getInt("GUARD_COUNT", 0);
		guardCount--;
		
		if (guardCount <= 0)
		{
			if (sakum.getVariables().getBoolean("GUARD_CAPTAIN", false))
			{
				sakum.getVariables().set("GUARD_COUNT", COMMANDO_CAPTAIN_SAKUM_LOC.length);
				sakum.getVariables().set("GUARD_CAPTAIN", false);
				final StatSet captainParams = new StatSet();
				captainParams.set("sakum", sakum);
				captainParams.set("captain", true);
				for (Location loc : COMMANDO_CAPTAIN_SAKUM_LOC)
				{
					startScriptTimer("COMMANDER_ATTACK", captainParams, 1500, addSpawn(COMMANDO_CAPTAIN, loc).asAttackable());
				}
			}
			else
			{
				sakum.getVariables().set("GUARD_COUNT", COMMANDO_SAKUM_LOC.length);
				sakum.getVariables().set("GUARD_CAPTAIN", true);
				final StatSet commandoParams = new StatSet();
				commandoParams.set("sakum", sakum);
				for (Location loc : COMMANDO_SAKUM_LOC)
				{
					startScriptTimer("COMMANDER_ATTACK", commandoParams, 1500, addSpawn(COMMANDO, loc).asAttackable());
				}
			}
		}
		else
		{
			sakum.getVariables().set("GUARD_COUNT", guardCount);
		}
	}
	
	/**
	 * This is the entry point for the {@code Wastelands} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Wastelands();
	}
}
