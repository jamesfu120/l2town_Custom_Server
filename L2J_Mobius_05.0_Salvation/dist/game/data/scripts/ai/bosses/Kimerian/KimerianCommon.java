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
package ai.bosses.Kimerian;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the common logic for the {@code Kimerian} instance zone.<br>
 * It manages shared behaviors and scripts used across different boss encounters.
 * @author St3eT, Gladicek
 */
public class KimerianCommon extends InstanceScript
{
	// NPCs
	private static final int KIMERIAN = 25745;
	private static final int KIMERIAN_GHOST = 25746;
	private static final int KIMERIAN_DEAD = 25747;
	private static final int NOETI_KASHERON = 32896;
	private static final int NOETI_KASHERON_ENTRANCE = 33098;
	private static final int NOETI_KASHERON_LEAVE = 33131;
	private static final int NEOMI_KASHERON = 32914;
	private static final int FAIRY_REBEL = 32913;
	private static final int INVISIBLE_NPC = 33137;
	private static final int KIMERIAN_HOLLOW = 25745;
	private static final int KIMERIAN_HOLLOW_2 = 25746;
	private static final int FAIRY_WARRIOR = 25735;
	private static final int SATYR_WITCH = 25740;
	private static final int FAIRY_ROGUE = 25736;
	
	// Skills
	private static final SkillHolder INVUL_SKILL = new SkillHolder(14190, 1);
	
	// Items
	private static final int GLIMMER = 17374;
	private static final int FLUTE = 17378; // Fairy's Leaf Flute
	
	// Misc
	private static final NpcStringId[] KIMERIAN_MSG =
	{
		NpcStringId.THEY_ARE_ROOKIE_REBELLIONS,
		NpcStringId.RESISTANCE_UNDERLINGS,
		NpcStringId.TREASON_IS_PUNISHABLE_BY_DEATH,
		NpcStringId.WHO_DO_YOU_THINK_YOU_ARE_TO_TRY_MY_AUTHORITY,
	};
	private static final int TEMPLATE_ID = 161;
	
	/**
	 * Initializes the {@code KimerianCommon} instance script.<br>
	 * This constructor sets up the starting NPCs and their associated interactions.<br>
	 * It also registers spawn locations and combat behaviors for various creatures.
	 */
	public KimerianCommon()
	{
		super(TEMPLATE_ID);
		addStartNpc(NOETI_KASHERON);
		addTalkId(NOETI_KASHERON, NOETI_KASHERON_ENTRANCE);
		addFirstTalkId(NOETI_KASHERON_ENTRANCE, NOETI_KASHERON_LEAVE);
		addSpawnId(FAIRY_REBEL, NEOMI_KASHERON);
		addAttackId(KIMERIAN);
		addKillId(KIMERIAN_GHOST, KIMERIAN);
		addCreatureSeeId(FAIRY_REBEL, NEOMI_KASHERON, INVISIBLE_NPC, KIMERIAN);
		setCreatureKillId(this::onCreatureKill, FAIRY_REBEL, NEOMI_KASHERON);
	}
	
