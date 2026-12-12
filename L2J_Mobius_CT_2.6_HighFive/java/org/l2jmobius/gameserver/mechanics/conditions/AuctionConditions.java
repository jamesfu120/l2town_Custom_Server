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
package org.l2jmobius.gameserver.mechanics.conditions;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.ArmorType;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.entity.itemcontainer.AuctionHouse;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

public class AuctionConditions
{
	public static abstract class AuctionCondition
	{
		public abstract boolean checkCondition(Item item, AuctionHouse entrance);
	}
	
	public static class AuctionConditionEtcType extends AuctionCondition
	{
		private final List<EtcItemType> _types = new ArrayList<>();
		
		public AuctionConditionEtcType(EtcItemType... types)
		{
			for (EtcItemType type : types)
			{
				_types.add(type);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			if (!(item.isEtcItem()))
			{
				return false;
			}
			
			return _types.contains(item.getTemplate().getItemType());
		}
	}
	
	public static class AuctionConditionWeaponType extends AuctionCondition
	{
		private final boolean _isMagicWeapon;
		private final List<WeaponType> _types = new ArrayList<>();
		
		public AuctionConditionWeaponType(boolean isMagicWeapon, WeaponType... types)
		{
			_isMagicWeapon = isMagicWeapon;
			for (WeaponType type : types)
			{
				_types.add(type);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			if (!item.isWeapon())
			{
				return false;
			}
			
			if (_isMagicWeapon != item.getTemplate().isMagicWeapon())
			{
				return false;
			}
			
			return _types.contains(item.getTemplate().getItemType());
		}
	}
	
	public static class AuctionConditionArmorType extends AuctionCondition
	{
		private final List<ArmorType> _types = new ArrayList<>();
		
		public AuctionConditionArmorType(ArmorType... types)
		{
			for (ArmorType type : types)
			{
				_types.add(type);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			if (!item.isArmor())
			{
				return false;
			}
			
			return _types.contains(item.getTemplate().getItemType());
		}
	}
	
	public static class AuctionConditionSkill extends AuctionCondition
	{
		private final List<Integer> _skills = new ArrayList<>();
		
		public AuctionConditionSkill(int... skills)
		{
			for (int skill : skills)
			{
				_skills.add(skill);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			if (!item.getTemplate().hasSkills())
			{
				return false;
			}
			
			for (SkillHolder skill : item.getTemplate().getSkills())
			{
				if (_skills.contains(skill.getSkillId()))
				{
					return true;
				}
			}
			
			return false;
		}
	}
	
	public static class AuctionConditionSlot extends AuctionCondition
	{
		private final List<Integer> _slots = new ArrayList<>();
		
		public AuctionConditionSlot(int... slots)
		{
			for (int slot : slots)
			{
				_slots.add(slot);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			return _slots.contains(item.getTemplate().getBodyPart().getMask());
		}
	}
	
	public static class AuctionConditionIcon extends AuctionCondition
	{
		private final List<String> _icons = new ArrayList<>();
		
		public AuctionConditionIcon(String... icons)
		{
			for (String icon : icons)
			{
				_icons.add(icon);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			if (!item.getTemplate().hasSkills())
			{
				return false;
			}
			
			for (String icon : _icons)
			{
				if (item.getTemplate().getIcon().startsWith(icon))
				{
					return true;
				}
			}
			
			return false;
		}
	}
	
	public static class AuctionConditionName extends AuctionCondition
	{
		private final List<String> _names = new ArrayList<>();
		
		public AuctionConditionName(String... names)
		{
			for (String name : names)
			{
				_names.add(name);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			for (String name : _names)
			{
				if (item.getTemplate().getName().startsWith(name))
				{
					return true;
				}
			}
			
			return false;
		}
	}
	
	public static class AuctionConditionHandler extends AuctionCondition
	{
		private final List<String> _handlers = new ArrayList<>();
		
		public AuctionConditionHandler(String... handlers)
		{
			for (String handler : handlers)
			{
				_handlers.add(handler);
			}
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			if (!(item.isEtcItem()))
			{
				return false;
			}
			
			if (item.getEtcItem().getHandlerName() == null)
			{
				return false;
			}
			
			for (String handler : _handlers)
			{
				if (item.getEtcItem().getHandlerName().equalsIgnoreCase(handler))
				{
					return true;
				}
			}
			
			return false;
		}
	}
	
	public static class AuctionConditionForPet extends AuctionCondition
	{
		private final boolean _isForPet;
		
		public AuctionConditionForPet(boolean isForPet)
		{
			_isForPet = isForPet;
		}
		
		@Override
		public boolean checkCondition(Item item, AuctionHouse entrance)
		{
			return _isForPet == item.getTemplate().isPetItem();
		}
	}
}