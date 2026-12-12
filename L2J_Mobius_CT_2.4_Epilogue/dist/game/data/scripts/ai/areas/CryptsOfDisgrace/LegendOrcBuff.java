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
package ai.areas.CryptsOfDisgrace;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the artificial intelligence for the Legend Orc buffing behavior.<br>
 * It manages how these NPCs apply buffs within the {@code CryptsOfDisgrace} area.
 * @author Altur
 */
public class LegendOrcBuff extends Script
{
	// NPC
	private static final int LEGEND_ORC_BUFF = 18837;
	
	// Skill
	private static final SkillHolder BLESSED_FOCUS = new SkillHolder(6235, 1);
	
	/**
	 * Private constructor for the {@code LegendOrcBuff} class.<br>
	 * This prevents other classes from creating new instances of this script.
	 */
	private LegendOrcBuff()
	{
		addCreatureSeeId(LEGEND_ORC_BUFF);
	}
	
	/**
	 * This method is called when an {@code Npc} sees a {@code Creature}.<br>
	 * It checks if the {@code Creature} is a player.<br>
	 * If it is a player, the {@code Npc} applies the {@code BLESSED_FOCUS} skill effect.
	 * @param npc The {@code Npc} that sees the creature.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer())
		{
			BLESSED_FOCUS.getSkill().applyEffects(npc, creature);
		}
	}
	
	/**
	 * This is the entry point for the {@code LegendOrcBuff} script.<br>
	 * It initializes a new instance of the class to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new LegendOrcBuff();
	}
}
