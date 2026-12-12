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
package events.LuckyPig;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.ai.CreatureAI;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.data.SpawnTable;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.data.xml.MapRegionData;
import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.spawns.NpcSpawnTemplate;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.spawns.SpawnTemplate;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.managers.ItemManager;
import org.l2jmobius.gameserver.managers.ItemsOnGroundManager;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.taskmanagers.GameTimeTaskManager;
import org.l2jmobius.gameserver.taskmanagers.ItemsAutoDestroyTaskManager;

/**
 * Lucky Pig, the spirit that loves adena.<br>
 * The pigs live invisible in their zones; at 01:10, 07:10, 13:10 and 19:10 of the game clock every maker rolls a number and every pig rolls its own, and the pig that matches shows up, shouts and starts eating the piles of adena that the players leave on the ground.<br>
 * Every pile eaten makes it grow or shrink; after ten piles, or when a player asks it to stop after three, it pops and leaves a Wingless Lucky Pig that dies at the first hit and drops a prize according to the level of the pig and its size.<br>
 * A pig that nobody feeds for ten minutes goes away without a prize.<br>
 * The pigs are a long time event: config.xml says when it runs, and its makers only come up while it does.
 * @author Altur
 */
public class LuckyPig extends LongTimeEvent
{
	// NPCs
	private static final int LUCKY_PIG_80 = 2501;
	private static final int LUCKY_PIG_70 = 18665;
	private static final int LUCKY_PIG_52 = 18664;
	private static final int[] PIGS =
	{
		LUCKY_PIG_80,
		LUCKY_PIG_70,
		LUCKY_PIG_52,
	};
	private static final int WINGLESS_LUCKY_PIG = 2502;
	private static final int WINGLESS_LUCKY_PIG_HIGH = 2503;
	private static final int[] PRIZES =
	{
		WINGLESS_LUCKY_PIG,
		WINGLESS_LUCKY_PIG_HIGH,
	};
	
	// Skills, all of them display only
	private static final int FIREWORK = 5758; // grows
	private static final int SOUL_UNLEASH = 6037; // shrinks
	private static final int ENLARGE = 23325; // crosses a size step upwards
	private static final int REDUCE = 23326; // crosses a size step downwards
	private static final int CAST_TIME = 2000; // hit time of Enlarge and Reduce
	
	// Items
	private static final int[] PRIZE_A =
	{
		14678, // Neolithic Crystal - B
		14679, // Neolithic Crystal - A
		14680, // Neolithic Crystal - S
	};
	private static final int[] PRIZE_B_52 =
	{
		8755, // Top-Grade Life Stone: level 52
	};
	private static final int[] PRIZE_B_70 =
	{
		5577, // Red Soul Crystal - Stage 11
		5578, // Green Soul Crystal - Stage 11
		5579, // Blue Soul Crystal - Stage 11
	};
	private static final int[] PRIZE_B_80 =
	{
		9552, // Fire Crystal
		9553, // Water Crystal
		9554, // Earth Crystal
		9555, // Wind Crystal
		9556, // Dark Crystal
		9557, // Holy Crystal
	};
	
	// Misc
	private static final int[] EVENT_MINUTES =
	{
		70, // 01:10
		430, // 07:10
		790, // 13:10
		1150, // 19:10
	};
	private static final int EVENT_DELAY = 5000; // the maker tells its pigs five seconds after the hour
	private static final int LOOK_RANGE = 500;
	private static final int MIN_PILE = 900;
	private static final int EAT_RANGE = 60;
	private static final int FULL_PILES = 10;
	private static final int TALK_PILES = 3;
	private static final int BIG_SIZE = 5; // from here the prize is the high one
	private static final int STEP_SIZES[] =
	{
		2,
		5,
	};
	private static final int THINK_PERIOD = 2000;
	private static final int LOOK_EVERY = 5; // thinks between looks while following someone: ten seconds
	private static final int HUNGRY_DELAY = 10000;
	private static final int LIFE_TIME = 600000;
	private static final int PRIZE_LIFE_TIME = 600000;
	private static final int WANDER_ATTEMPTS = 3;
	private static final String SPAWN_FILE = "LuckyPigs.xml"; // the makers of the pigs, brought up by the event
	private static final String[] TIMERS =
	{
		"ROLL",
		"THINK",
		"LOOK_NOW",
		"HUNGRY",
		"DESPAWN"
	};
	
