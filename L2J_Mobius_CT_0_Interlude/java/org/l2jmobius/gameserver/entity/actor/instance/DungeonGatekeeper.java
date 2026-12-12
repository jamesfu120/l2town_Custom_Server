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

import java.util.StringTokenizer;

import org.l2jmobius.gameserver.config.FeatureConfig;
import org.l2jmobius.gameserver.data.xml.TeleporterData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.teleporter.TeleportHolder;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Manages the logic for dungeon entrance NPCs that control player access.<br>
 * This class handles teleportation and requirements for entering specific instances.
 */
public class DungeonGatekeeper extends Npc
{
	/**
	 * Creates a new instance of a {@code DungeonGatekeeper}.<br>
	 * This constructor initializes the NPC using the provided template.<br>
	 * It sets the entity type to {@code InstanceType.DungeonGatekeeper}.
	 * @param template The {@code NpcTemplate} used to create this gatekeeper.
	 */
	public DungeonGatekeeper(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.DungeonGatekeeper);
	}
	
	/**
	 * Processes bypass commands sent by a {@code Player}.<br>
	 * It handles teleportation logic for specific dungeon gates.<br>
	 * The method validates cabal ownership and seal requirements.<br>
	 * If the command is unknown, it calls the superclass implementation.
	 * @param player The {@code Player} who sent the command.
	 * @param command The raw string command received from the client.
	 */
	@Override
	public void onBypassFeedback(Player player, String command)
	{
		player.sendPacket(ActionFailed.STATIC_PACKET);
		
		final StringTokenizer st = new StringTokenizer(command, " ");
		final String actualCommand = st.nextToken(); // Get actual command
		String filename = SevenSigns.SEVEN_SIGNS_HTML_PATH;
		if (actualCommand.startsWith("necro"))
		{
			if (!FeatureConfig.ALT_SEVENSIGNS_OPEN_NECROPOLIS && !canEnter(player, SevenSigns.SEAL_AVARICE))
			{
				final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
				filename += "necro_no.htm";
				html.setFile(player, filename);
				player.sendPacket(html);
			}
			else
			{
				doTeleport(player, Integer.parseInt(st.nextToken()));
				player.setIn7sDungeon(true);
			}
		}
		else if (actualCommand.startsWith("cata"))
		{
			if (!FeatureConfig.ALT_SEVENSIGNS_OPEN_CATACUMBS && !canEnter(player, SevenSigns.SEAL_GNOSIS))
			{
				final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
				filename += "cata_no.htm";
				html.setFile(player, filename);
				player.sendPacket(html);
			}
			else
			{
				doTeleport(player, Integer.parseInt(st.nextToken()));
				player.setIn7sDungeon(true);
			}
		}
		else if (actualCommand.startsWith("exit"))
		{
			doTeleport(player, Integer.parseInt(st.nextToken()));
			player.setIn7sDungeon(false);
		}
		else if (actualCommand.startsWith("goto"))
		{
			doTeleport(player, Integer.parseInt(st.nextToken()));
		}
		else
		{
			super.onBypassFeedback(player, command);
		}
	}
	
	/**
	 * Checks the retail Seven Signs dungeon entry rules for a seal.<br>
	 * During the recruitment period anyone may enter, during the competition period any cabal member.<br>
	 * During the results and seal effective periods any cabal member may enter while nobody owns the seal, otherwise only the cabal owning it.
	 * @param player The {@code Player} asking to enter.
	 * @param seal The seal guarding the dungeon.
	 * @return {@code true} if the player may enter, {@code false} otherwise.
	 */
	private boolean canEnter(Player player, int seal)
	{
		final SevenSigns sevenSigns = SevenSigns.getInstance();
		final int playerCabal = sevenSigns.getPlayerCabal(player.getObjectId());
		switch (sevenSigns.getCurrentPeriod())
		{
			case SevenSigns.PERIOD_COMPETITION:
			{
				return playerCabal != SevenSigns.CABAL_NULL;
			}
			case SevenSigns.PERIOD_COMP_RESULTS:
			case SevenSigns.PERIOD_SEAL_VALIDATION:
			{
				final int sealOwner = sevenSigns.getSealOwner(seal);
				return (playerCabal != SevenSigns.CABAL_NULL) && ((sealOwner == SevenSigns.CABAL_NULL) || (playerCabal == sealOwner));
			}
			default:
			{
				return true;
			}
		}
	}
	
	/**
	 * Teleports a player to a specific location.<br>
	 * This method looks up the destination based on an ID.<br>
	 * It sends a failure packet if no destination is found.
	 * @param player The {@code Player} to be moved.
	 * @param value The unique identifier for the teleport destination.
	 */
	private void doTeleport(Player player, int value)
	{
		final TeleportHolder holder = TeleporterData.getInstance().getHolder(getId(), TeleportType.OTHER.name());
		if (holder != null)
		{
			holder.doTeleport(player, this, value);
		}
		else
		{
			LOGGER.warning("No teleport destination with id:" + value);
		}
		
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	/**
	 * Retrieves the file path for a specific NPC HTML. <br>
	 * It constructs a path based on the provided ID and value.
	 * @param npcId The unique identifier of the NPC.
	 * @param value An additional value used to differentiate the HTML file.
	 * @return A {@code String} representing the full path to the .htm file.
	 */
	@Override
	public String getHtmlPath(int npcId, int value)
	{
		String pom = "";
		if (value == 0)
		{
			pom = Integer.toString(npcId);
		}
		else
		{
			pom = npcId + "-" + value;
		}
		
		return "data/html/teleporter/" + pom + ".htm";
	}
}
