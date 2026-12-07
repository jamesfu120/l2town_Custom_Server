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

import org.l2jmobius.gameserver.config.IllusoryEquipmentConfig;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.managers.IllusoryEquipmentManager;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.virtualItem.ExVirtualItemSystemBaseInfo;
import org.l2jmobius.gameserver.network.serverpackets.virtualItem.ExVirtualItemSystemPointInfo;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Adds Illusory Equipment points up to {@link IllusoryEquipmentManager#getPointCap(Player)}.
 * @author Notorion
 */
public class IllusoryPoints extends AbstractEffect
{
	private final int _amount;
	private final boolean _maxPoints;
	
	public IllusoryPoints(StatSet params)
	{
		_amount = params.getInt("amount", 0);
		_maxPoints = params.getBoolean("maxPoints", false);
	}
	
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		if (!IllusoryEquipmentConfig.ILLUSORY_EQUIPMENT_ENABLED || (effected == null) || !effected.isPlayer())
		{
			return false;
		}
		
		final Player player = effected.asPlayer();
		final int limit = IllusoryEquipmentManager.getInstance().getPointCap(player);
		if (limit <= 0)
		{
			return false;
		}
		
		if (_maxPoints)
		{
			return true;
		}
		
		final int acquired = player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_ACQUIRED, 0);
		return acquired < limit;
	}
	
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effected == null) || !effected.isPlayer() || (_amount <= 0))
		{
			return;
		}
		
		final Player player = effected.asPlayer();
		final int limit = IllusoryEquipmentManager.getInstance().getPointCap(player);
		if (limit <= 0)
		{
			return;
		}
		
		if (_maxPoints)
		{
			if (item != null)
			{
				player.destroyItem(ItemProcessType.DESTROY, item, 1, player, true);
			}
			final int bonus = player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_BONUS, 0) + _amount;
			player.getVariables().set(PlayerVariables.ILLUSORY_POINTS_BONUS, bonus);
			player.sendPacket(new ExVirtualItemSystemBaseInfo(player));
			player.sendPacket(new ExVirtualItemSystemPointInfo(player, 0));
			return;
		}
		
		final int current = player.getVariables().getInt(PlayerVariables.ILLUSORY_POINTS_ACQUIRED, 0);
		final int updated = Math.min(limit, current + _amount);
		final int diff = updated - current;
		if (diff <= 0)
		{
			return;
		}
		
		if (item != null)
		{
			player.destroyItem(ItemProcessType.DESTROY, item, 1, player, true);
		}
		
		player.getVariables().set(PlayerVariables.ILLUSORY_POINTS_ACQUIRED, updated);
		player.sendPacket(new SystemMessage(SystemMessageId.ILLUSORY_EQUIPMENT_POINTS_RECEIVED_S1).addInt(diff));
		player.sendPacket(new ExVirtualItemSystemBaseInfo(player));
		player.sendPacket(new ExVirtualItemSystemPointInfo(player, diff));
	}
}
