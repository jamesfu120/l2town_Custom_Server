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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.holders.PetDataHolder;
import org.l2jmobius.gameserver.data.holders.PetDataHolder.PetSkillLearn;
import org.l2jmobius.gameserver.data.xml.PetData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a baby pet instance in the game world.<br>
 * This class handles the specific behavior and properties of young pets.<br>
 * It extends the base {@code Pet} class to provide specialized functionality.
 */
public class BabyPet extends Pet
{
	private static final int BUFF_CONTROL = 5771;
	private static final int AWAKENING = 5753;
	
	protected List<SkillHolder> _buffs = null;
	protected SkillHolder _majorHeal = null;
	protected SkillHolder _minorHeal = null;
	protected SkillHolder _recharge = null;
	
	private volatile Future<?> _castTask;
	
	protected volatile boolean _bufferMode = true;
	
	/**
	 * Creates a new {@code BabyPet} instance.<br>
	 * This constructor initializes the pet using the provided template and owner.<br>
	 * It also sets the specific instance type to {@code InstanceType.BabyPet}.
	 * @param template The {@code NpcTemplate} used to define the pet's base stats.
	 * @param owner The {@code Player} who owns this pet.
	 * @param control The {@code Item} used to control or summon the pet.
	 */
	public BabyPet(NpcTemplate template, Player owner, Item control)
	{
		super(template, owner, control);
		setInstanceType(InstanceType.BabyPet);
	}
	
	/**
	 * Creates a new {@code BabyPet} instance.<br>
	 * This constructor initializes the pet with specific data and sets its type to {@code InstanceType.BabyPet}.
	 * @param template The {@code NpcTemplate} used to define the pet's base properties.
	 * @param owner The {@code Player} who owns this pet.
	 * @param control The {@code Item} used to summon or control the pet.
	 * @param level The initial level of the pet.
	 */
	public BabyPet(NpcTemplate template, Player owner, Item control, byte level)
	{
		super(template, owner, control, level);
		setInstanceType(InstanceType.BabyPet);
	}
	
	/**
	 * Initializes the baby pet when it is first created in the world.<br>
	 * This method resets internal skills and identifies available healing or buff skills.<br>
	 * It also starts the background casting task for the pet.
	 */
	@Override
	public void onSpawn()
	{
		super.onSpawn();
		stopCastTask();
		_buffs = null;
		_majorHeal = null;
		_minorHeal = null;
		_recharge = null;
		
		final PetDataHolder petData = PetData.getInstance().getPetData(getId());
		if (petData == null)
		{
			return;
		}
		
		double healPower = 0;
		for (PetSkillLearn psl : petData.getAvailableSkills())
		{
			final int level = getLevel();
			if (psl.getMinLevel() > level)
			{
				continue;
			}
			
			final int id = psl.getSkillId();
			final int availableLevel = petData.getAvailableLevel(id, level);
			if (availableLevel == 0)
			{
				continue;
			}
			
			final Skill skill = SkillData.getInstance().getSkill(id, availableLevel);
			if (skill == null)
			{
				continue;
			}
			
			final int skillId = skill.getId();
			if ((skillId == BUFF_CONTROL) || (skillId == AWAKENING))
			{
				continue;
			}
			
			if (skill.hasEffectType(EffectType.MANAHEAL_BY_LEVEL))
			{
				_recharge = new SkillHolder(skill);
				continue;
			}
			
			if (skill.hasEffectType(EffectType.HEAL))
			{
				if (healPower == 0)
				{
					// Set both heal types to the same skill.
					_majorHeal = new SkillHolder(skill);
					_minorHeal = _majorHeal;
					healPower = skill.getPower();
				}
				else
				{
					// Search for the strongest heal skill.
					if (skill.getPower() > healPower)
					{
						_majorHeal = new SkillHolder(skill);
					}
					else
					{
						_minorHeal = new SkillHolder(skill);
					}
				}
				continue;
			}
			
			if (skill.isContinuous() && !skill.isDebuff())
			{
				if (_buffs == null)
				{
					_buffs = new ArrayList<>();
				}
				
				_buffs.add(new SkillHolder(skill));
			}
		}
		
		startCastTask();
	}
	
