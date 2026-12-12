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
package ai.areas.FieldOfSilenceAndWhispers;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.managers.ItemManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.taskmanagers.ItemsAutoDestroyTaskManager;

/**
 * Handles the artificial intelligence for the {@code Reed Herb Sower} within the {@code Field of Silence} and {@code Field of Whispers} areas.<br>
 * The sower is an unseen npc that stands in the swamp and, when it is born and every four minutes after, leaves an Ancient Herb on the ground at its feet.<br>
 * A sower that stands above the water level never sows.
 * @author Altur
 */
public class ReedHerbSower extends Script
{
	// NPCs
	private static final int REED_HERB_SOWER = 18936;
	
	// Items
	private static final int ANCIENT_HERB_SLAYER = 14824;
	private static final int ANCIENT_HERB_IMMORTAL = 14825;
	private static final int ANCIENT_HERB_TERMINATOR = 14826;
	private static final int ANCIENT_HERB_GUIDE = 14827;
	
	// Misc
	private static final int SWAMP_MIN_Z = -3800;
	private static final int SWAMP_MAX_Z = -3750;
	private static final int SOWING_PERIOD = 240000; // 4 minutes.
	private static final int ROLL = 100;
	private static final int SLAYER_ROLL = 10;
	private static final int TERMINATOR_ROLL = 25;
	private static final int IMMORTAL_ROLL = 5;
	private static final int GUIDE_ROLL = 50;
	
	/**
	 * Private constructor for the {@code ReedHerbSower} class.<br>
	 * This constructor initializes the script by registering the {@code Reed Herb Sower} NPC trigger.<br>
	 */
	private ReedHerbSower()
	{
		addSpawnId(REED_HERB_SOWER);
	}
	
	/**
	 * Sows again every four minutes.
	 * @param event the timer name
	 * @param npc the sower
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("SOW") && (npc != null))
		{
			sow(npc);
		}
	}
	
	/**
	 * Sows once at birth and starts the four minute cycle.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		sow(npc);
		startScriptTimer("SOW", SOWING_PERIOD, npc, true);
	}
	
	/**
	 * Rolls the four herbs the way the retail sower does: each roll only runs when the one before it failed, and a roll passes when its value is at most its rate.
	 * @param npc the sower
	 */
	private static void sow(Npc npc)
	{
		final int z = npc.getZ();
		if ((z < SWAMP_MIN_Z) || (z > SWAMP_MAX_Z))
		{
			return;
		}
		
		if (Rnd.get(ROLL) <= SLAYER_ROLL)
		{
			leaveHerb(npc, ANCIENT_HERB_SLAYER);
		}
		else if (Rnd.get(ROLL) <= TERMINATOR_ROLL)
		{
			leaveHerb(npc, ANCIENT_HERB_TERMINATOR);
		}
		else if (Rnd.get(ROLL) <= IMMORTAL_ROLL)
		{
			leaveHerb(npc, ANCIENT_HERB_IMMORTAL);
		}
		else if (Rnd.get(ROLL) <= GUIDE_ROLL)
		{
			leaveHerb(npc, ANCIENT_HERB_GUIDE);
		}
	}
	
	/**
	 * Leaves a herb on the ground at the feet of the sower, free for anyone: nobody killed anything, so there is no owner to protect it for.
	 * @param npc the sower
	 * @param itemId the herb
	 */
	private static void leaveHerb(Npc npc, int itemId)
	{
		final Item herb = ItemManager.createItem(ItemProcessType.NONE, itemId, 1, null, npc);
		if (herb == null)
		{
			return;
		}
		
		herb.dropMe(npc, (npc.getX() + Rnd.get((Npc.RANDOM_ITEM_DROP_LIMIT * 2) + 1)) - Npc.RANDOM_ITEM_DROP_LIMIT, (npc.getY() + Rnd.get((Npc.RANDOM_ITEM_DROP_LIMIT * 2) + 1)) - Npc.RANDOM_ITEM_DROP_LIMIT, npc.getZ() + 20);
		if (GeneralConfig.HERB_AUTO_DESTROY_TIME > 0)
		{
			ItemsAutoDestroyTaskManager.getInstance().addItem(herb);
		}
	}
	
	/**
	 * Main entry point for the ReedHerbSower script.
	 * @param args Command line arguments (unused).
	 */
	public static void main(String[] args)
	{
		new ReedHerbSower();
	}
}
