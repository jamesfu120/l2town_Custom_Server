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
package handlers.bypass.npc;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.handler.IBypassHandler;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * Handles the logic for NPCs that perform support magic actions.<br>
 * This class manages how specific {@code Npc} entities cast skills to assist players.
 * @author Mobius
 */
public class SupportMagic implements IBypassHandler
{
	private static final String[] COMMANDS =
	{
		"supportmagic"
	};
	
	// Levels
	private static final int LOWEST_LEVEL = 8;
	private static final int HIGHEST_LEVEL = 24;
	
	/**
	 * Handles the support magic command for players interacting with an {@code Npc}.<br>
	 * It checks the player level and class to apply specific buffs.<br>
	 * Returns {@code true} if the command was processed successfully.
	 * @param command The name of the command sent by the player.
	 * @param player The {@code Player} instance who executed the command.
	 * @param target The {@code Creature} being interacted with.
	 * @return {@code true} if the command was handled, otherwise {@code false}.
	 */
	@Override
	public boolean onCommand(String command, Player player, Creature target)
	{
		if (!target.isNpc())
		{
			return false;
		}
		
		if (command.equalsIgnoreCase(COMMANDS[0]))
		{
			final Npc npc = target.asNpc();
			if (!PlayerConfig.ALT_GAME_NEW_CHAR_ALWAYS_IS_NEWBIE && !player.isNewbie())
			{
				npc.showChatWindow(player, "data/html/default/SupportMagicNovice.htm");
				return false;
			}
			
			final int level = player.getLevel();
			if (level > HIGHEST_LEVEL)
			{
				npc.showChatWindow(player, "data/html/default/SupportMagicHighLevel.htm");
				return false;
			}
			else if (level < LOWEST_LEVEL)
			{
				npc.showChatWindow(player, "data/html/default/SupportMagicLowLevel.htm");
				return false;
			}
			else if (player.getPlayerClass().level() == 3)
			{
				player.sendMessage("Only adventurers who have not completed their 3rd class transfer may receive these buffs."); // Custom message
				return false;
			}
			
			if ((level >= 8) && (level <= 24))
			{
				SkillData.getInstance().getSkill(1204, 1).applyEffects(npc, player); // WindWalk
				player.sendPacket(new MagicSkillUse(npc, player, 1204, 1, 0, 0));
			}
			
			if ((level >= 11) && (level <= 24))
			{
				SkillData.getInstance().getSkill(1040, 1).applyEffects(npc, player); // Shield
				player.sendPacket(new MagicSkillUse(npc, player, 1040, 1, 0, 0));
			}
			
			if (player.isInCategory(CategoryType.BEGINNER_MAGE))
			{
				if ((level >= 12) && (level <= 23))
				{
					SkillData.getInstance().getSkill(1048, 1).applyEffects(npc, player); // Bless the Soul
					player.sendPacket(new MagicSkillUse(npc, player, 1048, 1, 0, 0));
				}
				
				if ((level >= 13) && (level <= 22))
				{
					SkillData.getInstance().getSkill(1085, 1).applyEffects(npc, player); // Acumen
					player.sendPacket(new MagicSkillUse(npc, player, 1085, 1, 0, 0));
				}
				
				if ((level >= 14) && (level <= 21))
				{
					SkillData.getInstance().getSkill(1078, 1).applyEffects(npc, player); // Concentration
					player.sendPacket(new MagicSkillUse(npc, player, 1078, 1, 0, 0));
				}
				
				if ((level >= 15) && (level <= 20))
				{
					SkillData.getInstance().getSkill(1059, 1).applyEffects(npc, player); // Empower
					player.sendPacket(new MagicSkillUse(npc, player, 1059, 1, 0, 0));
				}
			}
			else
			{
				if ((level >= 12) && (level <= 23))
				{
					SkillData.getInstance().getSkill(1045, 1).applyEffects(npc, player); // Bless the Body
					player.sendPacket(new MagicSkillUse(npc, player, 1045, 1, 0, 0));
				}
				
				if ((level >= 13) && (level <= 22))
				{
					SkillData.getInstance().getSkill(1068, 1).applyEffects(npc, player); // Might
					player.sendPacket(new MagicSkillUse(npc, player, 1068, 1, 0, 0));
				}
				
				if ((level >= 14) && (level <= 21))
				{
					SkillData.getInstance().getSkill(1044, 1).applyEffects(npc, player); // Regeneration
					player.sendPacket(new MagicSkillUse(npc, player, 1044, 1, 0, 0));
				}
				
				if ((level >= 15) && (level <= 20))
				{
					SkillData.getInstance().getSkill(1086, 1).applyEffects(npc, player); // Haste
					player.sendPacket(new MagicSkillUse(npc, player, 1086, 1, 0, 0));
				}
			}
			
			if ((level >= 16) && (level <= 19))
			{
				SkillCaster.triggerCast(player, player, SkillData.getInstance().getSkill(4338, 1)); // Life Cubic
			}
		}
		
		return true;
	}
	
	/**
	 * Retrieves the list of supported commands.<br>
	 * This method returns all valid strings for this handler.
	 * @return an array of {@code String} containing the command names.
	 */
	@Override
	public String[] getCommandList()
	{
		return COMMANDS;
	}
}