	private final Map<Integer, Pig> _pigs = new ConcurrentHashMap<>(); // object id of the pig -> its state
	
	private LuckyPig()
	{
		addSpawnId(PIGS);
		addFirstTalkId(PIGS);
		addMoveFinishedId(PIGS);
		addAttackId(PRIZES);
		setCreatureKillId(this::onPigDeath, PIGS);
		setCreatureKillId(this::onPrizeDeath, PRIZES);
		
		// The pigs are already in the world when the script is reloaded.
		for (int pigId : PIGS)
		{
			for (Spawn spawn : SpawnTable.getInstance().getSpawns(pigId))
			{
				for (Npc npc : spawn.getSpawnedNpcs())
				{
					if (npc.isSpawned() && !npc.isDead())
					{
						adopt(npc);
					}
				}
			}
		}
		
		// The event started inside the super constructor, before this class could listen: the makers and the clock come now.
		if (isEventPeriod())
		{
			wake();
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (player == null)
		{
			return null;
		}
		
		return onBypass(event, npc, player);
	}
	
	/**
	 * Runs the timers of the makers and the pigs: the clock rolls, and each pig thinks, looks, gets hungry or leaves.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (!isEventPeriod())
		{
			return; // a timer that fired while the event was stopping
		}
		
		if (event.equals("ROLL"))
		{
			startScriptTimer("ROLL", nextRollDelay(), false); // first of all: nothing below may leave us without a clock
			roll(null, null);
			return;
		}
		
		if (npc == null)
		{
			return;
		}
		
		final int objectId = npc.getObjectId();
		final Pig pig = _pigs.get(objectId);
		if ((pig == null) || pig._gone || !pig._visible)
		{
			return;
		}
		
		switch (event)
		{
			case "THINK":
			{
				final boolean busy;
				synchronized (pig)
				{
					pig._ticks++;
					busy = pig._target != 0;
				}
				
				if (busy)
				{
					if (!npc.isMoving())
					{
						tryEat(pig); // the move was refused or cut short: eat if it is at hand, forget it if not
					}
				}
				else if (npc.getAI().isFollowing())
				{
					if ((pig._ticks % LOOK_EVERY) == 0)
					{
						lookForAdena(pig);
					}
				}
				else
				{
					think(pig);
				}
				break;
			}
			case "LOOK_NOW":
			{
				think(pig);
				break;
			}
			case "HUNGRY":
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.LUCKY_I_WANT_TO_EAT_ADENA_GIVE_IT_TO_ME);
				break;
			}
			case "DESPAWN":
			{
				synchronized (pig)
				{
					if (pig._gone)
					{
						break;
					}
					
					pig._gone = true;
				}
				
				_pigs.remove(objectId);
				npc.setInvisible(true); // the same object is born again at the respawn, and it must be born invisible
				npc.deleteMe();
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * The event begins: the makers of the pigs come up, unless the pigs are already in the world, and the clock starts.
	 */
	@Override
	protected void startEvent()
	{
		super.startEvent();
		if (_initialized)
		{
			wake();
		}
	}
	
	/**
	 * The event ends: the clock stops, the pigs go away with their makers and the prizes still around live out their ten minutes.
	 */
	@Override
	protected void stopEvent()
	{
		super.stopEvent();
		for (String timer : TIMERS)
		{
			cancelScriptTimers(timer);
		}
		
		for (Pig pig : _pigs.values())
		{
			synchronized (pig)
			{
				pig._gone = true;
			}
		}
		
		_pigs.clear();
		for (SpawnTemplate maker : makers())
		{
			maker.despawnAll();
		}
	}
	
	/**
	 * Brings up the makers when no pig is in the world yet (a reload finds them already there) and starts the clock.
	 */
	private void wake()
	{
		boolean empty = true;
		for (int pigId : PIGS)
		{
			if (!SpawnTable.getInstance().getSpawns(pigId).isEmpty())
			{
				empty = false;
				break;
			}
		}
		
		if (empty)
		{
			for (SpawnTemplate maker : makers())
			{
				maker.spawnAll();
			}
		}
		
		startScriptTimer("ROLL", nextRollDelay(), false);
	}
	
	/**
	 * @return the spawns of the pigs, one per retail maker
	 */
	private static List<SpawnTemplate> makers()
	{
		return SpawnData.getInstance().getSpawns(template -> SPAWN_FILE.equals(template.getFile().getName()));
	}
	
	private String onBypass(String event, Npc npc, Player player)
	{
		final Pig pig = (npc != null) ? _pigs.get(npc.getObjectId()) : null;
		if (pig == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "hello":
			{
				return visible(pig) ? "luckpi_001.html" : null;
			}
			case "secret":
			{
				return visible(pig) ? "luckpi_002.html" : null;
			}
			case "stop":
			{
				if (!visible(pig))
				{
					return null;
				}
				
				final boolean enough;
				synchronized (pig)
				{
					enough = !pig._gone && (pig._piles >= TALK_PILES);
					if (enough)
					{
						pig._gone = true;
					}
				}
				
				if (!enough)
				{
					return "luckpi_003.html";
				}
				
				pop(pig, NpcStringId.LUCKY_NO_MORE_ADENA_OH_I_M_SO_HEAVY);
				return null;
			}
			case "gm_wake":
			{
				if (player.isGM())
				{
					reveal(pig);
				}
				
				return null;
			}
			case "gm_roll":
			{
				if (player.isGM())
				{
					roll(makerOf(npc), player);
				}
				
				return null;
			}
			default:
			{
				return null;
			}
		}
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		initPig(npc);
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Pig pig = _pigs.get(npc.getObjectId());
		if ((pig == null) || pig._gone)
		{
			return null;
		}
		
		if (pig._visible)
		{
			return "luckpi_001.html";
		}
		
		if (!player.isGM()) // only a GM can click an invisible pig
		{
			return null;
		}
		
		final SpawnTemplate maker = makerOf(npc);
		final StringBuilder html = new StringBuilder("<html><body>Lucky Pig (GM)<br>Maker: ");
		html.append((maker != null) ? maker.getName() : "none");
		html.append("<br>Piles ").append(pig._piles).append(", size ").append(pig._size).append("<br>");
		html.append("<a action=\"bypass -h Script LuckyPig gm_wake\">Wake this pig now</a><br>");
		html.append("<a action=\"bypass -h Script LuckyPig gm_roll\">Roll this maker now</a><br></body></html>");
		return html.toString();
	}
	
	@Override
	public void onMoveFinished(Npc npc)
	{
		final Pig pig = _pigs.get(npc.getObjectId());
		if ((pig == null) || pig._gone || !pig._visible)
		{
			return;
		}
		
		final boolean busy;
		final boolean firstWalk;
		synchronized (pig)
		{
			busy = pig._target != 0;
			firstWalk = pig._wander;
			pig._wander = false;
		}
		
		if (busy)
		{
			tryEat(pig);
		}
		else if (firstWalk)
		{
			think(pig); // the walk of the revelation is over: look around
		}
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (!npc.isDead())
		{
			npc.doDie(attacker); // the prize dies at the first hit; the drop comes with its death
		}
	}
	
	/**
	 * A pig killed by anything (a GM, a script) pops with its current size, as it does in retail whatever the cause of its death.
	 * @param event the death
	 */
	private void onPigDeath(OnCreatureDeath event)
	{
		final Npc npc = event.getTarget().asNpc();
		final int objectId = npc.getObjectId();
		final Pig pig = _pigs.get(objectId);
		if (pig == null)
		{
			return;
		}
		
		final boolean prize;
		final int size;
		synchronized (pig)
		{
			prize = pig._visible && !pig._gone;
			pig._gone = true;
			size = pig._size;
		}
		
		_pigs.remove(objectId);
		npc.setInvisible(true); // no corpse, and the object is born again invisible
		if (prize)
		{
			spawnPrize(npc, size);
		}
	}
	
	/**
	 * The Wingless Lucky Pig drops its prize whoever the killer, once.
	 * @param event the death
	 */
	private void onPrizeDeath(OnCreatureDeath event)
	{
		final Npc prize = event.getTarget().asNpc();
		final int level;
		final int size;
		synchronized (prize)
		{
			final NpcVariables variables = prize.getVariables();
			if (variables.getInt("DONE", 0) != 0)
			{
				return;
			}
			
			variables.set("DONE", 1);
			level = variables.getInt("LEVEL", 0);
			size = variables.getInt("SIZE", 0);
		}
		
		if (level == 0)
		{
			return; // a prize spawned by a GM: no pig behind it, nothing to give
		}
		
		final int grade = (level == 52) ? 0 : ((level == 70) ? 1 : 2);
		if (size >= BIG_SIZE)
		{
			dropLoose(prize, PRIZE_A[grade], 1);
			return;
		}
		
		dropLoose(prize, getRandomEntry((grade == 0) ? PRIZE_B_52 : ((grade == 1) ? PRIZE_B_70 : PRIZE_B_80)), (size >= STEP_SIZES[0]) ? 2 : 1);
	}
	
	/**
	 * Milliseconds until the next 01:10, 07:10, 13:10 or 19:10 of the game clock, plus the five seconds the maker waits.
	 * @return the delay
	 */
	private static long nextRollDelay()
	{
		final int ticksPerMinute = GameTimeTaskManager.TICKS_PER_IG_DAY / (24 * 60);
		final int ticks = GameTimeTaskManager.getInstance().getGameTicks() % GameTimeTaskManager.TICKS_PER_IG_DAY;
		int target = (EVENT_MINUTES[0] * ticksPerMinute) + GameTimeTaskManager.TICKS_PER_IG_DAY; // the first of the next game day, unless one is still ahead today
		for (int minute : EVENT_MINUTES)
		{
			if ((minute * ticksPerMinute) > ticks)
			{
				target = minute * ticksPerMinute;
				break;
			}
		}
		
		return ((long) (target - ticks) * GameTimeTaskManager.MILLIS_IN_TICK) + EVENT_DELAY;
	}
	
	/**
	 * Every maker rolls one number and every one of its invisible pigs rolls its own: the pig that matches shows up.
	 * @param onlyMaker only the pigs of this maker, or every maker when null
	 * @param gm the GM who asked, told the numbers, or null on the hourly roll
	 */
	private void roll(SpawnTemplate onlyMaker, Player gm)
	{
		final Map<SpawnTemplate, Integer> numbers = new HashMap<>();
		for (Pig pig : _pigs.values())
		{
			final Npc npc = pig._npc;
			final int objectId = npc.getObjectId();
			try
			{
				if (!npc.isSpawned())
				{
					_pigs.remove(objectId); // gone without dying, unspawned by a GM
					continue;
				}
				
				final SpawnTemplate maker = makerOf(npc);
				if ((maker == null) || ((onlyMaker != null) && (maker != onlyMaker)) || pig._visible || pig._gone)
				{
					continue;
				}
				
				final int rate = npc.getParameters().getInt("RandRate", 0);
				if (rate <= 0)
				{
					continue; // warned once when the pig was born
				}
				
				final String makerName = maker.getName();
				final int number = numbers.computeIfAbsent(maker, m -> Rnd.get(rate)); // one number per maker, 0 to rate - 1
				final int mine = Rnd.get(rate) + 1; // 1 to rate: the retail odds
				if (gm != null)
				{
					gm.sendMessage("LuckyPig: " + makerName + " rolled " + number + ", pig " + objectId + " rolled " + mine);
				}
				
				if (mine == number)
				{
					reveal(pig);
					LOGGER.info(getClass().getSimpleName() + ": " + makerName + " rolled " + number + ", " + npc + " revealed.");
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Roll of " + npc + " failed.", e);
			}
		}
		
		if ((gm != null) && (onlyMaker == null))
		{
			gm.sendMessage("LuckyPig: this pig has no maker.");
		}
	}
	
	/**
	 * A pig is born, or born again, invisible and harmless.
	 * @param npc the pig
	 */
	private void initPig(Npc npc)
	{
		npc.setInvisible(true);
		npc.disableCoreAI(true);
		npc.setRandomWalking(false);
		npc.setAutoAttackable(false);
		npc.setInvul(true);
		npc.asAttackable().setCanReturnToSpawnPoint(false);
		npc.setWalking();
		_pigs.put(npc.getObjectId(), new Pig(npc)); // the object id repeats between the lives of one pig
		
		final SpawnTemplate maker = makerOf(npc);
		if ((maker != null) && (npc.getParameters().getInt("RandRate", 0) <= 0))
		{
			LOGGER.warning(getClass().getSimpleName() + ": " + maker.getName() + " has no RandRate, its pigs will never roll.");
		}
	}
	
	/**
	 * Takes over a pig that was already in the world when the script loaded: a visible one keeps its piles, its size and what is left of its time.
	 * @param npc the pig
	 */
	private void adopt(Npc npc)
	{
		initPig(npc);
		if (npc.isInvisible())
		{
			return;
		}
		
		final Pig pig = _pigs.get(npc.getObjectId());
		final NpcVariables variables = npc.getVariables();
		final long now = System.currentTimeMillis();
		synchronized (pig)
		{
			pig._visible = true;
			pig._piles = variables.getInt("PILES", 0);
			pig._size = variables.getInt("SIZE", 0);
			pig._step = variables.getInt("STEP", 0);
			pig._revealed = variables.getLong("REVEALED", now);
		}
		
		startScriptTimer("THINK", THINK_PERIOD, npc, true);
		startScriptTimer("DESPAWN", Math.max(1000, LIFE_TIME - (now - pig._revealed)), npc, false);
	}
	
	/**
	 * The pig shows up: shouts to its whole map region, takes one short walk and starts looking for adena.
	 * @param pig the pig
	 */
	private void reveal(Pig pig)
	{
		final Npc npc = pig._npc;
		synchronized (pig)
		{
			if (pig._visible || pig._gone)
			{
				return;
			}
			
			pig._visible = true;
			pig._wander = true;
			pig._revealed = System.currentTimeMillis();
			mirror(pig);
		}
		
		npc.setInvisible(false); // before the shout: nobody hears an invisible npc
		final MapRegionData regions = MapRegionData.getInstance();
		final int region = regions.getMapRegionLocId(npc);
		final int instanceId = npc.getInstanceId();
		final NpcSay shout = new NpcSay(npc, ChatType.NPC_SHOUT, NpcStringId.LUCKY_I_M_LUCKY_THE_SPIRIT_THAT_LOVES_ADENA);
		for (Player player : World.getPlayers())
		{
			if ((region == regions.getMapRegionLocId(player)) && (player.getInstanceId() == instanceId))
			{
				player.sendPacket(shout);
			}
		}
		
		final Location walk = wanderLocation(npc);
		synchronized (pig)
		{
			npc.setWalking();
			if (walk != null)
			{
				npc.getAI().setIntentionMoveTo(walk);
			}
			else
			{
				pig._wander = false;
			}
		}
		
		startScriptTimer("THINK", THINK_PERIOD, npc, true);
		startScriptTimer("HUNGRY", HUNGRY_DELAY, npc, false);
		startScriptTimer("DESPAWN", LIFE_TIME, npc, false);
		if (walk == null)
		{
			think(pig);
		}
	}
	
	/**
	 * The same short walk a monster takes when idle, inside the territory of the spawn.
	 * @param npc the pig
	 * @return where to walk, or null when no point of the roll falls inside the territory
	 */
	private static Location wanderLocation(Npc npc)
	{
		final Spawn spawn = npc.getSpawn();
		final int fromX = npc.getX();
		final int fromY = npc.getY();
		final int fromZ = npc.getZ();
		for (int i = 0; i < WANDER_ATTEMPTS; i++)
		{
			final int deltaX = Rnd.get(NpcConfig.MAX_DRIFT_RANGE * 2);
			int deltaY = Rnd.get(deltaX, NpcConfig.MAX_DRIFT_RANGE * 2);
			deltaY = (int) Math.sqrt((deltaY * deltaY) - (deltaX * deltaX));
			final int x = (deltaX + fromX) - NpcConfig.MAX_DRIFT_RANGE;
			final int y = (deltaY + fromY) - NpcConfig.MAX_DRIFT_RANGE;
			if ((spawn != null) && !spawn.isInsideSpawnTerritory(x, y))
			{
				continue;
			}
			
			final Location location = GeoEngine.getInstance().getValidLocation(fromX, fromY, fromZ, x, y, fromZ, npc.getInstanceWorld());
			if ((spawn == null) || spawn.isInsideSpawnTerritory(location.getX(), location.getY()))
			{
				return location;
			}
		}
		
		return null;
	}
	
	/**
	 * Nothing to do: first a pile of adena, and if there is none, a player to follow.
	 * @param pig the pig
	 */
	private void think(Pig pig)
	{
		if (!lookForAdena(pig))
		{
			lookForPlayer(pig);
		}
	}
	
	/**
	 * Goes for the nearest pile of adena worth eating within reach.
	 * @param pig the pig
	 * @return false when there is none and the pig is free
	 */
	private static boolean lookForAdena(Pig pig)
	{
		final Npc npc = pig._npc;
		synchronized (pig)
		{
			if (pig._gone || (pig._target != 0))
			{
				return true;
			}
			
			pig._failed.removeIf(id ->
			{
				final WorldObject object = World.findObject(id);
				return (object == null) || !object.isSpawned();
			});
			
			Item best = null;
			for (Item item : World.getVisibleObjectsInRange(npc, Item.class, LOOK_RANGE))
			{
				if (!item.isSpawned() || (item.getId() != Inventory.ADENA_ID) || (item.getCount() < MIN_PILE) || pig._failed.contains(item.getObjectId()) || item.getDropProtection().isProtected())
				{
					continue;
				}
				
				if ((best == null) || (npc.calculateDistance3D(item) < npc.calculateDistance3D(best)))
				{
					best = item;
				}
			}
			
			if (best == null)
			{
				return false;
			}
			
			pig._target = best.getObjectId();
			npc.setRunning();
			npc.getAI().setIntentionMoveTo(new Location(best.getX(), best.getY(), best.getZ())); // drops the follow, if any
		}
		
		return true;
	}
	
	/**
	 * Follows the nearest player in sight, as long as there is no pile to go for.
	 * @param pig the pig
	 */
	private static void lookForPlayer(Pig pig)
	{
		final Npc npc = pig._npc;
		final CreatureAI ai = npc.getAI();
		synchronized (pig)
		{
			if (pig._gone || (pig._target != 0) || ai.isFollowing())
			{
				return;
			}
			
			Player best = null;
			for (Player player : World.getVisibleObjectsInRange(npc, Player.class, npc.getTemplate().getAggroRange()))
			{
				if (player.isInvisible() || player.isDead() || (player.getInstanceWorld() != npc.getInstanceWorld()))
				{
					continue;
				}
				
				if ((best == null) || (npc.calculateDistance3D(player) < npc.calculateDistance3D(best)))
				{
					best = player;
				}
			}
			
			if (best != null)
			{
				npc.setRunning();
				ai.setIntentionFollow(best);
			}
		}
	}
	
	/**
	 * The pig has arrived, or gave up moving: eats the pile if it is at hand, forgets it if it is out of reach.
	 * @param pig the pig
	 */
	private void tryEat(Pig pig)
	{
		final Npc npc = pig._npc;
		final Integer id;
		synchronized (pig)
		{
			if (pig._gone)
			{
				return;
			}
			
			id = Integer.valueOf(pig._target);
			pig._target = 0;
			npc.setWalking();
		}
		
		if (id.intValue() == 0)
		{
			return;
		}
		
		final WorldObject object = World.findObject(id.intValue());
		if ((object == null) || !object.isItem() || !object.isSpawned())
		{
			return; // somebody took it: the next think looks again
		}
		
		if (npc.calculateDistance3D(object) > EAT_RANGE)
		{
			synchronized (pig)
			{
				pig._failed.add(id); // out of reach: not again while it lies there
			}
			return;
		}
		
		final Item item = (Item) object;
		synchronized (item) // the same lock a player takes to pick it up
		{
			if (!item.isSpawned())
			{
				return;
			}
			
			item.pickupMe(npc); // the pile flies to the pig
		}
		
		if (GeneralConfig.SAVE_DROPPED_ITEM)
		{
			ItemsOnGroundManager.getInstance().removeObject(item);
		}
		
		ItemManager.destroyItem(ItemProcessType.NONE, item, null, npc);
		onPileEaten(pig);
	}
	
	/**
	 * One more pile: the pig grows, shrinks or nothing, says so, and pops when it is full.
	 * @param pig the pig
	 */
	private void onPileEaten(Pig pig)
	{
		final Npc npc = pig._npc;
		int skill = 0;
		NpcStringId say = null;
		boolean full = false;
		synchronized (pig)
		{
			if (pig._gone)
			{
				return;
			}
			
			pig._piles++;
			final CreatureAI ai = npc.getAI();
			ai.stopFollow(); // every pile clears the follow
			ai.setIntentionActive();
			npc.setWalking();
			if (pig._piles >= FULL_PILES)
			{
				full = true;
				pig._gone = true;
			}
			else
			{
				final int chance = Rnd.get(100);
				if (chance < 50)
				{
					pig._size++;
					say = NpcStringId.YUMMY_THANKS_LUCKY;
					skill = FIREWORK;
				}
				else if (chance < 99)
				{
					pig._size--;
					say = NpcStringId.GRRRR_YUCK;
					skill = SOUL_UNLEASH;
				}
				
				if (skill != 0)
				{
					final int step = (pig._size >= STEP_SIZES[1]) ? 2 : ((pig._size >= STEP_SIZES[0]) ? 1 : 0);
					if (step > pig._step)
					{
						skill = ENLARGE;
					}
					else if (step < pig._step)
					{
						skill = REDUCE;
					}
					
					pig._step = step;
				}
			}
			
			mirror(pig);
		}
		
		if (full)
		{
			pop(pig, NpcStringId.LUCKY_I_M_FULL_THANKS_FOR_THE_YUMMY_ADENA_OH_I_M_SO_HEAVY);
			return;
		}
		
		if ((skill == ENLARGE) || (skill == REDUCE))
		{
			npc.broadcastPacket(new MagicSkillUse(npc, npc, skill, 1, CAST_TIME, 0));
			npc.broadcastSay(ChatType.NPC_GENERAL, say);
			startScriptTimer("LOOK_NOW", CAST_TIME, npc, false); // busy casting until then
			return;
		}
		
		if (skill != 0)
		{
			npc.broadcastPacket(new MagicSkillUse(npc, npc, skill, 1, 0, 0));
			npc.broadcastSay(ChatType.NPC_GENERAL, say);
		}
		
		think(pig);
	}
	
	/**
	 * The pig says its last word, vanishes and leaves the Wingless Lucky Pig. Called with the pig already claimed as gone.
	 * @param pig the pig
	 * @param say the last word
	 */
	private void pop(Pig pig, NpcStringId say)
	{
		final Npc npc = pig._npc;
		npc.broadcastSay(ChatType.NPC_GENERAL, say);
		final int size;
		synchronized (pig)
		{
			size = pig._size;
		}
		
		_pigs.remove(npc.getObjectId());
		final Location where = npc.getLocation();
		final int level = npc.getLevel();
		npc.setInvisible(true); // no corpse, and the object is born again invisible
		npc.deleteMe();
		spawnPrize(where, level, size);
	}
	
	private void spawnPrize(Npc pig, int size)
	{
		spawnPrize(pig.getLocation(), pig.getLevel(), size);
	}
	
	/**
	 * The Wingless Lucky Pig is born just above where the pig was, remembering the level of the pig and its size.
	 * @param where where the pig was
	 * @param level the level of the pig
	 * @param size the size of the pig
	 */
	private void spawnPrize(Location where, int level, int size)
	{
		final Npc prize = addSpawn((size >= BIG_SIZE) ? WINGLESS_LUCKY_PIG_HIGH : WINGLESS_LUCKY_PIG, where.getX(), where.getY(), where.getZ() + 20, 0, false, PRIZE_LIFE_TIME);
		if (prize == null)
		{
			LOGGER.warning(getClass().getSimpleName() + ": The prize of the pig at " + where + " could not be spawned.");
			return;
		}
		
		prize.setRandomWalking(false);
		prize.disableCoreAI(true);
		synchronized (prize)
		{
			final NpcVariables variables = prize.getVariables();
			variables.set("LEVEL", level);
			variables.set("SIZE", size);
		}
		
		prize.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.OH_MY_WINGS_DISAPPEARED_ARE_YOU_GONNA_HIT_ME_IF_YOU_HIT_ME_I_LL_THROW_UP_EVERYTHING_THAT_I_ATE);
	}
	
	/**
	 * Leaves the prize on the ground, free for anyone: the retail drop has no owner.
	 * @param prize the Wingless Lucky Pig
	 * @param itemId the item
	 * @param count how many
	 */
	private void dropLoose(Npc prize, int itemId, int count)
	{
		final ItemTemplate template = ItemData.getInstance().getTemplate(itemId);
		if (template == null)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Unknown prize item " + itemId + ".");
			return;
		}
		
		final boolean stackable = template.isStackable();
		final int pieces = stackable ? 1 : count;
		final int each = stackable ? count : 1;
		for (int i = 0; i < pieces; i++)
		{
			final Item item = ItemManager.createItem(ItemProcessType.NONE, itemId, each, null, prize);
			if (item == null)
			{
				return;
			}
			
			item.dropMe(prize, (prize.getX() + Rnd.get((Npc.RANDOM_ITEM_DROP_LIMIT * 2) + 1)) - Npc.RANDOM_ITEM_DROP_LIMIT, (prize.getY() + Rnd.get((Npc.RANDOM_ITEM_DROP_LIMIT * 2) + 1)) - Npc.RANDOM_ITEM_DROP_LIMIT, prize.getZ() + 20);
			if (!GeneralConfig.LIST_PROTECTED_ITEMS.contains(itemId) && (GeneralConfig.AUTODESTROY_ITEM_AFTER > 0) && !template.hasExImmediateEffect())
			{
				ItemsAutoDestroyTaskManager.getInstance().addItem(item);
			}
		}
	}
	
