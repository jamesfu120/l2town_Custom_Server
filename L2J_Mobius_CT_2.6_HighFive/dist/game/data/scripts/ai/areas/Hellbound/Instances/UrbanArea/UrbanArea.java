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
package ai.areas.Hellbound.Instances.UrbanArea;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

import ai.areas.Hellbound.HellboundEngine;

/**
 * Defines the logic and behavior for the {@code UrbanArea} instance zone.<br>
 * This class handles the specific scripts and mechanics required for this area.
 * @author GKR
 */
public class UrbanArea extends InstanceScript
{
	// NPCs
	private static final int TOMBSTONE = 32343;
	private static final int KANAF = 32346;
	private static final int KEYMASTER = 22361;
	private static final int AMASKARI = 22449;
	private static final int DOWNTOWN_NATIVE = 32358;
	private static final int TOWN_GUARD = 22359;
	private static final int TOWN_PATROL = 22360;
	
	// Items
	private static final int KEY = 9714;
	
	// Skills
	private static final SkillHolder STONE = new SkillHolder(4616, 1);
	
	// Locations
	private static final Location AMASKARI_SPAWN_POINT = new Location(19424, 253360, -2032, 16860);
	private static final Location ENTRY_POINT = new Location(14117, 255434, -2016);
	
	// Misc
	private static final int TEMPLATE_ID = 2;
	private static final int MIN_LV = 78;
	private static final int ATTACKED = 1;
	
	private static final NpcStringId[] NPCSTRING_ID =
	{
		NpcStringId.INVADER,
		NpcStringId.YOU_HAVE_DONE_WELL_IN_FINDING_ME_BUT_I_CANNOT_JUST_HAND_YOU_THE_KEY
	};
	
	private static final NpcStringId[] NATIVES_NPCSTRING_ID =
	{
		NpcStringId.THANK_YOU_FOR_SAVING_ME,
		NpcStringId.GUARDS_ARE_COMING_RUN,
		NpcStringId.NOW_I_CAN_ESCAPE_ON_MY_OWN
	};
	
