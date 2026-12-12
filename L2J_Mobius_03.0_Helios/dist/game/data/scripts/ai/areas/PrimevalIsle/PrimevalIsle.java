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
package ai.areas.PrimevalIsle;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.handler.IItemHandler;
import org.l2jmobius.gameserver.handler.ItemHandler;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * This class handles the artificial intelligence for the {@code PrimevalIsle} area.<br>
 * It defines specific behaviors and scripts for NPCs within this region.
 * @author St3eT
 */
public class PrimevalIsle extends Script
{
	// NPC
	private static final int EGG = 18344; // Ancient Egg
	private static final int SAILREN = 29065; // Sailren
	private static final int ORNIT = 22742; // Ornithomimus
	private static final int DEINO = 22743; // Deinonychus
	private static final int[] SPRIGNANT =
	{
		18345, // Sprigant (Anesthesia)
		18346, // Sprigant (Deadly Poison)
	};
	private static final int[] MONSTERS =
	{
		22196, // Velociraptor
		22198, // Velociraptor
		22200, // Ornithomimus
		22202, // Ornithomimus
		22203, // Deinonychus
		22205, // Deinonychus
		22208, // Pachycephalosaurus
		22210, // Pachycephalosaurus
		22211, // Wild Strider
		22213, // Wild Strider
		22223, // Velociraptor
		22224, // Ornithomimus
		22225, // Deinonychus
		22226, // Pachycephalosaurus
		22227, // Wild Strider
		22742, // Ornithomimus
		22743, // Deinonychus
	};
	private static final int[] TREX =
	{
		22215, // Tyrannosaurus
		22216, // Tyrannosaurus
		22217, // Tyrannosaurus
	};
	private static final int[] VEGETABLE =
	{
		22200, // Ornithomimus
		22201, // Ornithomimus
		22202, // Ornithomimus
		22203, // Deinonychus
		22204, // Deinonychus
		22205, // Deinonychus
		22224, // Ornithomimus
		22225, // Deinonychus
	};
	
	// Item
	private static final int DEINONYCHUS = 14828; // Deinonychus Mesozoic Stone
	
	// Skill
	private static final SkillHolder ANESTHESIA = new SkillHolder(5085, 1); // Anesthesia
	private static final SkillHolder DEADLY_POISON = new SkillHolder(5086, 1); // Deadly Poison
	private static final SkillHolder SELFBUFF1 = new SkillHolder(5087, 1); // Berserk
	private static final SkillHolder SELFBUFF2 = new SkillHolder(5087, 2); // Berserk
	private static final SkillHolder LONGRANGEDMAGIC1 = new SkillHolder(5120, 1); // Stun
	private static final SkillHolder PHYSICALSPECIAL1 = new SkillHolder(5083, 4); // Stun
	private static final SkillHolder PHYSICALSPECIAL2 = new SkillHolder(5081, 4); // Silence
	private static final SkillHolder PHYSICALSPECIAL3 = new SkillHolder(5082, 4); // NPC Spinning, Slashing Trick
	private static final SkillHolder CREW_SKILL = new SkillHolder(6172, 1); // Presentation - Tyranno
	private static final SkillHolder INVIN_BUFF_ON = new SkillHolder(5225, 1); // Invincible
	
	/**
	 * Initializes the {@code PrimevalIsle} script.<br>
	 * Registers all necessary spawn IDs and event handlers.<br>
	 * Sets up behaviors for monsters, items, and creatures.
	 */
	private PrimevalIsle()
	{
		addSpawnId(TREX);
		addSpawnId(SPRIGNANT);
		addSpawnId(MONSTERS);
		addAggroRangeEnterId(TREX);
		addSpellFinishedId(TREX);
		addAttackId(EGG);
		addAttackId(TREX);
		addAttackId(MONSTERS);
		addKillId(EGG, SAILREN, DEINO, ORNIT);
		addCreatureSeeId(TREX);
		addCreatureSeeId(MONSTERS);
	}
	
