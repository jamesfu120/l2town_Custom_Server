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
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.Collection;
import java.util.Collections;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.skill.enums.AcquireSkillType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to provide a list of skills that can be acquired.<br>
 * It contains data necessary for the client to display available skill options.
 * @author Mobius
 */
public class AcquireSkillList extends ServerPacket
{
	private Collection<SkillLearn> _learnable;
	private final AcquireSkillType _type;
	
	/**
	 * Creates a new {@code AcquireSkillList} packet.<br>
	 * This packet contains a list of learnable skills and the acquisition type.
	 * @param skills The collection of {@code SkillLearn} objects to be sent.
	 * @param type The {@code AcquireSkillType} associated with these skills.
	 */
	public AcquireSkillList(Collection<SkillLearn> skills, AcquireSkillType type)
	{
		_learnable = skills;
		_type = type;
	}
	
	/**
	 * Creates a packet containing the list of skills a player can learn.<br>
	 * It checks if the player is allowed to change classes and determines available skills based on their current state.
	 * @param player The {@code Player} object for whom the skills are being calculated.
	 * @param type The {@code AcquireSkillType} representing how the skills are being acquired.
	 */
	public AcquireSkillList(Player player, AcquireSkillType type)
	{
		_type = type;
		if (!player.isSubclassLocked()) // Changing class.
		{
			if (player.isTransformed())
			{
				_learnable = Collections.emptyList();
			}
			else
			{
				final PlayerClass playerClass = player.getPlayerClass();
				_learnable = SkillTreeData.getInstance().getAvailableSkills(player, playerClass, false, false);
				_learnable.addAll(SkillTreeData.getInstance().getNextAvailableSkills(player, playerClass, false, false));
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.ACQUIRE_SKILL_LIST.writeId(this, buffer);
		buffer.writeInt(_type.getId());
		buffer.writeInt(_learnable.size());
		for (SkillLearn skill : _learnable)
		{
			final int skillLevel = skill.getSkillLevel(); // nextLevel
			buffer.writeInt(skill.getSkillId());
			buffer.writeInt(skillLevel); // nextLevel
			buffer.writeInt(skillLevel + 1); // maxLevel
			
			buffer.writeInt((int) skill.getLevelUpSp()); // cost
			buffer.writeInt(skill.getRequiredItems().size()); // requirements
			
			if (_type == AcquireSkillType.SUBPLEDGE)
			{
				buffer.writeInt(0);
			}
		}
	}
}
