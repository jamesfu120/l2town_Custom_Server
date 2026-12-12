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
package instances.TimedHunting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.gameserver.ai.AttackableAI;
import org.l2jmobius.gameserver.cache.HtmCache;
import org.l2jmobius.gameserver.data.holders.TimedHuntingZoneHolder;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.TimedHuntingZoneData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.holders.creature.EffectList;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.ExChangeClientEffectInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.huntingzones.TimedHuntingZoneExit;
import org.l2jmobius.gameserver.util.ArrayUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the logic for Transcendent Instance Zones (15 minutes total).<br>
 * Timeline:<br>
 * Phase 1 (0-5min): Normal difficulty - Specimen spawns after 1 minute<br>
 * Phase 2 (5-10min): Increased difficulty - Specimen spawns after 1 minute<br>
 * Hellish Training (10-13min): Maximum difficulty - Specimen spawns after 1 minute<br>
 * <br>
 * Specimen selection and progression are defined by the instance XML spawn groups.<br>
 * The current Hellish specimen is the only NPC that can unlock the next stage.<br>
 * Waves spawn every 10 seconds until the Hellish Training window ends.<br>
 * <br>
 * Integrates with Transcendent Challenge quests (20031-20040).<br>
 * @author Berezkin Nikolay, Mobius, Galagard
 */
public class TimedHunting extends InstanceScript
{
	// NPC Managers
	private static final int KATE = 34120;
	private static final int DEEKHIN = 34121;
	private static final int BUNCH = 34122;
	private static final int AYAN = 34123;
	private static final int JOON = 34124;
	private static final int PANJI = 34125;
	private static final int DEBBIE = 34126;
	
	// Buffs
	private static final int RACE_BLESSING = 49700;
	private static final int BUFF = 45197;
	private static final int BUFF_FOR_KAMAEL = 45198;
	private static final int BUFF_FOR_WARG = 52050;
	private static final int WARG_ANCIENT_POWER = 88460;
	
	// Misc
	private static final Location MANAGER_SPAWN_LOCATION = new Location(-86105, -113905, -10614, 41760);
	private static final ExChangeClientEffectInfo[] ZONE_EFFECTS =
	{
		ExChangeClientEffectInfo.TRANSCEDENT_GIRAN,
		ExChangeClientEffectInfo.TRANSCEDENT_ORC,
		ExChangeClientEffectInfo.TRANSCEDENT_DWARF,
		ExChangeClientEffectInfo.TRANSCEDENT_DARK_ELF,
		ExChangeClientEffectInfo.TRANSCEDENT_GRACIA_AIRSTRIP,
		ExChangeClientEffectInfo.TRANSCEDENT_ELF,
		ExChangeClientEffectInfo.TRANSCEDENT_ERTHEIA,
		ExChangeClientEffectInfo.TRANSCEDENT_HIGH_ELF,
		ExChangeClientEffectInfo.TRANSCEDENT_SKY_TOWER
	};
	private static final Map<ExChangeClientEffectInfo, Integer> ZONE_EFFECT_VALUES = Map.of(ExChangeClientEffectInfo.TRANSCEDENT_GIRAN, 2, ExChangeClientEffectInfo.TRANSCEDENT_ORC, 3, ExChangeClientEffectInfo.TRANSCEDENT_DWARF, 4, ExChangeClientEffectInfo.TRANSCEDENT_DARK_ELF, 5, ExChangeClientEffectInfo.TRANSCEDENT_GRACIA_AIRSTRIP, 6, ExChangeClientEffectInfo.TRANSCEDENT_ELF, 7, ExChangeClientEffectInfo.TRANSCEDENT_ERTHEIA, 8, ExChangeClientEffectInfo.TRANSCEDENT_HIGH_ELF, 9, ExChangeClientEffectInfo.TRANSCEDENT_SKY_TOWER, 10);
	private static final String CLIENT_EFFECT_PARAMETER = "TranscendentClientEffect";
	private static final Map<Integer, Integer> SKILL_REPLACEMENTS = new HashMap<>();
	static
	{
		SKILL_REPLACEMENTS.put(3, 45199); // Power Strike
		SKILL_REPLACEMENTS.put(16, 45200); // Mortal Blow
		SKILL_REPLACEMENTS.put(56, 45201); // Power Shot
		SKILL_REPLACEMENTS.put(29, 45202); // Iron Punch
		SKILL_REPLACEMENTS.put(261, 45204); // Triple Slash
		SKILL_REPLACEMENTS.put(19, 45205); // Double Shot
		SKILL_REPLACEMENTS.put(190, 45206); // Fatal Strike
		SKILL_REPLACEMENTS.put(263, 45207); // Deadly Blow
		SKILL_REPLACEMENTS.put(280, 45208); // Burning Fist
		SKILL_REPLACEMENTS.put(284, 45209); // Hurricane Assault
		SKILL_REPLACEMENTS.put(343, 45210); // Lethal Shot
		SKILL_REPLACEMENTS.put(344, 45211); // Lethal Blow
		SKILL_REPLACEMENTS.put(400, 45212); // Aqua Strike
		SKILL_REPLACEMENTS.put(401, 45213); // Abyss Strike
		SKILL_REPLACEMENTS.put(984, 45215); // Shield Strike
		SKILL_REPLACEMENTS.put(1632, 45216); // Deadly Strike
		SKILL_REPLACEMENTS.put(45187, 45217); // Guard Crush
		SKILL_REPLACEMENTS.put(1230, 45218); // Prominence
		SKILL_REPLACEMENTS.put(1235, 45219); // Hydro Blast
		SKILL_REPLACEMENTS.put(1239, 45220); // Hurricane
		SKILL_REPLACEMENTS.put(1220, 45221); // Blaze
		SKILL_REPLACEMENTS.put(1175, 45222); // Aqua Swirl
		SKILL_REPLACEMENTS.put(1178, 45223); // Twister
		SKILL_REPLACEMENTS.put(1028, 45224); // Might of Heaven
		SKILL_REPLACEMENTS.put(1245, 45225); // Steal Essence
		SKILL_REPLACEMENTS.put(45155, 45227); // Soul Impulse
		SKILL_REPLACEMENTS.put(45161, 45228); // Soul Piercing
		SKILL_REPLACEMENTS.put(45163, 45229); // Soul Spark
		SKILL_REPLACEMENTS.put(45168, 45230); // Twin Shot
		SKILL_REPLACEMENTS.put(1148, 45231); // Death Spike
		SKILL_REPLACEMENTS.put(1031, 45261); // Divine Strike
		SKILL_REPLACEMENTS.put(45241, 45262); // Divine Beam
		SKILL_REPLACEMENTS.put(1090, 45265); // Life Drain
		SKILL_REPLACEMENTS.put(777, 45266); // Demolition Impact
		SKILL_REPLACEMENTS.put(45249, 45267); // Earth Tremor
		SKILL_REPLACEMENTS.put(348, 45268); // Spoil Crush
		SKILL_REPLACEMENTS.put(45303, 45360); // Wipeout
		SKILL_REPLACEMENTS.put(36, 45386); // Vortex
		SKILL_REPLACEMENTS.put(45402, 45397); // Frantic Pace
		SKILL_REPLACEMENTS.put(47011, 47015); // Freezing Wound
		SKILL_REPLACEMENTS.put(47002, 47095); // Dual Blow
		SKILL_REPLACEMENTS.put(47005, 47095); // Triple Blow
		SKILL_REPLACEMENTS.put(47279, 47434); // Knight's Assault
		SKILL_REPLACEMENTS.put(45377, 47435); // Ethereal Strike
		SKILL_REPLACEMENTS.put(45378, 47436); // Flame Explosion
		SKILL_REPLACEMENTS.put(45379, 47437); // Water Explosion
		SKILL_REPLACEMENTS.put(45380, 47438); // Thunder Explosion
		SKILL_REPLACEMENTS.put(45381, 47439); // Void Explosion
		SKILL_REPLACEMENTS.put(45301, 47470); // Punishment
		SKILL_REPLACEMENTS.put(47801, 47891); // Piercing
		SKILL_REPLACEMENTS.put(47802, 47892); // Amazing Piercing
		SKILL_REPLACEMENTS.put(47805, 47893); // Wild Scratch
		SKILL_REPLACEMENTS.put(47806, 47893); // Shadow Scratch
		SKILL_REPLACEMENTS.put(921, 47998); // Spike Thrust
		SKILL_REPLACEMENTS.put(87006, 87018); // Fatal Crush
		SKILL_REPLACEMENTS.put(87301, 87316); // Blow
		SKILL_REPLACEMENTS.put(87310, 87316); // Enhanced Blow
		SKILL_REPLACEMENTS.put(87801, 87831); // Sacral Strike
		SKILL_REPLACEMENTS.put(87701, 87776); // Fire Sphere
		SKILL_REPLACEMENTS.put(87702, 87777); // Ice Sphere
		SKILL_REPLACEMENTS.put(87705, 87778); // Bright Dance
		SKILL_REPLACEMENTS.put(87951, 87831); // Noblesse Sacral Strike
		SKILL_REPLACEMENTS.put(87954, 87834); // Noblesse Purify
	}
	
