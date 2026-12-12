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
package ai.areas.Aden.ForgottenIsland;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Forgotten Island Ketra Orc and Varka Silenos commanders.<br>
 * A dying commander may leave a Commander's Ghost that attacks the killer, and a dying ghost may leave another one.<br>
 * A ghost that is out of combat despawns after 2 minutes.
 * @author Mobius
 */
public class CommanderGhost extends Script
{
	// NPCs
	private static final int KETRA_COMMANDER = 21752;
	private static final int VARKA_COMMANDER = 21753;
	private static final int KETRA_GHOST = 21754;
	private static final int VARKA_GHOST = 21755;
	
	// Misc
	private static final int COMMANDER_GHOST_CHANCE = 60;
	private static final int GHOST_GHOST_CHANCE = 30;
	private static final int SPAWN_RANGE = 50;
	private static final long DESPAWN_DELAY = 120000;
	
	/**
	 * Private constructor for the {@code CommanderGhost} class.<br>
	 * It registers the commanders and the ghosts for kill events.
	 */
	private CommanderGhost()
	{
		addKillId(KETRA_COMMANDER, VARKA_COMMANDER, KETRA_GHOST, VARKA_GHOST);
	}
	
	/**
	 * Despawns a ghost that is out of combat, otherwise checks again later.
	 * @param event The name of the event being triggered.
	 * @param npc The ghost.
	 * @param player Not used.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (npc != null)
		{
			if (npc.isInCombat())
			{
				startScriptTimer("despawn", DESPAWN_DELAY, npc);
			}
			else
			{
				npc.deleteMe();
			}
		}
	}
	
	/**
	 * Spawns a Commander's Ghost next to the attacker, 60% for a commander and 30% for a ghost.
	 * @param npc The commander or ghost that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon A boolean indicating if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		final boolean isGhost = (npcId == KETRA_GHOST) || (npcId == VARKA_GHOST);
		if (getRandom(100) >= (isGhost ? GHOST_GHOST_CHANCE : COMMANDER_GHOST_CHANCE))
		{
			return;
		}
		
		final Playable attacker = isSummon ? killer.getServitors().values().stream().findFirst().orElse(killer.getPet()) : killer;
		final Npc ghost = addSpawn((npcId == KETRA_COMMANDER) || (npcId == KETRA_GHOST) ? KETRA_GHOST : VARKA_GHOST, attacker.getX() + getRandom(SPAWN_RANGE), attacker.getY() + getRandom(SPAWN_RANGE), attacker.getZ(), 0, false, 0);
		addAttackPlayerDesire(ghost, attacker);
		startScriptTimer("despawn", DESPAWN_DELAY, ghost);
	}
	
	/**
	 * This is the entry point for the {@code CommanderGhost} class.<br>
	 * It initializes a new instance of the {@code CommanderGhost} object.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new CommanderGhost();
	}
}
