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
package ai.others.Servitors;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence for the {@code GolemTrader} NPC.<br>
 * It handles the specific behaviors and logic required for a trader type servitor.
 * @author Zoey76
 */
public class GolemTrader extends Script
{
	// NPC
	private static final int GOLEM_TRADER = 13128;
	
	/**
	 * Private constructor for the {@code GolemTrader} class.<br>
	 * This prevents other classes from creating new instances of this script.
	 */
	private GolemTrader()
	{
		addSpawnId(GOLEM_TRADER);
	}
	
	/**
	 * This method is called when a new {@code Npc} enters the world.<br>
	 * It sets a timer to remove the NPC after 180000 milliseconds.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.scheduleDespawn(180000);
	}
	
	/**
	 * This is the entry point for the {@code GolemTrader} class.<br>
	 * It initializes a new instance of the {@code GolemTrader}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new GolemTrader();
	}
}
