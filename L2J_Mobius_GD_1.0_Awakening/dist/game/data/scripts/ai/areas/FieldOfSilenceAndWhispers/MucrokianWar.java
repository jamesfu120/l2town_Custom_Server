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
package ai.areas.FieldOfSilenceAndWhispers;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.entity.spawns.NpcSpawnTemplate;
import org.l2jmobius.gameserver.entity.spawns.SpawnGroup;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * Handles the war of the {@code Field of Silence} and {@code Field of Whispers}: the Mucrokians against the machines, the braziers and their guardians.<br>
 * A Mucrokian signals its presence every thirty seconds and the guardians around it go for it; a machine or a brazier signals every minute and the Mucrokians around go for it.<br>
 * A machine or a brazier under attack calls its guardians on the attacker, and an attacked Mucrokian calls the Awakened ones.<br>
 * The magic of a player can leave the family crippled on its first hit, a player under the Ancient Herb - Slayer kills them in one hit, and a mage gets their herbs.<br>
 * Every guardian, machine and brazier that falls has a chance to wake one more Contaminated or Awakened Mucrokian in the fields.
 * @author Altur
 */
public class MucrokianWar extends Script
{
	// NPCs
	private static final int MUCROKIAN_FANATIC = 22650;
	private static final int MUCROKIAN_ASCETIC = 22651;
	private static final int MUCROKIAN_SAVIOR = 22652;
	private static final int MUCROKIAN_PREACHER = 22653;
	private static final int CONTAMINATED_MUCROKIAN = 22654;
	private static final int AWAKENED_MUCROKIAN = 22655;
	private static final int SUPPRESSOR = 22656;
	private static final int EXTERMINATOR = 22657;
	private static final int SENTINEL_WATERSPIRIT = 22658;
	private static final int GUARDIAN_WATERSPIRIT = 22659;
	private static final int WASTE_LANDFILL_MACHINE = 18805;
	private static final int BRAZIER_OF_PURITY = 18806;
	private static final int[] MUCROKIANS =
	{
		MUCROKIAN_FANATIC,
		MUCROKIAN_ASCETIC,
		MUCROKIAN_SAVIOR,
		MUCROKIAN_PREACHER,
		CONTAMINATED_MUCROKIAN,
		AWAKENED_MUCROKIAN,
	};
	private static final int[] GUARDIANS =
	{
		SUPPRESSOR,
		EXTERMINATOR,
		SENTINEL_WATERSPIRIT,
		GUARDIAN_WATERSPIRIT,
	};
	private static final int[] OBJECTS =
	{
		WASTE_LANDFILL_MACHINE,
		BRAZIER_OF_PURITY,
	};
	
	// Skills
	private static final SkillHolder SWAMPS_WISH = new SkillHolder(6141, 1);
	private static final SkillHolder BOG_STRIDE_1 = new SkillHolder(6140, 1);
	private static final SkillHolder BOG_STRIDE_2 = new SkillHolder(6140, 2);
	private static final SkillHolder BOG_STRIDE_3 = new SkillHolder(6140, 3);
	private static final int ANCIENT_HERB_SLAYER = 2900;
	
	// Items
	private static final int HERB_OF_MANA = 8603;
	private static final int GREATER_HERB_OF_MANA = 8604;
	private static final int SUPERIOR_HERB_OF_MANA = 8605;
	private static final int HERB_OF_THE_MYSTIC = 8613;
	
	// Misc
	private static final String EVENT_GROUP = "innadril03_2223_murc01m1"; // The retail event maker, over both fields.
	private static final int EVENT_CAP = 150; // Of each kind.
	private static final int MUCROKIAN_SIGNAL_PERIOD = 30000;
	private static final int OBJECT_SIGNAL_PERIOD = 60000;
	private static final int SIGNAL_RANGE = 300;
	private static final int CALL_RANGE = 500;
	private static final int REACTION_ROLL = 3; // One in three answers a signal or a call.
	private static final int ROLL = 100;
	private static final int GUARDIAN_EVENT_ROLL = 33;
	private static final int OBJECT_EVENT_ROLL = 50;
	private static final int HERB_OF_MANA_ROLL = 20;
	private static final int GREATER_HERB_OF_MANA_ROLL = 10;
	private static final int SUPERIOR_HERB_OF_MANA_ROLL = 5;
	private static final int HERB_OF_THE_MYSTIC_ROLL = 2;
	private static final int OBJECT_HERB_ROLL = 33;
	private static final int SLAYER_LEVEL_GAP = 5;
	private static final int WEAKNESS_CAP = 30;
	private static final int CRIPPLE_ROLL = 120;
	private static final int WOUND_ROLL = 85;
	private static final double CRIPPLED_HP = 0.1;
	private static final double WOUNDED_HP = 0.5;
	
