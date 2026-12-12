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
package ai.areas.HellboundIsland.BelethsMagicCircle;

import org.l2jmobius.gameserver.data.SpawnTable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.SpawnTemplate;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.entity.zone.type.ScriptZone;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.OnEventTrigger;

/**
 * Handles the logic for the {@code EnchantedMegaliths} area within Beleths Magic Circle.<br>
 * This class manages specific script behaviors and environmental interactions for this zone.
 * @URL https://l2wiki.com/Beleths_Magic_Circle
 * @author Screw, Gigi, Mobius
 * @date 2017-10-26 - [16:06:10]
 */
public class EnchantedMegaliths extends Script
{
	// NPCs
	private static final int[] MONSTERS =
	{
		19574,
		23402,
		23354,
		23355,
		23356,
		23357,
		23358,
		23359,
		23360,
		23361,
		23362,
		23363,
		23364,
		23365,
		23367,
		23368,
		23370,
		23371,
		23372,
		23373
	};
	
	// Others
	private static final ScriptZone HELLBOUND_ZONE = ZoneManager.getInstance().getZoneById(40101, ScriptZone.class);
	private static final String HB_MEGALITH_STAGE = "HB_MegalithStage";
	private static final int KILL_COUNT = 300;
	private static SpawnTemplate spawnTemplateNormal;
	private static SpawnTemplate spawnTemplateFinal;
	private static int stage = 1;
	private static int kills = 0;
	
	/**
	 * Private constructor for the {@code EnchantedMegaliths} class.<br>
	 * It initializes the required monster IDs and zone triggers.<br>
	 * It also starts the quest timer and sets the initial stage value.
	 */
	private EnchantedMegaliths()
	{
		addKillId(MONSTERS);
		addSpawnId(MONSTERS);
		addEnterZoneId(HELLBOUND_ZONE.getId());
		startScriptTimer("CHECK_STATUS", 60000, true);
		stage = GlobalVariablesManager.getInstance().getInt(HB_MEGALITH_STAGE, 1);
	}
	
