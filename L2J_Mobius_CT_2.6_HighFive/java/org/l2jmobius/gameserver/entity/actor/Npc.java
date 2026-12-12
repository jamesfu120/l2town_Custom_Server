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
package org.l2jmobius.gameserver.entity.actor;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.cache.HtmCache;
import org.l2jmobius.gameserver.config.FeatureConfig;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.RatesConfig;
import org.l2jmobius.gameserver.config.ServerConfig;
import org.l2jmobius.gameserver.config.custom.FakePlayersConfig;
import org.l2jmobius.gameserver.config.custom.PrivateStoreRangeConfig;
import org.l2jmobius.gameserver.config.custom.PvpAnnounceConfig;
import org.l2jmobius.gameserver.config.custom.PvpRewardItemConfig;
import org.l2jmobius.gameserver.data.xml.DynamicExpRateData;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Team;
import org.l2jmobius.gameserver.entity.actor.enums.npc.AISkillScope;
import org.l2jmobius.gameserver.entity.actor.enums.npc.AIType;
import org.l2jmobius.gameserver.entity.actor.enums.npc.RaidBossStatus;
import org.l2jmobius.gameserver.entity.actor.holders.npc.FakePlayerHolder;
import org.l2jmobius.gameserver.entity.actor.instance.ClanHallManager;
import org.l2jmobius.gameserver.entity.actor.instance.Doorman;
import org.l2jmobius.gameserver.entity.actor.instance.Fisherman;
import org.l2jmobius.gameserver.entity.actor.instance.Merchant;
import org.l2jmobius.gameserver.entity.actor.instance.Teleporter;
import org.l2jmobius.gameserver.entity.actor.instance.Trainer;
import org.l2jmobius.gameserver.entity.actor.instance.Warehouse;
import org.l2jmobius.gameserver.entity.actor.stat.NpcStat;
import org.l2jmobius.gameserver.entity.actor.status.NpcStatus;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.spawns.NpcSpawnTemplate;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.type.TownZone;
import org.l2jmobius.gameserver.handler.BypassHandler;
import org.l2jmobius.gameserver.handler.IBypassHandler;
import org.l2jmobius.gameserver.managers.CHSiegeManager;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.DatabaseSpawnManager;
import org.l2jmobius.gameserver.managers.FakePlayerChatManager;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.ItemManager;
import org.l2jmobius.gameserver.managers.TownManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcCanBeSeen;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcEventReceived;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcSkillFinished;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcSpawn;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcTeleport;
import org.l2jmobius.gameserver.mechanics.events.returns.TerminateReturn;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.script.ScriptTimer;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSignsFestival;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.siege.clanhalls.SiegableHall;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.AbstractNpcInfo;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.ExChangeNpcState;
import org.l2jmobius.gameserver.network.serverpackets.ExPrivateStoreSetWholeMsg;
import org.l2jmobius.gameserver.network.serverpackets.FakePlayerInfo;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreMsgBuy;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreMsgSell;
import org.l2jmobius.gameserver.network.serverpackets.RecipeShopMsg;
import org.l2jmobius.gameserver.network.serverpackets.Ride;
import org.l2jmobius.gameserver.network.serverpackets.ServerObjectInfo;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.taskmanagers.DecayTaskManager;
import org.l2jmobius.gameserver.taskmanagers.ItemsAutoDestroyTaskManager;
import org.l2jmobius.gameserver.taskmanagers.WalkingTaskManager;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class represents a Non-Player-Creature in the world.<br>
 * It can be a monster or a friendly creature.<br>
 * It uses a template to fetch some static values.
 */
public class Npc extends Creature
{
	/** The interaction distance of the Npc(is used as offset in MovetoLocation method) */
	public static final int INTERACTION_DISTANCE = 250;
	/** Maximum distance where the drop may appear given this NPC position. */
	public static final int RANDOM_ITEM_DROP_LIMIT = 70;
	/** Ids of NPCs that see creatures through the OnCreatureSee event. */
	private static final Set<Integer> CREATURE_SEE_IDS = ConcurrentHashMap.newKeySet();
	/** The Spawn object that manage this Npc */
	private Spawn _spawn;
	/** The flag to specify if this Npc is busy */
	private boolean _isBusy = false;
	/** The busy message for this Npc */
	private String _busyMessage = "";
	/** True if endDecayTask has already been called */
	private volatile boolean _isDecayed = false;
	/** The castle index in the array of Castle this Npc belongs to */
	private int _castleIndex = -2;
	/** The fortress index in the array of Fort this Npc belongs to */
	private int _fortIndex = -2;
	private boolean _isInTown = false;
	/** True if this Npc is autoattackable **/
	private boolean _isAutoAttackable = false;
	/** Time of last social packet broadcast */
	private long _lastSocialBroadcast = 0;
	/** Minimum interval between social packets */
	private static final int MINIMUM_SOCIAL_INTERVAL = 6000;
	/** Time of next random animation */
	private long _nextRandomAnimationTime = 0;
	/** Support for random animation switching */
	private boolean _isRandomAnimationEnabled = true;
	private boolean _isRandomWalkingEnabled = true;
	private boolean _isWalker = false;
	private boolean _isTalkable = getTemplate().isTalkable();
	private final boolean _isQuestMonster = getTemplate().isQuestMonster();
	private final boolean _isFakePlayer = getTemplate().isFakePlayer();
	private boolean _dismounted = false; // A mounted fake player that has been dismounted at runtime.
	
	private int _currentLHandId; // Normally this shouldn't change from the template, but there exist exceptions.
	private int _currentRHandId; // Normally this shouldn't change from the template, but there exist exceptions.
	private int _currentEnchant; // Normally this shouldn't change from the template, but there exist exceptions.
	private float _currentCollisionHeight; // Used for npc grow effect skills.
	private float _currentCollisionRadius; // Used for npc grow effect skills.
	private int _crestClanId = 0; // Clan whose crest the NPC shows, used by clan hall battle NPCs.
	
	private int _soulshotamount = 0;
	private int _spiritshotamount = 0;
	private int _displayEffect = 0;
	
	private int _shotsMask = 0;
	private int _killingBlowWeaponId;
	
	private StatSet _params;
	private volatile int _scriptValue = 0;
	private RaidBossStatus _raidStatus;
	
	/** Map of summoned NPCs by this NPC. */
	private Map<Integer, Npc> _summonedNpcs = null;
	
	private final List<ScriptTimer> _scriptTimers = new ArrayList<>();
	
	/**
	 * Creates a new {@code Npc} instance based on the provided template.<br>
	 * This constructor initializes the NPC's stats, status, and equipment.<br>
	 * It also sets up collision data and flying properties.
	 * @param template The {@code NpcTemplate} used to define the NPC's properties.
	 */
	public Npc(NpcTemplate template)
	{
		// Call the Creature constructor to set the _template of the Creature, copy skills from template to object.
		// and link _calculators to NPC_STD_CALCULATOR.
		super(template);
		setInstanceType(InstanceType.Npc);
		initCharStatusUpdateValues();
		
		// Initialize the "current" equipment.
		_currentLHandId = getTemplate().getLHandId();
		_currentRHandId = getTemplate().getRHandId();
		_currentEnchant = NpcConfig.ENABLE_RANDOM_ENCHANT_EFFECT ? Rnd.get(4, 21) : getTemplate().getWeaponEnchant();
		
		// Initialize the "current" collisions.
		_currentCollisionHeight = getTemplate().getFCollisionHeight();
		_currentCollisionRadius = getTemplate().getFCollisionRadius();
		setFlying(template.isFlying());
	}
	
	/**
	 * Creates a new {@code Npc} instance using its unique identifier.<br>
	 * This constructor retrieves the corresponding template from {@code NpcData}.
	 * @param npcId The unique ID of the NPC to load.
	 */
	public Npc(int npcId)
	{
		this(NpcData.getInstance().getTemplate(npcId));
	}
	
	/**
	 * Retrieves the soul shot chance for this {@code Npc}.<br>
	 * This value is fetched from the associated {@code NpcTemplate}.
	 * @return The soul shot chance as an {@code int}.
	 */
	public int getSoulShotChance()
	{
		return getTemplate().getSoulShotChance();
	}
	
	/**
	 * Retrieves the spirit shot chance for this {@code Npc}.<br>
	 * This value is fetched from the associated {@code NpcTemplate}.
	 * @return The spirit shot chance as an {@code int}.
	 */
	public int getSpiritShotChance()
	{
		return getTemplate().getSpiritShotChance();
	}
	
	/**
	 * Retrieves the minimum skill chance for this {@code Npc}.<br>
	 * This value is fetched from the associated {@code NpcTemplate}.
	 * @return The minimum skill chance as an {@code int}.
	 */
	public int getMinSkillChance()
	{
		return getTemplate().getMinSkillChance();
	}
	
	/**
	 * Retrieves the maximum skill chance for this {@code Npc}.<br>
	 * This value is fetched from the associated {@code NpcTemplate}.
	 * @return The maximum skill chance as an {@code int}.
	 */
	public int getMaxSkillChance()
	{
		return getTemplate().getMaxSkillChance();
	}
	
	/**
	 * Checks if the NPC should use a skill based on a random chance.<br>
	 * It compares a random number against the range defined in the template.
	 * @return {@code true} if the skill is triggered, {@code false} otherwise.
	 */
	public boolean hasSkillChance()
	{
		return Rnd.get(100) < Rnd.get(getMinSkillChance(), getMaxSkillChance());
	}
	
	/**
	 * Checks if this NPC is allowed to move.<br>
	 * This method retrieves the movement status from the {@code NpcTemplate}.
	 * @return {@code true} if the NPC can move, {@code false} otherwise.
	 */
	public boolean canMove()
	{
		return getTemplate().canMove();
	}
	
	/**
	 * Checks if the NPC belongs to the chaos faction.<br>
	 * This method retrieves the status from the associated {@code NpcTemplate}.
	 * @return {@code true} if the NPC is chaos, {@code false} otherwise.
	 */
	public boolean isChaos()
	{
		return getTemplate().isChaos();
	}
	
	/**
	 * Retrieves the list of long range skills for this NPC.<br>
	 * This method fetches skills from the {@code NpcTemplate}.
	 * @return a {@code List} of {@code Skill} objects.
	 */
	public List<Skill> getLongRangeSkills()
	{
		return getTemplate().getAISkills(AISkillScope.LONG_RANGE);
	}
	
	/**
	 * Retrieves the list of short range skills for this NPC.<br>
	 * This method fetches skills from the {@code NpcTemplate}.
	 * @return a {@code List} of {@code Skill} objects.
	 */
	public List<Skill> getShortRangeSkills()
	{
		return getTemplate().getAISkills(AISkillScope.SHORT_RANGE);
	}
	