	/**
	 * Handles the logic for when this pet dies.<br>
	 * It stops any active casting tasks and aborts current skills.
	 * @param killer The {@code Creature} that caused the death.
	 * @return {@code true} if the death was successful, {@code false} otherwise.
	 */
	@Override
	public boolean doDie(Creature killer)
	{
		if (!super.doDie(killer))
		{
			return false;
		}
		
		stopCastTask();
		abortCast();
		return true;
	}
	
	/**
	 * Removes the {@code BabyPet} from the game world.<br>
	 * This method stops any active casting tasks before calling the superclass method.
	 * @param owner The {@code Player} who summoned the pet.
	 */
	@Override
	public synchronized void unSummon(Player owner)
	{
		stopCastTask();
		abortCast();
		super.unSummon(owner);
	}
	
	/**
	 * Revives the {@code BabyPet} instance.<br>
	 * This method calls the parent {@code doRevive()} logic.<br>
	 * It also starts the casting task for the pet.
	 */
	@Override
	public void doRevive()
	{
		super.doRevive();
		startCastTask();
	}
	
	/**
	 * Handles the logic when this {@code BabyPet} instance decays.<br>
	 * It stops any active casting tasks and aborts current casts.<br>
	 * Finally, it calls the decay logic of the parent class.
	 */
	@Override
	public void onDecay()
	{
		stopCastTask();
		abortCast();
		super.onDecay();
	}
	
	/**
	 * Starts the periodic skill casting task for this pet.<br>
	 * This method checks if a task is already running and if the pet is alive.<br>
	 * It schedules a new {@code CastTask} using the {@code ThreadPool}.
	 */
	private synchronized void startCastTask()
	{
		if ((_castTask == null) && !isDead() && ((_majorHeal != null) || ((_buffs != null) && !_buffs.isEmpty()) || (_recharge != null)))
		{
			_castTask = ThreadPool.scheduleAtFixedRate(new CastTask(this), 3000, 2000);
		}
	}
	
	/**
	 * Toggles the current mode of the {@code BabyPet}.<br>
	 * This method switches the value of the internal {@code _bufferMode} flag.<br>
	 * Use this to alternate between different behaviors for the pet.
	 */
	@Override
	public void switchMode()
	{
		_bufferMode = !_bufferMode;
	}
	
	/**
	 * Checks if the pet is currently in support mode.
	 * @return {@code true} if the pet is in support mode, {@code false} otherwise.
	 */
	public boolean isInSupportMode()
	{
		return _bufferMode;
	}
	
	/**
	 * Stops the current casting task if one is active.<br>
	 * This method cancels the {@code _castTask} and sets it to {@code null}.
	 */
	private synchronized void stopCastTask()
	{
		if (_castTask != null)
		{
			_castTask.cancel(false);
			_castTask = null;
		}
	}
	
	/**
	 * Executes a specific skill for the pet.<br>
	 * This method handles stopping current actions and restoring them after casting.<br>
	 * It ensures the owner is within range before starting the magic effect.
	 * @param skill The {@code Skill} to be cast by the pet.
	 */
	protected void castSkill(Skill skill)
	{
		// casting automatically stops any other action (such as autofollow or a move-to).
		// We need to gather the necessary info to restore the previous state.
		final boolean previousFollowStatus = getFollowStatus();
		
		// Pet not following and owner outside cast range.
		if (!previousFollowStatus && !isInsideRadius3D(getOwner(), skill.getCastRange()))
		{
			return;
		}
		
		setTarget(getOwner());
		useMagic(skill, null, false, false);
		
		final SystemMessage msg = new SystemMessage(SystemMessageId.YOUR_PET_USES_S1);
		msg.addSkillName(skill);
		sendPacket(msg);
		
		// Calling useMagic changes the follow status only if the babypet successfully casts the spell rather than failing due to factors like low MP.
		// if the status has actually been changed, revert it. Else, allow the pet to
		// continue whatever it was trying to do.
		// NOTE: This is important since the pet may have been told to attack a target.
		// Reverting the follow status will abort this attack; while aborting to heal is natural, aborting the attack on its own is not acceptable.
		// merely because the timer stroke and without taking any other action...
		if (previousFollowStatus != getFollowStatus())
		{
			setFollowStatus(previousFollowStatus);
		}
	}
	
