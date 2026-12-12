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
package instances.AdventOfDelusion;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q10376_BloodyGoodTime.Q10376_BloodyGoodTime;

/**
 * This class defines the logic for the {@code AdventOfDelusion} instance zone.<br>
 * It handles the script execution and mechanics specific to this area.
 * @author Trevor The Third
 */
public class AdventOfDelusion extends InstanceScript
{
	// Boss
	private static final int BLOOD_THIRST = 27481;
	
	// Misc
	private static final int TEMPLATE_ID = 211;
	
	// Location
	private static final Location GODDARD = new Location(147725, -56517, -2780);
	
	/**
	 * Initializes the {@code AdventOfDelusion} instance script.<br>
	 * Sets the template ID to {@code 211}.<br>
	 * Registers {@code BLOOD_THIRST} as a killable boss.
	 */
	public AdventOfDelusion()
	{
		super(TEMPLATE_ID);
		addKillId(BLOOD_THIRST);
	}
	
	/**
	 * Handles specific events for the instance.<br>
	 * It manages entering and exiting the zone.<br>
	 * It also updates the quest state for the {@code Player}.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10376_BloodyGoodTime.class.getSimpleName());
		if (event.equals("enterInstance"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
			qs.setCond(3);
		}
		else if (event.equals("exitInstance"))
		{
			final Instance world = getPlayerInstance(player);
			if (world != null)
			{
				player.teleToLocation(GODDARD);
				player.setInstance(null);
				qs.setCond(5);
			}
			else
			{
				player.teleToLocation(GODDARD);
				qs.setCond(5);
			}
		}
		
		return null;
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It updates the quest progress for the {@code Player}.<br>
	 * The update occurs if specific quest conditions are met.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			final QuestState qs = player.getQuestState(Q10376_BloodyGoodTime.class.getSimpleName());
			if ((qs != null) && qs.isCond(3))
			{
				qs.setCond(4, true);
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code AdventOfDelusion} script.<br>
	 * It initializes a new instance of the class to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new AdventOfDelusion();
	}
}