	/**
	 * Triggers a social action animation for nearby players.<br>
	 * This method broadcasts the animation to all known players.<br>
	 * It ensures that actions are only sent after a minimum time interval has passed.
	 * @param animationId The unique identifier of the animation to play.
	 */
	public void onRandomAnimation(int animationId)
	{
		// Send a packet SocialAction to all Player in the _KnownPlayers of the Npc.
		final long now = System.currentTimeMillis();
		if ((now - _lastSocialBroadcast) > MINIMUM_SOCIAL_INTERVAL)
		{
			_lastSocialBroadcast = now;
			broadcastSocialAction(animationId);
		}
	}
	
	/**
	 * Retrieves the time the next random animation is due.
	 * @return The next random animation time in milliseconds.
	 */
	public long getNextRandomAnimationTime()
	{
		return _nextRandomAnimationTime;
	}
	
	/**
	 * Sets the time the next random animation is due.
	 * @param time The next random animation time in milliseconds.
	 */
	public void setNextRandomAnimationTime(long time)
	{
		_nextRandomAnimationTime = time;
	}
	
	/**
	 * Checks if the NPC is allowed to play random animations.<br>
	 * This depends on the server configuration and the AI type.
	 * @return {@code true} if random animations are enabled, {@code false} otherwise.
	 */
	public boolean hasRandomAnimation()
	{
		return ((GeneralConfig.MAX_NPC_ANIMATION > 0) && isRandomAnimationEnabled() && (getAiType() != AIType.CORPSE) && !isFakePlayer());
	}
	
	/**
	 * Enables or disables random animations for this NPC.<br>
	 * Set to {@code true} to allow random animations.<br>
	 * Set to {@code false} to prevent them.
	 * @param value The boolean state to set for random animations.
	 */
	public void setRandomAnimation(boolean value)
	{
		_isRandomAnimationEnabled = value;
	}
	
	/**
	 * Checks if random animations are enabled for this NPC.<br>
	 * This returns {@code false} if the entity is a fake player.
	 * @return {@code true} if enabled and not a fake player, {@code false} otherwise.
	 */
	public boolean isRandomAnimationEnabled()
	{
		return !_isFakePlayer && _isRandomAnimationEnabled;
	}
	
	/**
	 * Enables or disables the random walking behavior for this NPC.<br>
	 * Set to {@code true} to allow the NPC to move randomly.<br>
	 * Set to {@code false} to keep the NPC stationary.
	 * @param enabled The state of the random walking feature.
	 */
	public void setRandomWalking(boolean enabled)
	{
		_isRandomWalkingEnabled = enabled;
	}
	
	/**
	 * Checks if the random walking feature is currently active.<br>
	 * This determines whether the NPC will move randomly around its area.
	 * @return {@code true} if random walking is enabled, {@code false} otherwise.
	 */
	public boolean isRandomWalkingEnabled()
	{
		return _isRandomWalkingEnabled;
	}
	
	/**
	 * Retrieves the statistics for this NPC.<br>
	 * This method returns the {@code NpcStat} object associated with the entity.
	 * @return the {@code NpcStat} of the NPC.
	 */
	@Override
	public NpcStat getStat()
	{
		return (NpcStat) super.getStat();
	}
	
	/**
	 * Initializes the character statistics for this {@code Npc}.<br>
	 * This method creates and sets a new {@code NpcStat} object.
	 */
	@Override
	public void initCharStat()
	{
		setStat(new NpcStat(this));
	}
	
	/**
	 * Retrieves the current status of this {@code Npc}.<br>
	 * This method returns the status inherited from the parent class.
	 * @return the current {@code NpcStatus} of the entity.
	 */
	@Override
	public NpcStatus getStatus()
	{
		return (NpcStatus) super.getStatus();
	}
	
	/**
	 * Initializes the status of this {@code Npc}.<br>
	 * This method creates a new {@code NpcStatus} object and assigns it to the current instance.
	 */
	@Override
	public void initCharStatus()
	{
		setStatus(new NpcStatus(this));
	}
	
	/**
	 * Retrieves the {@code NpcTemplate} associated with this NPC.<br>
	 * This template contains the base data for the entity.
	 * @return The {@code NpcTemplate} of this NPC.
	 */
	@Override
	public NpcTemplate getTemplate()
	{
		return (NpcTemplate) super.getTemplate();
	}
	
	/**
	 * Retrieves the unique identifier for this {@code Npc}.<br>
	 * This value is obtained from the associated {@code NpcTemplate}.
	 * @return The unique integer ID of the NPC.
	 */
	@Override
	public int getId()
	{
		return getTemplate().getId();
	}
	
	/**
	 * Checks if the NPC can be attacked by players.<br>
	 * This method returns a value based on the {@code NpcConfig} settings.
	 * @return {@code true} if the NPC is attackable, {@code false} otherwise.
	 */
	@Override
	public boolean canBeAttacked()
	{
		return NpcConfig.ALT_ATTACKABLE_NPCS;
	}
	
	/**
	 * Retrieves the level of this {@code Npc}.<br>
	 * This value is obtained from the associated {@code NpcTemplate}.
	 * @return The current level as an {@code int}.
	 */
	@Override
	public int getLevel()
	{
		return getTemplate().getLevel();
	}
	
	/**
	 * Checks if the NPC will attack players automatically.<br>
	 * This method returns {@code false} by default.
	 * @return {@code true} if the NPC is aggressive, {@code false} otherwise.
	 */
	public boolean isAggressive()
	{
		return false;
	}
	
	/**
	 * Gets the distance at which this NPC will notice and attack players.<br>
	 * This value is retrieved from the associated {@code NpcTemplate}.
	 * @return The aggro range as an {@code int}.
	 */
	public int getAggroRange()
	{
		return getTemplate().getAggroRange();
	}
	
	/**
	 * Checks if the specified {@code Npc} belongs to the same clan as this entity.<br>
	 * This method compares the clan data from both templates.
	 * @param npc The {@code Npc} to check against.
	 * @return {@code true} if they are in the same clan, {@code false} otherwise.
	 */
	public boolean isInMyClan(Npc npc)
	{
		return getTemplate().isClan(npc.getTemplate().getClans());
	}
	
	/**
	 * Checks if the entity belongs to the undead race.<br>
	 * This method retrieves the race from the {@code NpcTemplate}.
	 * @return {@code true} if the entity is an undead creature, {@code false} otherwise.
	 */
	@Override
	public boolean isUndead()
	{
		return getTemplate().getRace() == Race.UNDEAD;
	}
	
	/**
	 * Updates the abnormal effect information for nearby players.<br>
	 * This method iterates through all visible {@code Player} objects in the world.<br>
	 * It sends specific packets based on whether this entity is a fake player or has movement restrictions.
	 */
	@Override
	public void updateAbnormalEffect()
	{
		World.forEachVisibleObject(this, Player.class, player ->
		{
			if (!isVisibleFor(player))
			{
				return;
			}
			
			if (_isFakePlayer)
			{
				player.sendPacket(new FakePlayerInfo(this));
				sendPrivateStoreMessage(player);
			}
			else if (getRunSpeed() == 0)
			{
				player.sendPacket(new ServerObjectInfo(this, player));
			}
			else if (isSpawned())
			{
				player.sendPacket(new AbstractNpcInfo.NpcInfo(this, player));
			}
		});
	}
	
	/**
	 * Sends the private store sign message of a fake player to a specific player.
	 * @param player The player to send the store message to.
	 */
	private void sendPrivateStoreMessage(Player player)
	{
		if (!_isFakePlayer)
		{
			return;
		}
		
		final FakePlayerHolder fakePlayerInfo = getTemplate().getFakePlayerInfo();
		final int storeType = fakePlayerInfo.getPrivateStoreType();
		if (storeType <= 0)
		{
			return;
		}
		
		final String message = fakePlayerInfo.getPrivateStoreMessage();
		if (message.isEmpty())
		{
			return;
		}
		
		switch (storeType)
		{
			case 1: // Sell
			{
				player.sendPacket(new PrivateStoreMsgSell(getObjectId(), message));
				break;
			}
			case 3: // Buy
			{
				player.sendPacket(new PrivateStoreMsgBuy(getObjectId(), message));
				break;
			}
			case 5: // Manufacture
			{
				player.sendPacket(new RecipeShopMsg(getObjectId(), message));
				break;
			}
			case 8: // Package Sell
			{
				player.sendPacket(new ExPrivateStoreSetWholeMsg(getObjectId(), message));
				break;
			}
		}
	}
	
