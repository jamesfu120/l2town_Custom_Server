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
package ai.areas.AntharasLair;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code Bloody Karik}, {@code Bloody Berserker} and {@code Bloody Karinness} encounters within the {@code Antharas Lair} area.<br>
 * One dead one in fifteen leaves five more of its kind behind, and those five never chain again.
 * @author Trevor The Third, Altur
 */
public class BloodyKarik extends Script
{
	// NPCs
	private static final int[] BLOODY_MOBS =
	{
		22854, // Bloody Karik
		22855, // Bloody Berserker
		22856 // Bloody Karinness
	};
	
	// Misc
	private static final int SPAWN_COUNT = 5;
	private static final int SPAWN_CHANCE_ONE_IN = 15;
	
	/**
	 * Private constructor for the {@code BloodyKarik} class.<br>
	 * This constructor initializes the script by registering the {@code Bloody Karik}, {@code Bloody Berserker} and {@code Bloody Karinness} NPC triggers.<br>
	 */
	private BloodyKarik()
	{
		addKillId(BLOODY_MOBS);
	}
	
	/**
	 * This method is called when a Bloody Karik, Bloody Berserker or Bloody Karinness is killed by a {@code Player}.<br>
	 * One time in fifteen it spawns five more of its kind that do not chain.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int valBloodyKarik = npc.getScriptValue();
		if (valBloodyKarik >= 1)
		{
			return;
		}
		
		if (getRandom(SPAWN_CHANCE_ONE_IN) != 0)
		{
			return;
		}
		
		final int spawnCount = SPAWN_COUNT;
		for (int i = 0; i < spawnCount; i++)
		{
			final Npc spawn = addSpawn(npc.getId(), npc.getX(), npc.getY(), npc.getZ() + 20, npc.getHeading(), true, 0, true);
			spawn.setScriptValue(valBloodyKarik + 1);
			addAttackPlayerDesire(spawn, killer);
		}
	}
	
	/**
	 * This is the main entry point for the {@code BloodyKarik} class.<br>
	 * It initializes a new instance of the {@code BloodyKarik} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BloodyKarik();
	}
}
