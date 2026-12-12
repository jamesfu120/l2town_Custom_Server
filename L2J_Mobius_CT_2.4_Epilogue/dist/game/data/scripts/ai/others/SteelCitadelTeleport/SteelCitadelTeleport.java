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
package ai.others.SteelCitadelTeleport;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.CommandChannel;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.zone.type.BossZone;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the teleportation logic for the Steel Citadel.<br>
 * This {@code Script} manages how entities move between specific locations within this zone.
 * @author GKR, Mobius
 */
public class SteelCitadelTeleport extends Script
{
	// NPCs
	private static final int BELETH = 29118;
	private static final int NAIA_CUBE = 32376;
	
	// Location
	private static final Location TELEPORT_CITADEL = new Location(16342, 209557, -9352);
	
	// Zone
	private static final BossZone BELETH_ZONE = ZoneManager.getInstance().getZoneById(12018, BossZone.class);
	
	/**
	 * Private constructor for the {@code SteelCitadelTeleport} class.<br>
	 * It initializes the script by registering the required NPCs and talk IDs.
	 */
	private SteelCitadelTeleport()
	{
		addStartNpc(NAIA_CUBE);
		addTalkId(NAIA_CUBE);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * This method checks the status of the boss and teleports eligible party members.<br>
	 * It returns different HTML files based on the current game state.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the HTML file to display, or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int belethStatus = GrandBossManager.getInstance().getStatus(BELETH);
		if (belethStatus == 3)
		{
			return "32376-02.htm";
		}
		
		if (belethStatus > 0)
		{
			return "32376-03.htm";
		}
		
		final CommandChannel channel = player.getParty() == null ? null : player.getParty().getCommandChannel();
		if ((channel == null) || (channel.getLeader().getObjectId() != player.getObjectId()) || (channel.getMemberCount() < GrandBossConfig.BELETH_MIN_PLAYERS))
		{
			return "32376-02a.htm";
		}
		
		if (BELETH_ZONE != null)
		{
			GrandBossManager.getInstance().setStatus(BELETH, 1);
			for (Party party : channel.getParties())
			{
				if (party == null)
				{
					continue;
				}
				
				for (Player pl : party.getMembers())
				{
					if (pl.isInsideRadius3D(npc.getX(), npc.getY(), npc.getZ(), 3000))
					{
						BELETH_ZONE.allowPlayerEntry(pl, 30);
						pl.teleToLocation(TELEPORT_CITADEL, true);
					}
				}
			}
		}
		
		return null;
	}
	
	/**
	 * This is the entry point for the {@code SteelCitadelTeleport} script.<br>
	 * It initializes a new instance of the class to start the teleport logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SteelCitadelTeleport();
	}
}
