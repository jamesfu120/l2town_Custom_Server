/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package handlers.skill.effects;

import java.util.List;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.EffectScope;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ChangeWaitType;
import org.l2jmobius.gameserver.network.serverpackets.Revive;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the {@code FakeDeath} effect.<br>
 * It simulates a death state for an entity without actually killing it.
 * @author mkizub
 */
public class FakeDeath extends AbstractEffect
{
	private final double _power;
	
	/**
	 * Creates a new {@code FakeDeath} effect.<br>
	 * This constructor initializes the effect with specific conditions and statistics.<br>
	 * It also extracts the power value from the provided parameters.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public FakeDeath(StatSet params)
	{
		_power = params.getDouble("power", 0);
		setTicks(params.getInt("ticks", 0));
	}
	
	/**
	 * Retrieves the type of effect associated with this instance.<br>
	 * This method returns a constant value from {@code EffectType}.
	 * @return The {@code EffectType} for this effect.
	 */
	@Override
	public EffectType getEffectType()
	{
		return EffectType.FAKE_DEATH;
	}
	
	/**
	 * This method handles the periodic logic for the effect.<br>
	 * It reduces the {@code effected} creature's mana based on the effect power.<br>
	 * It checks if the target is alive and has enough mana to maintain a toggle skill.
	 * @param effector The creature who cast the skill.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill that triggered this effect.
	 * @param item The {@code Item} used in the action, if any.
	 * @return {@code true} if the skill is a toggle and continues, {@code false} otherwise.
	 */
	@Override
	public boolean onActionTime(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected.isDead())
		{
			return false;
		}
		
		final double manaDam = _power * getTicksMultiplier();
		if ((manaDam > effected.getCurrentMp()) && skill.isToggle())
		{
			effected.sendPacket(SystemMessageId.SKILL_WAS_REMOVED_DUE_TO_LACK_OF_MP);
			return false;
		}
		
		effected.reduceCurrentMp(manaDam);
		
		return skill.isToggle();
	}
	
	/**
	 * This method is called when the effect ends.<br>
	 * It handles the logic for reviving a player from a fake death state.<br>
	 * It updates the player status and sends necessary network packets.
	 * @param effector The {@code Creature} that cast the skill.
	 * @param effected The {@code Creature} who received the effect.
	 * @param skill The {@code Skill} used to trigger this effect.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		if (effected.isPlayer())
		{
			final Player player = effected.asPlayer();
			player.setFakeDeath(false);
			player.setRecentFakeDeath(true);
		}
		
		effected.broadcastPacket(new ChangeWaitType(effected, ChangeWaitType.WT_STOP_FAKEDEATH));
		effected.broadcastPacket(new Revive(effected));
	}
	
	/**
	 * This method is called when the effect begins.<br>
	 * It triggers the fake death state on the target creature.
	 * @param effector The {@code Creature} that cast the skill.
	 * @param effected The {@code Creature} receiving the effect.
	 * @param skill The {@code Skill} used to trigger this effect.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		effected.startFakeDeath();
		
		// Retail p_avoid_agro (the SilentMove chance of the skill): each monster hating the player is shaken off with it, the others see through it.
		if (effected.isPlayer())
		{
			final Player player = effected.asPlayer();
			player.getFakeDeathWatchers().clear();
			int avoidAggro = 100;
			final List<AbstractEffect> effects = skill.getEffects(EffectScope.GENERAL);
			if (effects != null)
			{
				for (AbstractEffect effect : effects)
				{
					if (effect instanceof SilentMove)
					{
						avoidAggro = ((SilentMove) effect).getChance();
					}
				}
			}
			
			if (avoidAggro < 100)
			{
				final int chance = avoidAggro;
				World.forEachVisibleObject(player, Attackable.class, npc ->
				{
					if (npc.getAggroList().containsKey(player) && (Rnd.get(100) >= chance))
					{
						player.getFakeDeathWatchers().add(npc.getObjectId());
					}
				});
			}
		}
	}
}
