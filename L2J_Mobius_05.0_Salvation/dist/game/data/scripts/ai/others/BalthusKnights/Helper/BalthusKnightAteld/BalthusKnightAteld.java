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
package ai.others.BalthusKnights.Helper.BalthusKnightAteld;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class defines the artificial intelligence behavior for the {@code BalthusKnightAteld} NPC.<br>
 * It handles the specific logic and actions performed by this unit during gameplay.
 * @author Kazumi
 */
public final class BalthusKnightAteld extends Script
{
	// NPCs
	private static final int ATELD = 34369;
	
	// Monsters
	private static final int ANTHARAS_TRANSFORM = 24088;
	
	// Skills TODO: Use Balthus Volcanic Destruction on Orfen.
	private static final SkillHolder ElementalSpikeSkill = new SkillHolder(32152, 1);
	
	// Misc
	private static final int p_CheckFirstInterval = 15000;
	private static final int p_CheckInterval = 3000;
	
	/**
	 * Initializes the {@code BalthusKnightAteld} script.<br>
	 * Registers the spawn ID for the NPC.
	 */
	public BalthusKnightAteld()
	{
		addSpawnId(ATELD);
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
						if (antharas_trans != null)
						{
							final double distance = npc.calculateDistance2D(antharas_trans);
							if ((distance > 300) || (distance < 200))
							{
								npc.setRunning();
								addMoveToDesire(npc, antharas_trans.getPointInRange(200, 300), 23);
							}
							else
							{
								addSkillCastDesire(npc, antharas_trans, ElementalSpikeSkill, 20000);
							}
						}
					}
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPC IDs.<br>
	 * It sets properties like invulnerability and targetable status.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case ATELD:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
					if (antharas_trans != null)
					{
						npc.setTarget(antharas_trans);
					}
					
					npc.setInvul(true);
					npc.setTalkable(false);
					npc.setRandomWalking(false);
					npc.setTargetable(false);
					startScriptTimer("CHECK", p_CheckFirstInterval, npc);
				}
				break;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code BalthusKnightAteld} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BalthusKnightAteld();
	}
}
