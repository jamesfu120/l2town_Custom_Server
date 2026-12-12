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
package ai.areas.AntharasLair;

import java.util.ArrayList;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.npc.MinionList;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * Handles the artificial intelligence for the {@code Dragon Knight}s within the {@code Lair Of Antharas} area.<br>
 * Every knight is born with its escort of {@code Dragon Warrior} minions, two for the first knight, four for the second and eight for the elite.<br>
 * A dead knight has a chance to leave a stronger one behind, the second knight from the first and the elite from the second.
 * @author Trevor The Third, Altur
 */
public class DragonKnight extends Script
{
	// NPC
	private static final int DRAGON_KNIGHT = 22844;
	private static final int DRAGON_KNIGHT2 = 22845;
	private static final int ELITE_DRAGON_KNIGHT = 22846;
	private static final int DRAGON_WARRIOR = 22847;
	
	// Misc
	private static final int KNIGHT_SPAWN_CHANCE_PERCENT = 50;
	private static final int ELITE_KNIGHT_SPAWN_CHANCE_PERCENT = 20;
	private static final int WARRIORS_SPAWN_COUNT_SMALL = 2;
	private static final int WARRIORS_SPAWN_COUNT_MEDIUM = 4;
	private static final int WARRIORS_SPAWN_COUNT_LARGE = 8;
	
	/**
	 * Constructs the DragonKnight script and registers kill and spawn event listeners for the relevant NPC IDs.
	 */
	private DragonKnight()
	{
		addKillId(DRAGON_KNIGHT, DRAGON_KNIGHT2, ELITE_DRAGON_KNIGHT);
		addSpawnId(DRAGON_KNIGHT, DRAGON_KNIGHT2, ELITE_DRAGON_KNIGHT);
	}
	
	/**
	 * Frees the warriors of a dead knight so that its decay does not remove them, then rolls the stronger knight that may take its place.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who killed the NPC.
	 * @param isSummon A boolean indicating if the action was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Monster knight = npc.asMonster();
		if (knight.hasMinions())
		{
			final MinionList warriors = knight.getMinionList();
			// A copy, dropping a minion changes the list.
			for (Monster warrior : new ArrayList<>(warriors.getSpawnedMinions()))
			{
				warriors.onMinionDie(warrior, 0);
			}
		}
		
		if (npc.getId() == DRAGON_KNIGHT)
		{
			spawnKnight(npc, killer, KNIGHT_SPAWN_CHANCE_PERCENT, DRAGON_KNIGHT2);
		}
		else if (npc.getId() == DRAGON_KNIGHT2)
		{
			spawnKnight(npc, killer, ELITE_KNIGHT_SPAWN_CHANCE_PERCENT, ELITE_DRAGON_KNIGHT);
		}
	}
	
	/**
	 * Gives the newly spawned knight its warriors and, for the second and elite knights, their war cry.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		switch (npc.getId())
		{
			case DRAGON_KNIGHT:
			{
				spawnWarriors(npc, WARRIORS_SPAWN_COUNT_SMALL);
				break;
			}
			case DRAGON_KNIGHT2:
			{
				npc.broadcastSay(ChatType.NPC_SHOUT, getRandomBoolean() ? NpcStringId.THOSE_WHO_SET_FOOT_IN_THIS_PLACE_SHALL_NOT_LEAVE_ALIVE : NpcStringId.WORTHLESS_CREATURES_I_WILL_GRANT_YOU_ETERNAL_SLEEP_IN_FIRE_AND_BRIMSTONE);
				spawnWarriors(npc, WARRIORS_SPAWN_COUNT_MEDIUM);
				break;
			}
			case ELITE_DRAGON_KNIGHT:
			{
				npc.broadcastSay(ChatType.NPC_SHOUT, NpcStringId.IF_YOU_WISH_TO_SEE_HELL_I_WILL_GRANT_YOU_YOUR_WISH);
				spawnWarriors(npc, WARRIORS_SPAWN_COUNT_LARGE);
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * Spawns the {@code Dragon Warrior} escort of a knight as its minions, so they follow it and share its fights.
	 * @param npc The knight {@code Npc}.
	 * @param warriorSpawnCount The number of warriors to spawn.
	 */
	private void spawnWarriors(Npc npc, int warriorSpawnCount)
	{
		final Monster knight = npc.asMonster();
		for (int i = 0; i < warriorSpawnCount; i++)
		{
			MinionList.spawnMinion(knight, DRAGON_WARRIOR);
		}
	}
	
	/**
	 * Rolls the chance for a stronger knight to appear on the corpse of a dead one and sends it after the killer.
	 * @param npc The dead knight {@code Npc}.
	 * @param player The {@code Player} who killed it.
	 * @param chance The chance percentage.
	 * @param npcId The NPC ID of the knight to spawn.
	 */
	private void spawnKnight(Npc npc, Player player, int chance, int npcId)
	{
		if (getRandom(100) >= chance)
		{
			return;
		}
		
		addAttackDesire(addSpawn(npcId, npc.getX(), npc.getY(), npc.getZ() + 20, npc.getHeading(), true, 0, true), player);
	}
	
	/**
	 * Main entry point for the DragonKnight script.
	 * @param args Command line arguments (unused).
	 */
	public static void main(String[] args)
	{
		new DragonKnight();
	}
}
