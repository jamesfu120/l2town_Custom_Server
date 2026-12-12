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
package instances.ThroneOfHeroes;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * This class handles the script logic for the {@code ThroneOfHeroesGoldberg} instance.<br>
 * It manages specific events and interactions within this unique game zone.
 * @author CostyKiller
 * @URL: https://www.youtube.com/watch?v=fJWAWU5XpZk
 */
public class ThroneOfHeroesGoldberg extends InstanceScript
{
	// NPCs
	private static final int ROIENTAL = 34571;
	
	// Monsters
	private static final int GOLDBERG = 26250;
	private static final int[] GOLDBERG_MINIONS =
	{
		26251, // Handy Cannon Gunner
		26252, // Anchor Warrior
		26253, // Operator
		26254 // Axe Warrior
	};
	
	// Throne's Treasure Chest Goldberg
	private static final int TREASURE_CHEST = 26455;
	
	// Misc
	private static final int TEMPLATE_ID = 307;
	
	/**
	 * Initializes the {@code ThroneOfHeroesGoldberg} instance script.<br>
	 * This constructor sets up the required NPCs and IDs for the instance.<br>
	 * It registers the starting NPC and various interaction triggers.
	 */
	public ThroneOfHeroesGoldberg()
	{
		super(TEMPLATE_ID);
		addInstanceCreatedId(TEMPLATE_ID);
		addStartNpc(ROIENTAL);
		addTalkId(ROIENTAL);
		addAttackId(GOLDBERG);
		addKillId(GOLDBERG);
	}
	
	/**
	 * Handles specific script events for the Throne of Heroes instance.<br>
	 * It manages instance entry, raid announcements, and monster spawning.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 * @return The result of the superclass {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "enterInstance":
			{
				enterInstance(player, npc, TEMPLATE_ID);
				startScriptTimer("ANNOUNCE_RAID_START", 10000, player);
				break;
			}
			case "reenterInstance":
			{
				final Instance activeInstance = getPlayerInstance(player);
				if (isInInstance(activeInstance))
				{
					enterInstance(player, npc, activeInstance.getTemplateId());
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific timer events for the Throne of Heroes instance.<br>
	 * It manages raid announcements and monster spawning.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ANNOUNCE_RAID_START":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.THE_CHALLENGE_FOR_THE_THRONE_OF_HEROES_GOLDBERG_WILL_BEGIN_SHORTLY_PLEASE_GET_READY_HEROES, ExShowScreenMessage.TOP_CENTER, 5000, true);
					startScriptTimer("ANNOUNCE_RAID_PREP", 15000, player);
				}
				break;
			}
			case "ANNOUNCE_RAID_PREP":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.THE_BATTLE_WITH_GOLDBERG_STARTS_IN_10_SEC, ExShowScreenMessage.TOP_CENTER, 5000, true);
					startScriptTimer("ANNOUNCE_5", 5000, player);
				}
				break;
			}
			case "ANNOUNCE_5":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.FIVE_SECONDS, ExShowScreenMessage.TOP_CENTER, 1000, true);
					startScriptTimer("ANNOUNCE_4", 1000, player);
				}
				break;
			}
			case "ANNOUNCE_4":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.FOUR_SECONDS, ExShowScreenMessage.TOP_CENTER, 1000, true);
					startScriptTimer("ANNOUNCE_3", 1000, player);
				}
				break;
			}
			case "ANNOUNCE_3":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.THREE_SECONDS_2, ExShowScreenMessage.TOP_CENTER, 1000, true);
					startScriptTimer("ANNOUNCE_2", 1000, player);
				}
				break;
			}
			case "ANNOUNCE_2":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.TWO_SECONDS_2, ExShowScreenMessage.TOP_CENTER, 1000, true);
					startScriptTimer("ANNOUNCE_1", 1000, player);
				}
				break;
			}
			case "ANNOUNCE_1":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.ONE_SECOND_2, ExShowScreenMessage.TOP_CENTER, 1000, true);
					startScriptTimer("SPAWN_GOLDBERG", 1000, player);
				}
				break;
			}
			case "SPAWN_GOLDBERG":
			{
				final Instance world = player.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.GOLDBERG_APPEARS, ExShowScreenMessage.TOP_CENTER, 5000, true);
					world.spawnGroup("GOLDBERG");
				}
				break;
			}
			case "SPAWN_GOLDBERG_MINIONS":
			{
				final Instance world = npc.getInstanceWorld();
				if (isInInstance(world))
				{
					showOnScreenMsg(world, NpcStringId.GOLDBERG_SUMMONS_HIS_MINIONS, ExShowScreenMessage.TOP_CENTER, 5000, true);
					world.spawnGroup("GOLDBERG_MINIONS");
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when a new instance is created.<br>
	 * It initializes the status of the {@code activeInstance}.
	 * @param activeInstance The {@code Instance} that was just created.
	 * @param player The {@code Player} who entered the instance.
	 */
	@Override
	public void onInstanceCreated(Instance activeInstance, Player player)
	{
		activeInstance.setStatus(0);
	}
	
