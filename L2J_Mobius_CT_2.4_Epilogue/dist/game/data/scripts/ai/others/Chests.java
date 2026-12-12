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
package ai.others;

import java.util.List;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Chest;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class provides the AI implementation for {@code Chest} objects.<br>
 * It handles the logic for how chests behave within the game world.
 * @author Fulminus
 */
public class Chests extends Script
{
	// NPCs
	// @formatter:off
	private static final int[] TREASURE_CHESTS =
	{
		18265, 18266, 18267, 18268, 18269, 18270, 18271, 18272, 18273, 18274,
		18275, 18276, 18277, 18278, 18279, 18280, 18281, 18282, 18283, 18284,
		18285, 18286, 18287, 18288, 18289, 18290, 18291, 18292, 18293, 18294,
		18295, 18296, 18297, 18298, 21671, 21694, 21717, 21740, 21763, 21786,
		21801, 21802, 21803, 21804, 21805, 21806, 21807, 21808, 21809, 21810,
		21811, 21812, 21813, 21814, 21815, 21816, 21817, 21818, 21819, 21820,
		21821, 21822
	};
	// @formatter:on
	private static final int SKILL_DELUXE_KEY = 2229;
	
	// Base chance for BOX to be opened
	private static final int BASE_CHANCE = 100;
	
	// Percent to decrease base chance when grade of DELUXE key not match
	private static final int LEVEL_DECREASE = 40;
	
	// Chance for a chest to actually be a BOX (as opposed to being a mimic).
	private static final int IS_BOX = 40;
	
	/**
	 * Initializes the {@code Chests} script.<br>
	 * Registers the treasure chest IDs for attack and skill visibility.
	 */
	private Chests()
	{
		addAttackId(TREASURE_CHESTS);
		addSkillSeeId(TREASURE_CHESTS);
	}
	
	/**
	 * Handles the logic when an NPC is targeted by a skill.<br>
	 * This method checks if the target is a {@code Chest}.<br>
	 * It triggers a treasure bomb if a box is forced open by an offensive skill.
	 * @param npc The NPC being targeted by the skill.
	 * @param caster The player who cast the skill.
	 * @param skill The skill that was used.
	 * @param targets A list of objects targeted by the skill.
	 * @param isSummon Indicates if the skill is a summon.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, List<WorldObject> targets, boolean isSummon)
	{
		if (npc instanceof Chest)
		{
			// this behavior is only run when the target of skill is the passed npc (chest)
			// i.e. when the player is attempting to open the chest using a skill
			boolean found = false;
			for (WorldObject target : targets)
			{
				if (target == npc)
				{
					found = true;
					break;
				}
			}
			
			if (!found)
			{
				return;
			}
			
			final Chest chest = (Chest) npc;
			
			// if this has already been interacted, no further ai decisions are needed
			// if it's the first interaction, check if this is a box or mimic
			if (!chest.isInteracted())
			{
				chest.setInteracted();
				
				// if openned by a deluxe key
				if (skill.getId() == SKILL_DELUXE_KEY)
				{
					// check the chance to open the box
					int keyLevelNeeded = chest.getLevel() / 10;
					keyLevelNeeded -= skill.getLevel();
					if (keyLevelNeeded < 0)
					{
						keyLevelNeeded *= -1;
					}
					
					final int chance = BASE_CHANCE - (keyLevelNeeded * LEVEL_DECREASE);
					
					// success, pretend-death with rewards: chest.reduceCurrentHp(99999999, player)
					if (getRandom(100) < chance)
					{
						caster.broadcastSocialAction(3);
						chest.setMustRewardExpSp(false);
						chest.setSpecialDrop();
						chest.reduceCurrentHp(99999999, caster, null);
						return;
					}
					
					caster.broadcastSocialAction(13);
				}
				else
				{
					final Creature originalCaster = isSummon ? caster.getSummon() : caster;
					chest.setRunning();
					chest.addDamageHate(originalCaster, 0, 999);
					chest.getAI().setIntentionAttack(originalCaster);
				}
			}
		}
	}
	
	/**
	 * Handles the logic when an entity attacks a chest.<br>
	 * This method checks if the {@code Npc} is a {@code Chest}.<br>
	 * It triggers a treasure bomb for boxes on their first interaction.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the target.
	 * @param isSummon Whether the attack was performed by a summoned entity.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (npc instanceof Chest)
		{
			final Chest chest = (Chest) npc;
			
			// if this was a mimic, set the target, start the skills and become agro
			if (!chest.isInteracted())
			{
				chest.setInteracted();
				if (getRandom(100) < IS_BOX)
				{
					chest.deleteMe();
				}
				else
				{
					// if this weren't a box, upon interaction start the mimic behaviors...
					// TODO: perhaps a self-buff (skill id 4245) with random chance goes here?
					final Creature originalAttacker = isSummon ? attacker.getSummon() : attacker;
					chest.setRunning();
					chest.addDamageHate(originalAttacker, 0, (damage * 100) / (chest.getLevel() + 7));
					chest.getAI().setIntentionAttack(originalAttacker);
					
					// Maybe here?
					if (getRandomBoolean())
					{
						chest.chestTrap(originalAttacker);
					}
				}
			}
		}
	}
	
	/**
	 * This method serves as the entry point for the {@code Chests} class.<br>
	 * It initializes a new instance of the {@code Chests} object.
	 * @param args A list of command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Chests();
	}
}
