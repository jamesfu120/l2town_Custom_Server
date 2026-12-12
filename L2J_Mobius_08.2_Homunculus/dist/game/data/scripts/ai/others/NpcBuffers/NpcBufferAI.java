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
package ai.others.NpcBuffers;

import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * This class handles the artificial intelligence for NPCs that provide buffs to other entities.<br>
 * It manages the logic for casting {@code Skill} effects and maintaining active {@code BuffInfo} states.
 * @author UnAfraid, Mobius
 */
class NpcBufferAI implements Runnable
{
	private static final Logger LOGGER = Logger.getLogger(NpcBufferAI.class.getName());
	private final Npc _npc;
	private static final int SPECIAL_CHRISTMAS_TREE = 13007;
	
	private final NpcBufferSkillData _skillData;
	
	/**
	 * Initializes a new instance of the {@code NpcBufferAI} class.<br>
	 * This constructor sets up the required NPC and skill data for the AI task.
	 * @param npc The {@code Npc} entity that will perform the buffering action.
	 * @param skill The {@code NpcBufferSkillData} containing the specific skill details.
	 */
	protected NpcBufferAI(Npc npc, NpcBufferSkillData skill)
	{
		_npc = npc;
		_skillData = skill;
	}
	
	/**
	 * Retrieves the appropriate {@code Skill} for a specific {@code Player}.<br>
	 * It checks if the player already has a buff and adjusts the skill level accordingly.<br>
	 * If no buff is found or scaling is not required, it returns the default skill.
	 * @param player The {@code Player} to check for existing buffs.
	 * @return The calculated {@code Skill} object.
	 */
	private Skill getSkill(Player player)
	{
		final int scaleToLevel = _skillData.getScaleToLevel();
		if (scaleToLevel < 1)
		{
			return _skillData.getSkill();
		}
		
		final BuffInfo currentBuff = player.getEffectList().getBuffInfoBySkillId(_skillData.getSkill().getId());
		if (currentBuff != null)
		{
			int level = currentBuff.getSkill().getLevel();
			if (scaleToLevel > level)
			{
				level++;
			}
			
			final Skill skill = SkillData.getInstance().getSkill(_skillData.getSkill().getId(), level);
			if (skill == null)
			{
				LOGGER.warning("Requested non existing skill level: " + level + " for id: " + _skillData.getSkill().getId());
			}
			
			return skill;
		}
		
		return _skillData.getSkill();
	}
	
	@Override
	public void run()
	{
		if ((_npc == null) || !_npc.isSpawned() || _npc.isDecayed() || _npc.isDead() || (_skillData == null) || (_skillData.getSkill() == null))
		{
			return;
		}
		
		if ((_npc.getSummoner() == null) || !_npc.getSummoner().isPlayer())
		{
			return;
		}
		
		// The Special Christmas Tree has no effect in peace zones.
		if ((_npc.getId() == SPECIAL_CHRISTMAS_TREE) && _npc.isInsideZone(ZoneId.PEACE))
		{
			ThreadPool.schedule(this, _skillData.getSkill().getReuseDelay());
			return;
		}
		
		final Player player = _npc.getSummoner().asPlayer();
		final Skill skill = getSkill(player);
		if (skill == null)
		{
			return;
		}
		
		_npc.doCast(skill);
		
		ThreadPool.schedule(this, skill.getReuseDelay());
	}
}
