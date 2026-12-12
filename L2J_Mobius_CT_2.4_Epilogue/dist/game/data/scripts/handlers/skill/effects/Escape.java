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
package handlers.skill.effects;

import org.l2jmobius.gameserver.data.xml.MapRegionData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.actor.instance.Guard;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.managers.games.AerialCleftManager;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.krateisCube.KrateiArena;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for the {@code Escape} skill effect.<br>
 * It defines how a creature reacts when triggered by this specific mechanic.
 * @author Adry_85, Altur
 */
public class Escape extends AbstractEffect
{
	private final TeleportWhereType _escapeType;
	
	/**
	 * Creates a new {@code Escape} effect.<br>
	 * This constructor initializes the effect with specific conditions and statistics.<br>
	 * It also retrieves the teleport type from the parameters.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public Escape(StatSet params)
	{
		_escapeType = params.getEnum("escapeType", TeleportWhereType.class, null);
	}
	
	/**
	 * Retrieves the type of effect associated with this instance.<br>
	 * This method returns a constant value from {@code EffectType}.
	 * @return the {@code EffectType} for this escape effect.
	 */
	@Override
	public EffectType getEffectType()
	{
		return EffectType.TELEPORT;
	}
	
	/**
	 * Checks if the effect is triggered instantly.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * This method is called when the effect begins.<br>
	 * It handles the teleportation logic for the {@code effected} creature.<br>
	 * If the target is a {@code Guard}, it returns to its spawn point.<br>
	 * Otherwise, it teleports based on the defined {@code _escapeType}.
	 * @param effector The creature that triggered the effect.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill used to trigger this effect.
	 * @param item The {@code Item} used in the action, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (_escapeType == null)
		{
			return;
		}
		
		if (effected.isPlayer())
		{
			final Player player = effected.asPlayer();
			if (!AerialCleftManager.getInstance().canEscape(player.getObjectId()))
			{
				return;
			}
			
			final KrateiArena arena = player.getKrateiArena();
			if (arena != null)
			{
				arena.removePlayer(player);
			}
			else if (player.getUCState() != Player.UC_STATE_NONE)
			{
				return;
			}
		}
		
		if (effected instanceof Guard)
		{
			final Spawn spawn = effected.asNpc().getSpawn();
			effected.teleToLocation(spawn);
			effected.setHeading(spawn.getHeading());
		}
		else
		{
			effected.teleToLocation(MapRegionData.getInstance().getTeleToLocation(effected, _escapeType), true);
			effected.asPlayer().setIn7sDungeon(false);
			effected.setInstanceById(0);
		}
	}
}
