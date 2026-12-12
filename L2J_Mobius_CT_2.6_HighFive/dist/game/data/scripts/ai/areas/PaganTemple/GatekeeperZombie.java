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
package ai.areas.PaganTemple;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the Gatekeeper Zombies at the gate of the Pagan Temple.<br>
 * A visitor carrying one of the three marks walks past them untouched, anyone else is fair game.
 * @author Mobius
 */
public class GatekeeperZombie extends Script
{
	// NPC
	private static final int GATEKEEPER_ZOMBIE = 22136;
	
	// Items
	private static final int[] PAGAN_PASSES =
	{
		8064, // Visitor's Mark
		8065, // Faded Visitor's Mark
		8067, // Pagan's Mark
	};
	
	private GatekeeperZombie()
	{
		addAggroRangeEnterId(GATEKEEPER_ZOMBIE);
		addAttackId(GATEKEEPER_ZOMBIE);
	}
	
	/**
	 * Lets a player with a mark walk by.
	 * @param npc The gatekeeper.
	 * @param player The player who came into range.
	 * @param isSummon Whether the aggro came from a summon.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		if (hasPass(player))
		{
			npc.asAttackable().stopHating(player);
			npc.getAI().setIntentionActive();
		}
	}
	
	/**
	 * Drops the hate again when a player with a mark is the one attacking, so the gate stays open to them.
	 * @param npc The gatekeeper.
	 * @param attacker The attacking player.
	 * @param damage The damage dealt.
	 * @param isSummon Whether a summon dealt it.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (hasPass(attacker))
		{
			npc.asAttackable().stopHating(attacker);
		}
	}
	
	/**
	 * Tells whether a player carries one of the marks that open the gate.
	 * @param player The player to check.
	 * @return {@code true} when the player holds a mark.
	 */
	private static boolean hasPass(Player player)
	{
		for (int pass : PAGAN_PASSES)
		{
			if (player.getInventory().getItemByItemId(pass) != null)
			{
				return true;
			}
		}
		
		return false;
	}
	
	public static void main(String[] args)
	{
		new GatekeeperZombie();
	}
}
