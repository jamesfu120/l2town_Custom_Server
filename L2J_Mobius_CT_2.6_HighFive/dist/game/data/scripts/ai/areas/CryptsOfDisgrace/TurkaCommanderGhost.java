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
package ai.areas.CryptsOfDisgrace;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This class defines the artificial intelligence behavior for the Turka Commander's Ghost.<br>
 * It handles the specific actions and logic for this NPC within the Crypts of Disgrace area.
 * @author Altur
 */
public class TurkaCommanderGhost extends Script
{
	// NPC
	private static final int TURKA_COMMANDER_GHOST = 22707;
	
	// Misc
	private static final String SHOUT_TIMER = "shout";
	
	/**
	 * Private constructor for the {@code TurkaCommanderGhost} class.<br>
	 * This constructor initializes the required spawn and kill IDs.<br>
	 * It prevents other classes from creating new instances of this script.
	 */
	private TurkaCommanderGhost()
	{
		addSpawnId(TURKA_COMMANDER_GHOST);
		addKillId(TURKA_COMMANDER_GHOST);
	}
	
	/**
	 * Handles specific events for the {@code TurkaCommanderGhost} script.<br>
	 * It checks if the {@code event} matches the shout timer.<br>
	 * If valid, it makes the {@code Npc} broadcast a message to nearby players.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals(SHOUT_TIMER) && (npc != null) && !npc.isDead())
		{
			npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.ALL_WILL_PAY_A_SEVERE_PRICE_TO_ME_AND_THESE_HERE);
		}
	}
	
	/**
	 * This method is called when the {@code Npc} first appears in the world.<br>
	 * It triggers a shout message and starts a quest timer.
	 * @param npc The {@code Npc} instance that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.WHO_HAS_AWAKENED_US_FROM_OUR_SLUMBER);
		startScriptTimer(SHOUT_TIMER, 5000, npc);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for what happens after the death.<br>
	 * The NPC will broadcast a specific message to nearby players.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was triggered by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.ALL_IS_VANITY_BUT_THIS_CANNOT_BE_THE_END);
	}
	
	/**
	 * This is the main entry point for the {@code TurkaCommanderGhost} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new TurkaCommanderGhost();
	}
}