	/**
	 * Copies the counters to the variables of the npc, so that a reload of the script finds them. Called with the lock of the pig.
	 * @param pig the pig
	 */
	private static void mirror(Pig pig)
	{
		final NpcVariables variables = pig._npc.getVariables();
		variables.set("PILES", pig._piles);
		variables.set("SIZE", pig._size);
		variables.set("STEP", pig._step);
		variables.set("REVEALED", pig._revealed);
	}
	
	private static boolean visible(Pig pig)
	{
		return pig._visible && !pig._gone;
	}
	
	private static SpawnTemplate makerOf(Npc npc)
	{
		final Spawn spawn = npc.getSpawn();
		final NpcSpawnTemplate template = (spawn != null) ? spawn.getNpcSpawnTemplate() : null;
		return (template != null) ? template.getSpawnTemplate() : null;
	}
	
	/**
	 * One Lucky Pig: what it has eaten, how big it is and what it is doing.
	 */
	private static class Pig
	{
		private final Npc _npc;
		private final Set<Integer> _failed = new HashSet<>(); // piles it could not reach
		private boolean _visible;
		private boolean _gone;
		private boolean _wander;
		private int _piles;
		private int _size;
		private int _step;
		private int _target; // object id of the pile it goes for, 0 for none
		private int _ticks;
		private long _revealed;
		
		protected Pig(Npc npc)
		{
			_npc = npc;
		}
	}
	
	public static void main(String[] args)
	{
		new LuckyPig();
	}
}
