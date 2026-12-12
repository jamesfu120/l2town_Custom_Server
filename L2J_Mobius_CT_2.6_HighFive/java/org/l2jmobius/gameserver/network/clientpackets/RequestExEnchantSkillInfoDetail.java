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

import org.l2jmobius.gameserver.data.xml.EnchantSkillGroupsData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillLearn;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillInfoDetail;

/**
 * This packet is sent by the client to request detailed information about an enchanted skill.<br>
 * It allows the server to provide specific data regarding {@code SkillEnchantType} details.
 * @author -Wooden-
 */
public class RequestExEnchantSkillInfoDetail extends ClientPacket
{
	private int _type;
	private int _skillId;
	private int _skillLevel;
	
	@Override
	protected void readImpl()
	{
		_type = readInt();
		_skillId = readInt();
		_skillLevel = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		if ((_skillId <= 0) || (_skillLevel <= 0))
		{
			return;
		}
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		int reqskillLevel = -2;
		switch (_type)
		{
			case 0:
			case 1:
			{
				reqskillLevel = _skillLevel - 1; // Enchant.
				break;
			}
			case 2:
			{
				reqskillLevel = _skillLevel + 1; // Untrain.
				break;
			}
			case 3:
			{
				reqskillLevel = _skillLevel; // Change route.
				break;
			}
		}
		
		final Skill known = player.getKnownSkill(_skillId);
		final int playerskillLevel = known == null ? 0 : (known.getSubLevel() > 0 ? known.getSubLevel() : known.getLevel());
		
		// Does not have such skill.
		if (playerskillLevel == 0)
		{
			return;
		}
		
		// If reqlevel is 100,200,.. check base skill level enchant.
		if ((reqskillLevel % 100) == 0)
		{
			final EnchantSkillLearn esl = EnchantSkillGroupsData.getInstance().getSkillEnchantmentBySkillId(_skillId);
			if (esl != null)
			{
				// If player does not have min level to enchant.
				if (playerskillLevel != esl.getBaseLevel())
				{
					return;
				}
			}
			// Enchant data does not exist?
			else
			{
				return;
			}
		}
		// Change route is different skill level but same enchant.
		else if ((playerskillLevel != reqskillLevel) && (_type == 3) && ((playerskillLevel % 100) != (_skillLevel % 100)))
		{
			return;
		}
		
		// Send skill enchantment detail.
		player.sendPacket(new ExEnchantSkillInfoDetail(_type, _skillId, _skillLevel, player));
	}
}
