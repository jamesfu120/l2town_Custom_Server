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
package org.l2jmobius.gameserver.taskmanagers;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.custom.AutoPlayConfig;
import org.l2jmobius.gameserver.data.xml.PetSkillData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.holders.player.AutoUseSettingsHolder;
import org.l2jmobius.gameserver.entity.actor.instance.Guard;
import org.l2jmobius.gameserver.entity.item.EtcItem;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.handler.IItemHandler;
import org.l2jmobius.gameserver.handler.ItemHandler;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.targets.TargetType;

/**
 * Manages the background tasks for automatic item and skill usage.<br>
 * This class handles the logic for players who have enabled auto-use features.<br>
 * It ensures that items, skills, and buffs are triggered correctly based on configured settings.
 * @author Mobius
 */
public class AutoUseTaskManager
{
	private static final Set<Set<Player>> POOLS = ConcurrentHashMap.newKeySet();
	private static final Set<Player> AUTO_CASTING = ConcurrentHashMap.newKeySet();
	private static final Set<Player> ADVANCING_PLAYERS = ConcurrentHashMap.newKeySet();
	private static final int POOL_SIZE = 200;
	private static final int TASK_DELAY = 300;
	private static final int REUSE_MARGIN_TIME = 3;
	
	/**
	 * Initializes a new instance of the {@code AutoUseTaskManager}.<br>
	 * This constructor is used to set up the manager for handling auto-use tasks.
	 */
	protected AutoUseTaskManager()
	{
	}
	
	private class AutoUse implements Runnable
	{
		private final Set<Player> _players;
		
		public AutoUse(Set<Player> players)
		{
			_players = players;
		}
		
