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

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.zone.type.OlympiadStadiumZone;
import org.l2jmobius.gameserver.managers.IdManager;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMatchResult;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the teams and participants for an {@code OlympiadGame} instance.<br>
 * This class handles team assignments and tracks player data during a match.
 * @author Pere, DS, Mobius
 */
public class OlympiadGameTeams extends AbstractOlympiadGame
{
	public static final int MAX_TEAM_SIZE = 3;
	
	protected boolean _teamOneDefaulted;
	protected boolean _teamTwoDefaulted;
	
	protected int _damageT1 = 0;
	protected int _damageT2 = 0;
	
	protected final int _teamOneSize;
	protected final int _teamTwoSize;
	protected final Participant[] _teamOne;
	protected final Participant[] _teamTwo;
	
	/**
	 * Initializes a new {@code OlympiadGameTeams} instance.<br>
	 * This constructor sets up the teams and assigns game IDs to players.<br>
	 * It ensures each team has a size of at most {@code MAX_TEAM_SIZE}.<br>
	 * @param id The unique identifier for this olympiad game.
	 * @param teamOne An array of {@code Participant} objects for the first team.
	 * @param teamTwo An array of {@code Participant} objects for the second team.
	 */
	protected OlympiadGameTeams(int id, Participant[] teamOne, Participant[] teamTwo)
	{
		super(id);
		
		_teamOneSize = Math.min(teamOne.length, MAX_TEAM_SIZE);
		_teamTwoSize = Math.min(teamTwo.length, MAX_TEAM_SIZE);
		_teamOne = new Participant[MAX_TEAM_SIZE];
		_teamTwo = new Participant[MAX_TEAM_SIZE];
		
		Participant par;
		for (int i = 0; i < MAX_TEAM_SIZE; i++)
		{
			if (i < _teamOneSize)
			{
				par = teamOne[i];
				_teamOne[i] = par;
				if (par.getPlayer() != null)
				{
					par.getPlayer().setOlympiadGameId(id);
				}
			}
			else
			{
				_teamOne[i] = new Participant(IdManager.getInstance().getNextId(), 1);
			}
			
			if (i < _teamTwoSize)
			{
				par = teamTwo[i];
				_teamTwo[i] = par;
				if (par.getPlayer() != null)
				{
					par.getPlayer().setOlympiadGameId(id);
				}
			}
			else
			{
				_teamTwo[i] = new Participant(IdManager.getInstance().getNextId(), 2);
			}
		}
	}
	
	/**
	 * Converts a list of player IDs into two teams of {@code Participant} objects.<br>
	 * This method randomly selects teams from the provided list and validates that players are online.<br>
	 * It returns a 2D array containing the two teams or {@code null} if the input is invalid.
	 * @param list A nested list where each inner list contains player IDs for a team.
	 * @return A 2D array of {@code Participant} arrays, or {@code null} if no valid teams can be formed.
	 */
	protected static Participant[][] createListOfParticipants(List<List<Integer>> list)
	{
		if ((list == null) || list.isEmpty() || (list.size() < 2))
		{
			return null;
		}
		
		List<Integer> teamOne = null;
		List<Integer> teamTwo = null;
		Player player;
		final List<Player> teamOnePlayers = new ArrayList<>(MAX_TEAM_SIZE);
		final List<Player> teamTwoPlayers = new ArrayList<>(MAX_TEAM_SIZE);
		
		while (list.size() > 1)
		{
			teamOne = list.remove(Rnd.get(list.size()));
			
			if ((teamOne == null) || teamOne.isEmpty())
			{
				continue;
			}
			
			for (int objectId : teamOne)
			{
				player = World.getPlayer(objectId);
				if ((player == null) || !player.isOnline())
				{
					teamOnePlayers.clear();
					break;
				}
				
				teamOnePlayers.add(player);
			}
			
			if (teamOnePlayers.isEmpty())
			{
				continue;
			}
			
			teamTwo = list.remove(Rnd.get(list.size()));
			if ((teamTwo == null) || teamTwo.isEmpty())
			{
				list.add(teamOne);
				teamOnePlayers.clear();
				continue;
			}
			
			for (int objectId : teamTwo)
			{
				player = World.getPlayer(objectId);
				if ((player == null) || !player.isOnline())
				{
					teamTwoPlayers.clear();
					break;
				}
				
				teamTwoPlayers.add(player);
			}
			
			if (teamTwoPlayers.isEmpty())
			{
				list.add(teamOne);
				teamOnePlayers.clear();
				continue;
			}
			
			final Participant[] t1 = new Participant[teamOnePlayers.size()];
			final Participant[] t2 = new Participant[teamTwoPlayers.size()];
			final Participant[][] result = new Participant[2][];
			
			for (int i = 0; i < t1.length; i++)
			{
				t1[i] = new Participant(teamOnePlayers.get(i), 1);
			}
			
			for (int i = 0; i < t2.length; i++)
			{
				t2[i] = new Participant(teamTwoPlayers.get(i), 2);
			}
			
			result[0] = t1;
			result[1] = t2;
			return result;
		}
		
		return null;
	}
	
