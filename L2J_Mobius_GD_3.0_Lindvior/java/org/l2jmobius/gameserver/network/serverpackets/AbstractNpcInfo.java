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

import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.config.custom.ChampionMonstersConfig;
import org.l2jmobius.gameserver.config.custom.MultilingualSupportConfig;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.data.xml.NpcNameLocalisationData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.instance.Doppelganger;
import org.l2jmobius.gameserver.entity.actor.instance.Guard;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalVisualEffect;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This class serves as a base for all server packets that transmit information about {@code Npc} entities.<br>
 * It provides common functionality for serializing NPC data to the client.
 * @author Trevor The Third
 */
public abstract class AbstractNpcInfo extends ServerPacket
{
	protected int _x;
	protected int _y;
	protected int _z;
	protected int _heading;
	protected int _displayId;
	protected boolean _isAttackable;
	protected boolean _isSummoned;
	protected int _mAtkSpd;
	protected int _pAtkSpd;
	protected final int _runSpd;
	protected final int _walkSpd;
	protected final int _swimRunSpd;
	protected final int _swimWalkSpd;
	protected final int _flyRunSpd;
	protected final int _flyWalkSpd;
	protected double _moveMultiplier;
	protected double _attackMultiplier;
	protected int _rhand;
	protected int _lhand;
	protected int _chest;
	protected int _enchantEffect;
	protected float _collisionHeight;
	protected float _collisionRadius;
	
	protected String _name = "";
	protected String _title = "";
	protected int _clanCrest = 0;
	protected int _allyCrest = 0;
	protected int _clanId = 0;
	protected int _allyId = 0;
	protected final Set<AbnormalVisualEffect> _abnormalVisualEffects;
	
	public AbstractNpcInfo(Creature creature)
	{
		_x = creature.getX();
		_y = creature.getY();
		_z = creature.getZ();
		_heading = creature.getHeading();
		_mAtkSpd = creature.getMAtkSpd();
		_pAtkSpd = creature.getPAtkSpd();
		_moveMultiplier = creature.getMovementSpeedMultiplier();
		_attackMultiplier = creature.getAttackSpeedMultiplier();
		_runSpd = (int) Math.round(creature.getRunSpeed() / _moveMultiplier);
		_walkSpd = (int) Math.round(creature.getWalkSpeed() / _moveMultiplier);
		_swimRunSpd = (int) Math.round(creature.getSwimRunSpeed() / _moveMultiplier);
		_swimWalkSpd = (int) Math.round(creature.getSwimWalkSpeed() / _moveMultiplier);
		_flyRunSpd = creature.isFlying() ? _runSpd : 0;
		_flyWalkSpd = creature.isFlying() ? _walkSpd : 0;
		_isSummoned = creature.isShowSummonAnimation();
		_abnormalVisualEffects = creature.getEffectList().getCurrentAbnormalVisualEffects();
	}
	
	/**
	 * Builds an {@code NPC_INFO} packet describing {@code npc}.
	 */
	public static class NpcInfo extends AbstractNpcInfo
	{
		private final Npc _npc;
		private int _clanCrest;
		private int _allyCrest;
		private int _allyId;
		private int _clanId;
		private final int _displayEffect;
		
		public NpcInfo(Npc npc)
		{
			super(npc);
			_npc = npc;
			_displayId = npc.getTemplate().getDisplayId();
			_rhand = npc.getRightHandItem();
			_chest = 0;
			_lhand = npc.getLeftHandItem();
			_enchantEffect = npc.getEnchantEffect();
			_collisionRadius = npc.getTemplate().getCollisionRadius();
			_collisionHeight = npc.getTemplate().getCollisionHeight();
			_isAttackable = npc.isAttackable() && !(npc instanceof Guard);
			
			// npc crest of owning clan/ally of castle
			if (npc.isNpc() && npc.isTargetable() && npc.isShowName() && ((npc instanceof Doppelganger) || (npc.isInsideZone(ZoneId.PEACE) && (NpcConfig.SHOW_CREST_WITHOUT_QUEST || npc.getCastle().getShowNpcCrest()) && (npc.getCastle().getOwnerId() != 0))))
			{
				final Clan clan = ClanTable.getInstance().getClan(npc.getCastle().getOwnerId());
				_clanCrest = clan.getCrestId();
				_clanId = clan.getId();
				_allyCrest = clan.getAllyCrestId();
				_allyId = clan.getAllyId();
			}
			
			_displayEffect = npc.getDisplayEffect();
		}
		
