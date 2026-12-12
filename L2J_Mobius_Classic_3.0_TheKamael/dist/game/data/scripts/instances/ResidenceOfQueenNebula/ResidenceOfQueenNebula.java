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
package instances.ResidenceOfQueenNebula;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalVisualEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the script logic for the {@code ResidenceOfQueenNebula} instance.<br>
 * It manages the progression and events occurring within this specific dungeon area.
 * @author RobikBobik
 * @NOTE: Retail like working
 * @TODO: Rewrite code to modern style.
 * @TODO: The less Nebula's HP, the more damage she deals.
 */
public class ResidenceOfQueenNebula extends InstanceScript
{
	// NPCs
	private static final int IRIS = 34046;
	private static final int NEBULA = 29106;
	private static final int WATER_SLIME = 29111;
	
	// Skills
	private static final int AQUA_RAGE = 50036;
	private static final SkillHolder AQUA_RAGE_1 = new SkillHolder(AQUA_RAGE, 1);
	private static final SkillHolder AQUA_RAGE_2 = new SkillHolder(AQUA_RAGE, 2);
	private static final SkillHolder AQUA_RAGE_3 = new SkillHolder(AQUA_RAGE, 3);
	private static final SkillHolder AQUA_RAGE_4 = new SkillHolder(AQUA_RAGE, 4);
	private static final SkillHolder AQUA_RAGE_5 = new SkillHolder(AQUA_RAGE, 5);
	private static final SkillHolder AQUA_SUMMON = new SkillHolder(50037, 1);
	
	// Misc
	private static final int TEMPLATE_ID = 196;
	
	/**
	 * Initializes the {@code ResidenceOfQueenNebula} instance script.<br>
	 * This constructor sets up the required NPCs and spawn rules.<br>
	 * It registers the starting NPC and defines kill conditions.
	 */
	public ResidenceOfQueenNebula()
	{
		super(TEMPLATE_ID);
		addStartNpc(IRIS);
		addKillId(NEBULA, WATER_SLIME);
		addAttackId(NEBULA);
		addSpawnId(NEBULA);
		addInstanceLeaveId(TEMPLATE_ID);
	}
	
	/**
	 * Handles specific events within the instance script.<br>
	 * It enters the player into the instance.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 * @return Always returns {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("ENTER".equals(event))
		{
			enterInstance(player, npc, TEMPLATE_ID);
		}
		
		return null;
	}
	
	/**
	 * Handles specific timer events within the instance script.<br>
	 * It manages NPC actions, player effects, and quest timers based on the timer type.
	 * @param event The name of the timer event to process.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} involved in the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SPAWN_WATER_SLIME":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					final Player plr = world.getPlayers().stream().findAny().orElse(null);
					if (plr != null)
					{
						startScriptTimer("CAST_AQUA_RAGE", 60000 + getRandom(-15000, 15000), npc, plr);
					}
					
					if (npc.getId() == NEBULA)
					{
						npc.doCast(AQUA_SUMMON.getSkill());
						for (int i = 0; i < getRandom(4, 6); i++)
						{
							addSpawn(npc, WATER_SLIME, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading(), true, -1, true, npc.getInstanceId());
							startScriptTimer("SPAWN_WATER_SLIME", 300000, npc);
						}
					}
				}
				break;
			}
			case "PLAYER_PARA":
			{
				if (player.getAffectedSkillLevel(AQUA_RAGE) == 5)
				{
					player.getEffectList().startAbnormalVisualEffect(AbnormalVisualEffect.FROZEN_PILLAR);
					player.setImmobilized(true);
					startScriptTimer("PLAYER_UNPARA", 5000, npc, player);
				}
				break;
			}
			case "PLAYER_UNPARA":
			{
				player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, AQUA_RAGE_5.getSkill());
				player.getEffectList().stopAbnormalVisualEffect(AbnormalVisualEffect.FROZEN_PILLAR);
				player.setImmobilized(false);
				break;
			}
			case "CAST_AQUA_RAGE":
			{
				startScriptTimer("CAST_AQUA_RAGE", 5000, npc, player);
				if ((player.isInsideRadius3D(npc, 1000)))
				{
					final int affectedSkillLevel = player.getAffectedSkillLevel(AQUA_RAGE);
					switch (affectedSkillLevel)
					{
						case 1:
						{
							if (SkillCaster.checkUseConditions(npc, AQUA_RAGE_2.getSkill()))
							{
								npc.doCast(AQUA_RAGE_2.getSkill());
							}
							break;
						}
						case 2:
						{
							if (SkillCaster.checkUseConditions(npc, AQUA_RAGE_3.getSkill()))
							{
								npc.doCast(AQUA_RAGE_3.getSkill());
							}
							break;
						}
						case 3:
						{
							if (SkillCaster.checkUseConditions(npc, AQUA_RAGE_4.getSkill()))
							{
								npc.doCast(AQUA_RAGE_4.getSkill());
							}
							break;
						}
						case 4:
						{
							if (SkillCaster.checkUseConditions(npc, AQUA_RAGE_5.getSkill()))
							{
								npc.doCast(AQUA_RAGE_5.getSkill());
								startScriptTimer("PLAYER_PARA", 100, npc, player);
							}
							break;
						}
						case 5:
						{
							npc.abortCast();
							break;
						}
						default:
						{
							if (SkillCaster.checkUseConditions(npc, AQUA_RAGE_1.getSkill()))
							{
								npc.doCast(AQUA_RAGE_1.getSkill());
							}
							break;
						}
					}
				}
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It starts a quest timer for the specific NPC.<br>
	 * The timer duration is set to 300000 milliseconds.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("SPAWN_WATER_SLIME", 300000, npc);
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method manages quest timers and special effects based on the NPC type.<br>
	 * It also handles specific skill behavior for water slimes.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who killed the entity.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		switch (npc.getId())
		{
			case NEBULA:
			{
				cancelScriptTimer("CAST_AQUA_RAGE", npc, player);
				cancelScriptTimer("SPAWN_WATER_SLIME", npc, player);
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					world.finishInstance();
				}
				break;
			}
			case WATER_SLIME:
			{
				switch (player.getAffectedSkillLevel(AQUA_RAGE))
				{
					case 1:
					{
						if (getRandom(100) < 50)
						{
							player.stopSkillEffects(AQUA_RAGE_1.getSkill());
						}
						break;
					}
					case 2:
					{
						if (getRandom(100) < 50)
						{
							player.stopSkillEffects(AQUA_RAGE_2.getSkill());
							final Skill skill = SkillData.getInstance().getSkill(AQUA_RAGE, 1);
							skill.applyEffects(player, player);
						}
						break;
					}
					case 3:
					{
						if (getRandom(100) < 50)
						{
							player.stopSkillEffects(AQUA_RAGE_3.getSkill());
							final Skill skill = SkillData.getInstance().getSkill(AQUA_RAGE, 2);
							skill.applyEffects(player, player);
						}
						break;
					}
					case 4:
					{
						if (getRandom(100) < 50)
						{
							player.stopSkillEffects(AQUA_RAGE_4.getSkill());
							final Skill skill = SkillData.getInstance().getSkill(AQUA_RAGE, 3);
							skill.applyEffects(player, player);
						}
						break;
					}
				}
				break;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code ResidenceOfQueenNebula} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new ResidenceOfQueenNebula();
	}
}
