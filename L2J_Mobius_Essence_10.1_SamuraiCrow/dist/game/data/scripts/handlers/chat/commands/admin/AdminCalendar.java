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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.time.TimeUtil;
import org.l2jmobius.gameserver.config.AttendanceRewardsConfig;
import org.l2jmobius.gameserver.data.holders.AttendanceItemHolder;
import org.l2jmobius.gameserver.data.xml.AttendanceRewardData;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.handler.IAdminCommandHandler;
import org.l2jmobius.gameserver.mechanics.variables.AbstractVariables;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * In-game GM commands for the attendance (calendar) reward system.<br>
 * Progress is listed per character or per account, following {@code AttendanceRewardsShareAccount}.<br>
 * <br>
 * HTM templates: {@code data/html/admin/calendar_menu.htm}, {@code calendar_list.htm} and {@code calendar_info.htm}<br>
 * <br>
 * <b>Commands:</b>
 *
 * <pre>
 * // calendar : main status page
 * // calendar_list [page] [sort] [filter] : paginated progress list, sorted by name, last online, status or days and filtered by name
 * // calendar_info [key] [page] [sort] [filter] : reward checklist of one character id or account name
 * // calendar_reset [key] [page] [sort] [filter] : reset the progress of one character id or account name
 * // calendar_reset_all : reset the progress of everyone
 * </pre>
 *
 * @author CostyKiller
 */
