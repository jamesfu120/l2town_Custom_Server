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
package ai.others.BalthusKnights.Helper.Herphah;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

import quests.Q10555_ChargeAtAntharas.Q10555_ChargeAtAntharas;

/**
 * This class handles the artificial intelligence for the {@code Herphah} NPC.<br>
 * It defines the behaviors and actions performed by this specific entity within the game world.
 * @author Kazumi
 */
public final class Herphah extends Script
{
	// NPCs
	private static final int HERPHAH = 34367;
	
	// Monsters
	private static final int ANTHARAS_TRANSFORM = 24088;
	
	// Skills
	private static final SkillHolder PowerBomberSkill = new SkillHolder(32133, 1);
	private static final SkillHolder HurricaneStormSkill = new SkillHolder(32134, 1);
	
	// Misc
	private static final int p_CheckFirstInterval = 1000;
	private static final int p_CheckInterval = 3000;
	
	/**
	 * Initializes the {@code Herphah} script.<br>
	 * Registers the required spawn and talk IDs for this NPC.
	 */
	public Herphah()
	{
		addSpawnId(HERPHAH);
		addFirstTalkId(HERPHAH);
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		switch (event)
		{
			case "CHECK_ANTHARAS":
			{
				final Instance instance = npc.getInstanceWorld();
				if (instance != null)
				{
					if (!npc.isDead() && !npc.isDecayed())
					{
						if (Rnd.get(1000) <= 333)
						{
							final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
							npc.setTarget(antharas_trans);
							if (Rnd.get(1000) <= 333)
							{
								addSkillCastDesire(npc, npc.getTarget(), PowerBomberSkill, 20000);
							}
							else
							{
								addSkillCastDesire(npc, npc.getTarget(), HurricaneStormSkill, 20000);
							}
						}
						else
						{
							final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
							addAttackDesire(npc, antharas_trans);
						}
					}
				}
				break;
			}
			case "FINISH_INSTANCE":
			{
				final Player questPlayer = params.getObject("player", Player.class);
				final Instance instance = npc.getInstanceWorld();
				takeItems(questPlayer, 48194, 1); // Antharas Shaper
				takeItems(questPlayer, 48195, 1); // Antharas Slasher
				takeItems(questPlayer, 48196, 1); // Antharas Thrower
				takeItems(questPlayer, 48197, 1); // Antharas Buster
				takeItems(questPlayer, 48198, 1); // Antharas Cutter
				takeItems(questPlayer, 48199, 1); // Antharas Stormer
				takeItems(questPlayer, 48200, 1); // Antharas Fighter
				takeItems(questPlayer, 48201, 1); // Antharas Dualsword
				instance.finishInstance(0);
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPC IDs.<br>
	 * It sets properties like invulnerability and target selection.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case HERPHAH:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
					startScriptTimer("CHECK_ANTHARAS", p_CheckFirstInterval, p_CheckInterval, npc);
					npc.setRandomWalking(false);
					npc.setTarget(antharas_trans);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the dialogue when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method checks if the player is currently in a specific instance status.<br>
	 * It also updates quest progress and schedules item removal if the correct quest is active.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return The name of the HTML file to display as dialogue, or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		final Instance instance = npc.getInstanceWorld();
		
		if (instance.getStatus() == 5)
		{
			htmltext = "herphah_friend001.htm";
			final QuestState qs = player.getQuestState(Q10555_ChargeAtAntharas.class.getSimpleName());
			if ((qs != null) && qs.isStarted())
			{
				qs.setCond(16, false);
				final StatSet params = new StatSet();
				params.set("player", player);
				startScriptTimer("FINISH_INSTANCE", params, 5000L, npc); // Five seconds before the instance finishes.
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code Herphah} class.<br>
	 * It initializes a new instance of the {@code Herphah} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Herphah();
	}
}
