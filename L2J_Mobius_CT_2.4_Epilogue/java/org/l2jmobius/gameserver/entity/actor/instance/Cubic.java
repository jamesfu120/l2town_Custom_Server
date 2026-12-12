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
package org.l2jmobius.gameserver.entity.actor.instance;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.xml.CubicData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.tasks.cubics.CubicAction;
import org.l2jmobius.gameserver.entity.actor.tasks.cubics.CubicDisappear;
import org.l2jmobius.gameserver.entity.actor.tasks.cubics.CubicHeal;
import org.l2jmobius.gameserver.entity.actor.templates.CubicTemplate;
import org.l2jmobius.gameserver.entity.cubic.CubicSelectionMode;
import org.l2jmobius.gameserver.entity.cubic.CubicSkill;
import org.l2jmobius.gameserver.entity.cubic.CubicTargetType;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.managers.DuelManager;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.EffectScope;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Represents a cubic entity within the game world.<br>
 * This class handles the logic and behavior for cubic-type actors.<br>
 * It manages interactions such as skills, healing, and disappearing tasks.
 * @author UnAfraid, Mobius, BazookaRpm
 */
public class Cubic
{
	private static final Logger LOGGER = Logger.getLogger(Cubic.class.getName());
	
	// Type of Cubics
	public static final int STORM_CUBIC = 1;
	public static final int VAMPIRIC_CUBIC = 2;
	public static final int LIFE_CUBIC = 3;
	public static final int VIPER_CUBIC = 4;
	public static final int POLTERGEIST_CUBIC = 5;
	public static final int BINDING_CUBIC = 6;
	public static final int AQUA_CUBIC = 7;
	public static final int SPARK_CUBIC = 8;
	public static final int ATTRACT_CUBIC = 9;
	
	// Max range of cubic skills.
	// TODO: Check/fix the max range
	public static final int MAX_MAGIC_RANGE = 900;
	
	// Cubic skills
	public static final int SKILL_CUBIC_HEAL = 4051;
	
	// Once the use count is spent the cubic keeps acting, but five times slower.
	private static final int EXHAUSTED_DELAY_MULTIPLIER = 5;
	
	private final Player _owner;
	private Creature _target;
	
	private final int _cubicId;
	private final CubicTemplate _template;
	private final int _cubicPower;
	private final int _cubicDelay;
	private final int _cubicSkillChance;
	private final int _cubicMaxCount;
	private final boolean _givenByOther;
	
	private final List<CubicSkill> _cubicSkills;
	
	private Future<?> _disappearTask;
	private Future<?> _actionTask;
	
	/** Uses spent so far, kept here so it survives the action task being stopped and started. */
	private final AtomicInteger _currentCount = new AtomicInteger();
	private volatile boolean _exhausted;
	
