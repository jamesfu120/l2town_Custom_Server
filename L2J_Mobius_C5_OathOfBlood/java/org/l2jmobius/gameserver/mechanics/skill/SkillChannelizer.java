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
package org.l2jmobius.gameserver.mechanics.skill;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.EffectPoint;
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.mechanics.skill.targets.TargetType;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillLaunched;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * This class handles the logic for skills that require a continuous channeling state.<br>
 * It manages the execution and timing of these skills over a period of time.
 * @author UnAfraid
 */
public class SkillChannelizer implements Runnable
{
	private static final Logger LOGGER = Logger.getLogger(SkillChannelizer.class.getName());
	
	private final Creature _channelizer;
	private List<Creature> _channelized;
	
	private Skill _skill;
	private EffectPoint _symbol;
	private ScheduledFuture<?> _task = null;
	
	/**
	 * Creates a new {@code SkillChannelizer} instance.<br>
	 * This constructor initializes the object with a specific creature.<br>
	 * The provided creature will act as the primary source of the channeling effect.
	 * @param channelizer The {@code Creature} that performs the skill channeling.
	 */
	public SkillChannelizer(Creature channelizer)
	{
		_channelizer = channelizer;
	}
	
	/**
	 * Gets the creature that is currently performing the channeling action.
	 * @return The {@code Creature} instance acting as the channelizer.
	 */
	public Creature getChannelizer()
	{
		return _channelizer;
	}
	
	/**
	 * Retrieves the list of creatures currently affected by channeling.
	 * @return a {@code List} of {@code Creature} objects.
	 */
	public List<Creature> getChannelized()
	{
		return _channelized;
	}
	
	/**
	 * Checks if there are any creatures currently being channelized.<br>
	 * It returns {@code true} if the list of channelized targets is not {@code null}.<br>
	 * Otherwise, it returns {@code false}.
	 * @return {@code true} if the skill has active targets, {@code false} otherwise.
	 */
	public boolean hasChannelized()
	{
		return _channelized != null;
	}
	
	/**
	 * Starts the channeling process for a specific skill.<br>
	 * This method checks if the character is already channeling before starting.<br>
	 * It schedules the task using the tick settings from the {@code Skill} object.
	 * @param skill The {@code Skill} to be channeled.
	 */
	public void startChanneling(Skill skill)
	{
		// Verify for same status.
		if (isChanneling())
		{
			LOGGER.warning("Character: " + _channelizer + " is attempting to channel skill but he already does!");
			return;
		}
		
		// Start channeling.
		_skill = skill;
		_symbol = null;
		final long tickInterval = skill.getChannelingTickInterval();
		if (tickInterval > 0)
		{
			_task = ThreadPool.scheduleAtFixedRate(this, skill.getChannelingTickInitialDelay(), tickInterval);
		}
		else
		{
			// A skill without a tick interval channels once, a period of zero would be rejected by the pool.
			_task = ThreadPool.schedule(this, skill.getChannelingTickInitialDelay());
		}
	}
	
	/**
	 * Stops the current channeling process.<br>
	 * This method cancels the active {@code ScheduledFuture} task.<br>
	 * It removes all affected creatures from the channelized list.<br>
	 * The {@code _skill} reference is set to {@code null}.
	 */
	public void stopChanneling()
	{
		// Verify for same status.
		if (!isChanneling())
		{
			LOGGER.warning("Character: " + _channelizer + " is attempting to stop channel skill but he does not!");
			return;
		}
		
		// Cancel the task and unset it.
		_task.cancel(true);
		_task = null;
		
		// Cancel target channelization and unset it.
		if (_channelized != null)
		{
			for (Creature creature : _channelized)
			{
				creature.getSkillChannelized().removeChannelizer(_skill.getChannelingSkillId(), _channelizer);
			}
			
			_channelized = null;
		}
		
		// Remove the symbol with the channel, so a cancelled cast does not leave its area behind.
		final EffectPoint symbol = getSymbol();
		if (symbol != null)
		{
			symbol.deleteMe();
			_symbol = null;
		}
		
		// unset skill.
		_skill = null;
	}
	
	/**
	 * Retrieves the {@code Skill} currently being channeled.<br>
	 * Returns {@code null} if no skill is active.
	 * @return The current {@code Skill} object.
	 */
	public Skill getSkill()
	{
		return _skill;
	}
	
	/**
	 * Checks if the creature is currently performing a channeling action.<br>
	 * It returns {@code true} if a task is active.<br>
	 * It returns {@code false} otherwise.
	 * @return {@code true} if channeling, {@code false} otherwise.
	 */
	public boolean isChanneling()
	{
		return _task != null;
	}
	
