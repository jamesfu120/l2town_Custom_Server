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
package handlers.chat.commands.admin;

import org.l2jmobius.gameserver.data.xml.OptionData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.handler.IAdminCommandHandler;
import org.l2jmobius.gameserver.mechanics.options.AugmentationInstance;
import org.l2jmobius.gameserver.mechanics.options.Options;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Handles the admin command for augmenting items.<br>
 * This class allows administrators to modify item properties using {@code Options}.<br>
 * It processes requests to apply specific augmentations to an {@code Item} instance.
 * @author Mobius
 */
public class AdminAugment implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_augment"
	};
	
	/**
	 * Processes the admin augment command to modify an item's augmentation.<br>
	 * It checks if the target is a {@code Player} and validates the provided IDs.<br>
	 * The method updates the item augmentation based on the specified slot and option.
	 * @param command The full command string containing the item ID, slot, and option ID.
	 * @param activeChar The {@code Player} who is executing the command.
	 * @return {@code true} if the augmentation was successfully applied, otherwise {@code false}.
	 */
	@Override
	public boolean onCommand(String command, Player activeChar)
	{
		final String[] splitCommand = command.trim().split(" ");
		if (splitCommand.length < 4)
		{
			activeChar.sendSysMessage("Usage: //augment <item id> <augment slot> <option id>");
			return false;
		}
		
		final WorldObject target = activeChar.getTarget() != null ? activeChar.getTarget() : activeChar;
		if (!target.isPlayer())
		{
			activeChar.sendPacket(SystemMessageId.INVALID_TARGET);
			return false;
		}
		
		final int itemId;
		try
		{
			itemId = Integer.parseInt(splitCommand[1]);
		}
		catch (Exception e)
		{
			activeChar.sendSysMessage("No item with id " + splitCommand[1]);
			return false;
		}
		
		final Player player = target.asPlayer();
		final Item item = player.getInventory().getPaperdollItemByItemId(itemId);
		if (item == null)
		{
			activeChar.sendSysMessage("No equipped item with id " + splitCommand[1]);
			return false;
		}
		
		final int optionId;
		try
		{
			optionId = Integer.parseInt(splitCommand[3]);
		}
		catch (Exception e)
		{
			activeChar.sendSysMessage("No option with id " + splitCommand[3]);
			return false;
		}
		
		final boolean firstSlot = !splitCommand[2].equals("2");
		final Options option = OptionData.getInstance().getOptions(optionId);
		final AugmentationInstance newAugmentation;
		if (item.isAugmented())
		{
			final AugmentationInstance oldAugmentation = item.getAugmentation();
			if (firstSlot)
			{
				newAugmentation = new AugmentationInstance(0, option, OptionData.getInstance().getOptions(oldAugmentation.getOption2Id()));
			}
			else
			{
				newAugmentation = new AugmentationInstance(0, OptionData.getInstance().getOptions(oldAugmentation.getOption1Id()), option);
			}
			
			item.removeAugmentation();
		}
		else if (firstSlot)
		{
			newAugmentation = new AugmentationInstance(0, option, null);
		}
		else
		{
			newAugmentation = new AugmentationInstance(0, null, option);
		}
		
		item.setAugmentation(newAugmentation, true);
		player.sendItemList(false);
		return true;
	}
	
	/**
	 * Retrieves the list of available admin commands.<br>
	 * This method returns all command strings registered for this handler.
	 * @return an array of {@code String} containing the command names.
	 */
	@Override
	public String[] getCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
