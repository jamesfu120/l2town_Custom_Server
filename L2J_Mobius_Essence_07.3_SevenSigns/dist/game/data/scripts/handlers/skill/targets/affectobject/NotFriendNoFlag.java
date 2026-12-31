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
package handlers.skill.targets.affectobject;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.targets.AffectObject;

/**
 * Same as {@link NotFriend}, but it never starts the PvP flag of the caster.<br>
 * It is for skills cast by the server in a period, the player does not choose their targets.
 * @author JankisLT
 */
public class NotFriendNoFlag extends NotFriend
{
	/**
	 * Checks if the target is not a friend and hitting it does not flag an unflagged caster.
	 * @param creature The entity performing the action.
	 * @param target The entity being targeted by the action.
	 * @return {@code true} if the target can be affected, {@code false} otherwise.
	 */
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		if (!super.checkAffectedObject(creature, target))
		{
			return false;
		}

		final Player player = creature.asPlayer();
		return (player == null) || (player.getPvpFlag() > 0) || !player.isFlaggedByAttacking(target);
	}

	/**
	 * Retrieves the specific type of affect object associated with this handler.
	 * @return The {@code AffectObject} enum value of this handler.
	 */
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.NOT_FRIEND_NO_FLAG;
	}
}