	/**
	 * Handles specific script events for the Primeval Isle area.<br>
	 * This method processes logic for skills, despawns, and combat behaviors.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "USE_SKILL":
			{
				if ((npc != null) && !npc.isDead())
				{
					npc.doCast((npc.getId() == SPRIGNANT[0] ? ANESTHESIA.getSkill() : DEADLY_POISON.getSkill()));
					startScriptTimer("USE_SKILL", 15000, npc);
				}
				break;
			}
			case "GHOST_DESPAWN":
			{
				if ((npc != null) && !npc.isDead())
				{
					if (!npc.isInCombat())
					{
						npc.deleteMe();
					}
					else
					{
						startScriptTimer("GHOST_DESPAWN", 1800000, npc);
					}
				}
				break;
			}
			case "TREX_ATTACK":
			{
				if ((npc != null) && (player != null))
				{
					npc.setScriptValue(0);
					if (player.isInsideRadius3D(npc, 800))
					{
						npc.setTarget(player);
						npc.doCast(LONGRANGEDMAGIC1.getSkill());
						addAttackPlayerDesire(npc, player);
					}
				}
				break;
			}
			case "START_INVUL":
			{
				if ((npc != null) && !npc.isDead())
				{
					npc.doCast(INVIN_BUFF_ON.getSkill());
					startScriptTimer("START_INVUL_2", 30000, npc);
				}
				break;
			}
			case "START_INVUL_2":
			{
				if ((npc != null) && !npc.isDead())
				{
					INVIN_BUFF_ON.getSkill().applyEffects(npc, npc);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles logic that occurs after a spell is completed.<br>
	 * This method checks the {@code Skill} ID to trigger specific NPC behaviors.<br>
	 * It can modify the target, health states, or movement of the {@code Npc}.
	 * @param npc The {@code Npc} that cast the skill.
	 * @param player The {@code Player} who cast the skill.
	 * @param skill The {@code Skill} object representing the finished spell.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final int skillId = skill.getId();
		if (skillId == CREW_SKILL.getSkillId())
		{
			startScriptTimer("START_INVUL", 4000, npc);
			final Npc target = npc.getTarget().asNpc();
			if (target != null)
			{
				target.doDie(npc);
			}
		}
		
		if (npc.isInCombat())
		{
			final Attackable mob = npc.asAttackable();
			final Creature target = mob.getMostHated();
			final double currentHp = npc.getCurrentHp();
			final int maxHp = npc.getMaxHp();
			if (((currentHp / maxHp) * 100) < 60)
			{
				if (skillId == SELFBUFF1.getSkillId())
				{
					npc.setScriptValue(3);
					if (target != null)
					{
						npc.setTarget(target);
						mob.setRunning();
						mob.addDamageHate(target, 0, 555);
						mob.getAI().setIntentionAttack(target);
					}
				}
			}
			else if (((currentHp / maxHp) * 100) < 30)
			{
				if (skillId == SELFBUFF1.getSkillId())
				{
					npc.setScriptValue(1);
					if (target != null)
					{
						npc.setTarget(target);
						mob.setRunning();
						mob.addDamageHate(target, 0, 555);
						mob.getAI().setIntentionAttack(target);
					}
				}
				else if (skillId == SELFBUFF2.getSkillId())
				{
					npc.setScriptValue(5);
					if (target != null)
					{
						npc.setTarget(target);
						mob.setRunning();
						mob.addDamageHate(target, 0, 555);
						mob.getAI().setIntentionAttack(target);
					}
				}
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method determines if the {@code Npc} should attack, flee, or use skills.<br>
	 * It checks specific conditions based on the IDs of both entities.
	 * @param npc The {@code Npc} that has spotted the creature.
	 * @param creature The {@code Creature} that was seen by the {@code Npc}.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (ArrayUtil.contains(MONSTERS, npc.getId()))
		{
			if (creature.isPlayer())
			{
				final Attackable mob = npc.asAttackable();
				final int ag_type = npc.getParameters().getInt("ag_type", 0);
				final int probPhysicalSpecial1 = npc.getParameters().getInt("ProbPhysicalSpecial1", 0);
				final int probPhysicalSpecial2 = npc.getParameters().getInt("ProbPhysicalSpecial2", 0);
				final SkillHolder physicalSpecial1 = npc.getParameters().getObject("PhysicalSpecial1", SkillHolder.class);
				final SkillHolder physicalSpecial2 = npc.getParameters().getObject("PhysicalSpecial2", SkillHolder.class);
				
				final int npcId = npc.getId();
				if (((getRandom(100) < 30) && (npcId == DEINO)) || ((npcId == ORNIT) && npc.isScriptValue(0)))
				{
					mob.clearAggroList();
					npc.setScriptValue(1);
					npc.setRunning();
					
					final int distance = 3000;
					final int heading = LocationUtil.calculateHeadingFrom(creature, npc);
					final double angle = LocationUtil.convertHeadingToDegree(heading);
					final double radian = Math.toRadians(angle);
					final double sin = Math.sin(radian);
					final double cos = Math.cos(radian);
					final int npcX = (npc.getX());
					final int npcY = (npc.getY());
					final int npcZ = (npc.getZ());
					final int newX = (int) (npcX + (cos * distance));
					final int newY = (int) (npcY + (sin * distance));
					final Location loc = GeoEngine.getInstance().getValidLocation(npcX, npcY, npcZ, newX, newY, npcZ, npc.getInstanceWorld());
					npc.getAI().setIntentionMoveTo(loc);
				}
				else if (ag_type == 1)
				{
					final int skillMultiplier = npc.getVariables().getInt("SKILL_MULTIPLER");
					if (getRandom(100) <= (probPhysicalSpecial1 * skillMultiplier))
					{
						if (!npc.isSkillDisabled(physicalSpecial1.getSkill()))
						{
							npc.setTarget(creature);
							npc.doCast(physicalSpecial1.getSkill());
						}
					}
					else if ((getRandom(100) <= (probPhysicalSpecial2 * skillMultiplier)) && !npc.isSkillDisabled(physicalSpecial2.getSkill()))
					{
						npc.setTarget(creature);
						npc.doCast(physicalSpecial2.getSkill());
					}
				}
			}
		}
		else if (ArrayUtil.contains(VEGETABLE, creature.getId()))
		{
			npc.setTarget(creature);
			npc.doCast(CREW_SKILL.getSkill());
			npc.setRunning();
			npc.getAI().setIntentionAttack(creature);
		}
	}
	
	/**
	 * Handles logic when a {@code Player} enters the aggro range of an {@code Npc}.<br>
	 * This method triggers specific behaviors like broadcasting messages or clearing aggro lists.
	 * @param npc The {@code Npc} that has detected the player.
	 * @param player The {@code Player} who entered the range.
	 * @param isSummon Indicates if the action involves a summoned entity.
	 */
	@Override
	public void onAggroRangeEnter(Npc npc, Player player, boolean isSummon)
	{
		if (npc.isScriptValue(0))
		{
			npc.setScriptValue(1);
			npc.broadcastSay(ChatType.NPC_GENERAL, "?");
			npc.asAttackable().clearAggroList();
			startScriptTimer("TREX_ATTACK", 6000, npc, player);
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method manages special behaviors for different NPC types like eggs and dinosaurs.<br>
	 * It triggers skill usage based on health percentages and proximity to the attacker.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final int npcId = npc.getId();
		if (npcId == EGG)
		{
			if ((getRandom(100) <= 80) && npc.isScriptValue(0))
			{
				npc.setScriptValue(1);
				final Playable playable = isSummon ? attacker.getServitors().values().stream().findFirst().orElse(attacker.getPet()) : attacker;
				World.forEachVisibleObjectInRange(npc, Attackable.class, 500, monster ->
				{
					if ((getRandomBoolean()))
					{
						addAttackPlayerDesire(monster, playable);
					}
				});
			}
		}
		else if (ArrayUtil.contains(TREX, npcId))
		{
			final Attackable mob = npc.asAttackable();
			final Creature target = mob.getMostHated();
			
			final double hpPercent = ((npc.getCurrentHp() / npc.getMaxHp()) * 100);
			if (hpPercent <= 30)
			{
				if (npc.isScriptValue(3))
				{
					if (!npc.isSkillDisabled(SELFBUFF1.getSkill()))
					{
						npc.doCast(SELFBUFF1.getSkill());
					}
				}
				else if (npc.isScriptValue(1) && !npc.isSkillDisabled(SELFBUFF2.getSkill()))
				{
					npc.doCast(SELFBUFF2.getSkill());
				}
			}
			else if ((hpPercent <= 60) && npc.isScriptValue(3) && !npc.isSkillDisabled(SELFBUFF1.getSkill()))
			{
				npc.doCast(SELFBUFF1.getSkill());
			}
			
			if (LocationUtil.calculateDistance(npc, attacker, true, false) > 100)
			{
				if (!npc.isSkillDisabled(LONGRANGEDMAGIC1.getSkill()) && (getRandom(100) <= (10 * npc.getScriptValue())))
				{
					npc.setTarget(attacker);
					npc.doCast(LONGRANGEDMAGIC1.getSkill());
				}
			}
			else
			{
				final int scriptValue = npc.getScriptValue();
				if (!npc.isSkillDisabled(LONGRANGEDMAGIC1.getSkill()) && (getRandom(100) <= (10 * scriptValue)))
				{
					npc.setTarget(target);
					npc.doCast(LONGRANGEDMAGIC1.getSkill());
				}
				
				if (!npc.isSkillDisabled(PHYSICALSPECIAL1.getSkill()) && (getRandom(100) <= (5 * scriptValue)))
				{
					npc.setTarget(target);
					npc.doCast(PHYSICALSPECIAL1.getSkill());
				}
				
				if (!npc.isSkillDisabled(PHYSICALSPECIAL2.getSkill()) && (getRandom(100) <= (3 * scriptValue)))
				{
					npc.setTarget(target);
					npc.doCast(PHYSICALSPECIAL2.getSkill());
				}
				
				if (!npc.isSkillDisabled(PHYSICALSPECIAL3.getSkill()) && (getRandom(100) <= (5 * scriptValue)))
				{
					npc.setTarget(target);
					npc.doCast(PHYSICALSPECIAL3.getSkill());
				}
			}
		}
		else
		{
			Creature target = null;
			final int probPhysicalSpecial1 = npc.getParameters().getInt("ProbPhysicalSpecial1", 0);
			final int probPhysicalSpecial2 = npc.getParameters().getInt("ProbPhysicalSpecial2", 0);
			final SkillHolder selfRangeBuff1 = npc.getParameters().getObject("SelfRangeBuff1", SkillHolder.class);
			final SkillHolder physicalSpecial1 = npc.getParameters().getObject("PhysicalSpecial1", SkillHolder.class);
			final SkillHolder physicalSpecial2 = npc.getParameters().getObject("PhysicalSpecial2", SkillHolder.class);
			
			final double hpPercent = ((npc.getCurrentHp() / npc.getMaxHp()) * 100);
			if (hpPercent <= 50)
			{
				npc.getVariables().set("SKILL_MULTIPLER", 2);
			}
			else
			{
				npc.getVariables().set("SKILL_MULTIPLER", 1);
			}
			
			if ((hpPercent <= 30) && (npc.getVariables().getInt("SELFBUFF_USED") == 0))
			{
				final Attackable mob = npc.asAttackable();
				target = mob.getMostHated();
				mob.clearAggroList();
				if (!npc.isSkillDisabled(selfRangeBuff1.getSkill()))
				{
					npc.getVariables().set("SELFBUFF_USED", 1);
					npc.doCast(selfRangeBuff1.getSkill());
					npc.setRunning();
					npc.getAI().setIntentionAttack(target);
				}
			}
			
			if (target != null)
			{
				final int skillMultiplier = npc.getVariables().getInt("SKILL_MULTIPLER");
				if ((getRandom(100) <= (probPhysicalSpecial1 * skillMultiplier)) && !npc.isSkillDisabled(physicalSpecial1.getSkill()))
				{
					npc.setTarget(target);
					npc.doCast(physicalSpecial1.getSkill());
				}
				
				if ((getRandom(100) <= (probPhysicalSpecial2 * skillMultiplier)) && !npc.isSkillDisabled(physicalSpecial2.getSkill()))
				{
					npc.setTarget(target);
					npc.doCast(physicalSpecial2.getSkill());
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method may grant special items or summon pets based on specific conditions.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summoned entity.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		if ((npcId == DEINO) || ((npcId == ORNIT) && !npc.isScriptValue(1)))
		{
			return;
		}
		
		if ((npcId == SAILREN) || (getRandom(100) < 3))
		{
			final Player player = npcId == SAILREN ? getRandomPartyMember(killer) : killer;
			if (player.isInventoryUnder80(false))
			{
				giveItems(player, DEINONYCHUS, 1);
				final Item summonItem = player.getInventory().getItemByItemId(DEINONYCHUS);
				final IItemHandler handler = ItemHandler.getInstance().getHandler(summonItem.getEtcItem());
				if ((handler != null) && !player.hasPet())
				{
					handler.onItemUse(player, summonItem, true);
				}
				
				showOnScreenMsg(player, NpcStringId.LIFE_STONE_FROM_THE_BEGINNING_ACQUIRED, 2, 6000);
			}
			else
			{
				showOnScreenMsg(player, NpcStringId.WHEN_INVENTORY_WEIGHT_NUMBER_ARE_MORE_THAN_80_THE_LIFE_STONE_FROM_THE_BEGINNING_CANNOT_BE_ACQUIRED, 2, 6000);
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific quest timers and variables based on the NPC ID.<br>
	 * It handles special logic for Sprigant and T-Rex types.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final int npcId = npc.getId();
		if (ArrayUtil.contains(SPRIGNANT, npcId))
		{
			startScriptTimer("USE_SKILL", 15000, npc);
		}
		else if (ArrayUtil.contains(TREX, npcId))
		{
			final int collectGhost = npc.getParameters().getInt("CollectGhost", 0);
			final int collectDespawn = npc.getParameters().getInt("CollectGhostDespawnTime", 30);
			
			if (collectGhost == 1)
			{
				startScriptTimer("GHOST_DESPAWN", collectDespawn * 60000, npc);
			}
		}
		else
		{
			npc.getVariables().set("SELFBUFF_USED", 0);
			npc.getVariables().set("SKILL_MULTIPLER", 1);
		}
	}
	
	/**
	 * This is the main entry point for the {@code PrimevalIsle} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PrimevalIsle();
	}
}