	/**
	 * Creates a new {@code OlympiadGameTeams} instance based on the provided ID and participant list.<br>
	 * This method converts the raw input into team arrays before instantiation.<br>
	 * It returns {@code null} if the participant list is invalid.
	 * @param id The unique identifier for the game.
	 * @param list A nested list containing the player IDs for each team.
	 * @return A new {@code OlympiadGameTeams} object, or {@code null} if creation fails.
	 */
	protected static OlympiadGameTeams createGame(int id, List<List<Integer>> list)
	{
		final Participant[][] teams = createListOfParticipants(list);
		return teams == null ? null : new OlympiadGameTeams(id, teams[0], teams[1]);
	}
	
	/**
	 * Gets the type of competition for this game.<br>
	 * This method always returns {@code CompetitionType.TEAMS}.
	 * @return the {@code CompetitionType} of the game.
	 */
	@Override
	public CompetitionType getType()
	{
		return CompetitionType.TEAMS;
	}
	
	/**
	 * Returns the constant value used to separate team data.<br>
	 * This method always returns {@code 5}.
	 * @return The divider value.
	 */
	@Override
	protected int getDivider()
	{
		return 5;
	}
	
	/**
	 * Retrieves the list of rewards for the olympiad team.<br>
	 * This method fetches the reward data from {@code OlympiadConfig}.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	@Override
	protected List<ItemHolder> getReward()
	{
		return OlympiadConfig.OLYMPIAD_TEAM_REWARD;
	}
	
	/**
	 * Retrieves the match type for weekly competitions.<br>
	 * This method returns a constant string representing the completed weekly team match.
	 * @return The {@code String} identifier for the weekly team match.
	 */
	@Override
	protected String getWeeklyMatchType()
	{
		return COMP_DONE_WEEK_TEAM;
	}
	