	/**
	 * Handles specific timed events for NPCs within the instance.<br>
	 * This method manages helper behavior and invulnerability states.
	 * @param event The name of the timer event to process.
	 * @param params The parameters of the timer.
	 * @param npc The {@code Npc} entity that triggered the timer.
	 * @param player The {@code Player} associated with the instance or action.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (event)
			{
				case "HELPER_TIME_ACTION":
				{
					final Player pc = npc.getVariables().getObject("PC_INSTANCE", Player.class);
					if (pc != null)
					{
						final double distance = npc.calculateDistance2D(pc);
						if (distance > 1000)
						{
							npc.teleToLocation(new Location(pc.getX() + getRandom(-100, 100), pc.getY() + getRandom(-100, 100), pc.getZ() + 50));
						}
						else if (!npc.isAttackingNow() && (distance > 250))
						{
							npc.setRunning();
							addMoveToDesire(npc, new Location(pc.getX() + getRandom(-100, 100), pc.getY() + getRandom(-100, 100), pc.getZ() + 50), 23);
						}
						else if (!npc.isInCombat() || !npc.isAttackingNow() || (npc.getTarget() == null))
						{
							final WorldObject target = pc.getTarget();
							if (target != null)
							{
								final Creature monster = target.asCreature();
								if ((monster != null) && monster.isMonster() && pc.isInCombat())
								{
									addAttackDesire(npc, monster);
								}
							}
						}
					}
					else
					{
						cancelScriptTimersOf(npc);
					}
					break;
				}
				case "KIMERIAN_INVUL_END":
				{
					if (npc.getVariables().getBoolean("INVUL_CAN_BE_CANCELLED", true))
					{
						npc.getVariables().set("INVUL_CAN_BE_CANCELLED", false);
						npc.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, INVUL_SKILL.getSkillId());
						npc.disableCoreAI(false);
						npc.setTargetable(true);
						addAttackPlayerDesire(npc, player, 23);
					}
					break;
				}
				case "KIMERIAN_INVUL_START":
				{
					addSkillCastDesire(npc, npc, INVUL_SKILL, 23);
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.FOOLISH_INSIGNIFICANT_CREATURES_HOW_DARE_YOU_CHALLENGE_ME);
					break;
				}
				case "KIMERIAN_VISIBLE":
				{
					npc.setInvisible(false);
					break;
				}
				case "KIMERIAN_CHAT_1":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_WILL_COME_BACK_ALIVE_WITH_ROTTING_AURA);
					break;
				}
				case "KIMERIAN_RUN":
				{
					npc.setRunning();
					addMoveToDesire(npc, params.getObject("loc", Location.class), 23);
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HA_HA_HA_HA);
					break;
				}
				case "KIMERIAN_SPAWN_DEFKA":
				{
					npc.deleteMe();
					final Npc killed = params.getObject("npc", Npc.class);
					final Npc noeti = addSpawn(NOETI_KASHERON_LEAVE, killed.getX(), killed.getY(), killed.getZ(), 0, false, 0, false, instance.getId());
					startScriptTimer("NOETI_SAY2", 3000, noeti);
					break;
				}
				case "NOETI_SAY2":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.UNFORTUNATELY_THEY_RAN_AWAY);
					break;
				}
				case "KIMERIAN_HOLLOW_SAY_2":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, params.getObject("message", NpcStringId.class));
					break;
				}
				case "KIMERIAN_HOLLOW_DELETE":
				{
					npc.deleteMe();
					break;
				}
			}
		}
	}
	
	/**
	 * Handles specific events for the Kimerian instance.<br>
	 * This method processes actions like giving flutes or entering the instance.<br>
	 * It returns HTML text if a dialogue is triggered.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} triggering the event.
	 * @param player The {@code Player} involved in the interaction.
	 * @return The HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (event)
			{
				case "giveFlute":
				{
					if (npc.getVariables().getBoolean("CAN_SPAWN_SUPPORT", true))
					{
						if (hasQuestItems(player, FLUTE))
						{
							final int playerX = player.getX();
							final int playerY = player.getY();
							final int playerZ = player.getZ();
							final int instanceId = instance.getId();
							if (player.isInCategory(CategoryType.SIXTH_EOLH_GROUP))
							{
								addSpawn(FAIRY_REBEL, playerX + 60, playerY, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX - 60, playerY, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX, playerY + 60, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX, playerY - 60, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX + 120, playerY, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX - 120, playerY, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX, playerY + 120, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX, playerY - 120, playerZ, 0, false, 0, false, instanceId);
								takeItems(player, FLUTE, 1);
								npc.getVariables().set("CAN_SPAWN_SUPPORT", false);
							}
							else
							{
								addSpawn(FAIRY_REBEL, playerX + 60, playerY, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX - 60, playerY, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX, playerY + 60, playerZ, 0, false, 0, false, instanceId);
								addSpawn(FAIRY_REBEL, playerX, playerY - 60, playerZ, 0, false, 0, false, instanceId);
								takeItems(player, FLUTE, 1);
								npc.getVariables().set("CAN_SPAWN_SUPPORT", false);
							}
						}
						else
						{
							htmltext = "33098-02.html";
						}
					}
					else
					{
						htmltext = "33098-03.html";
					}
					break;
				}
				case "zdrhamCus":
				{
					instance.destroy();
					break;
				}
			}
		}
		else if (instance == null)
		{
			if (event.equals("enterInstance"))
			{
				enterInstance(player, npc, TEMPLATE_ID);
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic when an {@code Npc} attacks a {@code Player}.<br>
	 * This method checks if specific conditions are met to trigger special boss behaviors.<br>
	 * It can modify the NPC state and spawn additional entities.
	 * @param npc The {@code Npc} performing the attack.
	 * @param player The {@code Player} being attacked.
	 * @param damage The amount of damage dealt in the attack.
	 * @param isSummon Whether the attack was performed by a summoned entity.
	 */
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance) && (npc.getId() == KIMERIAN) && (npc.getCurrentHpPercent() <= 50) && npc.getVariables().getBoolean("CAN_ACTIVATE_INVUL", true))
		{
			npc.getVariables().set("CAN_ACTIVATE_INVUL", false);
			npc.setTargetable(false);
			npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.PHANTOM_IMAGE);
			startScriptTimer("KIMERIAN_INVUL_END", 60000, npc, player, true);
			
			for (int i = 0; i < 5; i++)
			{
				final Npc ghost = addSpawn(KIMERIAN_GHOST, npc.getX(), npc.getY(), npc.getZ(), LocationUtil.calculateHeadingFrom(npc, player), false, 0, false, instance.getId());
				addAttackPlayerDesire(ghost, player, 23);
			}
			
			npc.disableCoreAI(true);
			npc.breakAttack();
			npc.breakCast();
			npc.asAttackable().clearAggroList();
			
			startScriptTimer("KIMERIAN_INVUL_START", 6000, npc);
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method updates instance parameters and triggers specific events based on the NPC ID.<br>
	 * It manages special behaviors for {@code KIMERIAN_GHOST} and {@code KIMERIAN} entities.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Whether the killing action was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (npc.getId())
			{
				case KIMERIAN_GHOST:
				{
					final int killedCount = instance.getParameters().getInt("GHOST_KILLED_COUNT", 0) + 1;
					instance.getParameters().set("GHOST_KILLED_COUNT", killedCount);
					
					if (killedCount >= 5)
					{
						onTimerEvent("KIMERIAN_INVUL_END", null, npc, killer);
					}
					break;
				}
				case KIMERIAN:
				{
					instance.finishInstance(5);
					final Npc kimerian = addSpawn(KIMERIAN_DEAD, npc.getX(), npc.getY(), npc.getZ(), 0, false, 0, false, instance.getId());
					kimerian.setInvisible(true);
					playSound(killer, "RM01_S");
					startScriptTimer("KIMERIAN_VISIBLE", 4000, kimerian);
					startScriptTimer("KIMERIAN_CHAT_1", 5000, kimerian);
					final StatSet runParams = new StatSet();
					runParams.set("loc", LocationUtil.getRandomLocation(kimerian, 500, 500));
					startScriptTimer("KIMERIAN_RUN", runParams, 6000, kimerian);
					final StatSet spawnParams = new StatSet();
					spawnParams.set("npc", npc);
					startScriptTimer("KIMERIAN_SPAWN_DEFKA", spawnParams, 7000, kimerian);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles logic when a creature dies.<br>
	 * This method checks if the death occurs within an instance zone.<br>
	 * If it is in an instance, all timers for that {@code Npc} are cancelled.
	 * @param event The {@code OnCreatureDeath} event containing the target creature.
	 */
	public void onCreatureKill(OnCreatureDeath event)
	{
		final Npc npc = event.getTarget().asNpc();
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			cancelScriptTimersOf(npc);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the NPC is inside a valid instance zone.<br>
	 * Specific NPCs are set to a running state upon spawning.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (npc.getId())
			{
				case FAIRY_REBEL:
				case NEOMI_KASHERON:
				{
					npc.setRunning();
					break;
				}
			}
		}
	}
	
	/**
	 * Handles the dialogue for an {@code Npc} when a {@code Player} talks to it for the first time.<br>
	 * This method checks specific NPC IDs to provide rewards or return HTML text.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return The name of the HTML file to display, or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		switch (npc.getId())
		{
			case NOETI_KASHERON_ENTRANCE:
			{
				if (npc.getVariables().getBoolean("CAN_GET_GLIMMER", true))
				{
					giveItems(player, GLIMMER, 10);
					npc.getVariables().set("CAN_GET_GLIMMER", false);
				}
				
				htmltext = "33098-01.html";
				break;
			}
			case NOETI_KASHERON_LEAVE:
			{
				htmltext = " 33131-01.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles logic when an {@code Npc} detects a {@code Creature}.<br>
	 * This method triggers specific behaviors based on the {@code Npc} ID.<br>
	 * It can spawn entities or start combat sequences depending on instance conditions.
	 * @param npc The {@code Npc} that sees the creature.
	 * @param creature The {@code Creature} that was seen by the NPC.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		final StatSet npcParams = npc.getParameters();
		final StatSet npcVars = npc.getVariables();
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			switch (npc.getId())
			{
				case FAIRY_REBEL:
				case NEOMI_KASHERON:
				{
					if (creature.isPlayer() && (npcVars.getObject("PC_INSTANCE", Player.class) == null))
					{
						npcVars.set("PC_INSTANCE", creature.asPlayer());
						startScriptTimer("HELPER_TIME_ACTION", 2000, npc, true);
					}
					break;
				}
				case INVISIBLE_NPC:
				{
					final int hollow = npcParams.getInt("hollow", -1);
					final int trap = npcParams.getInt("trap", -1);
					
					if (creature.isPlayer() && npc.isScriptValue(0))
					{
						if (hollow == 1)
						{
							spawnHollow(npc, creature.asPlayer(), true);
						}
						else
						{
							switch (trap)
							{
								case 1:
								{
									spawnHollow(npc, creature.asPlayer(), false);
									final int npcX = npc.getX();
									final int npcY = npc.getY();
									final int npcZ = npc.getZ();
									final int instanceId = instance.getId();
									addSpawn(FAIRY_WARRIOR, npcX + 80, npcY, npcZ, 0, false, 0, false, instanceId);
									addSpawn(FAIRY_WARRIOR, npcX, npcY + 80, npcZ, 0, false, 0, false, instanceId);
									addSpawn(SATYR_WITCH, npcX + 50, npcY + 50, npcZ, 0, false, 0, false, instanceId);
									break;
								}
								case 2:
								{
									spawnHollow(npc, creature.asPlayer(), false);
									final int npcX = npc.getX();
									final int npcY = npc.getY();
									final int npcZ = npc.getZ();
									final int instanceId = instance.getId();
									addSpawn(SATYR_WITCH, npcX + 80, npcY, npcZ, 0, false, 0, false, instanceId);
									addSpawn(SATYR_WITCH, npcX, npcY + 80, npcZ, 0, false, 0, false, instanceId);
									addSpawn(FAIRY_ROGUE, npcX + 50, npcY + 50, npcZ, 0, false, 0, false, instanceId);
									break;
								}
								case 3:
								{
									spawnHollow(npc, creature.asPlayer(), false);
									final int npcX = npc.getX();
									final int npcY = npc.getY();
									final int npcZ = npc.getZ();
									final int instanceId = instance.getId();
									addSpawn(FAIRY_WARRIOR, npcX + 80, npcY, npcZ, 0, false, 0, false, instanceId);
									addSpawn(SATYR_WITCH, npcX, npcY + 80, npcZ, 0, false, 0, false, instanceId);
									addSpawn(FAIRY_ROGUE, npcX + 50, npcY + 50, npcZ, 0, false, 0, false, instanceId);
									break;
								}
							}
						}
					}
					break;
				}
				case KIMERIAN:
				{
					if (creature.isPlayer() && npcVars.getBoolean("FIGHT_CAN_START", true))
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(KIMERIAN_MSG));
						addAttackPlayerDesire(npc, creature.asPlayer(), 23);
						npcVars.set("FIGHT_CAN_START", false);
					}
					break;
				}
			}
		}
	}
	
	/**
	 * Spawns a specific Hollow NPC based on the provided boolean flag.<br>
	 * This method handles spawning logic, dialogue, and timers for the Kimerian instance.
	 * @param npc The source {@code Npc} used to determine spawn coordinates.
	 * @param player The {@code Player} used to calculate the heading of the new spawn.
	 * @param isHollow A boolean that determines which type of Hollow NPC to spawn.
	 */
	private void spawnHollow(Npc npc, Player player, boolean isHollow)
	{
		final Instance instance = npc.getInstanceWorld();
		
		if (isInInstance(instance))
		{
			if (isHollow)
			{
				final Npc kimerian = addSpawn(KIMERIAN_HOLLOW, npc.getX(), npc.getY(), npc.getZ(), LocationUtil.calculateHeadingFrom(npc, player), false, 0, false, instance.getId());
				kimerian.setTargetable(false);
				kimerian.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HOW_RIDICULOUS_YOU_THINK_YOU_CAN_FIND_ME);
				final StatSet params = new StatSet();
				params.set("message", NpcStringId.THEN_TRY_HA_HA_HA);
				startScriptTimer("KIMERIAN_HOLLOW_SAY_2", params, 3000, kimerian);
				startScriptTimer("KIMERIAN_HOLLOW_DELETE", 6000, kimerian);
			}
			else
			{
				final Npc kimerian = addSpawn(KIMERIAN_HOLLOW_2, npc.getX(), npc.getY(), npc.getZ(), LocationUtil.calculateHeadingFrom(npc, player), false, 0, false, instance.getId());
				kimerian.setTargetable(false);
				kimerian.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_RE_STILL_TRYING);
				final StatSet params = new StatSet();
				params.set("message", NpcStringId.HA_HA_HA_HA);
				startScriptTimer("KIMERIAN_HOLLOW_SAY_2", params, 3000, kimerian);
				startScriptTimer("KIMERIAN_HOLLOW_DELETE", 6000, kimerian);
			}
			
			npc.setScriptValue(1);
		}
	}
	
	/**
	 * This is the main entry point for the {@code KimerianCommon} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new KimerianCommon();
	}
}