		@Override
		public void writeImpl(GameClient client, WriteBuffer buffer)
		{
			if (_npc.isDecayed())
			{
				return;
			}
			
			// Localisation related.
			String[] localisation = null;
			if (MultilingualSupportConfig.MULTILANG_ENABLE)
			{
				final Player player = client.getPlayer();
				if (player != null)
				{
					final String lang = player.getLang();
					if ((lang != null) && !lang.equals("en"))
					{
						localisation = NpcNameLocalisationData.getInstance().getLocalisation(lang, _npc.getId());
						if (localisation != null)
						{
							_name = localisation[0];
							_title = localisation[1];
						}
					}
				}
			}
			
			ServerPackets.NPC_INFO.writeId(this, buffer);
			buffer.writeInt(_npc.getObjectId());
			buffer.writeInt(_displayId + 1000000);
			buffer.writeInt(_isAttackable);
			buffer.writeInt(_x);
			buffer.writeInt(_y);
			buffer.writeInt(_z);
			buffer.writeInt(_heading);
			buffer.writeInt(0);
			buffer.writeInt(_mAtkSpd);
			buffer.writeInt(_pAtkSpd);
			buffer.writeInt(_runSpd);
			buffer.writeInt(_walkSpd);
			buffer.writeInt(_swimRunSpd);
			buffer.writeInt(_swimWalkSpd);
			buffer.writeInt(_flyRunSpd);
			buffer.writeInt(_flyWalkSpd);
			buffer.writeInt(_flyRunSpd);
			buffer.writeInt(_flyWalkSpd);
			buffer.writeDouble((float) _moveMultiplier);
			buffer.writeDouble((float) _attackMultiplier);
			buffer.writeDouble(_collisionRadius);
			buffer.writeDouble(_collisionHeight);
			buffer.writeInt(_rhand);
			buffer.writeInt(_chest);
			buffer.writeInt(_lhand);
			buffer.writeByte(1); // name above char 1=true ... ??
			buffer.writeByte(_npc.isRunning());
			buffer.writeByte(_npc.isInCombat());
			buffer.writeByte(_npc.isDead());
			buffer.writeByte(_isSummoned ? 2 : 0); // invisible ?? 0=false 1=true 2=summoned (only works if model has a summon animation)
			final NpcStringId nameString = _npc.getNameString();
			buffer.writeInt(nameString != null ? nameString.getId() : -1); // NPCStringId for name
			
			if ((localisation == null) && _npc.getTemplate().isUsingServerSideName())
			{
				_name = _npc.getName(); // On every subclass
			}
			
			buffer.writeString(_name);
			
			final NpcStringId titleString = _npc.getTitleString();
			buffer.writeInt(titleString != null ? titleString.getId() : -1); // NPCStringId for title
			
			if (_npc.isInvisible())
			{
				_title = "Invisible";
			}
			else if (localisation == null)
			{
				if (_npc.getTemplate().isUsingServerSideTitle())
				{
					_title = _npc.getTemplate().getTitle(); // On every subclass
				}
				else
				{
					_title = _npc.getTitle(); // On every subclass
				}
			}
			
			// Custom level titles
			if (_npc.isMonster() && (NpcConfig.SHOW_NPC_LEVEL || NpcConfig.SHOW_NPC_AGGRESSION))
			{
				String t1 = "";
				if (NpcConfig.SHOW_NPC_LEVEL)
				{
					t1 += "Lv " + _npc.getLevel();
				}
				
				String t2 = "";
				if (NpcConfig.SHOW_NPC_AGGRESSION)
				{
					if (!t1.isEmpty())
					{
						t2 += " ";
					}
					
					final Monster monster = _npc.asMonster();
					if (monster.isAggressive())
					{
						t2 += "[A]"; // Aggressive.
					}
					
					if ((monster.getTemplate().getClans() != null) && (monster.getTemplate().getClanHelpRange() > 0))
					{
						t2 += "[G]"; // Group.
					}
				}
				
				t1 += t2;
				_title = _npc.isChampion() ? ChampionMonstersConfig.CHAMP_TITLE + " " + t1 : t1;
			}
			else if (ChampionMonstersConfig.CHAMPION_ENABLE && _npc.isChampion())
			{
				_title = (ChampionMonstersConfig.CHAMP_TITLE); // On every subclass
			}
			
			buffer.writeString(_title);
			buffer.writeInt(0); // Title color 0=client default
			buffer.writeInt(_npc.getPvpFlag());
			buffer.writeInt(_npc.getReputation());
			buffer.writeInt(_clanId);
			buffer.writeInt(_clanCrest);
			buffer.writeInt(_allyId);
			buffer.writeInt(_allyCrest);
			buffer.writeInt(0);
			buffer.writeByte(_npc.isInsideZone(ZoneId.WATER) ? 1 : _npc.isFlying() ? 2 : 0); // C2
			buffer.writeByte(_npc.getTeam().getId());
			buffer.writeDouble(_collisionRadius);
			buffer.writeDouble(_collisionHeight);
			buffer.writeInt(_enchantEffect); // C4
			buffer.writeInt(_npc.isFlying() ? 1 : 0); // C6
			buffer.writeInt(0);
			buffer.writeInt(_npc.getColorEffect()); // CT1.5 Pet form and skills, Color effect
			buffer.writeByte(_npc.isTargetable());
			buffer.writeByte(_npc.isShowName());
			buffer.writeInt(_displayEffect);
			buffer.writeInt(_npc.getTransformationId());
			buffer.writeInt((int) _npc.getCurrentHp());
			buffer.writeInt(_npc.getMaxHp());
			buffer.writeInt((int) _npc.getCurrentMp());
			buffer.writeInt(_npc.getMaxMp());
			buffer.writeInt((int) _npc.getCurrentCp());
			buffer.writeInt(_npc.getMaxCp());
			buffer.writeInt(0);
			buffer.writeByte(0);
			buffer.writeDouble(0);
			
			buffer.writeInt(_abnormalVisualEffects.size() + (_npc.isInvisible() ? 1 : 0));
			for (AbnormalVisualEffect abnormalVisualEffect : _abnormalVisualEffects)
			{
				buffer.writeInt(abnormalVisualEffect.getClientId());
			}
			
			if (_npc.isInvisible())
			{
				buffer.writeInt(AbnormalVisualEffect.STEALTH.getClientId());
			}
		}
	}
	