	/**
	 * Creates a new instance of a {@code Cubic} entity.<br>
	 * This constructor initializes the cubic properties based on provided values or template data.<br>
	 * It also schedules the disappearance task and triggers initial actions if applicable.
	 * @param owner The {@code Player} who owns this cubic.
	 * @param cubicId The unique identifier for the cubic type.
	 * @param level The level of the cubic.
	 * @param cubicPower The attack power of the cubic.
	 * @param cubicDelay The delay between actions in milliseconds.
	 * @param cubicSkillChance The probability chance for the cubic to use a skill.
	 * @param cubicMaxCount The maximum number of targets the cubic can affect.
	 * @param cubicDuration The duration before the cubic disappears.
	 * @param givenByOther Whether this cubic was granted by another player.
	 */
	public Cubic(Player owner, int cubicId, int level, int cubicPower, int cubicDelay, int cubicSkillChance, int cubicMaxCount, int cubicDuration, boolean givenByOther)
	{
		_owner = owner;
		_cubicId = cubicId;
		_template = CubicData.getInstance().getCubicTemplate(cubicId, level);
		if (_template == null)
		{
			_cubicPower = cubicPower;
			_cubicDelay = cubicDelay * 1000;
			_cubicSkillChance = cubicSkillChance;
			_cubicMaxCount = cubicMaxCount;
			_cubicSkills = java.util.Collections.emptyList();
			LOGGER.warning("Missing cubic template. cubicId: " + cubicId + " level: " + level + " ownerId: " + owner.getObjectId());
		}
		else
		{
			_cubicPower = cubicPower > 0 ? cubicPower : _template.getBaseMAtk();
			_cubicDelay = (cubicDelay > 0 ? cubicDelay : _template.getDelay()) * 1000;
			_cubicSkillChance = cubicSkillChance;
			_cubicMaxCount = cubicMaxCount > -1 ? cubicMaxCount : _template.getMaxCount();
			_cubicSkills = _template.getCubicSkills();
		}
		_givenByOther = givenByOther;
		
		final int duration = cubicDuration > 0 ? cubicDuration : _template != null ? _template.getDuration() : cubicDuration;
		_disappearTask = ThreadPool.schedule(new CubicDisappear(this), duration * 1000);
		if ((_template != null) && (_template.getTargetType() == CubicTargetType.HEAL))
		{
			doAction();
		}
	}
	
