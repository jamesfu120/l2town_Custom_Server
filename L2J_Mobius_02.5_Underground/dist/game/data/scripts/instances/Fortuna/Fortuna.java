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
package instances.Fortuna;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * This class handles the logic for the {@code Fortuna} instance.<br>
 * It manages script events, NPC interactions, and player progression within this specific zone.
 * @author Mobius, Stayway
 * @URL https://l2wiki.com/Fortuna
 * @VIDEO https://www.youtube.com/watch?v=OeDVPu-STY4
 */
public class Fortuna extends InstanceScript
{
	// NPCs
	private static final int ARCAN_IZAEL = 32894;
	private static final int INSTANCE_IZAEL = 33153;
	private static final int RON = 25825;
	
	// Location
	private static final Location RE_ENTRY_LOCATION = new Location(42104, -172712, -7980);
	
	// Misc
	private static final int TEMPLATE_ID = 179;
	
	/**
	 * Initializes the {@code Fortuna} instance script.<br>
	 * Sets up the required NPCs and interaction IDs.<br>
	 * Configures the starting conditions for the instance.
	 */
	public Fortuna()
	{
		super(TEMPLATE_ID);
		addStartNpc(ARCAN_IZAEL, INSTANCE_IZAEL);
		addFirstTalkId(ARCAN_IZAEL, INSTANCE_IZAEL);
		addTalkId(ARCAN_IZAEL, INSTANCE_IZAEL);
		addKillId(RON);
	}
	
