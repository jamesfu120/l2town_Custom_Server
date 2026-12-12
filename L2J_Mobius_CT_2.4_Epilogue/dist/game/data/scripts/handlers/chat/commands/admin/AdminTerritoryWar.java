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

import java.util.Calendar;
import java.util.Collection;
import java.util.StringTokenizer;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.handler.IAdminCommandHandler;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.mechanics.siege.TerritoryWard;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Handles administrative commands related to the Territory War system.<br>
 * It allows administrators to manage and interact with territory mechanics via chat commands.
 * @author Gigiikun
 */
public class AdminTerritoryWar implements IAdminCommandHandler
{
	private static final String[] _adminCommands =
	{
		"admin_territory_war",
		"admin_territory_war_time",
		"admin_territory_war_start",
		"admin_territory_war_end",
		"admin_territory_wards_list"
	};
	
	/**
	 * Processes administrative commands related to the Territory War system.<br>
	 * It handles actions such as starting, ending, and listing active wards.<br>
	 * This method also allows for manual adjustment of the siege start time.
	 * @param commandValue The raw string input from the player.
	 * @param activeChar The {@code Player} object who executed the command.
	 * @return Always returns {@code true}.
	 */
	@Override
	public boolean onCommand(String commandValue, Player activeChar)
	{
		String command = commandValue;
		final StringTokenizer st = new StringTokenizer(command);
		command = st.nextToken();
		if (command.equals("admin_territory_war"))
		{
			showMainPage(activeChar);
		}
		else if (command.equalsIgnoreCase("admin_territory_war_time"))
		{
			if (st.hasMoreTokens())
			{
				final long currentTime = System.currentTimeMillis();
				final Calendar cal = Calendar.getInstance();
				cal.setTimeInMillis(TerritoryWarManager.getInstance().getTWStartTimeInMillis());
				
				final String val = st.nextToken();
				if ("month".equals(val))
				{
					final int month = cal.get(Calendar.MONTH) + Integer.parseInt(st.nextToken());
					final int minMonth = cal.getActualMinimum(Calendar.MONTH);
					final int maxMonth = cal.getActualMaximum(Calendar.MONTH);
					if ((minMonth > month) || (maxMonth < month))
					{
						activeChar.sendSysMessage("Unable to change Siege Date - Incorrect month value only " + minMonth + "-" + maxMonth + " is accepted!");
						return false;
					}
					
					cal.set(Calendar.MONTH, month);
				}
				else if ("day".equals(val))
				{
					final int day = Integer.parseInt(st.nextToken());
					final int minDay = cal.getActualMinimum(Calendar.DAY_OF_MONTH);
					final int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
					if ((minDay > day) || (maxDay < day))
					{
						activeChar.sendSysMessage("Unable to change Siege Date - Incorrect day value only " + minDay + "-" + maxDay + " is accepted!");
						return false;
					}
					
					cal.set(Calendar.DAY_OF_MONTH, day);
				}
				else if ("hour".equals(val))
				{
					final int hour = Integer.parseInt(st.nextToken());
					final int minHour = cal.getActualMinimum(Calendar.HOUR_OF_DAY);
					final int maxHour = cal.getActualMaximum(Calendar.HOUR_OF_DAY);
					if ((minHour > hour) || (maxHour < hour))
					{
						activeChar.sendSysMessage("Unable to change Siege Date - Incorrect hour value only " + minHour + "-" + maxHour + " is accepted!");
						return false;
					}
					
					cal.set(Calendar.HOUR_OF_DAY, hour);
				}
				else if ("min".equals(val))
				{
					final int min = Integer.parseInt(st.nextToken());
					final int minMinute = cal.getActualMinimum(Calendar.MINUTE);
					final int maxMinute = cal.getActualMaximum(Calendar.MINUTE);
					if ((minMinute > min) || (maxMinute < min))
					{
						activeChar.sendSysMessage("Unable to change Siege Date - Incorrect minute value only " + minMinute + "-" + maxMinute + " is accepted!");
						return false;
					}
					
					cal.set(Calendar.MINUTE, min);
				}
				
				final long timeInMillis = cal.getTimeInMillis();
				if (timeInMillis < currentTime)
				{
					activeChar.sendSysMessage("Unable to change TW Date!");
				}
				else if (timeInMillis != TerritoryWarManager.getInstance().getTWStartTimeInMillis())
				{
					TerritoryWarManager.getInstance().setTWStartTimeInMillis(timeInMillis);
					GlobalVariablesManager.getInstance().set(TerritoryWarManager.GLOBAL_VARIABLE, timeInMillis);
				}
			}
			
			showSiegeTimePage(activeChar);
		}
		else if (command.equalsIgnoreCase("admin_territory_war_start"))
		{
			TerritoryWarManager.getInstance().setTWStartTimeInMillis(System.currentTimeMillis());
		}
		else if (command.equalsIgnoreCase("admin_territory_war_end"))
		{
			TerritoryWarManager.getInstance().setTWStartTimeInMillis(System.currentTimeMillis() - TerritoryWarManager.WARLENGTH);
		}
		else if (command.equalsIgnoreCase("admin_territory_wards_list"))
		{
			// build beginning of html page
			final NpcHtmlMessage npcHtmlMessage = new NpcHtmlMessage(0, 1);
			final StringBuilder sb = new StringBuilder();
			sb.append("<html><title>Territory War</title><body><br><center><font color=\"LEVEL\">Active Wards List:</font></center>");
			
			// get,build & send current Wards list
			if (TerritoryWarManager.getInstance().isTWInProgress())
			{
				final Collection<TerritoryWard> territoryWardList = TerritoryWarManager.getInstance().getAllTerritoryWards();
				for (TerritoryWard ward : territoryWardList)
				{
					if (ward.getNpc() != null)
					{
						final Npc npc = ward.getNpc();
						sb.append("<table width=270><tr>");
						sb.append("<td width=135 ALIGN=\"LEFT\">" + npc.getName() + "</td>");
						sb.append("<td width=135 ALIGN=\"RIGHT\"><button value=\"TeleTo\" action=\"bypass -h admin_move_to " + npc.getX() + " " + npc.getY() + " " + npc.getZ() + "\" width=50 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_ct1.button_df\"></td>");
						sb.append("</tr></table>");
					}
					else if (ward.getPlayer() != null)
					{
						final Player player = ward.getPlayer();
						sb.append("<table width=270><tr>");
						sb.append("<td width=135 ALIGN=\"LEFT\">" + player.getActiveWeaponInstance().getItemName() + " - " + player.getName() + "</td>");
						sb.append("<td width=135 ALIGN=\"RIGHT\"><button value=\"TeleTo\" action=\"bypass -h admin_move_to " + player.getX() + " " + player.getY() + " " + player.getZ() + "\" width=50 height=20 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_ct1.button_df\"></td>");
						sb.append("</tr></table>");
					}
				}
				
				sb.append("<br><center><button value=\"Back\" action=\"bypass -h admin_territory_war\" width=50 height=21 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"></center></body></html>");
				npcHtmlMessage.setHtml(sb.toString());
				activeChar.sendPacket(npcHtmlMessage);
			}
			else
			{
				sb.append("<br><br><center>The Ward List is empty!<br>TW has probably NOT started!");
				sb.append("<br><button value=\"Back\" action=\"bypass -h admin_territory_war\" width=50 height=21 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"></center></body></html>");
				npcHtmlMessage.setHtml(sb.toString());
				activeChar.sendPacket(npcHtmlMessage);
			}
		}
		
		return true;
	}
	
	/**
	 * Retrieves the list of available admin commands.<br>
	 * This method returns all valid command strings for this handler.
	 * @return an array of {@code String} containing the allowed commands.
	 */
	@Override
	public String[] getCommandList()
	{
		return _adminCommands;
	}
	
	/**
	 * Displays the current siege time information to a player.<br>
	 * This method sends an HTML message containing the start time from {@code TerritoryWarManager}.
	 * @param activeChar The {@code Player} who will receive the message.
	 */
	private void showSiegeTimePage(Player activeChar)
	{
		final NpcHtmlMessage adminReply = new NpcHtmlMessage();
		adminReply.setFile(activeChar, "data/html/admin/territorywartime.htm");
		adminReply.replace("%time%", TerritoryWarManager.getInstance().getTWStart().getTime().toString());
		activeChar.sendPacket(adminReply);
	}
	
	/**
	 * Displays the main Territory War administration page to a player.<br>
	 * This method opens the {@code territorywar.htm} file for the user.
	 * @param activeChar The {@code Player} who will view the page.
	 */
	private void showMainPage(Player activeChar)
	{
		AdminHtml.showAdminHtml(activeChar, "territorywar.htm");
	}
}
