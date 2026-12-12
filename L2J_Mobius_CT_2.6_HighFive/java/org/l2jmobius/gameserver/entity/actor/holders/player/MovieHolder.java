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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import java.util.Collection;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.enums.Movie;

/**
 * This class manages the collection of movies associated with a {@code Player}.<br>
 * It provides a way to track and access active movie data for the player entity.
 * @author St3eT
 */
public class MovieHolder
{
	private final Movie _movie;
	private final Collection<Player> _players;
	
	/**
	 * Creates a new {@code MovieHolder} instance.<br>
	 * This constructor initializes the list of players and the movie to be played.<br>
	 * It also triggers the movie playback for every player in the collection.
	 * @param players The collection of {@code Player} objects who will watch the movie.
	 * @param movie The {@code Movie} object that needs to be played.
	 */
	public MovieHolder(Collection<Player> players, Movie movie)
	{
		_players = players;
		_movie = movie;
		_players.forEach(p -> p.playMovie(this));
	}
	
	/**
	 * Retrieves the {@code Movie} associated with this holder.<br>
	 * This method returns the current movie object.
	 * @return The {@code Movie} instance.
	 */
	public Movie getMovie()
	{
		return _movie;
	}
	
	/**
	 * Retrieves the list of players associated with this movie.<br>
	 * This method returns all {@code Player} objects currently in the collection.
	 * @return A {@code Collection} of {@code Player} objects.
	 */
	public Collection<Player> getPlayers()
	{
		return _players;
	}
}