	/**
	 * Checks if the specified creature can perform an auto-attack on this entity.<br>
	 * This method evaluates conditions such as clan membership and NPC hatred.
	 * @param attacker The {@code Creature} attempting to initiate the attack.
	 * @return {@code true} if the attack is permitted, {@code false} otherwise.
	 */
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		return _isAutoAttackable;
	}
	
	/**
	 * Sets whether the entity can be targeted for auto-attacks.<br>
	 * This determines if other creatures will automatically attack this actor.
	 * @param flag The boolean value to set for auto-attack status.
	 */
	public void setAutoAttackable(boolean flag)
	{
		_isAutoAttackable = flag;
	}
	
	/**
	 * Retrieves the ID of the item held in the left hand.<br>
	 * This method returns the current {@code int} identifier for the left-hand equipment.
	 * @return The unique identifier of the left-hand item.
	 */
	public int getLeftHandItem()
	{
		return _currentLHandId;
	}
	
	/**
	 * Retrieves the ID of the item held in the right hand.
	 * @return The {@code int} identifier of the right-hand item.
	 */
	public int getRightHandItem()
	{
		return _currentRHandId;
	}
	
	/**
	 * Retrieves the current enchantment effect of the NPC.<br>
	 * This value represents the specific visual or functional effect applied to the entity.
	 * @return The integer ID of the current enchantment effect.
	 */
	public int getEnchantEffect()
	{
		return _currentEnchant;
	}
	
	/**
	 * Checks if the actor is currently busy.
	 * @return {@code true} if the actor is busy, {@code false} otherwise.
	 */
	public boolean isBusy()
	{
		return _isBusy;
	}
	
	/**
	 * Updates the busy status of this actor.<br>
	 * Sets the internal state to {@code true} or {@code false}.
	 * @param isBusy The new busy status to apply.
	 */
	public void setBusy(boolean isBusy)
	{
		_isBusy = isBusy;
	}
	
	/**
	 * Retrieves the message displayed when the actor is busy.<br>
	 * This string is used to inform other entities of the current status.
	 * @return The busy message as a {@code String}.
	 */
	public String getBusyMessage()
	{
		return _busyMessage;
	}
	
	/**
	 * Sets the text displayed when the NPC is busy.<br>
	 * This message will be shown to players who interact with the entity.
	 * @param message The string to display as the busy message.
	 */
	public void setBusyMessage(String message)
	{
		_busyMessage = message;
	}
	
	/**
	 * Checks if the current entity is a warehouse.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the entity is a warehouse, otherwise {@code false}.
	 */
	public boolean isWarehouse()
	{
		return false;
	}
	
	/**
	 * Checks if a {@code Player} can target this entity.<br>
	 * It verifies if the player's controls are blocked.<br>
	 * It also checks if the player has a locked target on another entity.
	 * @param player The {@code Player} attempting to target this entity.
	 * @return {@code true} if the player can target this entity, otherwise {@code false}.
	 */
	public boolean canTarget(Player player)
	{
		if (player.isOutOfControl())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		if (player.isLockedTarget() && (player.getLockedTarget() != this))
		{
			player.sendPacket(SystemMessageId.FAILED_TO_CHANGE_ATTACK_TARGET);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if the player is allowed to interact with this entity.<br>
	 * It verifies the player's state and distance from the target.
	 * @param player The {@code Player} attempting to perform the interaction.
	 * @return {@code true} if the interaction is permitted, {@code false} otherwise.
	 */
	public boolean canInteract(Player player)
	{
		if (player.isCastingNow())
		{
			return false;
		}
		else if (player.isDead() || player.isFakeDeath())
		{
			return false;
		}
		else if (player.isSitting())
		{
			return false;
		}
		else if (player.isInStoreMode())
		{
			return false;
		}
		else if (!isInsideRadius3D(player, INTERACTION_DISTANCE))
		{
			return false;
		}
		else if (player.getInstanceId() != getInstanceId())
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Retrieves the castle that this entity belongs to.<br>
	 * It first checks if the entity is in a town and identifies the corresponding castle.<br>
	 * If not in a town, it searches for the nearest castle.
	 * @return the {@code Castle} object associated with this entity or {@code null} if none exists.
	 */
	public Castle getCastle()
	{
		// Get castle this NPC belongs to (excluding Attackable).
		if (_castleIndex < 0)
		{
			final TownZone town = TownManager.getTown(getX(), getY(), getZ());
			if (town != null)
			{
				_castleIndex = CastleManager.getInstance().getCastleIndex(town.getTaxById());
			}
			
			if (_castleIndex < 0)
			{
				_castleIndex = CastleManager.getInstance().findNearestCastleIndex(this);
			}
			else
			{
				_isInTown = true; // Npc was spawned in town.
			}
		}
		
		if (_castleIndex < 0)
		{
			return null;
		}
		
		return CastleManager.getInstance().getCastles().get(_castleIndex);
	}
	
	/**
	 * Checks if the specified {@code Player} is the leader of the current castle.<br>
	 * This method verifies that the player is a clan leader and owns the residence.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player is the owner of the castle, {@code false} otherwise.
	 */
	public boolean isMyLord(Player player)
	{
		if (player.isClanLeader())
		{
			final int castleId = getCastle() != null ? getCastle().getResidenceId() : -1;
			final int fortId = getFort() != null ? getFort().getResidenceId() : -1;
			return (player.getClan().getCastleId() == castleId) || (player.getClan().getFortId() == fortId);
		}
		
		return false;
	}
	
	/**
	 * Retrieves the {@code SiegableHall} nearest to the current location.<br>
	 * It searches within a range of {@code 10000} units.
	 * @return The nearest {@code SiegableHall} or {@code null} if none is found.
	 */
	public SiegableHall getConquerableHall()
	{
		return CHSiegeManager.getInstance().getNearbyClanHall(getX(), getY(), 10000);
	}
	
	/**
	 * Finds the nearest {@code Castle} to this actor.<br>
	 * It searches within a specific range defined by the distance.
	 * @param maxDistance The maximum distance to search for a castle.
	 * @return The nearest {@code Castle} found, or {@code null} if none exist nearby.
	 */
	public Castle getCastle(long maxDistance)
	{
		final int index = CastleManager.getInstance().findNearestCastleIndex(this, maxDistance);
		if (index < 0)
		{
			return null;
		}
		
		return CastleManager.getInstance().getCastles().get(index);
	}
	
	/**
	 * Retrieves the fort that this entity belongs to.<br>
	 * It checks for a specific residence index first.<br>
	 * If not found, it searches for the nearest {@code Fort}.
	 * @return the associated {@code Fort} object or {@code null} if none is found.
	 */
	public Fort getFort()
	{
		// Get Fort this NPC belongs to (excluding Attackable)
		if (_fortIndex < 0)
		{
			final Fort fort = FortManager.getInstance().getFort(getX(), getY(), getZ());
			if (fort != null)
			{
				_fortIndex = FortManager.getInstance().getFortIndex(fort.getResidenceId());
			}
			
			if (_fortIndex < 0)
			{
				_fortIndex = FortManager.getInstance().findNearestFortIndex(this);
			}
		}
		
		if (_fortIndex < 0)
		{
			return null;
		}
		
		return FortManager.getInstance().getForts().get(_fortIndex);
	}
	
	/**
	 * Finds the nearest fort within a specific range.<br>
	 * This method uses {@code FortManager} to locate the closest fort relative to this actor.
	 * @param maxDistance The maximum distance to search for a fort.
	 * @return The nearest {@code Fort} found, or {@code null} if none exist in range.
	 */
	public Fort getFort(long maxDistance)
	{
		final int index = FortManager.getInstance().findNearestFortIndex(this, maxDistance);
		if (index < 0)
		{
			return null;
		}
		
		return FortManager.getInstance().getForts().get(index);
	}
	
	/**
	 * Checks if the current entity is located inside a town.<br>
	 * This method updates the internal state by fetching the castle data if necessary.
	 * @return {@code true} if the entity is in a town, {@code false} otherwise.
	 */
	public boolean isInTown()
	{
		if (_castleIndex < 0)
		{
			getCastle();
		}
		
		return _isInTown;
	}
	
	/**
	 * Handles the interaction when a player uses a bypass command on an NPC.<br>
	 * This method checks if the {@code player} can interact with this entity.<br>
	 * It then executes the corresponding logic from the {@code BypassHandler}.<br>
	 * If no handler is found, it logs the unknown command to the server console.
	 * @param player The {@code Player} who initiated the interaction.
	 * @param command The specific bypass string provided by the player.
	 */
	public void onBypassFeedback(Player player, String command)
	{
		if (canInteract(player))
		{
			if (_isBusy && (!_busyMessage.isEmpty()))
			{
				player.sendPacket(ActionFailed.STATIC_PACKET);
				
				final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
				html.setFile(player, "data/html/npcbusy.htm");
				html.replace("%busymessage%", _busyMessage);
				html.replace("%npcname%", getName());
				html.replace("%playername%", player.getName());
				player.sendPacket(html);
			}
			else
			{
				final IBypassHandler handler = BypassHandler.getInstance().getHandler(command);
				if (handler != null)
				{
					handler.onCommand(command, player, this);
				}
				else
				{
					LOGGER.info(getClass().getSimpleName() + ": Unknown NPC bypass: \"" + command + "\" NpcId: " + getId());
				}
			}
		}
	}
	
	/**
	 * Retrieves the current active weapon instance for the actor.<br>
	 * This method returns {@code null} if no weapon is currently equipped.
	 * @return the active {@code Item} instance or {@code null}.
	 */
	@Override
	public Item getActiveWeaponInstance()
	{
		return null;
	}
	
	/**
	 * Retrieves the weapon currently held by the actor.<br>
	 * This method returns {@code null} if no weapon is equipped.
	 * @return the current {@code Weapon} object or {@code null}.
	 */
	@Override
	public Weapon getActiveWeaponItem()
	{
		// Get the weapon identifier equipped in the right hand of the Npc.
		final int weaponId = getTemplate().getRHandId();
		if (weaponId < 1)
		{
			return null;
		}
		
		// Get the weapon item equipped in the right hand of the Npc.
		final ItemTemplate item = ItemData.getInstance().getTemplate(weaponId);
		if (!(item instanceof Weapon))
		{
			return null;
		}
		
		return (Weapon) item;
	}
	
	/**
	 * Retrieves the secondary weapon instance for the actor.<br>
	 * This method currently returns {@code null}.
	 * @return the {@code Item} representing the secondary weapon or {@code null} if none exists.
	 */
	@Override
	public Item getSecondaryWeaponInstance()
	{
		return null;
	}
	
	/**
	 * Retrieves the secondary weapon item for the actor.<br>
	 * This method checks the right hand equipment of the {@code Npc}.<br>
	 * It returns a {@code Weapon} object if one is equipped, otherwise it returns {@code null}.
	 * @return the {@code Weapon} object representing the secondary weapon.
	 */
	@Override
	public Weapon getSecondaryWeaponItem()
	{
		// Get the weapon identifier equipped in the right hand of the Npc.
		final int weaponId = getTemplate().getLHandId();
		if (weaponId < 1)
		{
			return null;
		}
		
		// Get the weapon item equipped in the right hand of the Npc.
		final ItemTemplate item = ItemData.getInstance().getTemplate(weaponId);
		if (!(item instanceof Weapon))
		{
			return null;
		}
		
		return (Weapon) item;
	}
	
	/**
	 * Sends an {@code NpcHtmlMessage} packet to the specified player.<br>
	 * This method replaces the {@code %objectId%} placeholder with the actual object ID.<br>
	 * It displays a custom message in the player's chat window.
	 * @param player The {@code Player} who will receive the message.
	 * @param content The text content to be displayed to the player.
	 */
	public void insertObjectIdAndShowChatWindow(Player player, String content)
	{
		// Send a Server->Client packet NpcHtmlMessage to the Player in order to display the message of the Npc.
		final int objectId = getObjectId();
		player.sendPacket(new NpcHtmlMessage(objectId, content.replaceAll("%objectId%", String.valueOf(objectId))));
	}
	
	/**
	 * Retrieves the file path for an NPC's HTML message.<br>
	 * It constructs a path based on the provided {@code npcId} and {@code value}.<br>
	 * If no specific file is found, it returns the default message path.
	 * @param npcId The unique identifier of the NPC.
	 * @param value An additional value used to differentiate the HTML file.
	 * @return The string path to the HTML file or the default fallback path.
	 */
	public String getHtmlPath(int npcId, int value)
	{
		String pom = "";
		if (value == 0)
		{
			pom = Integer.toString(npcId);
		}
		else
		{
			pom = npcId + "-" + value;
		}
		
		final String temp = "data/html/default/" + pom + ".htm";
		if (GeneralConfig.HTM_CACHE)
		{
			// If not running lazy cache the file must be in the cache or it does not exist.
			if (HtmCache.getInstance().contains(temp))
			{
				return temp;
			}
		}
		else
		{
			final File file = new File(ServerConfig.DATAPACK_ROOT, temp);
			if (file.isFile())
			{
				final String lowerCaseName = file.getName().toLowerCase();
				if (lowerCaseName.endsWith(".htm") || lowerCaseName.endsWith(".html"))
				{
					return temp;
				}
			}
		}
		
		// If the file is not found, the standard message "I have nothing to say to you" is returned.
		return "data/html/npcdefault.htm";
	}
	
	/**
	 * Opens the chat window for a specific player.<br>
	 * This method displays the standard chat interface to the user.
	 * @param player The {@code Player} who will see the chat window.
	 */
	public void showChatWindow(Player player)
	{
		showChatWindow(player, 0);
	}
	
	/**
	 * Checks if a PK deny chat window can be displayed for the player.<br>
	 * It attempts to load an HTML file based on the provided {@code type}.<br>
	 * If the file exists, it sends the message to the {@code Player}.
	 * @param player The {@code Player} who will receive the chat window.
	 * @param type The category of the PK deny message.
	 * @return {@code true} if the window was successfully sent, {@code false} otherwise.
	 */
	private boolean showPkDenyChatWindow(Player player, String type)
	{
		final String html = HtmCache.getInstance().getHtm(player, "data/html/" + type + "/" + getId() + "-pk.htm");
		if (html != null)
		{
			insertObjectIdAndShowChatWindow(player, html);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return true;
		}
		
		return false;
	}
	
	/**
	 * Displays the chat window for an NPC to a specific player.<br>
	 * This method handles logic for reputation checks and selects the correct HTML file based on the NPC ID.<br>
	 * It sends the resulting {@code NpcHtmlMessage} packet to the player.
	 * @param player The {@code Player} who will view the chat window.
	 * @param value The page index or specific identifier for the content to display.
	 */
	public void showChatWindow(Player player, int value)
	{
		if (!_isTalkable)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		final WorldObject playerTarget = player.getTarget();
		if (player.isCursedWeaponEquipped() && (!(playerTarget instanceof ClanHallManager) || !(playerTarget instanceof Doorman)))
		{
			player.setTarget(player);
			return;
		}
		
		if (player.getKarma() > 0)
		{
			if (!PlayerConfig.ALT_GAME_KARMA_PLAYER_CAN_SHOP && (this instanceof Merchant))
			{
				if (showPkDenyChatWindow(player, "merchant"))
				{
					return;
				}
			}
			else if (!PlayerConfig.ALT_GAME_KARMA_PLAYER_CAN_USE_GK && (this instanceof Teleporter))
			{
				if (showPkDenyChatWindow(player, "teleporter"))
				{
					return;
				}
			}
			else if (!PlayerConfig.ALT_GAME_KARMA_PLAYER_CAN_USE_WAREHOUSE && (this instanceof Warehouse))
			{
				if (showPkDenyChatWindow(player, "warehouse"))
				{
					return;
				}
			}
			else if (!PlayerConfig.ALT_GAME_KARMA_PLAYER_CAN_SHOP && (this instanceof Fisherman))
			{
				if (showPkDenyChatWindow(player, "fisherman"))
				{
					return;
				}
			}
		}
		
		final NpcTemplate template = getTemplate();
		if (template.isType("Auctioneer") && (value == 0))
		{
			return;
		}
		
		final int npcId = template.getId();
		
		/* For use with Seven Signs implementation */
		String filename = SevenSigns.SEVEN_SIGNS_HTML_PATH;
		final int sealAvariceOwner = SevenSigns.getInstance().getSealOwner(SevenSigns.SEAL_AVARICE);
		final int sealGnosisOwner = SevenSigns.getInstance().getSealOwner(SevenSigns.SEAL_GNOSIS);
		final int playerCabal = SevenSigns.getInstance().getPlayerCabal(player.getObjectId());
		final int compWinner = SevenSigns.getInstance().getCabalHighestScore();
		
		switch (npcId)
		{
			case 31127: //
			case 31128: //
			case 31129: // Dawn Festival Guides
			case 31130: //
			case 31131: //
			{
				filename += "festival/dawn_guide.htm";
				break;
			}
			case 31137: //
			case 31138: //
			case 31139: // Dusk Festival Guides
			case 31140: //
			case 31141: //
			{
				filename += "festival/dusk_guide.htm";
				break;
			}
			case 31092: // Black Marketeer of Mammon
			{
				filename += "blkmrkt_1.htm";
				break;
			}
			case 31113: // Merchant of Mammon
			{
				if (FeatureConfig.ALT_STRICT_SEVENSIGNS)
				{
					switch (compWinner)
					{
						case SevenSigns.CABAL_DAWN:
						{
							if ((playerCabal != compWinner) || (playerCabal != sealAvariceOwner))
							{
								player.sendPacket(SystemMessageId.ONLY_A_LORD_OF_DAWN_MAY_USE_THIS);
								player.sendPacket(ActionFailed.STATIC_PACKET);
								return;
							}
							break;
						}
						case SevenSigns.CABAL_DUSK:
						{
							if ((playerCabal != compWinner) || (playerCabal != sealAvariceOwner))
							{
								player.sendPacket(SystemMessageId.ONLY_A_REVOLUTIONARY_OF_DUSK_MAY_USE_THIS);
								player.sendPacket(ActionFailed.STATIC_PACKET);
								return;
							}
							break;
						}
						default:
						{
							player.sendPacket(SystemMessageId.THE_SSQ_COMPETITION_PERIOD_IS_UNDERWAY);
							return;
						}
					}
				}
				
				filename += "mammmerch_1.htm";
				break;
			}
			case 31126: // Blacksmith of Mammon
			{
				if (FeatureConfig.ALT_STRICT_SEVENSIGNS)
				{
					switch (compWinner)
					{
						case SevenSigns.CABAL_DAWN:
						{
							if ((playerCabal != compWinner) || (playerCabal != sealGnosisOwner))
							{
								player.sendPacket(SystemMessageId.ONLY_A_LORD_OF_DAWN_MAY_USE_THIS);
								player.sendPacket(ActionFailed.STATIC_PACKET);
								return;
							}
							break;
						}
						case SevenSigns.CABAL_DUSK:
						{
							if ((playerCabal != compWinner) || (playerCabal != sealGnosisOwner))
							{
								player.sendPacket(SystemMessageId.ONLY_A_REVOLUTIONARY_OF_DUSK_MAY_USE_THIS);
								player.sendPacket(ActionFailed.STATIC_PACKET);
								return;
							}
							break;
						}
						default:
						{
							player.sendPacket(SystemMessageId.THE_SSQ_COMPETITION_PERIOD_IS_UNDERWAY);
							return;
						}
					}
				}
				
				filename += "mammblack_1.htm";
				break;
			}
			case 31132:
			case 31133:
			case 31134:
			case 31135:
			case 31136: // Festival Witches
			case 31142:
			case 31143:
			case 31144:
			case 31145:
			case 31146:
			{
				filename += "festival/festival_witch.htm";
				break;
			}
			case 31688:
			{
				if (player.isNoble())
				{
					filename = Olympiad.OLYMPIAD_HTML_PATH + "noble_main.htm";
				}
				else
				{
					filename = (getHtmlPath(npcId, value));
				}
				break;
			}
			case 31690:
			case 31769:
			case 31770:
			case 31771:
			case 31772:
			{
				if (player.isHero() || player.isNoble())
				{
					filename = Olympiad.OLYMPIAD_HTML_PATH + "hero_main.htm";
				}
				else
				{
					filename = (getHtmlPath(npcId, value));
				}
				break;
			}
			case 36402:
			{
				final int olympiadBuffCount = player.getOlympiadBuffCount();
				if (olympiadBuffCount > 0)
				{
					filename = (olympiadBuffCount == OlympiadConfig.OLYMPIAD_MAX_BUFFS ? Olympiad.OLYMPIAD_HTML_PATH + "olympiad_buffs.htm" : Olympiad.OLYMPIAD_HTML_PATH + "olympiad_5buffs.htm");
				}
				else
				{
					filename = Olympiad.OLYMPIAD_HTML_PATH + "olympiad_nobuffs.htm";
				}
				break;
			}
			case 30298: // Blacksmith Pinter
			{
				if (player.isAcademyMember())
				{
					filename = (getHtmlPath(npcId, 1));
				}
				else
				{
					filename = (getHtmlPath(npcId, value));
				}
				break;
			}
			default:
			{
				if ((npcId >= 31865) && (npcId <= 31918))
				{
					if (value == 0)
					{
						filename += "rift/GuardianOfBorder.htm";
					}
					else
					{
						filename += "rift/GuardianOfBorder-" + value + ".htm";
					}
					break;
				}
				
				if (((npcId >= 31093) && (npcId <= 31094)) || ((npcId >= 31172) && (npcId <= 31201)) || ((npcId >= 31239) && (npcId <= 31254)))
				{
					return;
				}
				
				// Get the text of the selected HTML file in function of the npcId and of the page number.
				filename = (getHtmlPath(npcId, value));
				break;
			}
		}
		
		// Send a Server->Client NpcHtmlMessage containing the text of the Npc to the Player.
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, filename);
		if (this instanceof Merchant)
		{
			if (NpcConfig.LIST_PET_RENT_NPC.contains(npcId))
			{
				html.replace("_Quest", "_RentPet\">Rent Pet</a><br><a action=\"bypass Script");
			}
		}
		
		html.replace("%npcname%", String.valueOf(getName()));
		html.replace("%objectId%", String.valueOf(objectId));
		html.replace("%festivalMins%", SevenSignsFestival.getInstance().getTimeToNextFestivalStr());
		player.sendPacket(html);
		
		// Send a Server->Client ActionFailed to the Player in order to avoid that the client wait another packet.
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	/**
	 * Displays an HTML window to a specific player.<br>
	 * This method sends an {@code NpcHtmlMessage} containing the specified file content.<br>
	 * It also sends a static packet to prevent the client from waiting for further actions.
	 * @param player The {@code Player} who will see the chat window.
	 * @param filename The name of the file to display in the window.
	 */
	public void showChatWindow(Player player, String filename)
	{
		// Send a Server->Client NpcHtmlMessage containing the text of the Npc to the Player.
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, filename);
		html.replace("%objectId%", String.valueOf(objectId));
		player.sendPacket(html);
		
		// Send a Server->Client ActionFailed to the Player in order to avoid that the client wait another packet.
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	/**
	 * Calculates the experience reward for a specific level.<br>
	 * It checks if dynamic experience rates are enabled.<br>
	 * If disabled, it uses the default rate from {@code RatesConfig}.
	 * @param level The character level to calculate the reward for.
	 * @return The calculated experience amount as a {@code long}.
	 */
	public long getExpReward(int level)
	{
		if (DynamicExpRateData.getInstance().isEnabled())
		{
			return (long) (getTemplate().getExp() * DynamicExpRateData.getInstance().getDynamicExpRate(level));
		}
		
		return (long) (getTemplate().getExp() * RatesConfig.RATE_XP);
	}
	
	/**
	 * Calculates the amount of SP rewarded based on the character level.<br>
	 * It checks if dynamic experience rates are enabled first.<br>
	 * If disabled, it uses the default rate from {@code RatesConfig}.
	 * @param level The current level of the actor.
	 * @return The calculated amount of SP as an {@code int}.
	 */
	public int getSpReward(int level)
	{
		if (DynamicExpRateData.getInstance().isEnabled())
		{
			return (int) (getTemplate().getSP() * DynamicExpRateData.getInstance().getDynamicSpRate(level));
		}
		
		return (int) (getTemplate().getSP() * RatesConfig.RATE_SP);
	}
	
	/**
	 * Handles the logic for when a creature dies.<br>
	 * It resets weapon data and processes rewards or penalties based on the killer.<br>
	 * This method also handles corpse decay and notifies spawn templates.
	 * @param killer The {@code Creature} that killed this entity.
	 * @return {@code true} if the death was successful, otherwise {@code false}.
	 */
	@Override
	public boolean doDie(Creature killer)
	{
		if (!super.doDie(killer))
		{
			return false;
		}
		
		// Normally this wouldn't really be needed, but for those few exceptions,
		// we do need to reset the weapons back to the initial template weapon.
		final NpcTemplate template = getTemplate();
		_currentLHandId = template.getLHandId();
		_currentRHandId = template.getRHandId();
		_currentCollisionHeight = template.getFCollisionHeight();
		_currentCollisionRadius = template.getFCollisionRadius();
		
		final Weapon weapon = (killer != null) ? killer.getActiveWeaponItem() : null;
		_killingBlowWeaponId = (weapon != null) ? weapon.getId() : 0;
		if (_isFakePlayer && (killer != null) && killer.isPlayable())
		{
			final Player player = killer.asPlayer();
			if (isScriptValue(0) && (getKarma() < 0))
			{
				if (FakePlayersConfig.FAKE_PLAYER_KILL_KARMA)
				{
					player.setKarma(player.getKarma() + Formulas.calculateKarmaGain(player.getPkKills(), killer.isSummon()));
					player.setPkKills(player.getPkKills() + 1);
					player.broadcastUserInfo();
					player.checkItemRestriction();
					
					// pk item rewards
					if (PvpRewardItemConfig.REWARD_PK_ITEM)
					{
						if (!(PvpRewardItemConfig.DISABLE_REWARDS_IN_INSTANCES && (getInstanceId() != 0)) && //
							!(PvpRewardItemConfig.DISABLE_REWARDS_IN_PVP_ZONES && isInsideZone(ZoneId.PVP)))
						{
							player.addItem(ItemProcessType.REWARD, PvpRewardItemConfig.REWARD_PK_ITEM_ID, PvpRewardItemConfig.REWARD_PK_ITEM_AMOUNT, this, PvpRewardItemConfig.REWARD_PK_ITEM_MESSAGE);
						}
					}
					
					// announce pk
					if (PvpAnnounceConfig.ANNOUNCE_PK_PVP && !player.isGM())
					{
						final String msg = PvpAnnounceConfig.ANNOUNCE_PK_MSG.replace("$killer", player.getName()).replace("$target", getName());
						if (PvpAnnounceConfig.ANNOUNCE_PK_PVP_NORMAL_MESSAGE)
						{
							final SystemMessage sm = new SystemMessage(SystemMessageId.S1_3);
							sm.addString(msg);
							World.broadcastToAllOnlinePlayers(sm);
						}
						else
						{
							World.broadcastToAllOnlinePlayers(msg, false);
						}
					}
				}
			}
			else if (FakePlayersConfig.FAKE_PLAYER_KILL_PVP)
			{
				player.setPvpKills(player.getPvpKills() + 1);
				player.broadcastUserInfo();
				
				// pvp item rewards
				if (PvpRewardItemConfig.REWARD_PVP_ITEM)
				{
					if (!(PvpRewardItemConfig.DISABLE_REWARDS_IN_INSTANCES && (getInstanceId() != 0)) && //
						!(PvpRewardItemConfig.DISABLE_REWARDS_IN_PVP_ZONES && isInsideZone(ZoneId.PVP)))
					{
						player.addItem(ItemProcessType.REWARD, PvpRewardItemConfig.REWARD_PVP_ITEM_ID, PvpRewardItemConfig.REWARD_PVP_ITEM_AMOUNT, this, PvpRewardItemConfig.REWARD_PVP_ITEM_MESSAGE);
					}
				}
				
				// announce pvp
				if (PvpAnnounceConfig.ANNOUNCE_PK_PVP && !player.isGM())
				{
					final String msg = PvpAnnounceConfig.ANNOUNCE_PVP_MSG.replace("$killer", player.getName()).replace("$target", getName());
					if (PvpAnnounceConfig.ANNOUNCE_PK_PVP_NORMAL_MESSAGE)
					{
						final SystemMessage sm = new SystemMessage(SystemMessageId.S1_3);
						sm.addString(msg);
						World.broadcastToAllOnlinePlayers(sm);
					}
					else
					{
						World.broadcastToAllOnlinePlayers(msg, false);
					}
				}
			}
		}
		
		DecayTaskManager.getInstance().add(this);
		
		DatabaseSpawnManager.getInstance().updateStatus(this, true);
		return true;
	}
	
	/**
	 * Updates the current raid boss status.<br>
	 * This method sets the {@code _raidStatus} field to the provided value.
	 * @param status The new {@code RaidBossStatus} to apply.
	 */
	public void setDBStatus(RaidBossStatus status)
	{
		_raidStatus = status;
	}
	
	/**
	 * Retrieves the current status of the raid boss.<br>
	 * This method returns the value stored in the {@code _raidStatus} field.
	 * @return the current {@code RaidBossStatus} of this entity.
	 */
	public RaidBossStatus getDBStatus()
	{
		return _raidStatus;
	}
	
	/**
	 * Sets the {@code Spawn} object for this entity.<br>
	 * This method updates the internal {@code _spawn} field.
	 * @param spawn The {@code Spawn} object to set.
	 */
	public void setSpawn(Spawn spawn)
	{
		_spawn = spawn;
	}
	
	/**
	 * This method is called when the NPC is spawned into the world.<br>
	 * It initializes internal variables like shot amounts and animation flags.<br>
	 * It also handles event notifications and updates the walking manager.
	 */
	@Override
	public void onSpawn()
	{
		super.onSpawn();
		
		// Recharge shots
		_soulshotamount = getTemplate().getSoulShot();
		_spiritshotamount = getTemplate().getSpiritShot();
		_killingBlowWeaponId = 0;
		_isRandomAnimationEnabled = getTemplate().isRandomAnimationEnabled();
		_isRandomWalkingEnabled = !WalkingTaskManager.getInstance().isTargeted(this) && getTemplate().isRandomWalkEnabled();
		
		if (isTeleporting())
		{
			if (EventDispatcher.getInstance().hasListener(EventType.ON_NPC_TELEPORT, this))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnNpcTeleport(this), this);
			}
		}
		else if (EventDispatcher.getInstance().hasListener(EventType.ON_NPC_SPAWN, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnNpcSpawn(this), this);
		}
		
		if (!isTeleporting())
		{
			WalkingTaskManager.getInstance().onSpawn(this);
		}
		
		if (CREATURE_SEE_IDS.contains(getId()))
		{
			initSeenCreatures();
		}
		
		// Fake players say random lines.
		if (_isFakePlayer)
		{
			FakePlayerChatManager.getInstance().scheduleRandomChat(this);
		}
	}
	
	/**
	 * Adds a specific creature ID to the global visibility list.<br>
	 * This allows the system to recognize the creature for sight-related logic.
	 * @param id The unique identifier of the creature to add.
	 */
	public static void addCreatureSeeId(int id)
	{
		CREATURE_SEE_IDS.add(id);
	}
	
	/**
	 * Resets the state of this {@code Npc} when it respawns.<br>
	 * It revives the creature, clears effects and variables and restores full HP and MP.
	 */
	public void onRespawn()
	{
		// Make it alive.
		setDead(false);
		
		// Stop all effects and recalculate stats without broadcasting.
		getEffectList().stopAllEffects(true);
		
		// Reset decay info.
		setDecayed(false);
		
		// Fully heal NPC.
		fullRestore();
		
		// Clear script variables.
		if (hasVariables())
		{
			getVariables().getSet().clear();
		}
		
		// Reset targetable state.
		setTargetable(getTemplate().isTargetable());
		
		// Reset summoner
		setSummoner(null);
		
		// Reset summoned list.
		resetSummonedNpcs();
		
		// Reset parameters
		_params = null;
	}
	
	/**
	 * Handles the logic for when an {@code Npc} decays or despawns.<br>
	 * This method marks the entity as decayed and removes it from the world.<br>
	 * It also updates spawn counters, notifies managers, and clears active timers.
	 */
	@Override
	public void onDecay()
	{
		if (_isDecayed)
		{
			return;
		}
		
		setDecayed(true);
		
		// Remove the Npc from the world when the decay task is launched.
		super.onDecay();
		
		// Decrease its spawn counter.
		if ((_spawn != null) && !DatabaseSpawnManager.getInstance().isDefined(getId()))
		{
			_spawn.decreaseCount(this);
		}
		
		// Notify Walking Manager.
		WalkingTaskManager.getInstance().onDeath(this);
		
		// Removes itself from the summoned list.
		final Creature summoner = getSummoner();
		if ((summoner != null) && summoner.isNpc())
		{
			summoner.asNpc().removeSummonedNpc(getObjectId());
		}
		
		// Stop all timers.
		stopScriptTimers();
		
		// Clear script value.
		_scriptValue = 0;
	}
	
	/**
	 * Removes this entity from the game world.<br>
	 * This method handles cleanup tasks like decaying and removing zone registrations.
	 * @return {@code true} if the deletion was successful, or {@code false} otherwise.
	 */
	@Override
	public boolean deleteMe()
	{
		try
		{
			onDecay();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed decayMe().", e);
		}
		
		if (isChannelized())
		{
			getSkillChannelized().abortChannelization();
		}
		
		ZoneManager.getInstance().getRegion(this).removeFromZones(this);
		
		return super.deleteMe();
	}
	
	/**
	 * Retrieves the current spawn information.
	 * @return the {@code Spawn} object.
	 */
	public Spawn getSpawn()
	{
		return _spawn;
	}
	
	/**
	 * Checks if the entity has decayed.
	 * @return {@code true} if the entity is decayed, {@code false} otherwise.
	 */
	public boolean isDecayed()
	{
		return _isDecayed;
	}
	
	/**
	 * Sets whether the entity has decayed.<br>
	 * This updates the {@code _isDecayed} state of the actor.
	 * @param decayed The decay status to set. Use {@code true} if decayed and {@code false} otherwise.
	 */
	public void setDecayed(boolean decayed)
	{
		_isDecayed = decayed;
	}
	
	/**
	 * Stops the decay process for this entity.<br>
	 * It cancels the active task in {@code DecayTaskManager}.<br>
	 * It then triggers the {@code onDecay()} method if the entity is not already decayed.
	 */
	public void endDecayTask()
	{
		if (!_isDecayed)
		{
			DecayTaskManager.getInstance().cancel(this);
			onDecay();
		}
	}
	
	// Two functions to change the appearance of the equipped weapons on the NPC.
	// This is only useful for a few NPCs and is most likely going to be called from AI.
	/**
	 * Sets the unique identifier for the item held in the left hand.<br>
	 * This method updates the internal ID and broadcasts the change to other players.
	 * @param newWeaponId The {@code int} ID of the new weapon or item.
	 */
	public void setLHandId(int newWeaponId)
	{
		_currentLHandId = newWeaponId;
		updateAbnormalEffect();
	}
	
	/**
	 * Sets the unique identifier for the weapon held in the right hand.<br>
	 * This method updates the internal ID and broadcasts the change to other clients.
	 * @param newWeaponId The {@code int} ID of the new weapon to equip.
	 */
	public void setRHandId(int newWeaponId)
	{
		_currentRHandId = newWeaponId;
		updateAbnormalEffect();
	}
	
	/**
	 * Updates the weapon IDs for both hands.<br>
	 * This method sets the new identifiers and broadcasts the change.
	 * @param newLWeaponId The ID of the item in the left hand.
	 * @param newRWeaponId The ID of the item in the right hand.
	 */
	public void setLRHandId(int newLWeaponId, int newRWeaponId)
	{
		_currentRHandId = newRWeaponId;
		_currentLHandId = newLWeaponId;
		updateAbnormalEffect();
	}
	
	/**
	 * Updates the current enchantment value of the NPC.<br>
	 * This method also updates any active abnormal effects.
	 * @param newEnchantValue The new integer value for the enchantment.
	 */
	public void setEnchant(int newEnchantValue)
	{
		_currentEnchant = newEnchantValue;
		updateAbnormalEffect();
	}
	
	/**
	 * Checks if the name of this NPC should be displayed.<br>
	 * This value is retrieved from the associated {@code NpcTemplate}.
	 * @return {@code true} if the name is visible, {@code false} otherwise.
	 */
	public boolean isShowName()
	{
		return getTemplate().isShowName();
	}
	
	/**
	 * Checks if this entity can be targeted by other actors.<br>
	 * This method retrieves the targetable status from the {@code NpcTemplate}.
	 * @return {@code true} if the entity is targetable, {@code false} otherwise.
	 */
	@Override
	public boolean isTargetable()
	{
		return getTemplate().isTargetable();
	}
	
	/**
	 * Sets the current collision height for this entity.<br>
	 * This value determines how high an object can be before it stops colliding with others.
	 * @param height The new collision height value to apply.
	 */
	public void setCollisionHeight(float height)
	{
		_currentCollisionHeight = height;
	}
	
	/**
	 * Sets the current collision radius for this entity.<br>
	 * This value determines how much space the entity occupies during physical interactions.
	 * @param radius The new size of the collision area.
	 */
	public void setCollisionRadius(float radius)
	{
		_currentCollisionRadius = radius;
	}
	
	/**
	 * Returns the current height of the collision box.<br>
	 * This value is used to determine where the entity touches the ground.
	 * @return The current collision height as a {@code float}.
	 */
	@Override
	public float getCollisionHeight()
	{
		return _currentCollisionHeight;
	}
	
	/**
	 * Gets the current collision radius of this entity.<br>
	 * This value determines the physical size used for collision detection.
	 * @return The current collision radius as a {@code float}.
	 */
	@Override
	public float getCollisionRadius()
	{
		return _currentCollisionRadius;
	}
	
	/**
	 * Sends relevant information about this entity to the specified {@code Player}.<br>
	 * This method checks if the player can see the entity before sending packets.<br>
	 * It handles different packet types based on whether the entity is a fake player or an NPC.
	 * @param player The {@code Player} who will receive the information.
	 */
	@Override
	public void sendInfo(Player player)
	{
		if (isVisibleFor(player))
		{
			if (_isFakePlayer)
			{
				player.sendPacket(new FakePlayerInfo(this));
				sendPrivateStoreMessage(player);
			}
			else if (getRunSpeed() == 0)
			{
				player.sendPacket(new ServerObjectInfo(this, player));
			}
			else
			{
				player.sendPacket(new AbstractNpcInfo.NpcInfo(this, player));
			}
		}
	}
	
	/**
	 * Sends a message to the player explaining that they cannot learn skills from this NPC.<br>
	 * This method checks for specific HTML files based on whether the NPC is a {@code Warehouse} or a {@code Trainer}.<br>
	 * If no valid HTML file is found, it sends a default fallback message.
	 * @param player The {@code Player} who will receive the message.
	 */
	public void showNoTeachHtml(Player player)
	{
		final int npcId = getId();
		String html = "";
		if (this instanceof Warehouse)
		{
			html = HtmCache.getInstance().getHtm(player, "data/html/warehouse/" + npcId + "-noteach.htm");
		}
		else if (this instanceof Trainer)
		{
			html = HtmCache.getInstance().getHtm(player, "data/html/trainer/" + npcId + "-noteach.htm");
			
			// Trainer Healer?
			if (html == null)
			{
				html = HtmCache.getInstance().getHtm(player, "data/scripts/ai/others/HealerTrainer/" + npcId + "-noteach.html");
			}
		}
		
		final int objectId = getObjectId();
		final NpcHtmlMessage noTeachMsg = new NpcHtmlMessage(objectId);
		if (html == null)
		{
			LOGGER.warning("Npc " + npcId + " missing noTeach html!");
			noTeachMsg.setHtml("<html><body>I cannot teach you any skills.<br>You must find your current class teachers.</body></html>");
		}
		else
		{
			noTeachMsg.setHtml(html);
			noTeachMsg.replace("%objectId%", String.valueOf(objectId));
		}
		
		player.sendPacket(noTeachMsg);
	}
	
	/**
	 * Schedules the removal of this {@code Npc} after a specific time.<br>
	 * The entity will be deleted unless it has already been decayed.
	 * @param delay The amount of time to wait before deleting the entity in milliseconds.
	 * @return The current {@code Npc} instance for method chaining.
	 */
	public Npc scheduleDespawn(long delay)
	{
		ThreadPool.schedule(() ->
		{
			if (!_isDecayed)
			{
				deleteMe();
			}
		}, delay);
		return this;
	}
	
	/**
	 * Notifies the system that an NPC has finished using a specific skill.<br>
	 * This method checks if the target is playable and if there are active listeners.<br>
	 * It dispatches the event asynchronously to all registered listeners.
	 * @param skill The {@code Skill} object that was just completed.
	 * @param target The {@code WorldObject} that was targeted by the skill.
	 */
	@Override
	public void notifyQuestEventSkillFinished(Skill skill, WorldObject target)
	{
		if ((target != null) && target.isPlayable() && EventDispatcher.getInstance().hasListener(EventType.ON_NPC_SKILL_FINISHED, this))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnNpcSkillFinished(this, target.asPlayer(), skill), this);
		}
	}
	
	/**
	 * Checks if the NPC is currently unable to move.<br>
	 * This returns {@code true} if movement is disabled by the parent class, if the template forbids movement, or if the AI type is a corpse.
	 * @return {@code true} if movement is restricted; {@code false} otherwise.
	 */
	@Override
	public boolean isMovementDisabled()
	{
		return super.isMovementDisabled() || !canMove() || (getAiType() == AIType.CORPSE);
	}
	
	/**
	 * Retrieves the artificial intelligence type for this NPC.<br>
	 * This value is fetched from the associated {@code NpcTemplate}.
	 * @return the {@code AIType} of the NPC.
	 */
	public AIType getAiType()
	{
		return getTemplate().getAIType();
	}
	
	/**
	 * Updates the visual display effect for this NPC.<br>
	 * This method sends a packet to notify clients of the change.
	 * @param value The new effect ID to apply.
	 */
	public void setDisplayEffect(int value)
	{
		if (value != _displayEffect)
		{
			_displayEffect = value;
			broadcastPacket(new ExChangeNpcState(getObjectId(), value));
		}
	}
	
	/**
	 * Retrieves the current display effect for this NPC.<br>
	 * This value determines which visual effect is shown to players.
	 * @return The integer ID of the display effect.
	 */
	public int getDisplayEffect()
	{
		return _displayEffect;
	}
	
	/**
	 * Retrieves the current color effect for this NPC.<br>
	 * This method returns a default value of {@code 0}.
	 * @return The integer value representing the color effect.
	 */
	public int getColorEffect()
	{
		return 0;
	}
	
	/**
	 * Checks if the current actor is a non-player character.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the entity is an NPC.
	 */
	@Override
	public boolean isNpc()
	{
		return true;
	}
	
	/**
	 * Converts the current object into an {@code Npc}.<br>
	 * This method returns the current instance.
	 * @return the current {@code Npc} instance.
	 */
	@Override
	public Npc asNpc()
	{
		return this;
	}
	
	/**
	 * Sets the team for this entity.<br>
	 * If {@code broadcast} is {@code true}, it sends a notification to other players.
	 * @param team The {@code Team} to assign to this entity.
	 * @param broadcast Whether to announce the change to others.
	 */
	public void setTeam(Team team, boolean broadcast)
	{
		super.setTeam(team);
		if (broadcast)
		{
			broadcastInfo();
		}
	}
	
	/**
	 * Sets the team for this entity.<br>
	 * This method updates the team and broadcasts the new information.
	 * @param team The {@code Team} to assign to this entity.
	 */
	@Override
	public void setTeam(Team team)
	{
		super.setTeam(team);
		broadcastInfo();
	}
	
	/**
	 * Checks if the NPC is configured to walk.<br>
	 * Returns {@code true} if walking is enabled.<br>
	 * Returns {@code false} otherwise.
	 * @return a boolean indicating if the entity is a walker.
	 */
	@Override
	public boolean isWalker()
	{
		return _isWalker;
	}
	
	/**
	 * Sets the entity as a walker.<br>
	 * This enables walking behavior for the {@code Npc}.
	 */
	public void setWalker()
	{
		_isWalker = true;
	}
	
	/**
	 * Checks if a specific shot type is enabled for this NPC.<br>
	 * It compares the {@code shotsMask} against the mask of the provided {@code type}.
	 * @param type The {@code ShotType} to check.
	 * @return {@code true} if the shot type is allowed, {@code false} otherwise.
	 */
	@Override
	public boolean isChargedShot(ShotType type)
	{
		return (_shotsMask & type.getMask()) == type.getMask();
	}
	
	/**
	 * Updates the shot mask based on whether a specific shot type is charged.<br>
	 * This method modifies the internal bitmask of the actor.
	 * @param type The {@code ShotType} to update.
	 * @param charged Set to {@code true} to include the mask, or {@code false} to remove it.
	 */
	@Override
	public void setChargedShot(ShotType type, boolean charged)
	{
		if (charged)
		{
			_shotsMask |= type.getMask();
		}
		else
		{
			_shotsMask &= ~type.getMask();
		}
	}
	
	/**
	 * This method handles the logic for recharging shots.<br>
	 * It checks if the actor is a fake player or has remaining shot amounts.<br>
	 * It broadcasts the appropriate skill packet and updates the charged shot status.
	 * @param physical Determines if the soulshot recharge should be processed.
	 * @param magic Determines if the spiritshot recharge should be processed.
	 */
	@Override
	public void rechargeShots(boolean physical, boolean magic)
	{
		if (_isFakePlayer && FakePlayersConfig.FAKE_PLAYER_USE_SHOTS)
		{
			if (physical)
			{
				broadcastPacket(new MagicSkillUse(this, this, 2154, 1, 0, 0));
				setChargedShot(ShotType.SOULSHOTS, true);
			}
			
			if (magic)
			{
				broadcastPacket(new MagicSkillUse(this, this, 2159, 1, 0, 0));
				setChargedShot(ShotType.SPIRITSHOTS, true);
			}
		}
		else if ((_soulshotamount > 0) || (_spiritshotamount > 0))
		{
			if (physical)
			{
				if ((_soulshotamount == 0) || (Rnd.get(100) > getSoulShotChance()))
				{
					return;
				}
				
				_soulshotamount--;
				broadcastPacket(new MagicSkillUse(this, this, 2154, 1, 0, 0));
				setChargedShot(ShotType.SOULSHOTS, true);
			}
			
			if (magic)
			{
				if ((_spiritshotamount == 0) || (Rnd.get(100) > getSpiritShotChance()))
				{
					return;
				}
				
				_spiritshotamount--;
				broadcastPacket(new MagicSkillUse(this, this, 2159, 1, 0, 0));
				setChargedShot(ShotType.SPIRITSHOTS, true);
			}
		}
	}
	
	/**
	 * Retrieves the current value of the script.
	 * @return The integer value associated with the script.
	 */
	public int getScriptValue()
	{
		return _scriptValue;
	}
	
	/**
	 * Sets the internal script value for this entity.<br>
	 * This value is used by scripts to store and retrieve data.
	 * @param value The new integer value to assign to the script variable.
	 */
	public void setScriptValue(int value)
	{
		_scriptValue = value;
	}
	
	/**
	 * Checks if the provided {@code int} matches the internal script value.
	 * @param value The integer to compare against the script value.
	 * @return {@code true} if the values match, {@code false} otherwise.
	 */
	public boolean isScriptValue(int value)
	{
		return _scriptValue == value;
	}
	
	/**
	 * Checks if the given {@code Npc} belongs to the same spawn group.<br>
	 * It compares the names of the spawn templates for both entities.
	 * @param npc The {@code Npc} to check.
	 * @return {@code true} if they share the same spawn group name, {@code false} otherwise.
	 */
	public boolean isInMySpawnGroup(Npc npc)
	{
		return getSpawn().getNpcSpawnTemplate().getSpawnTemplate().getName().equals(npc.getSpawn().getNpcSpawnTemplate().getSpawnTemplate().getName());
	}
	
	/**
	 * Checks if the current location matches the spawn point.<br>
	 * It compares the current {@code x} and {@code y} coordinates with the {@code _spawn} object.
	 * @return {@code true} if the entity is at its spawn location, {@code false} otherwise.
	 */
	public boolean staysInSpawnLoc()
	{
		return ((_spawn != null) && (_spawn.getX() == getX()) && (_spawn.getY() == getY()));
	}
	
	/**
	 * Checks if this NPC has any variables assigned to it.<br>
	 * It looks for a non-null instance of {@code NpcVariables}.
	 * @return {@code true} if the NPC has variables, {@code false} otherwise.
	 */
	public boolean hasVariables()
	{
		return getScript(NpcVariables.class) != null;
	}
	
	/**
	 * Retrieves the variables associated with this {@code Npc}.<br>
	 * If no variables exist, a new {@code NpcVariables} instance is created.
	 * @return the {@code NpcVariables} object.
	 */
	public NpcVariables getVariables()
	{
		final NpcVariables vars = getScript(NpcVariables.class);
		return vars != null ? vars : addScript(new NpcVariables());
	}
	
	/**
	 * Sends a specific event to all {@code Npc} objects within a certain range.<br>
	 * This method identifies nearby NPCs that have the required listener and notifies them asynchronously.
	 * @param eventName The name of the event to broadcast.
	 * @param radius The distance from this object to search for targets.
	 * @param reference An additional object used as a reference for the event data.
	 */
	public void broadcastEvent(String eventName, int radius, WorldObject reference)
	{
		World.forEachVisibleObjectInRange(this, Npc.class, radius, obj ->
		{
			if (obj.hasListener(EventType.ON_NPC_EVENT_RECEIVED))
			{
				EventDispatcher.getInstance().notifyEventAsync(new OnNpcEventReceived(eventName, this, obj, reference), obj);
			}
		});
	}
	
	/**
	 * Sends a script event to a specific receiver.<br>
	 * This method notifies the listener if one exists for the NPC event type.
	 * @param eventName The name of the event to trigger.
	 * @param receiver The {@code WorldObject} that will receive the event.
	 * @param reference An additional {@code WorldObject} used as a reference for the event.
	 */
	public void sendScriptEvent(String eventName, WorldObject receiver, WorldObject reference)
	{
		if (EventDispatcher.getInstance().hasListener(EventType.ON_NPC_EVENT_RECEIVED, receiver))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnNpcEventReceived(eventName, this, receiver.asNpc(), reference), receiver);
		}
	}
	
	/**
	 * Calculates a random location within a specified range.<br>
	 * It uses the current coordinates as the center point.<br>
	 * If the input values are invalid, it returns the current position.
	 * @param radiusMin The minimum distance from the center.
	 * @param radiusMax The maximum distance from the center.
	 * @return A new {@code Location} object at the random coordinates.
	 */
	public Location getPointInRange(int radiusMin, int radiusMax)
	{
		if ((radiusMax == 0) || (radiusMax < radiusMin))
		{
			return new Location(getX(), getY(), getZ());
		}
		
		final int radius = Rnd.get(radiusMin, radiusMax);
		final double angle = Rnd.nextDouble() * 2 * Math.PI;
		return new Location((int) (getX() + (radius * Math.cos(angle))), (int) (getY() + (radius * Math.sin(angle))), getZ());
	}
	
	/**
	 * Creates and drops an item at the current location.<br>
	 * The method handles stackable items and randomizes the drop position.<br>
	 * It also registers the item for auto-destruction if configured.
	 * @param creature The {@code Creature} that dropped the item.
	 * @param itemId The unique identifier of the item to drop.
	 * @param itemCount The number of items to drop.
	 * @return The created {@code Item} object, or {@code null} if creation fails.
	 */
	public Item dropItem(Creature creature, int itemId, long itemCount)
	{
		Item item = null;
		for (int i = 0; i < itemCount; i++)
		{
			if (ItemData.getInstance().getTemplate(itemId) == null)
			{
				LOGGER.log(Level.SEVERE, "Item doesn't exist so cannot be dropped. Item ID: " + itemId + " Quest: " + getName());
				return null;
			}
			
			item = ItemManager.createItem(ItemProcessType.LOOT, itemId, itemCount, creature, this);
			if (item == null)
			{
				return null;
			}
			
			if (creature != null)
			{
				item.getDropProtection().protect(creature, isRaid());
			}
			
			// Randomize drop position.
			final int newX = (getX() + Rnd.get((RANDOM_ITEM_DROP_LIMIT * 2) + 1)) - RANDOM_ITEM_DROP_LIMIT;
			final int newY = (getY() + Rnd.get((RANDOM_ITEM_DROP_LIMIT * 2) + 1)) - RANDOM_ITEM_DROP_LIMIT;
			final int newZ = getZ() + 20;
			
			item.dropMe(this, newX, newY, newZ);
			
			// Add drop to auto destroy item task.
			if (!GeneralConfig.LIST_PROTECTED_ITEMS.contains(itemId) && (((GeneralConfig.AUTODESTROY_ITEM_AFTER > 0) && !item.getTemplate().hasExImmediateEffect()) || ((GeneralConfig.HERB_AUTO_DESTROY_TIME > 0) && item.getTemplate().hasExImmediateEffect())))
			{
				ItemsAutoDestroyTaskManager.getInstance().addItem(item);
			}
			
			item.setProtected(false);
			
			// If stackable, end loop as entire count is included in 1 instance of item.
			if (item.isStackable() || !GeneralConfig.MULTIPLE_ITEM_DROP)
			{
				break;
			}
		}
		
		return item;
	}
	
	/**
	 * Drops an item for a specific creature.<br>
	 * This method handles the creation of the dropped object in the world.
	 * @param creature The {@code Creature} that will drop the item.
	 * @param item The {@code ItemHolder} containing the item data to be dropped.
	 * @return The resulting {@code Item} object created in the world.
	 */
	public Item dropItem(Creature creature, ItemHolder item)
	{
		return dropItem(creature, item.getId(), item.getCount());
	}
	
	/**
	 * Retrieves the name of this {@code Npc}.<br>
	 * This value is obtained from the associated {@code NpcTemplate}.
	 * @return The name of the {@code Npc} as a {@code String}.
	 */
	@Override
	public String getName()
	{
		return getTemplate().getName();
	}
	
	/**
	 * Checks if the NPC is visible to a specific player.<br>
	 * This method evaluates visibility based on configured rules and events.
	 * @param player The {@code Player} checking for visibility.
	 * @return {@code true} if the NPC can be seen by the player, {@code false} otherwise.
	 */
	@Override
	public boolean isVisibleFor(Player player)
	{
		if (hasListener(EventType.ON_NPC_CAN_BE_SEEN))
		{
			final TerminateReturn term = EventDispatcher.getInstance().notifyEvent(new OnNpcCanBeSeen(this, player), this, TerminateReturn.class);
			if (term != null)
			{
				return term.terminate();
			}
		}
		
		return super.isVisibleFor(player);
	}
	
	/**
	 * Sets the clan whose crest this NPC shows.
	 * @param clanId the clan id, or {@code 0} for no crest
	 */
	public void setCrestClanId(int clanId)
	{
		_crestClanId = clanId;
	}
	
	/**
	 * @return the id of the clan whose crest this NPC shows, or {@code 0} for none
	 */
	public int getCrestClanId()
	{
		return _crestClanId;
	}
	
	/**
	 * Sets whether the NPC can be talked to.<br>
	 * Use {@code true} to allow interaction and {@code false} to disable it.
	 * @param value The talkable status to set.
	 */
	public void setTalkable(boolean value)
	{
		_isTalkable = value;
	}
	
	/**
	 * Checks if the NPC can be interacted with via dialogue.<br>
	 * Returns {@code true} if the entity is talkable, and {@code false} otherwise.
	 * @return a boolean value representing the talkable status.
	 */
	public boolean isTalkable()
	{
		return _isTalkable;
	}
	
	/**
	 * Checks if the current NPC is a quest monster.<br>
	 * This is used to identify monsters that are part of specific quests.
	 * @return {@code true} if this is a quest monster, {@code false} otherwise.
	 */
	public boolean isQuestMonster()
	{
		return _isQuestMonster;
	}
	
	/**
	 * Sets the unique identifier for the weapon that deals the killing blow.<br>
	 * This value is used to track which item finished off a target.
	 * @param weaponId The {@code int} ID of the weapon to be set.
	 */
	public void setKillingBlowWeapon(int weaponId)
	{
		_killingBlowWeaponId = weaponId;
	}
	
	/**
	 * Retrieves the ID of the weapon used to deliver the killing blow.
	 * @return the {@code int} identifier of the weapon.
	 */
	public int getKillingBlowWeapon()
	{
		return _killingBlowWeaponId;
	}
	
	/**
	 * Checks if the current actor is a fake player.<br>
	 * This is used to identify non-real players in the game world.
	 * @return {@code true} if the actor is a fake player, {@code false} otherwise.
	 */
	@Override
	public boolean isFakePlayer()
	{
		return _isFakePlayer;
	}
	
	/**
	 * Checks whether a mounted fake player has been dismounted at runtime.
	 * @return {@code true} if the fake player is no longer showing its mount.
	 */
	public boolean isDismounted()
	{
		return _dismounted;
	}
	
	/**
	 * Dismounts a mounted fake player: hides its mount and reveals its weapon, then broadcasts the change.<br>
	 * Has no effect if the fake player is not currently mounted or is already dismounted.
	 */
	public void dismount()
	{
		if (_dismounted || !_isFakePlayer || (getTemplate().getFakePlayerInfo() == null) || (getTemplate().getFakePlayerInfo().getMountType() == 0))
		{
			return;
		}
		
		_dismounted = true;
		broadcastPacket(new Ride(this)); // Tell nearby clients to remove the strider, then refresh the char info.
		broadcastInfo();
	}
	
	/**
	 * Re-mounts a dismounted fake player, showing its mount again.<br>
	 * Has no effect unless the fake player was dismounted at runtime.
	 */
	public void remount()
	{
		if (!_dismounted || !_isFakePlayer)
		{
			return;
		}
		
		_dismounted = false;
		broadcastPacket(new Ride(this)); // Tell nearby clients to show the strider again, then refresh the char info.
		broadcastInfo();
	}
	
	/**
	 * Adds a new {@code Npc} to the list of summoned entities.<br>
	 * This method links the {@code Npc} to this owner.<br>
	 * It updates the summoner reference on the provided {@code Npc}.
	 * @param npc The {@code Npc} instance to be added as a summon.
	 */
	public void addSummonedNpc(Npc npc)
	{
		if (_summonedNpcs == null)
		{
			synchronized (this)
			{
				if (_summonedNpcs == null)
				{
					_summonedNpcs = new ConcurrentHashMap<>();
				}
			}
		}
		
		_summonedNpcs.put(npc.getObjectId(), npc);
		
		npc.setSummoner(this);
	}
	
	/**
	 * Removes a specific NPC from the list of summoned NPCs.<br>
	 * This method checks if the {@code _summonedNpcs} collection is not {@code null}.<br>
	 * It then removes the entry associated with the provided {@code objectId}.
	 * @param objectId The unique identifier of the NPC to remove.
	 */
	public void removeSummonedNpc(int objectId)
	{
		if (_summonedNpcs != null)
		{
			_summonedNpcs.remove(objectId);
		}
	}
	
	/**
	 * Retrieves all {@code Npc} entities that have been summoned by this actor.<br>
	 * Returns an empty list if no NPCs are currently summoned.
	 * @return A {@code Collection} of {@code Npc} objects.
	 */
	public Collection<Npc> getSummonedNpcs()
	{
		return _summonedNpcs != null ? _summonedNpcs.values() : Collections.<Npc> emptyList();
	}
	
	/**
	 * Retrieves a specific {@code Npc} from the list of summoned entities.<br>
	 * This method looks up the entity using the provided unique identifier.<br>
	 * It returns {@code null} if no such NPC is found or if the collection is empty.
	 * @param objectId The unique ID of the summoned NPC to retrieve.
	 * @return The {@code Npc} instance associated with the ID, or {@code null}.
	 */
	public Npc getSummonedNpc(int objectId)
	{
		if (_summonedNpcs != null)
		{
			return _summonedNpcs.get(objectId);
		}
		
		return null;
	}
	
	/**
	 * Gets the total number of NPCs currently summoned by this actor.<br>
	 * Returns {@code 0} if no NPCs are summoned or if the list is {@code null}.
	 * @return The count of summoned NPCs.
	 */
	public int getSummonedNpcCount()
	{
		return _summonedNpcs != null ? _summonedNpcs.size() : 0;
	}
	
	/**
	 * Clears the list of NPCs currently summoned by this actor.<br>
	 * This method checks if {@code _summonedNpcs} is not {@code null}.<br>
	 * If it exists, it removes all entries from the collection.
	 */
	public void resetSummonedNpcs()
	{
		if (_summonedNpcs != null)
		{
			_summonedNpcs.clear();
		}
	}
	
	/**
	 * Sends a broadcast message to all visible players.<br>
	 * The message is sent using the specified {@code ChatType}.
	 * @param chatType The type of chat to be used for the broadcast.
	 * @param text The content of the message to display.
	 */
	public void broadcastSay(ChatType chatType, String text)
	{
		World.broadcastToVisiblePlayers(this, new NpcSay(this, chatType, text));
	}
	
	/**
	 * Broadcasts a specific NPC message to nearby or all visible players.<br>
	 * This method handles the logic for different {@code ChatType} categories.<br>
	 * It automatically determines the broadcast range based on the provided type.
	 * @param chatType The category of the chat message to be sent.
	 * @param npcStringId The unique identifier for the NPC text string.
	 * @param parameters Optional strings to be inserted into the message template.
	 */
	public void broadcastSay(ChatType chatType, NpcStringId npcStringId, String... parameters)
	{
		final NpcSay npcSay = new NpcSay(this, chatType, npcStringId);
		if (parameters != null)
		{
			for (String parameter : parameters)
			{
				if (parameter != null)
				{
					npcSay.addStringParameter(parameter);
				}
			}
		}
		
		World.broadcastToVisiblePlayers(this, npcSay);
	}
	
	/**
	 * Sends a chat message to players within a specific area.<br>
	 * The message is displayed based on the provided {@code ChatType}.<br>
	 * This method uses the current actor's location as the center point.
	 * @param chatType The type of chat message to send.
	 * @param text The content of the message to display.
	 * @param radius The distance in units from the actor to reach other players.
	 */
	public void broadcastSay(ChatType chatType, String text, int radius)
	{
		World.broadcastToVisiblePlayersInRange(this, new NpcSay(this, chatType, text), radius);
	}
	
	/**
	 * Sends a broadcast message to all players within a specific range.<br>
	 * The message is sent by this {@code Npc}.
	 * @param chatType The type of the chat message to be sent.
	 * @param npcStringId The unique identifier for the text string to display.
	 * @param radius The distance from the NPC within which players can see the message.
	 */
	public void broadcastSay(ChatType chatType, NpcStringId npcStringId, int radius)
	{
		World.broadcastToVisiblePlayersInRange(this, new NpcSay(this, chatType, npcStringId), radius);
	}
	
	/**
	 * Retrieves the statistics parameters for this NPC.<br>
	 * It merges parameters from the template and the spawn template if available.
	 * @return a {@code StatSet} containing the merged parameters.
	 */
	public StatSet getParameters()
	{
		if (_params != null)
		{
			return _params;
		}
		
		if (_spawn != null) // Minions doesn't have Spawn object bound.
		{
			final NpcSpawnTemplate npcSpawnTemplate = _spawn.getNpcSpawnTemplate();
			final StatSet spawnParams = (npcSpawnTemplate != null) ? npcSpawnTemplate.getParameters() : null;
			if ((spawnParams != null) && !spawnParams.isEmpty())
			{
				final StatSet templateParams = getTemplate().getParameters();
				if ((templateParams != null) && !templateParams.getSet().isEmpty())
				{
					final StatSet set = new StatSet();
					set.merge(templateParams);
					set.merge(spawnParams);
					_params = set;
					return set;
				}
				
				_params = spawnParams;
				return _params;
			}
		}
		
		_params = getTemplate().getParameters();
		return _params;
	}
	
	/**
	 * Retrieves the minimum distance for a shop range.<br>
	 * This value is fetched from {@code PrivateStoreRangeConfig}.
	 * @return The minimum shop distance as an {@code int}.
	 */
	@Override
	public int getMinShopDistance()
	{
		return PrivateStoreRangeConfig.SHOP_MIN_RANGE_FROM_NPC;
	}
	
	/**
	 * Adds a new {@code ScriptTimer} to the internal collection.<br>
	 * This method ensures thread safety during the addition process.
	 * @param timer The {@code ScriptTimer} object to be added.
	 */
	public void addScriptTimer(ScriptTimer timer)
	{
		synchronized (_scriptTimers)
		{
			_scriptTimers.add(timer);
		}
	}
	
	/**
	 * Removes a specific timer from the internal collection.<br>
	 * This method ensures thread safety by using a synchronized block.
	 * @param timer The {@code ScriptTimer} object to be removed.
	 */
	public void removeScriptTimer(ScriptTimer timer)
	{
		synchronized (_scriptTimers)
		{
			_scriptTimers.remove(timer);
		}
	}
	
	/**
	 * Stops all active timers held by this object.<br>
	 * This method cancels every task in the {@code _scriptTimers} collection.<br>
	 * It then clears the collection to remove all references.
	 */
	public void stopScriptTimers()
	{
		synchronized (_scriptTimers)
		{
			for (ScriptTimer timer : _scriptTimers)
			{
				timer.cancelTask();
			}
			
			_scriptTimers.clear();
		}
	}
	
	/**
	 * Returns a string representation of the {@code Npc}.<br>
	 * This includes the class name, name, ID, and object ID.
	 * @return A formatted string describing the current entity.
	 */
	@Override
	public String toString()
	{
		final StringBuilder sb = new StringBuilder();
		sb.append(getClass().getSimpleName());
		sb.append(':');
		sb.append(getName());
		sb.append('(');
		sb.append(getId());
		sb.append(")[");
		sb.append(getObjectId());
		sb.append(']');
		return sb.toString();
	}
}
