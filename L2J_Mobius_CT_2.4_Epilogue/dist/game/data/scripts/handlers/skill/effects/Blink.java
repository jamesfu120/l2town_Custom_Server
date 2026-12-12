/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.FlyType;
import org.l2jmobius.gameserver.network.serverpackets.FlyToLocation;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocation;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the {@code Blink} warp effect where an actor disappears and reappears at a nearby location.<br>
 * It uses {@code flyRadius} for distance and {@code flyCourse} for direction, with collision detection enabled if geodata is active.
 * @author DrHouse
 */
public class Blink extends AbstractEffect
{
	/**
	 * Constructs a new {@code Blink} effect.<br>
	 * This initializes the effect with specific conditions and data sets.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public Blink(StatSet params)
	{
	}
	
	/**
	 * Checks if the effect is triggered instantly.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * This method handles the initial logic when a blink effect starts.<br>
	 * It calculates the destination based on the skill properties and current heading.<br>
	 * The {@code effected} creature is moved to the new location and its actions are reset.
	 * @param effector The creature that triggered the effect.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill used to trigger this effect.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final int radius = skill.getFlyRadius();
		final double angle = LocationUtil.convertHeadingToDegree(effected.getHeading());
		final double radian = Math.toRadians(angle);
		final double course = Math.toRadians(skill.getFlyCourse());
		final int x1 = (int) (Math.cos(Math.PI + radian + course) * radius);
		final int y1 = (int) (Math.sin(Math.PI + radian + course) * radius);
		final int xEffectedX = effected.getX();
		final int yEffectedY = effected.getY();
		final int zEffectedZ = effected.getZ();
		final int x = xEffectedX + x1;
		final int y = yEffectedY + y1;
		final int z = zEffectedZ;
		final Location destination = GeoEngine.getInstance().getValidLocation(xEffectedX, yEffectedY, zEffectedZ, x, y, z, effected.getInstanceWorld());
		effected.getAI().setIntentionIdle();
		effected.broadcastPacket(new FlyToLocation(effected, destination, FlyType.DUMMY));
		effected.abortAttack();
		effected.abortCast();
		effected.setXYZ(destination);
		effected.broadcastPacket(new ValidateLocation(effected));
	}
}