	/**
	 * Private constructor for the {@code MucrokianWar} class.<br>
	 * This constructor initializes the script by registering the NPC triggers of the two fields.<br>
	 */
	private MucrokianWar()
	{
		addSpawnId(MUCROKIANS);
		addSpawnId(OBJECTS);
		addAttackId(MUCROKIANS);
		addAttackId(GUARDIANS);
		addAttackId(OBJECTS);
		addKillId(MUCROKIANS);
		addKillId(GUARDIANS);
		addKillId(OBJECTS);
	}
	
	/**
	 * The signals: a Mucrokian draws the guardians around it, a machine or a brazier draws the Mucrokians around it.
	 * @param event the event name
	 * @param npc the npc that signals
	 * @param player the player interacting with the NPC
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if ((npc != null) && !npc.isDead())
		{
			if (event.equals("MUCROKIAN_SIGNAL"))
			{
				callOn(npc, GUARDIANS, SIGNAL_RANGE, npc);
			}
			else if (event.equals("OBJECT_SIGNAL"))
			{
				callOn(npc, MUCROKIANS, SIGNAL_RANGE, npc);
			}
		}
	}
	
	/**
	 * The Mucrokians start their signal, the two woken kinds cast their own burden, and the machines and braziers stand still and start theirs.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final int id = npc.getId();
		if (isOneOf(id, OBJECTS))
		{
			npc.disableCoreAI(true);
			startScriptTimer("OBJECT_SIGNAL", OBJECT_SIGNAL_PERIOD, npc, true);
			return;
		}
		
		if (id == CONTAMINATED_MUCROKIAN)
		{
			SkillCaster.triggerCast(npc, npc, SWAMPS_WISH.getSkill());
		}
		else if (id == AWAKENED_MUCROKIAN)
		{
			SkillCaster.triggerCast(npc, npc, BOG_STRIDE_1.getSkill());
		}
		
		startScriptTimer("MUCROKIAN_SIGNAL", MUCROKIAN_SIGNAL_PERIOD, npc, true);
	}
	
	/**
	 * A hit on a machine or a brazier calls its guardians, a hit on a Mucrokian calls the Awakened ones, the Slayer herb kills, and the first magic of a player can cripple.
	 * @param npc the npc that was hit
	 * @param attacker the player performing the attack
	 * @param damage the amount of damage dealt
	 * @param isSummon whether the attack comes from a summon
	 * @param skill the skill used to perform the attack
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final int id = npc.getId();
		final NpcVariables variables = npc.getVariables();
		if (isOneOf(id, OBJECTS))
		{
			if (Rnd.get(REACTION_ROLL) == 0)
			{
				if (variables.getInt("ALERTED", 0) == 0)
				{
					variables.set("ALERTED", 1);
					npc.broadcastSay(ChatType.NPC_GENERAL, (id == WASTE_LANDFILL_MACHINE) ? NpcStringId.ALERT_ALERT_DAMAGE_DETECTION_RECOGNIZED_COUNTERMEASURES_ENABLED : NpcStringId.THE_PURIFICATION_FIELD_IS_BEING_ATTACKED_GUARDIAN_SPIRITS_PROTECT_THE_MAGIC_FORCE);
				}
				
				callOn(npc, GUARDIANS, CALL_RANGE, attacker);
			}
			return;
		}
		
		if (isOneOf(id, MUCROKIANS) && (id != AWAKENED_MUCROKIAN))
		{
			callOn(npc, new int[]
			{
				AWAKENED_MUCROKIAN
			}, CALL_RANGE, attacker);
		}
		
		// The Ancient Herb - Slayer strikes the family down in one hit.
		if (((npc.getLevel() - attacker.getLevel()) <= SLAYER_LEVEL_GAP) && attacker.isAffectedBySkill(ANCIENT_HERB_SLAYER))
		{
			npc.doDie(attacker);
			return;
		}
		
		// The first player hit decides the weakness of the family to magic, once in its life; the woken kinds are immune.
		if ((variables.getInt("MAGIC_CHECKED", 0) == 1) || (id == CONTAMINATED_MUCROKIAN) || (id == AWAKENED_MUCROKIAN))
		{
			return;
		}
		
		variables.set("MAGIC_CHECKED", 1);
		if (isSummon || (skill == null) || !skill.isMagic())
		{
			return;
		}
		
		final int roll = Rnd.get(ROLL) + weakness(npc, attacker, skill);
		if (roll >= CRIPPLE_ROLL)
		{
			npc.broadcastSay(ChatType.NPC_SHOUT, isOneOf(id, GUARDIANS) ? ((id == SUPPRESSOR) || (id == EXTERMINATOR) ? NpcStringId.DRIVE_DEVICE_ENTIRE_DESTRUCTION_MOVING_SUSPENSION : NpcStringId.AH_AH_FROM_THE_MAGIC_FORCE_NO_MORE_I_WILL_BE_FREED) : NpcStringId.PEUNGLUI_MUGLANEP_NAIA_WAGANAGEL_PEUTAGUN);
			SkillCaster.triggerCast(npc, npc, BOG_STRIDE_3.getSkill());
			npc.setCurrentHp(npc.getCurrentHp() * CRIPPLED_HP);
		}
		else if (roll >= WOUND_ROLL)
		{
			npc.broadcastSay(ChatType.NPC_GENERAL, isOneOf(id, GUARDIANS) ? ((id == SUPPRESSOR) || (id == EXTERMINATOR) ? NpcStringId.DRIVE_DEVICE_PARTIAL_DESTRUCTION_IMPULSE_RESULT : NpcStringId.EVEN_THE_MAGIC_FORCE_BINDS_YOU_YOU_WILL_NEVER_BE_FORGIVEN) : NpcStringId.PEUNGLUI_MUGLANEP);
			SkillCaster.triggerCast(npc, npc, BOG_STRIDE_2.getSkill());
			npc.setCurrentHp(npc.getCurrentHp() * WOUNDED_HP);
		}
	}
	
	/**
	 * A mage gets the herbs of the family and of the machines and braziers.
	 * @param npc the NPC that was killed
	 * @param killer the player who killed the NPC
	 * @param isSummon whether the killer is a summon
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (!killer.isMageClass())
		{
			return;
		}
		
		if (isOneOf(npc.getId(), OBJECTS))
		{
			if (Rnd.get(ROLL) <= OBJECT_HERB_ROLL)
			{
				npc.dropItem(killer, SUPERIOR_HERB_OF_MANA, 1);
			}
			return;
		}
		
		// The four herbs roll in a chain, each roll only when the one before it failed.
		if (Rnd.get(ROLL) <= HERB_OF_MANA_ROLL)
		{
			npc.dropItem(killer, HERB_OF_MANA, 1);
		}
		else if (Rnd.get(ROLL) <= GREATER_HERB_OF_MANA_ROLL)
		{
			npc.dropItem(killer, GREATER_HERB_OF_MANA, 1);
		}
		else if (Rnd.get(ROLL) <= SUPERIOR_HERB_OF_MANA_ROLL)
		{
			npc.dropItem(killer, SUPERIOR_HERB_OF_MANA, 1);
		}
		else if (Rnd.get(ROLL) <= HERB_OF_THE_MYSTIC_ROLL)
		{
			npc.dropItem(killer, HERB_OF_THE_MYSTIC, 1);
		}
	}
	
	/**
	 * Whoever kills a guardian, a machine or a brazier may wake one more Mucrokian in the fields, and a Mucrokian that destroys a machine or a brazier walks home.
	 * @param event the death
	 */
	@RegisterEvent(EventType.ON_CREATURE_DEATH)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(
	{
		SUPPRESSOR,
		EXTERMINATOR,
		SENTINEL_WATERSPIRIT,
		GUARDIAN_WATERSPIRIT,
		WASTE_LANDFILL_MACHINE,
		BRAZIER_OF_PURITY
	})
	public void onCreatureKill(OnCreatureDeath event)
	{
		final int id = event.getTarget().asNpc().getId();
		final boolean object = isOneOf(id, OBJECTS);
		final Creature attacker = event.getAttacker();
		if (object && (attacker != null) && attacker.isMonster() && isOneOf(attacker.asNpc().getId(), MUCROKIANS) && (attacker.asNpc().getSpawn() != null))
		{
			attacker.getAI().setIntentionMoveTo(attacker.asNpc().getSpawn().getLocation());
		}
		
		if (Rnd.get(ROLL) <= (object ? OBJECT_EVENT_ROLL : GUARDIAN_EVENT_ROLL))
		{
			// The machines of the Field of Silence wake an Awakened Mucrokian, the braziers of the Field of Whispers a Contaminated one.
			wakeMucrokian(((id == SUPPRESSOR) || (id == EXTERMINATOR) || (id == WASTE_LANDFILL_MACHINE)) ? AWAKENED_MUCROKIAN : CONTAMINATED_MUCROKIAN);
		}
	}
	