public class AdminCalendar implements IAdminCommandHandler
{
	private static final Logger LOGGER = Logger.getLogger(AdminCalendar.class.getName());
	
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_calendar",
		"admin_calendar_list",
		"admin_calendar_info",
		"admin_calendar_reset",
		"admin_calendar_reset_all"
	};
	
	private static final String HTM_MENU = "data/html/admin/calendar_menu.htm";
	private static final String HTM_LIST = "data/html/admin/calendar_list.htm";
	private static final String HTM_INFO = "data/html/admin/calendar_info.htm";
	
	private static final int PAGE_SIZE = 15;
	private static final String DATE_FORMAT = "dd/MM/yyyy HH:mm";
	
	// List sort, a column name optionally followed by the descending suffix.
	private static final String SORT_NAME = "name";
	private static final String SORT_SEEN = "seen";
	private static final String SORT_STATUS = "status";
	private static final String SORT_DAYS = "days";
	private static final String SORT_DESCENDING = "_desc";
	
	private static final String SELECT_CHARACTERS = "SELECT c.charId AS entry_key, c.char_name AS entry_name, c.account_name, c.lastAccess AS last_access, v.var, v.val FROM character_variables v JOIN characters c ON c.charId = v.charId WHERE v.var IN (?, ?)";
	private static final String SELECT_ACCOUNTS = "SELECT a.account_name AS entry_key, a.account_name AS entry_name, a.account_name, (SELECT MAX(c.lastAccess) FROM characters c WHERE c.account_name = a.account_name) AS last_access, a.var, a.value AS val FROM account_gsdata a WHERE a.var IN (?, ?)";
	private static final String SELECT_ACCOUNT_CHARACTERS = "SELECT char_name FROM characters WHERE account_name = ? ORDER BY char_name";
	private static final String DELETE_CHARACTERS = "DELETE FROM character_variables WHERE var IN (?, ?, ?)";
	private static final String DELETE_ACCOUNTS = "DELETE FROM account_gsdata WHERE var IN (?, ?, ?)";
	
	@Override
	public boolean onCommand(String command, Player activeChar)
	{
		final String[] args = command.trim().split("\\s+");
		final String key = args.length > 1 ? args[1] : "";
		switch (args[0])
		{
			case "admin_calendar_list":
			{
				showList(activeChar, parsePage(args, 1), parseSort(args, 2), args.length > 3 ? args[3] : "");
				break;
			}
			case "admin_calendar_info":
			{
				showInfo(activeChar, key, parsePage(args, 2), parseSort(args, 3), args.length > 4 ? args[4] : "");
				break;
			}
			case "admin_calendar_reset":
			{
				if (!isValidKey(key))
				{
					activeChar.sendMessage("Usage: //calendar_reset [" + (AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT ? "accountName" : "charId") + "]");
					break;
				}
				
				resetProgress(key);
				LOGGER.info(activeChar.getName() + " reset the calendar progress of " + key + ".");
				activeChar.sendMessage("Calendar progress of " + key + " has been reset.");
				showInfo(activeChar, key, parsePage(args, 2), parseSort(args, 3), args.length > 4 ? args[4] : "");
				break;
			}
			case "admin_calendar_reset_all":
			{
				resetProgress(null);
				LOGGER.info(activeChar.getName() + " reset the calendar progress of everyone.");
				activeChar.sendMessage("Calendar progress of everyone has been reset.");
				showMenu(activeChar);
				break;
			}
			default:
			{
				showMenu(activeChar);
				break;
			}
		}
		
		return true;
	}
	
	// -------------------------------------------------------------------------
	// Pages.
	// -------------------------------------------------------------------------
	
	private static void showMenu(Player activeChar)
	{
		final int rewardsCount = AttendanceRewardData.getInstance().getRewardsCount();
		final Map<String, CalendarEntry> entries = loadEntries();
		int completed = 0;
		for (CalendarEntry entry : entries.values())
		{
			if (entry.getIndex() >= rewardsCount)
			{
				completed++;
			}
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setFile(activeChar, HTM_MENU);
		html.replace("%ENABLED%", yesNo(AttendanceRewardsConfig.ENABLE_ATTENDANCE_REWARDS));
		html.replace("%MODE%", AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT ? "Per Account" : "Per Character");
		html.replace("%PREMIUM%", yesNo(AttendanceRewardsConfig.PREMIUM_ONLY_ATTENDANCE_REWARDS));
		html.replace("%REAL_DAYS%", AttendanceRewardsConfig.ATTENDANCE_REWARDS_MATCH_REAL_DAYS ? "Yes (cycle starts day " + AttendanceRewardsConfig.ATTENDANCE_CYCLE_START_DAY + ")" : "No");
		html.replace("%LOOP%", yesNo(AttendanceRewardsConfig.ATTENDANCE_REWARDS_LOOP));
		html.replace("%DELAY%", String.valueOf(AttendanceRewardsConfig.ATTENDANCE_REWARD_DELAY));
		html.replace("%REWARDS%", String.valueOf(rewardsCount));
		html.replace("%TRACKED%", String.valueOf(entries.size()));
		html.replace("%COMPLETED%", String.valueOf(completed));
		activeChar.sendPacket(html);
	}
	
	private static void showList(Player activeChar, int requestedPage, String sort, String filter)
	{
		final int rewardsCount = AttendanceRewardData.getInstance().getRewardsCount();
		final String filterLower = filter.toLowerCase();
		
		// Apply the name filter.
		final List<CalendarEntry> entries = new ArrayList<>();
		for (CalendarEntry entry : loadEntries().values())
		{
			if (filterLower.isEmpty() || entry.getName().toLowerCase().contains(filterLower))
			{
				entries.add(entry);
			}
		}
		
		// Sort by the chosen column.
		final String column = getSortColumn(sort);
		final boolean descending = sort.endsWith(SORT_DESCENDING);
		entries.sort((first, second) -> compareEntries(first, second, column, descending));
		
		final int total = entries.size();
		final int pageCount = Math.max(1, ((total + PAGE_SIZE) - 1) / PAGE_SIZE);
		final int page = Math.min(Math.max(requestedPage, 1), pageCount);
		final int start = (page - 1) * PAGE_SIZE;
		final int end = Math.min(start + PAGE_SIZE, total);
		final long now = System.currentTimeMillis();
		
		final StringBuilder rows = new StringBuilder();
		if (total == 0)
		{
			rows.append("<tr><td><font color=\"FF0000\">No calendar progress found.</font></td></tr>");
		}
		
		for (int i = start; i < end; i++)
		{
			final CalendarEntry entry = entries.get(i);
			final int index = entry.getIndex();
			final String progressColor = index >= rewardsCount ? "00FF00" : "FFFFFF";
			rows.append("<tr>");
			rows.append("<td width=66><a action=\"bypass -h admin_calendar_info ").append(entry.getKey()).append(" ").append(page).append(" ").append(sort).append(" ").append(filter).append("\"><font color=\"LEVEL\">").append(entry.getName()).append("</font></a></td>");
			rows.append("<td width=72>").append(getLastOnline(entry, now)).append("</td>");
			rows.append("<td width=50>").append(entry.isOnline() ? "<font color=\"00FF00\">Online</font>" : "<font color=\"808080\">Offline</font>").append("</td>");
			rows.append("<td width=40><font color=\"").append(progressColor).append("\">").append(index).append(" / ").append(rewardsCount).append("</font></td>");
			rows.append("</tr>");
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setFile(activeChar, HTM_LIST);
		html.replace("%NAME_HEADER%", getHeader(AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT ? "Account" : "Character", SORT_NAME, false, sort, filter));
		html.replace("%SEEN_HEADER%", getHeader("Last Online", SORT_SEEN, true, sort, filter));
		html.replace("%STATUS_HEADER%", getHeader("Status", SORT_STATUS, true, sort, filter));
		html.replace("%DAYS_HEADER%", getHeader("Days", SORT_DAYS, true, sort, filter));
		html.replace("%TOTAL%", String.valueOf(total));
		html.replace("%ROWS%", rows.toString());
		html.replace("%PREV_PAGE%", String.valueOf(Math.max(page - 1, 1)));
		html.replace("%NEXT_PAGE%", String.valueOf(Math.min(page + 1, pageCount)));
		html.replace("%PAGE%", String.valueOf(page));
		html.replace("%PAGE_COUNT%", String.valueOf(pageCount));
		html.replace("%SORT%", sort);
		html.replace("%FILTER%", filter);
		activeChar.sendPacket(html);
	}
	
	private static void showInfo(Player activeChar, String key, int page, String sort, String filter)
	{
		final CalendarEntry entry = loadEntries().get(key);
		if (entry == null)
		{
			activeChar.sendMessage("No calendar progress found for " + key + ".");
			showList(activeChar, page, sort, filter);
			return;
		}
		
		final boolean shareAccount = AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT;
		final List<AttendanceItemHolder> rewards = AttendanceRewardData.getInstance().getRewards();
		final int rewardsCount = rewards.size();
		final int index = entry.getIndex();
		final long date = entry.getDate();
		
		// Reward checklist, one row per day.
		final StringBuilder checklist = new StringBuilder();
		for (int day = 1; day <= rewardsCount; day++)
		{
			final AttendanceItemHolder reward = rewards.get(day - 1);
			final String itemColor = reward.getHighlight() > 0 ? "LEVEL" : "FFFFFF";
			checklist.append("<tr>");
			checklist.append("<td width=30><font color=\"808080\">").append(day).append("</font></td>");
			checklist.append("<td width=160><font color=\"").append(itemColor).append("\">").append(ItemData.getInstance().getTemplate(reward.getItemId()).getName()).append(" x").append(reward.getItemCount()).append("</font></td>");
			checklist.append("<td width=50>").append(day <= index ? "<font color=\"00FF00\">Claimed</font>" : "<font color=\"808080\">-</font>").append("</td>");
			checklist.append("</tr>");
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage();
		html.setFile(activeChar, HTM_INFO);
		html.replace("%NAME%", entry.getName());
		html.replace("%OWNER_LABEL%", shareAccount ? "Characters" : "Account");
		html.replace("%OWNER%", shareAccount ? getAccountCharacters(key) : entry.getAccount());
		html.replace("%ONLINE%", entry.isOnline() ? "<font color=\"00FF00\">Online</font>" : "<font color=\"808080\">Offline</font>");
		html.replace("%PROGRESS%", index + " / " + rewardsCount);
		html.replace("%DATE_LABEL%", AttendanceRewardsConfig.ATTENDANCE_REWARDS_MATCH_REAL_DAYS ? "Last Claim" : "Next Claim");
		html.replace("%DATE%", date > 0 ? TimeUtil.formatDate(new Date(date), DATE_FORMAT) : "-");
		html.replace("%STATUS%", getStatus(index, date, rewardsCount));
		html.replace("%CHECKLIST%", checklist.toString());
		html.replace("%KEY%", key);
		html.replace("%PAGE%", String.valueOf(page));
		html.replace("%SORT%", sort);
		html.replace("%FILTER%", filter);
		activeChar.sendPacket(html);
	}
	
	/**
	 * Describes how long ago the entry was last online, in whole days.
	 * @param entry the progress entry
	 * @param now the current time
	 * @return the last online text
	 */
	private static String getLastOnline(CalendarEntry entry, long now)
	{
		if (entry.isOnline())
		{
			return "<font color=\"00FF00\">Now</font>";
		}
		
		final long lastAccess = entry.getLastAccess();
		if (lastAccess <= 0)
		{
			return "<font color=\"808080\">-</font>";
		}
		
		final long days = TimeUnit.MILLISECONDS.toDays(now - lastAccess);
		if (days < 1)
		{
			return "<font color=\"FFFFFF\">Today</font>";
		}
		
		return "<font color=\"FFFFFF\">" + days + (days == 1 ? " day" : " days") + "</font>";
	}
	
	/**
	 * Builds a sortable column header, the active one is highlighted and shows its direction.<br>
	 * A click on another column sorts it in its natural direction, a click on the active one flips it.
	 * @param label the header text
	 * @param column the sort column of this header
	 * @param naturalDescending {@code true} if the first click sorts this column descending
	 * @param sort the current sort
	 * @param filter the current name filter
	 * @return the header link
	 */
	private static String getHeader(String label, String column, boolean naturalDescending, String sort, String filter)
	{
		final boolean active = column.equals(getSortColumn(sort));
		final boolean descending = sort.endsWith(SORT_DESCENDING);
		return "<a action=\"bypass -h admin_calendar_list 1 " + column + ((active ? !descending : naturalDescending) ? SORT_DESCENDING : "") + " " + filter + "\"><font color=\"" + (active ? "LEVEL" : "808080") + "\">" + label + (active ? (descending ? " v" : " ^") : "") + "</font></a>";
	}
	
	// -------------------------------------------------------------------------
	// Data.
	// -------------------------------------------------------------------------
	
	/**
	 * Loads the calendar progress of every character or account, following the share account config.<br>
	 * Online players hold the live values, their database rows can lag behind an async save.
	 * @return the progress entries mapped by character id or account name
	 */
	private static Map<String, CalendarEntry> loadEntries()
	{
		final boolean shareAccount = AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT;
		final Map<String, CalendarEntry> entries = new HashMap<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(shareAccount ? SELECT_ACCOUNTS : SELECT_CHARACTERS))
		{
			ps.setString(1, PlayerVariables.ATTENDANCE_INDEX);
			ps.setString(2, PlayerVariables.ATTENDANCE_DATE);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					final String key = rs.getString("entry_key");
					CalendarEntry entry = entries.get(key);
					if (entry == null)
					{
						entry = new CalendarEntry(key, rs.getString("entry_name"), rs.getString("account_name"), rs.getLong("last_access"));
						entries.put(key, entry);
					}
					
					entry.setValue(rs.getString("var"), rs.getString("val"));
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "AdminCalendar: Could not load calendar progress: " + e.getMessage(), e);
		}
		
		for (Player player : World.getPlayers())
		{
			final String accountName = player.getAccountName();
			final String key = shareAccount ? accountName : String.valueOf(player.getObjectId());
			final AbstractVariables variables = shareAccount ? player.getAccountVariables() : player.getVariables();
			if (!variables.hasVariable(PlayerVariables.ATTENDANCE_INDEX) && !variables.hasVariable(PlayerVariables.ATTENDANCE_DATE))
			{
				entries.remove(key);
				continue;
			}
			
			final CalendarEntry entry = new CalendarEntry(key, shareAccount ? key : player.getName(), accountName, System.currentTimeMillis());
			entry.setOnline(variables);
			entries.put(key, entry);
		}
		
		return entries;
	}
	
	/**
	 * Deletes the calendar progress of one character id or account name, or of everyone when the key is {@code null}.<br>
	 * The database rows go first, then the cached variables of the online players, the same order the daily reset uses.
	 * @param key the character id or account name, {@code null} for everyone
	 */
	private static void resetProgress(String key)
	{
		final boolean shareAccount = AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT;
		final String query;
		if (shareAccount)
		{
			query = key == null ? DELETE_ACCOUNTS : DELETE_ACCOUNTS + " AND account_name = ?";
		}
		else
		{
			query = key == null ? DELETE_CHARACTERS : DELETE_CHARACTERS + " AND charId = ?";
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(query))
		{
			ps.setString(1, PlayerVariables.ATTENDANCE_INDEX);
			ps.setString(2, PlayerVariables.ATTENDANCE_DATE);
			ps.setString(3, PlayerVariables.ATTENDANCE_LOOP_RESET);
			if (key != null)
			{
				ps.setString(4, key);
			}
			
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "AdminCalendar: Could not reset calendar progress: " + e.getMessage(), e);
		}
		
		for (Player player : World.getPlayers())
		{
			if ((key != null) && !key.equals(shareAccount ? player.getAccountName() : String.valueOf(player.getObjectId())))
			{
				continue;
			}
			
			if (shareAccount)
			{
				final AccountVariables accountVariables = player.getAccountVariables();
				removeProgress(accountVariables);
				accountVariables.storeMe();
			}
			else
			{
				final PlayerVariables playerVariables = player.getVariables();
				removeProgress(playerVariables);
				playerVariables.storeMe();
			}
		}
	}
	
	private static void removeProgress(AbstractVariables variables)
	{
		variables.remove(PlayerVariables.ATTENDANCE_INDEX);
		variables.remove(PlayerVariables.ATTENDANCE_DATE);
		variables.remove(PlayerVariables.ATTENDANCE_LOOP_RESET);
	}
	
	private static String getAccountCharacters(String accountName)
	{
		final List<String> names = new ArrayList<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(SELECT_ACCOUNT_CHARACTERS))
		{
			ps.setString(1, accountName);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					names.add(rs.getString("char_name"));
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "AdminCalendar: Could not load the characters of " + accountName + ": " + e.getMessage(), e);
		}
		
		return names.isEmpty() ? "-" : String.join(", ", names);
	}
	
	/**
	 * Describes what the entry can claim next, mirroring the checks of {@code Attendance}.<br>
	 * Normal mode stores the next claim time, real days mode stores the last claim time.
	 * @param index the number of claimed days
	 * @param date the stored claim time
	 * @param rewardsCount the number of reward days
	 * @return the status text
	 */
	private static String getStatus(int index, long date, int rewardsCount)
	{
		if (AttendanceRewardsConfig.ATTENDANCE_REWARDS_MATCH_REAL_DAYS)
		{
			// This month's cycle start day at 00:00, or last month's when today is before it.
			final Calendar cycleStart = Calendar.getInstance();
			cycleStart.set(Calendar.DAY_OF_MONTH, AttendanceRewardsConfig.ATTENDANCE_CYCLE_START_DAY);
			cycleStart.set(Calendar.HOUR_OF_DAY, 0);
			cycleStart.set(Calendar.MINUTE, 0);
			cycleStart.set(Calendar.SECOND, 0);
			cycleStart.set(Calendar.MILLISECOND, 0);
			if (cycleStart.after(Calendar.getInstance()))
			{
				cycleStart.add(Calendar.MONTH, -1);
			}
			
			if (date < cycleStart.getTimeInMillis())
			{
				return "<font color=\"FF0000\">Cycle ended, resets on next login.</font>";
			}
		}
		
		if (index >= rewardsCount)
		{
			return AttendanceRewardsConfig.ATTENDANCE_REWARDS_LOOP ? "<font color=\"00FF00\">All claimed, loops on next reset.</font>" : "<font color=\"00FF00\">All rewards claimed.</font>";
		}
		
		if (AttendanceRewardsConfig.ATTENDANCE_REWARDS_MATCH_REAL_DAYS)
		{
			final Calendar todayMidnight = Calendar.getInstance();
			todayMidnight.set(Calendar.HOUR_OF_DAY, 0);
			todayMidnight.set(Calendar.MINUTE, 0);
			todayMidnight.set(Calendar.SECOND, 0);
			todayMidnight.set(Calendar.MILLISECOND, 0);
			if (date >= todayMidnight.getTimeInMillis())
			{
				return "Claimed today, day " + (index + 1) + " tomorrow.";
			}
			
			return "<font color=\"LEVEL\">Day " + (index + 1) + " claimable today.</font>";
		}
		
		if (date > System.currentTimeMillis())
		{
			return "Day " + (index + 1) + " after the next reset.";
		}
		
		return "<font color=\"LEVEL\">Day " + (index + 1) + " claimable now.</font>";
	}
	
	// -------------------------------------------------------------------------
	// Helpers.
	// -------------------------------------------------------------------------
	
	private static int parsePage(String[] args, int position)
	{
		if (args.length <= position)
		{
			return 1;
		}
		
		try
		{
			return Integer.parseInt(args[position]);
		}
		catch (NumberFormatException e)
		{
			return 1;
		}
	}
	
	/**
	 * Accepts a sort column, optionally followed by the descending suffix, anything else sorts by name.
	 * @param args the command arguments
	 * @param position the position of the sort argument
	 * @return the sort
	 */
	private static String parseSort(String[] args, int position)
	{
		if (args.length <= position)
		{
			return SORT_NAME;
		}
		
		final String sort = args[position];
		switch (getSortColumn(sort))
		{
			case SORT_NAME:
			case SORT_SEEN:
			case SORT_STATUS:
			case SORT_DAYS:
			{
				return sort;
			}
			default:
			{
				return SORT_NAME;
			}
		}
	}
	
	private static String getSortColumn(String sort)
	{
		return sort.endsWith(SORT_DESCENDING) ? sort.substring(0, sort.length() - SORT_DESCENDING.length()) : sort;
	}
	
	/**
	 * Orders two entries by the sort column, equal values keep the names A to Z.
	 * @param first the first entry
	 * @param second the second entry
	 * @param column the sort column
	 * @param descending {@code true} to reverse the column order
	 * @return the comparison result
	 */
	private static int compareEntries(CalendarEntry first, CalendarEntry second, String column, boolean descending)
	{
		final int nameOrder = first.getName().compareToIgnoreCase(second.getName());
		final int columnOrder;
		switch (column)
		{
			case SORT_SEEN:
			{
				// An older last access means more days offline.
				columnOrder = Long.compare(second.getLastAccess(), first.getLastAccess());
				break;
			}
			case SORT_STATUS:
			{
				columnOrder = Boolean.compare(first.isOnline(), second.isOnline());
				break;
			}
			case SORT_DAYS:
			{
				columnOrder = Integer.compare(first.getIndex(), second.getIndex());
				break;
			}
			default:
			{
				columnOrder = nameOrder;
				break;
			}
		}
		
		final int result = descending ? -columnOrder : columnOrder;
		return result != 0 ? result : nameOrder;
	}
	
	/**
	 * Character ids go straight into a query, account names are compared as text.
	 * @param key the character id or account name
	 * @return {@code true} if the key fits the current share account mode
	 */
	private static boolean isValidKey(String key)
	{
		if (key.isEmpty())
		{
			return false;
		}
		
		if (AttendanceRewardsConfig.ATTENDANCE_REWARDS_SHARE_ACCOUNT)
		{
			return true;
		}
		
		try
		{
			Integer.parseInt(key);
			return true;
		}
		catch (NumberFormatException e)
		{
			return false;
		}
	}
	
	private static String yesNo(boolean value)
	{
		return value ? "<font color=\"00FF00\">Yes</font>" : "<font color=\"FF0000\">No</font>";
	}
	
	@Override
	public String[] getCommandList()
	{
		return ADMIN_COMMANDS;
	}
	
	/**
	 * Calendar progress of one character or account.
	 */
	private static class CalendarEntry
	{
		private final String _key;
		private final String _name;
		private final String _account;
		private final long _lastAccess;
		private boolean _online;
		private int _index;
		private long _date;
		
		public CalendarEntry(String key, String name, String account, long lastAccess)
		{
			_key = key;
			_name = name;
			_account = account;
			_lastAccess = lastAccess;
		}
		
		public void setValue(String variable, String value)
		{
			try
			{
				if (PlayerVariables.ATTENDANCE_INDEX.equals(variable))
				{
					_index = Integer.parseInt(value);
				}
				else if (PlayerVariables.ATTENDANCE_DATE.equals(variable))
				{
					_date = Long.parseLong(value);
				}
			}
			catch (NumberFormatException e)
			{
				// A broken value reads as no progress.
			}
		}
		
		public void setOnline(StatSet variables)
		{
			_online = true;
			_index = variables.getInt(PlayerVariables.ATTENDANCE_INDEX, 0);
			_date = variables.getLong(PlayerVariables.ATTENDANCE_DATE, 0);
		}
		
		public String getKey()
		{
			return _key;
		}
		
		public String getName()
		{
			return _name;
		}
		
		public String getAccount()
		{
			return _account;
		}
		
		public long getLastAccess()
		{
			return _lastAccess;
		}
		
		public boolean isOnline()
		{
			return _online;
		}
		
		public int getIndex()
		{
			return _index;
		}
		
		public long getDate()
		{
			return _date;
		}
	}
}
