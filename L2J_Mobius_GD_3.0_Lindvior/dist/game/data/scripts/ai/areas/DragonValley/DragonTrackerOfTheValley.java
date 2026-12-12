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
package ai.areas.DragonValley;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code Dragon Tracker of the Valley} encounter within the {@code Dragon Valley} area.<br>
 * @author Trevor The Third
 */
public class DragonTrackerOfTheValley extends Script
{
	// NPC
	private static final int DRAGON_TRACKER_OF_THE_VALLEY = 22831;
	
	// Skills
	private static final int DECREASE_SPEED = 6757;
	
	// Misc
	private static final int CAST_DECREASE_SPEED_CHANCE_PERCENT = 20;
	
	/**
	 * Private constructor for the {@code DragonTrackerOfTheValley} class.<br>
	 * This constructor initializes the script by registering the {@code Dragon Tracker of the Valley} NPC trigger.<br>
	 */
	private DragonTrackerOfTheValley()
	{
		addAggroRangeEnterId(DRAGON_TRACKER_OF_THE_VALLEY);
	}
	
	/**
	 * This method is called when a player enters the aggro range of an {@code Npc}.<br>
	 * It handles script logic for Dragon Tracker Of The Valley.
	 * @param npc The {@code Npc} that has been entered by the player.
	 * @param player The {@code Player} who triggered the aggro.
	 * @param isSummon A boolean indicating if the action was a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		if (getRandom(100) <= CAST_DECREASE_SPEED_CHANCE_PERCENT)
		{
			npc.doCast(SkillData.getInstance().getSkill(DECREASE_SPEED, 1));
		}
	}
	
	/**
	 * This is the main entry point for the {@code DragonTrackerOfTheValley} class.<br>
	 * It initializes a new instance of the {@code DragonTrackerOfTheValley} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DragonTrackerOfTheValley();
	}
}
