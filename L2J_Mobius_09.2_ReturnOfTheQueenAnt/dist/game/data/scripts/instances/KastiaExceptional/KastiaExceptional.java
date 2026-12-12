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
package instances.KastiaExceptional;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * This class handles the logic for the {@code KastiaExceptional} instance.<br>
 * It manages script events, NPC interactions, and player progression within this specific zone.
 * @author Mobius
 */
public class KastiaExceptional extends InstanceScript
{
	// NPC
	private static final int KARINIA = 34541;
	
	// Monsters
	private static final int[] MONSTERS =
	{
		24588, // Kastia's Keeper
		24589, // Kastia's Overseer
		24590, // Kastia's Warder
		24591, // Vishes
	};
	
	// Item
	private static final ItemHolder KASTIAS_LV4_PACK = new ItemHolder(81465, 1);
	
	// Misc
	private static final int TEMPLATE_ID = 305;
	
	/**
	 * Initializes the {@code KastiaExceptional} instance script.<br>
	 * This constructor sets up the required NPC and monster IDs.<br>
	 * It prepares the script for use in the game world.
	 */
	public KastiaExceptional()
	{
		super(TEMPLATE_ID);
		addStartNpc(KARINIA);
		addTalkId(KARINIA);
		addKillId(MONSTERS);
	}
	
	/**
	 * Handles specific events for the Kastia Exceptional instance.<br>
	 * It manages entry requirements and progresses through different stages of the dungeon.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the instance.
	 * @return A {@code String} value or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "enterInstance":
			{
				// Cannot enter if player finished another Kastia instance.
				final long currentTime = System.currentTimeMillis();
				if ((currentTime < InstanceManager.getInstance().getInstanceTime(player, 298)) //
					|| (currentTime < InstanceManager.getInstance().getInstanceTime(player, 299)) //
					|| (currentTime < InstanceManager.getInstance().getInstanceTime(player, 300)) //
					|| (currentTime < InstanceManager.getInstance().getInstanceTime(player, 306)))
				{
					player.sendPacket(new SystemMessage(SystemMessageId.SINCE_C1_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_THIS_DUNGEON).addString(player.getName()));
					return null;
				}
				
				enterInstance(player, npc, TEMPLATE_ID);
				if (player.getInstanceWorld() != null)
				{
					startScriptTimer("check_status", 10000, player);
				}
				
				return null;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timers of the Kastia instance.<br>
	 * It checks the status of the instance and spawns the next wave once the current one is cleared.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the instance.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "check_status":
			{
				final Instance world = player.getInstanceWorld();
				if (!isInInstance(world))
				{
					return;
				}
				
				switch (world.getStatus())
				{
					case 0:
					{
						showOnScreenMsg(world, NpcStringId.STAGE_1, ExShowScreenMessage.TOP_CENTER, 10000, true);
						world.setStatus(1);
						world.spawnGroup("wave_1");
						startScriptTimer("check_status", 10000, player);
						break;
					}
					case 1:
					{
						if (world.getAliveNpcCount() == 0)
						{
							showOnScreenMsg(world, NpcStringId.STAGE_2, ExShowScreenMessage.TOP_CENTER, 10000, true);
							world.setStatus(2);
							world.spawnGroup("wave_2");
						}
						
						startScriptTimer("check_status", 10000, player);
						break;
					}
					case 2:
					{
						if (world.getAliveNpcCount() == 0)
						{
							showOnScreenMsg(world, NpcStringId.STAGE_3, ExShowScreenMessage.TOP_CENTER, 10000, true);
							world.setStatus(3);
							world.spawnGroup("wave_3");
						}
						
						startScriptTimer("check_status", 10000, player);
						break;
					}
					case 3:
					{
						if (world.getAliveNpcCount() == 0)
						{
							showOnScreenMsg(world, NpcStringId.STAGE_4, ExShowScreenMessage.TOP_CENTER, 10000, true);
							world.setStatus(4);
							world.spawnGroup("wave_4");
						}
						
						startScriptTimer("check_status", 10000, player);
						break;
					}
					case 4:
					{
						if (world.getAliveNpcCount() == 0)
						{
							showOnScreenMsg(world, NpcStringId.STAGE_5, ExShowScreenMessage.TOP_CENTER, 10000, true);
							world.setStatus(5);
							world.spawnGroup("wave_5");
						}
						
						startScriptTimer("check_status", 10000, player);
						break;
					}
					case 5:
					{
						if (world.getAliveNpcCount() == 0)
						{
							showOnScreenMsg(world, NpcStringId.STAGE_6, ExShowScreenMessage.TOP_CENTER, 10000, true);
							world.setStatus(6);
							world.spawnGroup("wave_6");
						}
						
						startScriptTimer("check_status", 10000, player);
						break;
					}
					case 6:
					{
						if (world.getAliveNpcCount() == 0)
						{
							showOnScreenMsg(world, NpcStringId.STAGE_7, ExShowScreenMessage.TOP_CENTER, 10000, true);
							world.setStatus(7);
							world.spawnGroup("wave_7");
						}
						
						startScriptTimer("check_status", 10000, player);
						break;
					}
					case 7:
					{
						if (world.getAliveNpcCount() == 0)
						{
							world.spawnGroup("NPC");
							giveItems(player, KASTIAS_LV4_PACK);
							world.finishInstance();
						}
						else
						{
							startScriptTimer("check_status", 10000, player);
						}
						break;
					}
				}
				
				return;
			}
		}
	}
	
	/**
	 * This is the entry point for the application.<br>
	 * It initializes a new instance of {@code KastiaExceptional}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new KastiaExceptional();
	}
}
