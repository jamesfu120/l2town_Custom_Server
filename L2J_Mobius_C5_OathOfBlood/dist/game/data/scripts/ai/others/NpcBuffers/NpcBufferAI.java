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
package ai.others.NpcBuffers;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.TamedBeast;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * This class handles the artificial intelligence for NPCs that provide buffs to other entities.<br>
 * It manages the logic for casting {@code Skill} effects and maintaining active {@code BuffInfo} states.
 * @author UnAfraid
 */
public class NpcBufferAI implements Runnable
{
	private final Npc _npc;
	private final NpcBufferSkillData _skillData;
	
	/**
	 * Initializes a new instance of the {@code NpcBufferAI} class.<br>
	 * This constructor sets up the required NPC and skill data for the AI task.
	 * @param npc The {@code Npc} entity that will perform the buffering action.
	 * @param skill The {@code NpcBufferSkillData} containing the specific skill details.
	 */
	protected NpcBufferAI(Npc npc, NpcBufferSkillData skill)
	{
		_npc = npc;
		_skillData = skill;
	}
	
	@Override
	public void run()
	{
		if ((_npc == null) || !_npc.isSpawned() || _npc.isDecayed() || _npc.isDead() || (_skillData == null) || (_skillData.getSkill() == null))
		{
			return;
		}
		
		if ((_npc.getSummoner() == null) || !_npc.getSummoner().isPlayer())
		{
			return;
		}
		
		final Skill skill = _skillData.getSkill();
		final Player player = _npc.getSummoner().asPlayer();
		
		switch (_skillData.getAffectScope())
		{
			case PARTY:
			{
				if (player.isInParty())
				{
					for (Player member : player.getParty().getMembers())
					{
						if (LocationUtil.checkIfInRange(skill.getAffectRange(), _npc, member, true) && !member.isDead())
						{
							skill.applyEffects(player, member);
						}
					}
				}
				else
				{
					if (LocationUtil.checkIfInRange(skill.getAffectRange(), _npc, player, true) && !player.isDead())
					{
						skill.applyEffects(player, player);
					}
				}
				break;
			}
			case RANGE:
			{
				World.forEachVisibleObjectInRange(_npc, Creature.class, skill.getAffectRange(), target ->
				{
					switch (_skillData.getAffectObject())
					{
						case FRIEND:
						{
							if (isFriendly(player, target) && !target.isDead())
							{
								skill.applyEffects(target, target);
							}
							break;
						}
						case NOT_FRIEND:
						{
							if (isEnemy(player, target) && !target.isDead())
							{
								// Update PvP status
								if (target.isPlayable())
								{
									player.updatePvPStatus(target);
								}
								
								skill.applyEffects(target, target);
							}
							break;
						}
					}
				});
				break;
			}
		}
		
		ThreadPool.schedule(this, _skillData.getDelay());
	}
	
	/**
	 * Checks if a {@code Player} is friendly toward a specific {@code Creature}.<br>
	 * This method returns {@code true} if the targets are the same person.<br>
	 * It also checks for shared party, channel, clan, ally, or siege status.<br>
	 * If none of these conditions are met, it returns {@code false}.
	 * @param player The {@code Player} to check.
	 * @param target The {@code Creature} being checked against the player.
	 * @return {@code true} if the entities are friendly, otherwise {@code false}.
	 */
	private boolean isFriendly(Player player, Creature target)
	{
		if (target.isPlayable())
		{
			final Player targetPlayer = target.asPlayer();
			if (player == targetPlayer)
			{
				return true;
			}
			
			if (player.isInPartyWith(targetPlayer))
			{
				return true;
			}
			
			if (player.isInCommandChannelWith(targetPlayer))
			{
				return true;
			}
			
			if (player.isInClanWith(targetPlayer))
			{
				return true;
			}
			
			if (player.isInAllyWith(targetPlayer))
			{
				return true;
			}
			
			if (player.isOnSameSiegeSideWith(targetPlayer))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if a specific {@code Creature} is considered an enemy of a {@code Player}.<br>
	 * This method evaluates friendship, tamed beast ownership, and monster status.<br>
	 * It also checks for PvP flags, karma, war status, and zone restrictions.
	 * @param player The {@code Player} performing the check.
	 * @param target The {@code Creature} being checked as a potential enemy.
	 * @return {@code true} if the target is an enemy, {@code false} otherwise.
	 */
	private boolean isEnemy(Player player, Creature target)
	{
		if (isFriendly(player, target))
		{
			return false;
		}
		
		if (target instanceof TamedBeast)
		{
			return isEnemy(player, ((TamedBeast) target).getOwner());
		}
		
		if (target.isMonster())
		{
			return true;
		}
		
		if (target.isPlayable())
		{
			final Player targetPlayer = target.asPlayer();
			if (!isFriendly(player, targetPlayer))
			{
				if (targetPlayer.getPvpFlag() != 0)
				{
					return true;
				}
				
				if (targetPlayer.getKarma() != 0)
				{
					return true;
				}
				
				if (player.isAtWarWith(targetPlayer))
				{
					return true;
				}
				
				if (targetPlayer.isInsideZone(ZoneId.PVP))
				{
					return true;
				}
			}
		}
		
		return false;
	}
}