	/**
	 * Initializes the {@code UrbanArea} instance script.<br>
	 * This constructor sets up all required NPCs and interaction IDs.<br>
	 * It defines the starting conditions for the urban zone.
	 */
	public UrbanArea()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(DOWNTOWN_NATIVE);
		addStartNpc(KANAF, DOWNTOWN_NATIVE, TOMBSTONE);
		addTalkId(KANAF, DOWNTOWN_NATIVE, TOMBSTONE);
		addAttackId(TOWN_GUARD, KEYMASTER);
		addAggroRangeEnterId(TOWN_GUARD);
		addKillId(AMASKARI);
		addSpawnId(DOWNTOWN_NATIVE, TOWN_GUARD, TOWN_PATROL, KEYMASTER);
	}
	
	/**
	 * Handles specific events for NPCs within the Urban Area.<br>
	 * This method processes logic for rebuffing and breaking chains.<br>
	 * It also manages trust updates and NPC despawning based on quest progress.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return The result of the super class event handler.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance instance = npc == null ? null : npc.getInstanceWorld();
		if ((instance != null) && (npc != null) && (npc.getId() == DOWNTOWN_NATIVE))
		{
			if (event.equalsIgnoreCase("break_chains"))
			{
				if (!npc.isAffectedBySkill(STONE.getSkillId()) || instance.getParameters().getBoolean("isAmaskariDead", false))
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NATIVES_NPCSTRING_ID[0]);
					npc.broadcastSay(ChatType.NPC_GENERAL, NATIVES_NPCSTRING_ID[2]);
				}
				else
				{
					cancelScriptTimer("rebuff", npc);
					if (npc.isAffectedBySkill(STONE.getSkillId()))
					{
						npc.stopSkillEffects(SkillFinishType.SILENT, STONE.getSkillId());
					}
					
					npc.broadcastSay(ChatType.NPC_GENERAL, NATIVES_NPCSTRING_ID[0]);
					npc.broadcastSay(ChatType.NPC_GENERAL, NATIVES_NPCSTRING_ID[1]);
					HellboundEngine.getInstance().updateTrust(10, true);
					npc.scheduleDespawn(3000);
					
					callAmaskari(npc, instance, 5000);
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timers of the {@code UrbanArea} instance.<br>
	 * It renews the petrification of the natives while Amaskari lives and brings Amaskari to her caller.
	 * @param event The name of the timer.
	 * @param params The parameters of the timer.
	 * @param npc The {@code Npc} of the timer.
	 * @param player The {@code Player} of the timer.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.equals("CALL_AMASKARI"))
		{
			final Npc caller = params.getObject("caller", Npc.class);
			if (!caller.isDead() && !npc.isDead())
			{
				npc.teleToLocation(caller.getLocation());
				npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.I_LL_MAKE_YOU_FEEL_SUFFERING_LIKE_A_FLAME_THAT_IS_NEVER_EXTINGUISHED));
			}
			
			return;
		}
		
		final Instance instance = npc == null ? null : npc.getInstanceWorld();
		if ((instance != null) && (npc != null) && (npc.getId() == DOWNTOWN_NATIVE))
		{
			if (event.equalsIgnoreCase("rebuff") && !instance.getParameters().getBoolean("isAmaskariDead", false))
			{
				STONE.getSkill().applyEffects(npc, npc);
			}
		}
	}
	
	/**
	 * Handles the dialogue for a player's first interaction with an {@code Npc}.<br>
	 * It checks if the {@code Npc} is affected by a specific skill.<br>
	 * Returns different HTML files based on that condition.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (!npc.isAffectedBySkill(STONE.getSkillId()))
		{
			return "32358-02.htm";
		}
		
		return "32358-01.htm";
	}
	
	/**
	 * Handles the interaction logic when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks specific conditions for NPCs like {@code KANAF} and {@code TOMBSTONE}.<br>
	 * The method returns the appropriate HTML text or triggers instance entry.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the talk.
	 * @return The name of the HTML file to display, or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = null;
		final int npcId = npc.getId();
		if (npcId == KANAF)
		{
			if (!player.isGM())
			{
				if (HellboundEngine.getInstance().getLevel() < 10)
				{
					htmltext = "32346-lvl.htm";
				}
				
				if (player.getParty() == null)
				{
					htmltext = "32346-party.htm";
				}
			}
			
			if ((htmltext == null) && ((getPlayerInstance(player) != null) || checkConditions(player)))
			{
				enterInstance(player, npc, TEMPLATE_ID);
			}
		}
		else if (npcId == TOMBSTONE)
		{
			final Instance instance = npc.getInstanceWorld();
			if (instance != null)
			{
				final Party party = player.getParty();
				if (party == null)
				{
					htmltext = "32343-02.htm";
				}
				else if (npc.isBusy())
				{
					htmltext = "32343-02c.htm";
				}
				else if (player.getInventory().getInventoryItemCount(KEY, -1, false) >= 1)
				{
					for (Player partyMember : party.getMembers())
					{
						if (!LocationUtil.checkIfInRange(300, npc, partyMember, true))
						{
							return "32343-02b.htm";
						}
					}
					
					if (player.destroyItemByItemId(ItemProcessType.QUEST, KEY, 1, npc, true))
					{
						npc.setBusy(true);
						instance.finishInstance(5); // Destroy the instance after 5 minutes.
						htmltext = "32343-02d.htm";
					}
				}
				else
				{
					htmltext = "32343-02a.htm";
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method is called when an {@code Npc} spawns in the instance.<br>
	 * It configures specific behaviors for different NPC types.<br>
	 * For example, it disables auto attack and starts timers for certain guards.
	 * @param npc The {@code Npc} that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final int npcId = npc.getId();
		if (npcId == DOWNTOWN_NATIVE)
		{
			npc.setAutoAttackable(false);
			STONE.getSkill().applyEffects(npc, npc);
			startScriptTimer("rebuff", 357000, npc);
		}
		else if ((npcId == TOWN_GUARD) || (npcId == KEYMASTER))
		{
			npc.setBusy(false);
			npc.setScriptValue(0);
		}
	}
	
	/**
	 * Handles logic when a player enters the aggro range of an {@code Npc}.<br>
	 * This method triggers specific NPC behaviors and potential summons.
	 * @param npc The {@code Npc} that has been entered by the player.
	 * @param player The {@code Player} who entered the aggro range.
	 * @param isSummon A boolean indicating if the action was triggered by a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if ((instance != null) && !npc.isBusy())
		{
			npc.broadcastSay(ChatType.NPC_GENERAL, NPCSTRING_ID[0]);
			npc.setBusy(true);
			
			callAmaskari(npc, instance, 1000);
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} attacks a {@code Player}.<br>
	 * It triggers specific NPC dialogue and manages the spawning of Amaskari.
	 * @param npc The {@code Npc} performing the attack.
	 * @param attacker The {@code Player} being attacked.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance instance = npc.getInstanceWorld();
		if ((instance != null) && !instance.getParameters().getBoolean("isAmaskariDead", false) && !(npc.isScriptValue(ATTACKED) || npc.isBusy()))
		{
			int msgId;
			int range;
			switch (npc.getId())
			{
				case TOWN_GUARD:
				{
					msgId = 0;
					range = 1000;
					break;
				}
				case KEYMASTER:
				{
					msgId = 1;
					range = 5000;
					break;
				}
				default:
				{
					msgId = -1;
					range = 0;
					break;
				}
			}
			
			if (msgId >= 0)
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NPCSTRING_ID[msgId], range);
			}
			
			npc.setBusy(true);
			npc.setScriptValue(ATTACKED);
			
			callAmaskari(npc, instance, range);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It updates the instance state to reflect that a specific boss is dead.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			instance.setParameter("isAmaskariDead", true);
		}
	}
	
	/**
	 * Verifies if the {@code Player} meets the requirements to enter the instance.<br>
	 * This method checks for GM status, party leadership, minimum level, and proximity.<br>
	 * It also ensures no members are currently in another instance zone.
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
			
			if (!LocationUtil.checkIfInRange(1000, player, partyMember, true))
			{
				party.broadcastPacket(new SystemMessage(SystemMessageId.C1_IS_IN_A_LOCATION_WHICH_CANNOT_BE_ENTERED_THEREFORE_IT_CANNOT_BE_PROCESSED).addPcName(partyMember));
				return false;
			}
			
			if (InstanceManager.getInstance().getPlayerInstance(player, false) != null)
			{
				party.broadcastPacket(new SystemMessage(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON).addPcName(partyMember));
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Handles a player entering the instance.<br>
	 * Teleports the player or their party to the entry point.<br>
	 * Amaskari is spawned once, when the instance is created.
	 * @param player The entering {@code Player}.
	 * @param instance The entered {@code Instance}.
	 * @param isFirstEntry {@code true} on first entry.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean isFirstEntry)
	{
		if (isFirstEntry)
		{
			final Party party = player.getParty();
			if (party == null)
			{
				player.teleToLocation(ENTRY_POINT, instance);
				instance.addAllowed(player);
			}
			else
			{
				for (Player partyMember : party.getMembers())
				{
					partyMember.teleToLocation(ENTRY_POINT, instance);
					instance.addAllowed(partyMember);
				}
			}
			
			if (instance.getParameters().getObject("spawnedAmaskari", Npc.class) == null)
			{
				instance.setParameter("spawnedAmaskari", addSpawn(AMASKARI, AMASKARI_SPAWN_POINT, false, 0, false, instance.getId()));
			}
		}
		else
		{
			player.teleToLocation(ENTRY_POINT, instance);
		}
	}
	
	/**
	 * Schedules a call for Amaskari when he is alive and close enough to the caller.
	 * @param caller The {@code Npc} calling for help.
	 * @param instance The {@code Instance} both NPCs belong to.
	 * @param range The maximum distance at which the call is heard.
	 */
	private void callAmaskari(Npc caller, Instance instance, int range)
	{
		final Npc spawnedAmaskari = instance.getParameters().getObject("spawnedAmaskari", Npc.class);
		if ((spawnedAmaskari == null) || spawnedAmaskari.isDead() || (getRandom(1000) >= 25) || !LocationUtil.checkIfInRange(range, caller, spawnedAmaskari, false))
		{
			return;
		}
		
		cancelScriptTimer("CALL_AMASKARI", spawnedAmaskari);
		final StatSet params = new StatSet();
		params.set("caller", caller);
		startScriptTimer("CALL_AMASKARI", params, 25000, spawnedAmaskari);
	}
}