	/**
	 * Handles specific events triggered by the script.<br>
	 * This method checks for the {@code CHECK_STATUS} event to update the current stage.<br>
	 * It increments or resets the stage based on the kill count.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "CHECK_STATUS":
			{
				if (kills > KILL_COUNT)
				{
					if (stage < 3)
					{
						stage++;
					}
					else
					{
						stage = 1;
					}
					
					updateMegalithStage();
					kills = 0;
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * It checks if the creature is a {@code Player} and updates visual effects based on the current stage.<br>
	 * If no spawn template exists, it triggers an update for the megalith stage.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The type of the zone entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			switch (stage)
			{
				case 1:
				{
					// Activate green glow
					player.sendPacket(new OnEventTrigger(19250032, true));
					player.sendPacket(new OnEventTrigger(19250014, true));
					player.sendPacket(new OnEventTrigger(19250020, true));
					player.sendPacket(new OnEventTrigger(19250026, true));
					player.sendPacket(new OnEventTrigger(19250002, true));
					player.sendPacket(new OnEventTrigger(19250008, true));
					
					// Deactivate red or yellow glow
					player.sendPacket(new OnEventTrigger(19250034, false));
					player.sendPacket(new OnEventTrigger(19250016, false));
					player.sendPacket(new OnEventTrigger(19250022, false));
					player.sendPacket(new OnEventTrigger(19250028, false));
					player.sendPacket(new OnEventTrigger(19250004, false));
					player.sendPacket(new OnEventTrigger(19250010, false));
					player.sendPacket(new OnEventTrigger(19250036, false));
					player.sendPacket(new OnEventTrigger(19250018, false));
					player.sendPacket(new OnEventTrigger(19250024, false));
					player.sendPacket(new OnEventTrigger(19250030, false));
					player.sendPacket(new OnEventTrigger(19250006, false));
					player.sendPacket(new OnEventTrigger(19250012, false));
					break;
				}
				case 2:
				{
					// Activate yellow glow
					player.sendPacket(new OnEventTrigger(19250034, true));
					player.sendPacket(new OnEventTrigger(19250016, true));
					player.sendPacket(new OnEventTrigger(19250022, true));
					player.sendPacket(new OnEventTrigger(19250028, true));
					player.sendPacket(new OnEventTrigger(19250004, true));
					player.sendPacket(new OnEventTrigger(19250010, true));
					
					// Deactivate red or green glow
					player.sendPacket(new OnEventTrigger(19250032, false));
					player.sendPacket(new OnEventTrigger(19250014, false));
					player.sendPacket(new OnEventTrigger(19250020, false));
					player.sendPacket(new OnEventTrigger(19250026, false));
					player.sendPacket(new OnEventTrigger(19250002, false));
					player.sendPacket(new OnEventTrigger(19250008, false));
					player.sendPacket(new OnEventTrigger(19250036, false));
					player.sendPacket(new OnEventTrigger(19250018, false));
					player.sendPacket(new OnEventTrigger(19250024, false));
					player.sendPacket(new OnEventTrigger(19250030, false));
					player.sendPacket(new OnEventTrigger(19250006, false));
					player.sendPacket(new OnEventTrigger(19250012, false));
					break;
				}
				case 3:
				{
					// Activate red glow
					player.sendPacket(new OnEventTrigger(19250036, true));
					player.sendPacket(new OnEventTrigger(19250018, true));
					player.sendPacket(new OnEventTrigger(19250024, true));
					player.sendPacket(new OnEventTrigger(19250030, true));
					player.sendPacket(new OnEventTrigger(19250006, true));
					player.sendPacket(new OnEventTrigger(19250012, true));
					
					// Deactivate green or yellow glow
					player.sendPacket(new OnEventTrigger(19250034, false));
					player.sendPacket(new OnEventTrigger(19250016, false));
					player.sendPacket(new OnEventTrigger(19250022, false));
					player.sendPacket(new OnEventTrigger(19250028, false));
					player.sendPacket(new OnEventTrigger(19250004, false));
					player.sendPacket(new OnEventTrigger(19250010, false));
					player.sendPacket(new OnEventTrigger(19250032, false));
					player.sendPacket(new OnEventTrigger(19250014, false));
					player.sendPacket(new OnEventTrigger(19250020, false));
					player.sendPacket(new OnEventTrigger(19250026, false));
					player.sendPacket(new OnEventTrigger(19250002, false));
					player.sendPacket(new OnEventTrigger(19250008, false));
					break;
				}
			}
			
			if (spawnTemplateNormal == null)
			{
				updateMegalithStage();
			}
		}
	}
	
	/**
	 * Updates the current stage of the Enchanted Megaliths event.<br>
	 * This method updates the global variable {@code HB_MEGALITH_STAGE}.<br>
	 * It sends specific packets to all players inside the {@code HELLBOUND_ZONE}.<br>
	 * It also manages the spawning and despawning of different monster templates based on the current stage.
	 */
	private void updateMegalithStage()
	{
		GlobalVariablesManager.getInstance().set(HB_MEGALITH_STAGE, stage);
		LOGGER.info("[Hellbound] - Enchanted Megaliths stage: " + stage);
		
		switch (stage)
		{
			case 1:
			{
				for (Player pl : HELLBOUND_ZONE.getPlayersInside())
				{
					pl.sendPacket(new OnEventTrigger(19250032, true));
					pl.sendPacket(new OnEventTrigger(19250014, true));
					pl.sendPacket(new OnEventTrigger(19250020, true));
					pl.sendPacket(new OnEventTrigger(19250026, true));
					pl.sendPacket(new OnEventTrigger(19250002, true));
					pl.sendPacket(new OnEventTrigger(19250008, true));
					pl.sendPacket(new OnEventTrigger(19250036, false));
					pl.sendPacket(new OnEventTrigger(19250018, false));
					pl.sendPacket(new OnEventTrigger(19250024, false));
					pl.sendPacket(new OnEventTrigger(19250030, false));
					pl.sendPacket(new OnEventTrigger(19250006, false));
					pl.sendPacket(new OnEventTrigger(19250012, false));
					if (spawnTemplateNormal != null)
					{
						pl.sendPacket(new Earthquake(pl.getLocation(), 40, 7));
					}
				}
				
				if (spawnTemplateNormal == null)
				{
					spawnTemplateNormal = SpawnTable.getInstance().getAnySpawn(MONSTERS[7]).getNpcSpawnTemplate().getSpawnTemplate();
					spawnTemplateFinal = SpawnTable.getInstance().getAnySpawn(MONSTERS[14]).getNpcSpawnTemplate().getSpawnTemplate();
					spawnTemplateFinal.despawnAll();
				}
				else
				{
					spawnTemplateNormal.spawnAll();
					spawnTemplateFinal.despawnAll();
				}
				break;
			}
			case 2:
			{
				for (Player pl : HELLBOUND_ZONE.getPlayersInside())
				{
					pl.sendPacket(new OnEventTrigger(19250034, true));
					pl.sendPacket(new OnEventTrigger(19250016, true));
					pl.sendPacket(new OnEventTrigger(19250022, true));
					pl.sendPacket(new OnEventTrigger(19250028, true));
					pl.sendPacket(new OnEventTrigger(19250004, true));
					pl.sendPacket(new OnEventTrigger(19250010, true));
					pl.sendPacket(new OnEventTrigger(19250032, false));
					pl.sendPacket(new OnEventTrigger(19250014, false));
					pl.sendPacket(new OnEventTrigger(19250020, false));
					pl.sendPacket(new OnEventTrigger(19250026, false));
					pl.sendPacket(new OnEventTrigger(19250002, false));
					pl.sendPacket(new OnEventTrigger(19250008, false));
					if (spawnTemplateNormal != null)
					{
						pl.sendPacket(new Earthquake(pl.getLocation(), 40, 7));
					}
				}
				
				if (spawnTemplateNormal == null)
				{
					spawnTemplateNormal = SpawnTable.getInstance().getAnySpawn(MONSTERS[7]).getNpcSpawnTemplate().getSpawnTemplate();
					spawnTemplateFinal = SpawnTable.getInstance().getAnySpawn(MONSTERS[14]).getNpcSpawnTemplate().getSpawnTemplate();
					spawnTemplateNormal.despawnAll();
					spawnTemplateNormal.spawnAll();
					spawnTemplateFinal.despawnAll();
				}
				else
				{
					spawnTemplateNormal.despawnAll();
					spawnTemplateNormal.spawnAll();
				}
				break;
			}
			case 3:
			{
				for (Player pl : HELLBOUND_ZONE.getPlayersInside())
				{
					pl.sendPacket(new OnEventTrigger(19250036, true));
					pl.sendPacket(new OnEventTrigger(19250018, true));
					pl.sendPacket(new OnEventTrigger(19250024, true));
					pl.sendPacket(new OnEventTrigger(19250030, true));
					pl.sendPacket(new OnEventTrigger(19250006, true));
					pl.sendPacket(new OnEventTrigger(19250012, true));
					pl.sendPacket(new OnEventTrigger(19250034, false));
					pl.sendPacket(new OnEventTrigger(19250016, false));
					pl.sendPacket(new OnEventTrigger(19250022, false));
					pl.sendPacket(new OnEventTrigger(19250028, false));
					pl.sendPacket(new OnEventTrigger(19250004, false));
					pl.sendPacket(new OnEventTrigger(19250010, false));
					if (spawnTemplateNormal != null)
					{
						pl.sendPacket(new Earthquake(pl.getLocation(), 40, 7));
					}
				}
				
				if (spawnTemplateNormal == null)
				{
					spawnTemplateNormal = SpawnTable.getInstance().getAnySpawn(MONSTERS[7]).getNpcSpawnTemplate().getSpawnTemplate();
					spawnTemplateFinal = SpawnTable.getInstance().getAnySpawn(MONSTERS[14]).getNpcSpawnTemplate().getSpawnTemplate();
					spawnTemplateNormal.despawnAll();
				}
				else
				{
					spawnTemplateNormal.despawnAll();
					spawnTemplateFinal.spawnAll();
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It increments the kill counter for the current script instance.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		kills++;
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the current stage is {@code 2}.<br>
	 * It verifies if the NPC name matches a specific template.<br>
	 * If both conditions are met, it sets the NPC title to {@code ABNORMAL_MAGIC_CIRCLE}.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		if ((stage == 2) && (npc.getSpawn().getNpcSpawnTemplate().getSpawnTemplate().getName().equals("enchanted_megaliths_stage_1")))
		{
			npc.setTitleString(NpcStringId.ABNORMAL_MAGIC_CIRCLE);
		}
	}
	
	/**
	 * This method serves as the entry point for the {@code EnchantedMegaliths} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed during execution.
	 */
	public static void main(String[] args)
	{
		new EnchantedMegaliths();
	}
}