	private static final int[] TEMPLATES =
	{
		229, // Transcendent Instance Zone
	};
	
	// The training lasts 15 minutes.
	private static final int TRAINING_DURATION = 900;
	
	private static final String START_BUTTON = "<br><br><Button ALIGN=LEFT ICON=\"NORMAL\" action=\"bypass -h Script TimedHunting START_TRAINING\">Start the training</Button>";
	
	// Wave spawn tasks by instance id, so a destroyed instance stops its own task.
	
	private enum Phase
	{
		PHASE_1(0, 300, 60), // 0-5min, specimen at 1min
		PHASE_2(300, 600, 360), // 5-10min, specimen at 6min
		HELLISH_TRAINING(600, 780, 660); // 10-13min, specimen at 11min
		
		private final int _endTime;
		private final int _specimenSpawnTime;
		
		Phase(int startTime, int endTime, int specimenSpawnTime)
		{
			_endTime = endTime;
			_specimenSpawnTime = specimenSpawnTime;
		}
		
		public int getEndTime()
		{
			return _endTime;
		}
		
		public int getSpecimenSpawnTime()
		{
			return _specimenSpawnTime;
		}
		
		public boolean isHellishTraining()
		{
			return this == HELLISH_TRAINING;
		}
		
		public static Phase getPhaseByElapsedTime(long elapsedTimeSeconds)
		{
			if (elapsedTimeSeconds < PHASE_1._endTime)
			{
				return PHASE_1;
			}
			else if (elapsedTimeSeconds < PHASE_2._endTime)
			{
				return PHASE_2;
			}
			else
			{
				return HELLISH_TRAINING;
			}
		}
	}
	
