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
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This class handles the {@code MagicSkillUse} server packet.<br>
 * It processes requests from clients to execute magic skills in the game world.
 * @author Mobius
 */
public class MagicSkillUse extends ServerPacket
{
	private final int _skillId;
	private final int _skillLevel;
	private final int _hitTime;
	private final int _reuseDelay;
	private final Creature _creature;
	private final Creature _target;
	private final boolean _critical;
	
	/**
	 * Creates a new {@code MagicSkillUse} packet.<br>
	 * This constructor initializes all necessary data for a magic skill execution.
	 * @param creature The {@code Creature} who is casting the skill.
	 * @param target The {@code Creature} who is being targeted by the skill.
	 * @param skillId The unique identifier of the skill.
	 * @param skillLevel The level of the skill being used.
	 * @param hitTime The time in milliseconds before the skill hits.
	 * @param reuseDelay The cooldown period for the skill.
	 * @param critical Whether the skill hit is a critical strike.
	 */
	public MagicSkillUse(Creature creature, Creature target, int skillId, int skillLevel, int hitTime, int reuseDelay, boolean critical)
	{
		_creature = creature;
		_target = target;
		_skillId = skillId;
		_skillLevel = skillLevel;
		_hitTime = hitTime;
		_reuseDelay = reuseDelay;
		_critical = critical;
	}
	
	/**
	 * Creates a new {@code MagicSkillUse} packet for a non-critical skill.<br>
	 * This constructor sets the critical flag to {@code false}.
	 * @param creature The {@code Creature} who is using the skill.
	 * @param target The {@code Creature} who is being targeted by the skill.
	 * @param skillId The unique identifier for the skill.
	 * @param skillLevel The level of the skill being used.
	 * @param hitTime The time it takes for the skill to hit the target.
	 * @param reuseDelay The cooldown period before the skill can be used again.
	 */
	public MagicSkillUse(Creature creature, Creature target, int skillId, int skillLevel, int hitTime, int reuseDelay)
	{
		this(creature, target, skillId, skillLevel, hitTime, reuseDelay, false);
	}
	
	/**
	 * Creates a {@code MagicSkillUse} packet for a creature using a specific skill.<br>
	 * This constructor sets the target to the same as the {@code creature}.<br>
	 * It uses default values for action ID and casting type.
	 * @param creature The {@code Creature} performing the skill.
	 * @param skillId The unique identifier for the skill.
	 * @param skillLevel The level of the skill being used.
	 * @param hitTime The time in milliseconds until the skill hits.
	 * @param reuseDelay The cooldown delay for the skill.
	 */
	public MagicSkillUse(Creature creature, int skillId, int skillLevel, int hitTime, int reuseDelay)
	{
		this(creature, creature, skillId, skillLevel, hitTime, reuseDelay, false);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.MAGIC_SKILL_USE.writeId(this, buffer);
		buffer.writeInt(_creature.getObjectId());
		buffer.writeInt(_target.getObjectId());
		buffer.writeInt(_skillId);
		buffer.writeInt(_skillLevel);
		buffer.writeInt(_hitTime);
		buffer.writeInt(_reuseDelay);
		buffer.writeInt(_creature.getX());
		buffer.writeInt(_creature.getY());
		buffer.writeInt(_creature.getZ());
		if (_critical)
		{
			buffer.writeInt(1);
			buffer.writeShort(0);
		}
		else
		{
			buffer.writeInt(0);
		}
		
		buffer.writeInt(_target.getX());
		buffer.writeInt(_target.getY());
		buffer.writeInt(_target.getZ());
	}
}
