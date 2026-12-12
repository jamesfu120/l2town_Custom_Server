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
package org.l2jmobius.gameserver.managers;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.commons.util.StringUtil;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.ServerConfig;
import org.l2jmobius.gameserver.config.custom.CaptchaConfig;
import org.l2jmobius.gameserver.data.xml.AdminData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.captcha.Captcha;
import org.l2jmobius.gameserver.mechanics.captcha.ImageData;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureKilled;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.punishment.PunishmentAffect;
import org.l2jmobius.gameserver.mechanics.punishment.PunishmentTask;
import org.l2jmobius.gameserver.mechanics.punishment.PunishmentType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.network.Disconnection;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.CreatureSay;
import org.l2jmobius.gameserver.network.serverpackets.LeaveWorld;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.PledgeCrest;
import org.l2jmobius.gameserver.util.MathUtil;

/**
 * Manages the generation and validation of {@code Captcha} challenges for players.<br>
 * It handles requests to display images and verifies user responses to prevent automated bot activity.
 * @author Skache
 */
public class CaptchaManager
{
	private static final Logger LOGGER = Logger.getLogger(CaptchaManager.class.getName());
	
	private static final Map<Integer, Integer> JAIL_COUNT = new ConcurrentHashMap<>();
	private static final Map<Integer, Integer> RETRIES = new ConcurrentHashMap<>();
	private static final Map<Integer, Long> LAST_JAIL_TIME = new ConcurrentHashMap<>();
	private static final int MAX_JAIL_TIME = 24 * 60; // Maximum (double) jail time in minutes (24 hours).
	
	private static final Map<Integer, Integer> MONSTER_COUNTER = new ConcurrentHashMap<>();
	private static final Map<Integer, Long> LAST_KILL_TIME = new ConcurrentHashMap<>();
	private static final Map<Integer, Future<?>> BEGIN_VALIDATION = new ConcurrentHashMap<>();
	private static final Map<Integer, CaptchaChallenge> VALIDATION = new ConcurrentHashMap<>();
	private static final int WINDOW_DELAY = 3; // Delay used to generate new window if previous have been closed.
	private static final AtomicInteger USED_ID = new AtomicInteger();
	
	protected static Map<Integer, ImageData> IMAGES;
	
	private final Consumer<OnCreatureKilled> _onCreatureKilled = event -> updateCounter(event.getAttacker(), event.getTarget());
	
	/**
	 * Holds the captcha a character is currently being asked to solve.
	 */
	private static class CaptchaChallenge
	{
		protected final ImageData image;
		protected boolean firstWindow = true;
		
		protected CaptchaChallenge(ImageData captchaImage)
		{
			image = captchaImage;
		}
	}
	
