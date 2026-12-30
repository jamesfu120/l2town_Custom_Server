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
package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.replacement.SkillReplacementList;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocation;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Handles the client request to use an enhanced magic skill on a specific ground location.<br>
 * This packet processes the {@code dddddc} format to execute the corresponding skill mechanics.
 * @author -Wooden-
 */
public class RequestExMagicSkillUseGround extends ClientPacket
{
	private int _x;
	private int _y;
	private int _z;
	private int _skillId;
	private boolean _ctrlPressed;
	private boolean _shiftPressed;
	
	@Override
	protected void readImpl()
	{
		_x = readInt();
		_y = readInt();
		_z = readInt();
		_skillId = readInt();
		_ctrlPressed = readInt() != 0;
		_shiftPressed = readByte() != 0;
	}
	
	@Override
	protected void runImpl()
	{
		// Get the current Player of the player.
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		// The point is chosen.
		player.closeGroundSelection(false);
		
		// The point selection is opened with the ID of the replacement skill and the client sends it back, so the known skill behind it has to be found.
		final SkillReplacementList replacementList = player.getSkillReplacementListIfPresent();
		if ((replacementList != null) && (player.getKnownSkill(_skillId) == null))
		{
			final Skill knownSkill = replacementList.findKnownSkillByResolvedId(_skillId);
			if (knownSkill != null)
			{
				_skillId = knownSkill.getId();
			}
		}
		
		// Get the level of the used skill.
		final int level = player.getSkillLevel(_skillId);
		if (level <= 0)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// Get the Skill template corresponding to the skillID received from the client.
		final Skill skill = SkillData.getInstance().getSkill(_skillId, level, player.getKnownSkill(_skillId).getSubLevel());
		
		// Check the validity of the skill.
		if (skill != null)
		{
			final Location previousPosition = player.getCurrentSkillWorldPosition();
			player.setCurrentSkillWorldPosition(new Location(_x, _y, _z));
			
			// Normally magicskilluse packet turns char client side but for these skills, it doesn't (even with correct target).
			player.setHeading(LocationUtil.calculateHeadingFrom(player.getX(), player.getY(), _x, _y));
			World.broadcastToVisiblePlayers(player, new ValidateLocation(player));
			
			// A refused point must not be used by the next cast, one still walking or channelling needs its own back. A queued skill keeps a copy.
			if (!player.useMagic(skill, null, _ctrlPressed, _shiftPressed))
			{
				player.setCurrentSkillWorldPosition(previousPosition);
			}
		}
		else
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			PacketLogger.warning("No skill found with id " + _skillId + " and level " + level + " !!");
		}
	}
}
