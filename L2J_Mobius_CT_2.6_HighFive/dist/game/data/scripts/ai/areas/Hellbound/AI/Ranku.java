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
package ai.areas.Hellbound.AI;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.npc.MinionList;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * This class defines the artificial intelligence behavior for the {@code Ranku} NPC.<br>
 * It handles the logic for how this entity interacts with players and other entities in the game world.
 * @author GKR
 */
public class Ranku extends Script
{
	// NPCs
	private static final int RANKU = 25542;
	private static final int MINION = 32305;
	private static final int MINION_2 = 25543;
	
	// Misc
	private static final Set<Integer> MY_TRACKING_SET = ConcurrentHashMap.newKeySet();
	
	/**
	 * Initializes the {@code Ranku} script.<br>
	 * Registers the required attack and kill IDs for this NPC.
	 */
	public Ranku()
	{
		addAttackId(RANKU);
		addKillId(RANKU, MINION);
	}
	
	/**
	 * Handles specific events for the {@code Ranku} NPC.<br>
	 * This method checks for a "checkup" event to manage minion health.<br>
	 * It reduces the HP of tracked minions if they are alive.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance where the event occurred.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("checkup") && (npc.getId() == RANKU) && !npc.isDead())
		{
			for (Monster minion : npc.asMonster().getMinionList().getSpawnedMinions())
			{
				if ((minion != null) && !minion.isDead() && MY_TRACKING_SET.contains(minion.getObjectId()))
				{
					final Player killer = getRandomEntry(World.getVisibleObjects(minion, Player.class));
					minion.reduceCurrentHp(minion.getMaxHp() / 100, killer, null);
				}
			}
			
			startScriptTimer("checkup", 1000, npc);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the target is a specific boss and triggers unique dialogue for its minions.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (npc.getId() == RANKU)
		{
			for (Monster minion : npc.asMonster().getMinionList().getSpawnedMinions())
			{
				if ((minion != null) && !minion.isDead() && !MY_TRACKING_SET.contains(minion.getObjectId()))
				{
					minion.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DON_T_KILL_ME_PLEASE_SOMETHING_S_STRANGLING_ME);
					startScriptTimer("checkup", 1000, npc);
					MY_TRACKING_SET.add(minion.getObjectId());
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles specific logic for minions and the main boss.<br>
	 * It updates tracking sets and can spawn new entities.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		if (npcId == MINION)
		{
			MY_TRACKING_SET.remove(npc.getObjectId());
			
			final Monster master = npc.asMonster().getLeader();
			if ((master != null) && !master.isDead())
			{
				final Monster minion2 = MinionList.spawnMinion(master, MINION_2);
				minion2.teleToLocation(npc.getLocation());
			}
		}
		else if (npcId == RANKU)
		{
			for (Monster minion : npc.asMonster().getMinionList().getSpawnedMinions())
			{
				MY_TRACKING_SET.remove(minion.getObjectId());
			}
		}
	}
}
