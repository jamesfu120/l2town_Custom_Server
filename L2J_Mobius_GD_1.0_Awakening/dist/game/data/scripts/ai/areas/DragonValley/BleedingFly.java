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

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code Bleeding Fly} encounter within the {@code DragonValley} area.<br>
 * It covers the Bleeding Fly itself along with the {@code Parasitic Leech} it summons.
 * @author Trevor The Third
 */
public class BleedingFly extends Script
{
	// NPC
	private static final int BLEEDING_FLY = 25720;
	private static final int PARASITIC_LEECH = 25734;
	
	// Skills
	private static final int ACUMEN = 6915;
	
	// Misc
	private static final int SPAWN_COUNT = 3;
	private static final int MIN_ADD_SPAWN = 1;
	private static final int MAX_ADD_SPAWN = 3;
	
	/**
	 * Private constructor for the {@code BleedingFly} class.<br>
	 * This constructor initializes the script by registering the {@code Bleeding Fly} NPCs trigger.<br>
	 */
	private BleedingFly()
	{
		addAttackId(BLEEDING_FLY);
	}
	
	/**
	 * Handles the logic when a Bleeding Fly summoning trigger {@code Npc} is attacked by a {@code Player}.<br>
	 * Once below half health, it has a small chance to summon a group of {@code Parasitic Leech} minions to attack the attacker. Once below fourth health, it has a small chance to summon a group of {@code Parasitic Leech} minions with Acumen skill to attack the attacker.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon A boolean indicating if the attacker is a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final int valBleedingFly = npc.getScriptValue();
		if (valBleedingFly >= 2)
		{
			return;
		}
		
		if (npc.getCurrentHp() >= (npc.getMaxHp() / 2))
		{
			return;
		}
		
		if ((valBleedingFly == 1) && (npc.getCurrentHp() >= (npc.getMaxHp() / 4)))
		{
			return;
		}
		npc.setScriptValue(valBleedingFly + 1);
		
		npc.setTarget(npc);
		npc.doCast(SkillData.getInstance().getSkill(ACUMEN, 3));
		final int spawnCount = SPAWN_COUNT + getRandom(MIN_ADD_SPAWN, MAX_ADD_SPAWN);
		for (int i = 0; i < spawnCount; i++)
		{
			final Npc spawn = addSpawn(PARASITIC_LEECH, npc.getX(), npc.getY(), npc.getZ() + 20, npc.getHeading(), true, 0, true);
			addAttackPlayerDesire(spawn, attacker);
		}
	}
	
	/**
	 * This is the main entry point for the {@code BleedingFly} class.<br>
	 * It initializes a new instance of the {@code BleedingFly} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BleedingFly();
	}
}
