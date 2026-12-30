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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.actor.instance.Decoy;
import org.l2jmobius.gameserver.entity.actor.instance.EffectPoint;
import org.l2jmobius.gameserver.entity.actor.instance.Servitor;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.handler.AffectObjectHandler;
import org.l2jmobius.gameserver.handler.IAffectObjectHandler;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.skill.targets.TargetType;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for summoning an {@code Npc} as a skill effect.<br>
 * It manages the spawning of entities based on defined data and locations.
 * @author Zoey76, Liamxroy
 */
public class SummonNpc extends AbstractEffect
{
	private final int _despawnDelay;
	private final int _npcId;
	private final int _npcCount;
	private final boolean _randomOffset;
	private final boolean _isSummonSpawn;
	private final boolean _singleInstance; // Only one instance of this NPC is allowed.
	private final int _replacedNpcId; // Another NPC that counts as the same one for singleInstance.
	private final boolean _isAggressive;
	private final boolean _summonOnTarget;
	private final int _skillDelay;
	private final List<SkillHolder> _skills = new ArrayList<>(1);
	
	/**
	 * Creates a new instance of the {@code SummonNpc} effect.<br>
	 * This constructor initializes all properties using values from a {@code StatSet}.<br>
	 * It sets parameters like NPC ID, count, and behavior flags.
	 * @param params The {@code StatSet} containing all configuration data for the summon.
	 */
	public SummonNpc(StatSet params)
	{
		_despawnDelay = params.getInt("despawnDelay", 0);
		_npcId = params.getInt("npcId", 0);
		_npcCount = params.getInt("npcCount", 1);
		_randomOffset = params.getBoolean("randomOffset", false);
		_isSummonSpawn = params.getBoolean("isSummonSpawn", false);
		_singleInstance = params.getBoolean("singleInstance", false);
		_replacedNpcId = params.getInt("replacedNpcId", _npcId);
		_isAggressive = params.getBoolean("aggressive", true); // Used by Decoy.
		_summonOnTarget = params.getBoolean("summonOnTarget", false); // Used for Effect point on RANGE skills.
		_skillDelay = params.getInt("skillDelay", 3000);
		if (params.contains("skills"))
		{
			for (String skill : params.getString("skills", "").split(";"))
			{
				final String[] split = skill.split(",");
				_skills.add(new SkillHolder(Integer.parseInt(split[0]), split.length == 1 ? 1 : Integer.parseInt(split[1])));
			}
		}
	}
	
	/**
	 * Retrieves the type of effect associated with this instance.<br>
	 * This method returns a constant value from {@code EffectType}.
	 * @return The {@code EffectType} for this effect.
	 */
	@Override
	public EffectType getEffectType()
	{
		return EffectType.SUMMON_NPC;
	}
	