	/**
	 * Builds an {@code NPC_INFO} packet describing {@code summon}.
	 */
	public static class SummonInfo extends AbstractNpcInfo
	{
		private final Summon _summon;
		private final Player _player;
		private final int _value;
		private int _clanCrest;
		private int _allyCrest;
		private int _allyId;
		private int _clanId;
		private final int _displayEffect;
		
		public SummonInfo(Summon summon, Player player, int value)
		{
			super(summon);
			_summon = summon;
			_player = player.isGM() ? player : null;
			_value = value;
			_displayId = summon.getTemplate().getDisplayId();
			_rhand = summon.getWeapon();
			_chest = summon.getArmor();
			_lhand = 0;
			_name = summon.getName();
			_title = (summon.getOwner() != null) && summon.getOwner().isOnline() ? summon.getOwner().getName() : "";
			_enchantEffect = summon.getTemplate().getWeaponEnchant();
			_collisionRadius = summon.getTemplate().getCollisionRadius();
			_collisionHeight = summon.getTemplate().getCollisionHeight();
			_isAttackable = summon.isAutoAttackable(_player);
			
			// summon crest
			if (_summon.isInsideZone(ZoneId.PEACE))
			{
				final Clan clan = ClanTable.getInstance().getClan(_summon.getOwner().getClanId());
				_clanCrest = clan != null ? clan.getCrestId() : 0;
				_clanId = clan != null ? clan.getId() : 0;
				_allyCrest = clan != null ? clan.getAllyCrestId() : 0;
				_allyId = clan != null ? clan.getAllyId() : 0;
			}
			
			_displayEffect = 0;
		}
		