	/**
	 * Checks if a specific player is part of the current olympiad.<br>
	 * It searches through both team one and team two arrays.
	 * @param playerId The unique ID of the player to check.
	 * @return {@code true} if the player is found, otherwise {@code false}.
	 */
	@Override
	public boolean containsParticipant(int playerId)
	{
		for (int i = _teamOneSize; --i >= 0;)
		{
			if (_teamOne[i].getObjectId() == playerId)
			{
				return true;
			}
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			if (_teamTwo[i].getObjectId() == playerId)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Sends the information of all participants to a specific creature.<br>
	 * This method iterates through both teams and sends an {@code ExOlympiadUserInfo} packet for each member.
	 * @param creature The {@code Creature} that will receive the olympiad data.
	 */
	@Override
	public void sendOlympiadInfo(Creature creature)
	{
		for (int i = 0; i < MAX_TEAM_SIZE; i++)
		{
			creature.sendPacket(new ExOlympiadUserInfo(_teamOne[i]));
		}
		
		for (int i = 0; i < MAX_TEAM_SIZE; i++)
		{
			creature.sendPacket(new ExOlympiadUserInfo(_teamTwo[i]));
		}
	}
	
	/**
	 * Sends the information of all participants to everyone in a specific zone.<br>
	 * This method iterates through both teams and broadcasts their data packets.
	 * @param stadium The {@code OlympiadStadiumZone} where the broadcast will occur.
	 */
	@Override
	public void broadcastOlympiadInfo(OlympiadStadiumZone stadium)
	{
		for (int i = 0; i < MAX_TEAM_SIZE; i++)
		{
			stadium.broadcastPacket(new ExOlympiadUserInfo(_teamOne[i]));
		}
		
		for (int i = 0; i < MAX_TEAM_SIZE; i++)
		{
			stadium.broadcastPacket(new ExOlympiadUserInfo(_teamTwo[i]));
		}
	}
	
	/**
	 * Sends a {@code ServerPacket} to all players in both teams.<br>
	 * This method iterates through every participant and delivers the packet if they are online.
	 * @param packet The {@code ServerPacket} to be sent to the participants.
	 */
	@Override
	protected void broadcastPacket(ServerPacket packet)
	{
		Participant par;
		for (int i = 0; i < _teamOneSize; i++)
		{
			par = _teamOne[i];
			if (par.updatePlayer())
			{
				par.getPlayer().sendPacket(packet);
			}
		}
		
		for (int i = 0; i < _teamTwoSize; i++)
		{
			par = _teamTwo[i];
			par.updatePlayer();
			
			final Player player = par.getPlayer();
			if (player != null)
			{
				player.sendPacket(packet);
			}
		}
	}
	
	/**
	 * Checks if the game requires additional buffers.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if buffers are needed, otherwise {@code false}.
	 */
	@Override
	protected boolean needBuffers()
	{
		return false;
	}
	
	/**
	 * Moves all players from both teams to their designated arena locations.<br>
	 * It iterates through the participants and attempts to teleport them based on the provided list.<br>
	 * If any teleportation fails or an error occurs, it returns {@code false}.
	 * @param spawns A {@code List} of {@code Location} objects representing the destination points for each player.
	 * @return {@code true} if all players were successfully moved, otherwise {@code false}.
	 */
	@Override
	protected boolean portPlayersToArena(List<Location> spawns)
	{
		boolean result = true;
		try
		{
			for (int i = 0; i < _teamOneSize; i++)
			{
				result &= portPlayerToArena(_teamOne[i], spawns.get(i), _stadiumID);
			}
			
			final int offset = spawns.size() / 2;
			for (int i = 0; i < _teamTwoSize; i++)
			{
				result &= portPlayerToArena(_teamTwo[i], spawns.get(i + offset), _stadiumID);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "portPlayersToArena: ", e);
			return false;
		}
		
		return result;
	}
	
	/**
	 * Removes all participants from the game teams.<br>
	 * This method iterates through both {@code _teamOne} and {@code _teamTwo}.<br>
	 * It calls the removal logic for every player in these arrays.
	 */
	@Override
	protected void removals()
	{
		for (int i = _teamOneSize; --i >= 0;)
		{
			removals(_teamOne[i].getPlayer(), false);
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			removals(_teamTwo[i].getPlayer(), false);
		}
	}
	
	/**
	 * Initializes the start of a competition.<br>
	 * This method checks if all participants are present and valid.<br>
	 * It sets the olympiad start status to {@code true} for every player.<br>
	 * It also updates the effect icons for each participant.
	 * @return {@code true} if the competition started successfully, otherwise {@code false}.
	 */
	@Override
	protected boolean makeCompetitionStart()
	{
		if (!super.makeCompetitionStart())
		{
			return false;
		}
		
		Participant par;
		for (int i = 0; i < _teamOneSize; i++)
		{
			par = _teamOne[i];
			if (par.getPlayer() == null)
			{
				return false;
			}
			
			final Player player = par.getPlayer();
			player.setOlympiadStart(true);
			player.updateEffectIcons();
		}
		
		for (int i = 0; i < _teamTwoSize; i++)
		{
			par = _teamTwo[i];
			if (par.getPlayer() == null)
			{
				return false;
			}
			
			final Player player = par.getPlayer();
			player.setOlympiadStart(true);
			player.updateEffectIcons();
		}
		
		return true;
	}
	
	/**
	 * Removes active effects from all valid participants in both teams.<br>
	 * This method checks if a {@code Player} is still connected and active.<br>
	 * It ensures that only players currently in the stadium have their effects cleared.
	 */
	@Override
	protected void cleanEffects()
	{
		Participant par;
		for (int i = _teamOneSize; --i >= 0;)
		{
			par = _teamOne[i];
			if ((par.getPlayer() != null) && !par.isDefaulted() && !par.isDisconnected() && (par.getPlayer().getOlympiadGameId() == _stadiumID))
			{
				cleanEffects(par.getPlayer());
			}
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			par = _teamTwo[i];
			if ((par.getPlayer() != null) && !par.isDefaulted() && !par.isDisconnected() && (par.getPlayer().getOlympiadGameId() == _stadiumID))
			{
				cleanEffects(par.getPlayer());
			}
		}
	}
	
	/**
	 * Moves all active players from the arena back to their original locations.<br>
	 * This method checks both {@code _teamOne} and {@code _teamTwo}.<br>
	 * It only teleports players who are not defaulted and are still connected.
	 */
	@Override
	protected void portPlayersBack()
	{
		Participant par;
		for (int i = _teamOneSize; --i >= 0;)
		{
			par = _teamOne[i];
			if ((par.getPlayer() != null) && !par.isDefaulted() && !par.isDisconnected())
			{
				portPlayerBack(par.getPlayer());
			}
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			par = _teamTwo[i];
			if ((par.getPlayer() != null) && !par.isDefaulted() && !par.isDisconnected())
			{
				portPlayerBack(par.getPlayer());
			}
		}
	}
	
	/**
	 * Restores the status of all active players in both teams.<br>
	 * This method checks if a {@code Player} is still connected and not defaulted.<br>
	 * It then calls {@code playerStatusBack} for each valid participant.
	 */
	@Override
	protected void playersStatusBack()
	{
		Participant par;
		for (int i = _teamOneSize; --i >= 0;)
		{
			par = _teamOne[i];
			if ((par.getPlayer() != null) && !par.isDefaulted() && !par.isDisconnected() && (par.getPlayer().getOlympiadGameId() == _stadiumID))
			{
				playerStatusBack(par.getPlayer());
			}
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			par = _teamTwo[i];
			if ((par.getPlayer() != null) && !par.isDefaulted() && !par.isDisconnected() && (par.getPlayer().getOlympiadGameId() == _stadiumID))
			{
				playerStatusBack(par.getPlayer());
			}
		}
	}
	
	/**
	 * Clears all players from the teams.<br>
	 * This method resets the {@code _teamOne} and {@code _teamTwo} arrays.<br>
	 * It also releases any object IDs back to the {@code IdManager}.
	 */
	@Override
	protected void clearPlayers()
	{
		for (int i = 0; i < MAX_TEAM_SIZE; i++)
		{
			if (i < _teamOneSize)
			{
				_teamOne[i].setPlayer(null);
			}
			else
			{
				IdManager.getInstance().releaseId(_teamOne[i].getObjectId());
			}
			
			if (i < _teamTwoSize)
			{
				_teamTwo[i].setPlayer(null);
			}
			else
			{
				IdManager.getInstance().releaseId(_teamTwo[i].getObjectId());
			}
			
			_teamOne[i] = null;
			_teamTwo[i] = null;
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} disconnects from the game.<br>
	 * This method marks the specific participant as disconnected in both teams.<br>
	 * It searches through all participants to find the matching {@code objectId}.
	 * @param player The {@code Player} who has disconnected.
	 */
	@Override
	protected void handleDisconnect(Player player)
	{
		Participant par;
		final int objectId = player.getObjectId();
		for (int i = _teamOneSize; --i >= 0;)
		{
			par = _teamOne[i];
			if (par.getObjectId() == objectId)
			{
				par.setDisconnected(true);
				return;
			}
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			par = _teamTwo[i];
			if (par.getObjectId() == objectId)
			{
				par.setDisconnected(true);
				return;
			}
		}
	}
	
	/**
	 * Checks if the olympiad match has a winner.<br>
	 * It returns {@code true} if one of the teams is completely defeated or if the battle status is invalid.<br>
	 * A team is considered lost if all its active players are dead.
	 * @return {@code true} if there is a winner, {@code false} otherwise.
	 */
	@Override
	protected boolean haveWinner()
	{
		if (!checkBattleStatus())
		{
			return true;
		}
		
		boolean teamOneLost = true;
		boolean teamTwoLost = true;
		Participant par;
		for (int i = _teamOneSize; --i >= 0;)
		{
			par = _teamOne[i];
			if (!par.isDisconnected() && (par.getPlayer() != null) && (par.getPlayer().getOlympiadGameId() == _stadiumID))
			{
				teamOneLost &= par.getPlayer().isDead();
			}
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			par = _teamTwo[i];
			if (!par.isDisconnected() && (par.getPlayer() != null) && (par.getPlayer().getOlympiadGameId() == _stadiumID))
			{
				teamTwoLost &= par.getPlayer().isDead();
			}
		}
		
		return teamOneLost || teamTwoLost;
	}
	
	/**
	 * Checks if the battle is still active.<br>
	 * It verifies that the game has not been aborted.<br>
	 * It also ensures that neither team has completely disconnected.
	 * @return {@code true} if the battle is ongoing, {@code false} otherwise.
	 */
	@Override
	protected boolean checkBattleStatus()
	{
		return !_aborted && !teamOneAllDisconnected() && !teamTwoAllDisconnected();
	}
	
	/**
	 * Validates the winner of an Olympiad match and updates participant statistics.<br>
	 * This method handles results for defaults, team crashes, and standard victories.<br>
	 * It calculates point distributions and broadcasts the final result to the stadium.
	 * @param stadium The {@code OlympiadStadiumZone} where the match took place.
	 */
	@Override
	protected void validateWinner(OlympiadStadiumZone stadium)
	{
		if (_aborted)
		{
			return;
		}
		
		ExOlympiadMatchResult result = null;
		
		boolean tie = false;
		int winside = 0;
		
		final List<OlympiadInfo> list1 = new ArrayList<>(3);
		final List<OlympiadInfo> list2 = new ArrayList<>(3);
		
		final boolean tOneCrash = teamOneAllDisconnected();
		final boolean tTwoCrash = teamTwoAllDisconnected();
		
		Participant par;
		SystemMessage sm;
		int points;
		
		// Check for if a team defaulted before battle started
		if (_teamOneDefaulted || _teamTwoDefaulted)
		{
			try
			{
				if (_teamOneDefaulted)
				{
					for (int i = _teamOneSize; --i >= 0;)
					{
						par = _teamOne[i];
						points = par.getStats().getInt(POINTS) / getDivider();
						final int val = Math.min(par.getStats().getInt(POINTS) / 3, OlympiadConfig.OLYMPIAD_MAX_POINTS);
						removePointsFromParticipant(par, val);
						list1.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT1, points - val, -val));
					}
					
					winside = 2;
				}
				
				if (_teamTwoDefaulted)
				{
					for (int i = _teamTwoSize; --i >= 0;)
					{
						par = _teamTwo[i];
						points = par.getStats().getInt(POINTS) / getDivider();
						final int val = Math.min(par.getStats().getInt(POINTS) / 3, OlympiadConfig.OLYMPIAD_MAX_POINTS);
						removePointsFromParticipant(par, val);
						list2.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT2, points - val, -val));
					}
					
					if (winside == 2)
					{
						tie = true;
					}
					else
					{
						winside = 1;
					}
				}
				
				if (winside == 1)
				{
					result = new ExOlympiadMatchResult(tie, winside, list1, list2);
				}
				else
				{
					result = new ExOlympiadMatchResult(tie, winside, list2, list1);
				}
				
				stadium.broadcastPacket(result);
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Exception on validateWinner(): " + e.getMessage(), e);
			}
			return;
		}
		
