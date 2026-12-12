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
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.FortSiegeManager;
import org.l2jmobius.gameserver.managers.SiegeManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerClanJoin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerClanLeft;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogout;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerProfessionChange;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowCreatePledge;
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
		31326,31328,31331,31334,31336,31755,31958,31961,31965,31968,
		31974,31977,31996,32092,32093,32094,32095,32096,32097,32098,
		32145,32146,32147,32150,32153,32154,32157,32158,32160,32171,
		32193,32196,32199,32202,32205,32206,32209,32210,32213,32214,
		32217,32218,32221,32222,32225,32226,32229,32230,32233,32234
	};
	// @formatter:on
	private static final Map<String, String> LEADER_REQUIRED = new HashMap<>();
	static
	{
		LEADER_REQUIRED.put("9000-03.htm", "9000-03-no.htm");
		LEADER_REQUIRED.put("9000-04.htm", "9000-04-no.htm");
		LEADER_REQUIRED.put("9000-05.htm", "9000-05-no.htm");
		LEADER_REQUIRED.put("9000-07.htm", "9000-07-no.htm");
	}
	
	private static final SkillHolder[] ADVENTS =
	{
		new SkillHolder(19009, 1),
		new SkillHolder(19009, 2),
		new SkillHolder(19009, 3),
		new SkillHolder(19009, 4),
		new SkillHolder(19009, 5),
		new SkillHolder(19009, 6),
		new SkillHolder(19009, 7),
		new SkillHolder(19009, 8),
		new SkillHolder(19009, 9),
		new SkillHolder(19009, 10),
		new SkillHolder(19009, 11),
		new SkillHolder(19009, 12),
		new SkillHolder(19009, 13),
		new SkillHolder(19009, 14),
		new SkillHolder(19009, 15)
	};
	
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
		switch (commandStr[0])
		{
			case "create_clan":
			{
				player.sendPacket(ExShowCreatePledge.STATIC_PACKET);
				return null;
			}
			case "dissolve_clan":
			{
				dissolveClan(player);
				return null;
			}
			case "change_clan_leader":
			{
				if (cmdParams.isEmpty())
				{
					player.sendPacket(SystemMessageId.PLEASE_ENTER_YOUR_CLAN_NAME);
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
					player.sendPacket(SystemMessageId.THAT_PLAYER_IS_NOT_CURRENTLY_ONLINE);
					return null;
				}
				
				// To avoid clans with null clan leader, academy members shouldn't be eligible for clan leader.
				if (member.getPlayer().isAcademyMember())
				{
					player.sendPacket(SystemMessageId.THAT_PRIVILEGE_CANNOT_BE_GRANTED_TO_A_CLAN_ACADEMY_MEMBER);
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
				recoverClan(player);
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
	 * Handles logic when a player logs into the game.<br>
	 * This method checks if the player is a clan leader or has an online leader.<br>
	 * It applies specific effects to members based on these conditions.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		final Clan clan = player.getClan();
		if (player.isClanLeader() || (player.getPledgeType() == 100))
		{
			final Skill advent = getAdventSkill(clan);
			clan.getMembers().forEach(member ->
			{
				if (member.isOnline())
				{
					advent.applyEffects(member.getPlayer(), member.getPlayer());
				}
			});
		}
		else if (clan != null)
		{
			final Skill advent = getAdventSkill(clan);
			if (clan.getLeader().isOnline())
			{
				advent.applyEffects(player, player);
			}
			else
			{
				for (ClanMember member : clan.getMembers())
				{
					if (member.getPledgeType() == 100)
					{
						advent.applyEffects(player, player);
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Handles logic when a player logs out of the game.<br>
	 * If the logging out player is a clan leader, it removes the clan advent effect from all online members.<br>
	 * It also removes the clan advent effect from the logging out player if they belong to a clan.
	 * @param event The {@code OnPlayerLogout} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGOUT)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogout(OnPlayerLogout event)
	{
		final Player player = event.getPlayer();
		if (player.isClanLeader())
		{
			boolean removing = true;
			final Clan clan = player.getClan();
			for (ClanMember member : clan.getMembers())
			{
				if (member.getPledgeType() == 100)
				{
					removing = false;
					break;
				}
			}
			
			if (removing)
			{
				final Skill advent = getAdventSkill(clan);
				player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, advent);
				clan.getMembers().forEach(member ->
				{
					if (member.isOnline())
					{
						member.getPlayer().getEffectList().stopSkillEffects(SkillFinishType.REMOVED, advent);
					}
				});
			}
		}
	}
	
	/**
	 * Handles the logic when a player changes their profession.<br>
	 * This method checks if the player is a clan leader or has an online leader.<br>
	 * If true, it applies the {@code CLAN_ADVENT} skill effect to the player.
	 * @param event The {@code OnPlayerProfessionChange} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_PROFESSION_CHANGE)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onProfessionChange(OnPlayerProfessionChange event)
	{
		final Player player = event.getPlayer();
		final Clan clan = player.getClan();
		if (clan == null)
		{
			return;
		}
		
		if (player.isClanLeader() || clan.getLeader().isOnline())
		{
			final Skill advent = getAdventSkill(clan);
			if (clan.getLeader().isOnline())
			{
				advent.applyEffects(player, player);
			}
			else
			{
				for (ClanMember member : clan.getMembers())
				{
					if (member.getPledgeType() == 100)
					{
						advent.applyEffects(player, player);
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Handles the logic when a player joins a clan.<br>
	 * This method checks if the clan leader is currently online.<br>
	 * If the leader is online, it applies the {@code CLAN_ADVENT} skill effect to the player.
	 * @param event The {@code OnPlayerClanJoin} event containing the member data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_CLAN_JOIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerClanJoin(OnPlayerClanJoin event)
	{
		final Player player = event.getClanMember().getPlayer();
		final Clan clan = player.getClan();
		final Skill advent = getAdventSkill(clan);
		if (clan.getLeader().isOnline())
		{
			advent.applyEffects(player, player);
		}
		else
		{
			for (ClanMember member : clan.getMembers())
			{
				if (member.getPledgeType() == 100)
				{
					advent.applyEffects(player, player);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles the logic when a player leaves a clan.<br>
	 * This method removes the {@code CLAN_ADVENT} skill effect from the player.
	 * @param event The {@code OnPlayerClanLeft} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_CLAN_LEFT)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerClanLeft(OnPlayerClanLeft event)
	{
		event.getClanMember().getPlayer().getEffectList().stopSkillEffects(SkillFinishType.REMOVED, getAdventSkill(event.getClan()));
	}
	
	/**
	 * Retrieves the special skill associated with a clan's level.<br>
	 * It calculates the correct index based on the {@code Clan} level.<br>
	 * The result is clamped to ensure it stays within the valid range of the {@code ADVENTS} array.
	 * @param clan The {@code Clan} object used to determine the skill level.
	 * @return The {@code Skill} corresponding to the clan's current progress.
	 */
	private Skill getAdventSkill(Clan clan)
	{
		return ADVENTS[Math.max(Math.min(clan.getLevel() - 1, ADVENTS.length - 1), 0)].getSkill();
	}
	
	/**
	 * Initiates the dissolution process for the player's clan.<br>
	 * Validates that the {@code Player} is a leader and meets all requirements.<br>
	 * Sets an expiry time for the dissolution based on {@code PlayerConfig}.<br>
	 * Applies an experience penalty to the {@code Player} and schedules removal from {@code ClanTable}.
	 * @param player The {@code Player} who is attempting to dissolve their clan.
	 */
	private void dissolveClan(Player player)
	{
		if (!player.isClanLeader())
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		final Clan clan = player.getClan();
		if (clan.getAllyId() != 0)
		{
			player.sendPacket(SystemMessageId.THE_SELECTED_CLAN_HAS_APPLIED_FOR_DISBANDMENT_2);
			return;
		}
		
		if (clan.isAtWar())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_DISSOLVE_A_CLAN_WHILE_ENGAGED_IN_A_WAR);
			return;
		}
		
		if ((clan.getCastleId() != 0) || (clan.getHideoutId() != 0) || (clan.getFortId() != 0))
		{
			player.sendPacket(SystemMessageId.YOU_CAN_T_DISBAND_THE_CLAN_THAT_HAS_A_CLAN_HALL_OR_CASTLE);
			return;
		}
		
		for (Castle castle : CastleManager.getInstance().getCastles())
		{
			if (SiegeManager.getInstance().checkIsRegistered(clan, castle.getResidenceId()))
			{
				player.sendPacket(SystemMessageId.YOU_CANNOT_DISSOLVE_A_CLAN_DURING_A_SIEGE_OR_WHILE_PROTECTING_A_CASTLE);
				return;
			}
		}
		
		for (Fort fort : FortManager.getInstance().getForts())
		{
			if (FortSiegeManager.getInstance().checkIsRegistered(clan, fort.getResidenceId()))
			{
				player.sendPacket(SystemMessageId.YOU_CANNOT_DISSOLVE_A_CLAN_DURING_A_SIEGE_OR_WHILE_PROTECTING_A_CASTLE);
				return;
			}
		}
		
		if (player.isInsideZone(ZoneId.SIEGE))
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_DISSOLVE_A_CLAN_DURING_A_SIEGE_OR_WHILE_PROTECTING_A_CASTLE);
			return;
		}
		
		if (clan.getDissolvingExpiryTime() > System.currentTimeMillis())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_ALREADY_REQUESTED_THE_DISSOLUTION_OF_S1_CLAN);
			sm.addString(clan.getName());
			player.sendPacket(sm);
			return;
		}
		
		clan.setDissolvingExpiryTime(System.currentTimeMillis() + (PlayerConfig.ALT_CLAN_DISSOLVE_DAYS * 86400000)); // 24*60*60*1000 = 86400000
		clan.updateClanInDB();
		
		// The clan leader should take the XP penalty of a full death.
		player.calculateDeathExpPenalty(null);
		ClanTable.getInstance().scheduleRemoveClan(clan.getId());
	}
	
	/**
	 * Cancels the dissolution process for a clan.<br>
	 * This method checks if the {@code Player} is the leader of the clan.<br>
	 * If authorized, it resets the expiry time and updates the database.
	 * @param player The {@code Player} who is attempting to recover the clan.
	 */
	private void recoverClan(Player player)
	{
		if (!player.isClanLeader())
		{
			player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		final Clan clan = player.getClan();
		if (clan.getDissolvingExpiryTime() == 0)
		{
			player.sendPacket(SystemMessageId.THERE_ARE_NO_REQUESTS_TO_DISPERSE);
			return;
		}
		
		clan.setDissolvingExpiryTime(0);
		clan.updateClanInDB();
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
