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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet sends a list of skills that can be acquired by a specific character class.<br>
 * It is used to populate the skill selection interface for the client.
 * @author Mobius
 */
public class ExAcquirableSkillListByClass extends ServerPacket
{
	private Player _player;
	private Collection<SkillLearn> _skills;
	
	/**
	 * Creates a new packet containing skills available to the player based on their class.<br>
	 * This method checks if the player is locked and determines which skills can be learned.<br>
	 * If the player is transformed, the skill list will be empty.
	 * @param player The {@code Player} object used to determine available skills.
	 */
	public ExAcquirableSkillListByClass(Player player)
	{
		if (!player.isSubclassLocked())
		{
			_player = player;
			
			if (player.isTransformed())
			{
				_skills = Collections.emptyList();
			}
			else
			{
				_skills = SkillTreeData.getInstance().getAvailableSkills(player, player.getPlayerClass(), false, false);
				_skills.addAll(SkillTreeData.getInstance().getNextAvailableSkills(player, player.getPlayerClass(), false, false));
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		if (_player == null)
		{
			return;
		}
		
		ServerPackets.EX_ACQUIRABLE_SKILL_LIST_BY_CLASS.writeId(this, buffer);
		
		buffer.writeInt(_skills.size());
		for (SkillLearn skillLearn : _skills)
		{
			buffer.writeInt(skillLearn.getSkillId());
			buffer.writeInt(skillLearn.getSkillLevel());
			buffer.writeInt((int) skillLearn.getLevelUpSp());
			buffer.writeShort(skillLearn.getGetLevel());
			// buffer.writeShort(skillLearn.getDualClassLevel()); Tauti
			
			buffer.writeInt(skillLearn.getRequiredItems().size());
			for (ItemHolder item : skillLearn.getRequiredItems())
			{
				buffer.writeInt(item.getId());
				buffer.writeLong(item.getCount());
			}
			
			final List<Skill> skillRemoved = new ArrayList<>();
			for (int id : skillLearn.getRemoveSkills())
			{
				final Skill removeSkill = _player.getKnownSkill(id);
				if (removeSkill != null)
				{
					skillRemoved.add(removeSkill);
				}
			}
			
			buffer.writeInt(skillRemoved.size());
			for (Skill skill : skillRemoved)
			{
				buffer.writeInt(skill.getId());
				buffer.writeInt(skill.getLevel());
			}
		}
	}
}
