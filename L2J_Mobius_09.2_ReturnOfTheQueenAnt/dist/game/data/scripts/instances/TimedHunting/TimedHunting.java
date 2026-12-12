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
package instances.TimedHunting;

import org.l2jmobius.gameserver.data.holders.TimedHuntingZoneHolder;
import org.l2jmobius.gameserver.data.xml.TimedHuntingZoneData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;

/**
 * Manages the logic for timed hunting instances.<br>
 * This class handles the lifecycle of a {@code TimedHuntingZone} and manages player interactions within it.
 * @author Mobius
 */
public class TimedHunting extends InstanceScript
{
	// NPCs
	private static final int PATROL_TELEPORTER = 34568;
	private static final int PATROL_GUARD = 34569;
	
	// Misc
	private static final int[] TEMPLATE_IDS =
	{
		1007, // Isle of Souls
		1013 // Corroded Fields
	};
	
	/**
	 * Initializes the {@code TimedHunting} script.<br>
	 * This constructor sets up the required NPC templates and talk IDs.<br>
	 * It prepares the instance for hunting events.
	 */
	public TimedHunting()
	{
		super(TEMPLATE_IDS);
		addStartNpc(PATROL_TELEPORTER, PATROL_GUARD);
		addTalkId(PATROL_TELEPORTER, PATROL_GUARD);
		addFirstTalkId(PATROL_TELEPORTER, PATROL_GUARD);
	}
	
	/**
	 * Handles specific events triggered within the timed hunting instance.<br>
	 * This method processes logic such as entering a zone based on an event string.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} that triggered the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code String} result or {@code null} if no action is taken.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.startsWith("ENTER"))
		{
			final int zoneId = Integer.parseInt(event.split(" ")[1]);
			final TimedHuntingZoneHolder huntingZone = TimedHuntingZoneData.getInstance().getHuntingZone(zoneId);
			if (huntingZone == null)
			{
				return null;
			}
			
			final int huntingZoneInstanceId = huntingZone.getInstanceId();
			if (huntingZone.isSoloInstance())
			{
				enterInstance(player, npc, huntingZoneInstanceId);
			}
			else
			{
				Instance world = null;
				for (Instance instance : InstanceManager.getInstance().getInstances())
				{
					if (instance.getTemplateId() == huntingZoneInstanceId)
					{
						world = instance;
						break;
					}
				}
				
				if (world == null)
				{
					world = InstanceManager.getInstance().createInstance(huntingZoneInstanceId, player);
				}
				
				player.teleToLocation(huntingZone.getEnterLocation(), world);
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method determines which HTML file to display based on the instance context.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file to be displayed.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		final String htmltext = null;
		if (isInInstance(instance))
		{
			return npc.getId() + ".html";
		}
		
		return htmltext;
	}
	
	/**
	 * This is the main entry point for the {@code TimedHunting} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new TimedHunting();
	}
}
