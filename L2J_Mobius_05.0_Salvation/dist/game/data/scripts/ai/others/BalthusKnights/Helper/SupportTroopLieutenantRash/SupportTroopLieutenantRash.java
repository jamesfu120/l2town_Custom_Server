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
package ai.others.BalthusKnights.Helper.SupportTroopLieutenantRash;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the {@code SupportTroopLieutenantRash} NPC.<br>
 * It handles the specific logic and actions for this support troop unit.
 * @author Kazumi
 */
public final class SupportTroopLieutenantRash extends Script
{
	// NPCs
	private static final int RASH = 34371;
	
	// Monsters
	private static final int ANTHARAS_TRANSFORM = 24088;
	
	// Misc
	private static final int p_CheckFirstInterval = 1000;
	private static final int p_CheckInterval = 3000;
	
	/**
	 * Initializes the {@code SupportTroopLieutenantRash} script.<br>
	 * Registers the NPC ID for this specific troop lieutenant.
	 */
	public SupportTroopLieutenantRash()
	{
		addSpawnId(RASH);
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
	 * This method is called when the {@code Npc} first appears in the world.<br>
	 * It initializes the behavior for specific instance types.<br>
	 * It sets properties like invulnerability and target selection.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if ((instance != null) && (instance.getTemplateId() == 271))
		{
			npc.setInvul(true);
			npc.setTalkable(false);
			final Npc antharasTrans = instance.getNpc(ANTHARAS_TRANSFORM);
			startScriptTimer("CHECK", p_CheckFirstInterval, npc);
			npc.setRandomWalking(false);
			npc.setTarget(antharasTrans);
		}
	}
	
	/**
	 * This is the entry point for the {@code SupportTroopLieutenantRash} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SupportTroopLieutenantRash();
	}
}
