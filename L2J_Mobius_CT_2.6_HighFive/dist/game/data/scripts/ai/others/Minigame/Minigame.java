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
package ai.others.Minigame;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.data.SpawnTable;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureSkillUse;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Handles the artificial intelligence for the Monastery Minigame.<br>
 * This {@code Class} manages the logic and behaviors required for minigame interactions.
 * @author nonom
 */
public class Minigame extends Script
{
	private static final int SUMIEL = 32758;
	private static final int BURNER = 18913;
	private static final int TREASURE_BOX = 18911;
	
	private static final int UNLIT_TORCHLIGHT = 15540;
	private static final int TORCHLIGHT = 15485;
	
	private static final int SKILL_TORCH_LIGHT = 9059;
	private static final SkillHolder TRIGGER_MIRAGE = new SkillHolder(5144, 1);
	
	private static final Location TELEPORT1 = new Location(113187, -85388, -3424, 0);
	private static final Location TELEPORT2 = new Location(118833, -80589, -2688, 0);
	
	private static final int TIMER_INTERVAL = 3;
	private static final int MAX_ATTEMPTS = 3;
	
	private final List<MinigameRoom> _rooms = new ArrayList<>(2);
	
	/**
	 * Initializes the default settings for the minigame.<br>
	 * This constructor registers the starting NPC and initial spawn data.
	 */
	private Minigame()
	{
		addStartNpc(SUMIEL);
		addFirstTalkId(SUMIEL);
		addTalkId(SUMIEL);
		addSpawnId(SUMIEL, TREASURE_BOX);
	}
	