		@Override
		public void writeImpl(GameClient client, WriteBuffer buffer)
		{
			if (_summon.isDead())
			{
				return;
			}
			
			// Localisation related.
			String[] localisation = null;
			if (MultilingualSupportConfig.MULTILANG_ENABLE)
			{
				final Player player = client.getPlayer();
				if (player != null)
				{
					final String lang = player.getLang();
					if ((lang != null) && !lang.equals("en"))
					{
						localisation = NpcNameLocalisationData.getInstance().getLocalisation(lang, _summon.getId());
						if (localisation != null)
						{
							_name = localisation[0];
							_title = localisation[1];
						}
					}
				}
			}
			
			ServerPackets.NPC_INFO.writeId(this, buffer);
			buffer.writeInt(_summon.getObjectId());
			buffer.writeInt(_displayId + 1000000);
			buffer.writeInt(_isAttackable);
			buffer.writeInt(_x);
			buffer.writeInt(_y);
			buffer.writeInt(_z);
			buffer.writeInt(_heading);
			buffer.writeInt(0);
			buffer.writeInt(_mAtkSpd);
			buffer.writeInt(_pAtkSpd);
			buffer.writeInt(_runSpd);
			buffer.writeInt(_walkSpd);
			buffer.writeInt(_swimRunSpd);
			buffer.writeInt(_swimWalkSpd);
			buffer.writeInt(_flyRunSpd);
			buffer.writeInt(_flyWalkSpd);
			buffer.writeInt(_flyRunSpd);
			buffer.writeInt(_flyWalkSpd);
			buffer.writeDouble((float) _moveMultiplier);
			buffer.writeDouble((float) _attackMultiplier);
			buffer.writeDouble(_collisionRadius);
			buffer.writeDouble(_collisionHeight);
			buffer.writeInt(_rhand);
			buffer.writeInt(_chest);
			buffer.writeInt(_lhand);
			buffer.writeByte(1); // name above char 1=true ... ??
			buffer.writeByte(_summon.isRunning());
			buffer.writeByte(_summon.isInCombat());
			buffer.writeByte(_summon.isDead());
			buffer.writeByte(_isSummoned ? 2 : _value); // invisible ?? 0=false 1=true 2=summoned (only works if model has a summon animation)
			buffer.writeInt(-1); // NPCStringId for name
			
			if ((localisation == null) && _summon.getTemplate().isUsingServerSideName())
			{
				_name = _summon.getName();
			}
			
			buffer.writeString(_name);
			
			buffer.writeInt(-1); // NPCStringId for title
			
			if (_summon.isInvisible())
			{
				_title = "Invisible";
			}
			
			buffer.writeString(_title);
			buffer.writeInt(0); // Title color 0=client default
			buffer.writeInt(_summon.getPvpFlag());
			buffer.writeInt(_summon.getReputation());
			buffer.writeInt(_clanId);
			buffer.writeInt(_clanCrest);
			buffer.writeInt(_allyId);
			buffer.writeInt(_allyCrest);
			buffer.writeInt(0);
			buffer.writeByte(_summon.isInsideZone(ZoneId.WATER) ? 1 : _summon.isFlying() ? 2 : 0); // C2
			buffer.writeByte(_summon.getTeam().getId());
			buffer.writeDouble(_collisionRadius);
			buffer.writeDouble(_collisionHeight);
			buffer.writeInt(_enchantEffect); // C4
			buffer.writeInt(_summon.isFlying() ? 1 : 0); // C6
			buffer.writeInt(0);
			buffer.writeInt(_summon.getFormId());
			buffer.writeByte(_summon.isTargetable() ? 1 : 0);
			buffer.writeByte(_summon.getTemplate().isShowName() ? 1 : 0);
			buffer.writeInt(_displayEffect);
			buffer.writeInt(_summon.getTransformationId());
			buffer.writeInt((int) _summon.getCurrentHp());
			buffer.writeInt(_summon.getMaxHp());
			buffer.writeInt((int) _summon.getCurrentMp());
			buffer.writeInt(_summon.getMaxMp());
			buffer.writeInt((int) _summon.getCurrentCp());
			buffer.writeInt(_summon.getMaxCp());
			buffer.writeInt(0);
			buffer.writeByte(0);
			buffer.writeDouble(0);
			
			buffer.writeInt(_abnormalVisualEffects.size() + (_summon.isInvisible() ? 1 : 0));
			for (AbnormalVisualEffect abnormalVisualEffect : _abnormalVisualEffects)
			{
				buffer.writeInt(abnormalVisualEffect.getClientId());
			}
			
			if (_summon.isInvisible())
			{
				buffer.writeInt(AbnormalVisualEffect.STEALTH.getClientId());
			}
		}
	}
}
