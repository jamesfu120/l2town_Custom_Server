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
package ai.areas.PavelArchaic;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the {@code PavelArchaic} NPC.<br>
 * It handles specific actions and logic for this entity within its designated area.
 * @author Gnacik, St3eT
 */
public class PavelArchaic extends Script
{
	// private static final int SAFETY_DEVICE = 18917; // Pavel Safety Device
	private static final int PINCER_GOLEM = 22801; // Cruel Pincer Golem
	private static final int PINCER_GOLEM2 = 22802; // Cruel Pincer Golem
	private static final int PINCER_GOLEM3 = 22803; // Cruel Pincer Golem
	private static final int JACKHAMMER_GOLEM = 22804; // Horrifying Jackhammer Golem
	
	/**
	 * Private constructor for the {@code PavelArchaic} class.<br>
	 * This constructor initializes the script and registers specific NPC IDs.<br>
	 * It ensures that the required safety devices and golems are correctly mapped.
	 */
	private PavelArchaic()
	{
		addKillId(/* SAFETY_DEVICE, */ PINCER_GOLEM, JACKHAMMER_GOLEM);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for spawning new entities based on the kill event.
	 * @param npc The {@code Npc} that was just defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the {@code Npc} was a summoned entity.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(100) < 70)
		{
			final int npcX = npc.getX();
			final int npcY = npc.getY();
			final int npcZ = npc.getZ();
			final int npcHeading = npc.getHeading();
			
			final Npc golem1 = addSpawn(PINCER_GOLEM2, npcX, npcY, npcZ + 10, npcHeading, false, 0, false);
			addAttackPlayerDesire(golem1, killer);
			
			final Npc golem2 = addSpawn(PINCER_GOLEM3, npcX, npcY, npcZ + 10, npcHeading, false, 0, false);
			addAttackPlayerDesire(golem2, killer);
		}
	}
	
	/**
	 * This is the entry point for the {@code PavelArchaic} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new PavelArchaic();
	}
}
