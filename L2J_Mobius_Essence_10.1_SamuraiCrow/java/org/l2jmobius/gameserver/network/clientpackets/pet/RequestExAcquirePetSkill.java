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
package org.l2jmobius.gameserver.network.clientpackets.pet;

import java.util.List;

import org.l2jmobius.gameserver.data.xml.PetAcquireList;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Pet;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.holders.PetSkillAcquireHolder;
import org.l2jmobius.gameserver.network.serverpackets.pet.ExAcquirePetSkillResult;
import org.l2jmobius.gameserver.network.serverpackets.pet.ExPetSkillList;

/**
 * This packet is sent by the client to request the acquisition of a specific pet skill.<br>
 * It allows a {@code Player} to learn new abilities for their {@code Pet}.
 * @author Berezkin Nikolay, Liamxroy
 */
public class RequestExAcquirePetSkill extends ClientPacket
{
	private int skillId;
	private int skillLevel;
	
	@Override
	protected void readImpl()
	{
		skillId = readInt();
		skillLevel = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Pet pet = player.getPet();
		if (pet == null)
		{
			return;
		}
		
		final Skill skill = SkillData.getInstance().getSkill(skillId, skillLevel);
		if (skill == null)
		{
			return;
		}
		
		// Pet level, evolution and the previous skill level were checked by the client only.
		final Skill knownSkill = pet.getKnownSkill(skillId);
		final int knownLevel = knownSkill == null ? 0 : knownSkill.getLevel();
		PetSkillAcquireHolder reqSkill = null;
		boolean skipsLevel = false;
		for (PetSkillAcquireHolder holder : PetAcquireList.getInstance().getSkills(pet.getPetData().getType()))
		{
			if (holder.getSkillId() != skillId)
			{
				continue;
			}
			
			// A level that is not in the list is no requirement: some skills start there from level 2, and nothing gives level 1.
			final int listedLevel = holder.getSkillLevel();
			if (listedLevel == skillLevel)
			{
				reqSkill = holder;
			}
			else if ((listedLevel > knownLevel) && (listedLevel < skillLevel))
			{
				skipsLevel = true;
			}
		}
		
		if ((reqSkill == null) || skipsLevel || (knownLevel >= skillLevel) || (pet.getLevel() < reqSkill.getReqLvl()) || (pet.getEvolveLevel() < reqSkill.getEvolve()))
		{
			player.sendPacket(new ExAcquirePetSkillResult(skillId, skillLevel, false));
			return;
		}
		
		// Two items are the sealed and the normal version of one item: the client adds their counts and shows the amount of the last.
		final List<ItemHolder> requiredItems = reqSkill.getItems();
		long remaining = requiredItems.isEmpty() ? 0 : requiredItems.getLast().getCount();
		long available = 0;
		for (ItemHolder item : requiredItems)
		{
			available += player.getInventory().getInventoryItemCount(item.getId(), -1);
		}
		
		if (available < remaining)
		{
			player.sendPacket(SystemMessageId.NOT_ENOUGH_ITEMS_TO_LEARN_THE_SKILL);
			player.sendPacket(new ExAcquirePetSkillResult(skillId, skillLevel, false));
			return;
		}
		
		for (ItemHolder item : requiredItems)
		{
			final long count = Math.min(remaining, player.getInventory().getInventoryItemCount(item.getId(), -1));
			if (count <= 0)
			{
				continue;
			}
			
			if (!player.destroyItemByItemId(ItemProcessType.FEE, item.getId(), count, null, true))
			{
				player.sendPacket(new ExAcquirePetSkillResult(skillId, skillLevel, false));
				return;
			}
			
			remaining -= count;
		}
		
		pet.addSkill(skill);
		pet.storePetSkills(skillId, skillLevel);
		player.sendPacket(new ExPetSkillList(false, pet));
		player.sendPacket(new ExAcquirePetSkillResult(skillId, skillLevel, true));
	}
}
