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
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.siege.SiegeClan;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.CommonSkill;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client when a {@code Creature} dies.<br>
 * It contains information regarding the death event for synchronization.
 * @author UnAfraid, Nos, Mobius
 */
public class Die extends ServerPacket
{
	private final int _objectId;
	private boolean _toVillage;
	private boolean _toClanHall;
	private boolean _toCastle;
	private boolean _toOutpost;
	private final boolean _isSweepable;
	private boolean _useFeather;
	private boolean _toFortress;
	private int _featherLockTime;
	private boolean _hideAnimation;
	private List<Integer> _items = null;
	private boolean _itemsEnabled;
	
	/**
	 * Creates a new {@code Die} packet for a specific creature.<br>
	 * This constructor calculates the death destination and resurrection status based on the {@code Creature}.<br>
	 * It determines if the entity should return to a village, clan hall, castle, or fortress.
	 * @param creature The {@code Creature} that has died.
	 */
	public Die(Creature creature)
	{
		_objectId = creature.getObjectId();
		if (creature.isPlayer())
		{
			final Clan clan = creature.asPlayer().getClan();
			boolean isInCastleDefense = false;
			boolean isInFortDefense = false;
			SiegeClan siegeClan = null;
			final Castle castle = CastleManager.getInstance().getCastle(creature);
			final Fort fort = FortManager.getInstance().getFort(creature);
			if ((castle != null) && castle.getSiege().isInProgress())
			{
				siegeClan = castle.getSiege().getAttackerClan(clan);
				isInCastleDefense = (siegeClan == null) && castle.getSiege().checkIsDefender(clan);
			}
			else if ((fort != null) && fort.getSiege().isInProgress())
			{
				siegeClan = fort.getSiege().getAttackerClan(clan);
				isInFortDefense = (siegeClan == null) && fort.getSiege().checkIsDefender(clan);
			}
			
			_toVillage = creature.canRevive() && !creature.isPendingRevive();
			_toClanHall = (clan != null) && (clan.getHideoutId() > 0);
			_toCastle = ((clan != null) && (clan.getCastleId() > 0)) || isInCastleDefense;
			_toOutpost = ((siegeClan != null) && !isInCastleDefense && !isInFortDefense && !siegeClan.getFlag().isEmpty());
			_useFeather = creature.getAccessLevel().allowFixedRes() || creature.getInventory().haveItemForSelfResurrection();
			_toFortress = ((clan != null) && (clan.getFortId() > 0)) || isInFortDefense;
			
			final BuffInfo featherLock = creature.getEffectList().getBuffInfoBySkillId(CommonSkill.FEATHER_OF_BLESSING.getId());
			_featherLockTime = featherLock == null ? 0 : featherLock.getTime();
		}
		
		_isSweepable = creature.isAttackable() && creature.isSweepActive();
	}
	
	/**
	 * Sets whether the death animation should be hidden.<br>
	 * Use {@code true} to hide the animation.<br>
	 * Use {@code false} to show the animation.
	 * @param value The boolean state for hiding the animation.
	 */
	public void setHideAnimation(boolean value)
	{
		_hideAnimation = value;
	}
	
	/**
	 * Adds an item to the list of dropped items.<br>
	 * This method ensures the {@code _items} list is initialized if it is null.<br>
	 * It will throw an {@code IndexOutOfBoundsException} if there are already 8 items.
	 * @param itemId The unique identifier of the item to add.
	 */
	public void addItem(int itemId)
	{
		if (_items == null)
		{
			_items = new ArrayList<>(8);
		}
		
		if (_items.size() < 8)
		{
			_items.add(itemId);
		}
		else
		{
			throw new IndexOutOfBoundsException("Die packet doesn't support more then 8 items!");
		}
	}
	
	/**
	 * Retrieves the list of items associated with this {@code Die} packet.<br>
	 * If no items are set, it returns an empty {@code List}.
	 * @return a {@code List<Integer>} containing the item IDs.
	 */
	public List<Integer> getItems()
	{
		return _items != null ? _items : Collections.emptyList();
	}
	
	/**
	 * Sets whether items are enabled for this packet.<br>
	 * This updates the {@code _itemsEnabled} field.
	 * @param value The boolean state to set.
	 */
	public void setItemsEnabled(boolean value)
	{
		_itemsEnabled = value;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.DIE.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_toVillage);
		buffer.writeInt(_toClanHall);
		buffer.writeInt(_toCastle);
		buffer.writeInt(_toOutpost);
		buffer.writeInt(_isSweepable);
		buffer.writeInt(_useFeather);
		buffer.writeInt(_toFortress);
		buffer.writeInt(_featherLockTime); // Disables use Feather button for X seconds
		buffer.writeInt(0); // Adventure's Song
		buffer.writeByte(_hideAnimation);
		buffer.writeInt(_itemsEnabled);
		buffer.writeInt(getItems().size());
		getItems().forEach(buffer::writeInt);
	}
}