	@Override
	public void run()
	{
		if (!isChanneling())
		{
			return;
		}
		
		final Skill skill = _skill;
		if (skill == null)
		{
			return;
		}
		
		try
		{
			final int mpPerChanneling = skill.getMpPerChanneling();
			if (mpPerChanneling > 0)
			{
				// Validate mana per tick.
				if (_channelizer.getCurrentMp() < mpPerChanneling)
				{
					if (_channelizer.isPlayer())
					{
						_channelizer.sendPacket(SystemMessageId.YOUR_SKILL_WAS_REMOVED_DUE_TO_A_LACK_OF_MP);
					}
					
					_channelizer.abortCast();
					return;
				}
				
				// Reduce mana per tick.
				_channelizer.reduceCurrentMp(mpPerChanneling);
			}
			
			// Apply channeling skills on the targets.
			final int channelingSkillId = skill.getChannelingSkillId();
			if (channelingSkillId > 0)
			{
				final Skill baseSkill = SkillData.getInstance().getSkill(channelingSkillId, 1);
				if (baseSkill == null)
				{
					LOGGER.warning(getClass().getSimpleName() + ": skill " + skill + " couldn't find effect id skill: " + channelingSkillId + " !");
					_channelizer.abortCast();
					return;
				}
				
				final List<Creature> targetList = new ArrayList<>();
				final WorldObject target = skill.getTarget(_channelizer, false, false, false);
				if (target != null)
				{
					skill.forEachTargetAffected(_channelizer, target, o ->
					{
						// The ground target falls back to the caster when the area is empty, a channel never hits its own caster.
						if (o.isCreature() && (o != _channelizer))
						{
							targetList.add(o.asCreature());
							o.asCreature().getSkillChannelized().addChannelizer(channelingSkillId, _channelizer);
						}
					});
				}
				
				if (targetList.isEmpty())
				{
					return;
				}
				
				_channelized = targetList;
				
				for (Creature creature : _channelized)
				{
					if (!LocationUtil.checkIfInRange(skill.getEffectRange(), _channelizer, creature, true))
					{
						continue;
					}
					else if (!GeoEngine.getInstance().canSeeTarget(_channelizer, creature))
					{
						continue;
					}
					else
					{
						final int maxSkillLevel = SkillData.getInstance().getMaxLevel(channelingSkillId);
						final int skillLevel = Math.min(creature.getSkillChannelized().getChannerlizersSize(channelingSkillId), maxSkillLevel);
						if (skillLevel == 0)
						{
							continue;
						}
						
						final BuffInfo info = creature.getEffectList().getBuffInfoBySkillId(channelingSkillId);
						if ((info == null) || (info.getSkill().getLevel() < skillLevel))
						{
							final Skill channelingSkill = SkillData.getInstance().getSkill(channelingSkillId, skillLevel);
							if (channelingSkill == null)
							{
								LOGGER.warning(getClass().getSimpleName() + ": Non existent channeling skill requested: " + skill);
								_channelizer.abortCast();
								return;
							}
							
							// Update PvP status
							if (creature.isPlayable() && _channelizer.isPlayer() && channelingSkill.hasNegativeEffect())
							{
								_channelizer.asPlayer().updatePvPStatus(creature);
							}
							
							channelingSkill.applyEffects(_channelizer, creature);
							channelingSkill.applyChannelingEffects(_channelizer, creature);
							if (channelingSkill.hasNegativeEffect())
							{
								// Each hit puts the target in combat, as a normal cast does.
								final Player targetPlayer = creature.asPlayer();
								if (targetPlayer != null)
								{
									targetPlayer.getAI().clientStartAutoAttack();
								}
							}
							
							// Reduce shots.
							final boolean useSpiritShot = skill.useSpiritShot();
							if (useSpiritShot)
							{
								_channelizer.setChargedShot(_channelizer.isChargedShot(ShotType.BLESSED_SPIRITSHOTS) ? ShotType.BLESSED_SPIRITSHOTS : ShotType.SPIRITSHOTS, false);
							}
							else
							{
								_channelizer.setChargedShot(ShotType.SOULSHOTS, false);
							}
							
							// Shots are re-charged every cast.
							final boolean useSoulShot = skill.useSoulShot();
							_channelizer.rechargeShots(useSoulShot, useSpiritShot);
						}
						
						broadcastStrike(skill, creature);
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error while channelizing skill: " + skill + " channelizer: " + _channelizer + " channelized: " + _channelized + "; ", e);
		}
	}
	
	/**
	 * Shows one channel strike on a target.<br>
	 * A ground skill strikes from its symbol, so the client draws the area with the skill's own hit and sound.
	 * @param skill the channeled skill
	 * @param creature the target that was hit
	 */
	private void broadcastStrike(Skill skill, Creature creature)
	{
		final EffectPoint symbol = getSymbol();
		if (symbol != null)
		{
			symbol.broadcastPacket(new MagicSkillUse(symbol, creature, skill.getId(), skill.getLevel(), 0, 0));
			symbol.broadcastPacket(new MagicSkillLaunched(symbol, skill.getId(), skill.getLevel(), creature));
		}
		else
		{
			_channelizer.broadcastSkillPacket(new MagicSkillLaunched(_channelizer, skill.getId(), skill.getLevel(), creature), creature);
		}
	}
	
	/**
	 * Finds the symbol a ground channel skill summoned at its cast point, it is searched once per channel.
	 * @return the symbol with a union skill, or {@code null} if the skill has none
	 */
	private EffectPoint getSymbol()
	{
		if ((_symbol == null) && (_skill != null) && _channelizer.isPlayer() && (_skill.getTargetType() == TargetType.GROUND))
		{
			final Location point = _channelizer.asPlayer().getCurrentSkillWorldPosition();
			if (point != null)
			{
				for (EffectPoint effectPoint : World.getVisibleObjectsInRange(_channelizer, EffectPoint.class, _skill.getCastRange() + 100))
				{
					if ((effectPoint.getSummoner() == _channelizer) && (effectPoint.getX() == point.getX()) && (effectPoint.getY() == point.getY()) && (effectPoint.getTemplate().getParameters().getSkillHolder("union_skill") != null))
					{
						_symbol = effectPoint;
						break;
					}
				}
			}
		}
		
		return _symbol;
	}
}
