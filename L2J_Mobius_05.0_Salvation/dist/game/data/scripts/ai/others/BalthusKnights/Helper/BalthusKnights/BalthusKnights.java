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
package ai.others.BalthusKnights.Helper.BalthusKnights;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for {@code BalthusKnights}.<br>
 * It handles the logic and actions performed by these specific NPCs in the game world.
 * @author Kazumi
 */
public final class BalthusKnights extends Script
{
	// NPCs
	private static final int BALTHUS_KNIGHT = 34372;
	
	// Monsters
	private static final int HATCHLING = 24090;
	private static final int GEM_DRAGON_ANTHARAS = 24091;
	
	/**
	 * Initializes the {@code BalthusKnights} script.<br>
	 * Registers the spawn ID for the knight NPC.
	 */
	public BalthusKnights()
	{
		addSpawnId(BALTHUS_KNIGHT);
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ATTACK_NEARBY_START":
			{
				World.forEachVisibleObjectInRange(npc, Monster.class, 200, mob ->
				{
					if ((mob != null) && (!mob.isDead()) && ((mob.getId() == HATCHLING) || (mob.getId() == GEM_DRAGON_ANTHARAS)))
					{
						npc.asAttackable().addDamageHate(mob, 0, 999);
						addAttackDesire(npc, mob);
					}
				});
				break;
			}
			case "ATTACK_NEARBY_LATE":
			{
				World.forEachVisibleObjectInRange(npc, Monster.class, 60, mob ->
				{
					if ((mob != null) && (!mob.isDead()) && ((mob.getId() == HATCHLING) || (mob.getId() == GEM_DRAGON_ANTHARAS)))
					{
						npc.asAttackable().addDamageHate(mob, 0, 999);
						addAttackDesire(npc, mob);
					}
				});
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It handles special logic for specific instance types.<br>
	 * It sets the NPC to invulnerable and schedules monster spawning or hate updates.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if ((instance != null) && (instance.getTemplateId() == 271))
		{
			switch (instance.getStatus())
			{
				case 0:
				{
					npc.setInvul(true);
					addSpawn((Rnd.get(2) == 1) ? GEM_DRAGON_ANTHARAS : HATCHLING, npc.getX(), npc.getY(), npc.getZ(), 0, true, 0, false, instance.getId());
					// Two seconds before the knight attacks nearby hatchlings.
					startScriptTimer("ATTACK_NEARBY_START", 2000, npc);
					break;
				}
				case 3:
				{
					npc.setInvul(true);
					// Two seconds before the knight attacks nearby hatchlings.
					startScriptTimer("ATTACK_NEARBY_LATE", 2000, npc);
					break;
				}
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code BalthusKnights} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BalthusKnights();
	}
}