	/**
	 * Checks if the effect occurs immediately.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Executes the instant summon effect for a specific skill.<br>
	 * This method handles spawning NPCs, decoys, or effect points based on the skill data.<br>
	 * It validates the target and determines the correct spawn coordinates.
	 * @param effector The creature who performs the action.
	 * @param effected The creature who receives the effect.
	 * @param skill The {@code Skill} being used to trigger the summon.
	 * @param item The {@code Item} associated with the skill, if any.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((_npcId <= 0) || (_npcCount <= 0))
		{
			LOGGER.warning(SummonNpc.class.getSimpleName() + ": Invalid NPC ID or count skill ID: " + skill.getId());
			return;
		}
		
		// With summonOnTarget the target only marks the place, it can be a monster too.
		if ((!effected.isPlayer() && !_summonOnTarget) || effected.isAlikeDead())
		{
			return;
		}
		
		final Player player = effector.asPlayer();
		if (player.getObserverMode().isActive())
		{
			return;
		}
		
		if (player.isMounted())
		{
			return;
		}
		
		final NpcTemplate npcTemplate = NpcData.getInstance().getTemplate(_npcId);
		if (npcTemplate == null)
		{
			LOGGER.warning(SummonNpc.class.getSimpleName() + ": Spawn of the nonexisting NPC ID: " + _npcId + ", skill ID:" + skill.getId());
			return;
		}
		
		int x = player.getX();
		int y = player.getY();
		int z = player.getZ();
		if (skill.getTargetType() == TargetType.GROUND)
		{
			final Location wordPosition = player.getCurrentSkillWorldPosition();
			if (wordPosition != null)
			{
				x = wordPosition.getX();
				y = wordPosition.getY();
				z = wordPosition.getZ();
			}
		}
		else if (_summonOnTarget)
		{
			x = effected.getX();
			y = effected.getY();
			z = effected.getZ();
		}
		else
		{
			x = effector.getX();
			y = effector.getY();
			z = effector.getZ();
		}
		
		if (_randomOffset)
		{
			x += (Rnd.nextBoolean() ? Rnd.get(20, 50) : Rnd.get(-50, -20));
			y += (Rnd.nextBoolean() ? Rnd.get(20, 50) : Rnd.get(-50, -20));
		}
		
		// If only single instance is allowed, delete previous NPCs.
		if (_singleInstance)
		{
			for (Npc npc : player.getSummonedNpcs())
			{
				if ((npc.getId() == _npcId) || (npc.getId() == _replacedNpcId))
				{
					npc.deleteMe();
				}
			}
			
			if (player.hasServitors())
			{
				for (Summon s : player.getServitors().values())
				{
					if ((s.getId() == _npcId) || (s.getId() == _replacedNpcId))
					{
						s.unSummon(player);
					}
				}
			}
		}
		
		switch (npcTemplate.getType())
		{
			case "Servitor":
			{
				final Servitor servitor = new Servitor(npcTemplate, player);
				servitor.setInvul(true);
				servitor.setSummoner(player);
				servitor.fullRestore();
				player.addServitor(servitor);
				player.setRecallCreature(servitor);
				servitor.setTitle(player.getName());
				
				final ScheduledFuture<?> skillTask = _skills.isEmpty() ? null : skillTask(servitor, player);
				servitor.spawnMe(x, y, z);
				
				if (_despawnDelay > 0)
				{
					ThreadPool.schedule(() ->
					{
						if (skillTask != null)
						{
							skillTask.cancel(false);
						}
						
						servitor.unSummon(player); // Clears the recall creature, unless a newer one took its place.
					}, _despawnDelay);
				}
				
				servitor.broadcastInfo();
				break;
			}
			case "Decoy":
			{
				final Decoy decoy = new Decoy(npcTemplate, player, _despawnDelay > 0 ? _despawnDelay : 20000, _isAggressive);
				decoy.fullRestore();
				decoy.setHeading(player.getHeading());
				decoy.setInstance(player.getInstanceWorld());
				decoy.setSummoner(player);
				decoy.spawnMe(x, y, z);
				break;
			}
			case "EffectPoint":
			{
				final EffectPoint effectPoint = new EffectPoint(npcTemplate, player);
				final ScheduledFuture<?> skillTask = _skills.isEmpty() ? null : skillTask(effectPoint, player);
				
				effectPoint.fullRestore();
				effectPoint.setInvul(true);
				effectPoint.setSummoner(player);
				effectPoint.setTitle(player.getName());
				effectPoint.spawnMe(x, y, z);
				player.setRecallCreature(effectPoint);
				
				// First consider NPC template despawn_time parameter.
				final long despawnTime = (long) (effectPoint.getParameters().getFloat("despawn_time", 0) * 1000);
				if (despawnTime > 0)
				{
					ThreadPool.schedule(() ->
					{
						if (skillTask != null)
						{
							skillTask.cancel(false);
						}
						
						if (player.getRecallCreature() == effectPoint)
						{
							player.setRecallCreature(null);
						}
					}, despawnTime);
					effectPoint.scheduleDespawn(despawnTime);
				}
				else if (_despawnDelay > 0) // Use skill despawnDelay parameter.
				{
					ThreadPool.schedule(() ->
					{
						if (skillTask != null)
						{
							skillTask.cancel(false);
						}
						
						if (player.getRecallCreature() == effectPoint)
						{
							player.setRecallCreature(null);
						}
					}, _despawnDelay);
					effectPoint.scheduleDespawn(_despawnDelay);
				}
				break;
			}
			default:
			{
				Spawn spawn;
				try
				{
					spawn = new Spawn(npcTemplate);
				}
				catch (Exception e)
				{
					LOGGER.log(Level.WARNING, SummonNpc.class.getSimpleName() + ": Unable to create spawn. " + e.getMessage(), e);
					return;
				}
				
				spawn.setXYZ(x, y, z);
				spawn.setHeading(player.getHeading());
				spawn.stopRespawn();
				
				final Npc npc = spawn.doSpawn(_isSummonSpawn);
				final ScheduledFuture<?> skillTask = _skills.isEmpty() ? null : skillTask(npc, player);
				
				player.addSummonedNpc(npc);
				
				// npc.setSummoner(player);
				
				final String templateName = npcTemplate.getName();
				npc.setName(templateName);
				npc.setTitle(templateName);
				if (_despawnDelay > 0)
				{
					if (skillTask != null)
					{
						ThreadPool.schedule(() -> skillTask.cancel(false), _despawnDelay);
					}
					
					npc.scheduleDespawn(_despawnDelay);
				}
				else
				{
					player.setRecallCreature(npc);
				}
				
				npc.broadcastInfo();
				break;
			}
		}
	}
	
	/**
	 * Schedules a recurring task to apply skills to nearby players.<br>
	 * Every run applies each skill of the effect once.
	 * @param creature The {@code Creature} that will trigger the skill effects.
	 * @param owner The player who summoned it.
	 * @return A {@code ScheduledFuture} representing the periodic task.
	 */
	private ScheduledFuture<?> skillTask(Creature creature, Player owner)
	{
		return ThreadPool.scheduleAtFixedRate(() ->
		{
			if (!creature.isSpawned())
			{
				return;
			}
			
			for (SkillHolder holder : _skills)
			{
				applySkill(creature, owner, holder.getSkill());
			}
		}, 1000, _skillDelay);
	}
	