	/**
	 * Handles various events for the Fortuna instance.<br>
	 * It manages quest timers, NPC spawning, and world status updates based on specific event keys.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the instance.
	 * @return A {@code String} representing the result or original event name.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "32894-1.htm":
			case "32894-2.htm":
			case "33153-1.htm":
			case "33153-2.htm":
			{
				return event;
			}
			case "request_enter_fortuna":
			{
				enterInstance(player, npc, TEMPLATE_ID);
				if (player.getInstanceWorld() != null)
				{
					startScriptTimer("start_fortuna", 60000, player.getInstanceWorld().getNpc(INSTANCE_IZAEL));
				}
				
				return null;
			}
			case "request_re_enter_fortuna":
			{
				final Party party = player.getParty();
				if (party != null)
				{
					for (Player member : party.getMembers())
					{
						final Instance world = member.getInstanceWorld();
						if ((world != null) && (world.getTemplateId() == TEMPLATE_ID) && (world.getPlayersCount() < 7))
						{
							player.teleToLocation(RE_ENTRY_LOCATION, world);
							break;
						}
					}
				}
				
				return null;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timers of the {@code Fortuna} instance.<br>
	 * It starts the instance, checks the status of the fight and pauses the bosses.
	 * @param event The name of the timer.
	 * @param npc The {@code Npc} the timer is bound to.
	 * @param player The {@code Player} the timer is bound to.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "start_fortuna":
			{
				startScriptTimer("check_fortuna_status", 1000, npc);
				return;
			}
			case "boss_1_pause":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				world.setStatus(11);
				world.spawnGroup("fortuna_11");
				showOnScreenMsg(world, NpcStringId.BLOODSUCKING_CREATURES_ABSORB_THE_LIGHT_AND_FILL_IT_INTO_DARKNESS, ExShowScreenMessage.TOP_CENTER, 10000, true);
				startScriptTimer("check_fortuna_status", 5000, npc);
				return;
			}
			case "boss_2_pause":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				world.setStatus(16);
				world.spawnGroup("fortuna_16");
				showOnScreenMsg(world, NpcStringId.WE_NEED_A_LITTLE_MORE, ExShowScreenMessage.TOP_CENTER, 10000, true);
				startScriptTimer("check_fortuna_status", 5000, npc);
				return;
			}
			case "boss_3_pause":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				world.setStatus(19);
				world.spawnGroup("fortuna_19");
				showOnScreenMsg(world, NpcStringId.BLOODSUCKING_CREATURES_WAKE_THE_SOLDIERS_NOW, ExShowScreenMessage.TOP_CENTER, 10000, true);
				startScriptTimer("check_fortuna_status", 5000, npc);
				return;
			}
			case "boss_4_pause":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				world.setStatus(23);
				world.spawnGroup("fortuna_23");
				showOnScreenMsg(world, NpcStringId.DARKNESS_SWALLOW_EVERYTHING_AWAY, ExShowScreenMessage.TOP_CENTER, 10000, true);
				startScriptTimer("check_fortuna_status", 5000, npc);
				return;
			}
			case "boss_5_pause":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				world.setStatus(26);
				world.spawnGroup("fortuna_26");
				showOnScreenMsg(world, NpcStringId.I_NOW_HAVE_TO_GO_AND_HANDLE_IT, ExShowScreenMessage.TOP_CENTER, 10000, true);
				startScriptTimer("check_fortuna_status", 5000, npc);
				return;
			}
			case "boss_6_pause":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				world.setStatus(27);
				world.spawnGroup("fortuna_last_boss");
				showOnScreenMsg(world, NpcStringId.RON_APPEARS, ExShowScreenMessage.BOTTOM_RIGHT, 6000, true);
				return;
			}
			case "check_fortuna_status":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return;
				}
				
				switch (world.getStatus())
				{
					case 0:
					{
						world.setStatus(1);
						world.spawnGroup("fortuna_1");
						showOnScreenMsg(world, NpcStringId.WHO_DARE_TO_INTERRUPT_OUR_REST, ExShowScreenMessage.TOP_CENTER, 10000, true);
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 1:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(2);
							world.spawnGroup("fortuna_2");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 2:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(3);
							world.spawnGroup("fortuna_3");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 3:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(4);
							world.spawnGroup("fortuna_4");
							showOnScreenMsg(world, NpcStringId.THOSE_WHO_CAME_HERE_LOOKING_FOR_CURSED_ONES_WELCOME, ExShowScreenMessage.TOP_CENTER, 10000, true);
						}
						
						startScriptTimer("check_fortuna_status", 15000, npc);
						break;
					}
					case 4:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(5);
							world.spawnGroup("fortuna_5");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 5:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(6);
							world.spawnGroup("fortuna_6");
							showOnScreenMsg(world, NpcStringId.LET_S_SEE_HOW_MUCH_YOU_CAN_ENDURE, ExShowScreenMessage.TOP_CENTER, 10000, true);
						}
						
						startScriptTimer("check_fortuna_status", 15000, npc);
						break;
					}
					case 6:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(7);
							world.spawnGroup("fortuna_7");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 7:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(8);
							world.spawnGroup("fortuna_8");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 8:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(9);
							world.spawnGroup("fortuna_9");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 9:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(10);
							world.spawnGroup("fortuna_10");
							showOnScreenMsg(world, NpcStringId.WEEPING_YUI_APPEARS, ExShowScreenMessage.BOTTOM_RIGHT, 6000, true);
						}
						
						startScriptTimer("check_fortuna_status", 35000, npc);
						break;
					}
					case 10:
					{
						if (world.getAliveNpcCount() == 1)
						{
							startScriptTimer("boss_1_pause", 30000, npc);
						}
						else
						{
							startScriptTimer("check_fortuna_status", 5000, npc);
						}
						break;
					}
					case 11:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(12);
							world.spawnGroup("fortuna_12");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 12:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(13);
							world.spawnGroup("fortuna_13");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 13:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(14);
							world.spawnGroup("fortuna_14");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 14:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(15);
							world.spawnGroup("fortuna_15");
							showOnScreenMsg(world, NpcStringId.ENRAGED_MASTER_KINEN_APPEARS, ExShowScreenMessage.BOTTOM_RIGHT, 6000, true);
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 15:
					{
						if (world.getAliveNpcCount() == 1)
						{
							startScriptTimer("boss_2_pause", 30000, npc);
						}
						else
						{
							startScriptTimer("check_fortuna_status", 5000, npc);
						}
						break;
					}
					case 16:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(17);
							world.spawnGroup("fortuna_17");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 17:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(18);
							world.spawnGroup("fortuna_18");
							showOnScreenMsg(world, NpcStringId.MAGICAL_WARRIOR_KONYAR_APPEARS, ExShowScreenMessage.BOTTOM_RIGHT, 6000, true);
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 18:
					{
						if (world.getAliveNpcCount() == 1)
						{
							startScriptTimer("boss_3_pause", 30000, npc);
						}
						else
						{
							startScriptTimer("check_fortuna_status", 5000, npc);
						}
						break;
					}
					case 19:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(20);
							world.spawnGroup("fortuna_20");
							showOnScreenMsg(world, NpcStringId.THIS_IS_ONLY_THE_START, ExShowScreenMessage.TOP_CENTER, 10000, true);
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 20:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(21);
							world.spawnGroup("fortuna_21");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 21:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(22);
							world.spawnGroup("fortuna_22");
							showOnScreenMsg(world, NpcStringId.SIR_LESYINDA_OF_THE_BLACK_SHADOW_APPEARS, ExShowScreenMessage.BOTTOM_RIGHT, 6000, true);
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 22:
					{
						if (world.getAliveNpcCount() == 1)
						{
							startScriptTimer("boss_4_pause", 30000, npc);
						}
						else
						{
							startScriptTimer("check_fortuna_status", 5000, npc);
						}
						break;
					}
					case 23:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(24);
							world.spawnGroup("fortuna_24");
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 24:
					{
						if (world.getAliveNpcCount() == 1)
						{
							world.setStatus(25);
							world.spawnGroup("fortuna_25");
							showOnScreenMsg(world, NpcStringId.MUKSHU_THE_COWARD_AND_BLIND_HORNAFI_APPEARS, ExShowScreenMessage.BOTTOM_RIGHT, 6000, true);
						}
						
						startScriptTimer("check_fortuna_status", 5000, npc);
						break;
					}
					case 25:
					{
						if (world.getAliveNpcCount() == 1)
						{
							startScriptTimer("boss_5_pause", 30000, npc);
							showOnScreenMsg(world, NpcStringId.DARKNESS_SWALLOW_EVERYTHING_AWAY, ExShowScreenMessage.TOP_CENTER, 10000, true);
						}
						else
						{
							startScriptTimer("check_fortuna_status", 5000, npc);
						}
						break;
					}
					case 26:
					{
						if (world.getAliveNpcCount() == 1)
						{
							startScriptTimer("boss_6_pause", 30000, npc);
							showOnScreenMsg(world, NpcStringId.I_NOW_HAVE_TO_GO_AND_HANDLE_IT, ExShowScreenMessage.TOP_CENTER, 10000, true);
						}
						else
						{
							startScriptTimer("check_fortuna_status", 5000, npc);
						}
						break;
					}
				}
				
				return;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is killed.<br>
	 * This method checks if the {@code Npc} belongs to an instance world.<br>
	 * If it does, the instance will be finished.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who killed the {@code Npc}.
	 * @param isSummon A boolean indicating if the {@code Npc} was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		if (npc.getInstanceWorld() != null)
		{
			npc.getInstanceWorld().finishInstance();
		}
	}
	
	/**
	 * Handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * This method determines which dialogue file to display.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A string representing the path to the required .htm file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".htm";
	}
	
	/**
	 * This is the main entry point for the {@code Fortuna} script.<br>
	 * It initializes a new instance of the {@code Fortuna} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Fortuna();
	}
}
