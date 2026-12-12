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
package org.l2jmobius.gameserver.mechanics.olympiad;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.config.custom.DualboxCheckConfig;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.AntiFeedManager;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMatchEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Handles the background execution of olympiad-related game logic.<br>
 * This class implements {@code Runnable} to process periodic tasks for the olympiad system.
 * @author ascharot, Mobius
 */
class OlympiadGameTask implements Runnable
{
	protected static final Logger _log = Logger.getLogger(OlympiadGameTask.class.getName());
	public OlympiadGame _game = null;
	protected static final long BATTLE_PERIOD = OlympiadConfig.OLYMPIAD_BATTLE; // 3 mins
	
	// Buffs
	private static final SkillHolder[] FIGHTER_BUFFS =
	{
		new SkillHolder(1086, 2), // Haste
		new SkillHolder(1204, 1), // Wind Walk
	};
	private static final SkillHolder[] MAGE_BUFFS =
	{
		new SkillHolder(1204, 2), // Wind Walk
	};
	
	private boolean _terminated = false;
	private boolean _started = false;
	
	/**
	 * Checks if the game task has finished.<br>
	 * It returns {@code true} if the task is terminated or aborted.
	 * @return {@code true} if the task is over, otherwise {@code false}.
	 */
	public boolean isTerminated()
	{
		return _terminated || _game._aborted;
	}
	
	/**
	 * Checks if the game task has started.
	 * @return {@code true} if the task is currently running, {@code false} otherwise.
	 */
	public boolean isStarted()
	{
		return _started;
	}
	
	/**
	 * Creates a new task for an {@code OlympiadGame}.<br>
	 * This constructor initializes the internal game reference.
	 * @param game The {@code OlympiadGame} instance to be managed by this task.
	 */
	public OlympiadGameTask(OlympiadGame game)
	{
		_game = game;
	}
	
