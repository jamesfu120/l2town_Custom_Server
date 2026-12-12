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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Cubic;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.groups.PartyMessageType;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadMode;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMode;
import org.l2jmobius.gameserver.network.serverpackets.ObservationEnter;
import org.l2jmobius.gameserver.network.serverpackets.ObservationExit;

/**
 * Manages the observer mode of a {@code Player}.<br>
 * It drives entering and leaving spectator state, both the free form and the olympiad form.
 * @author Mobius
 */
public class ObserverMode
{
	private final Player _player;
	private boolean _active = false;
	private ScheduledFuture<?> _leaveTask = null;
	
	/**
	 * Creates a new {@code ObserverMode} for a specific player.
	 * @param player The {@code Player} object associated with this instance.
	 */
	public ObserverMode(Player player)
	{
		_player = player;
	}
	
	/**
	 * Switches the player into observer mode.<br>
	 * This method removes any active hide effects and updates the player's status.<br>
	 * It also teleports the player to a new location and broadcasts their information.
	 * @param loc The {@code Location} where the player will be moved.
	 */
	public void enter(Location loc)
	{
		_player.setLastLocation();
		
		// Remove Hide.
		_player.getEffectList().stopEffects(AbnormalType.HIDE);
		_active = true;
		_player.getCubicList().stopAll();
		_player.setTarget(null);
		_player.setParalyzed(true);
		_player.startParalyze();
		_player.setInvul(true);
		_player.setInvisible(true);
		_player.sendPacket(new ObservationEnter(loc));
		_player.teleToLocation(loc, false);
		_player.broadcastUserInfo();
		
		// Observation lasts one hour per use.
		_leaveTask = ThreadPool.schedule(() ->
		{
			if (_active && _player.isOnline())
			{
				leave();
			}
		}, 3600000);
	}
	
	/**
	 * Activates the observer mode for a player during an olympiad.<br>
	 * This method handles character state changes like invulnerability and invisibility.<br>
	 * It also manages party status and summon removal.
	 * @param loc The {@code Location} where the player will be moved.
	 * @param id The unique identifier for the olympiad game.
	 * @param storeCoords A boolean indicating if the last location should be saved.
	 */
	public void enterOlympiad(Location loc, int id, boolean storeCoords)
	{
		if (_player.hasSummon())
		{
			_player.getSummon().unSummon(_player);
		}
		
		// Remove Hide.
		_player.getEffectList().stopEffects(AbnormalType.HIDE);
		final CubicList cubicList = _player.getCubicList();
		if (!cubicList.isEmpty())
		{
			for (Cubic cubic : cubicList.getCubics().values())
			{
				cubic.stopAction();
				cubic.cancelDisappear();
			}
			
			cubicList.clear();
			cubicList.clearOrder();
		}
		
		final Party party = _player.getParty();
		if (party != null)
		{
			party.removePartyMember(_player, PartyMessageType.EXPELLED);
		}
		
		_player.setOlympiadGameId(id);
		if (_player.isSitting())
		{
			_player.standUp();
		}
		
		if (storeCoords)
		{
			_player.setLastLocation();
		}
		
		_active = true;
		_player.setTarget(null);
		_player.setInvul(true);
		_player.setInvisible(true);
		_player.teleToLocation(loc, 0);
		_player.sendPacket(new ExOlympiadMode(OlympiadMode.SPECTATOR));
		_player.broadcastUserInfo();
	}
	
	/**
	 * Exits the observer mode for the player.<br>
	 * Resets target and instance information.<br>
	 * Teleports the player to their last known location.<br>
	 * Restores normal visibility, invulnerability, and AI behavior.
	 */
	public void leave()
	{
		if (_leaveTask != null)
		{
			_leaveTask.cancel(false);
			_leaveTask = null;
		}
		
		_player.setTarget(null);
		
		_player.teleToLocation(_player.getLastLocation(), false);
		_player.unsetLastLocation();
		_player.sendPacket(new ObservationExit(_player.getLocation()));
		_player.setParalyzed(false);
		if (!_player.isGM())
		{
			_player.setInvisible(false);
			_player.setInvul(false);
		}
		
		if (_player.hasAI())
		{
			_player.getAI().setIntentionIdle();
		}
		
		_player.stopPvPFlag();
		_active = false;
		_player.broadcastUserInfo();
	}
	
	/**
	 * Exits the olympiad observer mode for the actor.<br>
	 * Resets the {@code _olympiadGameId} and {@code _active} variables to their default values.<br>
	 * Clears the target and instance information.<br>
	 * Teleports the actor back to their last known location.
	 */
	public void leaveOlympiad()
	{
		final int olympiadGameId = _player.getOlympiadGameId();
		if (olympiadGameId == -1)
		{
			return;
		}
		
		Olympiad.removeSpectator(olympiadGameId, _player);
		_player.setOlympiadGameId(-1);
		_active = false;
		_player.setTarget(null);
		_player.sendPacket(new ExOlympiadMode(OlympiadMode.NONE));
		_player.setInstanceById(0);
		_player.teleToLocation(_player.getLastLocation(), true);
		if (!_player.isGM())
		{
			_player.setInvisible(false);
			_player.setInvul(false);
		}
		
		if (_player.hasAI())
		{
			_player.getAI().setIntentionIdle();
		}
		
		_player.unsetLastLocation();
		_player.broadcastUserInfo();
	}
	
	/**
	 * Checks if the actor is currently in observer mode.<br>
	 * This state determines how the entity interacts with the game world.
	 * @return {@code true} if the actor is an observer, {@code false} otherwise.
	 */
	public boolean isActive()
	{
		return _active;
	}
}