	/**
	 * Every npc of the given kinds around the caller answers one time in three, with its line, and goes for the target.
	 * @param caller the npc that signals or calls
	 * @param kinds the ids that answer
	 * @param range the radius of the signal
	 * @param target who they go for
	 */
	private void callOn(Npc caller, int[] kinds, int range, Creature target)
	{
		for (Monster monster : World.getVisibleObjectsInRange(caller, Monster.class, range))
		{
			final int id = monster.getId();
			if (monster.isDead() || !isOneOf(id, kinds) || (Rnd.get(REACTION_ROLL) != 0))
			{
				continue;
			}
			
			monster.broadcastSay(ChatType.NPC_GENERAL, answerOf(id));
			addAttackDesire(monster, target);
		}
	}
	
	private static NpcStringId answerOf(int id)
	{
		switch (id)
		{
			case SUPPRESSOR:
			{
				return NpcStringId.TARGET_RECOGNITION_ACHIEVED_ATTACK_SEQUENCE_COMMENCING;
			}
			case EXTERMINATOR:
			{
				return NpcStringId.TARGET_THREAT_LEVEL_LAUNCHING_STRONGEST_COUNTERMEASURE;
			}
			case SENTINEL_WATERSPIRIT:
			{
				return NpcStringId.PROTECT_THE_BRAZIERS_OF_PURITY_AT_ALL_COSTS;
			}
			case GUARDIAN_WATERSPIRIT:
			{
				return NpcStringId.DEFEND_OUR_DOMAIN_EVEN_AT_RISK_OF_YOUR_OWN_LIFE;
			}
			default:
			{
				return NpcStringId.NAIA_WAGANAGEL_PEUTAGUN;
			}
		}
	}
	
