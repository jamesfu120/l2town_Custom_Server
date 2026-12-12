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
package ai.areas.PaganTemple;

import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.NpcSpawnTemplate;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.spawns.SpawnGroup;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Pagan Temple chapel makers.<br>
 * Each chapel of the temple has a second maker that retail drives from the first one: when a chapel boss dies the second maker fills up its missing npcs, and in the four chapels of the high priest the alternative maker and the ritual victim only live while the priest is dead.
 * @author Altur
 */
public class PaganChapels extends Script
{
	// NPCs
	private static final int CHAPEL_1ST_BOSS = 22146; // Triol's Priest, chapels 17 to 28
	private static final int CHAPEL_2ND_BOSS = 22151; // Triol's Priest, chapels 29 to 38
	private static final int HIGH_PRIEST = 22155; // Triol's High Priest, chapels 39 to 42
	
	// Spawn templates of the chapels where the high priest excludes the alternative maker
	private static final String[] EXCLUSIVE_CHAPELS =
	{
		"rune14_1916_39",
		"rune14_1916_40",
		"rune14_1916_41",
		"rune14_1916_42"
	};
	
	// Group name suffixes, the retail maker names
	private static final String FIRST_MAKER = "m1";
	private static final String SECOND_MAKER = "m2";
	private static final String VICTIM_GROUP = "m1_victim";
	
	private PaganChapels()
	{
		addKillId(CHAPEL_1ST_BOSS, CHAPEL_2ND_BOSS, HIGH_PRIEST);
		addSpawnId(HIGH_PRIEST);
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		final String chapel = exclusiveChapel(npc);
		if (chapel != null)
		{
			// While the high priest lives his maker keeps the alternative maker and the victim despawned.
			despawnGroup(chapel + SECOND_MAKER);
			despawnGroup(chapel + VICTIM_GROUP);
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getId() == HIGH_PRIEST)
		{
			final String chapel = exclusiveChapel(npc);
			if (chapel != null)
			{
				fillGroup(chapel + SECOND_MAKER);
				fillGroup(chapel + VICTIM_GROUP);
			}
			return;
		}
		
		// A chapel boss dies and its first maker asks the second maker of the same chapel to fill up.
		final String maker = groupName(npc);
		if ((maker != null) && maker.endsWith(FIRST_MAKER))
		{
			fillGroup(maker.substring(0, maker.length() - FIRST_MAKER.length()) + SECOND_MAKER);
		}
	}
	
	private static NpcSpawnTemplate spawnEntry(Npc npc)
	{
		final Spawn spawn = npc.getSpawn();
		if (spawn == null)
		{
			return null;
		}
		
		return spawn.getNpcSpawnTemplate();
	}
	
	private static String groupName(Npc npc)
	{
		final NpcSpawnTemplate entry = spawnEntry(npc);
		if (entry == null)
		{
			return null;
		}
		
		final SpawnGroup group = entry.getGroup();
		if (group == null)
		{
			return null;
		}
		
		return group.getName();
	}
	
	private static String exclusiveChapel(Npc npc)
	{
		final NpcSpawnTemplate entry = spawnEntry(npc);
		if (entry == null)
		{
			return null;
		}
		
		final String name = entry.getSpawnTemplate().getName();
		for (String chapel : EXCLUSIVE_CHAPELS)
		{
			if (chapel.equals(name))
			{
				return chapel;
			}
		}
		
		return null;
	}
	
	private static void despawnGroup(String name)
	{
		final SpawnGroup group = SpawnData.getInstance().getSpawnGroupByName(name);
		if (group != null)
		{
			group.despawnAll();
		}
	}
	
	/**
	 * Spawns what every entry of the group is missing, the way the retail maker answers the 1001 event.
	 * @param name The group name.
	 */
	private static void fillGroup(String name)
	{
		final SpawnGroup group = SpawnData.getInstance().getSpawnGroupByName(name);
		if (group == null)
		{
			return;
		}
		
		for (NpcSpawnTemplate entry : group.getSpawns())
		{
			int alive = 0;
			for (Npc spawned : entry.getSpawnedNpcs())
			{
				if (!spawned.isDead())
				{
					alive++;
				}
			}
			
			for (int i = alive; i < entry.getCount(); i++)
			{
				entry.spawnOne(null);
			}
		}
	}
	
	public static void main(String[] args)
	{
		new PaganChapels();
	}
}
