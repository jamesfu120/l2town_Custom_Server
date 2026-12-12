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
package org.l2jmobius.gameserver.entity.actor.stat;

import java.util.concurrent.atomic.AtomicInteger;

import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.RatesConfig;
import org.l2jmobius.gameserver.data.holders.PetLevelData;
import org.l2jmobius.gameserver.data.xml.ExperienceData;
import org.l2jmobius.gameserver.data.xml.PetData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.SubClassHolder;
import org.l2jmobius.gameserver.entity.actor.instance.Pet;
import org.l2jmobius.gameserver.entity.actor.status.PlayerStatus;
import org.l2jmobius.gameserver.entity.actor.transform.TransformTemplate;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLevelChanged;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.mechanics.stats.MoveType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExStorageMaxCount;
import org.l2jmobius.gameserver.network.serverpackets.ExVitalityPointInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExVoteSystemInfo;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.network.serverpackets.StatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents the statistics and attributes associated with a {@code Player}.<br>
 * This class handles the calculation and management of various player stats.<br>
 * It serves as the primary data container for character-specific numerical values.
 */
public class PlayerStat extends PlayableStat
{
	// Stats behind the limits ExStorageMaxCount carries.
	private static final Stat[] STORAGE_STATS =
	{
		Stat.INV_LIM,
		Stat.WH_LIM,
		Stat.P_SELL_LIM,
		Stat.P_BUY_LIM,
		Stat.REC_D_LIM,
		Stat.REC_C_LIM
	};
	
	private int _oldMaxHp; // stats watch
	private int _oldMaxMp; // stats watch
	private int _oldMaxCp; // stats watch
	private float _vitalityPoints = 1;
	private byte _vitalityLevel = 0;
	private long _startingXp;
	/** Player's maximum cubic count. */
	private int _maxCubicCount = 1;
	/** Player's maximum talisman count. */
	private final AtomicInteger _talismanSlots = new AtomicInteger();
	private boolean _cloakSlot = false;
	private final double[] _storageStatValues = new double[STORAGE_STATS.length];
	private boolean _pausedNevitHourglass = false;
	
	public static final int[] VITALITY_LEVELS =
	{
		240,
		2000,
		13000,
		17000,
		20000
	};
	
	public static final int MAX_VITALITY_POINTS = VITALITY_LEVELS[4];
	public static final int MIN_VITALITY_POINTS = 1;
	
	/**
	 * Creates a new {@code PlayerStat} instance for a specific player.<br>
	 * This constructor initializes the statistics using the provided {@code Player} object.
	 * @param player The {@code Player} associated with these statistics.
	 */
	public PlayerStat(Player player)
	{
		super(player);
	}
	
	/**
	 * Adds a specific amount of experience to the player.<br>
	 * This method checks if the player is allowed to gain experience first.<br>
	 * It also handles karma loss based on reputation and zone rules.
	 * @param value The amount of experience to add.
	 * @return {@code true} if the experience was successfully added, {@code false} otherwise.
	 */
	@Override
	public boolean addExp(long value)
	{
		final Player player = getActiveChar();
		
		// Allowed to gain exp?
		if (!player.getAccessLevel().canGainExp())
		{
			return false;
		}
		
		if (!super.addExp(value))
		{
			return false;
		}
		
		// Set new karma
		if (!player.isCursedWeaponEquipped() && (player.getKarma() > 0) && !player.isInsideZone(ZoneId.PVP))
		{
			final int karmaLost = Formulas.calculateKarmaLost(player, value);
			if (karmaLost > 0)
			{
				final int karma = player.getKarma();
				player.setKarma(karma - karmaLost);
				final SystemMessage msg = new SystemMessage(SystemMessageId.YOUR_KARMA_HAS_BEEN_CHANGED_TO_S1);
				msg.addInt(karma);
				player.sendPacket(msg);
			}
		}
		
		// EXP status update currently not used in retail.
		player.updateUserInfo();
		return true;
	}
	
