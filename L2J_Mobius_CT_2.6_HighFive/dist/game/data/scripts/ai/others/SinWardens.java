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
package ai.others;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

/**
 * This class manages the behavior of {@code SinWarden} entities.<br>
 * It handles their disappearance logic and specific chat messages.
 * @author GKR
 */
public class SinWardens extends Script
{
	private static final int[] SIN_WARDEN_MINIONS =
	{
		22424,
		22425,
		22426,
		22427,
		22428,
		22429,
		22430,
		22432,
		22433,
		22434,
		22435,
		22436,
		22437,
		22438
	};
	
	private final Map<Integer, Integer> killedMinionsCount = new ConcurrentHashMap<>();
	
	/**
	 * Private constructor for the {@code SinWardens} class.<br>
	 * It initializes the script by registering minion IDs.<br>
	 * This prevents other classes from creating new instances.
	 */
	private SinWardens()
	{
		addKillId(SIN_WARDEN_MINIONS);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles special logic for minions and their masters.<br>
	 * If a master reaches 5 kills, it will speak and die.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Whether the entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.isMinion())
		{
			final Monster master = npc.asMonster().getLeader();
			if ((master != null) && !master.isDead())
			{
				final int objectId = master.getObjectId();
				int killedCount = killedMinionsCount.containsKey(objectId) ? killedMinionsCount.get(objectId) : 0;
				killedCount++;
				
				if (killedCount == 5)
				{
					master.broadcastPacket(new NpcSay(objectId, ChatType.NPC_GENERAL, master.getId(), NpcStringId.WE_MIGHT_NEED_NEW_SLAVES_I_LL_BE_BACK_SOON_SO_WAIT));
					master.doDie(killer);
					killedMinionsCount.remove(objectId);
				}
				else
				{
					killedMinionsCount.put(objectId, killedCount);
				}
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code SinWardens} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SinWardens();
	}
}
