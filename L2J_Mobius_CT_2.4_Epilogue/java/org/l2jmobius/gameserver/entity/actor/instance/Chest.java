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
package org.l2jmobius.gameserver.entity.actor.instance;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * Represents a chest entity within the game world.<br>
 * This class handles the logic for interacting with and opening chests.<br>
 * It extends {@code Monster} to manage its presence as an interactable object.
 * @author Julian
 */
public class Chest extends Monster
{
	private volatile boolean _isInteracted;
	private volatile boolean _specialDrop;
	
	/**
	 * Creates a new {@code Chest} instance.<br>
	 * This constructor initializes the chest using a provided template.<br>
	 * It sets the default behavior for chests in the game world.
	 * @param template The {@code NpcTemplate} used to define the chest properties.
	 */
	public Chest(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Chest);
		setRandomWalking(false);
		_specialDrop = false;
	}
	
	/**
	 * This method is called when the {@code Chest} entity is first created.<br>
	 * It initializes the internal state of the chest.<br>
	 * It sets the {@code _specialDrop} flag to {@code false}.<br>
	 * It ensures that the chest rewards experience points.
	 */
	@Override
	public void onSpawn()
	{
		super.onSpawn();
		_isInteracted = false;
		_specialDrop = false;
		setMustRewardExpSp(true);
	}
	
	/**
	 * Checks if the chest has been interacted with.
	 * @return {@code true} if the interaction has occurred, {@code false} otherwise.
	 */
	public synchronized boolean isInteracted()
	{
		return _isInteracted;
	}
	
	/**
	 * Marks the chest as having been interacted with.<br>
	 * Sets the {@code _isInteracted} flag to {@code true}.
	 */
	public synchronized void setInteracted()
	{
		_isInteracted = true;
	}
	
	/**
	 * Enables the special drop flag for this chest.<br>
	 * Sets the {@code _specialDrop} field to {@code true}.
	 */
	public synchronized void setSpecialDrop()
	{
		_specialDrop = true;
	}
	
	/**
	 * Handles the logic for dropping items from a chest.<br>
	 * This method determines which {@code NpcData} template to use based on specific ID ranges.<br>
	 * It then calls the parent class method to perform the actual drop.
	 * @param npcTemplate The template of the NPC being interacted with.
	 * @param lastAttacker The creature that last attacked the chest.
	 */
	@Override
	public void doItemDrop(NpcTemplate npcTemplate, Creature lastAttacker)
	{
		int id = getTemplate().getId();
		if (!_specialDrop)
		{
			if ((id >= 18265) && (id <= 18286))
			{
				id += 3536;
			}
			else
			{
				switch (id)
				{
					case 18287:
					case 18288:
					{
						id = 21671;
						break;
					}
					case 18289:
					case 18290:
					{
						id = 21694;
						break;
					}
					case 18291:
					case 18292:
					{
						id = 21717;
						break;
					}
					case 18293:
					case 18294:
					{
						id = 21740;
						break;
					}
					case 18295:
					case 18296:
					{
						id = 21763;
						break;
					}
					case 18297:
					case 18298:
					{
						id = 21786;
						break;
					}
				}
			}
		}
		
		super.doItemDrop(NpcData.getInstance().getTemplate(id), lastAttacker);
	}
	
	// cast - trap chest
	/**
	 * Triggers a random trap effect on the player.<br>
	 * The specific skill used depends on the level of the chest template.<br>
	 * It sends a warning message to the {@code Creature} before applying the effect.
	 * @param player The {@code Creature} who triggered the trap.
	 */
	public void chestTrap(Creature player)
	{
		int trapSkillId = 0;
		final int rnd = Rnd.get(120);
		final int templateLevel = getTemplate().getLevel();
		if (templateLevel >= 61)
		{
			if (rnd >= 90)
			{
				trapSkillId = 4139; // explosion
			}
			else if (rnd >= 50)
			{
				trapSkillId = 4118; // area paralysys
			}
			else if (rnd >= 20)
			{
				trapSkillId = 1167; // poison cloud
			}
			else
			{
				trapSkillId = 223; // sting
			}
		}
		else if (templateLevel >= 41)
		{
			if (rnd >= 90)
			{
				trapSkillId = 4139; // explosion
			}
			else if (rnd >= 60)
			{
				trapSkillId = 96; // bleed
			}
			else if (rnd >= 20)
			{
				trapSkillId = 1167; // poison cloud
			}
			else
			{
				trapSkillId = 4118; // area paralysys
			}
		}
		else if (templateLevel >= 21)
		{
			if (rnd >= 80)
			{
				trapSkillId = 4139; // explosion
			}
			else if (rnd >= 50)
			{
				trapSkillId = 96; // bleed
			}
			else if (rnd >= 20)
			{
				trapSkillId = 1167; // poison cloud
			}
			else
			{
				trapSkillId = 129; // poison
			}
		}
		else
		{
			if (rnd >= 80)
			{
				trapSkillId = 4139; // explosion
			}
			else if (rnd >= 50)
			{
				trapSkillId = 96; // bleed
			}
			else
			{
				trapSkillId = 129; // poison
			}
		}
		
		player.sendMessage("There was a trap!");
		handleCast(player, trapSkillId);
	}
	
	// <--
	// cast casse
	// <--
	/**
	 * Handles the casting of a specific skill by a player.<br>
	 * It checks if the player is alive and within range.<br>
	 * The method determines the correct skill level based on the chest's template level.<br>
	 * It applies the skill effects if the player is not already affected by it.
	 * @param player The {@code Creature} attempting to use the skill.
	 * @param skillId The unique identifier for the skill to be cast.
	 * @return {@code true} if the skill was successfully applied, {@code false} otherwise.
	 */
	private boolean handleCast(Creature player, int skillId)
	{
		int skillLevel = 1;
		final byte level = getTemplate().getLevel();
		if ((level > 20) && (level <= 40))
		{
			skillLevel = 3;
		}
		else if ((level > 40) && (level <= 60))
		{
			skillLevel = 5;
		}
		else if (level > 60)
		{
			skillLevel = 6;
		}
		
		if (player.isDead() || player.isInvisible() || !player.isInsideRadius2D(this, 1500))
		{
			return false;
		}
		
		final Skill skill = SkillData.getInstance().getSkill(skillId, skillLevel);
		if (!player.isAffectedBySkill(skillId))
		{
			skill.applyEffects(this, player);
			broadcastPacket(new MagicSkillUse(this, player, skillId, skillLevel, skill.getHitTime(), 0));
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if the movement of this chest is currently disabled.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if movement is disabled, {@code false} otherwise.
	 */
	@Override
	public boolean isMovementDisabled()
	{
		return true;
	}
	
	/**
	 * Checks if the chest plays random animations.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the chest has a random animation, otherwise {@code false}.
	 */
	@Override
	public boolean hasRandomAnimation()
	{
		return false;
	}
}