	public TimedHunting()
	{
		super(TEMPLATES);
		addFirstTalkId(KATE, DEEKHIN, BUNCH, AYAN, JOON, PANJI, DEBBIE);
		addKillId(23193, 23194, 23195, 23196, 23197, 23198, 23199, 23200, 23201, 23202, 23203, 23204, 23205, 23206, 23207, 23208, 23209, 23210, 23211, 23212, 23213);
		addInstanceLeaveId(TEMPLATES);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.startsWith("ENTER"))
		{
			final int zoneId = Integer.parseInt(event.split(" ")[1]);
			final TimedHuntingZoneHolder huntingZone = TimedHuntingZoneData.getInstance().getHuntingZone(zoneId);
			if (huntingZone == null)
			{
				return null;
			}
			
			final int instanceId = huntingZone.getInstanceId();
			if (huntingZone.isSoloInstance())
			{
				final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
				if (world != null)
				{
					if (InstanceManager.getInstance().getInstanceTime(player, instanceId) <= System.currentTimeMillis())
					{
						world.destroy();
					}
				}
				
				enterInstance(player, npc, instanceId);
			}
			else
			{
				Instance world = null;
				for (Instance instance : InstanceManager.getInstance().getInstances())
				{
					if (instance.getTemplateId() == instanceId)
					{
						world = instance;
						break;
					}
				}
				
				if (world == null)
				{
					world = InstanceManager.getInstance().createInstance(instanceId, player);
				}
				
				player.teleToLocation(huntingZone.getEnterLocation(), world);
			}
		}
		else if (event.startsWith("START_TRAINING"))
		{
			final Instance world = player.getInstanceWorld();
			if ((world != null) && !world.getParameters().getBoolean("PlayerEntered", false))
			{
				world.setParameter("PlayerEntered", true);
				world.setReenterTime(); // Cooldown applied immediately
				world.setDuration(15); // 15 minutes total
				
				// Determine Transcendent Level based on player level and combat power
				int transcendentLevel = player.getVariables().getInt(PlayerVariables.TRANSCENDENT_STAGE, -1);
				if (transcendentLevel < 0)
				{
					// Level 0 is the mandatory warmup. The combat power recommendation is kept separate until its current retail behavior is confirmed.
					transcendentLevel = 0;
					player.getVariables().set(PlayerVariables.TRANSCENDENT_STAGE, transcendentLevel);
				}
				
				world.setParameter("Stage", transcendentLevel);
				replaceNormalSkills(player);
				
				// Apply zone effect
				final ExChangeClientEffectInfo effectInfo = getRandomEntry(ZONE_EFFECTS);
				sendClientEffectIfChanged(world, player, effectInfo);
				if (isMatchingRace(effectInfo, player.getRace()))
				{
					final Skill raceBlessing = SkillData.getInstance().getSkill(RACE_BLESSING, 1);
					if (raceBlessing != null)
					{
						raceBlessing.applyEffects(player, player);
					}
				}
				
				startInstanceEvents(player);
				
				player.sendPacket(ActionFailed.STATIC_PACKET);
			}
		}
		else if (event.startsWith("FINISH"))
		{
			final Instance world = player.getInstanceWorld();
			if ((world != null) && ArrayUtil.contains(TEMPLATES, world.getTemplateId()))
			{
				world.setReenterTime();
				world.destroy();
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the spawn, cleanup and finish timers of a timed hunting instance.
	 * @param event The name of the timer event.
	 * @param params The {@code StatSet} holding the instance.
	 * @param npc The {@code Npc} bound to the timer.
	 * @param player The {@code Player} bound to the timer.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		final Instance instance = params.getObject("instance", Instance.class);
		if (event.startsWith("SPAWN_TASK_"))
		{
			if (InstanceManager.getInstance().getInstance(instance.getId()) == null)
			{
				cancelSpawnTask(instance);
				return;
			}
			
			final Instance inst = player.getInstanceWorld();
			if ((inst == null) || inst.getParameters().getBoolean("PlayerIsOut", false) || inst.getParameters().getBoolean("InstanceStarted", false))
			{
				return;
			}
			
			int aliveNormalNpcs = 0;
			for (Npc instanceNpc : instance.getNpcs())
			{
				if (instanceNpc.isAttackable() && !instanceNpc.isRaid() && !instanceNpc.isDead() && !instanceNpc.getVariables().getBoolean("IsSpecimen", false))
				{
					aliveNormalNpcs++;
				}
			}
			
			if (aliveNormalNpcs < 24)
			{
				spawnWaveMonsters(player);
			}
		}
		else if (event.startsWith("SPECIMEN_PHASE_1_"))
		{
			if (!instance.getParameters().getBoolean("PlayerIsOut", false))
			{
				spawnSpecimen(player, Phase.PHASE_1);
			}
		}
		else if (event.startsWith("SPECIMEN_PHASE_2_"))
		{
			if (!instance.getParameters().getBoolean("PlayerIsOut", false))
			{
				spawnSpecimen(player, Phase.PHASE_2);
			}
		}
		else if (event.startsWith("SPECIMEN_HELLISH_"))
		{
			if (!instance.getParameters().getBoolean("PlayerIsOut", false))
			{
				spawnSpecimen(player, Phase.HELLISH_TRAINING);
			}
		}
		else if (event.startsWith("HELLISH_UI_"))
		{
			if (!instance.getParameters().getBoolean("PlayerIsOut", false))
			{
				player.sendPacket(new ExShowScreenMessage(NpcStringId.THE_HELLISH_TRAINING_IS_ABOUT_TO_BEGIN_LET_THE_STRONGEST_SURVIVE, ExShowScreenMessage.TOP_CENTER, 5000));
				player.sendPacket(new ExSendUIEvent(player, false, false, Phase.HELLISH_TRAINING.getEndTime() - Phase.PHASE_2.getEndTime(), 0, NpcStringId.UNTIL_THE_END_OF_THE_HELLISH_TRAINING));
				sendClientEffectIfChanged(instance, player, ExChangeClientEffectInfo.TRANSCEDENT_SKY_TOWER);
			}
		}
		else if (event.startsWith("TRAINING_COMPLETE_"))
		{
			cancelSpawnTask(instance);
			
			instance.getParameters().set("InstanceStarted", true);
			
			if (!instance.getParameters().getBoolean("PlayerIsOut", false))
			{
				player.sendPacket(new ExSendUIEvent(player, true, false, 0, 0, NpcStringId.TIME_LEFT));
				
				// Find manager and show exit HTML
				Npc manager = null;
				for (Npc instanceNpc : instance.getNpcs())
				{
					if ((instanceNpc.getId() >= KATE) && (instanceNpc.getId() <= DEBBIE))
					{
						manager = instanceNpc;
						break;
					}
				}
				
				if (manager != null)
				{
					final String content = HtmCache.getInstance().getHtm(player, "data/scripts/instances/TimedHunting/" + manager.getId() + "-finished.html");
					if (content != null)
					{
						final NpcHtmlMessage msg = new NpcHtmlMessage(manager.getObjectId());
						msg.setHtml(content);
						player.sendPacket(msg);
					}
				}
			}
		}
		else if (event.startsWith("FINISH_INSTANCE_"))
		{
			instance.finishInstance();
		}
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = player.getInstanceWorld();
		if (world.getParameters().getBoolean("InstanceStarted", false))
		{
			return npc.getId() + "-finished.html";
		}
		
		// Initialization is now done on START_TRAINING event.
		
		// Apply NPC buffs
		npc.setTarget(player);
		applyNpcBuffs(npc, player);
		
		// Send HTML
		String content = HtmCache.getInstance().getHtm(player, "data/scripts/instances/TimedHunting/" + npc.getId() + ".html");
		content = content.replace("%playerClass%", ClassListData.getInstance().getClass(player.getPlayerClass()).getClassName());
		content = content.replace("%replacedSkill%", getReplacedSkillNames(player));
		
		// The Start button only shows until the training starts.
		content = content.replace("%startButton%", world.getParameters().getBoolean("PlayerEntered", false) ? "" : START_BUTTON);
		
		final NpcHtmlMessage msg = new NpcHtmlMessage(npc.getObjectId());
		msg.setHtml(content);
		player.sendPacket(msg);
		
		return null;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getVariables().getBoolean("IsHellishSpecimen", false))
		{
			final Instance instance = npc.getInstanceWorld();
			if (instance != null)
			{
				// Only progression during Hellish Training
				if (Phase.getPhaseByElapsedTime(getElapsedSeconds(instance)).isHellishTraining())
				{
					final int currentLevel = instance.getParameters().getInt("Stage", 0);
					if (currentLevel < 10)
					{
						killer.getVariables().set(PlayerVariables.TRANSCENDENT_STAGE, currentLevel + 1);
					}
				}
			}
		}
	}
	
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		super.onEnter(player, instance, firstEnter);
		instance.setParameter("PlayerIsOut", false);
		
