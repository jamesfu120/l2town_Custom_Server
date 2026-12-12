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
package ai.others.EquipmentSetPack;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureSkillFinishCast;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * Handles the Equipment Set Pack tickets.<br>
 * Using a ticket casts skill 2914, which hands over the pack of the caster's class directly (no checker npc in this chronicle).
 * @author Mobius
 */
public class EquipmentSetPack extends Script
{
	// Skill
	private static final int EQUIPMENT_SET_PACK = 2914;
	
	// Packs, in the order of CLASS_CATEGORIES, with the fallback pack last.
	private static final int[] PACKS_10_DAY =
	{
		15194,
		15195,
		15196,
		15197,
		15198,
		15199,
		15200,
		15210
	};
	
	private static final int[] PACKS_30_DAY =
	{
		15201,
		15202,
		15203,
		15204,
		15205,
		15206,
		15207,
		15211
	};
	
	private static final int[] PACKS_90_DAY =
	{
		16968,
		16969,
		16970,
		16971,
		16972,
		16973,
		16974,
		16853
	};
	
	private static final CategoryType[] CLASS_CATEGORIES =
	{
		CategoryType.RECOM_KNIGHT_GROUP,
		CategoryType.RECOM_MAGIC_GROUP,
		CategoryType.RECOM_WARRIOR_GROUP,
		CategoryType.RECOM_ROGUE_GROUP,
		CategoryType.RECOM_KAMAEL_GROUP,
		CategoryType.RECOM_ORCF_GROUP,
		CategoryType.RECOM_ORCM_GROUP
	};
	
	private EquipmentSetPack()
	{
	}
	
	/**
	 * Hands the pack of the caster's class over when a ticket skill finishes.
	 * @param event The finished cast.
	 */
	@RegisterEvent(EventType.ON_CREATURE_SKILL_FINISH_CAST)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onCreatureSkillFinishCast(OnCreatureSkillFinishCast event)
	{
		final Skill skill = event.getSkill();
		if (skill.getId() != EQUIPMENT_SET_PACK)
		{
			return;
		}
		
		final Creature caster = event.getCaster();
		if (!caster.isPlayer())
		{
			return;
		}
		
		final Player player = caster.asPlayer();
		final int[] packs = getPacks(skill.getLevel());
		int packIndex = CLASS_CATEGORIES.length; // The fallback pack.
		for (int i = 0; i < CLASS_CATEGORIES.length; i++)
		{
			if (player.isInCategory(CLASS_CATEGORIES[i]))
			{
				packIndex = i;
				break;
			}
		}
		
		giveItems(player, packs[packIndex], 1);
	}
	
	/**
	 * Returns the pack table of a ticket skill level.
	 * @param skillLevel The level of skill 2914 (1: 10-day, 2: 30-day, 3: 90-day ticket).
	 * @return The pack ids of that ticket.
	 */
	private static int[] getPacks(int skillLevel)
	{
		if (skillLevel == 2)
		{
			return PACKS_30_DAY;
		}
		
		if (skillLevel == 3)
		{
			return PACKS_90_DAY;
		}
		
		return PACKS_10_DAY;
	}
	
	public static void main(String[] args)
	{
		new EquipmentSetPack();
	}
}
