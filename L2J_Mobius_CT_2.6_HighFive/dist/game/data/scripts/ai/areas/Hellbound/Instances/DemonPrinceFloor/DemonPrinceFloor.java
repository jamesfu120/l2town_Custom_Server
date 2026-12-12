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
package ai.areas.Hellbound.Instances.DemonPrinceFloor;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Defines the logic and behavior for the {@code DemonPrinceFloor} instance zone.<br>
 * This class handles the specific scripts and mechanics associated with this floor.
 * @author GKR
 */
public class DemonPrinceFloor extends InstanceScript
{
	// NPCs
	private static final int GK_4 = 32748;
	private static final int CUBE = 32375;
	private static final int DEMON_PRINCE = 25540;
	
	// Item
	private static final int SEAL_BREAKER_5 = 15515;
	
	// Location
	private static final Location ENTRY_POINT = new Location(-22208, 277056, -8239);
	
	// Misc
	private static final int TEMPLATE_ID = 142;
	private static final int MIN_LV = 78;
	
	/**
	 * Initializes the {@code DemonPrinceFloor} instance script.<br>
	 * This constructor sets up the required NPCs and talk IDs.<br>
	 * It also registers the kill conditions for the floor.
	 */
	public DemonPrinceFloor()
	{
		super(TEMPLATE_ID);
		addStartNpc(GK_4, CUBE);
		addTalkId(GK_4, CUBE);
		addKillId(DEMON_PRINCE);
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * It checks for specific NPC IDs to trigger instance entry or teleportation.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return A string representing the HTML text to display, or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (npc.getId() == GK_4)
		{
			if (!player.isGM())
			{
				final Party party = player.getParty();
				if (party == null)
				{
					return "gk-noparty.htm";
				}
				
				if (!party.isLeader(player))
				{
					return "gk-noleader.htm";
				}
			}
			
			if ((getPlayerInstance(player) != null) || checkConditions(player))
			{
				enterInstance(player, npc, TEMPLATE_ID);
			}
		}
		else
		{
			final Instance instance = npc.getInstanceWorld();
			if (instance != null)
			{
				teleportPlayerOut(player, instance);
			}
		}
		
		return null;
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for completing the instance and spawning new entities.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			addSpawn(CUBE, -22144, 278744, -8239, 0, false, 0, false, instance.getId());
			instance.finishInstance();
		}
	}
	
	/**
	 * Verifies if the {@code Player} meets all requirements to enter the instance.<br>
	 * This method checks for GM status, party leadership, level, location, and items.<br>
	 * It also ensures that no members are currently in another instance or on cooldown.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @return {@code true} if all conditions are met; {@code false} otherwise.
	 */
	private boolean checkConditions(Player player)
	{
		if (player.isGM())
		{
			return true;
		}
		
		final Party party = player.getParty();
		if ((party == null) || !party.isLeader(player))
		{
			player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
			return false;
		}
		
		for (Player partyMember : party.getMembers())
		{
			if (partyMember.getLevel() < MIN_LV)
			{
				party.broadcastPacket(new SystemMessage(SystemMessageId.C1_S_LEVEL_DOES_NOT_CORRESPOND_TO_THE_REQUIREMENTS_FOR_ENTRY).addPcName(partyMember));
				return false;
			}
			
			if (!LocationUtil.checkIfInRange(500, player, partyMember, true))
			{
				party.broadcastPacket(new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED).addPcName(partyMember));
				return false;
			}
			
			if (InstanceManager.getInstance().getPlayerInstance(player, false) != null)
			{
				party.broadcastPacket(new SystemMessage(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON).addPcName(partyMember));
				return false;
			}
			
			if (System.currentTimeMillis() < InstanceManager.getInstance().getInstanceTime(partyMember, TEMPLATE_ID))
			{
				party.broadcastPacket(new SystemMessage(SystemMessageId.C1_MAY_NOT_RE_ENTER_YET).addPcName(partyMember));
				return false;
			}
			
			if (partyMember.getInventory().getInventoryItemCount(SEAL_BREAKER_5, -1, false) < 1)
			{
				party.broadcastPacket(new SystemMessage(SystemMessageId.C1_S_QUEST_REQUIREMENT_IS_NOT_SUFFICIENT_AND_CANNOT_BE_ENTERED).addPcName(partyMember));
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Handles logic when a player enters the instance.<br>
	 * Teleports players to the entry point and manages quest items if it is their first time.
	 * @param player The {@code Player} entering the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean indicating if this is the player's first entrance.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		if (firstEnter)
		{
			final Party party = player.getParty();
			if (party == null)
			{
				player.teleToLocation(ENTRY_POINT, instance);
				player.destroyItemByItemId(ItemProcessType.QUEST, SEAL_BREAKER_5, 1, null, true);
				instance.addAllowed(player);
			}
			else
			{
				for (Player partyMember : party.getMembers())
				{
					partyMember.teleToLocation(ENTRY_POINT, instance);
					partyMember.destroyItemByItemId(ItemProcessType.QUEST, SEAL_BREAKER_5, 1, null, true);
					instance.addAllowed(partyMember);
				}
			}
		}
		else
		{
			player.teleToLocation(ENTRY_POINT, instance);
		}
	}
}