	/**
	 * Handles various game events for the Monastery minigame.<br>
	 * It processes logic such as starting the game, teleporting players, and managing timers.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance associated with the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The original event string or a specific HTML file path if required.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final MinigameRoom room = getRoomByManager(npc);
		switch (event)
		{
			case "restart":
			{
				final boolean miniGameStarted = room.getStarted();
				if (!miniGameStarted && !hasQuestItems(player, UNLIT_TORCHLIGHT))
				{
					return "32758-05.html";
				}
				
				final WorldObject npcTarget = npc.getTarget();
				if ((npcTarget != null) && (npcTarget != player))
				{
					return "32758-04.html";
				}
				
				takeItems(player, UNLIT_TORCHLIGHT, 1);
				giveItems(player, TORCHLIGHT, 1);
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_FURNACE_WILL_GO_OUT_WATCH_AND_SEE);
				room.getManager().setTarget(player);
				room.setParticipant(player);
				room.setStarted(true);
				for (int i = 0; i < 9; i++)
				{
					room.getOrder()[i] = getRandom(8);
				}
				
				cancelScriptTimer("hurry_up", npc);
				cancelScriptTimer("hurry_up2", npc);
				cancelScriptTimer("expire", npc);
				startScriptTimer("hurry_up", 120000, npc);
				startScriptTimer("expire", 190000, npc);
				startScriptTimer("start", 1000, npc);
				return null;
			}
			case "teleport1":
			{
				player.teleToLocation(TELEPORT1, 0);
				break;
			}
			case "teleport2":
			{
				player.teleToLocation(TELEPORT2, 0);
				break;
			}
		}
		
		return event;
	}
	
	/**
	 * Handles the timers of the Monastery minigame.<br>
	 * It processes the burners, the hurry up warnings, the end of the game and the removal of the npc.
	 * @param event The name of the timer.
	 * @param npc The {@code Npc} instance the timer runs on.
	 * @param player The {@code Player} the timer runs for.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final MinigameRoom room = getRoomByManager(npc);
		switch (event)
		{
			case "off":
			{
				if (npc.getId() == BURNER)
				{
					npc.setDisplayEffect(2);
					npc.setWalking();
				}
				else
				{
					for (Npc burner : room.getBurners())
					{
						burner.setDisplayEffect(2);
						burner.setWalking();
					}
				}
				break;
			}
			case "start":
			{
				room.burnThemAll();
				startScriptTimer("off", 2000, npc); // It should be null to stop burnthemAll 2s after
				startScriptTimer("timer", 4000, npc);
				break;
			}
			case "timer":
			{
				final int currentPot = room.getCurrentPot();
				if (currentPot < 9)
				{
					final Npc b = room.getBurners()[room.getOrder()[currentPot]];
					b.setDisplayEffect(1);
					b.setWalking();
					startScriptTimer("off", 2000, b); // Stopping burning each pot 2s after
					startScriptTimer("timer", TIMER_INTERVAL * 1000, npc);
					room.setCurrentPot(currentPot + 1);
				}
				else
				{
					room.getManager().broadcastSay(ChatType.NPC_GENERAL, NpcStringId.NOW_LIGHT_THE_FURNACE_S_FIRE);
					room.burnThemAll();
					startScriptTimer("off", 2000, npc);
					final ConsumerEventListener listener = new ConsumerEventListener(room.getParticipant(), EventType.ON_CREATURE_SKILL_USE, (OnCreatureSkillUse listenerEvent) -> onSkillUse(listenerEvent), room);
					room.setListener(listener);
					room.setCurrentPot(0);
				}
				break;
			}
			case "hurry_up":
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THERE_S_ABOUT_1_MINUTE_LEFT);
				startScriptTimer("hurry_up2", 60000, npc);
				break;
			}
			case "hurry_up2":
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THERE_S_JUST_10_SECONDS_LEFT);
				startScriptTimer("expire", 10000, npc);
				break;
			}
			case "expire":
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.TIME_IS_UP_AND_YOU_HAVE_FAILED_ANY_MORE_WILL_BE_DIFFICULT);
				break;
			}
			case "end":
			{
				cancelScriptTimer("expire", npc);
				cancelScriptTimer("hurry_up", npc);
				cancelScriptTimer("hurry_up2", npc);
				room.clean();
				break;
			}
			case "afterthat":
			{
				npc.deleteMe();
				break;
			}
		}
	}
	
	/**
	 * Handles the dialogue for a player's first interaction with an {@code Npc}.<br>
	 * It determines which HTML file to display based on the game state.<br>
	 * The logic checks if the minigame has started and identifies the current target.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return The name of the HTML file to be displayed.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player talker)
	{
		String htmltext = null;
		final MinigameRoom room = getRoomByManager(npc);
		final boolean miniGameStarted = room.getStarted();
		if (npc.getTarget() == null)
		{
			htmltext = miniGameStarted ? "32758-08.html" : "32758.html";
		}
		else if (npc.getTarget() == talker)
		{
			if (miniGameStarted)
			{
				htmltext = "32758-07.html";
			}
			else
			{
				final int attemptNumber = room.getAttemptNumber();
				if (attemptNumber == 2)
				{
					htmltext = "32758-02.html";
				}
				else if (attemptNumber == 3)
				{
					htmltext = "32758-03.html";
				}
			}
		}
		else
		{
			htmltext = "32758-04.html";
		}
		
		return htmltext;
	}
	
	/**
	 * This method is called when an {@code Npc} spawns in the world.<br>
	 * It initializes specific rooms or sets up timers based on the NPC ID.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		switch (npc.getId())
		{
			case SUMIEL:
			{
				_rooms.add(initRoom(npc));
				break;
			}
			case TREASURE_BOX:
			{
				npc.disableCoreAI(true);
				startScriptTimer("afterthat", 180000, npc);
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when a creature uses a skill during the minigame.<br>
	 * This method checks if the player used {@code SKILL_TORCH_LIGHT} on a burner.<br>
	 * It updates the room progress, handles success or failure conditions, and manages NPC behaviors.
	 * @param event The {@code OnCreatureSkillUse} event containing the caster and target information.
	 */
	public void onSkillUse(OnCreatureSkillUse event)
	{
		final MinigameRoom room = getRoomByParticipant(event.getCaster().asPlayer());
		if (room.getStarted() && (event.getSkill().getId() == SKILL_TORCH_LIGHT))
		{
			for (WorldObject obj : event.getTargets())
			{
				if ((obj != null) && obj.isNpc())
				{
					final Npc npc = obj.asNpc();
					if (npc.getId() == BURNER)
					{
						npc.doCast(TRIGGER_MIRAGE.getSkill());
						final int pos = room.getBurnerPos(npc);
						final int currentPot = room.getCurrentPot();
						if (pos == room.getOrder()[currentPot])
						{
							if (currentPot < 8)
							{
								npc.setDisplayEffect(1);
								npc.setWalking();
								startScriptTimer("off", 2000, npc);
								room.setCurrentPot(currentPot + 1);
							}
							else
							{
								addSpawn(TREASURE_BOX, room.getParticipant().getLocation(), true, 0);
								room.getManager().broadcastSay(ChatType.NPC_GENERAL, NpcStringId.OH_YOU_VE_SUCCEEDED);
								room.setCurrentPot(0);
								room.burnThemAll();
								startScriptTimer("off", 2000, room.getManager());
								startScriptTimer("end", 4000, room.getManager());
							}
						}
						else if (room.getAttemptNumber() == MAX_ATTEMPTS)
						{
							room.getManager().broadcastSay(ChatType.NPC_GENERAL, NpcStringId.AH_I_VE_FAILED_GOING_FURTHER_WILL_BE_DIFFICULT);
							room.burnThemAll();
							startScriptTimer("off", 2000, room.getManager());
							room.getParticipant().removeListenerIf(EventType.ON_CREATURE_SKILL_USE, listener -> listener.getOwner() == room);
							startScriptTimer("end", 4000, room.getManager());
						}
						else if (room.getAttemptNumber() < MAX_ATTEMPTS)
						{
							room.getManager().broadcastSay(ChatType.NPC_GENERAL, NpcStringId.AH_IS_THIS_FAILURE_BUT_IT_LOOKS_LIKE_I_CAN_KEEP_GOING);
							room.burnThemAll();
							startScriptTimer("off", 2000, room.getManager());
							room.setAttemptNumber(room.getAttemptNumber() + 1);
						}
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Initializes a new {@code MinigameRoom} instance.<br>
	 * This method finds and prepares the required burners near the manager.<br>
	 * It populates an array of {@code Npc} objects based on the {@code BURNER} ID.
	 * @param manager The {@code Npc} acting as the room manager.
	 * @return A new {@code MinigameRoom} containing the initialized burners.
	 */
	private MinigameRoom initRoom(Npc manager)
	{
		final Npc[] burners = new Npc[9];
		Npc lastSpawn;
		int potNumber = 0;
		for (Spawn spawn : SpawnTable.getInstance().getSpawns(BURNER))
		{
			lastSpawn = spawn.getLastSpawn();
			if ((potNumber <= 8) && LocationUtil.checkIfInRange(1000, manager, lastSpawn, false))
			{
				lastSpawn.setAutoAttackable(true);
				burners[potNumber++] = lastSpawn;
			}
		}
		
		return new MinigameRoom(burners, manager);
	}
	
	/**
	 * Finds a specific {@code MinigameRoom} based on its manager.<br>
	 * It searches through the list of all active rooms.<br>
	 * Returns {@code null} if no matching room is found.
	 * @param manager The {@code Npc} acting as the manager for the room.
	 * @return The corresponding {@code MinigameRoom} or {@code null}.
	 */
	private MinigameRoom getRoomByManager(Npc manager)
	{
		for (MinigameRoom room : _rooms)
		{
			if (room.getManager() == manager)
			{
				return room;
			}
		}
		
		return null;
	}
	
	/**
	 * Finds the {@code MinigameRoom} associated with a specific player.<br>
	 * It searches through all active rooms to find a match.
	 * @param participant The {@code Player} to search for.
	 * @return The matching {@code MinigameRoom} or {@code null} if no room is found.
	 */
	private MinigameRoom getRoomByParticipant(Player participant)
	{
		for (MinigameRoom room : _rooms)
		{
			if (room.getParticipant() == participant)
			{
				return room;
			}
		}
		
		return null;
	}
	
	/**
	 * An object that holds the participant, manager, burning order<br>
	 * and game status for each secret room into Monastery of Silence.
	 */
	private class MinigameRoom
	{
		private final Npc[] _burners;
		private final Npc _manager;
		private Player _participant;
		private boolean _started;
		private int _attemptNumber;
		private int _currentPot;
		private final int[] _order;
		private ConsumerEventListener _listener;
		
		public MinigameRoom(Npc[] burners, Npc manager)
		{
			_burners = burners;
			_manager = manager;
			_participant = null;
			_started = false;
			_attemptNumber = 1;
			_currentPot = 0;
			_order = new int[9];
		}
		
		/**
		 * Retrieve the burner position into the array
		 * @param npc the Npc burner
		 * @return the array index
		 */
		public int getBurnerPos(Npc npc)
		{
			for (int i = 0; i < 9; i++)
			{
				if (npc.equals(_burners[i]))
				{
					return i;
				}
			}
			
			return 0;
		}
		
		/**
		 * Burn all the pots into the room
		 */
		public void burnThemAll()
		{
			for (Npc burner : _burners)
			{
				burner.setDisplayEffect(1);
				burner.setWalking();
			}
		}
		
		/**
		 * Retrieve a list of burners
		 * @return An array of Npcs
		 */
		public Npc[] getBurners()
		{
			return _burners;
		}
		
		/**
		 * Retrieve the current game manager
		 * @return The Npc game instructor
		 */
		public Npc getManager()
		{
			return _manager;
		}
		
		/**
		 * Retrieve the current game participant
		 * @return The Player who is participating
		 */
		public Player getParticipant()
		{
			return _participant;
		}
		
		/**
		 * Set the current participant
		 * @param participant The Player participating
		 */
		public void setParticipant(Player participant)
		{
			_participant = participant;
		}
		
		/**
		 * Retrieves the MinigameRoom status
		 * @return {@code true} if the game is started, {@code false} otherwise
		 */
		public boolean getStarted()
		{
			return _started;
		}
		
		/**
		 * Set the MinigameRoom status
		 * @param started The game status {@code true} if the game is started, {@code false} otherwise
		 */
		public void setStarted(boolean started)
		{
			_started = started;
		}
		
		/**
		 * Retrieve the current burner position
		 * @return The array index
		 */
		public int getCurrentPot()
		{
			return _currentPot;
		}
		
		/**
		 * Set the current burner position
		 * @param pot The position
		 */
		public void setCurrentPot(int pot)
		{
			_currentPot = pot;
		}
		
		/**
		 * Retrieve the current attempt Number
		 * @return The attempt number
		 */
		public int getAttemptNumber()
		{
			return _attemptNumber;
		}
		
		/**
		 * Set the attempt number
		 * @param attempt attempt number
		 */
		public void setAttemptNumber(int attempt)
		{
			_attemptNumber = attempt;
		}
		
		/**
		 * Retrieve the burning order
		 * @return an array of Ids
		 */
		public int[] getOrder()
		{
			return _order;
		}
		
		/**
		 * Set a listener for player inside room
		 * @param listener
		 */
		public void setListener(ConsumerEventListener listener)
		{
			_listener = listener;
			_participant.addListener(listener);
		}
		
		/**
		 * Clean the room values
		 */
		public void clean()
		{
			if (_listener != null)
			{
				_participant.removeListener(_listener);
				_listener = null;
			}
			
			_manager.setTarget(null);
			setParticipant(null);
			setStarted(false);
			setAttemptNumber(1);
			setCurrentPot(0);
		}
	}
	
	/**
	 * This is the entry point for the {@code Minigame} class.<br>
	 * It initializes a new instance of the minigame script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Minigame();
	}
}
