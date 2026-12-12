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
package ai.areas.CrumaTower;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * Handles the artificial intelligence for the {@code Cruma Border} herb totem within the {@code Cruma Tower} area.<br>
 * The totem is born with one of its four buffs chosen at random and leaves after a minute if nobody hits it.<br>
 * Damage cannot kill it: the hit that leaves it at 1 HP gives its buff to the whole party of the attacker, and it falls a second later.
 * @author Altur
 */
public class HerbTotem extends Script
{
	// NPCs
	private static final int CRUMA_BORDER = 18544;
	
	// Misc
	private static final int BUFF_SLOTS = 4;
	private static final int DEATH_DELAY = 1000; // After the buff.
	
	/**
	 * Private constructor for the {@code HerbTotem} class.<br>
	 * This constructor initializes the script by registering the {@code Cruma Border} NPC triggers.<br>
	 */
	private HerbTotem()
	{
		addSpawnId(CRUMA_BORDER);
		addAttackId(CRUMA_BORDER);
	}
	
	/**
	 * A totem nobody hit in its first minute leaves, and a totem that gave its buff falls.
	 * @param event the event name
	 * @param npc the totem
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((npc != null) && !npc.isDead())
		{
			if (event.equals("DESPAWN"))
			{
				if (npc.getVariables().getInt("HIT", 0) == 0)
				{
					npc.deleteMe();
				}
			}
			else if (event.equals("DEATH"))
			{
				npc.doDie(npc);
			}
		}
	}
	
	/**
	 * Picks the buff of this life, keeps the totem alive at 1 HP and starts its minute.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.getVariables().set("BUFF_SLOT", Rnd.get(1, BUFF_SLOTS));
		npc.setUndying(true);
		npc.disableCoreAI(true);
		startScriptTimer("DESPAWN", npc.getParameters().getInt("DespawnTime") * 1000, npc);
	}
	
	/**
	 * Marks the totem as hit and, once it stands at 1 HP, gives its buff to the party of the attacker.
	 * @param npc the totem
	 * @param attacker the player performing the attack
	 * @param damage the amount of damage dealt
	 * @param isSummon whether the attack comes from a summon
	 * @param skill the skill used to perform the attack
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final NpcVariables variables = npc.getVariables();
		variables.set("HIT", 1);
		// The attack event fires before the hit lands on the HP, so the hit is discounted here.
		if (((npc.getCurrentHp() - damage) > 1) || (variables.getInt("BUFFED", 0) == 1))
		{
			return;
		}
		
		variables.set("BUFFED", 1);
		final Skill buff = npc.getParameters().getObject("Skill0" + variables.getInt("BUFF_SLOT") + "_ID", SkillHolder.class).getSkill();
		final Party party = attacker.getParty();
		if (party != null)
		{
			for (Player member : party.getMembers())
			{
				giveBuff(npc, member, buff);
			}
		}
		else
		{
			giveBuff(npc, attacker, buff);
		}
		
		startScriptTimer("DEATH", DEATH_DELAY, npc);
	}
	
	/**
	 * Shows the cast and applies the buff straight away: a monster cast drops its playable targets, this one is the retail reward of the totem.
	 * @param npc the totem
	 * @param player the player receiving the buff
	 * @param buff the buff of this totem
	 */
	private static void giveBuff(Npc npc, Player player, Skill buff)
	{
		npc.broadcastPacket(new MagicSkillUse(npc, player, buff.getId(), buff.getLevel(), 0, 0));
		buff.applyEffects(npc, player);
	}
	
	/**
	 * Main entry point for the HerbTotem script.
	 * @param args Command line arguments (unused).
	 */
	public static void main(String[] args)
	{
		new HerbTotem();
	}
}