		@Override
		public void run()
		{
			if (_players.isEmpty())
			{
				return;
			}
			
			for (Player player : _players)
			{
				if (!player.isOnline() || (player.getOfflineMode().isEnabled() && !player.getOfflineMode().isPlayRunning()))
				{
					stopAutoUseTask(player);
					continue;
				}
				
				if (player.isSitting() || player.isStunned() || player.isSleeping() || player.isParalyzed() || player.isControlBlocked() || player.isAlikeDead() || player.isMounted() || (player.isTransformed() && player.getTransformation().isRiding()))
				{
					continue;
				}
				
				final boolean isInPeaceZone = player.isInsideZone(ZoneId.PEACE);
				
				if (AutoPlayConfig.ENABLE_AUTO_ITEM && !isInPeaceZone)
				{
					ITEMS: for (Integer itemId : player.getAutoUseSettings().getAutoSupplyItems())
					{
						if (player.isTeleporting())
						{
							break ITEMS;
						}
						
						final Item item = player.getInventory().getItemByItemId(itemId.intValue());
						if (item == null)
						{
							player.getAutoUseSettings().getAutoSupplyItems().remove(itemId);
							continue ITEMS;
						}
						
						if (item.isOlyRestrictedItem() && player.isInOlympiadMode())
						{
							player.getAutoUseSettings().getAutoSupplyItems().remove(itemId);
							continue ITEMS;
						}
						
						final ItemTemplate template = item.getTemplate();
						if ((template == null) || !template.checkCondition(player, player, false))
						{
							continue ITEMS;
						}
						
						final SkillHolder[] skills = item.getTemplate().getSkills();
						if (skills != null)
						{
							ITEM_SKILL: for (SkillHolder itemSkillHolder : skills)
							{
								final Skill skill = itemSkillHolder.getSkill();
								if (!skill.isActive())
								{
									continue ITEM_SKILL;
								}
								
								if (player.isAffectedBySkill(skill.getId()) || player.hasSkillReuse(skill.getReuseHashCode()) || !skill.checkCondition(player, player))
								{
									continue ITEMS;
								}
							}
						}
						
						final int reuseDelay = item.getReuseDelay();
						if ((reuseDelay <= 0) || ((player.getItemRemainingReuseTime(item.getObjectId()) <= 0) && (player.getReuseDelayOnGroup(item.getSharedReuseGroup()) <= 0)))
						{
							final IItemHandler handler = ItemHandler.getInstance().getHandler(item.getEtcItem());
							if ((handler != null) && handler.onItemUse(player, item, false) && (reuseDelay > 0))
							{
								player.addTimeStampItem(item, reuseDelay);
							}
						}
					}
				}
				
				if (AutoPlayConfig.ENABLE_AUTO_POTION && !isInPeaceZone && (player.getCurrentHpPercent() < player.getAutoPlaySettings().getAutoPotionPercent()))
				{
					final int itemId = player.getAutoUseSettings().getAutoPotionItem();
					if (itemId > 0)
					{
						final Item item = player.getInventory().getItemByItemId(itemId);
						if (item == null)
						{
							player.getAutoUseSettings().setAutoPotionItem(0);
						}
						else
						{
							final int reuseDelay = item.getReuseDelay();
							if ((reuseDelay <= 0) || ((player.getItemRemainingReuseTime(item.getObjectId()) <= 0) && (player.getReuseDelayOnGroup(item.getSharedReuseGroup()) <= 0)))
							{
								final EtcItem etcItem = item.getEtcItem();
								final IItemHandler handler = ItemHandler.getInstance().getHandler(etcItem);
								if ((handler != null) && handler.onItemUse(player, item, false) && (reuseDelay > 0))
								{
									player.addTimeStampItem(item, reuseDelay);
								}
							}
						}
					}
				}
				
				if (AutoPlayConfig.ENABLE_AUTO_SKILL)
				{
					BUFFS: for (Integer skillId : player.getAutoUseSettings().getAutoBuffs())
					{
						// Fixes start area issue.
						if (isInPeaceZone)
						{
							break BUFFS;
						}
						
						// Already casting.
						if (player.isCastingNow())
						{
							break BUFFS;
						}
						
						// Attacking.
						if (player.isAttackingNow())
						{
							break BUFFS;
						}
						
						// Player is teleporting.
						if (player.isTeleporting())
						{
							break BUFFS;
						}
						
						Playable pet = null;
						Skill skill = player.getKnownSkill(skillId);
						if (skill == null)
						{
							if (player.hasServitor() || player.hasPet())
							{
								final Summon summon = player.getSummon();
								skill = summon.getKnownSkill(skillId);
								if (skill == null)
								{
									skill = PetSkillData.getInstance().getKnownSkill(summon, skillId);
								}
								
								if (skill != null)
								{
									pet = summon;
								}
							}
							
							if (skill == null)
							{
								player.getAutoUseSettings().getAutoBuffs().remove(skillId);
								continue BUFFS;
							}
						}
						
						// Buff use check.
						final WorldObject target = player.getTarget();
						if (!canCastBuff(player, target, skill))
						{
							continue BUFFS;
						}
						
						// Playable target cast.
						final Playable caster = pet != null ? pet : player;
						if ((target != null) && (target.isPlayable()))
						{
							final Player targetPlayer = target.asPlayer();
							if (((targetPlayer.getPvpFlag() == 0) && (targetPlayer.getKarma() <= 0)) || (targetPlayer.getParty() == caster.getParty()))
							{
								caster.doCast(skill);
							}
							else
							{
								if (!caster.getEffectList().isAffectedBySkill(skill.getId()))
								{
									final WorldObject savedTarget = target;
									caster.setTarget(caster);
									caster.doCast(skill);
									caster.setTarget(savedTarget);
								}
							}
						}
						else // Target self, cast and re-target.
						{
							final WorldObject savedTarget = target;
							caster.setTarget(caster);
							caster.doCast(skill);
							caster.setTarget(savedTarget);
						}
					}
					
					// Continue when auto play is not enabled.
					if (!player.isAutoPlaying())
					{
						continue;
					}
					
					// A cast completion advances the rotation on its own thread, so a pool pass never selects a second skill under it.
					if (ADVANCING_PLAYERS.add(player))
					{
						try
						{
							final int count = player.getAutoUseSettings().getAutoSkills().size();
							SKILLS: for (int i = 0; i < count; i++)
							{
								// Already casting.
								if (player.isCastingNow())
								{
									break SKILLS;
								}
								
								// Player is teleporting.
								if (player.isTeleporting())
								{
									break SKILLS;
								}
								
								// Acquire next skill.
								Playable pet = null;
								final WorldObject target = player.getTarget();
								final Integer skillId = player.getAutoUseSettings().getNextSkillId();
								Skill skill = player.getKnownSkill(skillId);
								if (skill == null)
								{
									if (player.hasServitor() || player.hasPet())
									{
										final Summon summon = player.getSummon();
										skill = summon.getKnownSkill(skillId);
										if (skill == null)
										{
											skill = PetSkillData.getInstance().getKnownSkill(summon, skillId);
										}
										
										if (skill != null)
										{
											pet = summon;
											pet.setTarget(target);
										}
									}
									
									if (skill == null)
									{
										final AutoUseSettingsHolder autoUseSettings = player.getAutoUseSettings();
										autoUseSettings.getAutoSkills().remove(skillId);
										autoUseSettings.resetSkillOrder();
										break SKILLS;
									}
								}
								
								// Casting on self stops movement.
								if (target == player)
								{
									break SKILLS;
								}
								
								// Check negative effect skill target.
								if ((target == null) || target.asCreature().isDead())
								{
									// Remove queued skill.
									if (player.getQueuedSkill() != null)
									{
										player.setQueuedSkill(null, null, false, false);
									}
									break SKILLS;
								}
								
								// Peace zone and auto attackable checks.
								if (target.isInsideZone(ZoneId.PEACE) || !target.isAutoAttackable(player))
								{
									break SKILLS;
								}
								
								// Do not attack guards.
								if (target instanceof Guard)
								{
									final int targetMode = player.getAutoPlaySettings().getNextTargetMode();
									if ((targetMode != 3 /* NPC */) && (targetMode != 0 /* Any Target */))
									{
										break SKILLS;
									}
								}
								
								// Increment skill order.
								player.getAutoUseSettings().incrementSkillOrder();
								
								// Skill use check.
								final Playable caster = pet != null ? pet : player;
								if (!canUseMagic(caster, target, skill))
								{
									continue SKILLS;
								}
								
								// Use the skill.
								if (pet != null)
								{
									caster.useMagic(skill, null, true, false);
									break SKILLS;
								}
								
								// A player cast is marked so its completion continues the rotation without waiting for the next pass, unless it neither started nor queued.
								AUTO_CASTING.add(player);
								if (!player.useMagic(skill, null, true, false) && (player.getQueuedSkill() == null))
								{
									AUTO_CASTING.remove(player);
								}
								
								break SKILLS;
							}
						}
						finally
						{
							ADVANCING_PLAYERS.remove(player);
						}
					}
				}
			}
		}
		
