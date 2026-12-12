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
package ai.others.VillageMaster.ClanMaster;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.ServerConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.SiegeManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillLaunched;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * This class handles the logic for the {@code ClanMaster} NPC script.<br>
 * It manages interactions related to clan membership and player actions within a village.<br>
 * It extends the base {@code Script} class to provide specific behaviors for this entity.
 * @author UnAfraid, Mobius
 */
public class ClanMaster extends Script
{
	// @formatter:off
	private static final int[] NPCS =
	{
		30026,30031,30037,30066,30070,30109,30115,30120,30154,30174,
		30175,30176,30187,30191,30195,30288,30289,30290,30297,30358,
		30373,30462,30474,30498,30499,30500,30503,30504,30505,30508,
		30511,30512,30513,30520,30525,30565,30594,30595,30676,30677,
		30681,30685,30687,30689,30694,30699,30704,30845,30847,30849,
		30854,30857,30862,30865,30894,30897,30900,30905,30910,30913,
		31269,31272,31276,31279,31285,31288,31314,31317,31321,31324,
		31326,31328,31331,31334,31336,31755,
	};
	// @formatter:on
	private static final Map<String, String> LEADER_REQUIRED = new HashMap<>();
	static
	{
		LEADER_REQUIRED.put("9000-03.htm", "9000-03-no.htm");
		LEADER_REQUIRED.put("9000-04.htm", "9000-04-no.htm");
		LEADER_REQUIRED.put("9000-05.htm", "9000-05-no.htm");
		LEADER_REQUIRED.put("9000-07.htm", "9000-07-no.htm");
		LEADER_REQUIRED.put("9000-15.htm", "9000-07-no.htm");
	}
	
	/**
	 * Private constructor for the {@code ClanMaster} class.<br>
	 * This constructor initializes the script by registering NPCs and talk IDs.
	 */
	private ClanMaster()
	{
		addStartNpc(NPCS);
		addTalkId(NPCS);
	}
	
