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
package ai.areas.MonasteryOfSilence;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for {@code EtisVanEtina}.<br>
 * It handles the specific actions and logic for the Head of the Embryo NPC.
 * @author Altur
 */
public class EtisVanEtina extends Script
{
	// NPCs
	private static final int ETIS_VAN_ETINA = 18949;
	private static final int PHANTOM_REAL = 18950;
	private static final int PHANTOM_FAKE = 18951;
	// Misc
	private static final String THINK_TIMER = "THINK";
	private static final String EVT_PHANTOM_REAL_DEAD = "ETIS_PHANTOM_REAL_DEAD";
	private static final String EVT_BOSS_DEAD = "ETIS_BOSS_DEAD";
	private static final int PHASE_NORMAL = 0;
	private static final int PHASE_TRANSFORM = 1;
	private static final int THINK_INTERVAL = 5000;
	private static final int PHANTOM_BROADCAST_RADIUS = 5000;
	
	/**
	 * Initializes the {@code EtisVanEtina} script.<br>
	 * Registers the required IDs for spawning, killing, and receiving events.
	 */
	private EtisVanEtina()
	{
		addSpawnId(ETIS_VAN_ETINA);
		addKillId(ETIS_VAN_ETINA);
		addEventReceivedId(ETIS_VAN_ETINA);
	}
	
	/**
	 * Handles specific logic for the NPC based on triggered events.<br>
	 * This method manages phase transitions and phantom spawning during the {@code THINK_TIMER}.
	 * @param event The name of the event being processed.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance associated with the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals(THINK_TIMER) && (npc != null) && !npc.isDead())
		{
			final int phase = npc.getVariables().getInt("phase", PHASE_NORMAL);
			if ((phase == PHASE_NORMAL) && (npc.getCurrentHp() < (npc.getMaxRecoverableHp() * 0.5)))
			{
				npc.getVariables().set("phase", PHASE_TRANSFORM);
			}
			
			if ((npc.getVariables().getInt("phase", PHASE_NORMAL) == PHASE_TRANSFORM) && !npc.getVariables().getBoolean("phantomsAlive", false))
			{
				final Npc dr = addSpawn(PHANTOM_REAL, npc.getLocation(), true, 0, false, npc.getInstanceId());
				final Npc df = addSpawn(PHANTOM_FAKE, npc.getLocation(), true, 0, false, npc.getInstanceId());
				final WorldObject target = npc.getTarget();
				if ((target != null) && target.isPlayer())
				{
					final int targetId = target.getObjectId();
					if (dr != null)
					{
						dr.getVariables().set("etisTargetId", targetId);
					}
					
					if (df != null)
					{
						df.getVariables().set("etisTargetId", targetId);
					}
				}
				npc.getVariables().set("phantomsAlive", true);
			}
			
			startScriptTimer(THINK_TIMER, THINK_INTERVAL, npc);
		}
	}
	
	/**
	 * This method is called when the {@code Npc} first appears in the world.<br>
	 * It initializes the starting variables for the NPC.<br>
	 * It also starts a recurring timer to handle AI logic.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.getVariables().set("phase", PHASE_NORMAL);
		npc.getVariables().set("phantomsAlive", false);
		startScriptTimer(THINK_TIMER, THINK_INTERVAL, npc);
	}
	
	/**
	 * Handles events received by the NPC script.<br>
	 * This method updates internal variables based on specific event names.<br>
	 * It checks if the {@code receiver} is the boss and marks phantoms as dead.
	 * @param eventName The name of the event being triggered.
	 * @param sender The NPC that sent the event.
	 * @param receiver The NPC receiving the event.
	 * @param reference The {@code WorldObject} associated with the event.
	 * @return The result of the superclass method call.
	 */
	@Override
	public String onEventReceived(String eventName, Npc sender, Npc receiver, WorldObject reference)
	{
		if (eventName.equals(EVT_PHANTOM_REAL_DEAD) && (receiver != null) && (receiver.getId() == ETIS_VAN_ETINA) && !receiver.isDead())
		{
			receiver.getVariables().set("phantomsAlive", false);
		}
		
		return super.onEventReceived(eventName, sender, receiver, reference);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It cancels the active quest timer for the entity.<br>
	 * It also broadcasts a death event to nearby players.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		cancelScriptTimer(THINK_TIMER, npc);
		npc.broadcastEvent(EVT_BOSS_DEAD, PHANTOM_BROADCAST_RADIUS, null);
	}
	
	/**
	 * This is the main entry point for the {@code EtisVanEtina} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new EtisVanEtina();
	}
}