		private boolean canCastBuff(Player player, WorldObject target, Skill skill)
		{
			if ((target != null) && target.isCreature() && target.asCreature().isAlikeDead() && (skill.getTargetType() != TargetType.SELF) && (skill.getTargetType() != TargetType.NPC_BODY) && (skill.getTargetType() != TargetType.PC_BODY))
			{
				return false;
			}
			
			final Playable playableTarget = (target == null) || !target.isPlayable() || (skill.getTargetType() == TargetType.SELF) ? player : target.asPlayable();
			if ((player != playableTarget) && (player.calculateDistance3D(playableTarget) > skill.getCastRange()))
			{
				return false;
			}
			
			if (!canUseMagic(player, playableTarget, skill))
			{
				return false;
			}
			
			final BuffInfo buffInfo = playableTarget.getEffectList().getBuffInfoBySkillId(skill.getId());
			final BuffInfo abnormalBuffInfo = playableTarget.getEffectList().getFirstBuffInfoByAbnormalType(skill.getAbnormalType());
			if (abnormalBuffInfo != null)
			{
				if (buffInfo != null)
				{
					return (abnormalBuffInfo.getSkill().getId() == buffInfo.getSkill().getId()) && ((buffInfo.getTime() <= REUSE_MARGIN_TIME) || (buffInfo.getSkill().getLevel() < skill.getLevel()));
				}
				
				return (abnormalBuffInfo.getSkill().getAbnormalLevel() < skill.getAbnormalLevel()) || abnormalBuffInfo.isAbnormalType(AbnormalType.NONE);
			}
			
			return buffInfo == null;
		}
		