	private class CastTask implements Runnable
	{
		private final BabyPet _baby;
		private final List<Skill> _currentBuffs = new ArrayList<>();
		
		public CastTask(BabyPet baby)
		{
			_baby = baby;
		}
		
		@Override
		public void run()
		{
			final Player owner = _baby.getOwner();
			
			// If the owner doesn't meet the conditions avoid casting.
			if ((owner == null) || owner.isDead() || owner.isInvul())
			{
				return;
			}
			
			// If the pet doesn't meet the conditions avoid casting.
			if (_baby.isDead() || _baby.isCastingNow() || _baby.isBetrayed() || _baby.isMuted() || _baby.isOutOfControl() || !_baby._bufferMode || (_baby.getAI().getIntention() == Intention.CAST))
			{
				return;
			}
			
			Skill skill = null;
			if (_majorHeal != null)
			{
				// If the owner's HP is more than 80% for Baby Pets and 70% for Improved Baby pets, do nothing.
				// If the owner's HP is very low, under 15% for Baby pets and under 30% for Improved Baby Pets, have 75% chances of using a strong heal.
				// Otherwise, have 25% chances for weak heal.
				final double hpPercent = owner.getCurrentHp() / owner.getMaxHp();
				final boolean isImprovedBaby = isInCategory(CategoryType.BABY_PET_GROUP);
				if ((isImprovedBaby && (hpPercent < 0.3)) || (!isImprovedBaby && (hpPercent < 0.15)))
				{
					skill = _majorHeal.getSkill();
					if (!_baby.isSkillDisabled(skill) && (Rnd.get(100) <= 75) && (_baby.getCurrentMp() >= skill.getMpConsume()))
					{
						castSkill(skill);
						return;
					}
				}
				else if ((_majorHeal.getSkill() != _minorHeal.getSkill()) && ((isImprovedBaby && (hpPercent < 0.7)) || (!isImprovedBaby && (hpPercent < 0.8))))
				{
					// Cast _minorHeal only if it's different than _majorHeal, then pet has two heals available.
					skill = _minorHeal.getSkill();
					if (!_baby.isSkillDisabled(skill) && (Rnd.get(100) <= 25) && (_baby.getCurrentMp() >= skill.getMpConsume()))
					{
						castSkill(skill);
						return;
					}
				}
			}
			
			// Buff Control is not active.
			if (!_baby.isAffectedBySkill(BUFF_CONTROL))
			{
				_currentBuffs.clear();
				final List<SkillHolder> buffs = _buffs;
				if ((buffs != null) && !buffs.isEmpty())
				{
					for (SkillHolder buff : buffs)
					{
						skill = buff.getSkill();
						if (_baby.isSkillDisabled(skill))
						{
							continue;
						}
						
						if (_baby.getCurrentMp() < skill.getMpConsume())
						{
							continue;
						}
						
						// If owner already have the buff, continue.
						final BuffInfo buffInfo = owner.getEffectList().getFirstBuffInfoByAbnormalType(skill.getAbnormalType());
						if ((buffInfo != null) && (skill.getAbnormalLevel() <= buffInfo.getSkill().getAbnormalLevel()))
						{
							continue;
						}
						
						// If owner have the buff blocked, continue.
						if ((owner.getEffectList().getBlockedAbnormalTypes() != null) && owner.getEffectList().getBlockedAbnormalTypes().contains(skill.getAbnormalType()))
						{
							continue;
						}
						
						_currentBuffs.add(skill);
					}
				}
				
				if (!_currentBuffs.isEmpty())
				{
					skill = _currentBuffs.get(Rnd.get(_currentBuffs.size()));
					castSkill(skill);
					_currentBuffs.clear();
					return;
				}
			}
			
			// Buffs and heals were not casted, try recharge when owner is in combat stance.
			if ((_recharge != null) && owner.isInCombat() && ((owner.getCurrentMp() / owner.getMaxMp()) < 0.6) && (Rnd.get(100) <= 60))
			{
				skill = _recharge.getSkill();
				if (!_baby.isSkillDisabled(skill) && (_baby.getCurrentMp() >= skill.getMpConsume()))
				{
					castSkill(skill);
				}
			}
		}
	}
}