	/**
	 * Applies a skill of the summoned creature to the players around it, as far as its affect object, range and limit allow.<br>
	 * The owner and its party come first for a buff and last for a debuff.
	 * @param creature The summoned creature.
	 * @param owner The player who summoned it.
	 * @param skill The skill to apply.
	 */
	private static void applySkill(Creature creature, Player owner, Skill skill)
	{
		final Party party = owner.getParty();
		final IAffectObjectHandler affectObject = AffectObjectHandler.getInstance().getHandler(skill.getAffectObject());
		final List<Player> targets = new ArrayList<>();
		final List<Player> strangers = new ArrayList<>();
		World.forEachVisibleObjectInRange(creature, Player.class, skill.getAffectRange(), nearby ->
		{
			if (nearby.isDead() || ((affectObject != null) && !affectObject.checkAffectedObject(owner, nearby)))
			{
				return;
			}
			
			if ((nearby == owner) || ((party != null) && (nearby.getParty() == party)))
			{
				targets.add(nearby);
			}
			else
			{
				strangers.add(nearby);
			}
		});
		targets.addAll(skill.isDebuff() ? 0 : targets.size(), strangers);
		
		final int affectLimit = skill.getAffectLimit();
		final int count = affectLimit > 0 ? Math.min(affectLimit, targets.size()) : targets.size();
		final int skillId = skill.getId();
		for (int i = 0; i < count; i++)
		{
			final Player target = targets.get(i);
			final BuffInfo info = target.getEffectList().getBuffInfoBySkillId(skillId);
			if ((info == null) || (info.getTime() < (skill.getAbnormalTime() - 60)))
			{
				target.broadcastSkillPacket(new MagicSkillUse(creature, target, skillId, skill.getLevel(), 0, 0), target);
				skill.applyEffects(creature, target);
			}
		}
	}
}