		// points to be dedicted in case of losing
		final int[] pointsTeamOne = new int[_teamOneSize];
		final int[] pointsTeamTwo = new int[_teamTwoSize];
		final int[] maxPointsTeamOne = new int[_teamOneSize];
		final int[] maxPointsTeamTwo = new int[_teamTwoSize];
		int totalPointsTeamOne = 0;
		int totalPointsTeamTwo = 0;
		for (int i = 0; i < _teamOneSize; i++)
		{
			points = _teamOne[i].getStats().getInt(POINTS) / getDivider();
			if (points <= 0)
			{
				points = 1;
			}
			else if (points > OlympiadConfig.OLYMPIAD_MAX_POINTS)
			{
				points = OlympiadConfig.OLYMPIAD_MAX_POINTS;
			}
			
			totalPointsTeamOne += points;
			pointsTeamOne[i] = points;
			maxPointsTeamOne[i] = points;
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			points = _teamTwo[i].getStats().getInt(POINTS) / getDivider();
			if (points <= 0)
			{
				points = 1;
			}
			else if (points > OlympiadConfig.OLYMPIAD_MAX_POINTS)
			{
				points = OlympiadConfig.OLYMPIAD_MAX_POINTS;
			}
			
			totalPointsTeamTwo += points;
			pointsTeamTwo[i] = points;
			maxPointsTeamTwo[i] = points;
		}
		
