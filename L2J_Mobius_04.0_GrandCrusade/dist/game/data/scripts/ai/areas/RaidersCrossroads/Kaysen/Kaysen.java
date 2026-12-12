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
package ai.areas.RaidersCrossroads.Kaysen;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * This class handles the logic for saving the Treasure Dealer Kaysen in Raider's Crossroads.<br>
 * It manages interactions with the NPC after he is freed from Nerva's Temporary Prison.<br>
 * Players may receive a reward or trigger a transformation into a monster.
 * @author Index
 */
public class Kaysen extends Script
{
	// NPCs
	private static final int KAYSEN = 19458;
	private static final int NERVAS_TEMPORARY_PRISON = 19459;
	private static final int NERVAS_KAYSEN = 23329;
	
	// Reward
	private static final ItemHolder REWARD = new ItemHolder(57, 1000000);
	
	// Locations
	private static final Location[] SPAWN_LOCATIONS =
	{
		new Location(6636, -139744, -648, 26632),
		new Location(8662, -146437, -312, 39968),
		new Location(10668, -136336, -1192, 21368),
		new Location(11820, -141016, -592, 57448),
		new Location(18232, -136944, -896, 51256),
		new Location(20032, -142116, -576, 46192),
		new Location(22684, -139168, -744, 9416),
		new Location(23120, -146104, -464, 8732)
	};
	
	// Misc
	private static final int REWARD_CHANCE = 10;
	private static final long EXP_REWARD = 1000000000;
	
	/**
	 * Private constructor for the {@code Kaysen} class.<br>
	 * This constructor initializes the script data and spawn locations.
	 */
	private Kaysen()
	{
		addStartNpc(KAYSEN);
		addFirstTalkId(KAYSEN);
		addTalkId(KAYSEN);
		addSpawnId(KAYSEN);
		addKillId(NERVAS_KAYSEN);
		
		for (Location location : SPAWN_LOCATIONS)
		{
			addSpawn(KAYSEN, location);
		}
	}
	
	/**
	 * Handles various script events for the Kaysen NPC.<br>
	 * This method processes logic such as shouting, rewards, and transformations.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return A {@code null} value after processing the event.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "KAYSEN_OKAY":
			{
				if (player.calculateDistance3D(npc) < Npc.INTERACTION_DISTANCE)
				{
					if (npc.isScriptValue(1))
					{
						break;
					}
					
					npc.setScriptValue(1);
					
					if (getRandom(100) < REWARD_CHANCE)
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_THOUGHT_I_D_BE_A_PUSHOVER_DIDN_T_YOU);
						giveItems(player, REWARD);
						startScriptTimer("KAYSEN_DELETE", 3000, npc);
					}
					else
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WHAT_WHAT_S_HAPPENING_TO_MY_BODY_ARGH);
						startScriptTimer("KAYSEN_TRANSFORM", 3000, npc);
					}
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timer events for the Kaysen NPC.<br>
	 * This method processes logic such as shouting, rewards, and transformations.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} interacting with the NPC.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "NPC_SHOUT":
			{
				if (npc.isSpawned())
				{
					World.forFirstVisibleObjectInRange(npc, Door.class, Npc.INTERACTION_DISTANCE, door -> !door.isOpen(), door ->
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.FIND_THE_PRISON_KEY_CARRIED_BY_THE_NERVA_ORCS_AND_GET_ME_OUT_OF_HERE_I_LL_MAKE_IT_WORTH_YOUR_WHILE_I_PROMISE);
						startScriptTimer("NPC_SHOUT", getRandom(10, 15) * 1000, npc);
					});
				}
				break;
			}
			case "KAYSEN_DELETE":
			{
				npc.deleteMe();
				startScriptTimer("KAYSEN_RESPAWN", 3600000, npc);
				break;
			}
			case "KAYSEN_TRANSFORM":
			{
				npc.deleteMe();
				addSpawn(NERVAS_KAYSEN, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading(), false, 180000);
				startScriptTimer("KAYSEN_RESPAWN", 3600000, npc);
				break;
			}
			case "KAYSEN_RESPAWN":
			{
				addSpawn(KAYSEN, npc);
				break;
			}
		}
	}
	
	/**
	 * Handles the dialogue for a player's first interaction with {@code Kaysen}.<br>
	 * It checks if the prison door is visible to determine which dialog file to show.
	 * @param npc The {@code Npc} instance being interacted with.
	 * @param player The {@code Player} instance initiating the conversation.
	 * @return A string representing the path to the dialog file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (World.getFirstVisibleObjectInRange(npc, Npc.class, Npc.INTERACTION_DISTANCE, nearby -> nearby.getId() == NERVAS_TEMPORARY_PRISON) != null)
		{
			return "19458-no.html";
		}
		
		return "19458.html";
	}
	
	/**
	 * This method is called when the {@code Npc} first appears in the world.<br>
	 * It initializes a quest timer for the NPC to shout.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("NPC_SHOUT", getRandom(10, 15) * 1000, npc);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is killed.<br>
	 * This method rewards the {@code Player} with experience points based on level differences.<br>
	 * It also displays a screen message to the player upon success.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was triggered by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player player = killer.asPlayer();
		final int diff = player.getLevel() - npc.getLevel();
		if (diff > -9)
		{
			if (diff > 9)
			{
				player.addExpAndSp(EXP_REWARD / diff, 0);
			}
			else
			{
				player.addExpAndSp(EXP_REWARD, 0);
			}
			
			player.broadcastPacket(new ExShowScreenMessage(NpcStringId.YOU_HAVE_OBTAINED_EXTRA_XP, ExShowScreenMessage.TOP_CENTER, 10000));
		}
	}
	
	/**
	 * This is the entry point for the {@code Kaysen} class.<br>
	 * It initializes a new instance of the {@code Kaysen} script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new Kaysen();
	}
}