	/**
	 * Adds experience and skill points to the character.<br>
	 * This method checks if the player is allowed to gain experience before proceeding.<br>
	 * It applies optional multipliers based on the {@code useBonuses} flag.<br>
	 * If a pet is nearby, it calculates the experience split between the owner and the pet.
	 * @param addToExpValue The amount of experience to add.
	 * @param addToSpValue The amount of skill points to add.
	 * @param useBonuses Whether to apply experience and skill point multipliers.
	 * @return {@code true} if the operation was processed successfully, otherwise {@code false}.
	 */
	public boolean addExpAndSp(double addToExpValue, double addToSpValue, boolean useBonuses)
	{
		final Player player = getActiveChar();
		
		// Allowed to gain exp/sp?
		if (!player.getAccessLevel().canGainExp())
		{
			return false;
		}
		
		double addToExp = addToExpValue;
		double addToSp = addToSpValue;
		
		final double baseExp = addToExp;
		final double baseSp = addToSp;
		double bonusExp = 1;
		double bonusSp = 1;
		
		// Start Nevit's Hourglass
		if (PlayerConfig.NEVIT_ENABLED && (addToExp > 0) && !player.isInsideZone(ZoneId.PEACE))
		{
			player.startNevitHourglassTask();
			
			if (player.getEffectList().getFirstEffect(EffectType.NEVITS_HOURGLASS) == null)
			{
				setPausedNevitHourglassStatus(false);
			}
		}
		
		if (useBonuses)
		{
			bonusExp = getExpBonusMultiplier();
			bonusSp = getSpBonusMultiplier();
		}
		
		if (PlayerConfig.NEVIT_ENABLED && (addToExp > 0) && !player.isInsideZone(ZoneId.PEACE))
		{
			player.getNevitSystem().startAdventTask();
		}
		
		addToExp *= bonusExp;
		addToSp *= bonusSp;
		double ratioTakenByPlayer = 0;
		
		// if this player has a pet and it is in his range he takes from the owner's Exp, give the pet Exp now
		if (player.hasPet() && (player.calculateDistance3D(player.getSummon()) < PlayerConfig.ALT_PARTY_RANGE))
		{
			final Pet pet = player.getSummon().asPet();
			ratioTakenByPlayer = pet.getPetLevelData().getOwnerExpTaken() / 100f;
			
			// Only grant experience and skill points to the pet from the owner if the pet has a positive ratio, allowing for customizations where the pet earns more than 100% of the owner's total.
			if (ratioTakenByPlayer > 1)
			{
				ratioTakenByPlayer = 1;
			}
			
			if (!pet.isDead())
			{
				pet.addExpAndSp(addToExp * (1 - ratioTakenByPlayer), addToSp * (1 - ratioTakenByPlayer));
			}
			
			// now adjust the max ratio to avoid the owner earning negative exp/sp
			addToExp *= ratioTakenByPlayer;
			addToSp *= ratioTakenByPlayer;
		}
		
		final long finalExp = Math.round(addToExp);
		final long finalSp = Math.round(addToSp);
		final boolean expAdded = addExp(finalExp);
		final boolean spAdded = addSp(finalSp);
		if (!expAdded && spAdded)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_ACQUIRED_S1_SP);
			sm.addLong(finalSp);
			player.sendPacket(sm);
		}
		else if (expAdded && !spAdded)
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S1_EXPERIENCE);
			sm.addLong(finalExp);
			player.sendPacket(sm);
		}
		else if ((finalExp > 0) || (finalSp > 0))
		{
			final SystemMessage sm;
			if ((addToExp - baseExp) > 0)
			{
				sm = new SystemMessage(SystemMessageId.YOU_HAVE_ACQUIRED_S1_EXP_BONUS_S2_AND_S3_SP_BONUS_S4);
				sm.addLong(finalExp);
				sm.addLong(Math.round(addToExp - baseExp));
				sm.addLong(finalSp);
				sm.addLong(Math.round(addToSp - baseSp));
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.YOU_HAVE_EARNED_S1_EXPERIENCE_AND_S2_SP);
				sm.addLong((long) addToExp);
				sm.addLong((long) addToSp);
			}
			
			player.sendPacket(sm);
		}
		
		return true;
	}
	
	/**
	 * Removes a specific amount of experience and skill points from the actor.<br>
	 * This method automatically sends a message to the player after the operation.
	 * @param addToExp The amount of experience to remove.
	 * @param addToSp The amount of skill points to remove.
	 * @return {@code true} if the removal was successful, {@code false} otherwise.
	 */
	@Override
	public boolean removeExpAndSp(long addToExp, long addToSp)
	{
		return removeExpAndSp(addToExp, addToSp, true);
	}
	
	/**
	 * Removes a specific amount of experience and skill points from the actor.<br>
	 * This method also handles sending system messages to the player if requested.<br>
	 * It returns {@code false} if the removal operation fails.
	 * @param addToExp The amount of experience to remove.
	 * @param addToSp The amount of skill points to remove.
	 * @param sendMessage Whether to send a notification message to the player.
	 * @return {@code true} if the values were successfully removed, {@code false} otherwise.
	 */
	public boolean removeExpAndSp(long addToExp, long addToSp, boolean sendMessage)
	{
		final int level = getLevel();
		if (!super.removeExpAndSp(addToExp, addToSp))
		{
			return false;
		}
		
		if (sendMessage)
		{
			// Send a Server->Client System Message to the Player.
			SystemMessage sm = new SystemMessage(SystemMessageId.YOUR_EXPERIENCE_HAS_DECREASED_BY_S1);
			sm.addLong(addToExp);
			final Player player = getActiveChar();
			player.sendPacket(sm);
			sm = new SystemMessage(SystemMessageId.YOUR_SP_HAS_DECREASED_BY_S1);
			sm.addLong(addToSp);
			player.sendPacket(sm);
			if (getLevel() < level)
			{
				player.broadcastStatusUpdate();
			}
		}
		
		return true;
	}
	
	/**
	 * Increases the character level by a specific amount.<br>
	 * This method checks if the new level exceeds the maximum allowed limit.<br>
	 * It handles all side effects like skill rewards, clan updates, and pet synchronization.
	 * @param value The amount to increase the level by.
	 * @return {@code true} if the level was successfully increased, otherwise {@code false}.
	 */
	@Override
	public boolean addLevel(byte value)
	{
		final byte currentLevel = getLevel();
		if ((currentLevel + value) > (ExperienceData.getInstance().getMaxLevel() - 1))
		{
			return false;
		}
		
		// Notify to scripts
		final Player player = getActiveChar();
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_LEVEL_CHANGED, player))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerLevelChanged(player, currentLevel, currentLevel + value), player);
		}
		
		final boolean levelIncreased = super.addLevel(value);
		if (levelIncreased)
		{
			if (!PlayerConfig.DISABLE_TUTORIAL)
			{
				final QuestState qs = player.getQuestState("Q00255_Tutorial");
				if (qs != null)
				{
					qs.getQuest().notifyEvent("CE40", null, player);
				}
			}
			
			player.setCurrentCp(getMaxCp());
			player.broadcastPacket(new SocialAction(player.getObjectId(), SocialAction.LEVEL_UP));
			player.sendPacket(SystemMessageId.YOUR_LEVEL_HAS_INCREASED);
		}
		
		// Give AutoGet skills and all normal skills if Auto-Learn is activated.
		player.rewardSkills();
		
		final Clan clan = player.getClan();
		if (clan != null)
		{
			clan.updateClanMember(player);
			clan.broadcastToOnlineMembers(new PledgeShowMemberListUpdate(player));
		}
		
		if (player.isInParty())
		{
			player.getParty().recalculatePartyLevel(); // Recalculate the party level.
		}
		
		if (player.isTransformed() || player.isInStance())
		{
			player.getTransformation().onLevelUp(player);
		}
		
		// Synchronize level with pet if possible.
		if (player.hasPet())
		{
			final Pet pet = player.getSummon().asPet();
			if (pet.getPetData().isSynchLevel() && (pet.getLevel() != currentLevel))
			{
				final byte availableLevel = (byte) Math.min(pet.getPetData().getMaxLevel(), currentLevel);
				pet.getStat().setLevel(availableLevel);
				pet.getStat().getExpForLevel(availableLevel);
				pet.setCurrentHp(pet.getMaxHp());
				pet.setCurrentMp(pet.getMaxMp());
				pet.broadcastPacket(new SocialAction(player.getObjectId(), SocialAction.LEVEL_UP));
				pet.updateAndBroadcastStatus(1);
			}
		}
		
		final StatusUpdate su = new StatusUpdate(player);
		su.addAttribute(StatusUpdate.LEVEL, currentLevel);
		su.addAttribute(StatusUpdate.MAX_CP, getMaxCp());
		su.addAttribute(StatusUpdate.MAX_HP, getMaxHp());
		su.addAttribute(StatusUpdate.MAX_MP, getMaxMp());
		player.sendPacket(su);
		
		// Update the overloaded status of the Player.
		player.refreshOverloaded();
		
		// Update the expertise status of the Player.
		player.refreshExpertisePenalty();
		
		// Send a Server->Client packet UserInfo to the Player.
		player.updateUserInfo();
		
		// Nevit System
		if (PlayerConfig.NEVIT_ENABLED)
		{
			player.sendPacket(new ExVoteSystemInfo(player));
			player.getNevitSystem().addPoints(2000);
		}
		
		return levelIncreased;
	}
	
	/**
	 * Adds a specific amount of SP to the character.<br>
	 * This method updates the current SP and broadcasts the new information to other players.
	 * @param value The amount of SP to add.
	 * @return {@code true} if the SP was successfully added, {@code false} otherwise.
	 */
	@Override
	public boolean addSp(long value)
	{
		if (!super.addSp(value))
		{
			return false;
		}
		
		final Player player = getActiveChar();
		final StatusUpdate su = new StatusUpdate(player);
		su.addAttribute(StatusUpdate.SP, (int) getSp());
		player.sendPacket(su);
		
		return true;
	}
	
	/**
	 * Retrieves the total experience required to reach a specific level.<br>
	 * This method fetches data from the {@code ExperienceData} instance.
	 * @param level The target level to check.
	 * @return The amount of experience needed for the specified level.
	 */
	@Override
	public long getExpForLevel(int level)
	{
		return ExperienceData.getInstance().getExpForLevel(level);
	}
	
	/**
	 * Retrieves the {@code Player} object associated with the active character.<br>
	 * This method calls the parent class to get the character and converts it to a {@code Player}.
	 * @return The current {@code Player} instance.
	 */
	@Override
	public Player getActiveChar()
	{
		return super.getActiveChar().asPlayer();
	}
	
	/**
	 * Retrieves the current experience points of the actor.<br>
	 * This method checks if a sub-class is active and returns its experience if applicable.<br>
	 * Otherwise, it returns the base experience value.
	 * @return The current experience points as a {@code long}.
	 */
	@Override
	public long getExp()
	{
		final Player player = getActiveChar();
		if (player.isSubClassActive())
		{
			return player.getSubClasses().get(player.getClassIndex()).getExp();
		}
		
		return super.getExp();
	}
	
	/**
	 * Retrieves the base experience value.<br>
	 * This method returns the raw experience amount without any modifiers.
	 * @return The base experience as a {@code long}.
	 */
	public long getBaseExp()
	{
		return super.getExp();
	}
	
	/**
	 * Sets the experience points for the character.<br>
	 * This method updates the {@code exp} value of the active player or their active sub-class.
	 * @param value The new experience value to set.
	 */
	@Override
	public void setExp(long value)
	{
		final Player player = getActiveChar();
		if (player.isSubClassActive())
		{
			player.getSubClasses().get(player.getClassIndex()).setExp(value);
		}
		else
		{
			super.setExp(value);
		}
	}
	
	/**
	 * Sets the starting experience value for the character.<br>
	 * This value is only updated if {@code GeneralConfig.BOTREPORT_ENABLE} is true.
	 * @param value The new starting experience amount to set.
	 */
	public void setStartingExp(long value)
	{
		if (GeneralConfig.BOTREPORT_ENABLE)
		{
			_startingXp = value;
		}
	}
	
	/**
	 * Retrieves the initial experience value for the character.<br>
	 * This value is typically set when a character is first created.
	 * @return The starting experience as a {@code long}.
	 */
	public long getStartingExp()
	{
		return _startingXp;
	}
	
	/**
	 * Retrieves the maximum number of cubic items allowed.
	 * @return The current {@code maxCubicCount} value.
	 */
	public int getMaxCubicCount()
	{
		return _maxCubicCount;
	}
	
	/**
	 * Sets the maximum number of cubes allowed.<br>
	 * This updates the {@code _maxCubicCount} field.
	 * @param cubicCount The new maximum count for cubes.
	 */
	public void setMaxCubicCount(int cubicCount)
	{
		_maxCubicCount = cubicCount;
	}
	
	/**
	 * Retrieves the current number of talisman slots available.<br>
	 * If the character has not entered the world, it returns a default value of {@code 6}.<br>
	 * Otherwise, it returns the value stored in the {@code _talismanSlots} variable.
	 * @return The total count of talisman slots.
	 */
	public int getTalismanSlots()
	{
		return _talismanSlots.get();
	}
	
	/**
	 * Increases the number of available talisman slots.<br>
	 * This method updates the {@code _talismanSlots} value by the specified amount.
	 * @param count The number of slots to add.
	 */
	public void addTalismanSlots(int count)
	{
		_talismanSlots.addAndGet(count);
	}
	
	/**
	 * Checks if the player is allowed to equip a cloak.<br>
	 * This method returns {@code true} if the character has not entered the world yet.<br>
	 * Otherwise, it returns the current status of the cloak slot.
	 * @return {@code true} if the cloak can be equipped, {@code false} otherwise.
	 */
	public boolean canEquipCloak()
	{
		if (!getActiveChar().hasEnteredWorld())
		{
			return true;
		}
		
		return _cloakSlot;
	}
	
	/**
	 * Updates the status of the cloak slot.<br>
	 * This method sets whether a cloak can be equipped based on the provided value.
	 * @param cloakSlot The new status for the cloak slot. Use {@code true} to enable or {@code false} to disable.
	 */
	public void setCloakSlotStatus(boolean cloakSlot)
	{
		_cloakSlot = cloakSlot;
	}
	
	/**
	 * Checks if the Nevit Hourglass is currently paused.
	 * @return {@code true} if the hourglass is paused, {@code false} otherwise.
	 */
	public boolean hasPausedNevitHourglass()
	{
		return _pausedNevitHourglass;
	}
	
	/**
	 * Sets whether the Nevit Hourglass is currently paused.<br>
	 * This method updates the status and sends a packet to the active character.
	 * @param value The new pause status to apply.
	 */
	public void setPausedNevitHourglassStatus(boolean value)
	{
		_pausedNevitHourglass = value;
		final Player activeChar = getActiveChar();
		activeChar.sendPacket(new ExVoteSystemInfo(activeChar));
	}
	
	/**
	 * Retrieves the current level of the actor.<br>
	 * This method checks for active dual classes or sub-classes first.<br>
	 * If no special class is active, it returns the base level.
	 * @return The current level as a {@code byte}.
	 */
	@Override
	public byte getLevel()
	{
		final Player player = getActiveChar();
		if (player.isSubClassActive())
		{
			final SubClassHolder holder = player.getSubClasses().get(player.getClassIndex());
			if (holder != null)
			{
				return holder.getLevel();
			}
		}
		
		return super.getLevel();
	}
	
	/**
	 * Retrieves the base level of the actor.<br>
	 * This value is obtained from the parent class.
	 * @return the base level as a {@code byte}
	 */
	public byte getBaseLevel()
	{
		return super.getLevel();
	}
	
	/**
	 * Sets the current level of the character.<br>
	 * This method ensures the value does not exceed the maximum allowed level.<br>
	 * It updates the level in the database and for active sub-classes.
	 * @param value The new level to set.
	 */
	@Override
	public void setLevel(byte value)
	{
		byte level = value;
		final int maxLevel = ExperienceData.getInstance().getMaxLevel();
		if (level > (maxLevel - 1))
		{
			level = (byte) (maxLevel - 1);
		}
		
		final Player player = getActiveChar();
		if (player.isSubClassActive())
		{
			player.getSubClasses().get(player.getClassIndex()).setLevel(value);
		}
		else
		{
			super.setLevel(level);
		}
	}
	
	/**
	 * Retrieves the maximum CP for the player.<br>
	 * This value includes both base and modifier stats.<br>
	 * It also triggers a regeneration task if the value changes.
	 * @return The current maximum CP as an {@code int}.
	 */
	@Override
	public int getMaxCp()
	{
		if (PlayerConfig.DISABLE_CP)
		{
			return 0;
		}
		
		// Get the Max CP (base+modifier) of the Player.
		final Player player = getActiveChar();
		final int val = (player == null) ? 1 : (int) getValue(Stat.MAX_CP);
		if (val != _oldMaxCp)
		{
			_oldMaxCp = val;
			
			// Launch a regen task if the new Max CP is higher than the old one.
			if (player != null)
			{
				final PlayerStatus status = player.getStatus();
				final double currentCp = status.getCurrentCp();
				if (currentCp != val)
				{
					status.setCurrentCp(currentCp); // trigger start of regeneration
				}
			}
		}
		
		return val;
	}
	
	/**
	 * Retrieves the maximum health points for the player.<br>
	 * This value includes both base stats and modifiers.<br>
	 * If no active character is found, it returns 1.
	 * @return The current maximum HP as an {@code int}.
	 */
	@Override
	public int getMaxHp()
	{
		// Get the Max HP (base+modifier) of the Player.
		final Player player = getActiveChar();
		final int val = (player == null) ? 1 : (int) getValue(Stat.MAX_HP);
		if (val != _oldMaxHp)
		{
			final int oldMaxHp = _oldMaxHp;
			_oldMaxHp = val;
			
			// Launch a regen task only when the new Max HP is higher than the old one.
			// A recalculation wipes the stats before it pumps them back, so a call landing inside that window reads a lower Max HP,
			// and clamping to it here would cost the player the difference for good. The clamp belongs to onRecalculateStats, which runs on final values.
			if ((player != null) && (val > oldMaxHp))
			{
				final PlayerStatus status = player.getStatus();
				final double currentHp = status.getCurrentHp();
				if (currentHp < val)
				{
					status.setCurrentHp(currentHp); // trigger start of regeneration
				}
			}
		}
		
		return val;
	}
	
	/**
	 * Retrieves the maximum MP for the player.<br>
	 * This value includes both base stats and modifiers.<br>
	 * If no active character is found, it returns 1.
	 * @return The current maximum MP as an {@code int}.
	 */
	@Override
	public int getMaxMp()
	{
		// Get the Max MP (base+modifier) of the Player.
		final Player player = getActiveChar();
		final int val = (player == null) ? 1 : (int) getValue(Stat.MAX_MP);
		if (val != _oldMaxMp)
		{
			_oldMaxMp = val;
			
			// Launch a regen task if the new Max MP is higher than the old one.
			if (player != null)
			{
				final PlayerStatus status = player.getStatus();
				final double currentMp = status.getCurrentMp();
				if (currentMp != val)
				{
					status.setCurrentMp(currentMp); // trigger start of regeneration
				}
			}
		}
		
		return val;
	}
	
	/**
	 * Retrieves the current SP value of the actor.<br>
	 * This method checks if a sub-class is active and returns its SP if applicable.<br>
	 * Otherwise, it returns the base SP from the parent class.
	 * @return The current SP as a {@code long}.
	 */
	@Override
	public long getSp()
	{
		final Player player = getActiveChar();
		if (player.isSubClassActive())
		{
			return player.getSubClasses().get(player.getClassIndex()).getSp();
		}
		
		return super.getSp();
	}
	
	/**
	 * Retrieves the base SP value of the actor.<br>
	 * This method returns the original SP amount before any modifiers are applied.
	 * @return The base SP as a {@code long}.
	 */
	public long getBaseSp()
	{
		return super.getSp();
	}
	
	/**
	 * Sets the current SP value for the character.<br>
	 * This method updates the SP of the active subclass if one is active.<br>
	 * Otherwise, it updates the base SP of the player.
	 * @param value The new SP value to set.
	 */
	@Override
	public void setSp(long value)
	{
		final Player player = getActiveChar();
		if (player.isSubClassActive())
		{
			player.getSubClasses().get(player.getClassIndex()).setSp(value);
		}
		else
		{
			super.setSp(value);
		}
	}
	
	/**
	 * Retrieves the base move speed for a specific movement type.<br>
	 * This method accounts for mount speeds if the player is currently riding.<br>
	 * It also applies the player's penalty modifier to the final result.
	 * @param type The {@code MoveType} to calculate the speed for.
	 * @return The calculated base move speed as a {@code double}.
	 */
	@Override
	public double getBaseMoveSpeed(MoveType type)
	{
		final Player player = getActiveChar();
		if (player.isTransformed())
		{
			final TransformTemplate template = player.getTransformation().getTemplate(player);
			if (template != null)
			{
				return template.getBaseMoveSpeed(type);
			}
		}
		else if (player.isMounted())
		{
			final PetLevelData data = PetData.getInstance().getPetLevelData(player.getMountNpcId(), player.getMountLevel());
			if (data != null)
			{
				return data.getSpeedOnRide(type);
			}
		}
		
		return super.getBaseMoveSpeed(type);
	}
	
	/**
	 * Calculates the current running speed of the character.<br>
	 * This value includes bonuses and applies caps based on {@code PlayerConfig}.<br>
	 * It also accounts for mount penalties such as level differences or hunger.
	 * @return The final calculated run speed as a {@code double}.
	 */
	@Override
	public double getRunSpeed()
	{
		double val = (isRiddenOnLand() ? getBaseMoveSpeed(MoveType.RUN) : super.getRunSpeed()) + PlayerConfig.RUN_SPD_BOOST;
		
		// Apply max run speed cap.
		final Player player = getActiveChar();
		if ((val > PlayerConfig.MAX_RUN_SPEED) && !player.isGM())
		{
			return PlayerConfig.MAX_RUN_SPEED;
		}
		
		// Check for mount penalties.
		if (player.isMounted())
		{
			// if level diff with mount >= 10, it decreases move speed by 50%
			if ((player.getMountLevel() - player.getLevel()) >= 10)
			{
				val /= 2;
			}
			
			// if mount is hungry, it decreases move speed by 50%
			if (player.isHungry())
			{
				val /= 2;
			}
		}
		
		return val;
	}
	
	/**
	 * Retrieves the current walking speed of the character.<br>
	 * This value includes bonuses and applies penalties based on mount status.<br>
	 * It also enforces a maximum speed cap for non-GM players.
	 * @return The calculated walk speed as a {@code double}.
	 */
	@Override
	public double getWalkSpeed()
	{
		double val = (isRiddenOnLand() ? getBaseMoveSpeed(MoveType.WALK) : super.getWalkSpeed()) + PlayerConfig.RUN_SPD_BOOST;
		
		// Apply max run speed cap.
		final Player player = getActiveChar();
		if ((val > PlayerConfig.MAX_RUN_SPEED) && !player.isGM())
		{
			return PlayerConfig.MAX_RUN_SPEED;
		}
		
		if (player.isMounted())
		{
			// if level diff with mount >= 10, it decreases move speed by 50%
			if ((player.getMountLevel() - player.getLevel()) >= 10)
			{
				val /= 2;
			}
			
			// if mount is hungry, it decreases move speed by 50%
			if (player.isHungry())
			{
				val /= 2;
			}
		}
		
		return val;
	}
	
	/**
	 * Checks whether the player rides a mount on land, where the mount moves at its own speed and worn items do not count.
	 * @return {@code true} when riding outside water, otherwise {@code false}.
	 */
	private boolean isRiddenOnLand()
	{
		final Player player = getActiveChar();
		return player.isMounted() && !player.isInsideZone(ZoneId.WATER);
	}
	
	/**
	 * Retrieves the physical attack speed of the player.<br>
	 * This value is capped by {@code PlayerConfig.MAX_PATK_SPEED} for non-GM characters.
	 * @return The calculated physical attack speed as a {@code double}.
	 */
	@Override
	public double getPAtkSpd()
	{
		final double val = super.getPAtkSpd();
		if ((val > PlayerConfig.MAX_PATK_SPEED) && !getActiveChar().isGM())
		{
			return PlayerConfig.MAX_PATK_SPEED;
		}
		
		return val;
	}
	
	/**
	 * Updates the current vitality level based on available points.<br>
	 * Sends a notification message to the player if the level changes.
	 * @param quiet If {@code true}, no messages are sent to the player.
	 */
	private void updateVitalityLevel(boolean quiet)
	{
		final byte level;
		if (_vitalityPoints <= VITALITY_LEVELS[0])
		{
			level = 0;
		}
		else if (_vitalityPoints <= VITALITY_LEVELS[1])
		{
			level = 1;
		}
		else if (_vitalityPoints <= VITALITY_LEVELS[2])
		{
			level = 2;
		}
		else if (_vitalityPoints <= VITALITY_LEVELS[3])
		{
			level = 3;
		}
		else
		{
			level = 4;
		}
		
		if (!quiet && (level != _vitalityLevel))
		{
			final Player player = getActiveChar();
			if (level < _vitalityLevel)
			{
				player.sendPacket(SystemMessageId.YOUR_VITALITY_HAS_DECREASED);
			}
			else
			{
				player.sendPacket(SystemMessageId.YOUR_VITALITY_HAS_INCREASED);
			}
			
			if (level == 0)
			{
				player.sendPacket(SystemMessageId.YOUR_VITALITY_IS_FULLY_EXHAUSTED);
			}
			else if (level == 4)
			{
				player.sendPacket(SystemMessageId.YOUR_VITALITY_IS_AT_MAXIMUM);
			}
		}
		
		_vitalityLevel = level;
	}
	
	/*
	 * Return current vitality points in integer format
	 */
	/**
	 * Retrieves the current vitality points for the character.<br>
	 * This method accounts for active sub-classes if they are enabled.<br>
	 * The result is clamped between {@code MIN_VITALITY_POINTS} and {@code MAX_VITALITY_POINTS}.
	 * @return the total number of vitality points as an {@code int}.
	 */
	public int getVitalityPoints()
	{
		return (int) _vitalityPoints;
	}
	
	/*
	 * Set current vitality points to this value if quiet = true - does not send system messages
	 */
	/**
	 * Sets the current vitality points for the character.<br>
	 * The value is clamped between {@code MIN_VITALITY_POINTS} and {@code MAX_VITALITY_POINTS}.<br>
	 * If {@code quiet} is {@code false}, a system message is sent to notify the player of the change.<br>
	 * This method also updates the party window and broadcasts information to other players.
	 * @param value The new vitality points to set.
	 * @param quiet Whether to suppress the notification messages for the change.
	 */
	public void setVitalityPoints(int value, boolean quiet)
	{
		final int points = Math.clamp(value, MIN_VITALITY_POINTS, MAX_VITALITY_POINTS);
		if (points == _vitalityPoints)
		{
			return;
		}
		
		_vitalityPoints = points;
		updateVitalityLevel(quiet);
		getActiveChar().sendPacket(new ExVitalityPointInfo(getVitalityPoints()));
	}
	
	/**
	 * Updates the current vitality points of the character.<br>
	 * This method handles point limits and optional rate calculations.
	 * @param value The amount to change the vitality by.
	 * @param useRates Whether to apply global configuration rates to the change.
	 * @param quiet Whether to suppress notifications during the update.
	 */
	public synchronized void updateVitalityPoints(float value, boolean useRates, boolean quiet)
	{
		if ((value == 0) || !PlayerConfig.ENABLE_VITALITY)
		{
			return;
		}
		
		float points = value;
		if (useRates)
		{
			final Player player = getActiveChar();
			if (player.isLucky())
			{
				return;
			}
			
			if (points < 0) // vitality consumed
			{
				int stat = (int) getValue(Stat.VITALITY_CONSUME_RATE, 1);
				if (player.getNevitSystem().isAdventBlessingActive())
				{
					stat = -10; // increase Vitality During Blessing
				}
				
				if (stat == 0)
				{
					return;
				}
				
				if (stat < 0)
				{
					points = -points;
				}
			}
			
			if (points > 0)
			{
				// vitality increased
				points *= RatesConfig.RATE_VITALITY_GAIN;
			}
			else
			{
				// vitality decreased
				points *= RatesConfig.RATE_VITALITY_LOST;
			}
		}
		
		if (points > 0)
		{
			points = Math.min(_vitalityPoints + points, MAX_VITALITY_POINTS);
		}
		else
		{
			points = Math.max(_vitalityPoints + points, MIN_VITALITY_POINTS);
		}
		
		if (Math.abs(points - _vitalityPoints) <= 1e-6)
		{
			return;
		}
		
		_vitalityPoints = points;
		updateVitalityLevel(quiet);
	}
	
	/**
	 * Retrieves the current vitality multiplier for the player.<br>
	 * This value is determined by the {@code PlayerConfig.ENABLE_VITALITY} setting.<br>
	 * It uses rates defined in {@code RatesConfig} based on the player's vitality level.
	 * @return The calculated vitality multiplier as a {@code double}.
	 */
	public double getVitalityMultiplier()
	{
		double vitality = 1.0;
		if (PlayerConfig.ENABLE_VITALITY)
		{
			switch (getVitalityLevel())
			{
				case 1:
				{
					vitality = RatesConfig.RATE_VITALITY_LEVEL_1;
					break;
				}
				case 2:
				{
					vitality = RatesConfig.RATE_VITALITY_LEVEL_2;
					break;
				}
				case 3:
				{
					vitality = RatesConfig.RATE_VITALITY_LEVEL_3;
					break;
				}
				case 4:
				{
					vitality = RatesConfig.RATE_VITALITY_LEVEL_4;
					break;
				}
			}
		}
		
		return vitality;
	}
	
	/**
	 * Retrieves the current vitality level of the actor.<br>
	 * This value represents the specific tier or stage of vitality.
	 * @return The current {@code byte} value of the vitality level.
	 */
	public byte getVitalityLevel()
	{
		if (getActiveChar().getNevitSystem().isAdventBlessingActive())
		{
			return 4;
		}
		
		return _vitalityLevel;
	}
	
	/**
	 * Calculates the total experience bonus multiplier for the player.<br>
	 * This includes bonuses from the Vitality system and skills.<br>
	 * The result is capped by {@code PlayerConfig.MAX_BONUS_EXP}.
	 * @return the final calculated experience bonus as a {@code double}.
	 */
	public double getExpBonusMultiplier()
	{
		double bonus = 1.0;
		double vitality = 1.0;
		double nevits = 1.0;
		double hunting = 1.0;
		double bonusExp = 1.0;
		
		// Bonus from Vitality System.
		vitality = getVitalityMultiplier();
		
		// Bonus from Nevit's Blessing
		nevits = getActiveChar().getNevitHourglassMultiplier();
		
		// Nevit's hunting bonus is a bonus from Nevit's Hunting.
		
		// Bonus exp from skills.
		bonusExp = 1 + (getValue(Stat.BONUS_EXP, 0) / 100);
		if (vitality > 1.0)
		{
			bonus += (vitality - 1);
		}
		
		if (nevits > 1.0)
		{
			bonus += (nevits - 1);
		}
		
		if (hunting > 1.0)
		{
			bonus += (hunting - 1);
		}
		
		if (bonusExp > 1)
		{
			bonus += (bonusExp - 1);
		}
		
		// Check for abnormal bonuses.
		bonus = Math.max(bonus, 1);
		if (PlayerConfig.MAX_BONUS_EXP > 0)
		{
			bonus = Math.min(bonus, PlayerConfig.MAX_BONUS_EXP);
		}
		
		return bonus;
	}
	
	/**
	 * Calculates the total multiplier for Skill Points (SP).<br>
	 * This value combines bonuses from the Vitality system and skill stats.<br>
	 * The result is clamped between 1.0 and the maximum allowed in {@code PlayerConfig}.
	 * @return The calculated SP bonus multiplier as a {@code double}.
	 */
	public double getSpBonusMultiplier()
	{
		double bonus = 1.0;
		double vitality = 1.0;
		double nevits = 1.0;
		double hunting = 1.0;
		double bonusSp = 1.0;
		
		// Bonus from Vitality System.
		vitality = getVitalityMultiplier();
		
		// Bonus from Nevit's Blessing
		nevits = getActiveChar().getNevitHourglassMultiplier();
		
		// Nevit's hunting bonus is a bonus from Nevit's Hunting.
		
		// Bonus sp from skills.
		bonusSp = 1 + (getValue(Stat.BONUS_SP, 0) / 100);
		if (vitality > 1.0)
		{
			bonus += (vitality - 1);
		}
		
		if (nevits > 1.0)
		{
			bonus += (nevits - 1);
		}
		
		if (hunting > 1.0)
		{
			bonus += (hunting - 1);
		}
		
		if (bonusSp > 1)
		{
			bonus += (bonusSp - 1);
		}
		
		// Check for abnormal bonuses.
		bonus = Math.max(bonus, 1);
		if (PlayerConfig.MAX_BONUS_SP > 0)
		{
			bonus = Math.min(bonus, PlayerConfig.MAX_BONUS_SP);
		}
		
		return bonus;
	}
	
	/**
	 * Retrieves the multiplier for bonus adena drops.<br>
	 * This value is calculated based on the {@code Stat.BONUS_DROP_ADENA} stat.<br>
	 * It adds the percentage bonus to a base value of {@code 1}.
	 * @return The final multiplier as a {@code double}.
	 */
	public double getBonusDropAdenaMultiplier()
	{
		return 1 + (getValue(Stat.BONUS_DROP_ADENA, 0) / 100);
	}
	
	/**
	 * Calculates the total multiplier for bonus drop amounts.<br>
	 * This value is based on the {@code Stat.BONUS_DROP_AMOUNT} stat.<br>
	 * It adds the percentage bonus to a base value of {@code 1}.
	 * @return The calculated drop amount multiplier as a {@code double}.
	 */
	public double getBonusDropAmountMultiplier()
	{
		return 1 + (getValue(Stat.BONUS_DROP_AMOUNT, 0) / 100);
	}
	
	/**
	 * Retrieves the current bonus drop rate multiplier.<br>
	 * This value is calculated based on the {@code Stat.BONUS_DROP_RATE} stat.<br>
	 * It adds the percentage bonus to a base value of {@code 1}.
	 * @return The total drop rate multiplier as a {@code double}.
	 */
	public double getBonusDropRateMultiplier()
	{
		return 1 + (getValue(Stat.BONUS_DROP_RATE, 0) / 100);
	}
	
	/**
	 * Calculates the multiplier for the bonus spoil rate.<br>
	 * This value is based on the {@code Stat.BONUS_SPOIL_RATE} stat.<br>
	 * It adds the percentage bonus to a base value of 1.
	 * @return The calculated spoil rate multiplier as a {@code double}.
	 */
	public double getBonusSpoilRateMultiplier()
	{
		return 1 + (getValue(Stat.BONUS_SPOIL_RATE, 0) / 100);
	}
	
	@Override
	protected void onRecalculateStats(boolean broadcast)
	{
		super.onRecalculateStats(broadcast);
		
		// Storage limits reach the client only through ExStorageMaxCount, so send it whenever a slot bonus was gained or lost.
		boolean storageChanged = false;
		for (int i = 0; i < STORAGE_STATS.length; i++)
		{
			final double value = getValue(STORAGE_STATS[i], 0);
			if (value != _storageStatValues[i])
			{
				_storageStatValues[i] = value;
				storageChanged = true;
			}
		}
		
		if (storageChanged)
		{
			final Player player = getActiveChar();
			player.sendPacket(new ExStorageMaxCount(player));
		}
	}
}
