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
package org.l2jmobius.gameserver.entity.actor.instance;

import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.managers.TerritoryWarManager;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a territory ward object used in the territory war system.<br>
 * This entity acts as a physical marker or objective within a contested area.<br>
 * It inherits from {@code Attackable} to allow interaction and combat mechanics.
 */
public class TerritoryWard extends Attackable
{
	/**
	 * Creates a new instance of a {@code TerritoryWard}.<br>
	 * This constructor initializes the ward using the provided template.<br>
	 * It also disables the core AI for this entity.
	 * @param template The {@code NpcTemplate} used to create the ward.
	 */
	public TerritoryWard(NpcTemplate template)
	{
		super(template);
		
		disableCoreAI(true);
	}
	
	/**
	 * Checks if the ward can be attacked by a specific creature.<br>
	 * It verifies if the target is invulnerable or in an inactive zone.<br>
	 * It also checks if the attacker is a player on the correct siege side.<br>
	 * Finally, it ensures the attacker is not an ally of the residence.
	 * @param attacker The {@code Creature} attempting to perform the attack.
	 * @return {@code true} if the ward can be attacked, otherwise {@code false}.
	 */
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		if (isInvul())
		{
			return false;
		}
		
		final Castle castle = getCastle();
		if ((castle == null) || !castle.getZone().isActive())
		{
			return false;
		}
		
		final Player actingPlayer = attacker.asPlayer();
		if (actingPlayer == null)
		{
			return false;
		}
		
		if (actingPlayer.getSiegeSide() == 0)
		{
			return false;
		}
		
		if (TerritoryWarManager.getInstance().isAllyField(actingPlayer, castle.getResidenceId()))
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks if this entity uses random animations.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the entity has random animations, otherwise {@code false}.
	 */
	@Override
	public boolean hasRandomAnimation()
	{
		return false;
	}
	
	/**
	 * This method is called when the {@code TerritoryWard} instance is first created.<br>
	 * It performs initial setup logic for the ward.<br>
	 * It checks if the ward was spawned inside a valid castle zone.
	 */
	@Override
	public void onSpawn()
	{
		super.onSpawn();
		
		if (getCastle() == null)
		{
			LOGGER.warning("TerritoryWard(" + getName() + ") spawned outside Castle Zone!");
		}
	}
	
	/**
	 * Reduces the current health of this ward based on incoming damage.<br>
	 * This method includes specific checks for Territory War conditions.<br>
	 * It ensures that only valid players from opposing sides can deal damage.
	 * @param damage The amount of damage to subtract from the health.
	 * @param attacker The {@code Creature} performing the attack.
	 * @param awake Whether the target is currently awake.
	 * @param isDOT Whether the damage is from a Damage Over Time effect.
	 * @param skill The {@code Skill} used to perform the attack.
	 */
	@Override
	public void reduceCurrentHp(double damage, Creature attacker, boolean awake, boolean isDOT, Skill skill)
	{
		if ((skill != null) || !TerritoryWarManager.getInstance().isTWInProgress())
		{
			return;
		}
		
		final Player actingPlayer = attacker.asPlayer();
		if (actingPlayer == null)
		{
			return;
		}
		
		if (actingPlayer.isCombatFlagEquipped())
		{
			return;
		}
		
		if (actingPlayer.getSiegeSide() == 0)
		{
			return;
		}
		
		final Castle castle = getCastle();
		if (castle == null)
		{
			return;
		}
		
		if (TerritoryWarManager.getInstance().isAllyField(actingPlayer, castle.getResidenceId()))
		{
			return;
		}
		
		super.reduceCurrentHp(damage, attacker, awake, isDOT, skill);
	}
	
	/**
	 * Reduces the current health of this entity based on a Damage Over Time (DOT) effect.<br>
	 * This method checks if the damage should be applied to the ward.<br>
	 * Note that wards are currently immune to DOT effects.
	 * @param i The amount of damage to subtract from the health.
	 * @param attacker The {@code Creature} who initiated the attack.
	 * @param skill The {@code Skill} being used to deal the damage.
	 */
	@Override
	public void reduceCurrentHpByDOT(double i, Creature attacker, Skill skill)
	{
		// Wards can't be damaged by DOTs.
	}
	
	/**
	 * Handles the logic when this ward is destroyed.<br>
	 * It checks if a territory war is active before processing death.<br>
	 * If a {@code Player} kills it, special rewards or respawns occur.
	 * @param killer The {@code Creature} that killed the ward.
	 * @return {@code true} if the ward died successfully, {@code false} otherwise.
	 */
	@Override
	public boolean doDie(Creature killer)
	{
		// Kill the Npc (the corpse disappeared after 7 seconds)
		if (!super.doDie(killer) || (getCastle() == null) || !TerritoryWarManager.getInstance().isTWInProgress())
		{
			return false;
		}
		
		final int id = getId();
		if (killer.isPlayer())
		{
			final Player player = killer.asPlayer();
			if ((player.getSiegeSide() > 0) && !player.isCombatFlagEquipped())
			{
				player.addItem(ItemProcessType.PICKUP, id - 23012, 1, null, false);
			}
			else
			{
				TerritoryWarManager.getInstance().getTerritoryWard(id - 36491).spawnMe();
			}
			
			final SystemMessage sm = new SystemMessage(SystemMessageId.THE_S1_WARD_HAS_BEEN_DESTROYED_C2_NOW_HAS_THE_TERRITORY_WARD);
			sm.addString(getName().replace(" Ward", ""));
			sm.addPcName(player);
			TerritoryWarManager.getInstance().announceToParticipants(sm, 0, 0);
		}
		else
		{
			TerritoryWarManager.getInstance().getTerritoryWard(id - 36491).spawnMe();
		}
		
		decayMe();
		return true;
	}
	
	/**
	 * Handles the logic when a {@code Player} is forced to attack this ward.<br>
	 * This method triggers the standard action sequence for the player.
	 * @param player The {@code Player} who is performing the forced attack.
	 */
	@Override
	public void onForcedAttack(Player player)
	{
		onAction(player);
	}
	
	/**
	 * Handles actions performed by a {@code Player} on this ward.<br>
	 * It sets the ward as the target if it is not already targeted.<br>
	 * If the player interacts, it triggers an attack intention based on distance and reachability.
	 * @param player The {@code Player} performing the action.
	 * @param interact A boolean indicating if the player is interacting with the ward.
	 */
	@Override
	public void onAction(Player player, boolean interact)
	{
		if ((player == null) || !canTarget(player))
		{
			return;
		}
		
		// Check if the Player already target the Npc
		if (this != player.getTarget())
		{
			// Set the target of the Player player
			player.setTarget(this);
		}
		else if (interact)
		{
			if (isAutoAttackable(player) && (Math.abs(player.getZ() - getZ()) < 100))
			{
				player.getAI().setIntentionAttack(this);
			}
			else
			{
				// Send a Server->Client ActionFailed to the Player in order to avoid that the client wait another packet
				player.sendPacket(ActionFailed.STATIC_PACKET);
			}
		}
	}
}
