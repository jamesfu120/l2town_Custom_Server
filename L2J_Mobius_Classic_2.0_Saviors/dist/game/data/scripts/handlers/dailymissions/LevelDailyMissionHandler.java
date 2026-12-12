/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package handlers.dailymissions;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionDataHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionPlayerEntry;
import org.l2jmobius.gameserver.handler.AbstractDailyMissionHandler;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLevelChanged;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;

/**
 * This class handles daily missions that are triggered by a player's level changes.<br>
 * It listens for {@code OnPlayerLevelChanged} events to update the progress of specific missions.
 * @author Sdw
 */
public class LevelDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _level;
	private final boolean _dualclass;
	
	/**
	 * Creates a new instance of {@code LevelDailyMissionHandler}.<br>
	 * This constructor initializes the handler using data from a {@code DailyMissionDataHolder}.<br>
	 * It sets the required level and dual-class status for the mission.
	 * @param holder The data holder containing the mission parameters.
	 */
	public LevelDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		_level = holder.getParams().getInt("minLevel");
		_dualclass = holder.getParams().getBoolean("dualclass", false);
	}
	
	/**
	 * Sets up the necessary event listeners for this handler.<br>
	 * It registers a listener to detect when a {@code Player} level changes.<br>
	 * This method should be called during the initialization phase.
	 */
	@Override
	public void init()
	{
		Containers.Players().addListener(new ConsumerEventListener(this, EventType.ON_PLAYER_LEVEL_CHANGED, (OnPlayerLevelChanged event) -> onPlayerLevelChanged(event), this));
	}
	
	/**
	 * Checks if the daily mission is available for a specific player.<br>
	 * It verifies the player's level and dual-class status.<br>
	 * If requirements are met, it updates the mission status to {@code AVAILABLE}.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the mission is available, otherwise {@code false}.
	 */
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		if (entry != null)
		{
			switch (entry.getStatus())
			{
				case NOT_AVAILABLE:
				{
					if ((player.getLevel() >= _level) && (player.isDualClassActive() == _dualclass))
					{
						entry.setStatus(DailyMissionStatus.AVAILABLE);
						storePlayerEntry(entry);
					}
					break;
				}
				case AVAILABLE:
				{
					return true;
				}
			}
		}
		
		return false;
	}
	
	/**
	 * Resets the progress of this specific mission.<br>
	 * This method does nothing for level-based rewards.<br>
	 * The internal state is cleared to its default values.
	 */
	@Override
	public void reset()
	{
		// Level rewards doesn't reset daily.
	}
	
	/**
	 * This method handles the logic when a player's level changes.<br>
	 * It checks if the player meets the required level and dual-class status.<br>
	 * If requirements are met, it updates the mission status to {@code AVAILABLE}.
	 * @param event The {@code OnPlayerLevelChanged} event containing the player data.
	 */
	private void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		final Player player = event.getPlayer();
		if ((player.getLevel() >= _level) && (player.isDualClassActive() == _dualclass))
		{
			final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), true);
			if (entry.getStatus() == DailyMissionStatus.NOT_AVAILABLE)
			{
				entry.setStatus(DailyMissionStatus.AVAILABLE);
				storePlayerEntry(entry);
			}
		}
	}
}