		private boolean canUseMagic(Playable playable, WorldObject target, Skill skill)
		{
			if ((skill.getItemConsumeCount() > 0) && (playable.getInventory().getInventoryItemCount(skill.getItemConsumeId(), -1) < skill.getItemConsumeCount()))
			{
				return false;
			}
			
			if (playable.isPlayer() && (playable.asPlayer().getCharges() < skill.getChargeConsumeCount()))
			{
				return false;
			}
			
			final int mpConsume = skill.getMpInitialConsume() + skill.getMpConsume();
			if ((mpConsume > 0) && (playable.getCurrentMp() < mpConsume))
			{
				return false;
			}
			
			// Check if monster is spoiled to avoid Spoil (254) and Spoil Festival (302) skill recast.
			if (((skill.getId() == 254) || (skill.getId() == 302)) && (target != null) && target.isMonster() && target.asMonster().isSpoiled())
			{
				return false;
			}
			
			return !playable.isSkillDisabled(skill) && skill.checkCondition(playable, target);
		}
	}
	
	/**
	 * Starts the automatic item use task for a specific player.<br>
	 * This method adds the {@code Player} to an existing pool or creates a new one.<br>
	 * It schedules the task to run at a fixed rate using a thread pool.
	 * @param player The {@code Player} for whom the auto-use task will be started.
	 */
	public synchronized void startAutoUseTask(Player player)
	{
		for (Set<Player> pool : POOLS)
		{
			if (pool.contains(player))
			{
				return;
			}
		}
		
		for (Set<Player> pool : POOLS)
		{
			if (pool.size() < POOL_SIZE)
			{
				pool.add(player);
				return;
			}
		}
		
		final Set<Player> pool = ConcurrentHashMap.newKeySet(POOL_SIZE);
		pool.add(player);
		ThreadPool.schedulePriorityTaskAtFixedRate(new AutoUse(pool), TASK_DELAY, TASK_DELAY);
		POOLS.add(pool);
	}
	
	/**
	 * Continues the auto-skill rotation as soon as a marked cast completes, or picks a new target when the cast finished off the current one.
	 * @param player the player whose cast completed
	 * @param aborted whether the cast was interrupted
	 */
	public void onAutoSkillCastFinished(Player player, boolean aborted)
	{
		// Only a marked cast continues the rotation, and an interrupted one is left to the next pass.
		if (!AUTO_CASTING.remove(player) || aborted || !player.isAutoPlaying())
		{
			return;
		}
		
		final WorldObject target = player.getTarget();
		if ((target == null) || target.asCreature().isDead())
		{
			AutoPlayTaskManager.getInstance().pickNextTarget(player);
		}
		else
		{
			ThreadPool.execute(new AutoUse(Set.of(player)));
		}
	}
	
	/**
	 * Stops the auto-use task for a specific player.<br>
	 * This method resets the skill order in the {@code AutoUseSettingsHolder}.<br>
	 * It also removes the {@code Player} from all active task pools.
	 * @param player The {@code Player} whose auto-use task should be stopped.
	 */
	public void stopAutoUseTask(Player player)
	{
		// A cast still in flight must not continue a rotation that was stopped.
		AUTO_CASTING.remove(player);
		player.getAutoUseSettings().resetSkillOrder();
		for (Set<Player> pool : POOLS)
		{
			if (pool.remove(player))
			{
				return;
			}
		}
	}
	
	/**
	 * Retrieves the singleton instance of the {@code AutoUseTaskManager}.<br>
	 * Use this method to access the manager from anywhere in your code.
	 * @return The active {@code AutoUseTaskManager} instance.
	 */
	public static AutoUseTaskManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final AutoUseTaskManager INSTANCE = new AutoUseTaskManager();
	}
}
