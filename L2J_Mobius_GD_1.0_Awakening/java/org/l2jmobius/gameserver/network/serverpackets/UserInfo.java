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

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.data.xml.ExperienceData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.appearance.PlayerAppearance;
import org.l2jmobius.gameserver.entity.actor.enums.creature.AttributeType;
import org.l2jmobius.gameserver.entity.actor.holders.player.CubicList;
import org.l2jmobius.gameserver.entity.actor.holders.player.Recommendations;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.cubic.Cubic;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.managers.CursedWeaponsManager;
import org.l2jmobius.gameserver.mechanics.options.AugmentationInstance;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalVisualEffect;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet carries comprehensive information about a player to the client.<br>
 * It contains data such as appearance, inventory, and clan details for the {@code Player} entity.
 * @author Mobius
 */
public class UserInfo extends ServerPacket
{
	private Player _player;
	private int _relation;
	private int _runSpd;
	private int _walkSpd;
	private int _swimRunSpd;
	private int _swimWalkSpd;
	private final int _flRunSpd = 0;
	private final int _flWalkSpd = 0;
	private int _flyRunSpd;
	private int _flyWalkSpd;
	private double _moveMultiplier;
	private double _attackMultiplier;
	private String _title;
	private PlayerAppearance _appearance;
	private Inventory _inventory;
	private int _abnormalMask1;
	private int _abnormalMask2;
	
