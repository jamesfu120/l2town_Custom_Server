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
package handlers.chat.commands.admin;

import java.util.StringTokenizer;

import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.handler.IAdminCommandHandler;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameManager;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameNonClassed;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameTask;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadManager;
import org.l2jmobius.gameserver.mechanics.olympiad.Participant;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles administrative commands related to the {@code Olympiad} system.<br>
 * This class allows administrators to manage and interact with active olympiads via chat commands.
 * @author UnAfraid
 */
public class AdminOlympiad implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_olympiad_game",
		"admin_addolypoints",
		"admin_removeolypoints",
		"admin_setolypoints",
	};
	
	/**
	 * Processes administrative commands related to Olympiad management.<br>
	 * This method handles adding, removing, and setting noble points for players.<br>
	 * It also allows starting an Olympiad game between two specific players.
	 * @param command The raw command string entered by the player.
	 * @param activeChar The {@code Player} object who executed the command.
	 * @return {@code true} if the command was successfully executed, otherwise {@code false}.
	 */
	@Override
	public boolean onCommand(String command, Player activeChar)
	{
		final StringTokenizer st = new StringTokenizer(command);
		final String cmd = st.nextToken();
		switch (cmd)
		{
			case "admin_olympiad_game":
			{
				if (!st.hasMoreTokens())
				{
					activeChar.sendSysMessage("Syntax: //olympiad_game <player name>");
					return false;
				}
				
				final Player player = World.getPlayer(st.nextToken());
				if (player == null)
				{
					activeChar.sendPacket(SystemMessageId.YOUR_TARGET_CANNOT_BE_FOUND);
					return false;
				}
				
				if (player == activeChar)
				{
					activeChar.sendPacket(SystemMessageId.YOU_CANNOT_USE_THIS_ON_YOURSELF);
					return false;
				}
				
				if (!checkplayer(player, activeChar) || !checkplayer(activeChar, activeChar))
				{
					return false;
				}
				
				for (int i = 0; i < OlympiadGameManager.getInstance().getNumberOfStadiums(); i++)
				{
					final OlympiadGameTask task = OlympiadGameManager.getInstance().getOlympiadTask(i);
					if (task != null)
					{
						synchronized (task)
						{
							if (!task.isRunning())
							{
								final Participant[] players = new Participant[2];
								players[0] = new Participant(activeChar, 1);
								players[1] = new Participant(player, 2);
								task.attachGame(new OlympiadGameNonClassed(i, players));
								return true;
							}
						}
					}
				}
				break;
			}
			case "admin_addolypoints":
			{
				final WorldObject target = activeChar.getTarget();
				final Player player = target != null ? target.asPlayer() : null;
				if (player != null)
				{
					final int val = parseInt(st);
					if (val == -1)
					{
						activeChar.sendSysMessage("Syntax: //addolypoints <points>");
						return false;
					}
					
					if (player.isNoble())
					{
						final StatSet statDat = getPlayerSet(player);
						final int oldpoints = Olympiad.getInstance().getNoblePoints(player);
						final int points = Math.max(oldpoints + val, 0);
						if (points > 1000)
						{
							activeChar.sendSysMessage("You can't set more than 1000 or less than 0 Olympiad points!");
							return false;
						}
						
						statDat.set(Olympiad.POINTS, points);
						activeChar.sendSysMessage("Player " + player.getName() + " now has " + points + " Olympiad points.");
					}
					else
					{
						activeChar.sendSysMessage("This player is not noblesse!");
						return false;
					}
				}
				else
				{
					activeChar.sendSysMessage("Usage: target a player and write the amount of points you would like to add.");
					activeChar.sendSysMessage("Example: //addolypoints 10");
					activeChar.sendSysMessage("However, keep in mind that you can't have less than 0 or more than 1000 points.");
				}
				break;
			}
			case "admin_removeolypoints":
			{
				final WorldObject target = activeChar.getTarget();
				final Player player = target != null ? target.asPlayer() : null;
				if (player != null)
				{
					final int val = parseInt(st);
					if (val == -1)
					{
						activeChar.sendSysMessage("Syntax: //removeolypoints <points>");
						return false;
					}
					
					if (player.isNoble())
					{
						final StatSet playerStat = Olympiad.getNobleStats(player.getObjectId());
						if (playerStat == null)
						{
							activeChar.sendSysMessage("This player hasn't played on Olympiad yet!");
							return false;
						}
						
						final int oldpoints = Olympiad.getInstance().getNoblePoints(player);
						final int points = Math.max(oldpoints - val, 0);
						playerStat.set(Olympiad.POINTS, points);
						activeChar.sendSysMessage("Player " + player.getName() + " now has " + points + " Olympiad points.");
					}
					else
					{
						activeChar.sendSysMessage("This player is not noblesse!");
						return false;
					}
				}
				else
				{
					activeChar.sendSysMessage("Usage: target a player and write the amount of points you would like to remove.");
					activeChar.sendSysMessage("Example: //removeolypoints 10");
					activeChar.sendSysMessage("However, keep in mind that you can't have less than 0 or more than 1000 points.");
				}
				break;
			}
			case "admin_setolypoints":
			{
				final WorldObject target = activeChar.getTarget();
				final Player player = target != null ? target.asPlayer() : null;
				if (player != null)
				{
					final int val = parseInt(st);
					if (val == -1)
					{
						activeChar.sendSysMessage("Syntax: //setolypoints <points>");
						return false;
					}
					
					if (player.isNoble())
					{
						final StatSet statDat = getPlayerSet(player);
						final int oldpoints = Olympiad.getInstance().getNoblePoints(player);
						final int points = oldpoints - val;
						if ((points < 1) && (points > 1000))
						{
							activeChar.sendSysMessage("You can't set more than 1000 or less than 0 Olympiad points! or lower then 0");
							return false;
						}
						
						statDat.set(Olympiad.POINTS, points);
						activeChar.sendSysMessage("Player " + player.getName() + " now has " + points + " Olympiad points.");
					}
					else
					{
						activeChar.sendSysMessage("This player is not noblesse!");
						return false;
					}
				}
				else
				{
					activeChar.sendSysMessage("Usage: target a player and write the amount of points you would like to set.");
					activeChar.sendSysMessage("Example: //setolypoints 10");
					activeChar.sendSysMessage("However, keep in mind that you can't have less than 0 or more than 1000 points.");
				}
				break;
			}
		}
		
		return false;
	}
	
	/**
	 * Converts the next token from a {@code StringTokenizer} into an integer.<br>
	 * It checks if the token is numeric before decoding.<br>
	 * Returns -1 if the token is not a valid number.
	 * @param st The {@code StringTokenizer} to read from.
	 * @return The decoded integer value or -1 if invalid.
	 */
	private int parseInt(StringTokenizer st)
	{
		final String token = st.nextToken();
		if (!StringUtil.isNumeric(token))
		{
			return -1;
		}
		
		return Integer.decode(token);
	}
	
	/**
	 * Retrieves the {@code StatSet} for a specific player.<br>
	 * If no stats exist, it creates a new set with default values.<br>
	 * The new set is then saved to the {@code Olympiad} manager.
	 * @param player The {@code Player} object to retrieve stats for.
	 * @return The {@code StatSet} associated with the player.
	 */
	private StatSet getPlayerSet(Player player)
	{
		final int objectId = player.getObjectId();
		StatSet statDat = Olympiad.getNobleStats(objectId);
		if (statDat == null)
		{
			statDat = new StatSet();
			statDat.set(Olympiad.CLASS_ID, player.getBaseClass());
			statDat.set(Olympiad.CHAR_NAME, player.getName());
			statDat.set(Olympiad.POINTS, Olympiad.DEFAULT_POINTS);
			statDat.set(Olympiad.COMP_DONE, 0);
			statDat.set(Olympiad.COMP_WON, 0);
			statDat.set(Olympiad.COMP_LOST, 0);
			statDat.set(Olympiad.COMP_DRAWN, 0);
			statDat.set(Olympiad.COMP_DONE_WEEK, 0);
			statDat.set(Olympiad.COMP_DONE_WEEK_CLASSED, 0);
			statDat.set(Olympiad.COMP_DONE_WEEK_NON_CLASSED, 0);
			statDat.set(Olympiad.COMP_DONE_WEEK_TEAM, 0);
			statDat.set("to_save", true);
			Olympiad.addNobleStats(objectId, statDat);
		}
		
		return statDat;
	}
	
	/**
	 * Verifies if a {@code Player} is eligible for an olympiad action.<br>
	 * It checks the subclass status, class level, noble points, and registration.<br>
	 * If any requirement fails, it sends a system message to the {@code activeChar}.
	 * @param player The {@code Player} being checked.
	 * @param activeChar The {@code Player} who is executing the command.
	 * @return {@code true} if the player meets all requirements, {@code false} otherwise.
	 */
	private boolean checkplayer(Player player, Player activeChar)
	{
		if (player.isSubClassActive())
		{
			activeChar.sendSysMessage("Player " + player + " subclass active.");
			return false;
		}
		else if (player.getPlayerClass().level() < 3)
		{
			activeChar.sendSysMessage("Player " + player + " has not 3rd class.");
			return false;
		}
		else if (Olympiad.getInstance().getNoblePoints(player) <= 0)
		{
			activeChar.sendSysMessage("Player " + player + " has 0 oly points (add them with (//addolypoints).");
			return false;
		}
		else if (OlympiadManager.getInstance().isRegistered(player))
		{
			activeChar.sendSysMessage("Player " + player + " registered to oly.");
			return false;
		}
		
		return true;
	}
	
	/**
	 * Retrieves the list of available admin commands.<br>
	 * This method returns all registered command strings for this class.
	 * @return an array of {@code String} containing the command names.
	 */
	@Override
	public String[] getCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