		// Choose minimum sum
		final int min = (Math.min(totalPointsTeamOne, totalPointsTeamTwo) / MAX_TEAM_SIZE) * MAX_TEAM_SIZE;
		
		// Calculate coefficients and adjust the total points for each team to account for rounding errors, ensuring the corrected total is less than or equal to the required minimum sum.
		final double dividerOne = (double) totalPointsTeamOne / min;
		final double dividerTwo = (double) totalPointsTeamTwo / min;
		totalPointsTeamOne = min;
		totalPointsTeamTwo = min;
		for (int i = 0; i < _teamOneSize; i++)
		{
			points = Math.max((int) (pointsTeamOne[i] / dividerOne), 1);
			pointsTeamOne[i] = points;
			totalPointsTeamOne -= points;
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			points = Math.max((int) (pointsTeamTwo[i] / dividerTwo), 1);
			pointsTeamTwo[i] = points;
			totalPointsTeamTwo -= points;
		}
		
		// compensating remaining points, first team from begin to end, second from end to begin
		for (int i = 0; (totalPointsTeamOne > 0) && (i < _teamOneSize); i++)
		{
			if (pointsTeamOne[i] < maxPointsTeamOne[i])
			{
				pointsTeamOne[i]++;
				totalPointsTeamOne--;
			}
		}
		
		for (int i = _teamTwoSize; (totalPointsTeamTwo > 0) && (--i >= 0);)
		{
			if (pointsTeamTwo[i] < maxPointsTeamTwo[i])
			{
				pointsTeamTwo[i]++;
				totalPointsTeamTwo--;
			}
		}
		
