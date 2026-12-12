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

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSignsFestival;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdate;

/**
 * This class manages all attackable festival NPCs spawned during the Festival of Darkness.<br>
 * It handles specific behaviors for monsters participating in this event.
 * @author Tempy, Mobius
 */
public class FestivalMonster extends Monster
{
	protected int _bonusMultiplier = 1;
	
	/**
	 * Creates a new {@code FestivalMonster} instance.<br>
	 * This constructor initializes the monster using a provided template.<br>
	 * It also sets the specific {@code InstanceType}.
	 * @param template The {@code NpcTemplate} used to define the monster's properties.
	 */
	public FestivalMonster(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.FestivalMonster);
	}
	
	/**
	 * Sets the multiplier for offering bonuses.<br>
	 * This value determines how much extra reward is given.
	 * @param bonusMultiplier the new {@code int} multiplier to apply
	 */
	public void setOfferingBonus(int bonusMultiplier)
	{
		_bonusMultiplier = bonusMultiplier;
	}
	
	/**
	 * Checks if the monster can be attacked by a specific creature.<br>
	 * This method prevents {@code FestivalMonster} instances from attacking each other.
	 * @param attacker The {@code Creature} attempting to perform an attack.
	 * @return {@code true} if the monster can be attacked, {@code false} otherwise.
	 */
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		return !(attacker instanceof FestivalMonster);
	}
	
	/**
	 * Checks if the monster will attack players automatically.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the monster is aggressive.
	 */
	@Override
	public boolean isAggressive()
	{
		return true;
	}
	
	/**
	 * Checks if the monster uses random animations.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the monster has random animations, otherwise {@code false}.
	 */
	@Override
	public boolean hasRandomAnimation()
	{
		return false;
	}
	
	/**
	 * Handles the item drops for this monster.<br>
	 * It credits the kill to the {@code Player} behind the {@code lastAttacker}, the owner for a summon.<br>
	 * If the player is in a party, it gives a festival offering to the leader.<br>
	 * Finally, it calls the standard drop logic.
	 * @param lastAttacker The creature that dealt the final blow.
	 */
	@Override
	public void doItemDrop(Creature lastAttacker)
	{
		// A summon's kill counts for its owner.
		final Player killingChar = lastAttacker.asPlayer();
		if (killingChar == null)
		{
			return;
		}
		
		final Party associatedParty = killingChar.getParty();
		if (associatedParty == null)
		{
			return;
		}
		
		final Player partyLeader = associatedParty.getLeader();
		final Item addedOfferings = partyLeader.getInventory().addItem(ItemProcessType.REWARD, SevenSignsFestival.FESTIVAL_OFFERING_ID, _bonusMultiplier, partyLeader, this);
		final InventoryUpdate iu = new InventoryUpdate();
		if (addedOfferings.getCount() != _bonusMultiplier)
		{
			iu.addModifiedItem(addedOfferings);
		}
		else
		{
			iu.addNewItem(addedOfferings);
		}
		
		partyLeader.sendInventoryUpdate(iu);
		
		super.doItemDrop(lastAttacker); // Normal drop
	}
}
