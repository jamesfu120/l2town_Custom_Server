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
package instances.CastleDungeon;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class defines the {@code CastleDungeon} instance.<br>
 * It is used for the quest {@code BladeUnderFoot (512)}.<br>
 * It handles the logic and scripts specific to this dungeon area.
 * @author Mobius
 */
public class CastleDungeon extends InstanceScript
{
	// NPCs
	private static final Map<Integer, Integer> NPCS = new HashMap<>();
	static
	{
		NPCS.put(36403, 13); // Gludio
		NPCS.put(36404, 14); // Dion
		NPCS.put(36405, 15); // Giran
		NPCS.put(36406, 16); // Oren
		NPCS.put(36407, 17); // Aden
		NPCS.put(36408, 18); // Innadril
		NPCS.put(36409, 19); // Goddard
		NPCS.put(36410, 20); // Rune
		NPCS.put(36411, 21); // Schuttgart
	}
	
	// Fortresses
	private static final Map<Integer, List<Integer>> FORTRESS = new HashMap<>();
	static
	{
		FORTRESS.put(1, Arrays.asList(101, 102, 112, 113)); // Gludio Castle
		FORTRESS.put(2, Arrays.asList(103, 112, 114, 115)); // Dion Castle
		FORTRESS.put(3, Arrays.asList(104, 114, 116, 118, 119)); // Giran Castle
		FORTRESS.put(4, Arrays.asList(105, 113, 115, 116, 117)); // Oren Castle
		FORTRESS.put(5, Arrays.asList(106, 107, 117, 118)); // Aden Castle
		FORTRESS.put(6, Arrays.asList(108, 119)); // Innadril Castle
		FORTRESS.put(7, Arrays.asList(109, 117, 120)); // Goddard Castle
		FORTRESS.put(8, Arrays.asList(110, 120, 121)); // Rune Castle
		FORTRESS.put(9, Arrays.asList(111, 121)); // Schuttgart Castle
	}
	
	// Monsters
	private static final int[] RAIDS1 =
	{
		25546,
		25549,
		25552
	};
	private static final int[] RAIDS2 =
	{
		25553,
		25554,
		25557,
		25560
	};
	private static final int[] RAIDS3 =
	{
		25563,
		25566,
		25569
	};
	
	// Locations
	private static final Location SPAWN_LOC = new Location(12230, -49139, -3013);
	private static final Location[] ENTER_LOC =
	{
		new Location(12188, -48770, -3008),
		new Location(12218, -48770, -3008),
		new Location(12248, -48770, -3008),
	};
	
	/**
	 * Initializes the {@code CastleDungeon} instance script.<br>
	 * This constructor registers all required NPCs and monster IDs.
	 */
	public CastleDungeon()
	{
		super(NPCS.values().stream().mapToInt(Integer::valueOf).toArray());
		
		// NPCs
		final Set<Integer> npcKeys = NPCS.keySet();
		addStartNpc(npcKeys);
		addTalkId(npcKeys);
		
		// Monsters
		addKillId(RAIDS1);
		addKillId(RAIDS2);
		addKillId(RAIDS3);
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.startsWith("SPAWN_RAID_"))
		{
			final Instance instance = params.getObject("instance", Instance.class);
			
			// Skip when the instance was destroyed while the spawn was pending.
			if (InstanceManager.getInstance().getInstance(instance.getId()) != instance)
			{
				return;
			}
			
			// Get template id of raid.
			final int npcId;
			switch (instance.getStatus())
			{
				case 0:
				{
					npcId = getRandomEntry(RAIDS1);
					break;
				}
				case 1:
				{
					npcId = getRandomEntry(RAIDS2);
					break;
				}
				default:
				{
					npcId = getRandomEntry(RAIDS3);
					break;
				}
			}
			
			// Spawn raid.
			addSpawn(npcId, SPAWN_LOC, false, 0, false, instance.getId());
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to an {@code Npc}.<br>
	 * It validates the party, castle ownership, fortress state and re-enter restrictions.<br>
	 * If every requirement is met, it triggers the entry into the specific instance.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return The name of the HTML file to show when a requirement fails, otherwise {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final Party party = player.getParty();
		if (party == null)
		{
			return "36403-01.html";
		}
		
		final Castle castle = npc.getCastle();
		if (castle.getSiege().isInProgress())
		{
			return "36403-04.html";
		}
		
		final int residenceId = castle.getResidenceId();
		if (npc.isMyLord(player) || ((player.getClan() != null) && (residenceId == player.getClan().getCastleId()) && (player.getClan().getCastleId() > 0)))
		{
			final int numFort = ((residenceId == 1) || (residenceId == 5)) ? 2 : 1;
			final List<Integer> fort = FORTRESS.get(residenceId);
			for (int i = 0; i < numFort; i++)
			{
				final Fort fortress = FortManager.getInstance().getFortById(fort.get(i));
				if (fortress.getFortState() == 0)
				{
					return "36403-05.html";
				}
			}
		}
		
		final Integer template = NPCS.get(npc.getId());
		if (template != null)
		{
			for (Player partyMember : party.getMembers())
			{
				if ((partyMember.getClan() == null) || (partyMember.getClan().getCastleId() != residenceId))
				{
					return "36403-02.html";
				}
				
				if (System.currentTimeMillis() < InstanceManager.getInstance().getInstanceTime(partyMember, template))
				{
					return "36403-03.html";
				}
			}
			
			enterInstance(player, npc, template);
		}
		
		return null;
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} is killed.<br>
	 * This method checks if the defeated monster belongs to a specific raid group.<br>
	 * If it does, it finishes the instance, otherwise it increments the status and spawns a new raid.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the monster was a summoned entity.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			if (ArrayUtil.contains(RAIDS3, npc.getId()))
			{
				world.finishInstance();
			}
			else
			{
				world.incStatus();
				spawnRaid(world);
			}
		}
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It teleports the player to a random starting location.<br>
	 * On instance creation it also schedules the spawning of the first raid.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(getRandomEntry(ENTER_LOC), instance);
		
		// Schedule spawn of first raid once per created instance.
		if (firstEnter && !instance.getParameters().getBoolean("firstRaidScheduled", false))
		{
			instance.setParameter("firstRaidScheduled", true);
			spawnRaid(instance);
		}
	}
	
	/**
	 * Schedules the spawning of a raid boss.<br>
	 * The task runs after a delay of 120000 milliseconds.<br>
	 * It selects an NPC ID based on the current status of the {@code Instance}.
	 * @param instance The {@code Instance} where the raid will be spawned.
	 */
	private void spawnRaid(Instance instance)
	{
		// Two minutes until the raid appears.
		final StatSet params = new StatSet();
		params.set("instance", instance);
		startScriptTimer("SPAWN_RAID_" + instance.getId(), params, 2 * 60 * 1000, null, instance.getFirstPlayer());
	}
	
	/**
	 * This is the entry point for the {@code CastleDungeon} class.<br>
	 * It initializes a new instance of the dungeon script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new CastleDungeon();
	}
}