	/**
	 * Creates a new {@code UserInfo} packet for a specific player.<br>
	 * This constructor automatically includes all available user information components.
	 * @param player The {@code Player} object used to populate the packet data.
	 */
	public UserInfo(Player player)
	{
		if (!player.isSubclassLocked()) // Changing class.
		{
			_player = player;
			_relation = calculateRelation(player);
			_moveMultiplier = player.getMovementSpeedMultiplier();
			_attackMultiplier = player.getAttackSpeedMultiplier();
			_runSpd = (int) Math.round(player.getRunSpeed() / _moveMultiplier);
			_walkSpd = (int) Math.round(player.getWalkSpeed() / _moveMultiplier);
			_swimRunSpd = (int) Math.round(player.getSwimRunSpeed() / _moveMultiplier);
			_swimWalkSpd = (int) Math.round(player.getSwimWalkSpeed() / _moveMultiplier);
			final boolean isFlying = player.isFlying();
			_flyRunSpd = isFlying ? _runSpd : 0;
			_flyWalkSpd = isFlying ? _walkSpd : 0;
			_appearance = player.getAppearance();
			_inventory = player.getInventory();
			// _enchantLevel = _inventory.getWeaponEnchant();
			// _armorEnchant = _inventory.getArmorSetEnchant();
			_title = player.getTitle();
			
			if (player.isGM() && player.isInvisible())
			{
				_title = "[Invisible]";
			}
			
			_abnormalMask1 = player.getAbnormalVisualEffects();
			_abnormalMask2 = player.getAbnormalVisualEffectSpecial();
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		if (_player == null)
		{
			return;
		}
		
		ServerPackets.USER_INFO.writeId(this, buffer);
		buffer.writeInt(_player.getX());
		buffer.writeInt(_player.getY());
		buffer.writeInt(_player.getZ());
		buffer.writeInt(_player.isInVehicle() ? _player.getVehicle().getObjectId() : 0);
		buffer.writeInt(_player.getObjectId());
		buffer.writeString(_appearance.getVisibleName());
		buffer.writeInt(_player.getRace().ordinal());
		buffer.writeInt(_appearance.isFemale());
		buffer.writeInt(_player.getBaseTemplate().getPlayerClass().getRootClass().getId());
		final int playerLevel = _player.getLevel();
		buffer.writeInt(playerLevel);
		buffer.writeLong(_player.getExp());
		buffer.writeDouble((float) (_player.getExp() - ExperienceData.getInstance().getExpForLevel(playerLevel)) / (ExperienceData.getInstance().getExpForLevel(playerLevel + 1) - ExperienceData.getInstance().getExpForLevel(playerLevel)));
		buffer.writeInt(_player.getSTR());
		buffer.writeInt(_player.getDEX());
		buffer.writeInt(_player.getCON());
		buffer.writeInt(_player.getINT());
		buffer.writeInt(_player.getWIT());
		buffer.writeInt(_player.getMEN());
		buffer.writeInt(_player.getMaxHp());
		buffer.writeInt((int) Math.round(_player.getCurrentHp()));
		buffer.writeInt(_player.getMaxMp());
		buffer.writeInt((int) Math.round(_player.getCurrentMp()));
		buffer.writeInt((int) _player.getSp());
		buffer.writeInt(_player.getCurrentLoad());
		buffer.writeInt(_player.getMaxLoad());
		final int cursedWeaponId = _player.getCursedWeaponEquippedId();
		buffer.writeInt(_player.isCursedWeaponEquipped() ? CursedWeaponsManager.getInstance().getLevel(cursedWeaponId) : 0);
		
		for (int slot : getPaperdollOrder())
		{
			buffer.writeInt(_player.getInventory().getPaperdollObjectId(slot));
		}
		
		for (int slot : getPaperdollOrder())
		{
			buffer.writeInt(_player.getInventory().getPaperdollItemDisplayId(slot));
		}
		
		for (int slot : getPaperdollOrder())
		{
			final AugmentationInstance augment = _player.getInventory().getPaperdollAugmentation(slot);
			buffer.writeInt(augment != null ? augment.getOption1Id() : 0);
		}
		
		buffer.writeInt(_inventory.getTalismanSlots());
		buffer.writeInt(_player.getInventory().canEquipCloak());
		
		buffer.writeInt(0); // GoD
		buffer.writeInt(0); // GoD
		buffer.writeInt(0); // GoD
		
		buffer.writeInt(_player.getPAtk());
		buffer.writeInt(_player.getPAtkSpd());
		buffer.writeInt(_player.getPDef());
		buffer.writeInt(_player.getEvasionRate());
		buffer.writeInt(_player.getAccuracy());
		buffer.writeInt(_player.getCriticalHit());
		buffer.writeInt(_player.getMAtk());
		buffer.writeInt(_player.getMAtkSpd());
		buffer.writeInt(_player.getPAtkSpd()); // Seems like atk speed - 1
		buffer.writeInt(_player.getMDef());
		
		buffer.writeInt(0); // GoD
		buffer.writeInt(0); // GoD
		buffer.writeInt(0); // GoD
		
		buffer.writeInt(_player.getPvpFlag());
		buffer.writeInt(_player.getReputation());
		buffer.writeInt(_runSpd);
		buffer.writeInt(_walkSpd);
		buffer.writeInt(_swimRunSpd);
		buffer.writeInt(_swimWalkSpd);
		buffer.writeInt(_flRunSpd);
		buffer.writeInt(_flWalkSpd);
		buffer.writeInt(_flyRunSpd);
		buffer.writeInt(_flyWalkSpd);
		buffer.writeDouble(_moveMultiplier);
		buffer.writeDouble(_attackMultiplier);
		buffer.writeDouble(_player.getCollisionRadius());
		buffer.writeDouble(_player.getCollisionHeight());
		buffer.writeInt(_player.getVisualHair());
		buffer.writeInt(_player.getVisualHairColor());
		buffer.writeInt(_player.getVisualFace());
		final boolean isGM = _player.isGM();
		buffer.writeInt(isGM);
		buffer.writeString(_title);
		buffer.writeInt(_player.getClanId());
		buffer.writeInt(_player.getClanCrestId());
		buffer.writeInt(_player.getAllyId());
		buffer.writeInt(_player.getAllyCrestId());
		buffer.writeInt(_relation);
		buffer.writeByte(_player.getMountType().ordinal());
		buffer.writeByte(_player.getPrivateStoreType().getId());
		buffer.writeByte(_player.getSkillLevel(248) > 0); // Crystallize button
		buffer.writeInt(_player.getPkKills());
		buffer.writeInt(_player.getPvpKills());
		
		final CubicList cubicList = _player.getCubicList();
		buffer.writeShort(cubicList.size());
		for (Cubic cubic : cubicList.getCubics().values())
		{
			buffer.writeShort(cubic == null ? 0 : cubic.getId());
		}
		
		buffer.writeByte(_player.isInMatchingRoom()); // 1-find party members
		final boolean invisible = _player.isInvisible();
		buffer.writeInt(isGM && invisible ? (_abnormalMask1 | AbnormalVisualEffect.STEALTH.getMask()) : _abnormalMask1);
		buffer.writeByte(_player.isInsideZone(ZoneId.WATER) ? 1 : _player.isFlyingMounted() ? 2 : 0);
		buffer.writeInt(_player.getClanPrivileges().getMask());
		final Recommendations recommendations = _player.getRecommendations();
		buffer.writeShort(recommendations.getLeft());
		buffer.writeShort(recommendations.getHave());
		buffer.writeInt(_player.getMountObjectID());
		buffer.writeShort(_player.getInventoryLimit());
		buffer.writeInt(_player.getPlayerClass().getOriginalAwakenId());
		buffer.writeInt(0); // special effects? circles around player...
		buffer.writeInt(_player.getMaxCp());
		buffer.writeInt((int) Math.round(_player.getCurrentCp()));
		buffer.writeByte(_player.getEnchantEffect());
		buffer.writeByte(_player.getTeam().getId());
		buffer.writeInt(_player.getClanCrestLargeId());
		buffer.writeByte(_player.isNoble());
		buffer.writeByte(_player.isHero() || (isGM && GeneralConfig.GM_HERO_AURA));
		buffer.writeByte(_player.isFishing());
		buffer.writeInt(_player.getFishX());
		buffer.writeInt(_player.getFishY());
		buffer.writeInt(_player.getFishZ());
		buffer.writeInt(_appearance.getNameColor());
		buffer.writeByte(_player.isRunning());
		buffer.writeInt(_player.getPledgeClass());
		buffer.writeInt(_player.getPledgeType());
		buffer.writeInt(_player.getAppearance().getTitleColor());
		buffer.writeInt(_player.isCursedWeaponEquipped() ? CursedWeaponsManager.getInstance().getLevel(cursedWeaponId) : 0);
		buffer.writeInt(_player.getTransformationDisplayId());
		buffer.writeShort(_player.getAttackElement().getClientId()); // AttackElement (0 - Fire, 1 - Water, 2 - Wind, 3 - Earth, 4 - Holy, 5 - Dark, -2 - None)
		buffer.writeShort(_player.getAttackElementValue(_player.getAttackElement())); // AttackElementValue
		buffer.writeShort(_player.getDefenseElementValue(AttributeType.FIRE));
		buffer.writeShort(_player.getDefenseElementValue(AttributeType.WATER));
		buffer.writeShort(_player.getDefenseElementValue(AttributeType.WIND));
		buffer.writeShort(_player.getDefenseElementValue(AttributeType.EARTH));
		buffer.writeShort(_player.getDefenseElementValue(AttributeType.HOLY));
		buffer.writeShort(_player.getDefenseElementValue(AttributeType.DARK));
		buffer.writeInt(_player.getAgathionId());
		
		buffer.writeInt(_player.getFame());
		buffer.writeInt(_player.isMinimapAllowed()); // Minimap on Hellbound
		buffer.writeInt(_player.getVitalityPoints());
		buffer.writeInt(isGM && invisible ? (_abnormalMask2 | AbnormalVisualEffect.STEALTH.getMask()) : _abnormalMask2);
		buffer.writeInt(0); // Unknown GOD
		buffer.writeInt(0); // Unknown GOD (1 - Party searching?)
		buffer.writeInt(0); // Unknown GOD
	}
	
	/**
	 * Calculates the social relationship status of a player.<br>
	 * This method checks if the {@code Player} is in a party, clan, or siege.<br>
	 * It also determines if the player holds a leadership role.
	 * @param player The {@code Player} to check for relations.
	 * @return An integer bitmask representing the player's various social statuses.
	 */
	private int calculateRelation(Player player)
	{
		int relation = 0;
		final Party party = player.getParty();
		final Clan clan = player.getClan();
		if (party != null)
		{
			relation |= 0x08; // Party member
			if (party.getLeader() == _player)
			{
				relation |= 0x10; // Party leader
			}
		}
		
		if (clan != null)
		{
			relation |= 0x20; // Clan member
			if (clan.getLeaderId() == player.getObjectId())
			{
				relation |= 0x40; // Clan leader
			}
		}
		
		if (player.getSiegeState() != 0)
		{
			relation |= 0x80; // In siege
			if (player.getSiegeState() == 1)
			{
				relation |= 0x100; // Attacker
			}
		}
		
		return relation;
	}
}
