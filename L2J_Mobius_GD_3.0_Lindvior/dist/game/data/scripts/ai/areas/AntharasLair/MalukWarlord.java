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
package ai.areas.AntharasLair;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code Maluk Warlord} encounter within the {@code Antharas Lair} area.<br>
 * @author Trevor The Third
 */
public class MalukWarlord extends Script
{
	// NPC
	private static final int MALUK_WARLORD = 22839;
	
	// Skills
	private static final int DEVIL_STRIKE = 6755;
	private static final int REVIVAL = 6752;
	
	// Misc
	private static final double TRIGGER_HP_THRESHOLD = 0.10;
	
	/**
	 * Private constructor for the {@code MalukWarlord} class.<br>
	 * This constructor initializes the script by registering the {@code Maluk Warload} NPC trigger.<br>
	 */
	private MalukWarlord()
	{
		addAttackId(MALUK_WARLORD);
		addAggroRangeEnterId(MALUK_WARLORD);
	}
	
	/**
	 * Handles the event when a player or summon enters the NPC's aggro range.<br>
	 * If the NPC has a stored playable target within a 3D distance of 200 units,<br>
	 * it immediately casts Devil Strike.
	 * @param npc The {@code Npc} that has been entered by the player.
	 * @param player The {@code Player} who triggered the aggro.
	 * @param isSummon A boolean indicating if the action was a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		if ((player == null))
		{
			return;
		}
		
		if (npc.getCurrentMp() < SkillData.getInstance().getSkill(DEVIL_STRIKE, 1).getMpConsume())
		{
			return;
		}
		
		if (npc.calculateDistance3D(player) < 200)
		{
			npc.setTarget(player);
			npc.doCast(SkillData.getInstance().getSkill(DEVIL_STRIKE, 1));
		}
	}
	
	/**
	 * Handles attack events on the NPC, casting the {@code REVIVAL} skill on self,<br>
	 * if HP drops below the trigger threshold and MP is sufficient.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon A boolean indicating if the attacker is a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (npc.getCurrentHp() > (npc.getMaxHp() * TRIGGER_HP_THRESHOLD))
		{
			return;
		}
		
		if (npc.getCurrentMp() < SkillData.getInstance().getSkill(REVIVAL, 1).getMpConsume())
		{
			return;
		}
		npc.setTarget(npc);
		npc.doCast(SkillData.getInstance().getSkill(REVIVAL, 1));
	}
	
	/**
	 * This is the main entry point for the {@code MalukWarlord} class.<br>
	 * It initializes a new instance of the {@code MalukWarlord} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new MalukWarlord();
	}
}
