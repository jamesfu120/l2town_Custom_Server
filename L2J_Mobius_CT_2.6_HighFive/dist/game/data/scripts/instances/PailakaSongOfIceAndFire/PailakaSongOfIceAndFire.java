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
package instances.PailakaSongOfIceAndFire;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This class defines the instance zone for the Pailaka Song of Ice and Fire content.<br>
 * It handles the specific logic and scripts required for this instance.
 * @author Gnacik, St3eT
 */
public class PailakaSongOfIceAndFire extends InstanceScript
{
	// NPCs
	private static final int ADLER1 = 32497;
	private static final int GARGOS = 18607;
	private static final int BLOOM = 18616;
	private static final int BOTTLE = 32492;
	private static final int BRAZIER = 32493;
	
	// Items
	private static final int FIRE_ENHANCER = 13040;
	private static final int WATER_ENHANCER = 13041;
	private static final int SHIELD_POTION = 13032;
	private static final int HEAL_POTION = 13033;
	
	// Location
	private static final Location TELEPORT = new Location(-52875, 188232, -4696);
	
	// Misc
	private static final int TEMPLATE_ID = 43;
	private static final int ZONE = 20108;
	
	/**
	 * Initializes the {@code PailakaSongOfIceAndFire} instance script.<br>
	 * This constructor sets up all required NPCs and IDs for the zone.
	 */
	public PailakaSongOfIceAndFire()
	{
		super(TEMPLATE_ID);
		addStartNpc(ADLER1);
		addTalkId(ADLER1);
		addAttackId(BOTTLE, BRAZIER);
		addExitZoneId(ZONE);
		addSpawnId(BLOOM);
		addKillId(BLOOM);
		addCreatureSeeId(GARGOS);
	}
	
	/**
	 * Handles the entry of players to the instance.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 * @return A string representing the HTML file to display or the result from the super class.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("enter"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
			return "32497-01.html";
		}
		
		return null;
	}
	
	/**
	 * Handles the timers of the instance.<br>
	 * This method processes the laugh of Gargos, the teleport of players, the despawn of the bloom and the bloom timers.
	 * @param event The name of the timer event being triggered.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "GARGOS_LAUGH":
			{
				npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.OHH_OH_OH);
				break;
			}
			case "TELEPORT":
			{
				player.teleToLocation(TELEPORT);
				break;
			}
			case "DELETE":
			{
				if (npc != null)
				{
					npc.deleteMe();
				}
				break;
			}
			case "BLOOM_TIMER":
			{
				startScriptTimer("BLOOM_TIMER2", getRandom(2, 4) * 60 * 1000, npc);
				break;
			}
			case "BLOOM_TIMER2":
			{
				npc.setInvisible(!npc.isInvisible());
				startScriptTimer("BLOOM_TIMER", 5000, npc);
				break;
			}
		}
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It teleports the player to the starting location.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(TELEPORT, instance);
	}
	
	/**
	 * Handles logic when a {@code Player} attacks an {@code Npc}.<br>
	 * This method triggers item drops based on specific conditions.<br>
	 * It also manages script values and quest timers for the target.
	 * @param npc The {@code Npc} being attacked.
	 * @param player The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isSummon)
	{
		if ((damage > 0) && npc.isScriptValue(0))
		{
			switch (getRandom(6))
			{
				case 0:
				{
					if (npc.getId() == BOTTLE)
					{
						npc.dropItem(player, WATER_ENHANCER, getRandom(1, 6));
					}
					break;
				}
				case 1:
				{
					if (npc.getId() == BRAZIER)
					{
						npc.dropItem(player, FIRE_ENHANCER, getRandom(1, 6));
					}
					break;
				}
				case 2:
				case 3:
				{
					npc.dropItem(player, SHIELD_POTION, getRandom(1, 10));
					break;
				}
				case 4:
				case 5:
				{
					npc.dropItem(player, HEAL_POTION, getRandom(1, 10));
					break;
				}
			}
			
			npc.setScriptValue(1);
			startScriptTimer("DELETE", 3000, npc);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles the logic for dropping items after the kill.<br>
	 * The loot depends on whether the kill was from a summon.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon A boolean indicating if the kill was made by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		npc.dropItem(player, getRandomBoolean() ? SHIELD_POTION : HEAL_POTION, getRandom(1, 7));
	}
	
	/**
	 * This method is called when a {@code Creature} leaves a specific zone.<br>
	 * It checks if the creature is an online player in the correct instance world.<br>
	 * If conditions are met, it starts a quest timer for teleportation.
	 * @param creature The {@code Creature} that exited the zone.
	 * @param zone The type of {@code ZoneType} being exited.
	 */
	@Override
	public void onExitZone(Creature creature, ZoneType zone)
	{
		if ((creature.isPlayer()) && !creature.isDead() && !creature.isTeleporting() && creature.asPlayer().isOnline())
		{
			final Instance world = creature.getInstanceWorld();
			if ((world != null) && (world.getTemplateId() == TEMPLATE_ID))
			{
				startScriptTimer("TELEPORT", 1000, creature.asPlayer());
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method checks if the {@code Creature} is a {@code Player}.<br>
	 * It updates the {@code Npc} script value and starts a quest timer.
	 * @param npc The {@code Npc} that performs the action.
	 * @param creature The {@code Creature} being seen by the {@code Npc}.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer() && npc.isScriptValue(0))
		{
			npc.setScriptValue(1);
			startScriptTimer("GARGOS_LAUGH", 1000, npc, creature.asPlayer());
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It makes the {@code Npc} invisible to other players.<br>
	 * It also starts a quest timer for the {@code BLOOM_TIMER} event.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setInvisible(true);
		startScriptTimer("BLOOM_TIMER", 1000, npc);
	}
	
	/**
	 * This is the entry point for the {@code PailakaSongOfIceAndFire} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new PailakaSongOfIceAndFire();
	}
}
