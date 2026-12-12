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
package ai.areas.DragonValley;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.npc.MinionList;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.taskmanagers.WalkingTaskManager;

/**
 * The parades of {@code Dragon Valley}.<br>
 * Fourteen unseen watchers roll every 60 to 74 minutes and, one time in fourteen, the ground shakes and a parade is born at their site: three {@code Magma Drake Mother} with twenty seven {@code Magma Drake Hatchling}, or thirty {@code Gem Dragon Hatchling}, each shown after its own delay, running its lane once and leaving at the end of it.<br>
 * A mother brings two hatchlings of her own that follow her. The sites, lanes and delays come from {@code DragonValleyParades.xml}.
 * @author Altur
 */
public class DragonValleyParades extends Script implements IXmlReader
{
	// NPCs
	private static final int WATCHER = 32723;
	private static final int MAGMA_DRAKE_MOTHER = 22835;
	private static final int MAGMA_DRAKE_HATCHLING = 22836;
	private static final int GEM_DRAGON_HATCHLING = 22837;
	
	// Misc
	private static final int ROLL_INTERVAL = 3600000; // 60 minutes.
	private static final int ROLL_RANDOM = 900000; // Up to 15 minutes more.
	private static final int ROLL_TO_EVENT = 5000;
	private static final int EVENT_CHANCE = 14; // One in.
	private static final int DELAY_UNIT = 100; // The delays of the file are tenths of a second.
	private static final int MOTHER_HATCHLINGS = 2;
	private static final int QUAKE_INTENSITY = 50;
	private static final int QUAKE_DURATION = 10;
	private static final Map<String, List<ParadeNpc>> PARADES = new HashMap<>();
	
	private static class ParadeNpc
	{
		private final int _npcId;
		private final int _x;
		private final int _y;
		private final int _z;
		private final int _heading;
		private final String _route;
		private final int _delay;
		
		protected ParadeNpc(int npcId, int x, int y, int z, int heading, String route, int delay)
		{
			_npcId = npcId;
			_x = x;
			_y = y;
			_z = z;
			_heading = heading;
			_route = route;
			_delay = delay;
		}
		
		public int getNpcId()
		{
			return _npcId;
		}
		
		public int getX()
		{
			return _x;
		}
		
		public int getY()
		{
			return _y;
		}
		
		public int getZ()
		{
			return _z;
		}
		
		public int getHeading()
		{
			return _heading;
		}
		
		public String getRoute()
		{
			return _route;
		}
		
		public int getDelay()
		{
			return _delay;
		}
	}
	
	/**
	 * Loads the parade sites and registers the watchers and the parade npcs.
	 */
	private DragonValleyParades()
	{
		load();
		addSpawnId(WATCHER);
		addRouteFinishedId(MAGMA_DRAKE_MOTHER, MAGMA_DRAKE_HATCHLING, GEM_DRAGON_HATCHLING);
	}
	
	/**
	 * Handles the roll of a watcher and the delayed appearance of a parade npc.
	 * @param event the timer name
	 * @param npc the NPC handling the event
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || npc.isDead())
		{
			return;
		}
		
		switch (event)
		{
			case "ROLL":
			{
				startScriptTimer("EVENT", ROLL_TO_EVENT, npc);
				startScriptTimer("ROLL", ROLL_INTERVAL + getRandom(ROLL_RANDOM), npc);
				break;
			}
			case "EVENT":
			{
				// The watcher and its maker roll apart in retail, the parade is born when both rolls match.
				if (getRandom(EVENT_CHANCE) != 0)
				{
					break;
				}
				
				final Spawn site = npc.getSpawn();
				final List<ParadeNpc> parade = PARADES.get(siteKey(site.getX(), site.getY()));
				if (parade == null)
				{
					break;
				}
				
				npc.broadcastPacket(new Earthquake(npc.getX(), npc.getY(), npc.getZ(), QUAKE_INTENSITY, QUAKE_DURATION));
				for (ParadeNpc member : parade)
				{
					final Npc born = addSpawn(member.getNpcId(), member.getX(), member.getY(), member.getZ(), member.getHeading(), false, 0);
					born.getVariables().set("ROUTE", member.getRoute());
					born.setRandomWalking(false);
					born.setInvisible(true);
					born.disableCoreAI(true);
					startScriptTimer("SHOW", member.getDelay() * DELAY_UNIT, born);
				}
				break;
			}
			case "SHOW":
			{
				npc.setInvisible(false);
				npc.disableCoreAI(false);
				npc.setRunning();
				WalkingTaskManager.getInstance().startMoving(npc, npc.getVariables().getString("ROUTE"));
				if (npc.getId() == MAGMA_DRAKE_MOTHER)
				{
					for (int i = 0; i < MOTHER_HATCHLINGS; i++)
					{
						MinionList.spawnMinion(npc.asMonster(), MAGMA_DRAKE_HATCHLING);
					}
				}
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	@Override
	public void load()
	{
		PARADES.clear();
		parseDatapackFile("data/scripts/ai/areas/DragonValley/DragonValleyParades.xml");
	}
	
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node list = document.getFirstChild(); list != null; list = list.getNextSibling())
		{
			if (!"list".equals(list.getNodeName()))
			{
				continue;
			}
			
			for (Node parade = list.getFirstChild(); parade != null; parade = parade.getNextSibling())
			{
				if (!"parade".equals(parade.getNodeName()))
				{
					continue;
				}
				
				final NamedNodeMap paradeAttrs = parade.getAttributes();
				final List<ParadeNpc> npcs = new ArrayList<>();
				for (Node npc = parade.getFirstChild(); npc != null; npc = npc.getNextSibling())
				{
					if (!"npc".equals(npc.getNodeName()))
					{
						continue;
					}
					
					final NamedNodeMap attrs = npc.getAttributes();
					npcs.add(new ParadeNpc(parseInteger(attrs, "id"), parseInteger(attrs, "x"), parseInteger(attrs, "y"), parseInteger(attrs, "z"), parseInteger(attrs, "heading"), parseString(attrs, "route"), parseInteger(attrs, "delay")));
				}
				
				PARADES.put(siteKey(parseInteger(paradeAttrs, "x"), parseInteger(paradeAttrs, "y")), npcs);
			}
		}
	}
	
	/**
	 * A parade npc that reached the end of its lane leaves, a mother takes her hatchlings along.
	 * @param npc the npc that finished its route
	 */
	@Override
	public void onRouteFinished(Npc npc)
	{
		npc.deleteMe();
	}
	
	/**
	 * Hides a newly spawned watcher and starts its roll.
	 * @param npc the watcher
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setInvisible(true);
		startScriptTimer("ROLL", ROLL_INTERVAL + getRandom(ROLL_RANDOM), npc);
	}
	
	private static String siteKey(int x, int y)
	{
		return x + "-" + y;
	}
	
	/**
	 * Main entry point for the DragonValleyParades script.
	 * @param args Command line arguments (unused).
	 */
	public static void main(String[] args)
	{
		new DragonValleyParades();
	}
}
