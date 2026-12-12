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
package ai.others.BalthusKnights.Helper.BalthusKnightFellow;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the {@code BalthusKnightFellow} NPC.<br>
 * It handles the logic and actions performed by these knights during gameplay.
 * @author Kazumi
 */
public final class BalthusKnightFellow extends Script
{
	// NPCs
	private static final int FELLOW = 34368;
	
	// Monsters
	private static final int ANTHARAS_TRANSFORM = 24088;
	
	// Misc
	private static final int p_CheckFirstInterval = 1000;
	private static final int p_CheckInterval = 3000;
	
	/**
	 * Initializes a new instance of the {@code BalthusKnightFellow} class.<br>
	 * This constructor registers the NPC spawn ID for this script.
	 */
	public BalthusKnightFellow()
	{
		addSpawnId(FELLOW);
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "CHECK":
			{
				final Instance instance = npc.getInstanceWorld();
				if ((instance != null) && (instance.getStatus() < 5))
				{
					if (!npc.isDead() && !npc.isDecayed())
					{
						startScriptTimer("CHECK", p_CheckInterval, npc);
						final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
						addAttackDesire(npc, antharas_trans);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPC IDs.<br>
	 * It sets properties like invulnerability and target selection based on the world instance.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case FELLOW:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
					npc.setRandomWalking(false);
					npc.setTarget(antharas_trans);
					startScriptTimer("CHECK", p_CheckFirstInterval, npc);
				}
				break;
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code BalthusKnightFellow} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BalthusKnightFellow();
	}
}
