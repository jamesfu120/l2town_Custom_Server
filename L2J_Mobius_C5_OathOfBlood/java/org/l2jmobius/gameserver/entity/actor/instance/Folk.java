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

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.data.xml.EnchantSkillTreeData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.status.FolkStatus;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.AcquireSkillType;
import org.l2jmobius.gameserver.mechanics.skill.holders.EnchantSkillLearn;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.AcquireSkillDone;
import org.l2jmobius.gameserver.network.serverpackets.AcquireSkillList;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillList;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a special NPC used for the skill tree system.<br>
 * It allows players to interact with and acquire new skills based on their character's class.<br>
 * This entity handles the logic for displaying and learning skills from {@code SkillTreeData}.
 */
public class Folk extends Npc
{
	/**
	 * Creates a new {@code Folk} instance based on the provided template.<br>
	 * This constructor initializes the entity with specific folk properties.
	 * @param template The {@code NpcTemplate} used to define the initial stats and data.
	 */
	public Folk(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.Folk);
		setInvul(false);
	}
	
	/**
	 * Retrieves the current status of the {@code Folk}.<br>
	 * This method returns the status as a {@code FolkStatus} type.
	 * @return the current {@code FolkStatus} of this entity.
	 */
	@Override
	public FolkStatus getStatus()
	{
		return (FolkStatus) super.getStatus();
	}
	
	/**
	 * Initializes the status of the {@code Folk} instance.<br>
	 * This method creates and sets a new {@code FolkStatus} object for this entity.
	 */
	@Override
	public void initCharStatus()
	{
		setStatus(new FolkStatus(this));
	}
	
	/**
	 * Retrieves the list of classes that this NPC can teach.<br>
	 * This method fetches data from the {@code NpcTemplate}.
	 * @return a {@code List} of {@code PlayerClass} objects.
	 */
	public List<PlayerClass> getClassesToTeach()
	{
		return getTemplate().getTeachInfo();
	}
	
	/**
	 * Displays the list of available skills to a player.<br>
	 * This method checks if the player can learn new skills based on their class and level.<br>
	 * It sends a packet with the skill list or a system message if no skills are available.
	 * @param player The {@code Player} who will receive the skill information.
	 * @param npc The {@code Npc} that triggers the skill display.
	 * @param playerClass The {@code PlayerClass} of the player to determine eligible skills.
	 */
	public static void showSkillList(Player player, Npc npc, PlayerClass playerClass)
	{
		if (!npc.getTemplate().canTeach(playerClass))
		{
			npc.showNoTeachHtml(player);
			return;
		}
		
		if (((Folk) npc).getClassesToTeach().isEmpty())
		{
			final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
			final String sb = "<html><body>I cannot teach you. My class list is empty.<br>Ask admin to fix it. Need add my npcid and classes to skill_learn.sql.<br>NpcId:" + npc.getTemplate().getId() + ", Your playerClass:" + player.getPlayerClass().getId() + "</body></html>";
			html.setHtml(sb);
			player.sendPacket(html);
			return;
		}
		
		// Normal skills, No LearnedByFS, no AutoGet skills.
		final Collection<SkillLearn> skills = SkillTreeData.getInstance().getAvailableSkills(player, playerClass, false, false);
		final AcquireSkillList asl = new AcquireSkillList(AcquireSkillType.CLASS);
		int count = 0;
		player.setLearningClass(playerClass);
		for (SkillLearn s : skills)
		{
			if (SkillData.getInstance().getSkill(s.getSkillId(), s.getSkillLevel()) != null)
			{
				asl.addSkill(s.getSkillId(), s.getSkillLevel(), s.getSkillLevel(), s.getCalculatedLevelUpSp(player.getPlayerClass(), playerClass), 0);
				count++;
			}
		}
		
		if (count == 0)
		{
			final Map<Integer, SkillLearn> skillTree = SkillTreeData.getInstance().getCompleteClassSkillTree(playerClass);
			final int minLevel = SkillTreeData.getInstance().getMinLevelForNewSkill(player, skillTree);
			if (minLevel > 0)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ANY_FURTHER_SKILLS_TO_LEARN_COME_BACK_WHEN_YOU_HAVE_REACHED_LEVEL_S1);
				sm.addInt(minLevel);
				player.sendPacket(sm);
			}
			else
			{
				if (player.getPlayerClass().level() == 1)
				{
					player.sendMessage("There are no other skills to learn. Please come back after 2nd class change.");
				}
				else
				{
					player.sendPacket(SystemMessageId.THERE_ARE_NO_OTHER_SKILLS_TO_LEARN);
					player.sendPacket(AcquireSkillDone.STATIC_PACKET);
				}
			}
		}
		else
		{
			player.sendPacket(asl);
		}
	}
	
	/**
	 * Displays the list of available enchant skills to a player.<br>
	 * It checks if the player meets the required class and level requirements first.<br>
	 * If no skills are available, it sends an appropriate system message.<br>
	 * Otherwise, it sends the {@code ExEnchantSkillList} packet to the player.
	 * @param player The {@code Player} who will view the skill list.
	 */
	public void showEnchantSkillList(Player player)
	{
		if (!getTemplate().canTeach(player.getPlayerClass()))
		{
			showNoTeachHtml(player);
			return;
		}
		
		if (player.getPlayerClass().level() < 3)
		{
			final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
			html.setHtml("<html><body>You must have 3rd class change quest completed.</body></html>");
			player.sendPacket(html);
			return;
		}
		
		final ExEnchantSkillList esl = new ExEnchantSkillList();
		int count = 0;
		for (EnchantSkillLearn s : EnchantSkillTreeData.getInstance().getAvailableEnchantSkills(player))
		{
			final Skill sk = s.getLevel() > 100 ? SkillData.getInstance().getSkill(s.getId(), SkillData.getInstance().getMaxLevel(s.getId()), s.getLevel()) : SkillData.getInstance().getSkill(s.getId(), s.getLevel());
			if (sk == null)
			{
				continue;
			}
			
			count++;
			esl.addSkill(s.getId(), s.getLevel(), s.getSpCost(), s.getExp());
		}
		
		if (count == 0)
		{
			player.sendPacket(SystemMessageId.THERE_IS_NO_SKILL_THAT_ENABLES_ENCHANT);
			final int level = player.getLevel();
			if (level < 74)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ANY_FURTHER_SKILLS_TO_LEARN_COME_BACK_WHEN_YOU_HAVE_REACHED_LEVEL_S1);
				sm.addInt(74);
				player.sendPacket(sm);
			}
			else
			{
				player.sendPacket(SystemMessageId.THERE_ARE_NO_OTHER_SKILLS_TO_LEARN);
			}
			
			player.sendPacket(AcquireSkillDone.STATIC_PACKET);
		}
		else
		{
			player.sendPacket(esl);
		}
		
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	/**
	 * Displays the list of available pledge skills to a clan leader.<br>
	 * It checks if the player is a clan leader before proceeding.<br>
	 * If no skills are available, it sends an appropriate message or HTML based on the clan level.<br>
	 * Otherwise, it sends the list of acquirable pledge skills to the player.
	 * @param player The {@code Player} who will view the skill list.
	 */
	public static void showPledgeSkillList(Player player)
	{
		if (!player.isClanLeader())
		{
			final NpcHtmlMessage html = new NpcHtmlMessage();
			html.setFile(player, "data/scripts/ai/others/VillageMaster/ClanMaster/NotClanLeader.htm");
			player.sendPacket(html);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		final Clan clan = player.getClan();
		final List<SkillLearn> skills = SkillTreeData.getInstance().getAvailablePledgeSkills(clan);
		final AcquireSkillList asl = new AcquireSkillList(AcquireSkillType.PLEDGE);
		int counts = 0;
		for (SkillLearn s : skills)
		{
			asl.addSkill(s.getSkillId(), s.getSkillLevel(), s.getSkillLevel(), s.getLevelUpSp(), s.getSocialClass().ordinal());
			counts++;
		}
		
		if (counts == 0)
		{
			final int clanLevel = clan.getLevel();
			if (clanLevel < 8)
			{
				final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ANY_FURTHER_SKILLS_TO_LEARN_COME_BACK_WHEN_YOU_HAVE_REACHED_LEVEL_S1);
				if (clanLevel < 5)
				{
					sm.addInt(5);
				}
				else
				{
					sm.addInt(clanLevel + 1);
				}
				
				player.sendPacket(sm);
			}
			else
			{
				final NpcHtmlMessage html = new NpcHtmlMessage();
				html.setFile(player, "data/scripts/ai/others/VillageMaster/ClanMaster/NoMoreSkills.htm");
				player.sendPacket(html);
			}
		}
		else
		{
			player.sendPacket(asl);
		}
		
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
}