		if (!firstEnter && instance.getParameters().getBoolean("PlayerEntered", false))
		{
			replaceNormalSkills(player);
			
			// Resend UI timer based on remaining time
			final long elapsedTimeSeconds = getElapsedSeconds(instance);
			if (elapsedTimeSeconds < Phase.PHASE_2.getEndTime())
			{
				player.sendPacket(new ExSendUIEvent(player, false, false, (int) (Phase.PHASE_2.getEndTime() - elapsedTimeSeconds), 0, NpcStringId.TIME_UNTIL_THE_HELLISH_TRAINING));
			}
			else if (elapsedTimeSeconds < Phase.HELLISH_TRAINING.getEndTime())
			{
				player.sendPacket(new ExSendUIEvent(player, false, false, (int) (Phase.HELLISH_TRAINING.getEndTime() - elapsedTimeSeconds), 0, NpcStringId.UNTIL_THE_END_OF_THE_HELLISH_TRAINING));
			}
		}
		else if ((instance.getTemplateId() == 229) && firstEnter)
		{
			addSpawn(getRandom(KATE, DEBBIE), MANAGER_SPAWN_LOCATION, false, 0, false, instance.getId());
		}
	}
	
	@Override
	public void onInstanceLeave(Player player, Instance instance)
	{
		if (instance.getParameters().getBoolean("InstanceStarted", false))
		{
			instance.setParameter("InstanceStarted", false);
		}
		
		player.sendPacket(new ExSendUIEvent(player, true, false, 600, 0, NpcStringId.TIME_LEFT));
		player.sendPacket(new TimedHuntingZoneExit(player.getVariables().getInt(PlayerVariables.LAST_HUNTING_ZONE_ID, 0)));
		
		final EffectList effectList = player.getEffectList();
		effectList.stopSkillEffects(SkillFinishType.REMOVED, BUFF);
		effectList.stopSkillEffects(SkillFinishType.REMOVED, BUFF_FOR_KAMAEL);
		effectList.stopSkillEffects(SkillFinishType.REMOVED, BUFF_FOR_WARG);
		instance.setParameter("PlayerIsOut", true);
		for (Entry<Integer, Integer> entry : SKILL_REPLACEMENTS.entrySet())
		{
			player.removeReplacedSkill(entry.getKey());
		}
	}
	
	private void applyNpcBuffs(Npc npc, Player player)
	{
		if ((player.getRace() == Race.KAMAEL) && !player.isSamurai())
		{
			if (!player.getEffectList().isAffectedBySkill(BUFF_FOR_KAMAEL))
			{
				npc.doCast(new SkillHolder(BUFF_FOR_KAMAEL, 1).getSkill());
			}
		}
		else if (player.isWarg())
		{
			if (!player.getEffectList().isAffectedBySkill(BUFF_FOR_WARG))
			{
				if (player.getEffectList().isAffectedBySkill(WARG_ANCIENT_POWER))
				{
					npc.doCast(new SkillHolder(BUFF_FOR_WARG, 2).getSkill());
				}
				else
				{
					npc.doCast(new SkillHolder(BUFF_FOR_WARG, 1).getSkill());
				}
			}
		}
		else if ((player.isSamurai() || (player.getRace() != Race.KAMAEL)) && !player.getEffectList().isAffectedBySkill(BUFF))
		{
			npc.doCast(new SkillHolder(BUFF, 1).getSkill());
		}
	}
	
	private void replaceNormalSkills(Player player)
	{
		if ((player.getInstanceWorld() == null) || (player.getInstanceWorld().getTemplateId() != 229))
		{
			return;
		}
		
		for (Entry<Integer, Integer> entry : SKILL_REPLACEMENTS.entrySet())
		{
			if (player.getKnownSkill(entry.getKey()) != null)
			{
				player.addReplacedSkill(entry.getKey(), entry.getValue());
			}
		}
	}
	
	private String getReplacedSkillNames(Player player)
	{
		int count = 0;
		final StringBuilder sb = new StringBuilder();
		for (int originalSkillId : player.getReplacedSkills())
		{
			final int transcendentSkillId = player.getReplacementSkill(originalSkillId);
			final Skill knownSkill = player.getKnownSkill(transcendentSkillId);
			if (knownSkill == null)
			{
				continue;
			}
			
			if (count > 0)
			{
				sb.append(", ");
			}
			
			count++;
			sb.append(knownSkill.getName());
		}
		
		if (count > 1)
		{
			sb.append('.');
		}
		
		return sb.toString();
	}
	
	private void startInstanceEvents(Player player)
	{
		final Instance instance = player.getInstanceWorld();
		if (instance.getParameters().getBoolean("EventsStarted", false))
		{
			return;
		}
		
		instance.getParameters().set("EventsStarted", true);
		instance.setReenterTime(); // Lock cooldown immediately when events start
		
		final long remainingTime = Math.max(0, instance.getRemainingTime());
		final StatSet params = new StatSet();
		params.set("instance", instance);
		if (remainingTime > 0)
		{
			// Hellish Training starts when Phase 2 ends and lasts until its own end.
			final long timeUntilHellishMs = Math.max(0, remainingTime - ((TRAINING_DURATION - Phase.PHASE_2.getEndTime()) * 1000L));
			final int hellishDuration = Phase.HELLISH_TRAINING.getEndTime() - Phase.PHASE_2.getEndTime();
			player.sendPacket(new ExSendUIEvent(player, false, false, (int) (timeUntilHellishMs / 1000), 0, NpcStringId.TIME_UNTIL_THE_HELLISH_TRAINING));
			showSkillMessage(player);
			
			// Spawn waves every 10 seconds
			startScriptTimer("SPAWN_TASK_" + instance.getId(), params, 10000, 10000, null, player);
			
			// Schedule specimen spawns for each phase
			startScriptTimer("SPECIMEN_PHASE_1_" + instance.getId(), params, Phase.PHASE_1.getSpecimenSpawnTime() * 1000, null, player);
			
			startScriptTimer("SPECIMEN_PHASE_2_" + instance.getId(), params, Phase.PHASE_2.getSpecimenSpawnTime() * 1000, null, player);
			
			startScriptTimer("SPECIMEN_HELLISH_" + instance.getId(), params, Phase.HELLISH_TRAINING.getSpecimenSpawnTime() * 1000, null, player);
			
			// Schedule Hellish Training UI & Effect changes.
			startScriptTimer("HELLISH_UI_" + instance.getId(), params, timeUntilHellishMs, null, player);
			
			// Schedule Training Complete UI cleanup, cancel spawning, and exit HTML when Hellish Training ends.
			startScriptTimer("TRAINING_COMPLETE_" + instance.getId(), params, timeUntilHellishMs + (hellishDuration * 1000L), null, player);
		}
		
		startScriptTimer("FINISH_INSTANCE_" + instance.getId(), params, remainingTime, null, player);
	}
	
	/**
	 * @param instance the training instance
	 * @return the seconds elapsed since the training started
	 */
	private static long getElapsedSeconds(Instance instance)
	{
		return TRAINING_DURATION - (instance.getRemainingTime() / 1000);
	}
	
	private void cancelSpawnTask(Instance instance)
	{
		cancelScriptTimers("SPAWN_TASK_" + instance.getId());
	}
	
	private void spawnWaveMonsters(Player player)
	{
		final Instance instance = player.getInstanceWorld();
		if (instance == null)
		{
			return;
		}
		
		final int stage = instance.getParameters().getInt("Stage", 0);
		final long elapsedTimeSeconds = getElapsedSeconds(instance);
		final Phase phase = Phase.getPhaseByElapsedTime(elapsedTimeSeconds);
		
		if ((phase == null) || (elapsedTimeSeconds > Phase.HELLISH_TRAINING.getEndTime())) // Do not spawn after Hellish Training ends
		{
			return;
		}
		
		int waveCount = instance.getParameters().getInt("WaveCount", 0) + 1;
		instance.getParameters().set("WaveCount", waveCount);
		
		int waveStage = stage;
		int phaseNum = 1;
		if (phase == Phase.PHASE_2)
		{
			phaseNum = 2;
		}
		else if (phase.isHellishTraining() && (stage < 10))
		{
			// Hellish Training starts the first wave of the next progression level.
			waveStage = stage + 1;
		}
		else if (phase.isHellishTraining())
		{
			// Level 10 has no following stage, so use its dedicated Lava Slayer wave group.
			phaseNum = 3;
		}
		
		// Spawn normal monsters dynamically from the XML group.
		// The level 0 Hellish Training uses a dedicated mixed warmup group, because it precedes the regular progression.
		final String monsterGroupName = (phase.isHellishTraining() && (stage == 0)) ? "stage_0_hellish_monsters" : "stage_" + waveStage + "_phase_" + phaseNum + "_monsters";
		final List<Npc> npcs = instance.spawnGroup(monsterGroupName);
		if (npcs != null)
		{
			for (Npc npc : npcs)
			{
				if (npc.isAttackable())
				{
					setupSpawnedNpc(npc, player);
				}
			}
		}
		
		// Spawn chests (only from wave 3 for Phase 1, or always for Phase 2/Hellish)
		if ((phase != Phase.PHASE_1) || (waveCount >= 3))
		{
			if (getRandom(100) < 15)
			{
				final List<Npc> chests = instance.spawnGroup("stage_" + waveStage + "_phase_" + phaseNum + "_chests");
				if (chests != null)
				{
					for (Npc chest : chests)
					{
						if (chest.isAttackable())
						{
							setupSpawnedNpc(chest, player);
						}
					}
				}
			}
		}
	}
	
	private void spawnSpecimen(Player player, Phase phase)
	{
		final Instance instance = player.getInstanceWorld();
		if (instance == null)
		{
			return;
		}
		
		final int stage = Math.max(0, Math.min(10, instance.getParameters().getInt("Stage", 0)));
		final String groupName = phase.isHellishTraining() ? "stage_" + stage + "_hellish_specimen" : "stage_" + stage + "_phase_" + (phase == Phase.PHASE_1 ? 1 : 2) + "_specimens";
		final List<Npc> specimens = instance.spawnGroup(groupName);
		if (specimens == null)
		{
			return;
		}
		
		for (Npc boss : specimens)
		{
			boss.getVariables().set("IsSpecimen", true);
			boss.getVariables().set("IsHellishSpecimen", phase.isHellishTraining());
			
			setupSpawnedNpc(boss, player);
			showOnScreenMsg(player, NpcStringId.TRANSCENDENT_SPECIMEN_HAS_APPEARED, ExShowScreenMessage.TOP_CENTER, 5000);
		}
	}
	
	private void setupSpawnedNpc(Npc npc, Player player)
	{
		npc.setCurrentHp(npc.getMaxHp());
		npc.setRunning();
		
		final AttackableAI ai = (AttackableAI) npc.getAI();
		ai.setGlobalAggro(0);
		npc.asAttackable().addDamageHate(player, 0, 9999);
		ai.setIntentionAttack(player);
	}
	
	protected void showSkillMessage(Player player)
	{
		final NpcStringId npcStringId;
		switch (player.getPlayerClass())
		{
			case GLADIATOR:
			{
				npcStringId = NpcStringId.GLADIATOR_TRANSCENDENT_SKILL_SLASHING_BLADE;
				break;
			}
			case WARLORD:
			{
				npcStringId = NpcStringId.WARLORD_TRANSCENDENT_SKILL_FATAL_STRIKE;
				break;
			}
			case PALADIN:
			{
				npcStringId = NpcStringId.PALADIN_TRANSCENDENT_SKILL_SHIELD_STRIKE;
				break;
			}
			case DARK_AVENGER:
			{
				npcStringId = NpcStringId.DARK_AVENGER_TRANSCENDENT_SKILL_SHIELD_STRIKE;
				break;
			}
			case TREASURE_HUNTER:
			{
				npcStringId = NpcStringId.TREASURE_HUNTER_TRANSCENDENT_SKILL_DEADLY_BLOW;
				break;
			}
			case HAWKEYE:
			{
				npcStringId = NpcStringId.ARCHER_TRANSCENDENT_SKILL_DOUBLE_SHOT;
				break;
			}
			case SORCERER:
			{
				npcStringId = NpcStringId.SORCERER_TRANSCENDENT_SKILL_PROMINENCE;
				break;
			}
			case NECROMANCER:
			{
				npcStringId = NpcStringId.NECROMANCER_TRANSCENDENT_SKILL_DEATH_SPIKE;
				break;
			}
			case WARLOCK:
			{
				npcStringId = NpcStringId.WARLOCK_TRANSCENDENT_SKILL_BLAZE;
				break;
			}
			case BISHOP:
			{
				npcStringId = NpcStringId.BISHOP_TRANSCENDENT_SKILL_MIGHT_OF_HEAVEN;
				break;
			}
			case PROPHET:
			{
				npcStringId = NpcStringId.PROPHET_TRANSCENDENT_SKILL_MIGHT_OF_HEAVEN;
				break;
			}
			case TEMPLE_KNIGHT:
			{
				npcStringId = NpcStringId.TEMPLE_KNIGHT_TRANSCENDENT_SKILL_AQUA_STRIKE;
				break;
			}
			case SWORDSINGER:
			{
				npcStringId = NpcStringId.SWORDSINGER_TRANSCENDENT_SKILL_GUARD_CRUSH;
				break;
			}
			case PLAINS_WALKER:
			{
				npcStringId = NpcStringId.PLAINS_WALKER_TRANSCENDENT_SKILL_DEADLY_BLOW;
				break;
			}
			case SILVER_RANGER:
			{
				npcStringId = NpcStringId.SILVER_RANGER_TRANSCENDENT_SKILL_DOUBLE_SHOT;
				break;
			}
			case SPELLSINGER:
			{
				npcStringId = NpcStringId.SPELLSINGER_TRANSCENDENT_SKILL_HYDRO_BLAST;
				break;
			}
			case ELEMENTAL_SUMMONER:
			{
				npcStringId = NpcStringId.ELEMENTAL_SUMMONER_TRANSCENDENT_SKILL_ELEMENTAL_DISCHARGE;
				break;
			}
			case ELDER:
			{
				npcStringId = NpcStringId.ELVEN_ELDER_TRANSCENDENT_SKILL_MIGHT_OF_HEAVEN;
				break;
			}
			case SHILLIEN_KNIGHT:
			{
				npcStringId = NpcStringId.SHILLIEN_KNIGHT_TRANSCENDENT_SKILL_ABYSS_STRIKE;
				break;
			}
			case BLADEDANCER:
			{
				npcStringId = NpcStringId.BLADEDANCER_TRANSCENDENT_SKILL_GUARD_CRUSH;
				break;
			}
			case ABYSS_WALKER:
			{
				npcStringId = NpcStringId.ABYSS_WALKER_TRANSCENDENT_SKILL_DEADLY_BLOW;
				break;
			}
			case PHANTOM_RANGER:
			{
				npcStringId = NpcStringId.PHANTOM_RANGER_TRANSCENDENT_SKILL_DOUBLE_SHOT;
				break;
			}
			case SPELLHOWLER:
			{
				npcStringId = NpcStringId.SPELLHOWLER_TRANSCENDENT_SKILL_HURRICANE;
				break;
			}
			case PHANTOM_SUMMONER:
			{
				npcStringId = NpcStringId.PHANTOM_SUMMONER_TRANSCENDENT_SKILL_TWISTER;
				break;
			}
			case SHILLIEN_ELDER:
			{
				npcStringId = NpcStringId.SHILLIEN_ELDER_TRANSCENDENT_SKILL_MIGHT_OF_HEAVEN;
				break;
			}
			case DESTROYER:
			{
				npcStringId = NpcStringId.DESTROYER_TRANSCENDENT_SKILL_FATAL_STRIKE;
				break;
			}
			case TYRANT:
			{
				npcStringId = NpcStringId.TYRANT_TRANSCENDENT_SKILL_HURRICANE_ASSAULT;
				break;
			}
			case OVERLORD:
			{
				npcStringId = NpcStringId.OVERLORD_TRANSCENDENT_SKILLS_FATAL_STRIKE_INFERNO_STRIKE;
				break;
			}
			case WARCRYER:
			{
				npcStringId = NpcStringId.WARCRYER_TRANSCENDENT_SKILLS_FATAL_STRIKE_INFERNO_STRIKE;
				break;
			}
			case BOUNTY_HUNTER:
			{
				npcStringId = NpcStringId.BOUNTY_HUNTER_TRANSCENDENT_SKILL_FATAL_STRIKE;
				break;
			}
			case WARSMITH:
			{
				npcStringId = NpcStringId.WARSMITH_TRANSCENDENT_SKILL_FATAL_STRIKE;
				break;
			}
			case BERSERKER:
			{
				npcStringId = NpcStringId.BERSERKER_TRANSCENDENT_SKILL_SOUL_IMPULSE;
				break;
			}
			case SOUL_RANGER:
			{
				npcStringId = NpcStringId.SOUL_RANGER_TRANSCENDENT_SKILL_TWIN_SHOT;
				break;
			}
			case SOUL_BREAKER:
			{
				npcStringId = NpcStringId.SOUL_BREAKER_TRANSCENDENT_SKILLS_SOUL_PIERCING_SOUL_SPARK;
				break;
			}
			case DUELIST:
			{
				npcStringId = NpcStringId.DUELIST_TRANSCENDENT_SKILLS_SLASHING_BLADE_BLADE_PUNISHMENT_BLADE_PUNISHMENT_SLASH;
				break;
			}
			case DREADNOUGHT:
			{
				npcStringId = NpcStringId.DREADNOUGHT_TRANSCENDENT_SKILLS_FATAL_STRIKE_SPIKE_THRUST;
				break;
			}
			case PHOENIX_KNIGHT:
			{
				npcStringId = NpcStringId.PHOENIX_KNIGHT_TRANSCENDENT_SKILLS_SHIELD_STRIKE_KNIGHT_S_ASSAULT;
				break;
			}
			case HELL_KNIGHT:
			{
				npcStringId = NpcStringId.HELL_KNIGHT_TRANSCENDENT_SKILLS_SHIELD_STRIKE_KNIGHT_S_ASSAULT;
				break;
			}
			case ADVENTURER:
			{
				npcStringId = NpcStringId.ADVENTURER_TRANSCENDENT_SKILLS_LETHAL_BLOW_DARK_BLOW;
				break;
			}
			case SAGITTARIUS:
			{
				npcStringId = NpcStringId.SAGITTARIUS_TRANSCENDENT_SKILLS_DOUBLE_SHOT_LETHAL_SHOT_TRIPLE_SHOT;
				break;
			}
			case ARCHMAGE:
			{
				npcStringId = NpcStringId.ARCHMAGE_TRANSCENDENT_SKILLS_PROMINENCE_FLAME_EXPLOSION;
				break;
			}
			case SOULTAKER:
			{
				npcStringId = NpcStringId.SOULTAKER_TRANSCENDENT_SKILLS_DEATH_SPIKE_VOID_EXPLOSION;
				break;
			}
			case ARCANA_LORD:
			{
				npcStringId = NpcStringId.ARCANA_LORD_TRANSCENDENT_SKILLS_BLAZE_ETHEREAL_STRIKE;
				break;
			}
			case CARDINAL:
			{
				npcStringId = NpcStringId.CARDINAL_TRANSCENDENT_SKILLS_MIGHT_OF_HEAVEN_SHINING_BEAM;
				break;
			}
			case HIEROPHANT:
			{
				npcStringId = NpcStringId.HIEROPHANT_TRANSCENDENT_SKILLS_MIGHT_OF_HEAVEN_DIVINE_BEAM_FATAL_CRUSH;
				break;
			}
			case EVA_TEMPLAR:
			{
				npcStringId = NpcStringId.EVA_S_TEMPLAR_TRANSCENDENT_SKILLS_AQUA_STRIKE_TEMPLAR_S_ASSAULT;
				break;
			}
			case SWORD_MUSE:
			{
				npcStringId = NpcStringId.SWORD_MUSE_TRANSCENDENT_SKILLS_DEADLY_STRIKE_FRANTIC_PACE;
				break;
			}
			case WIND_RIDER:
			{
				npcStringId = NpcStringId.WIND_RIDER_TRANSCENDENT_SKILLS_LETHAL_BLOW_DARK_BLOW;
				break;
			}
			case MOONLIGHT_SENTINEL:
			{
				npcStringId = NpcStringId.MOONLIGHT_SENTINEL_TRANSCENDENT_SKILLS_DOUBLE_SHOT_LETHAL_SHOT_TRIPLE_SHOT;
				break;
			}
			case MYSTIC_MUSE:
			{
				npcStringId = NpcStringId.MYSTIC_MUSE_TRANSCENDENT_SKILLS_HYDRO_BLAST_MYSTIC_EXPLOSION;
				break;
			}
			case ELEMENTAL_MASTER:
			{
				npcStringId = NpcStringId.ELEMENTAL_MASTER_TRANSCENDENT_SKILLS_ELEMENTAL_DISCHARGE_ELEMENTAL_STRIKE;
				break;
			}
			case EVA_SAINT:
			{
				npcStringId = NpcStringId.EVA_S_SAINT_TRANSCENDENT_SKILLS_MIGHT_OF_HEAVEN_DIVINE_BEAM;
				break;
			}
			case SHILLIEN_TEMPLAR:
			{
				npcStringId = NpcStringId.SHILLIEN_TEMPLAR_TRANSCENDENT_SKILLS_ABYSS_STRIKE_TEMPLAR_S_ASSAULT;
				break;
			}
			case SPECTRAL_DANCER:
			{
				npcStringId = NpcStringId.SPECTRAL_DANCER_TRANSCENDENT_SKILLS_DEADLY_STRIKE_FRANTIC_PACE;
				break;
			}
			case GHOST_HUNTER:
			{
				npcStringId = NpcStringId.GHOST_HUNTER_TRANSCENDENT_SKILLS_LETHAL_BLOW_DARK_BLOW;
				break;
			}
			case GHOST_SENTINEL:
			{
				npcStringId = NpcStringId.GHOST_SENTINEL_TRANSCENDENT_SKILLS_DOUBLE_SHOT_LETHAL_SHOT_TRIPLE_SHOT;
				break;
			}
			case STORM_SCREAMER:
			{
				npcStringId = NpcStringId.STORM_SCREAMER_TRANSCENDENT_SKILLS_HURRICANE_THUNDER_EXPLOSION;
				break;
			}
			case SPECTRAL_MASTER:
			{
				npcStringId = NpcStringId.SPECTRAL_MASTER_TRANSCENDENT_SKILLS_TWISTER_ETHEREAL_STRIKE;
				break;
			}
			case SHILLIEN_SAINT:
			{
				npcStringId = NpcStringId.SHILLIEN_SAINT_TRANSCENDENT_SKILLS_MIGHT_OF_HEAVEN_DIVINE_BEAM;
				break;
			}
			case TITAN:
			{
				npcStringId = NpcStringId.TITAN_TRANSCENDENT_SKILLS_FATAL_STRIKE_DEMOLITION_IMPACT;
				break;
			}
			case GRAND_KHAVATARI:
			{
				npcStringId = NpcStringId.GRAND_KHAVATARI_TRANSCENDENT_SKILLS_HURRICANE_ASSAULT_DOUBLE_HURRICANE_ASSAULT_BURNING_ASSAULT;
				break;
			}
			case DOMINATOR:
			{
				npcStringId = NpcStringId.DOMINATOR_TRANSCENDENT_SKILLS_FATAL_STRIKE_INFERNO_STRIKE_BLOODY_STRIKE;
				break;
			}
			case DOOMCRYER:
			{
				npcStringId = NpcStringId.DOOMCRYER_TRANSCENDENT_SKILLS_FATAL_STRIKE_INFERNO_STRIKE_BLOODY_STRIKE;
				break;
			}
			case FORTUNE_SEEKER:
			{
				npcStringId = NpcStringId.FORTUNE_SEEKER_TRANSCENDENT_SKILLS_FATAL_STRIKE_SPOIL_CRUSH;
				break;
			}
			case MAESTRO:
			{
				npcStringId = NpcStringId.MAESTRO_TRANSCENDENT_SKILLS_FATAL_STRIKE_EARTH_TREMOR_HERO_S_ATTACK;
				break;
			}
			case DOOMBRINGER:
			{
				npcStringId = NpcStringId.DOOMBRINGER_TRANSCENDENT_SKILLS_SOUL_IMPULSE_SOUL_SMASH;
				break;
			}
			case TRICKSTER:
			{
				npcStringId = NpcStringId.TRICKSTER_TRANSCENDENT_SKILLS_TWIN_SHOT_MULTISHOT;
				break;
			}
			case SOUL_HOUND:
			{
				npcStringId = NpcStringId.SOUL_HOUND_TRANSCENDENT_SKILLS_SOUL_PIERCING_SOUL_SPARK;
				break;
			}
			case DEATH_MESSENGER_HUMAN:
			case DEATH_MESSENGER_ELF:
			case DEATH_MESSENGER_DARK_ELF:
			{
				npcStringId = NpcStringId.DEATH_MESSENGER_TRANSCENDENT_SKILLS_WIPEOUT_PUNISHMENT;
				break;
			}
			case DEATH_KIGHT_HUMAN:
			case DEATH_KIGHT_ELF:
			case DEATH_KIGHT_DARK_ELF:
			{
				npcStringId = NpcStringId.DEATH_KNIGHT_TRANSCENDENT_SKILLS_WIPEOUT_PUNISHMENT;
				break;
			}
			case WIND_SNIPER:
			{
				npcStringId = NpcStringId.WIND_SNIPER_TRANSCENDENT_SKILLS_DUAL_BLOW_FREEZING_WOUND;
				break;
			}
			case STORM_BLASTER:
			{
				npcStringId = NpcStringId.STORM_BLASTER_TRANSCENDENT_SKILLS_TRIPLE_BLOW_FREEZING_WOUND_GREATER_WIND_SHOT;
				break;
			}
			case DRAGOON:
			{
				npcStringId = NpcStringId.DRAGOON_TRANSCENDENT_SKILLS_PIERCING_WILD_SCRATCH;
				break;
			}
			case VANGUARD_RIDER:
			{
				npcStringId = NpcStringId.VANGUARD_RIDER_TRANSCENDENT_SKILLS_AMAZING_PIERCING_SHADOW_SCRATCH;
				break;
			}
			case ASSASSIN_FEMALE_2:
			case ASSASSIN_MALE_2:
			{
				npcStringId = NpcStringId.ASSASSIN_TRANSCENDENT_SKILLS_BLOW_RELENTLESS_ATTACK;
				break;
			}
			case ASSASSIN_FEMALE_3:
			case ASSASSIN_MALE_3:
			{
				npcStringId = NpcStringId.ASSASSIN_TRANSCENDENT_SKILLS_BLOW_RELENTLESS_ATTACK_2;
				break;
			}
			case ELEMENT_WEAVER_2:
			{
				npcStringId = NpcStringId.ELEMENT_WEAVER_TRANSCENDENT_SKILLS_FIRE_SPHERE_ICE_SPHERE;
				break;
			}
			case ELEMENT_WEAVER_3:
			{
				npcStringId = NpcStringId.ELEMENT_WEAVER_TRANSCENDENT_SKILLS_FIRE_SPHERE_ICE_SPHERE_2;
				break;
			}
			case DIVINE_TEMPLAR_2:
			{
				npcStringId = NpcStringId.DIVINE_TEMPLAR_TRANSCENDENT_SKILLS_SACRAL_STRIKE_PURIFY;
				break;
			}
			case DIVINE_TEMPLAR_3:
			{
				npcStringId = NpcStringId.DIVINE_TEMPLAR_TRANSCENDENT_SKILLS_SACRAL_STRIKE_PURIFY_2;
				break;
			}
			case WARG_2:
			{
				npcStringId = NpcStringId.WARG_TRANSCENDENT_SKILLS_DOUBLE_CLAW_STRIKE_TENACIOUS_CLAWS_VORTEX_OF_CLAWS_CLAW_SWEEP_LUNAR_INSANITY_ENORMOUS_WOLF_IMMINENT_PIERCING_ARTFUL_DISARM;
				break;
			}
			case WARG_3:
			{
				npcStringId = NpcStringId.WARG_TRANSCENDENT_SKILLS_DOUBLE_CLAW_STRIKE_TENACIOUS_CLAWS_VORTEX_OF_CLAWS_CLAW_SWEEP_LUNAR_INSANITY_ENORMOUS_WOLF_IMMINENT_PIERCING_ARTFUL_DISARM_2;
				break;
			}
			case BLOOD_ROSE_2:
			{
				npcStringId = NpcStringId.BLOOD_ROSE_TRANSCENDENT_SKILLS_ROSE_ATTACK_BLEEDING_ROSE_ATTACK;
				break;
			}
			case BLOOD_ROSE_3:
			{
				npcStringId = NpcStringId.BLOOD_ROSE_TRANSCENDENT_SKILLS_ROSE_ATTACK_BLEEDING_ROSE_ATTACK_2;
				break;
			}
			case RONIN:
			{
				npcStringId = NpcStringId.SAMURAI_TRANSCENDENT_SKILLS_SINGLE_FLASH_PURSUIT_MANEUVER;
				break;
			}
			case SAMURAI:
			{
				npcStringId = NpcStringId.SAMURAI_TRANSCENDENT_SKILLS_SINGLE_FLASH_PURSUIT_MANEUVER_2;
				break;
			}
			default:
			{
				npcStringId = null;
				break;
			}
		}
		
		if (npcStringId != null)
		{
			showOnScreenMsg(player, npcStringId, ExShowScreenMessage.TOP_CENTER, 5000);
		}
	}
	
	/**
	 * Sends a client effect only when it differs from the effect currently stored for the instance. Re-sending the same effect during Hellish Training can leave the client screen in a corrupted state.
	 * @param instance the active transcendent instance
	 * @param player the player receiving the effect
	 * @param effect the effect to apply
	 */
	private void sendClientEffectIfChanged(Instance instance, Player player, ExChangeClientEffectInfo effect)
	{
		final int effectValue = ZONE_EFFECT_VALUES.getOrDefault(effect, 1);
		if (instance.getParameters().getInt(CLIENT_EFFECT_PARAMETER, 0) != effectValue)
		{
			instance.setParameter(CLIENT_EFFECT_PARAMETER, effectValue);
			player.sendPacket(effect);
		}
	}
	
	private boolean isMatchingRace(ExChangeClientEffectInfo effect, Race race)
	{
		if (effect == ExChangeClientEffectInfo.TRANSCEDENT_GIRAN)
		{
			return race == Race.HUMAN;
		}
		else if (effect == ExChangeClientEffectInfo.TRANSCEDENT_ORC)
		{
			return race == Race.ORC;
		}
		else if (effect == ExChangeClientEffectInfo.TRANSCEDENT_DWARF)
		{
			return race == Race.DWARF;
		}
		else if (effect == ExChangeClientEffectInfo.TRANSCEDENT_DARK_ELF)
		{
			return race == Race.DARK_ELF;
		}
		else if (effect == ExChangeClientEffectInfo.TRANSCEDENT_ELF)
		{
			return race == Race.ELF;
		}
		else if (effect == ExChangeClientEffectInfo.TRANSCEDENT_ERTHEIA)
		{
			return race == Race.SYLPH;
		}
		else if (effect == ExChangeClientEffectInfo.TRANSCEDENT_HIGH_ELF)
		{
			return race == Race.HIGH_ELF;
		}
		else if (effect == ExChangeClientEffectInfo.TRANSCEDENT_GRACIA_AIRSTRIP)
		{
			return race == Race.KAMAEL;
		}
		
		return false;
	}
	
	public static void main(String[] args)
	{
		new TimedHunting();
	}
}
