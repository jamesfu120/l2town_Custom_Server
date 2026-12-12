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
package handlers.chat.commands.admin;

import java.util.StringTokenizer;

import org.l2jmobius.commons.time.TimeUtil;
import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.config.GraciaSeedsConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.handler.IAdminCommandHandler;
import org.l2jmobius.gameserver.managers.SeedOfDestructionManager;
import org.l2jmobius.gameserver.managers.SeedOfInfinityManager;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Handles the admin commands for viewing and managing the Gracia seeds.<br>
 * Covers the Seed of Destruction state and Tiat kills, and the Seed of Infinity stage and its boss counters.<br>
 * Every command ends by showing the status menu.
 */
public class AdminGraciaSeeds implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_gracia_seeds",
		"admin_kill_tiat",
		"admin_set_sodstate",
		"admin_set_soistage",
		"admin_set_soicount"
	};
	
	/**
	 * Processes administrative commands related to Gracia Seeds.<br>
	 * Validates every numeric argument before touching the seed managers.<br>
	 * It always displays the status menu to the player after execution.
	 * @param command The full command string entered by the user.
	 * @param activeChar The {@code Player} who executed the command.
	 * @return Always returns {@code true}.
	 */
	@Override
	public boolean onCommand(String command, Player activeChar)
	{
		final StringTokenizer st = new StringTokenizer(command, " ");
		final String actualCommand = st.nextToken(); // Get actual command
		if (actualCommand.equalsIgnoreCase("admin_kill_tiat"))
		{
			if (SeedOfDestructionManager.getInstance().getSoDState() == 1)
			{
				SeedOfDestructionManager.getInstance().increaseSoDTiatKilled();
			}
			else
			{
				activeChar.sendSysMessage("Tiat kills only count while the Seed of Destruction is in state 1.");
			}
		}
		else if (actualCommand.equalsIgnoreCase("admin_set_sodstate"))
		{
			final int state = parseValue(st, 1, 2);
			if (state > 0)
			{
				SeedOfDestructionManager.getInstance().setSoDState(state, true);
			}
			else
			{
				activeChar.sendSysMessage("Usage: //set_sodstate <1-2>");
			}
		}
		else if (actualCommand.equalsIgnoreCase("admin_set_soistage"))
		{
			final int stage = parseValue(st, 1, 5);
			if (stage > 0)
			{
				SeedOfInfinityManager.setCurrentStage(stage);
			}
			else
			{
				activeChar.sendSysMessage("Usage: //set_soistage <1-5>");
			}
		}
		else if (actualCommand.equalsIgnoreCase("admin_set_soicount"))
		{
			setSoICount(st, activeChar);
		}
		
		showMenu(activeChar);
		return true;
	}
	
	/**
	 * Sets one of the Seed of Infinity boss counters from {@code <cohemenes|ekimus|hoedef> <count>}.<br>
	 * The count is capped at the configured threshold. Reaching it during the counter's own stage advances the seed, like a real kill would.
	 * @param st The tokenizer positioned after the command name.
	 * @param activeChar The {@code Player} who receives usage errors.
	 */
	private void setSoICount(StringTokenizer st, Player activeChar)
	{
		switch (st.hasMoreTokens() ? st.nextToken().toLowerCase() : "")
		{
			case "cohemenes":
			{
				final int count = parseValue(st, 0, GraciaSeedsConfig.SOI_COHEMENES_KILL_COUNT);
				if (count >= 0)
				{
					if ((count == GraciaSeedsConfig.SOI_COHEMENES_KILL_COUNT) && (SeedOfInfinityManager.getCurrentStage() == 1))
					{
						SeedOfInfinityManager.setCurrentStage(2);
					}
					else
					{
						SeedOfInfinityManager.setCohemenesCount(count);
					}
					
					return;
				}
				
				break;
			}
			case "ekimus":
			{
				final int count = parseValue(st, 0, GraciaSeedsConfig.SOI_EKIMUS_KILL_COUNT);
				if (count >= 0)
				{
					if ((count == GraciaSeedsConfig.SOI_EKIMUS_KILL_COUNT) && (SeedOfInfinityManager.getCurrentStage() == 2))
					{
						SeedOfInfinityManager.setCurrentStage(3);
					}
					else
					{
						SeedOfInfinityManager.setEkimusCount(count);
					}
					
					return;
				}
				
				break;
			}
			case "hoedef":
			{
				final int count = parseValue(st, 0, GraciaSeedsConfig.HALL_OF_EROSION_DEFENCES_COUNT);
				if (count >= 0)
				{
					if ((count == GraciaSeedsConfig.HALL_OF_EROSION_DEFENCES_COUNT) && (SeedOfInfinityManager.getCurrentStage() == 4))
					{
						SeedOfInfinityManager.setCurrentStage(5);
					}
					else
					{
						SeedOfInfinityManager.setHoEDefCount(count);
					}
					
					return;
				}
				
				break;
			}
			default:
			{
				break;
			}
		}
		
		activeChar.sendSysMessage("Usage: //set_soicount <cohemenes|ekimus|hoedef> <count>, count within 0 and the configured threshold.");
	}
	
	/**
	 * Reads the next token as a whole number within the given bounds.
	 * @param st The tokenizer to read from.
	 * @param min The lowest accepted value.
	 * @param max The highest accepted value.
	 * @return The parsed value, or {@code -1} when the token is missing, not numeric or out of bounds.
	 */
	private int parseValue(StringTokenizer st, int min, int max)
	{
		if (!st.hasMoreTokens())
		{
			return -1;
		}
		
		final String token = st.nextToken();
		if (!StringUtil.isNumeric(token) || (token.length() > 9))
		{
			return -1;
		}
		
		final int value = Integer.parseInt(token);
		if ((value < min) || (value > max))
		{
			return -1;
		}
		
		return value;
	}
	
	/**
	 * Displays the Gracia Seeds admin menu to a player.<br>
	 * Fills the HTML with the live state of both seeds, counters against their configured thresholds and pending timers.
	 * @param activeChar The {@code Player} who will receive the menu packet.
	 */
	private void showMenu(Player activeChar)
	{
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setFile(activeChar, "data/html/admin/graciaseeds.htm");
		
		// Seed of Destruction
		final SeedOfDestructionManager sod = SeedOfDestructionManager.getInstance();
		final int sodState = sod.getSoDState();
		html.replace("%sodstage%", sodState + " (" + getSoDStateName(sodState) + ")");
		html.replace("%sodtiatkill%", sod.getSoDTiatKilled() + " / " + GraciaSeedsConfig.SOD_TIAT_KILL_COUNT);
		html.replace("%sodlastchange%", TimeUtil.getDateTimeString(sod.getSoDLastStateChangeDate().getTimeInMillis()));
		final long sodTimeForNextChange = sod.getSoDTimeForNextStateChange();
		if (sodTimeForNextChange > 0)
		{
			html.replace("%sodtime%", TimeUtil.getDateTimeString(System.currentTimeMillis() + sodTimeForNextChange));
		}
		else
		{
			html.replace("%sodtime%", "-");
		}
		
		// Seed of Infinity
		final int soiStage = SeedOfInfinityManager.getCurrentStage();
		html.replace("%soistage%", soiStage + " (" + getSoIStageName(soiStage) + ")");
		html.replace("%cohemeneskills%", SeedOfInfinityManager.getCohemenesCount() + " / " + GraciaSeedsConfig.SOI_COHEMENES_KILL_COUNT);
		html.replace("%ekimuskills%", SeedOfInfinityManager.getEkimusCount() + " / " + GraciaSeedsConfig.SOI_EKIMUS_KILL_COUNT);
		html.replace("%hoedefcount%", SeedOfInfinityManager.getHoEDefCount() + " / " + GraciaSeedsConfig.HALL_OF_EROSION_DEFENCES_COUNT);
		final long soiOpenedTime = SeedOfInfinityManager.getOpenedTime();
		if (soiOpenedTime > 0)
		{
			html.replace("%soitime%", TimeUtil.getDateTimeString(System.currentTimeMillis() + soiOpenedTime));
		}
		else
		{
			html.replace("%soitime%", "-");
		}
		
		activeChar.sendPacket(html);
	}
	
	/**
	 * Names a Seed of Destruction state for display.
	 * @param state The state value from {@code SeedOfDestructionManager}.
	 * @return The readable state name.
	 */
	private String getSoDStateName(int state)
	{
		switch (state)
		{
			case 1:
			{
				return "Attack";
			}
			case 2:
			{
				return "Conquest Complete";
			}
			case 3:
			{
				return "Defense";
			}
			default:
			{
				return "Unknown";
			}
		}
	}
	
	/**
	 * Names a Seed of Infinity stage for display.
	 * @param stage The stage value from {@code SeedOfInfinityManager}.
	 * @return The readable stage name.
	 */
	private String getSoIStageName(int stage)
	{
		switch (stage)
		{
			case 1:
			{
				return "Attack Cohemenes";
			}
			case 2:
			{
				return "Attack Ekimus";
			}
			case 3:
			{
				return "Seed Open";
			}
			case 4:
			{
				return "Defense Erosion";
			}
			case 5:
			{
				return "Defense Complete";
			}
			default:
			{
				return "Unknown";
			}
		}
	}
	
	/**
	 * Retrieves the list of available admin commands.<br>
	 * This method returns all valid command strings for this handler.
	 * @return an array of {@code String} containing the command names.
	 */
	@Override
	public String[] getCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