	/**
	 * Checks if the current battle is still active.<br>
	 * It verifies that both players are connected and the game has not been aborted.
	 * @return {@code true} if the battle is ongoing, {@code false} otherwise.
	 */
	protected boolean checkBattleStatus()
	{
		final boolean pOneCrash = ((_game._playerOne == null) || _game._playerOneDisconnected);
		final boolean pTwoCrash = ((_game._playerTwo == null) || _game._playerTwoDisconnected);
		if (pOneCrash || pTwoCrash || _game._aborted)
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if either player has failed to meet the requirements for joining the game.<br>
	 * This method validates conditions such as being dead, having too much weight, or IP restrictions.<br>
	 * It updates the defaulted status for both players and sends appropriate messages.
	 * @return {@code true} if at least one player has defaulted, {@code false} otherwise.
	 */
	protected boolean checkDefaulted()
	{
		_game._playerOne = World.getPlayer(_game._playerOneID);
		_game._players.set(0, _game._playerOne);
		_game._playerTwo = World.getPlayer(_game._playerTwoID);
		_game._players.set(1, _game._playerTwo);
		
		for (int i = 0; i < 2; i++)
		{
			boolean defaulted = false;
			final Player player = _game._players.get(i);
			if (player != null)
			{
				player.setOlympiadGameId(_game._stadiumID);
			}
			
			final Player otherPlayer = _game._players.get(i ^ 1);
			SystemMessage sm = null;
			
			if (player == null)
			{
				defaulted = true;
			}
			else if (player.isDead())
			{
				sm = new SystemMessage(SystemMessageId.YOU_CANNOT_PARTICIPATE_IN_THE_OLYMPIAD_WHILE_DEAD);
				sm.addPcName(player);
				defaulted = true;
			}
			else if (player.isTeleporting())
			{
				sm = new SystemMessage(SystemMessageId.YOU_CANNOT_PARTICIPATE_IN_THE_OLYMPIAD_DURING_TELEPORT);
				defaulted = true;
			}
			else if (player.isSubClassActive())
			{
				sm = new SystemMessage(SystemMessageId.YOU_HAVE_CHANGED_FROM_YOUR_MAIN_CLASS_TO_A_SUBCLASS_AND_THEREFORE_ARE_REMOVED_FROM_THE_GRAND_OLYMPIAD_GAMES_WAITING_LIST);
				sm.addPcName(player);
				defaulted = true;
			}
			else if (player.isCursedWeaponEquipped())
			{
				sm = new SystemMessage(SystemMessageId.IF_YOU_POSSESS_S1_YOU_CANNOT_PARTICIPATE_IN_THE_OLYMPIAD);
				sm.addItemName(player.getCursedWeaponEquippedId());
				defaulted = true;
			}
			else if (((player.getInventoryLimit() * 0.8) <= player.getInventory().getSize()) || (player.getWeightPenalty() >= 3))
			{
				sm = new SystemMessage(SystemMessageId.YOU_CAN_T_JOIN_A_GRAND_OLYMPIAD_GAME_MATCH_WITH_THAT_MUCH_STUFF_ON_YOU_REDUCE_YOUR_WEIGHT_TO_BELOW_80_PERCENT_FULL_AND_REQUEST_TO_JOIN_AGAIN);
				sm.addPcName(player);
				defaulted = true;
			}
			else if ((DualboxCheckConfig.DUALBOX_CHECK_MAX_OLYMPIAD_PARTICIPANTS_PER_IP > 0) && !AntiFeedManager.getInstance().tryAddPlayer(AntiFeedManager.OLYMPIAD_ID, player, DualboxCheckConfig.DUALBOX_CHECK_MAX_OLYMPIAD_PARTICIPANTS_PER_IP))
			{
				final NpcHtmlMessage message = new NpcHtmlMessage(player.getLastHtmlActionOriginId());
				message.setFile(player, "data/html/mods/OlympiadIPRestriction.htm");
				message.replace("%max%", String.valueOf(AntiFeedManager.getInstance().getLimit(player, DualboxCheckConfig.DUALBOX_CHECK_MAX_OLYMPIAD_PARTICIPANTS_PER_IP)));
				player.sendPacket(message);
				defaulted = true;
			}
			
			if (defaulted)
			{
				if ((player != null) && (sm != null))
				{
					player.sendPacket(sm);
				}
				
				if (otherPlayer != null)
				{
					otherPlayer.sendPacket(SystemMessageId.YOUR_OPPONENT_DOES_NOT_MEET_THE_REQUIREMENTS_TO_DO_BATTLE_THE_MATCH_HAS_BEEN_CANCELLED);
				}
				
				if (i == 0)
				{
					_game._playerOneDefaulted = true;
				}
				else
				{
					_game._playerTwoDefaulted = true;
				}
			}
		}
		
		return _game._playerOneDefaulted || _game._playerTwoDefaulted;
	}
	
	@Override
	public void run()
	{
		_started = true;
		if (_game != null)
		{
			if ((_game._playerOne == null) || (_game._playerTwo == null))
			{
				return;
			}
			
			if (teleportCountdown())
			{
				runGame();
			}
			
			_game.validateWinner();
			_game.PlayersStatusBack();
			_game.cleanEffects();
			
			if (_game._gamestarted)
			{
				_game._gamestarted = false;
				try
				{
					_game.portPlayersBack();
				}
				catch (Exception e)
				{
					_log.log(Level.WARNING, "Exception on portPlayersBack(): " + e.getMessage(), e);
				}
			}
			
			final int stadiumId = _game._stadiumID;
			if (OlympiadManager.STADIUMS[stadiumId].getSpectators() != null)
			{
				for (Player spec : OlympiadManager.STADIUMS[stadiumId].getSpectators())
				{
					if (spec != null)
					{
						spec.sendPacket(ExOlympiadMatchEnd.STATIC_PACKET);
					}
				}
			}
			
			_game.clearPlayers();
			OlympiadManager.getInstance().removeGame(_game);
			_game = null;
			_terminated = true;
		}
	}
	
	/**
	 * Restores the health and mana of all players in the game.<br>
	 * This method sets each {@code Player} current values to their maximum limits.<br>
	 * It iterates through the list of players stored in {@code _game}.
	 */
	protected void healplayer()
	{
		for (Player player : _game._players)
		{
			if (player == null)
			{
				continue;
			}
			
			player.setCurrentCp(player.getMaxCp());
			player.setCurrentHp(player.getMaxHp());
			player.setCurrentMp(player.getMaxMp());
		}
	}
	
	/**
	 * Applies the correct buffs to all players in the game.<br>
	 * It checks if a {@code Player} is a mage or a fighter class.<br>
	 * The method then grants the corresponding skills from {@code MAGE_BUFFS} or {@code FIGHTER_BUFFS}.
	 */
	private void applyBuffs()
	{
		for (Player player : _game._players)
		{
			if (player == null)
			{
				continue;
			}
			
			SkillHolder[] buffs = player.isMageClass() ? MAGE_BUFFS : FIGHTER_BUFFS;
			for (SkillHolder buff : buffs)
			{
				Skill skill = buff.getSkill();
				if (skill != null)
				{
					player.broadcastPacket(new MagicSkillUse(player, player, skill.getId(), skill.getLevel(), skill.getHitTime(), skill.getReuseDelay()));
					skill.applyEffects(player, player);
				}
			}
		}
	}
	
	/**
	 * Executes the logic for an Olympiad match.<br>
	 * This method handles player teleportation, countdowns, and buff application.<br>
	 * It manages the battle period and determines the final outcome.
	 * @return {@code true} if the game completed successfully, {@code false} otherwise.
	 */
	private boolean runGame()
	{
		SystemMessage sm;
		
		// Checking for opponents and teleporting to arena.
		if (checkDefaulted())
		{
			return false;
		}
		
		_game.portPlayersToArena();
		_game.removals();
		if (OlympiadConfig.OLYMPIAD_ANNOUNCE_GAMES)
		{
			_game.announceGame();
		}
		
		try
		{
			Thread.sleep(5000);
		}
		catch (Exception e)
		{
			// Ignore.
		}
		
		synchronized (this)
		{
			if (!OlympiadGame._battleStarted)
			{
				OlympiadGame._battleStarted = true;
			}
		}
		
		byte step = 10;
		for (byte i = 45; i > 0; i -= step)
		{
			sm = new SystemMessage(SystemMessageId.THE_GRAND_OLYMPIAD_MATCH_WILL_START_IN_S1_SECOND_S);
			sm.addInt(i);
			_game.broadcastMessage(sm, true);
			
			switch (i)
			{
				case 15:
				{
					step = 5;
					break;
				}
				case 10:
				{
					_game._damageP1 = 0;
					_game._damageP2 = 0;
					step = 5;
					break;
				}
				case 5:
				{
					step = 1;
					break;
				}
			}
			
			try
			{
				Thread.sleep(step * 1000);
			}
			catch (Exception e)
			{
				// Ignore.
			}
		}
		
		applyBuffs();
		healplayer();
		
		final boolean battleStatus = checkBattleStatus();
		if (!battleStatus)
		{
			return false;
		}
		
		if (!_game.makeCompetitionStart())
		{
			return false;
		}
		
		// TODO: Check if this can be removed.
		_game._playerOne.broadcastInfo();
		_game._playerTwo.broadcastInfo();
		
		_game._playerOne.sendPacket(new ExOlympiadUserInfo(_game._playerTwo, 1));
		_game._playerTwo.sendPacket(new ExOlympiadUserInfo(_game._playerOne, 1));
		
		final int stadiumId = _game._stadiumID;
		if (OlympiadManager.STADIUMS[stadiumId].getSpectators() != null)
		{
			for (Player spec : OlympiadManager.STADIUMS[stadiumId].getSpectators())
			{
				if (spec != null)
				{
					spec.sendPacket(new ExOlympiadUserInfo(_game._playerOne, 1));
					spec.sendPacket(new ExOlympiadUserInfo(_game._playerTwo, 2));
				}
			}
		}
		
		// Wait 3 mins (Battle).
		for (int i = 0; i < BATTLE_PERIOD; i += 10000)
		{
			try
			{
				Thread.sleep(10000);
				
				// If there is a winner, stop waiting for the battle period and validate the winner.
				if (_game.haveWinner())
				{
					break;
				}
			}
			catch (Exception e)
			{
				// Ignore.
			}
		}
		
		// TODO: Check if this can be removed.
		_game._playerOne.broadcastInfo();
		_game._playerTwo.broadcastInfo();
		
		return battleStatus;
	}
	
	/**
	 * Handles the countdown for players entering the olympiad stadium.<br>
	 * It broadcasts a {@code SystemMessage} to all players at decreasing intervals.<br>
	 * Returns {@code true} if the countdown completes successfully.<br>
	 * Returns {@code false} if the thread is interrupted during sleep.
	 * @return {@code true} if finished, {@code false} otherwise.
	 */
	private boolean teleportCountdown()
	{
		SystemMessage sm;
		
		// Waiting for teleport to arena.
		byte step = 60;
		for (int i = OlympiadConfig.OLYMPIAD_WAIT_TIME; i > 0; i -= step)
		{
			sm = new SystemMessage(SystemMessageId.YOU_WILL_BE_MOVED_TO_THE_OLYMPIAD_STADIUM_IN_S1_SECOND_S);
			sm.addInt(i);
			_game.broadcastMessage(sm, false);
			
			switch (i)
			{
				case 60:
				{
					step = 30;
					break;
				}
				case 30:
				{
					step = 15;
					break;
				}
				case 15:
				{
					step = 5;
					break;
				}
				case 5:
				{
					step = 1;
					break;
				}
			}
			
			try
			{
				Thread.sleep(step * 1000);
			}
			catch (InterruptedException e)
			{
				return false;
			}
		}
		
		return true;
	}
}