	/**
	 * The retail score of a magic hit: the level gap, the health left, the distance and the mana of the spell, each worth up to fifteen points, capped at thirty either way.
	 * @param npc the npc hit
	 * @param attacker the caster
	 * @param skill the spell
	 * @return the score to add to a roll of a hundred
	 */
	private static int weakness(Npc npc, Player attacker, Skill skill)
	{
		int score = (npc.getLevel() - attacker.getLevel()) * 5;
		final double health = npc.getCurrentHp() / npc.getMaxHp();
		if (health >= 0.9)
		{
			score += 15;
		}
		else if (health >= 0.8)
		{
			score += 10;
		}
		else if (health >= 0.7)
		{
			score += 5;
		}
		else if (health >= 0.6)
		{
			score -= 5;
		}
		else if (health >= 0.5)
		{
			score -= 10;
		}
		else
		{
			score -= 15;
		}
		
		final double distance = npc.calculateDistance2D(attacker);
		if (distance > 600)
		{
			score -= 15;
		}
		else if (distance > 500)
		{
			score -= 10;
		}
		else if (distance > 400)
		{
			score -= 5;
		}
		else if (distance > 300)
		{
			score += 5;
		}
		else if (distance > 200)
		{
			score += 10;
		}
		else
		{
			score += 15;
		}
		
		final int mana = skill.getMpConsume();
		if (mana > 125)
		{
			score += 15;
		}
		else if (mana > 100)
		{
			score += 10;
		}
		else if (mana > 75)
		{
			score += 5;
		}
		else if (mana > 50)
		{
			score -= 5;
		}
		else if (mana > 25)
		{
			score -= 10;
		}
		else
		{
			score -= 15;
		}
		
		return Math.max(-WEAKNESS_CAP, Math.min(WEAKNESS_CAP, score));
	}
	
	/**
	 * Wakes one more Mucrokian of the given kind in the fields, while fewer than the cap are alive.
	 * @param id the kind
	 */
	private static void wakeMucrokian(int id)
	{
		final SpawnGroup group = SpawnData.getInstance().getSpawnGroupByName(EVENT_GROUP);
		if (group == null)
		{
			return;
		}
		
		for (NpcSpawnTemplate entry : group.getSpawnsById(id))
		{
			int alive = 0;
			for (Npc spawned : entry.getSpawnedNpcs())
			{
				if (!spawned.isDead())
				{
					alive++;
				}
			}
			
			if (alive < EVENT_CAP)
			{
				entry.spawnOne(null);
			}
			return;
		}
	}
	
	private static boolean isOneOf(int id, int[] ids)
	{
		for (int candidate : ids)
		{
			if (candidate == id)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Main entry point for the MucrokianWar script.
	 * @param args Command line arguments (unused).
	 */
	public static void main(String[] args)
	{
		new MucrokianWar();
	}
}
