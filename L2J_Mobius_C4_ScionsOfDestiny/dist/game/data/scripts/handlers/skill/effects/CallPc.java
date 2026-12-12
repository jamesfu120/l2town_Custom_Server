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

import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.SummonRequestHolder;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for the {@code CallPc} skill effect.<br>
 * It manages the summoning of a player character to a specific location.
 * @author Adry_85
 */
public class CallPc extends AbstractEffect
{
	private final int _itemId;
	private final int _itemCount;
	
	/**
	 * Creates a new {@code CallPc} effect.<br>
	 * This constructor initializes the effect with specific conditions and statistics.<br>
	 * It also extracts item data from the provided parameters.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public CallPc(StatSet params)
	{
		_itemId = params.getInt("itemId", 0);
		_itemCount = params.getInt("itemCount", 0);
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
	 * Handles the logic when this effect starts.<br>
	 * It checks if the {@code effected} creature is a player and validates summoning requirements.<br>
	 * If conditions are met, it may consume items or teleport the target to the {@code effector}.
	 * @param effector The creature that triggered the effect.
	 * @param effected The creature receiving the effect.
	 * @param skill The {@code Skill} used to trigger this effect.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected == effector)
		{
			return;
		}
		
		final Player target = effected.asPlayer();
		final Player player = effector.asPlayer();
		if (player != null)
		{
			if (checkSummonTargetStatus(target, player))
			{
				if ((_itemId != 0) && (_itemCount != 0))
				{
					if (target.getInventory().getInventoryItemCount(_itemId, 0) < _itemCount)
					{
						final ItemTemplate template = ItemData.getInstance().getTemplate(_itemId);
						if (template != null)
						{
							target.sendMessage(template.getName() + " is required for summoning.");
						}
						return;
					}
					
					target.getInventory().destroyItemByItemId(null, _itemId, _itemCount, player, target);
					final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
					sm.addItemName(_itemId);
					target.sendPacket(sm);
				}
				
				target.addScript(new SummonRequestHolder(player));
				
				// final ConfirmDlg confirm = new ConfirmDlg(SystemMessageId.S1_WISHES_TO_SUMMON_YOU_FROM_S2_DO_YOU_ACCEPT.getId());
				// confirm.getSystemMessage().addString(player.getName());
				// confirm.addZoneName(player.getX(), player.getY(), player.getZ());
				// confirm.addTime(30000);
				// confirm.addRequesterId(player.getObjectId());
				// target.sendPacket(confirm);
			}
		}
		else if (target != null)
		{
			final WorldObject previousTarget = target.getTarget();
			target.teleToLocation(effector);
			target.setTarget(previousTarget);
		}
	}
	
	/**
	 * Checks if a target player can be summoned by another player.<br>
	 * This method validates the status of both players and their current environment.<br>
	 * It returns {@code false} if any conditions prevent the summon action.
	 * @param target The player who is being targeted for summoning.
	 * @param activeChar The player attempting to perform the summon.
	 * @return {@code true} if the summon is allowed, otherwise {@code false}.
	 */
	public static boolean checkSummonTargetStatus(Player target, Player activeChar)
	{
		if (target == activeChar)
		{
			return false;
		}
		
		final String targetName = target.getName();
		if (target.isAlikeDead())
		{
			activeChar.sendMessage(targetName + " is dead at the moment and cannot be summoned.");
			return false;
		}
		
		if (target.isInStoreMode())
		{
			activeChar.sendMessage(targetName + " is currently trading or operating a private store and cannot be summoned.");
			return false;
		}
		
		if (target.isRooted() || target.isInCombat())
		{
			activeChar.sendMessage(targetName + " is engaged in combat and cannot be summoned.");
			return false;
		}
		
		if (target.isInOlympiadMode() || Olympiad.getInstance().isRegisteredInComp(target))
		{
			activeChar.sendMessage("You cannot summon players who are currently participating in the Grand Olympiad.");
			return false;
		}
		
		if (target.isFestivalParticipant() || target.isOnEvent())
		{
			activeChar.sendMessage("Your target is in an area which blocks summoning.");
			return false;
		}
		
		if (target.getObserverMode().isActive())
		{
			activeChar.sendMessage(targetName + " is in a state which prevents summoning.");
			return false;
		}
		
		if (target.isInsideZone(ZoneId.NO_SUMMON_FRIEND) || target.isInsideZone(ZoneId.JAIL))
		{
			activeChar.sendMessage(targetName + " is in a state which prevents summoning.");
			return false;
		}
		
		if (activeChar.isInInstance())
		{
			final Instance summonerInstance = activeChar.getInstanceWorld();
			if (!GeneralConfig.ALLOW_SUMMON_IN_INSTANCE || !summonerInstance.isPlayerSummonAllowed())
			{
				activeChar.sendPacket(SystemMessageId.YOU_MAY_NOT_SUMMON_FROM_YOUR_CURRENT_LOCATION);
				return false;
			}
		}
		
		// TODO: on retail character can enter 7s dungeon with summon friend, but should be teleported away by mobs, because currently this is not working in L2J we do not allowing summoning.
		if (activeChar.isIn7sDungeon())
		{
			final int targetCabal = SevenSigns.getInstance().getPlayerCabal(target.getObjectId());
			if (SevenSigns.getInstance().isSealValidationPeriod())
			{
				if (targetCabal != SevenSigns.getInstance().getCabalHighestScore())
				{
					activeChar.sendMessage("Your target is in an area which blocks summoning.");
					return false;
				}
			}
			else if (targetCabal == SevenSigns.CABAL_NULL)
			{
				activeChar.sendMessage("Your target is in an area which blocks summoning.");
				return false;
			}
		}
		
		return true;
	}
}