		// Create results for players if a team crashed
		if (tOneCrash || tTwoCrash)
		{
			try
			{
				if (tTwoCrash && !tOneCrash)
				{
					sm = new SystemMessage(SystemMessageId.CONGRATULATIONS_C1_YOU_WIN_THE_MATCH);
					sm.addString(_teamOne[0].getName());
					stadium.broadcastPacket(sm);
					
					for (int i = 0; i < _teamTwoSize; i++)
					{
						par = _teamTwo[i];
						par.updateStat(COMP_LOST, 1);
						points = pointsTeamTwo[i];
						removePointsFromParticipant(par, points);
						list2.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT2, par.getStats().getInt(POINTS) - points, -points));
					}
					
					points = min / MAX_TEAM_SIZE;
					for (int i = 0; i < _teamOneSize; i++)
					{
						par = _teamOne[i];
						par.updateStat(COMP_WON, 1);
						addPointsToParticipant(par, points);
						list1.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT1, par.getStats().getInt(POINTS) + points, points));
					}
					
					for (int i = 0; i < _teamOneSize; i++)
					{
						rewardParticipant(_teamOne[i].getPlayer(), getReward());
					}
					
					winside = 1;
				}
				else if (tOneCrash && !tTwoCrash)
				{
					sm = new SystemMessage(SystemMessageId.CONGRATULATIONS_C1_YOU_WIN_THE_MATCH);
					sm.addString(_teamTwo[0].getName());
					stadium.broadcastPacket(sm);
					
					for (int i = 0; i < _teamOneSize; i++)
					{
						par = _teamOne[i];
						par.updateStat(COMP_LOST, 1);
						points = pointsTeamOne[i];
						removePointsFromParticipant(par, points);
						list1.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT1, par.getStats().getInt(POINTS) - points, -points));
					}
					
					points = min / MAX_TEAM_SIZE;
					for (int i = 0; i < _teamTwoSize; i++)
					{
						par = _teamTwo[i];
						par.updateStat(COMP_WON, 1);
						addPointsToParticipant(par, points);
						list2.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT2, par.getStats().getInt(POINTS) + points, points));
					}
					
					winside = 2;
					
					for (int i = 0; i < _teamTwoSize; i++)
					{
						rewardParticipant(_teamTwo[i].getPlayer(), getReward());
					}
				}
				else if (tOneCrash && tTwoCrash)
				{
					stadium.broadcastPacket(new SystemMessage(SystemMessageId.THERE_IS_NO_VICTOR_THE_MATCH_ENDS_IN_A_TIE));
					
					for (int i = _teamOneSize; --i >= 0;)
					{
						par = _teamOne[i];
						par.updateStat(COMP_LOST, 1);
						removePointsFromParticipant(par, pointsTeamOne[i]);
						list1.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT1, par.getStats().getInt(POINTS) - pointsTeamOne[i], -pointsTeamOne[i]));
					}
					
					for (int i = _teamTwoSize; --i >= 0;)
					{
						par = _teamTwo[i];
						par.updateStat(COMP_LOST, 1);
						removePointsFromParticipant(par, pointsTeamTwo[i]);
						list2.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT2, par.getStats().getInt(POINTS) - pointsTeamOne[i], -pointsTeamOne[i]));
					}
					
					tie = true;
				}
				
				for (int i = _teamOneSize; --i >= 0;)
				{
					par = _teamOne[i];
					par.updateStat(COMP_DONE, 1);
					par.updateStat(COMP_DONE_WEEK, 1);
					par.updateStat(getWeeklyMatchType(), 1);
				}
				
				for (int i = _teamTwoSize; --i >= 0;)
				{
					par = _teamTwo[i];
					par.updateStat(COMP_DONE, 1);
					par.updateStat(COMP_DONE_WEEK, 1);
					par.updateStat(getWeeklyMatchType(), 1);
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "Exception on validateWinner(): " + e.getMessage(), e);
			}
			
			if (winside == 1)
			{
				result = new ExOlympiadMatchResult(tie, winside, list1, list2);
			}
			else
			{
				result = new ExOlympiadMatchResult(tie, winside, list2, list1);
			}
			
			stadium.broadcastPacket(result);
			return;
		}
		
		try
		{
			double hp;
			double teamOneHp = 0;
			double teamTwoHp = 0;
			
			for (int i = _teamOneSize; --i >= 0;)
			{
				par = _teamOne[i];
				if (!par.isDisconnected() && (par.getPlayer() != null) && !par.getPlayer().isDead())
				{
					hp = par.getPlayer().getCurrentHp() + par.getPlayer().getCurrentCp();
					if (hp >= 0.5)
					{
						teamOneHp += hp;
					}
				}
				
				par.updatePlayer();
			}
			
			for (int i = _teamTwoSize; --i >= 0;)
			{
				par = _teamTwo[i];
				if (!par.isDisconnected() && (par.getPlayer() != null) && !par.getPlayer().isDead())
				{
					hp = par.getPlayer().getCurrentHp() + par.getPlayer().getCurrentCp();
					if (hp >= 0.5)
					{
						teamTwoHp += hp;
					}
				}
				
				par.updatePlayer();
			}
			
			if (((teamTwoHp == 0) && (teamOneHp != 0)) || ((_damageT1 > _damageT2) && (teamTwoHp != 0) && (teamOneHp != 0)))
			{
				sm = new SystemMessage(SystemMessageId.CONGRATULATIONS_C1_YOU_WIN_THE_MATCH);
				sm.addString(_teamOne[0].getName());
				stadium.broadcastPacket(sm);
				
				for (int i = 0; i < _teamTwoSize; i++)
				{
					par = _teamTwo[i];
					par.updateStat(COMP_LOST, 1);
					points = pointsTeamTwo[i];
					removePointsFromParticipant(par, points);
					list2.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT2, par.getStats().getInt(POINTS) - points, -points));
				}
				
				points = min / MAX_TEAM_SIZE;
				for (int i = 0; i < _teamOneSize; i++)
				{
					par = _teamOne[i];
					par.updateStat(COMP_WON, 1);
					addPointsToParticipant(par, points);
					list1.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT1, par.getStats().getInt(POINTS) + points, points));
				}
				
				winside = 1;
				
				for (int i = 0; i < _teamOneSize; i++)
				{
					rewardParticipant(_teamOne[i].getPlayer(), getReward());
				}
			}
			else if (((teamOneHp == 0) && (teamTwoHp != 0)) || ((_damageT2 > _damageT1) && (teamOneHp != 0) && (teamTwoHp != 0)))
			{
				sm = new SystemMessage(SystemMessageId.CONGRATULATIONS_C1_YOU_WIN_THE_MATCH);
				sm.addString(_teamTwo[0].getName());
				stadium.broadcastPacket(sm);
				
				for (int i = 0; i < _teamOneSize; i++)
				{
					par = _teamOne[i];
					par.updateStat(COMP_LOST, 1);
					points = pointsTeamOne[i];
					removePointsFromParticipant(par, points);
					list1.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT1, par.getStats().getInt(POINTS) - points, -points));
				}
				
				points = min / MAX_TEAM_SIZE;
				for (int i = 0; i < _teamTwoSize; i++)
				{
					par = _teamTwo[i];
					par.updateStat(COMP_WON, 1);
					addPointsToParticipant(par, points);
					list2.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT2, par.getStats().getInt(POINTS) + points, points));
				}
				
				winside = 2;
				
				for (int i = 0; i < _teamTwoSize; i++)
				{
					rewardParticipant(_teamTwo[i].getPlayer(), getReward());
				}
			}
			else
			{
				stadium.broadcastPacket(new SystemMessage(SystemMessageId.THERE_IS_NO_VICTOR_THE_MATCH_ENDS_IN_A_TIE));
				
				for (int i = 0; i < _teamOneSize; i++)
				{
					par = _teamOne[i];
					par.updateStat(COMP_DRAWN, 1);
					points = Math.min(par.getStats().getInt(POINTS) / getDivider(), OlympiadConfig.OLYMPIAD_MAX_POINTS);
					removePointsFromParticipant(par, points);
					list1.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT1, par.getStats().getInt(POINTS) - points, -points));
				}
				
				for (int i = 0; i < _teamTwoSize; i++)
				{
					par = _teamTwo[i];
					par.updateStat(COMP_DRAWN, 1);
					points = Math.min(par.getStats().getInt(POINTS) / getDivider(), OlympiadConfig.OLYMPIAD_MAX_POINTS);
					removePointsFromParticipant(par, points);
					list2.add(new OlympiadInfo(par.getName(), par.getClanName(), par.getClanId(), par.getBaseClass(), _damageT2, par.getStats().getInt(POINTS) - points, -points));
				}
				
				tie = true;
			}
			
			for (int i = _teamOneSize; --i >= 0;)
			{
				par = _teamOne[i];
				par.updateStat(COMP_DONE, 1);
				par.updateStat(COMP_DONE_WEEK, 1);
				par.updateStat(getWeeklyMatchType(), 1);
			}
			
			for (int i = _teamTwoSize; --i >= 0;)
			{
				par = _teamTwo[i];
				par.updateStat(COMP_DONE, 1);
				par.updateStat(COMP_DONE_WEEK, 1);
				par.updateStat(getWeeklyMatchType(), 1);
			}
			
			if (winside == 1)
			{
				result = new ExOlympiadMatchResult(tie, winside, list1, list2);
			}
			else
			{
				result = new ExOlympiadMatchResult(tie, winside, list2, list1);
			}
			
			stadium.broadcastPacket(result);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception on validateWinner(): " + e.getMessage(), e);
		}
	}
	
	/**
	 * Adds a specific amount of damage to the total score of a team.<br>
	 * This method identifies which team the {@code Player} belongs to.<br>
	 * It updates the corresponding team damage variable if the player is connected.
	 * @param player The {@code Player} who dealt the damage.
	 * @param damage The amount of damage to add to the team score.
	 */
	@Override
	protected void addDamage(Player player, int damage)
	{
		Participant par;
		final int objectId = player.getObjectId();
		for (int i = _teamOneSize; --i >= 0;)
		{
			par = _teamOne[i];
			if (par.getObjectId() == objectId)
			{
				if (!par.isDisconnected())
				{
					_damageT1 += damage;
				}
				return;
			}
		}
		
		for (int i = _teamTwoSize; --i >= 0;)
		{
			par = _teamTwo[i];
			if (par.getObjectId() == objectId)
			{
				if (!par.isDisconnected())
				{
					_damageT2 += damage;
				}
				return;
			}
		}
	}
	
	/**
	 * Retrieves the names of the team leaders.<br>
	 * It returns the name of the first participant from each team.
	 * @return a {@code String[]} containing two names.
	 */
	@Override
	public String[] getPlayerNames()
	{
		return new String[]
		{
			_teamOne[0].getName(),
			_teamTwo[0].getName()
		};
	}
	
	/**
	 * Checks if any team has defaulted during the olympiad.<br>
	 * This method updates the status of all participants and identifies defaults.<br>
	 * It sends a notification to the opposing team if a default occurs.
	 * @return {@code true} if at least one team has defaulted, otherwise {@code false}.
	 */
	@Override
	public boolean checkDefaulted()
	{
		try
		{
			SystemMessage reason = null;
			Participant par;
			for (int i = _teamOneSize; --i >= 0;)
			{
				par = _teamOne[i];
				par.updatePlayer();
				reason = checkDefaulted(par.getPlayer());
				if (reason != null)
				{
					par.setDefaulted(true);
					if (!_teamOneDefaulted)
					{
						_teamOneDefaulted = true;
						for (Participant t : _teamTwo)
						{
							if (t.getPlayer() != null)
							{
								t.getPlayer().sendPacket(reason);
							}
						}
					}
				}
			}
			
			for (int i = _teamTwoSize; --i >= 0;)
			{
				par = _teamTwo[i];
				par.updatePlayer();
				reason = checkDefaulted(par.getPlayer());
				if (reason != null)
				{
					par.setDefaulted(true);
					if (!_teamTwoDefaulted)
					{
						_teamTwoDefaulted = true;
						for (Participant t : _teamOne)
						{
							if (t.getPlayer() != null)
							{
								t.getPlayer().sendPacket(reason);
							}
						}
					}
				}
			}
			
			return _teamOneDefaulted || _teamTwoDefaulted;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception on checkDefaulted(): " + e.getMessage(), e);
			return true;
		}
	}
	
	/**
	 * Resets the damage values for both teams.<br>
	 * Sets {@code _damageT1} and {@code _damageT2} to {@code 0}.
	 */
	@Override
	public void resetDamage()
	{
		_damageT1 = 0;
		_damageT2 = 0;
	}
	
	/**
	 * Checks if all members of the first team are currently disconnected.<br>
	 * It iterates through every participant in {@code _teamOne}.<br>
	 * Returns {@code true} only if everyone is offline.
	 * @return {@code true} if all players in team one are disconnected, {@code false} otherwise.
	 */
	protected boolean teamOneAllDisconnected()
	{
		for (int i = _teamOneSize; --i >= 0;)
		{
			if (!_teamOne[i].isDisconnected())
			{
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Checks if all members of the second team are currently disconnected.<br>
	 * It iterates through every participant in {@code _teamTwo}.<br>
	 * Returns {@code true} only if everyone is offline.
	 * @return {@code true} if all players in team two are disconnected, {@code false} otherwise.
	 */
	protected boolean teamTwoAllDisconnected()
	{
		for (int i = _teamTwoSize; --i >= 0;)
		{
			if (!_teamTwo[i].isDisconnected())
			{
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Restores the CP, HP and MP of all participants after the battle countdown begins.
	 */
	@Override
	protected void healPlayers()
	{
		for (Participant participant : _teamOne)
		{
			final Player player = participant.getPlayer();
			if (player != null)
			{
				player.setCurrentCp(player.getMaxCp());
				player.setCurrentHp(player.getMaxHp());
				player.setCurrentMp(player.getMaxMp());
			}
		}
		
		for (Participant participant : _teamTwo)
		{
			final Player player = participant.getPlayer();
			if (player != null)
			{
				player.setCurrentCp(player.getMaxCp());
				player.setCurrentHp(player.getMaxHp());
				player.setCurrentMp(player.getMaxMp());
			}
		}
	}
	
	/**
	 * Sets all players in both teams to an invulnerable state.<br>
	 * This method iterates through {@code _teamOne} and {@code _teamTwo}.<br>
	 * It checks if the {@code Player} object is not {@code null} before calling {@code setInvul(true)}.
	 */
	@Override
	protected void makePlayersInvul()
	{
		for (Participant participant : _teamOne)
		{
			if (participant.getPlayer() != null)
			{
				participant.getPlayer().setInvul(true);
			}
		}
		
		for (Participant participant : _teamTwo)
		{
			if (participant.getPlayer() != null)
			{
				participant.getPlayer().setInvul(true);
			}
		}
	}
	
	/**
	 * Removes the invulnerability status from all players in both teams.<br>
	 * This method iterates through {@code _teamOne} and {@code _teamTwo}.<br>
	 * It sets the {@code setInvul} property to {@code false} for every active {@code Player}.
	 */
	@Override
	protected void removePlayersInvul()
	{
		for (Participant participant : _teamOne)
		{
			if (participant.getPlayer() != null)
			{
				participant.getPlayer().setInvul(false);
			}
		}
		
		for (Participant participant : _teamTwo)
		{
			if (participant.getPlayer() != null)
			{
				participant.getPlayer().setInvul(false);
			}
		}
	}
}
