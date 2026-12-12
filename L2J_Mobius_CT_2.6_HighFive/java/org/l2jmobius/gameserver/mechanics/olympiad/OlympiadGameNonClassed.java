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
package org.l2jmobius.gameserver.mechanics.olympiad;

import java.util.List;

import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;

/**
 * Handles the logic for {@code Olympiad} games where players are not restricted by classes.<br>
 * This class extends {@code OlympiadGameNormal} to provide specific behavior for non-classed competition.
 * @author DS
 */
public class OlympiadGameNonClassed extends OlympiadGameNormal
{
	/**
	 * Initializes a new instance of {@code OlympiadGameNonClassed}.<br>
	 * This constructor is used for internal game creation.
	 * @param id The unique identifier for the game.
	 * @param opponents An array of {@code Participant} objects competing in the game.
	 */
	private OlympiadGameNonClassed(int id, Participant[] opponents)
	{
		super(id, opponents);
	}
	
	/**
	 * Retrieves the type of competition for this game.<br>
	 * This method returns a constant value representing non-classed games.
	 * @return the {@code CompetitionType} of the current game.
	 */
	@Override
	public CompetitionType getType()
	{
		return CompetitionType.NON_CLASSED;
	}
	
	/**
	 * Retrieves the divider value for non-classed olympiads.<br>
	 * This value is fetched from {@code OlympiadConfig}.
	 * @return The integer divider used for calculations.
	 */
	@Override
	protected int getDivider()
	{
		return OlympiadConfig.OLYMPIAD_DIVIDER_NON_CLASSED;
	}
	
	/**
	 * Retrieves the rewards for this specific olympiad.<br>
	 * It returns a list of {@code ItemHolder} objects.
	 * @return A {@code List} containing the reward items.
	 */
	@Override
	protected List<ItemHolder> getReward()
	{
		return OlympiadConfig.OLYMPIAD_NONCLASSED_REWARD;
	}
	
	/**
	 * Retrieves the match type for weekly non-classed games.<br>
	 * This method returns a constant string identifier.
	 * @return The {@code String} representing the weekly non-classed match type.
	 */
	@Override
	protected String getWeeklyMatchType()
	{
		return COMP_DONE_WEEK_NON_CLASSED;
	}
	
	/**
	 * Creates a new instance of {@code OlympiadGameNonClassed}.<br>
	 * It converts the provided list into an array of participants.<br>
	 * Returns {@code null} if the participant list is invalid.
	 * @param id The unique identifier for the game.
	 * @param list A list of integers representing the participants.
	 * @return A new {@code OlympiadGameNonClassed} object or {@code null}.
	 */
	protected static OlympiadGameNonClassed createGame(int id, List<Integer> list)
	{
		final Participant[] opponents = OlympiadGameNormal.createListOfParticipants(list);
		return opponents == null ? null : new OlympiadGameNonClassed(id, opponents);
	}
}
