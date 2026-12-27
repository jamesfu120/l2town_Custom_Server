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
package ai.others.OlyManager;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Calendar;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.handler.BypassHandler;
import org.l2jmobius.gameserver.handler.IBypassHandler;
import org.l2jmobius.gameserver.managers.RankManager;
import org.l2jmobius.gameserver.mechanics.olympiad.CompetitionType;
import org.l2jmobius.gameserver.mechanics.olympiad.Hero;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameManager;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameTask;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.olympiad.ExOlympiadMatchList;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the artificial intelligence for Olympiad-related events.<br>
 * This class handles specific logic and behaviors for {@code Olympiad} competitions.
 * @author St3eT, JankisLT
 */
public class OlyManager extends Script implements IBypassHandler
{
	private static final Logger LOGGER = Logger.getLogger(OlyManager.class.getName());
	
	// NPC
	private static final int MANAGER = 31688;
	
	// Items
	private static final int LEGEND_CELEBRATION_RUNE = 48553;
	
	// Misc
	private static final String LEGEND_CELEBRATION_RUNE_TIME = "LEGEND_CELEBRATION_RUNE_TIME";
	private static final Map<CategoryType, Integer> EQUIPMENT_MULTISELL = new EnumMap<>(CategoryType.class);
	static
	{
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_SIGEL_GROUP, 917);
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_TIR_GROUP, 918);
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_OTHEL_GROUP, 919);
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_YR_GROUP, 920);
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_FEOH_GROUP, 921);
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_IS_GROUP, 923);
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_WYNN_GROUP, 922);
		EQUIPMENT_MULTISELL.put(CategoryType.SIXTH_EOLH_GROUP, 924);
	}
	
	private static final String[] BYPASSES =
	{
		"watchmatch",
		"arenachange"
	};
	
	/**
	 * Private constructor for the {@code OlyManager} class.<br>
	 * This constructor initializes the manager if olympiads are enabled.<br>
	 * It registers the necessary NPCs and bypass handlers.
	 */
	private OlyManager()
	{
		if (OlympiadConfig.OLYMPIAD_ENABLED)
		{
			addStartNpc(MANAGER);
			addFirstTalkId(MANAGER);
			addTalkId(MANAGER);
			BypassHandler.getInstance().registerHandler(this);
		}
	}
	
	/**
	 * Handles various events for the Olympiad Manager script.<br>
	 * It processes requests like registration, point calculation, and rank display.<br>
	 * The method returns HTML text to be displayed to the player based on the event type.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance interacting with the manager.
	 * @return A {@code String} containing the HTML response.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "OlyManager-info.html":
			case "OlyManager-infoHistory.html":
			case "OlyManager-infoRules.html":
			case "OlyManager-infoPoints.html":
			case "OlyManager-infoPointsCalc.html":
			case "OlyManager-rank.html":
			case "OlyManager-rewards.html":
			case "OlyManager-legendRune.html":
			{
				htmltext = event;
				break;
			}
			case "legendRune":
			{
				if (!hasActiveLegend())
				{
					htmltext = "OlyManager-legendRuneNone.html";
					break;
				}
				
				final Calendar resetCal = Calendar.getInstance();
				resetCal.set(Calendar.HOUR_OF_DAY, 6);
				resetCal.set(Calendar.MINUTE, 30);
				resetCal.set(Calendar.SECOND, 0);
				resetCal.set(Calendar.MILLISECOND, 0);
				if (System.currentTimeMillis() < resetCal.getTimeInMillis())
				{
					resetCal.add(Calendar.DAY_OF_MONTH, -1);
				}
				
				if (player.getVariables().getLong(LEGEND_CELEBRATION_RUNE_TIME, 0) >= resetCal.getTimeInMillis())
				{
					htmltext = "OlyManager-legendRuneAlready.html";
					break;
				}
				
				if (!player.isInventoryUnder80(false))
				{
					player.sendPacket(SystemMessageId.NOT_ENOUGH_SPACE_IN_THE_INVENTORY_UNABLE_TO_PROCESS_THIS_REQUEST_UNTIL_YOUR_INVENTORY_S_WEIGHT_AND_SLOT_COUNT_ARE_LESS_THAN_80_PERCENT_OF_CAPACITY);
					break;
				}
				
				giveItems(player, LEGEND_CELEBRATION_RUNE, 1);
				player.getVariables().set(LEGEND_CELEBRATION_RUNE_TIME, System.currentTimeMillis());
				htmltext = "OlyManager-legendRuneSuccess.html";
				break;
			}
			case "index":
			{
				htmltext = onFirstTalk(npc, player);
				break;
			}
			case "joinMatch":
			{
				if (OlympiadManager.getInstance().isRegistered(player))
				{
					htmltext = "OlyManager-registred.html";
				}
				else
				{
					// World Olympiad uses only 1v1 all-class matches.
					htmltext = getHtm(player, "OlyManager-joinMatchClass.html");
					
					htmltext = htmltext.replace("%olympiad_round%", String.valueOf(Olympiad.getInstance().getPeriod()));
					htmltext = htmltext.replace("%olympiad_week%", String.valueOf(Olympiad.getInstance().getCurrentCycle()));
					htmltext = htmltext.replace("%olympiad_participant%", String.valueOf(OlympiadManager.getInstance().getCountOpponents()));
				}
				break;
			}
			case "register1v1":
			case "register1v1class":
			{
				if (player.isSubClassActive())
				{
					htmltext = "OlyManager-subclass.html";
				}
				else if (!player.isInCategory(CategoryType.SIXTH_CLASS_GROUP))
				{
					htmltext = "OlyManager-awaken.html";
				}
				else if (Olympiad.getInstance().getNoblePoints(player) <= 0)
				{
					htmltext = "OlyManager-noPoints.html";
				}
				else if (!player.isInventoryUnder80(false))
				{
					player.sendPacket(SystemMessageId.NOT_ENOUGH_SPACE_IN_THE_INVENTORY_UNABLE_TO_PROCESS_THIS_REQUEST_UNTIL_YOUR_INVENTORY_S_WEIGHT_AND_SLOT_COUNT_ARE_LESS_THAN_80_PERCENT_OF_CAPACITY);
				}
				else if (event.equals("register1v1"))
				{
					OlympiadManager.getInstance().registerNoble(player, CompetitionType.NON_CLASSED);
				}
				else if (LocalDate.now().get(WeekFields.of(DayOfWeek.MONDAY, 7).weekOfMonth()) == 1) // Only first week is class match possible
				{
					OlympiadManager.getInstance().registerNoble(player, CompetitionType.CLASSED);
				}
				break;
			}
			case "unregister":
			{
				OlympiadManager.getInstance().unRegisterNoble(player);
				break;
			}
			case "calculatePoints":
			{
				if (player.getVariables().getInt(Olympiad.UNCLAIMED_OLYMPIAD_POINTS_VAR, 0) > 0)
				{
					htmltext = "OlyManager-calculateEnough.html";
				}
				else
				{
					htmltext = "OlyManager-calculateNoEnough.html";
				}
				break;
			}
			case "calculatePointsDone":
			{
				if (player.isInventoryUnder80(false))
				{
					final int tradePoints = player.getVariables().getInt(Olympiad.UNCLAIMED_OLYMPIAD_POINTS_VAR, 0);
					if (tradePoints > 0)
					{
						player.getVariables().remove(Olympiad.UNCLAIMED_OLYMPIAD_POINTS_VAR);
						giveItems(player, OlympiadConfig.OLYMPIAD_COMP_RITEM, tradePoints * OlympiadConfig.OLYMPIAD_MARK_PER_POINT);
					}
				}
				else
				{
					player.sendPacket(SystemMessageId.NOT_ENOUGH_SPACE_IN_THE_INVENTORY_UNABLE_TO_PROCESS_THIS_REQUEST_UNTIL_YOUR_INVENTORY_S_WEIGHT_AND_SLOT_COUNT_ARE_LESS_THAN_80_PERCENT_OF_CAPACITY);
				}
				break;
			}
			case "showEquipmentReward":
			{
				int multisellId = -1;
				if (player.getPlayerClass() == PlayerClass.SAYHA_SEER)
				{
					multisellId = 926;
				}
				else if (player.getPlayerClass() == PlayerClass.EVISCERATOR)
				{
					multisellId = 925;
				}
				else
				{
					for (Entry<CategoryType, Integer> entry : EQUIPMENT_MULTISELL.entrySet())
					{
						if (player.isInCategory(entry.getKey()))
						{
							multisellId = entry.getValue().intValue();
							break;
						}
					}
				}
				
				if (multisellId > 0)
				{
					MultisellData.getInstance().separateAndSend(multisellId, player, npc, false);
				}
				break;
			}
			case "rank_148": // Sigel Phoenix Knight
			case "rank_149": // Sigel Hell Knight
			case "rank_150": // Sigel Eva's Templar
			case "rank_151": // Sigel Shillien Templar
			case "rank_216": // Sigel Death Knight
			case "rank_152": // Tyrr Duelist
			case "rank_153": // Tyrr Dreadnought
			case "rank_154": // Tyrr Titan
			case "rank_155": // Tyrr Grand Khavatari
			case "rank_156": // Tyrr Maestro
			case "rank_157": // Tyrr Doombringer
			case "rank_158": // Othell Adventurer
			case "rank_159": // Othell Wind Rider
			case "rank_160": // Othell Ghost Hunter
			case "rank_161": // Othell Fortune Seeker
			case "rank_162": // Yul Sagittarius
			case "rank_163": // Yul Moonlight Sentinel
			case "rank_164": // Yul Ghost Sentinel
			case "rank_165": // Yul Trickster
			case "rank_166": // Feoh Archmage
			case "rank_167": // Feoh Soultaker
			case "rank_168": // Feoh Mystic Muse
			case "rank_169": // Feoh Storm Screamer
			case "rank_170": // Feoh Soul Hound
			case "rank_171": // Iss Hierophant
			case "rank_172": // Iss Sword Muse
			case "rank_173": // Iss Spectral Dancer
			case "rank_174": // Iss Dominator
			case "rank_175": // Iss Doomcryer
			case "rank_176": // Wynn Arcana Lord
			case "rank_177": // Wynn Elemental Master
			case "rank_178": // Wynn Spectral Master
			case "rank_179": // Aeore Cardinal
			case "rank_180": // Aeore Eva's Saint
			case "rank_181": // Aeore Shillien Saint
			case "rank_188": // Eviscerator
			case "rank_189": // Sayha's Seer
			case "rank_235": // Shine Maker
			{
				final int classId = Integer.parseInt(event.replace("rank_", ""));
				final List<String> names = Olympiad.getInstance().getClassLeaderBoard(classId);
				htmltext = getHtm(player, "OlyManager-rankDetail.html");
				int index = 1;
				for (String name : names)
				{
					htmltext = htmltext.replace("%Rank" + index + "%", String.valueOf(index));
					htmltext = htmltext.replace("%Name" + index + "%", name);
					index++;
					if (index > 15)
					{
						break;
					}
				}
				
				for (; index <= 15; index++)
				{
					htmltext = htmltext.replace("%Rank" + index + "%", "");
					htmltext = htmltext.replace("%Name" + index + "%", "");
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	private boolean hasActiveLegend()
	{
		final StatSet legendRank = RankManager.getInstance().getOlyRankList().get(1);
		if (legendRank == null)
		{
			return false;
		}
		
		final int legendId = legendRank.getInt("charId", 0);
		return (legendId > 0) && Hero.getInstance().getHeroes().containsKey(legendId);
	}
	
	/**
	 * Determines the correct HTML file to display when a player talks to an {@code Npc} for the first time.<br>
	 * It checks if the {@code Player} is noble and whether they have a cursed weapon equipped.
	 * @param npc The {@code Npc} entity that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML file to be displayed.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		if (!player.isCursedWeaponEquipped())
		{
			htmltext = player.getNobleLevel() > 0 ? "OlyManager-noble.html" : "OlyManager-noNoble.html";
		}
		else
		{
			htmltext = "OlyManager-noCursed.html";
		}
		
		return htmltext;
	}
	
	/**
	 * Handles bypass commands for the Olympiad manager.<br>
	 * This method processes requests to list matches or enter observer mode.<br>
	 * It validates player proximity and registration status before executing actions.
	 * @param command The raw command string sent by the player.
	 * @param player The {@code Player} instance sending the command.
	 * @param bypassOrigin The {@code Creature} that triggered the bypass.
	 * @return {@code true} if the command was successfully processed, otherwise {@code false}.
	 */
	@Override
	public boolean onCommand(String command, Player player, Creature bypassOrigin)
	{
		try
		{
			if (command.startsWith(BYPASSES[0])) // list
			{
				if (!Olympiad.getInstance().inCompPeriod())
				{
					player.sendPacket(SystemMessageId.THE_OLYMPIAD_IS_NOT_HELD_RIGHT_NOW);
					return false;
				}
				
				player.sendPacket(new ExOlympiadMatchList());
			}
			else if (player.isTeleporting() || ((!player.getObserverMode().isActive() || (player.getOlympiadGameId() == -1)) && (!player.isInsideZone(ZoneId.PEACE) || player.isInInstance() || player.isInTimedHuntingZone()))) // A spectator can change the arena.
			{
				player.sendPacket(SystemMessageId.OLYMPIAD_CAN_BE_WATCHES_IN_PEACE_ZONE_ONLY);
				return false;
			}
			else if (OlympiadManager.getInstance().isRegisteredInComp(player))
			{
				player.sendPacket(SystemMessageId.YOU_MAY_NOT_OBSERVE_A_OLYMPIAD_GAMES_MATCH_WHILE_YOU_ARE_ON_THE_WAITING_LIST);
				return false;
			}
			else if (!Olympiad.getInstance().inCompPeriod())
			{
				player.sendPacket(SystemMessageId.THE_OLYMPIAD_IS_NOT_HELD_RIGHT_NOW);
				return false;
			}
			else if (player.isRegisteredOnEvent())
			{
				player.sendMessage("You can not observe games while registered on an event.");
				return false;
			}
			else
			{
				final int arenaId = Integer.parseInt(command.substring(12).trim());
				final OlympiadGameTask nextArena = OlympiadGameManager.getInstance().getOlympiadTask(arenaId);
				if (nextArena != null)
				{
					final List<Location> spectatorSpawns = nextArena.getStadium().getZone().getSpectatorSpawns();
					if (spectatorSpawns.isEmpty())
					{
						LOGGER.warning(getClass().getSimpleName() + ": Zone: " + nextArena.getStadium().getZone() + " doesn't have specatator spawns defined!");
						return false;
					}
					
					final Location loc = spectatorSpawns.get(getRandom(spectatorSpawns.size()));
					player.getObserverMode().enterOlympiad(loc, arenaId);
				}
			}
			
			return true;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception in " + getClass().getSimpleName(), e);
		}
		
		return false;
	}
	
	/**
	 * Retrieves the list of available commands.<br>
	 * This method returns all valid bypasses for this manager.
	 * @return an array of {@code String} containing the command names.
	 */
	@Override
	public String[] getCommandList()
	{
		return BYPASSES;
	}
	
	/**
	 * This is the main entry point for the {@code OlyManager} class.<br>
	 * It initializes a new instance of the manager to start the script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new OlyManager();
	}
}