	/**
	 * Handles logic when a player attacks an {@code Npc}.<br>
	 * This method checks the health of specific bosses to trigger events.<br>
	 * It manages quest timers and screen messages based on damage received.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt in this hit.
	 * @param isSummon Indicates if the attack comes from a summoned entity.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			final int hpPer = npc.getCurrentHpPercent();
			if (npc.getId() == GOLDBERG)
			{
				if ((hpPer <= 50) && world.isStatus(0))
				{
					startScriptTimer("SPAWN_GOLDBERG_MINIONS", 10000, npc);
					world.setStatus(1);
				}
				else if ((hpPer <= 30) && world.isStatus(1))
				{
					showOnScreenMsg(world, NpcStringId.GOLDBERG_BRINGS_OUT_ALL_OF_THE_POWER_WITHIN_HIM, ExShowScreenMessage.TOP_CENTER, 5000, true);
					world.setStatus(2);
				}
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is killed.<br>
	 * This method checks if the killed entity is {@code GOLDBERG}.<br>
	 * It manages minion despawning and treasure chest spawning.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			if (npc.getId() == GOLDBERG)
			{
				// Despawn minions and stop timer
				cancelScriptTimer("SPAWN_GOLDBERG_MINIONS", npc, killer);
				world.getAliveNpcs(GOLDBERG_MINIONS).forEach(beast -> beast.doDie(null));
				
				// Spawn treasure chests
				boolean eightCCMembersOrMore = ((killer.getCommandChannel() != null) && (killer.getCommandChannel().getMemberCount() >= 8));
				if (killer.isGM() || eightCCMembersOrMore)
				{
					final int killerX = killer.getX();
					final int killerY = killer.getY();
					final int killerZ = killer.getZ();
					final int worldId = world.getId();
					addSpawn(TREASURE_CHEST, killerX + getRandom(-150, 150), killerY + getRandom(-150, 150), killerZ + 20, 0, false, 0, true, worldId);
					addSpawn(TREASURE_CHEST, killerX + getRandom(-150, 150), killerY + getRandom(-150, 150), killerZ + 20, 0, false, 0, true, worldId);
				}
				else
				{
					addSpawn(TREASURE_CHEST, killer.getX() + getRandom(-150, 150), killer.getY() + getRandom(-150, 150), killer.getZ() + 20, 0, false, 0, true, world.getId());
				}
				
				// Finish instance
				world.finishInstance(2);
				if (!killer.isGM())
				{
					// Set clan variable
					killer.getClan().getVariables().set("TOH_GOLDBERG_DONE", System.currentTimeMillis());
					killer.getClan().getVariables().storeMe();
				}
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code ThroneOfHeroesGoldberg} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ThroneOfHeroesGoldberg();
	}
}