	/**
	 * Initializes the {@code CaptchaManager} if captchas are enabled.<br>
	 * This constructor loads images and registers necessary event listeners.
	 */
	protected CaptchaManager()
	{
		if (CaptchaConfig.ENABLE_CAPTCHA)
		{
			IMAGES = Captcha.getInstance().createImageList();
			Containers.Players().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_CREATURE_KILLED, _onCreatureKilled, this));
			LOGGER.info(getClass().getSimpleName() + ": Enabled.");
		}
	}
	
	/**
	 * Updates the kill counter for a player after defeating a monster.<br>
	 * This method checks if the player should be prompted with a captcha based on their kill count.<br>
	 * It ignores kills made during auto-play or by players already in validation.
	 * @param player The {@code Creature} instance of the player who performed the action.
	 * @param monster The {@code Creature} instance of the monster that was killed.
	 */
	public void updateCounter(Creature player, Creature monster)
	{
		if (!CaptchaConfig.ENABLE_CAPTCHA)
		{
			return;
		}
		
		if (!(player instanceof Player) || !(monster instanceof Monster))
		{
			return;
		}
		
		// Check if auto-play is enabled and player is auto-playing.
		final Player killer = player.asPlayer();
		if (GeneralConfig.ENABLE_AUTO_PLAY && killer.isAutoPlaying())
		{
			return; // Don't count kills when auto-play is enabled.
		}
		
		final int objectId = killer.getObjectId();
		if (VALIDATION.get(objectId) != null)
		{
			return;
		}
		
		if (CaptchaConfig.KILL_COUNTER_RESET)
		{
			final long currentTime = System.currentTimeMillis();
			final long previousKillTime = LAST_KILL_TIME.getOrDefault(objectId, currentTime);
			if ((currentTime - previousKillTime) > CaptchaConfig.KILL_COUNTER_RESET_TIME)
			{
				MONSTER_COUNTER.put(objectId, 0);
			}
			
			LAST_KILL_TIME.put(objectId, currentTime);
		}
		
		int count = 1;
		final Integer currentMonsterCount = MONSTER_COUNTER.get(objectId);
		if (currentMonsterCount != null)
		{
			count = currentMonsterCount + 1;
		}
		
		final int next = Rnd.get(CaptchaConfig.KILL_COUNTER_RANDOMIZATION);
		if ((CaptchaConfig.KILL_COUNTER + next) < count)
		{
			validationTasks(killer);
			MONSTER_COUNTER.remove(objectId);
		}
		else
		{
			MONSTER_COUNTER.put(objectId, count);
		}
	}
	
	/**
	 * Prepares the bot protection window for a player.<br>
	 * This method initializes the retry counter and sends an HTML message to the client.<br>
	 * The message warns the user about potential cheating software detection.
	 * @param player The {@code Player} object to receive the notification.
	 */
	public void preValidationWindow(Player player)
	{
		final NpcHtmlMessage html = new NpcHtmlMessage(1);
		final StringBuilder sb = new StringBuilder();
		StringUtil.append(sb, "<html>");
		StringUtil.append(sb, "<title>Bot Protection</title>");
		StringUtil.append(sb, "<body><center><br><br><img src=\"L2UI_CH3.herotower_deco\" width=\"256\" height=\"32\">");
		StringUtil.append(sb, "<br><br><font color=\"a2a0a2\">If such window appears it means server suspect,<br1>that you may using cheating software.</font>");
		StringUtil.append(sb, "<br><br><font color=\"b09979\">If given answer results are incorrect or no action is made server is going to punish character instantly.</font>");
		StringUtil.append(sb, "<br><br><button value=\"CONTINUE\" action=\"bypass report_continue\" width=\"100\" height=\"27\" back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\">");
		StringUtil.append(sb, "</center></body>");
		StringUtil.append(sb, "</html>");
		html.setHtml(sb.toString());
		player.sendPacket(html);
	}
	
	/**
	 * Sends a captcha verification window to the player.<br>
	 * This method generates an HTML message containing a unique image and an input field.<br>
	 * It also plays a horror sound effect for the player.
	 * @param player The {@code Player} who needs to complete the captcha.
	 */
	private static void validationWindow(Player player)
	{
		final CaptchaChallenge challenge = VALIDATION.get(player.getObjectId());
		final NpcHtmlMessage html = new NpcHtmlMessage(1);
		final StringBuilder sb = new StringBuilder();
		StringUtil.append(sb, "<html>");
		StringUtil.append(sb, "<title>Bot Protection</title>");
		StringUtil.append(sb, "<body><center><br><br><img src=\"L2UI_CH3.herotower_deco\" width=\"256\" height=\"32\">");
		StringUtil.append(sb, "<br><br><font color=\"a2a0a2\">in order to prove you are a human being<br1>you've to</font> <font color=\"b09979\">enter the code from picture:</font>");
		
		// Generated main pattern.
		StringUtil.append(sb, "<br><br><img src=\"Crest.pledge_crest_" + ServerConfig.SERVER_ID + "_" + challenge.image.captchaID + "\" width=256 height=64></td></tr>");
		StringUtil.append(sb, "<br>");
		StringUtil.append(sb, "<br><br><edit var=\"answer\" width=110>");
		StringUtil.append(sb, "<br><button value=\"Confirm\" action=\"bypass -h report_ $answer\" width=\"100\" height=\"27\" back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"><br/>");
		StringUtil.append(sb, "</center></body>");
		StringUtil.append(sb, "</html>");
		
		html.setHtml(sb.toString());
		player.sendPacket(html);
		QuestSound soundToPlay = QuestSound.SKILLSOUND_HORROR_1;
		player.sendPacket(soundToPlay.getPacket());
	}
	
	/**
	 * Displays a notification window to the player regarding bot protection.<br>
	 * This occurs when a character fails to pass through the prevention system.<br>
	 * The message informs the user that they will be moved to the nearest town.
	 * @param player The {@code Player} who needs to see the punishment notice.
	 */
	public void punishmentWindow(Player player)
	{
		final NpcHtmlMessage html = new NpcHtmlMessage(1);
		final StringBuilder sb = new StringBuilder();
		StringUtil.append(sb, "<html>");
		StringUtil.append(sb, "<title>Bot Protection</title>");
		StringUtil.append(sb, "<body><center><br><br><img src=\"L2UI_CH3.herotower_deco\" width=\"256\" height=\"32\">");
		StringUtil.append(sb, "<br><br><font color=\"a2a0a2\">If such window appears, it means character haven't passed through prevention system.");
		StringUtil.append(sb, "<br><br><font color=\"b09979\">In such case character get moved to nearest town.</font>");
		StringUtil.append(sb, "</center></body>");
		StringUtil.append(sb, "</html>");
		html.setHtml(sb.toString());
		player.sendPacket(html);
	}
	
	/**
	 * This method initiates the captcha validation process for a {@code Player}.<br>
	 * It generates a new captcha and sends it to the client as a packet.<br>
	 * The method also schedules tasks to monitor the validation progress.
	 * @param player The {@code Player} who needs to complete the validation task.
	 */
	public void validationTasks(Player player)
	{
		if ((IMAGES == null) || IMAGES.isEmpty())
		{
			LOGGER.warning(getClass().getSimpleName() + ": Captcha images are not loaded, cannot validate " + player + "!");
			return;
		}
		
		final ImageData image = IMAGES.get(nextImageIndex());
		if (image == null)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Could not pick a captcha image for " + player + "!");
			return;
		}
		
		player.sendPacket(new PledgeCrest(image.captchaID, image.ddsData));
		
		final int objectId = player.getObjectId();
		VALIDATION.put(objectId, new CaptchaChallenge(image));
		RETRIES.put(objectId, 0);
		
		final Future<?> newTask = ThreadPool.schedule(new ReportCheckTask(player), CaptchaConfig.VALIDATION_TIME * 1000);
		ThreadPool.schedule(new Countdown(player, CaptchaConfig.VALIDATION_TIME), 0);
		BEGIN_VALIDATION.put(objectId, newTask);
	}
	
	/**
	 * Picks the index of the next captcha image to be used.<br>
	 * The counter wraps around the image list, so it can never point outside of it.<br>
	 * Once the last image of the list has been handed out, a new list is generated.
	 * @return The index of the next image inside {@code IMAGES}.
	 */
	private static int nextImageIndex()
	{
		final int size = IMAGES.size();
		final int index = USED_ID.getAndIncrement() % size;
		if (index == (size - 1))
		{
			USED_ID.set(0);
			ThreadPool.schedule(() -> IMAGES = Captcha.getInstance().createImageList(), 100);
		}
		
		return index;
	}
	
	/**
	 * Cancels and forgets the pending validation timer of a character, if there is one.
	 * @param objectId The object id of the character.
	 */
	private static void cancelValidationTask(int objectId)
	{
		final Future<?> task = BEGIN_VALIDATION.remove(objectId);
		if (task != null)
		{
			task.cancel(true);
		}
	}
	
	/**
	 * Applies a punishment to a {@code Player} based on the server configuration.<br>
	 * This method handles teleporting, kicking, jailing, or banning the player.<br>
	 * It also cleans up any active validation tasks for the character.
	 * @param player The {@code Player} instance to be punished.
	 */
	protected void banPunishment(Player player)
	{
		final int objectId = player.getObjectId();
		VALIDATION.remove(objectId);
		RETRIES.remove(objectId);
		cancelValidationTask(objectId);
		
		final boolean online = player.isOnline();
		if (online)
		{
			player.sendMessage("Unfortunately, code doesn't match.");
		}
		
		// TELEPORT = move character to the closest village.
		// KICK = kick characters from the server.
		// JAIL = put character to jail.
		// BAN = ban character from the server.
		switch (CaptchaConfig.PUNISHMENT)
		{
			case TELEPORT:
			{
				// Teleporting only makes sense while the character is in the world.
				if (!online)
				{
					break;
				}
				
				player.stopMove(null);
				player.teleToLocation(TeleportWhereType.TOWN);
				punishmentWindow(player);
				QuestSound soundForTeleport = QuestSound.ITEMSOUND_QUEST_GIVEUP;
				player.sendPacket(soundForTeleport.getPacket());
				AdminData.getInstance().broadcastToGMs(new CreatureSay(null, ChatType.ALLIANCE, "Punishment", player.getName() + " has been teleported."));
				PacketLogger.warning(player + "[TELEPORT] Wrong Captcha maybe boting?");
				break;
			}
			case KICK:
			{
				// Kicking only makes sense while the character is in the world.
				if (!online)
				{
					break;
				}
				
				Disconnection.of(player).storeAndDeleteWith(LeaveWorld.STATIC_PACKET);
				AdminData.getInstance().broadcastToGMs(new CreatureSay(null, ChatType.ALLIANCE, "Punishment", player.getName() + " has been kicked."));
				PacketLogger.warning(player + "[KICK] Wrong Captcha maybe boting?");
				break;
			}
			case JAIL:
			{
				applyJailPunishment(player);
				if (online)
				{
					QuestSound soundForJail = QuestSound.ETCSOUND_ELROKI_SONG_FULL;
					player.sendPacket(soundForJail.getPacket());
				}
				
				AdminData.getInstance().broadcastToGMs(new CreatureSay(null, ChatType.ALLIANCE, "Punishment", player.getName() + " has been jailed."));
				PacketLogger.warning(player + "[JAIL] Wrong Captcha maybe boting?");
				break;
			}
			case BAN:
			{
				changeAccessLevel(player);
				AdminData.getInstance().broadcastToGMs(new CreatureSay(null, ChatType.ALLIANCE, "Punishment", player.getName() + " has been banned."));
				PacketLogger.warning(player + "[BAN] Wrong Captcha maybe boting?");
				break;
			}
		}
	}
	
	/**
	 * Retrieves the current number of times a {@code Player} has been jailed.<br>
	 * It returns {@code 0} if the player is not in the records.
	 * @param player The {@code Player} to check.
	 * @return The total jail count for the specified player.
	 */
	private int getPlayerJailCount(Player player)
	{
		return JAIL_COUNT.getOrDefault(player.getObjectId(), 0);
	}
	
	/**
	 * Increases the jail count for a specific player.<br>
	 * This method updates the {@code JAIL_COUNT} map by adding 1 to the current value.
	 * @param player The {@code Player} whose jail count will be updated.
	 */
	private void incrementPlayerJailCount(Player player)
	{
		JAIL_COUNT.put(player.getObjectId(), getPlayerJailCount(player) + 1);
	}
	
	/**
	 * Applies a jail punishment to an online {@code Player}.<br>
	 * It calculates the duration based on {@code CaptchaConfig} settings.<br>
	 * The method handles potential time multipliers for repeat offenses.<br>
	 * It creates and starts a {@code PunishmentTask} via {@code PunishmentManager}.
	 * @param player The {@code Player} to be punished.
	 */
	private void applyJailPunishment(Player player)
	{
		final long currentTime = System.currentTimeMillis();
		final int objectId = player.getObjectId();
		int jailTime;
		
		if (CaptchaConfig.DOUBLE_JAIL_TIME)
		{
			final long lastJailTime = LAST_JAIL_TIME.getOrDefault(objectId, 0L);
			
			// Use multiplier if enabled.
			if ((currentTime - lastJailTime) >= TimeUnit.HOURS.toMillis(24))
			{
				// The character stayed out of trouble for a full day, so the record starts over.
				JAIL_COUNT.remove(objectId);
				jailTime = CaptchaConfig.JAIL_TIME; // Initial jail time from CaptchaConfig.
			}
			else
			{
				// Double the previous jail time, capped at maximum jail time.
				jailTime = Math.min((int) MathUtil.pow(2, getPlayerJailCount(player)) * CaptchaConfig.JAIL_TIME, MAX_JAIL_TIME);
			}
			
			// Increment the jail count for the player.
			incrementPlayerJailCount(player);
			
			// Send a generic message to the player about the increased punishment next time with a delay.
			if (player.isOnline())
			{
				ThreadPool.schedule(() -> player.sendMessage("Warning: Your next jail time will be increased."), 2000);
			}
		}
		else
		{
			// If multiplier is disabled, use the initial jail time from CaptchaConfig.
			jailTime = CaptchaConfig.JAIL_TIME;
		}
		
		// Calculate punishment time.
		final long punishmentTime;
		if (jailTime == 0)
		{
			punishmentTime = 0;
		}
		else
		{
			punishmentTime = currentTime + TimeUnit.MINUTES.toMillis(jailTime);
		}
		
		// Create a PunishmentTask instance.
		// It is applied even while the character is offline, otherwise logging out would avoid the punishment.
		final PunishmentTask punishmentTask = new PunishmentTask(objectId, PunishmentAffect.CHARACTER, PunishmentType.JAIL, punishmentTime, "Bot Protection", "System");
		PunishmentManager.getInstance().startPunishment(punishmentTask);
		
		// Update the last jail time for the player if applicable.
		if (jailTime != 0)
		{
			LAST_JAIL_TIME.put(objectId, currentTime);
		}
	}
	
	/**
	 * Updates the access level for a specific player.<br>
	 * This method checks if the {@code Player} is online.<br>
	 * If online, it initiates a ban punishment via {@code PunishmentManager}.
	 * @param player The {@code Player} whose access level needs to be changed.
	 */
	private static void changeAccessLevel(Player player)
	{
		// It is applied even while the character is offline, otherwise logging out would avoid the punishment.
		final PunishmentTask punishmentTask = new PunishmentTask(player.getObjectId(), PunishmentAffect.CHARACTER, PunishmentType.BAN, 0, "Bot Protection", "System");
		PunishmentManager.getInstance().startPunishment(punishmentTask);
	}
	
	/**
	 * Checks if the player successfully entered the correct captcha code.<br>
	 * It handles both "continue" commands and specific text inputs.<br>
	 * If the input is wrong, it tracks retries and applies a ban if limits are exceeded.<br>
	 * Successful validation removes the player from the validation process.
	 * @param command The raw command string sent by the player.
	 * @param player The {@code Player} instance performing the action.
	 */
	public void analyseBypass(String command, Player player)
	{
		final int objectId = player.getObjectId();
		if (!VALIDATION.containsKey(objectId))
		{
			return;
		}
		
		final String params = command.substring(command.indexOf("_") + 1);
		if (params.startsWith("continue"))
		{
			validationWindow(player);
			VALIDATION.get(objectId).firstWindow = false;
			return;
		}
		
		final String answer = params.trim();
		if (answer.isEmpty())
		{
			// An empty box is not a wrong answer, so it must not cost an attempt.
			player.sendMessage("Please enter the code from the picture.");
			validationWindow(player);
			return;
		}
		
		final CaptchaChallenge challenge = VALIDATION.get(objectId);
		if (!answer.equalsIgnoreCase(challenge.image.captchaText))
		{
			int retries = RETRIES.getOrDefault(objectId, 0) + 1;
			RETRIES.put(objectId, retries);
			
			if (retries >= CaptchaConfig.CAPTCHA_ATTEMPTS)
			{
				banPunishment(player);
			}
			else
			{
				player.sendMessage("Incorrect code. You have " + (CaptchaConfig.CAPTCHA_ATTEMPTS - retries) + " more attempt(s) left.");
				validationWindow(player); // Provide another chance.
				
				// Play sound when doesn't match.
				player.sendPacket(QuestSound.ITEMSOUND_BROKEN_KEY.getPacket());
			}
		}
		else
		{
			player.sendMessage("Congratulations, code matches!");
			captchaSuccessfull(player);
			
			// Play sound when code matches.
			player.sendPacket(QuestSound.ITEMSOUND_SOW_SUCCESS.getPacket());
		}
	}
	
	private class Countdown implements Runnable
	{
		private final Player _player;
		private final int _time;
		
		public Countdown(Player player, int time)
		{
			_time = time;
			_player = player;
		}
		
		@Override
		public void run()
		{
			// Stop counting down once the character left or is no longer being validated.
			final CaptchaChallenge challenge = VALIDATION.get(_player.getObjectId());
			if ((challenge == null) || !_player.isOnline())
			{
				return;
			}
			
			if (challenge.firstWindow && ((_time % WINDOW_DELAY) == 0))
			{
				preValidationWindow(_player);
			}
			
			switch (_time)
			{
				case 300:
				case 240:
				case 180:
				case 120:
				case 60:
				{
					_player.sendMessage((_time / 60) + " minute(s) to enter the code.");
					break;
				}
				case 30:
				case 10:
				case 5:
				case 4:
				case 3:
				case 2:
				case 1:
				{
					_player.sendMessage(_time + " second(s) to enter the code!");
					break;
				}
			}
			
			if (_time > 1)
			{
				ThreadPool.schedule(new Countdown(_player, _time - 1), 1000);
			}
		}
	}
	
	/**
	 * This method is called when a player successfully completes a captcha.<br>
	 * It removes the validation entry for the {@code Player} from the internal map.
	 * @param player The {@code Player} who completed the captcha.
	 */
	public void captchaSuccessfull(Player player)
	{
		final int objectId = player.getObjectId();
		VALIDATION.remove(objectId);
		RETRIES.remove(objectId);
		cancelValidationTask(objectId);
	}
	
	/**
	 * Checks if the specified {@code Player} is currently in report mode.<br>
	 * This method verifies if there is an active validation entry for the player.<br>
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player is already in report mode, {@code false} otherwise.
	 */
	public boolean isAlredyInReportMode(Player player)
	{
		return VALIDATION.get(player.getObjectId()) != null;
	}
	
	private class ReportCheckTask implements Runnable
	{
		private final Player _player;
		
		public ReportCheckTask(Player player)
		{
			_player = player;
		}
		
		@Override
		public void run()
		{
			if (VALIDATION.get(_player.getObjectId()) != null)
			{
				banPunishment(_player);
			}
		}
	}
	
	/**
	 * Retrieves the singleton instance of {@code CaptchaManager}.<br>
	 * Use this method to access the global captcha manager.
	 * @return The active {@code CaptchaManager} instance.
	 */
	public static CaptchaManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final CaptchaManager INSTANCE = new CaptchaManager();
	}
}
