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
package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectFlag;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.FlyType;
import org.l2jmobius.gameserver.network.serverpackets.FlyToLocation;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocation;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the logic for the {@code ThrowUp} skill effect.<br>
 * This class manages how a creature is launched into the air when affected by this specific mechanic.
 */
public class ThrowUp extends AbstractEffect
{
	/**
	 * Creates a new instance of the {@code ThrowUp} effect.<br>
	 * This constructor initializes the effect with specific conditions and statistics.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public ThrowUp(StatSet params)
	{
	}
	
	/**
	 * Retrieves the bitmask for the effect flags.<br>
	 * This method returns the {@code EffectFlag.STUNNED} mask.
	 * @return The integer representation of the effect flags.
	 */
	@Override
	public long getEffectFlags()
	{
		return EffectFlag.STUNNED.getMask();
	}
	
	/**
	 * Checks if the effect is applied instantly.<br>
	 * This method returns {@code true} for this specific effect.
	 * @return {@code true} if the effect is instant, otherwise {@code false}.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * This method handles the initial logic when a throw up effect begins.<br>
	 * It calculates a new destination based on the distance between the two creatures.<br>
	 * The affected creature is then moved to that location and updated in the game world.
	 * @param effector The {@code Creature} who cast the skill.
	 * @param effected The {@code Creature} who is being moved by the effect.
	 * @param skill The {@code Skill} used to trigger this effect.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		// Get current position of the Creature.
		final int curX = effected.getX();
		final int curY = effected.getY();
		final int curZ = effected.getZ();
		
		// Calculate distance between effector and effected current position.
		final int effectorX = effector.getX();
		final int effectorY = effector.getY();
		final double dx = effectorX - curX;
		final double dy = effectorY - curY;
		final double distance = Math.sqrt((dx * dx) + (dy * dy));
		if (distance > 2000)
		{
			LOGGER.info("EffectThrow was going to use invalid coordinates for characters, getEffected: " + curX + "," + curY + " and getEffector: " + effectorX + "," + effectorY);
			return;
		}
		
		final double dz = effector.getZ() - curZ;
		
		int offset = Math.min((int) distance + skill.getFlyRadius(), 1400);
		double cos;
		double sin;
		
		// Approximation for moving futher when z coordinates are different.
		// TODO: Handle Z axis movement better.
		offset += Math.abs(dz);
		if (offset < 5)
		{
			offset = 5;
		}
		
		// If no distance.
		if (distance < 1)
		{
			return;
		}
		
		// Calculate movement angles needed.
		sin = dy / distance;
		cos = dx / distance;
		
		// Calculate the new destination with offset included.
		final int x = effectorX - (int) (offset * cos);
		final int y = effectorY - (int) (offset * sin);
		final int z = curZ;
		final Location destination = GeoEngine.getInstance().getValidLocation(curX, curY, curZ, x, y, z, effected.getInstanceWorld());
		effected.broadcastPacket(new FlyToLocation(effected, destination, FlyType.THROW_UP));
		effected.setXYZ(destination);
		effected.broadcastPacket(new ValidateLocation(effected));
	}
}
