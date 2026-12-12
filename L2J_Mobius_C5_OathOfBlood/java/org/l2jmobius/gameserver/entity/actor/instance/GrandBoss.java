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

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.managers.RaidBossPointsManager;
import org.l2jmobius.gameserver.mechanics.olympiad.Hero;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * This class manages the behavior and logic for all Grand Bosses.<br>
 * It serves as a specialized entity type for high-level boss encounters.
 */
public class GrandBoss extends Monster
{
	private boolean _useRaidCurse = true;
	
	/**
	 * Creates a new {@code GrandBoss} instance.<br>
	 * This constructor initializes the boss with specific raid properties.<br>
	 * It sets the {@code InstanceType} to {@code GrandBoss}.<br>
	 * It marks the entity as a raid and makes it non-lethalable.
	 * @param template The {@code NpcTemplate} used to create this boss.
	 */
	public GrandBoss(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.GrandBoss);
		setIsRaid(true);
		setLethalable(false);
	}
	
	/**
	 * This method is called when the {@code GrandBoss} instance is first created.<br>
	 * It disables random walking for this entity.<br>
	 * It also calls the {@code onSpawn()} method of the parent class.
	 */
	@Override
	public void onSpawn()
	{
		setRandomWalking(false);
		super.onSpawn();
	}
	
	/**
	 * Handles the logic when this boss dies.<br>
	 * It rewards the {@code killer} if they are a playable character.<br>
	 * Rewards include raid points and party messages.
	 * @param killer The creature that killed the boss.
	 * @return {@code true} if the death was successful, otherwise {@code false}.
	 */
	@Override
	public boolean doDie(Creature killer)
	{
		if (!super.doDie(killer))
		{
			return false;
		}
		
		if ((killer != null) && killer.isPlayable())
		{
			final SystemMessage msg = new SystemMessage(SystemMessageId.CONGRATULATIONS_YOUR_RAID_WAS_SUCCESSFUL);
			final Player player = killer.asPlayer();
			final Party party = player.getParty();
			if (party != null)
			{
				party.broadcastPacket(msg);
				for (Player member : party.getMembers())
				{
					final int id = getId();
					RaidBossPointsManager.getInstance().addPoints(member, id, (getLevel() / 2) + Rnd.get(-5, 5));
					if (member.isNoble())
					{
						Hero.getInstance().setRBkilled(member.getObjectId(), id);
					}
				}
			}
			else
			{
				player.sendPacket(msg);
				final int id = getId();
				RaidBossPointsManager.getInstance().addPoints(player, id, (getLevel() / 2) + Rnd.get(-5, 5));
				if (player.isNoble())
				{
					Hero.getInstance().setRBkilled(player.getObjectId(), id);
				}
			}
		}
		
		return true;
	}
	
	/**
	 * Calculates the vitality points for a specific level and damage amount.<br>
	 * This method returns a modified value based on the {@code Monster} class logic.
	 * @param level The current level of the entity.
	 * @param damage The amount of damage received.
	 * @return The calculated vitality points as a {@code float}.
	 */
	@Override
	public float getVitalityPoints(int level, long damage)
	{
		return -super.getVitalityPoints(level, damage) / 100;
	}
	
	/**
	 * Checks if the vitality rate should be applied.<br>
	 * This method returns a {@code boolean} value.
	 * @return {@code true} if the vitality rate is active, otherwise {@code false}.
	 */
	@Override
	public boolean useVitalityRate()
	{
		return false;
	}
	
	/**
	 * Sets whether the boss applies a raid curse.<br>
	 * Use {@code true} to enable the curse effect.<br>
	 * Use {@code false} to disable the curse effect.
	 * @param value The boolean state to set for the raid curse.
	 */
	public void setUseRaidCurse(boolean value)
	{
		_useRaidCurse = value;
	}
	
	/**
	 * Checks if the raid curse is currently active.<br>
	 * This method returns the current state of the {@code _useRaidCurse} flag.
	 * @return {@code true} if the raid curse is enabled, {@code false} otherwise.
	 */
	@Override
	public boolean giveRaidCurse()
	{
		return _useRaidCurse;
	}
}
