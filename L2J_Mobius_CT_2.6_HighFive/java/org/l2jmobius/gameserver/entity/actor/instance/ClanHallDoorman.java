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
package org.l2jmobius.gameserver.entity.actor.instance;

import java.util.Arrays;
import java.util.StringTokenizer;

import org.l2jmobius.gameserver.data.sql.ClanHallTable;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanAccess;
import org.l2jmobius.gameserver.entity.residences.ClanHall;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Represents the NPC responsible for managing access to a {@code ClanHall}.<br>
 * This class handles interactions related to entering and exiting clan residences.<br>
 * It extends the base {@code Doorman} functionality specifically for clan-related instances.
 * @author Mobius
 */
public class ClanHallDoorman extends Doorman
{
	private volatile boolean _init = false;
	private ClanHall _clanHall = null;
	private boolean _hasEvolve = false;
	
	// List of clan halls with evolve function, should be sorted.
	private static final int[] CH_WITH_EVOLVE =
	{
		36,
		37,
		38,
		39,
		40,
		41,
		51,
		52,
		53,
		54,
		55,
		56,
		57
	};
	
	/**
	 * Creates a new instance of a {@code ClanHallDoorman}.<br>
	 * This constructor initializes the doorman using a provided template.<br>
	 * It sets the specific instance type to {@code InstanceType.ClanHallDoorman}.
	 * @param template The {@code NpcTemplate} used to create this doorman.
	 */
	public ClanHallDoorman(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.ClanHallDoorman);
	}
	
	/**
	 * Handles feedback for bypass commands sent to the doorman.<br>
	 * This method processes evolution requests and teleportation commands.<br>
	 * It checks if the {@code player} is the owner of the clan hall before executing actions.
	 * @param player The {@code Player} who sent the command.
	 * @param command The string content of the bypass command.
	 */
	@Override
	public void onBypassFeedback(Player player, String command)
	{
		// Opening and closing the gates is a delegated clan hall right.
		if ((command.startsWith("open_doors") || command.startsWith("close_doors")) && !player.hasAccess(ClanAccess.HALL_OPEN_DOOR))
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		if (_hasEvolve && command.startsWith("evolve") && isOwnerClan(player))
		{
			final StringTokenizer st = new StringTokenizer(command, " ");
			if (st.countTokens() < 2)
			{
				return;
			}
			
			st.nextToken();
			boolean ok = false;
			switch (Integer.parseInt(st.nextToken()))
			{
				case 1:
				{
					ok = PetManager.doEvolve(player, this, 9882, 10307, 55);
					break;
				}
				case 2:
				{
					ok = PetManager.doEvolve(player, this, 4422, 10308, 55);
					break;
				}
				case 3:
				{
					ok = PetManager.doEvolve(player, this, 4423, 10309, 55);
					break;
				}
				case 4:
				{
					ok = PetManager.doEvolve(player, this, 4424, 10310, 55);
					break;
				}
				case 5:
				{
					ok = PetManager.doEvolve(player, this, 10426, 10611, 70);
					break;
				}
			}
			
			final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
			if (ok)
			{
				html.setFile(player, "data/html/clanHallDoorman/evolve-ok.htm");
			}
			else
			{
				html.setFile(player, "data/html/clanHallDoorman/evolve-no.htm");
			}
			
			player.sendPacket(html);
			return;
		}
		
		super.onBypassFeedback(player, command);
	}
	
	/**
	 * Opens the chat window for a specific player.<br>
	 * This method sends an {@code NpcHtmlMessage} based on the player's permissions.<br>
	 * It checks if the player belongs to the owner clan or if the hall is empty.
	 * @param player The {@code Player} who will view the chat window.
	 */
	@Override
	public void showChatWindow(Player player)
	{
		player.sendPacket(ActionFailed.STATIC_PACKET);
		
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		if (getClanHall() != null)
		{
			final Clan owner = ClanTable.getInstance().getClan(getClanHall().getOwnerId());
			if (isOwnerClan(player))
			{
				if (_hasEvolve)
				{
					html.setFile(player, "data/html/clanHallDoorman/doorman2.htm");
					html.replace("%clanname%", owner.getName());
				}
				else
				{
					html.setFile(player, "data/html/clanHallDoorman/doorman1.htm");
					html.replace("%clanname%", owner.getName());
				}
			}
			else
			{
				if ((owner != null) && (owner.getLeader() != null))
				{
					html.setFile(player, "data/html/clanHallDoorman/doorman-no.htm");
					html.replace("%leadername%", owner.getLeaderName());
					html.replace("%clanname%", owner.getName());
				}
				else
				{
					html.setFile(player, "data/html/clanHallDoorman/emptyowner.htm");
					html.replace("%hallname%", getClanHall().getName());
				}
			}
		}
		else
		{
			return;
		}
		
		html.replace("%objectId%", String.valueOf(objectId));
		player.sendPacket(html);
	}
	
	/**
	 * Opens the doors of the current clan hall.<br>
	 * Sends an HTML message to the player confirming the action.
	 * @param player The {@code Player} who issued the command.
	 * @param command The string command sent by the player.
	 */
	@Override
	protected void openDoors(Player player, String command)
	{
		getClanHall().openCloseDoors(true);
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, "data/html/clanHallDoorman/doorman-opened.htm");
		html.replace("%objectId%", String.valueOf(objectId));
		player.sendPacket(html);
	}
	
	/**
	 * Closes the doors of the clan hall.<br>
	 * Sends a closed door HTML message to the player.
	 * @param player The {@code Player} who triggered the action.
	 * @param command The {@code String} command sent by the player.
	 */
	@Override
	protected void closeDoors(Player player, String command)
	{
		getClanHall().openCloseDoors(false);
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, "data/html/clanHallDoorman/doorman-closed.htm");
		html.replace("%objectId%", String.valueOf(objectId));
		player.sendPacket(html);
	}
	
	/**
	 * Retrieves the {@code ClanHall} associated with this doorman.<br>
	 * It searches for a nearby hall within a range of 500 units.<br>
	 * This method initializes the internal state if it is currently null.
	 * @return the {@code ClanHall} object or {@code null} if none is found.
	 */
	private ClanHall getClanHall()
	{
		if (!_init)
		{
			synchronized (this)
			{
				if (!_init)
				{
					_clanHall = ClanHallTable.getInstance().getNearbyClanHall(getX(), getY(), 500);
					if (_clanHall != null)
					{
						_hasEvolve = Arrays.binarySearch(CH_WITH_EVOLVE, _clanHall.getId()) >= 0;
					}
					
					_init = true;
				}
			}
		}
		
		return _clanHall;
	}
	
	/**
	 * Checks if the given {@code Player} belongs to the owner clan of the hall.<br>
	 * This method verifies that the player has a valid clan and matches the hall's owner ID.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player is an owner, {@code false} otherwise.
	 */
	@Override
	protected boolean isOwnerClan(Player player)
	{
		if (player.getClan() != null)
		{
			final ClanHall clanHall = getClanHall();
			if (clanHall != null)
			{
				return player.getClanId() == clanHall.getOwnerId();
			}
		}
		
		return false;
	}
}