	/**
	 * Executes the periodic action for this cubic.<br>
	 * It checks if an {@code _actionTask} is already running.<br>
	 * If not, it schedules a new task based on the template target type.<br>
	 * The task can be either a {@code CubicHeal} or a {@code CubicAction}.
	 */
	public void doAction()
	{
		if ((_actionTask == null) && (_template != null) && !_cubicSkills.isEmpty())
		{
			synchronized (this)
			{
				if (_actionTask == null)
				{
					// A cubic that spent its uses keeps working at a slower pace, so it must not fall back to the normal delay.
					final int delay = _exhausted ? _cubicDelay * EXHAUSTED_DELAY_MULTIPLIER : _cubicDelay;
					final int initialDelay = _exhausted ? delay : 0;
					if (_template.getTargetType() == CubicTargetType.HEAL)
					{
						_actionTask = ThreadPool.scheduleAtFixedRate(new CubicHeal(this), initialDelay, delay);
					}
					else
					{
						_actionTask = ThreadPool.scheduleAtFixedRate(new CubicAction(this, _cubicSkillChance), initialDelay, delay);
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves the unique identifier for this cubic.
	 * @return The {@code int} value of the cubic ID.
	 */
	public int getId()
	{
		return _cubicId;
	}
	
	/**
	 * Retrieves the {@code Player} who owns this cubic.
	 * @return the {@code Player} owner of this object.
	 */
	public Player getOwner()
	{
		return _owner;
	}
	
	/**
	 * Retrieves the power level of the current cubic.<br>
	 * This value is used to determine the strength of the cubic's actions.
	 * @return The {@code int} power value of the cubic.
	 */
	public int getCubicPower()
	{
		return _cubicPower;
	}
	
	/**
	 * Retrieves the current target of this cubic.
	 * @return the {@code Creature} currently being targeted, or {@code null} if there is no target.
	 */
	public Creature getTarget()
	{
		return _target;
	}
	
	/**
	 * Sets the current target for this cubic.<br>
	 * This method updates the {@code _target} field with the provided {@code Creature}.
	 * @param target The {@code Creature} to be set as the new target.
	 */
	public void setTarget(Creature target)
	{
		_target = target;
	}
	
	/**
	 * Retrieves the {@code CubicTemplate} associated with this cubic.
	 * @return the {@code CubicTemplate} object.
	 */
	public CubicTemplate getTemplate()
	{
		return _template;
	}
	
	/**
	 * Retrieves the list of skills associated with this cubic.
	 * @return a {@code List} of {@code CubicSkill} objects.
	 */
	public List<CubicSkill> getCubicSkills()
	{
		return _cubicSkills;
	}
	
	/**
	 * Retrieves the next {@code CubicSkill} to be executed.<br>
	 * This method determines the skill based on the selection mode defined in the template.<br>
	 * It returns {@code null} if no skills are available.
	 * @return The selected {@code CubicSkill} or {@code null}.
	 */
	public CubicSkill getCubicSkill()
	{
		if (getNormalCubicSkillCount() == 0)
		{
			return null;
		}
		
		final CubicSelectionMode selectionMode = _template != null ? _template.getSelectionMode() : CubicSelectionMode.RANDOM;
		switch (selectionMode)
		{
			case ORDERED:
			{
				return getOrderedCubicSkill();
			}
			case WEIGHTED:
			{
				return getWeightedCubicSkill();
			}
			case RANDOM:
			default:
			{
				return getRandomCubicSkill();
			}
		}
	}
	
	/**
	 * Calculates the number of non-priority skills for this cubic.<br>
	 * It iterates through all {@code CubicSkill} objects in the internal list.<br>
	 * Skills marked with priority are excluded from the total count.
	 * @return The total count of normal cubic skills.
	 */
	private int getNormalCubicSkillCount()
	{
		int count = 0;
		for (CubicSkill cubicSkill : _cubicSkills)
		{
			if (!cubicSkill.isPriority())
			{
				count++;
			}
		}
		
		return count;
	}
	
	/**
	 * Selects a random {@code CubicSkill} from the available skills.<br>
	 * It ignores any skills marked as priority.<br>
	 * Returns {@code null} if no suitable skill is found.
	 * @return The selected {@code CubicSkill} or {@code null}.
	 */
	private CubicSkill getRandomCubicSkill()
	{
		int index = Rnd.get(getNormalCubicSkillCount());
		for (CubicSkill cubicSkill : _cubicSkills)
		{
			if (cubicSkill.isPriority())
			{
				continue;
			}
			
			if (index-- == 0)
			{
				return cubicSkill;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves a {@code CubicSkill} based on its trigger rate.<br>
	 * It iterates through the skills and skips those marked as priority.<br>
	 * The first skill that meets the random chance requirement is returned.<br>
	 * Returns {@code null} if no suitable skill is found.
	 * @return The selected {@code CubicSkill} or {@code null}.
	 */
	private CubicSkill getOrderedCubicSkill()
	{
		for (CubicSkill cubicSkill : _cubicSkills)
		{
			if (cubicSkill.isPriority())
			{
				continue;
			}
			
			final int triggerRate = cubicSkill.getTriggerRate();
			if ((triggerRate >= 100) || (Rnd.get(100) < triggerRate))
			{
				return cubicSkill;
			}
		}
		
		return null;
	}
	
	/**
	 * Selects a {@code CubicSkill} based on weighted trigger rates.<br>
	 * It calculates the total rate of all non-priority skills.<br>
	 * If no valid rates exist, it returns a random skill.<br>
	 * Otherwise, it picks a skill proportional to its weight.
	 * @return The selected {@code CubicSkill} object.
	 */
	private CubicSkill getWeightedCubicSkill()
	{
		int totalRate = 0;
		for (CubicSkill cubicSkill : _cubicSkills)
		{
			final boolean isPriority = cubicSkill.isPriority();
			final int triggerRate = cubicSkill.getTriggerRate();
			if (!isPriority && (triggerRate > 0))
			{
				totalRate += triggerRate;
			}
		}
		
		if (totalRate <= 0)
		{
			return getRandomCubicSkill();
		}
		
		int chance = Rnd.get(totalRate);
		for (CubicSkill cubicSkill : _cubicSkills)
		{
			final boolean isPriority = cubicSkill.isPriority();
			final int triggerRate = cubicSkill.getTriggerRate();
			if (isPriority || (triggerRate <= 0))
			{
				continue;
			}
			
			chance -= triggerRate;
			if (chance < 0)
			{
				return cubicSkill;
			}
		}
		
		return getRandomCubicSkill();
	}
	
	/**
	 * Stops the current action of the cubic.<br>
	 * This method clears the {@code _target} and cancels any active {@code _actionTask}.<br>
	 * It sets both {@code _target} and {@code _actionTask} to {@code null}.
	 */
	public void stopAction()
	{
		_target = null;
		if (_actionTask != null)
		{
			_actionTask.cancel(true);
			_actionTask = null;
		}
	}
	
	/**
	 * Counts a successful use of this cubic.
	 */
	public void incrementCurrentCount()
	{
		_currentCount.incrementAndGet();
	}
	
	/**
	 * Indicates whether this cubic has spent all of its uses.
	 * @return {@code true} when the use count reached the maximum, {@code false} otherwise.
	 */
	public boolean isCountExhausted()
	{
		return (_cubicMaxCount > -1) && (_currentCount.get() >= _cubicMaxCount);
	}
	
	/**
	 * Slows the action task down once this cubic has spent all of its uses.<br>
	 * The cubic itself keeps running until its duration expires, only the interval between actions grows.
	 */
	public void slowAction()
	{
		if (_exhausted)
		{
			return;
		}
		
		synchronized (this)
		{
			if (_exhausted)
			{
				return;
			}
			
			_exhausted = true;
			
			// Cancel without interrupting, the action that triggered this is still running.
			if (_actionTask != null)
			{
				_actionTask.cancel(false);
				_actionTask = null;
			}
		}
		
		doAction();
	}
	
	/**
	 * Cancels the scheduled disappear task for this cubic.<br>
	 * It checks if {@code _disappearTask} is not {@code null}.<br>
	 * If it exists, it calls {@code cancel(true)} and sets the task to {@code null}.
	 */
	public void cancelDisappear()
	{
		if (_disappearTask != null)
		{
			_disappearTask.cancel(true);
			_disappearTask = null;
		}
	}
	
	/**
	 * Updates the current target for the {@code Cubic}.<br>
	 * This method determines a valid target based on the owner's current target.<br>
	 * It checks for event conditions, aggro status, and party or clan membership.<br>
	 * If no valid target is found, the internal target remains {@code null}.
	 */
	public void getCubicTarget()
	{
		try
		{
			_target = null;
			final WorldObject ownerTarget = _owner.getTarget();
			if (ownerTarget == null)
			{
				return;
			}
			
			// Custom event targeting
			if (_owner.isOnEvent())
			{
				final Player target = ownerTarget.asPlayer();
				if ((target != null) && ((_owner.getTeam() != target.getTeam()) || _owner.isOnSoloEvent()) && !(target.isDead()))
				{
					_target = ownerTarget.asCreature();
				}
				return;
			}
			
			// Duel targeting
			if (_owner.isInDuel())
			{
				final int duelId = _owner.getDuelId();
				final Player playerA = DuelManager.getInstance().getDuel(duelId).getPlayerA();
				final Player playerB = DuelManager.getInstance().getDuel(duelId).getPlayerB();
				if (DuelManager.getInstance().getDuel(duelId).isPartyDuel())
				{
					final Party partyA = playerA.getParty();
					final Party partyB = playerB.getParty();
					Party partyEnemy = null;
					if (partyA != null)
					{
						if (partyA.getMembers().contains(_owner))
						{
							if (partyB != null)
							{
								partyEnemy = partyB;
							}
							else
							{
								_target = playerB;
							}
						}
						else
						{
							partyEnemy = partyA;
						}
					}
					else
					{
						if (playerA == _owner)
						{
							if (partyB != null)
							{
								partyEnemy = partyB;
							}
							else
							{
								_target = playerB;
							}
						}
						else
						{
							_target = playerA;
						}
					}
					
					if (((_target == playerA) || (_target == playerB)) && (_target == ownerTarget))
					{
						return;
					}
					
					if (partyEnemy != null)
					{
						if (partyEnemy.getMembers().contains(ownerTarget))
						{
							_target = ownerTarget.asCreature();
						}
						return;
					}
				}
				
				if ((playerA != _owner) && (ownerTarget == playerA))
				{
					_target = playerA;
					return;
				}
				
				if ((playerB != _owner) && (ownerTarget == playerB))
				{
					_target = playerB;
					return;
				}
				
				_target = null;
				return;
			}
			
			// Olympiad targeting
			if (_owner.isInOlympiadMode())
			{
				if (_owner.isOlympiadStart() && ownerTarget.isPlayable())
				{
					final Player targetPlayer = ownerTarget.asPlayer();
					if ((targetPlayer != null) && (targetPlayer.getOlympiadGameId() == _owner.getOlympiadGameId()) && (targetPlayer.getOlympiadSide() != _owner.getOlympiadSide()))
					{
						_target = ownerTarget.asCreature();
					}
				}
				return;
			}
			
			// test owners target if it is valid then use it
			if (ownerTarget.isCreature() && (ownerTarget != _owner.getSummon()) && (ownerTarget != _owner))
			{
				// target mob which has aggro on you or your summon
				if (ownerTarget.isAttackable())
				{
					final Attackable attackable = ownerTarget.asAttackable();
					if (attackable.isInAggroList(_owner) && !attackable.isDead())
					{
						_target = ownerTarget.asCreature();
						return;
					}
					
					if (_owner.hasSummon() && attackable.isInAggroList(_owner.getSummon()) && !attackable.isDead())
					{
						_target = ownerTarget.asCreature();
						return;
					}
				}
				
				// get target in pvp or in siege
				Player enemy = null;
				if (((_owner.getPvpFlag() > 0) && !_owner.isInsideZone(ZoneId.PEACE)) || _owner.isInsideZone(ZoneId.PVP))
				{
					if (!ownerTarget.asCreature().isDead())
					{
						enemy = ownerTarget.asPlayer();
					}
					
					if (enemy != null)
					{
						boolean targetIt = true;
						if (_owner.getParty() != null)
						{
							final Party party = _owner.getParty();
							if (party.getMembers().contains(enemy))
							{
								targetIt = false;
							}
							else if ((party.getCommandChannel() != null) && party.getCommandChannel().getMembers().contains(enemy))
							{
								targetIt = false;
							}
						}
						
						if ((_owner.getClan() != null) && !_owner.isInsideZone(ZoneId.PVP))
						{
							if (_owner.getClan().isMember(enemy.getObjectId()))
							{
								targetIt = false;
							}
							
							if ((_owner.getAllyId() > 0) && (enemy.getAllyId() > 0) && (_owner.getAllyId() == enemy.getAllyId()))
							{
								targetIt = false;
							}
						}
						
						if ((enemy.getPvpFlag() == 0) && !enemy.isInsideZone(ZoneId.PVP))
						{
							targetIt = false;
						}
						
						if (enemy.isInsideZone(ZoneId.PEACE))
						{
							targetIt = false;
						}
						
						final byte siegeState = _owner.getSiegeState();
						if ((siegeState > 0) && (siegeState == enemy.getSiegeState()))
						{
							targetIt = false;
						}
						
						if (!enemy.isSpawned())
						{
							targetIt = false;
						}
						
						if (targetIt)
						{
							_target = enemy;
						}
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Cubic target selection failed. cubicId: " + _cubicId + " ownerId: " + _owner.getObjectId(), e);
		}
	}
	
	/**
	 * Applies the effects of a specific {@code Skill} to a {@code Creature}.<br>
	 * This method checks if the target is valid and not invulnerable before applying.<br>
	 * It handles different effect scopes such as general, pvp, pve, and channeling.<br>
	 * Continuous or toggle effects are added to the target's effect list.
	 * @param skill The {@code Skill} to be applied.
	 * @param target The {@code Creature} receiving the effect.
	 */
	private void applyCubicEffects(Skill skill, Creature target)
	{
		if ((target == null) || ((target != _owner) && skill.hasNegativeEffect() && (target.isInvul() || (_owner.isGM() && !_owner.getAccessLevel().canGiveDamage()))))
		{
			return;
		}
		
		if (target.isIgnoringSkillEffects(skill.getId(), skill.getLevel()))
		{
			return;
		}
		
		final boolean addContinuousEffects = skill.isToggle() || skill.isContinuous();
		final BuffInfo info = new BuffInfo(_owner, target, skill, false, null, null);
		skill.applyEffectScope(EffectScope.GENERAL, info, true, addContinuousEffects);
		final EffectScope pvpOrPveEffectScope = _owner.isPlayable() && target.isAttackable() ? EffectScope.PVE : _owner.isPlayable() && target.isPlayable() ? EffectScope.PVP : null;
		skill.applyEffectScope(pvpOrPveEffectScope, info, true, addContinuousEffects);
		skill.applyEffectScope(EffectScope.CHANNELING, info, true, addContinuousEffects);
		if (addContinuousEffects)
		{
			target.getEffectList().add(info);
		}
	}
	
	/**
	 * Executes a continuous cubic skill on multiple targets.<br>
	 * This method checks if each {@code Creature} is alive before applying the effect.<br>
	 * It also handles success calculations for skills with negative effects.
	 * @param skill The {@code Skill} to be executed by the cubic.
	 * @param targets A {@code List} of {@code Creature} objects to receive the skill.
	 */
	public void useCubicContinuous(Skill skill, List<Creature> targets)
	{
		for (Creature target : targets)
		{
			if ((target == null) || target.isDead())
			{
				continue;
			}
			
			final boolean hasNegativeEffect = skill.hasNegativeEffect();
			if (hasNegativeEffect)
			{
				final boolean acted = Formulas.calcCubicSkillSuccess(this, target, skill, Formulas.SHIELD_DEFENSE_FAILED);
				if (!acted)
				{
					_owner.sendPacket(SystemMessageId.YOUR_ATTACK_HAS_FAILED);
					continue;
				}
			}
			
			// Apply effects
			applyCubicEffects(skill, target);
			
			// If this is a negative effect skill notify the duel manager, so it can be removed after the duel (player & target must be in the same duel).
			if (target.isPlayer())
			{
				final Player player = target.asPlayer();
				if (player.isInDuel() && hasNegativeEffect && (_owner.getDuelId() == player.getDuelId()))
				{
					DuelManager.getInstance().onBuff(player, skill);
				}
			}
		}
	}
	
	/**
	 * Executes a magic damage attack using a cubic skill on multiple targets.<br>
	 * This method calculates damage based on critical hits and shield usage.<br>
	 * It also handles attack breaks and vengeance reflections for each target.
	 * @param skill The {@code Skill} to be used by the cubic.
	 * @param targets A {@code List} of {@code Creature} objects to receive the effect.
	 */
	public void useCubicMdam(Skill skill, List<Creature> targets)
	{
		for (Creature target : targets)
		{
			if (target == null)
			{
				continue;
			}
			
			if (target.isAlikeDead())
			{
				if (target.isPlayer() && PlayerConfig.FAKE_DEATH_DAMAGE_STAND)
				{
					target.stopFakeDeath(true);
				}
				else
				{
					continue;
				}
			}
			
			final boolean mcrit = Formulas.calcMCrit(_owner.getMCriticalHit(target, skill));
			final byte shld = Formulas.calcShldUse(_owner, target, skill);
			int damage = (int) Formulas.calcMagicDam(this, target, skill, mcrit, shld);
			if (damage > 0)
			{
				// Manage attack or cast break of the target (calculating rate, sending message...).
				if (!target.isRaid() && Formulas.calcAtkBreak(target, damage))
				{
					target.breakAttack();
					target.breakCast();
				}
				
				// Shield Deflect Magic: If target is reflecting the skill then no damage is done.
				if (target.getStat().getValue(Stat.VENGEANCE_SKILL_MAGIC_DAMAGE, 0) > Rnd.get(100))
				{
					damage = 0;
				}
				else
				{
					_owner.sendDamageMessage(target, damage, mcrit, false, false);
					target.reduceCurrentHp(damage, _owner, skill);
				}
			}
		}
	}
	
	/**
	 * Executes the drain effect of a cubic skill on multiple targets.<br>
	 * This method heals the owner based on a portion of the calculated magic damage.<br>
	 * It also applies damage to each living target in the provided list.
	 * @param skill The {@code Skill} being used by the cubic.
	 * @param targets A {@code List} of {@code Creature} objects to receive the effect.
	 */
	public void useCubicDrain(Skill skill, List<Creature> targets)
	{
		for (Creature target : targets)
		{
			if (target.isAlikeDead())
			{
				continue;
			}
			
			final boolean mcrit = Formulas.calcMCrit(_owner.getMCriticalHit(target, skill));
			final byte shld = Formulas.calcShldUse(_owner, target, skill);
			final int damage = (int) Formulas.calcMagicDam(this, target, skill, mcrit, shld);
			
			// TODO: Unhardcode fixed value
			final double hpAdd = (0.4 * damage);
			final Player owner = _owner;
			final double currentHp = owner.getCurrentHp();
			final int maxHp = owner.getMaxHp();
			final double hp = ((currentHp + hpAdd) > maxHp ? maxHp : (currentHp + hpAdd));
			owner.setCurrentHp(hp);
			
			// Check to see if we should damage the target.
			if ((damage > 0) && !target.isDead())
			{
				target.reduceCurrentHp(damage, _owner, skill);
				
				// Manage attack or cast break of the target (calculating rate, sending message...).
				if (!target.isRaid() && Formulas.calcAtkBreak(target, damage))
				{
					target.breakAttack();
					target.breakCast();
				}
				
				owner.sendDamageMessage(target, damage, mcrit, false, false);
			}
		}
	}
	
	/**
	 * Executes a disabler skill on a list of targets.<br>
	 * This method checks if the target is alive before applying effects.<br>
	 * It handles stun, paralyze, root, and aggression effect types.<br>
	 * Success depends on the cubic skill calculation formulas.
	 * @param skill The {@code Skill} to be used by the cubic.
	 * @param targets A {@code List} of {@code Creature} objects to receive the effect.
	 */
	public void useCubicDisabler(Skill skill, List<Creature> targets)
	{
		for (Creature target : targets)
		{
			if ((target == null) || target.isDead())
			{
				continue;
			}
			
			if (skill.hasEffectType(EffectType.STUN, EffectType.PARALYZE, EffectType.ROOT) && Formulas.calcCubicSkillSuccess(this, target, skill, Formulas.SHIELD_DEFENSE_FAILED))
			{
				// Apply effects
				applyCubicEffects(skill, target);
				
				// If this is a negative effect skill notify the duel manager, so it can be removed after the duel (player & target must be in the same duel).
				if (target.isPlayer())
				{
					final Player player = target.asPlayer();
					if (player.isInDuel() && skill.hasNegativeEffect() && (_owner.getDuelId() == player.getDuelId()))
					{
						DuelManager.getInstance().onBuff(player, skill);
					}
				}
			}
			
			if (skill.hasEffectType(EffectType.AGGRESSION) && Formulas.calcCubicSkillSuccess(this, target, skill, Formulas.SHIELD_DEFENSE_FAILED))
			{
				if (target.isAttackable())
				{
					target.getAI().notifyActionAggression(_owner, (int) ((150 * skill.getPower()) / (target.getLevel() + 7)));
				}
				
				// Apply effects
				applyCubicEffects(skill, target);
			}
		}
	}
	
	/**
	 * Checks if the {@code target} is within a valid distance from the {@code owner}.<br>
	 * This method uses a cubic range calculation based on {@code MAX_MAGIC_RANGE}.<br>
	 * It returns {@code false} if either entity is {@code null}.
	 * @param owner The creature initiating the action.
	 * @param target The creature being checked for proximity.
	 * @return {@code true} if the target is within range, otherwise {@code false}.
	 */
	public static boolean isInCubicRange(Creature owner, Creature target)
	{
		if ((owner == null) || (target == null))
		{
			return false;
		}
		
		// Temporary range check until real behavior of cubics is known/coded.
		final long range = MAX_MAGIC_RANGE;
		final long x = owner.getX() - target.getX();
		final long y = owner.getY() - target.getY();
		final long z = owner.getZ() - target.getZ();
		return (((x * x) + (y * y) + (z * z)) <= (range * range));
	}
	
	/**
	 * Determines the best target for a healing cubic action.<br>
	 * It searches for party members or summons with the lowest health percentage.<br>
	 * If no party exists, it targets the owner or their summon.<br>
	 * The selected target is stored in the {@code _target} field.
	 */
	public void cubicTargetForHeal()
	{
		Creature target = null;
		double percentleft = 100.0;
		Party party = _owner.getParty();
		
		// if owner is in a duel but not in a party duel, then it is the same as he does not have a party
		if (_owner.isInDuel() && !DuelManager.getInstance().getDuel(_owner.getDuelId()).isPartyDuel())
		{
			party = null;
		}
		
		if ((party != null) && !_owner.isInOlympiadMode())
		{
			// Get all visible objects in a spheric area near the Creature.
			// Get a list of Party Members.
			for (Creature partyMember : party.getMembers())
			{
				// if party member not dead, check if he is in cast range of heal cubic and member is in cubic casting range, check if he need heal and if he have the lowest HP
				if (!partyMember.isDead() && isInCubicRange(_owner, partyMember) && (partyMember.getCurrentHp() < partyMember.getMaxHp()) && (percentleft > (partyMember.getCurrentHp() / partyMember.getMaxHp())))
				{
					percentleft = (partyMember.getCurrentHp() / partyMember.getMaxHp());
					target = partyMember;
				}
				
				final Player player = partyMember.asPlayer();
				if (player != null)
				{
					final Summon summon = player.getSummon();
					if (summon != null)
					{
						if (summon.isDead())
						{
							continue;
						}
						
						// If party member's pet not dead, check if it is in cast range of heal cubic.
						if (!isInCubicRange(_owner, summon))
						{
							continue;
						}
						
						// member's pet is in cubic casting range, check if he need heal and if he have the lowest HP
						final double currentHp = summon.getCurrentHp();
						final int maxHp = summon.getMaxHp();
						if ((currentHp < maxHp) && (percentleft > (currentHp / maxHp)))
						{
							percentleft = (currentHp / maxHp);
							target = summon;
						}
					}
				}
			}
		}
		else
		{
			final double ownerCurrentHp = _owner.getCurrentHp();
			final int ownerMaxHp = _owner.getMaxHp();
			if (ownerCurrentHp < ownerMaxHp)
			{
				percentleft = (ownerCurrentHp / ownerMaxHp);
				target = _owner;
			}
			
			if (_owner.hasSummon() && !_owner.getSummon().isDead() && (_owner.getSummon().getCurrentHp() < _owner.getSummon().getMaxHp()) && (percentleft > (_owner.getSummon().getCurrentHp() / _owner.getSummon().getMaxHp())) && isInCubicRange(_owner, _owner.getSummon()))
			{
				target = _owner.getSummon();
			}
		}
		
		_target = target;
	}
	
	/**
	 * Checks if this cubic was provided by another player.<br>
	 * Returns {@code true} if it was given by someone else.<br>
	 * Returns {@code false} if it was not.
	 * @return the status of whether the cubic was given by another entity.
	 */
	public boolean givenByOther()
	{
		return _givenByOther;
	}
}
