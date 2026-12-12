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

import java.util.StringTokenizer;

import org.l2jmobius.gameserver.data.xml.StatueData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.handler.IAdminCommandHandler;
import org.l2jmobius.gameserver.managers.MuseumStatueManager;
import org.l2jmobius.gameserver.mechanics.statistics.StatisticType;
import org.l2jmobius.gameserver.mechanics.statistics.StatueHolder;

/**
 * Museum statue commands.<br>
 * statue_reload reloads the pedestals and respawns the statues.<br>
 * statue_spawn [stat] [param] [social] spawns a test statue of the admin, or of the admin clan for clan statistics, at the admin location.<br>
 * statue_clear removes every statue until the next refresh.
 * @author Mobius
 */
public class AdminStatue implements IAdminCommandHandler
{
	private static final int TEST_STATUE_ID = 999999;
	private static final int SOCIAL_VICTORY = 3;
	
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_statue_reload",
		"admin_statue_spawn",
		"admin_statue_clear"
	};
	
	@Override
	public boolean onCommand(String command, Player player)
	{
		final StringTokenizer st = new StringTokenizer(command);
		final String actualCommand = st.nextToken();
		if (actualCommand.equals("admin_statue_reload"))
		{
			StatueData.getInstance().load();
			MuseumStatueManager.getInstance().clear();
			MuseumStatueManager.getInstance().refresh();
			player.sendMessage("Museum statues reloaded.");
			return true;
		}
		
		if (actualCommand.equals("admin_statue_clear"))
		{
			MuseumStatueManager.getInstance().clear();
			player.sendMessage("Museum statues removed until the next refresh.");
			return true;
		}
		
		if (actualCommand.equals("admin_statue_spawn"))
		{
			final int typeId = st.hasMoreTokens() ? Integer.parseInt(st.nextToken()) : 0;
			final int param = st.hasMoreTokens() ? Integer.parseInt(st.nextToken()) : 0;
			final int social = st.hasMoreTokens() ? Integer.parseInt(st.nextToken()) : SOCIAL_VICTORY;
			final StatisticType type = StatisticType.getById(typeId);
			if (type == null)
			{
				player.sendMessage("Unknown statistic id " + typeId + ".");
				return false;
			}
			
			final StatueHolder holder = new StatueHolder(TEST_STATUE_ID, type, param, player.getX(), player.getY(), player.getZ(), player.getHeading(), social);
			if (type.isClan())
			{
				final Clan clan = player.getClan();
				if (clan == null)
				{
					player.sendMessage("Clan statistics need a clan.");
					return false;
				}
				
				MuseumStatueManager.getInstance().spawnClan(holder, clan.getId(), clan.getName());
			}
			else
			{
				MuseumStatueManager.getInstance().spawn(holder, MuseumStatueManager.appearanceOf(player));
			}
			
			player.sendMessage("Test statue spawned for " + type + ".");
			return true;
		}
		
		return false;
	}
	
	@Override
	public String[] getCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
