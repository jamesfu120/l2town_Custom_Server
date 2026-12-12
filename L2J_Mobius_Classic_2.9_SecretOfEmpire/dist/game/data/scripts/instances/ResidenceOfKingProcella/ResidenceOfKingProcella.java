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
package instances.ResidenceOfKingProcella;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the logic for the {@code ResidenceOfKingProcella} instance.<br>
 * It manages script events and interactions within this specific zone.
 * @author RobikBobik, Mobius
 * @NOTE: Retail like working
 * @TODO: Rewrite code to modern style.
 */
public class ResidenceOfKingProcella extends InstanceScript
{
	// NPCs
	private static final int WIRI = 34048;
	private static final int PROCELLA = 29107;
	private static final int PROCELLA_GUARDIAN_1 = 29112;
	private static final int PROCELLA_GUARDIAN_2 = 29113;
	private static final int PROCELLA_GUARDIAN_3 = 29114;
	private static final int PROCELLA_STORM = 29115;
	
	// Skills
	private static final SkillHolder HURRICANE_SUMMON = new SkillHolder(50042, 1); // When spawn Minion
	private static final int HURRICANE_BOLT = 50043;
	private static final SkillHolder HURRICANE_BOLT_LV_1 = new SkillHolder(50043, 1); // When player in Radius + para
	// Misc
	private static final int TEMPLATE_ID = 197;
	private static final int STORM_MAX_COUNT = 16; // TODO: Max is limit ?
	
	/**
	 * Initializes the {@code ResidenceOfKingProcella} instance script.<br>
	 * This constructor sets up the required NPCs and kill IDs for the instance.<br>
	 * It also registers the starting NPC and the entry template.
	 */
	public ResidenceOfKingProcella()
	{
		super(TEMPLATE_ID);
		addStartNpc(WIRI);
		addKillId(PROCELLA, PROCELLA_GUARDIAN_1, PROCELLA_GUARDIAN_2, PROCELLA_GUARDIAN_3);
		addInstanceEnterId(TEMPLATE_ID);
	}
	
	/**
	 * Handles various script events for the Residence of King Procella instance.<br>
	 * It manages spawning minions, storms, and NPC behaviors based on specific triggers.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} involved in the current event.
	 * @param player The {@code Player} who triggered or is affected by the event.
	 * @return Always returns {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("ENTER".equals(event))
		{
			enterInstance(player, npc, TEMPLATE_ID);
			final Instance world = player.getInstanceWorld();
			if (world != null)
			{
				final Npc procella = addSpawn(PROCELLA, 212862, 179828, -15489, 49151, false, 0, true, player.getInstanceId());
				startScriptTimer("SPAWN_MINION", 300000 + getRandom(-15000, 15000), procella, player);
				startScriptTimer("SPAWN_STORM", 5000, procella, player);
				world.setParameter("stormCount", 0);
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timer events for the Residence of King Procella instance.<br>
	 * It manages spawning minions, storms, and NPC behaviors based on the instance timers.
	 * @param event The name of the timer event to process.
	 * @param npc The {@code Npc} involved in the current event.
	 * @param player The {@code Player} who is affected by the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SPAWN_MINION":
			{
				final Instance world = npc.getInstanceWorld();
				if ((world != null) && (npc.getId() == PROCELLA))
				{
					world.setParameter("minion1", addSpawn(PROCELLA_GUARDIAN_1, 212663, 179421, -15486, 31011, true, 0, true, npc.getInstanceId()));
					world.setParameter("minion2", addSpawn(PROCELLA_GUARDIAN_2, 213258, 179822, -15486, 12001, true, 0, true, npc.getInstanceId()));
					world.setParameter("minion3", addSpawn(PROCELLA_GUARDIAN_3, 212558, 179974, -15486, 12311, true, 0, true, npc.getInstanceId()));
					final Npc procella = world.getNpc(PROCELLA);
					startScriptTimer("HIDE_PROCELLA", 1000, procella);
				}
				break;
			}
			case "SPAWN_STORM":
			{
				final Instance world = npc.getInstanceWorld();
				if ((world != null) && (world.getParameters().getInt("stormCount", 0) < STORM_MAX_COUNT))
				{
					final Npc procella = world.getNpc(PROCELLA);
					procella.doCast(HURRICANE_SUMMON.getSkill());
					final Npc procellaStorm = addSpawn(PROCELLA_STORM, procella.getX() + getRandom(-500, 500), procella.getY() + getRandom(-500, 500), procella.getZ(), 31011, true, 0, true, npc.getInstanceId());
					procellaStorm.setRandomWalking(true);
					world.getParameters().increaseInt("stormCount", 1);
					startScriptTimer("SPAWN_STORM", 60000, procella);
					startScriptTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, procellaStorm, player); // All time checking
				}
				break;
			}
			case "HIDE_PROCELLA":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					final Npc procella = world.getNpc(PROCELLA);
					if (procella.isInvisible())
					{
						procella.setInvisible(false);
					}
					else
					{
						procella.setInvisible(true);
						startScriptTimer("SPAWN_MINION", 300000 + getRandom(-15000, 15000), procella, player);
					}
				}
				break;
			}
			case "CHECK_CHAR_INSIDE_RADIUS_NPC":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					final Player plr = world.getPlayers().stream().findAny().orElse(null);
					if ((plr != null) && (plr.isInsideRadius3D(npc, 100)))
					{
						npc.abortAttack();
						npc.abortCast();
						npc.setTarget(plr);
						if (plr.getAffectedSkillLevel(HURRICANE_BOLT) == 1)
						{
							npc.abortCast();
							startScriptTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, npc, player); // All time checking
						}
						else
						{
							if (SkillCaster.checkUseConditions(npc, HURRICANE_BOLT_LV_1.getSkill()))
							{
								npc.doCast(HURRICANE_BOLT_LV_1.getSkill());
							}
						}
						
						startScriptTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, npc, player); // All time checking
					}
					else
					{
						startScriptTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, npc, player); // All time checking
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method checks if the target is specific bosses or minions.<br>
	 * It manages quest timers and instance completion based on the kill result.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the killed entity was a summoned unit.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		if (npc.getId() == PROCELLA)
		{
			cancelScriptTimer("SPAWN_MINION", npc, player);
			cancelScriptTimer("SPAWN_STORM", npc, player);
			cancelScriptTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", npc, player);
			world.finishInstance();
		}
		else if (world.getParameters().getObject("minion1", Npc.class).isDead() && world.getParameters().getObject("minion2", Npc.class).isDead() && world.getParameters().getObject("minion3", Npc.class).isDead())
		{
			startScriptTimer("HIDE_PROCELLA", 1000, world.getNpc(PROCELLA));
		}
	}
	
	/**
	 * This method serves as the entry point for the application.<br>
	 * It initializes a new instance of {@code ResidenceOfKingProcella}.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ResidenceOfKingProcella();
	}
}
