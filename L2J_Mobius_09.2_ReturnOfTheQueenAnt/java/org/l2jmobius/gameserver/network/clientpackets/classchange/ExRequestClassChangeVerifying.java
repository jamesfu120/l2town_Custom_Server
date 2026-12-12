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
package org.l2jmobius.gameserver.network.clientpackets.classchange;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.classchange.ExClassChangeSetAlarm;

/**
 * Handles the client request to verify a character's class change.<br>
 * This packet ensures that all requirements for changing a {@code PlayerClass} are met.<br>
 * It validates the current state of the player and any associated quest progress.
 * @author Mobius
 */
public class ExRequestClassChangeVerifying extends ClientPacket
{
	private int _classId;
	
	@Override
	protected void readImpl()
	{
		_classId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (_classId != player.getPlayerClass().getId())
		{
			return;
		}
		
		if (player.isInCategory(CategoryType.SIXTH_CLASS_GROUP))
		{
			return;
		}
		
		if (player.isInCategory(CategoryType.FOURTH_CLASS_GROUP))
		{
			if (!fourthClassCheck(player))
			{
				return;
			}
		}
		else if (player.isInCategory(CategoryType.THIRD_CLASS_GROUP))
		{
			if (!thirdClassCheck(player))
			{
				return;
			}
		}
		else if (player.isInCategory(CategoryType.SECOND_CLASS_GROUP))
		{
			if (!secondClassCheck(player))
			{
				return;
			}
		}
		else if (player.isInCategory(CategoryType.FIRST_CLASS_GROUP))
		{
			if (!firstClassCheck(player))
			{
				return;
			}
		}
		
		player.sendPacket(ExClassChangeSetAlarm.STATIC_PACKET);
	}
	
	/**
	 * Verifies if the {@code Player} has completed the required tutorial.<br>
	 * This check is skipped if tutorials are disabled in the configuration.<br>
	 * It checks for the completion of a specific quest state.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the requirements are met, {@code false} otherwise.
	 */
	private boolean firstClassCheck(Player player)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return true;
		}
		
		final QuestState qs = player.getQuestState("Q11024_PathOfDestinyBeginning");
		return (qs != null) && qs.isCompleted();
	}
	
	/**
	 * Performs the second validation check for a class change.<br>
	 * It checks if the player has completed the required quest.<br>
	 * This check is skipped if tutorials are disabled in {@code PlayerConfig}.
	 * @param player The {@code Player} object to validate.
	 * @return {@code true} if the requirements are met, {@code false} otherwise.
	 */
	private boolean secondClassCheck(Player player)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return true;
		}
		
		final QuestState qs = player.getQuestState("Q11025_PathOfDestinyProving");
		return (qs != null) && qs.isCompleted();
	}
	
	/**
	 * Verifies if the {@code Player} has completed a specific quest.<br>
	 * This check is skipped if tutorials are disabled in {@code PlayerConfig}.<br>
	 * It checks for the completion of the "Q11026_PathOfDestinyConviction" quest.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the requirements are met, otherwise {@code false}.
	 */
	private boolean thirdClassCheck(Player player)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return true;
		}
		
		final QuestState qs = player.getQuestState("Q11026_PathOfDestinyConviction");
		return (qs != null) && qs.isCompleted();
	}
	
	/**
	 * Verifies if the {@code Player} has completed a specific quest.<br>
	 * This check is skipped if tutorials are disabled in {@code PlayerConfig}.<br>
	 * It checks for the completion of the "Q11027_PathOfDestinyOvercome" quest.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the requirements are met, otherwise {@code false}.
	 */
	private boolean fourthClassCheck(Player player)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return true;
		}
		
		final QuestState qs = player.getQuestState("Q11027_PathOfDestinyOvercome");
		return (qs != null) && qs.isCompleted();
	}
}
