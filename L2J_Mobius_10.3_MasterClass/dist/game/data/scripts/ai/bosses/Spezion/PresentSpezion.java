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
package ai.bosses.Spezion;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code PresentSpezion} boss.<br>
 * It defines the behaviors and logic for this specific NPC script.
 * @author St3eT
 */
public class PresentSpezion extends Script
{
	// NPCs
	private static final int PRESENT_SPEZION = 32948;
	
	/**
	 * Private constructor for the {@code PresentSpezion} class.<br>
	 * It initializes the spawn ID for this script.<br>
	 * This constructor is not intended to be called from outside the class.
	 */
	private PresentSpezion()
	{
		addSpawnId(PRESENT_SPEZION);
	}
	
	/**
	 * This method is called when the {@code Npc} is first created.<br>
	 * It sets a specific display effect on the entity.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setDisplayEffect(2);
	}
	
	/**
	 * This is the main entry point for the {@code PresentSpezion} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new PresentSpezion();
	}
}