	/**
	 * Handles specific events triggered by the {@code ClanMaster}.<br>
	 * Clan commands such as creation, dissolution and leader change are processed first.<br>
	 * This method checks if a player has the required permissions for an action.<br>
	 * It returns a custom message if the player is not a clan leader.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance performing the action.
	 * @return A string message to be displayed to the player.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String[] commandStr = event.split(" ");
		final String cmdParams = commandStr.length >= 2 ? commandStr[1] : "";
		final String cmdParams2 = commandStr.length >= 3 ? commandStr[2] : "";
		switch (commandStr[0])
		{
			case "create_clan":
			{
				if (cmdParams.isEmpty())
				{
					player.sendPacket(SystemMessageId.CREATE_CLAN_NAME);
					return null;
				}
				
				if (!cmdParams2.isEmpty() || !isValidName(cmdParams))
				{
					player.sendPacket(SystemMessageId.CLAN_NAME_IS_INCORRECT);
					return null;
				}
				
				ClanTable.getInstance().createClan(player, cmdParams);
				return null;
			}
			case "dissolve_clan":
			{
				dissolveClan(player, player.getClanId());
				return null;
			}
			case "change_clan_leader":
			{
				if (cmdParams.isEmpty())
				{
					return null;
				}
				
				if (!player.isClanLeader())
				{
					player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
					return null;
				}
				
				if (player.getName().equalsIgnoreCase(cmdParams))
				{
					return null;
				}
				
				final Clan clan = player.getClan();
				final ClanMember member = clan.getClanMember(cmdParams);
				if (member == null)
				{
					final SystemMessage sm = new SystemMessage(SystemMessageId.S1_DOES_NOT_EXIST);
					sm.addString(cmdParams);
					player.sendPacket(sm);
					return null;
				}
				
				if (!member.isOnline())
				{
					player.sendPacket(SystemMessageId.THE_USER_YOU_INVITED_IS_NOT_ONLINE);
					return null;
				}
				
				if (PlayerConfig.ALT_CLAN_LEADER_INSTANT_ACTIVATION)
				{
					clan.setNewLeader(member);
				}
				else
				{
					final NpcHtmlMessage msg = new NpcHtmlMessage(npc.getObjectId());
					if (clan.getNewLeaderId() == 0)
					{
						clan.setNewLeaderId(member.getObjectId(), true);
						msg.setFile(player, "data/scripts/ai/others/VillageMaster/ClanMaster/9000-07-success.htm");
					}
					else
					{
						msg.setFile(player, "data/scripts/ai/others/VillageMaster/ClanMaster/9000-07-in-progress.htm");
					}
					
					player.sendPacket(msg);
				}
				
				return null;
			}
			case "cancel_clan_leader_change":
			{
				if (!player.isClanLeader())
				{
					player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
					return null;
				}
				
				final Clan clan = player.getClan();
				final NpcHtmlMessage msg = new NpcHtmlMessage(npc.getObjectId());
				if (clan.getNewLeaderId() != 0)
				{
					clan.setNewLeaderId(0, true);
					msg.setFile(player, "data/scripts/ai/others/VillageMaster/ClanMaster/9000-07-canceled.htm");
				}
				else
				{
					msg.setHtml("<html><body>You don't have clan leader delegation applications submitted yet!</body></html>");
				}
				
				player.sendPacket(msg);
				return null;
			}
			case "recover_clan":
			{
				recoverClan(player, player.getClanId());
				return null;
			}
			case "increase_clan_level":
			{
				if (player.getClan().levelUpClan(player))
				{
					player.broadcastSkillPacket(new MagicSkillUse(player, 5103, 1, 0, 0), player);
					player.broadcastSkillPacket(new MagicSkillLaunched(player, 5103, 1), player);
				}
				
				return null;
			}
			default:
			{
				break;
			}
		}
		
		if (LEADER_REQUIRED.containsKey(event) && !player.isClanLeader())
		{
			return LEADER_REQUIRED.get(event);
		}
		
		return event;
	}
	
	/**
	 * Handles the interaction when a player talks to a specific {@code Npc}.<br>
	 * It returns the path to the HTML file that should be displayed.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML file to show.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		return "9000-01.htm";
	}
	
	/**
	 * Dissolves the clan for the specified player.<br>
	 * This method checks if the leader is authorized and if the clan meets all requirements to be disbanded.<br>
	 * If successful, it schedules the removal of the clan from the database and applies an experience penalty.
	 * @param player The {@code Player} who is attempting to dissolve the clan.
	 * @param clanId The unique identifier for the clan to be dissolved.
	 */
	private void dissolveClan(Player player, int clanId)
	{
		if (!player.isClanLeader())
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		final Clan clan = player.getClan();
		if (clan.getAllyId() != 0)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_DISPERSE_THE_CLANS_IN_YOUR_ALLIANCE);
			return;
		}
		
		if (clan.isAtWar())
		{
			player.sendPacket(SystemMessageId.CANNOT_DISPERSE_CLAN_IN_THE_MIDDLE_OF_WAR);
			return;
		}
		
		if ((clan.getCastleId() != 0) || (clan.getHideoutId() != 0))
		{
			player.sendPacket(SystemMessageId.A_CLAN_THAT_OWNS_A_CLAN_HALL_OR_CASTLE_CANNOT_DISPERSE);
			return;
		}
		
		for (Castle castle : CastleManager.getInstance().getCastles())
		{
			if (SiegeManager.getInstance().checkIsRegistered(clan, castle.getResidenceId()))
			{
				player.sendPacket(SystemMessageId.CANNOT_DISPERSE_CLAN_DURING_SIEGE_OR_WHILE_PROTECTING_CASTLE);
				return;
			}
		}
		
		if (player.isInsideZone(ZoneId.SIEGE))
		{
			player.sendPacket(SystemMessageId.CANNOT_DISPERSE_CLAN_DURING_SIEGE_OR_WHILE_PROTECTING_CASTLE);
			return;
		}
		
		if (clan.getDissolvingExpiryTime() > System.currentTimeMillis())
		{
			player.sendPacket(SystemMessageId.DISPERSION_HAS_ALREADY_BEEN_REQUESTED);
			return;
		}
		
		clan.setDissolvingExpiryTime(System.currentTimeMillis() + (PlayerConfig.ALT_CLAN_DISSOLVE_DAYS * 86400000)); // 24*60*60*1000 = 86400000
		clan.updateClanInDB();
		
		// The clan leader should take the XP penalty of a full death.
		player.calculateDeathExpPenalty(null, false);
		ClanTable.getInstance().scheduleRemoveClan(clan.getId());
	}
	
	/**
	 * Cancels the dissolution process for a specific clan.<br>
	 * This method checks if the {@code Player} is the leader before proceeding.<br>
	 * It resets the expiry time and updates the database record.
	 * @param player The {@code Player} attempting to recover the clan.
	 * @param clanId The unique identifier of the clan to be recovered.
	 */
	private void recoverClan(Player player, int clanId)
	{
		if (!player.isClanLeader())
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		final Clan clan = player.getClan();
		if (clan.getDissolvingExpiryTime() == 0)
		{
			player.sendMessage("There are no requests to disperse.");
			return;
		}
		
		clan.setDissolvingExpiryTime(0);
		clan.updateClanInDB();
	}
	
	/**
	 * Checks if the provided name follows the allowed format.<br>
	 * It validates the string against the pattern defined in {@code ServerConfig}.
	 * @param name The name to validate.
	 * @return {@code true} if the name is valid, {@code false} otherwise.
	 */
	private static boolean isValidName(String name)
	{
		return ServerConfig.CLAN_NAME_TEMPLATE_PATTERN.matcher(name).matches();
	}
	
	/**
	 * This is the entry point for the {@code ClanMaster} class.<br>
	 * It initializes a new instance of the {@code ClanMaster} script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ClanMaster();
	}
}
