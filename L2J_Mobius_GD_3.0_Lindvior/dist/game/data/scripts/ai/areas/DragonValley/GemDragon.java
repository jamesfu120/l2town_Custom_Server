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
package ai.areas.DragonValley;

import java.util.Collection;
import java.util.List;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class handles the artificial intelligence for the {@code Gem Dragon} encounter within the {@code DragonValley} area.<br>
 * It covers the power strike it answers with and its reaction to the skills it sees.
 * @author Trevor The Third, Altur
 */
public class GemDragon extends Script
{
	// NPCs
	private static final int GEM_DRAGON = 22830;
	
	// Skills
	private static final int GEM_DRAGON_POWER_STRIKE = 6877;
	
	/**
	 * Private constructor for the {@code GemDragon} class.<br>
	 * This constructor initializes the script by registering the {@code Gem Dragon} NPCs trigger.<br>
	 */
	private GemDragon()
	{
		addAttackId(GEM_DRAGON);
		addSkillSeeId(GEM_DRAGON);
	}
	
	/**
	 * If the caster is within 600 units, the NPC retaliates with {@code GEM_DRAGON_POWER_STRIKE}.
	 * @param npc the NPC that witnessed the skill; skipped if null, dead, or already casting
	 * @param caster the player who cast the skill
	 * @param skill the skill that was observed; no action taken if null
	 * @param targets the targets affected by the observed skill (unused)
	 * @param isSummon whether the caster is a summon (unused)
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, Collection<WorldObject> targets, boolean isSummon)
	{
		if ((npc == null) || npc.isDead())
		{
			return;
		}
		
		if (caster == null)
		{
			return;
		}
		
		if (npc.isCastingNow())
		{
			return;
		}
		
		if (skill != null)
		{
			if (npc.calculateDistance3D(caster) < 600)
			{
				npc.setTarget(caster);
				npc.doCast(SkillData.getInstance().getSkill(GEM_DRAGON_POWER_STRIKE, 1));
			}
		}
	}
	
	/**
	 * Called when this NPC is attacked. If the attacker is valid and this NPC is still alive.<br>
	 * Finds all nearby {@code Gem Dragon}s within range and joins them to the fight.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon A boolean indicating if the attacker is a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if ((npc == null) || npc.isDead())
		{
			return;
		}
		
		final List<Monster> nearbyGroup = World.getVisibleObjectsInRange(npc, Monster.class, 800);
		for (Monster monster : nearbyGroup)
		{
			if ((monster.getId() == GEM_DRAGON) && !monster.isDead() && !monster.isInCombat())
			{
				addAttackPlayerDesire(monster, attacker);
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code GemDragon} class.<br>
	 * It initializes a new instance of the {@code GemDragon} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new GemDragon();
	}
}
