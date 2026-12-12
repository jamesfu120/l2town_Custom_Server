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
package ai.others.BalthusKnights.Helper.StigMachFriend;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureAttacked;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.util.StatSet;

import instances.BalthusKnights.AntharasNest;
import quests.Q10555_ChargeAtAntharas.Q10555_ChargeAtAntharas;

/**
 * This class handles the artificial intelligence for the {@code StigMachFriend} NPC.<br>
 * It manages behaviors and interactions for this specific entity within the game world.
 * @author Kazumi
 */
public final class StigMachFriend extends Script
{
	// NPCs
	private static final int STIG_MACH_FRIEND = 34366;
	
	// Monsters
	private static final int GEM_DRAGON_ANTHARAS = 24091;
	private static final int ANTHARAS = 24087;
	private static final int ANTHARAS_TRANSFORM = 24088;
	
	// Skills
	private static final SkillHolder ChainHydraSkill = new SkillHolder(32135, 1);
	private static final SkillHolder GustBladeSkill = new SkillHolder(32136, 1);
	
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_CheckTransInterval = 3000;
	private static final int p_CheckFirstTransInterval = 1000;
	private static boolean _firstAttacked;
	
	/**
	 * Initializes the {@code StigMachFriend} script.<br>
	 * This method registers all necessary IDs for spawning and interactions.<br>
	 * It sets up listeners for kills and creature attacks.
	 */
	public StigMachFriend()
	{
		addSpawnId(STIG_MACH_FRIEND, ANTHARAS, ANTHARAS_TRANSFORM);
		addFirstTalkId(STIG_MACH_FRIEND);
		addKillId(GEM_DRAGON_ANTHARAS);
		setCreatureAttackedId(this::onCreatureAttacked, STIG_MACH_FRIEND);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific behaviors based on the NPC ID.<br>
	 * It handles logic for both the friend and the boss entities.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case STIG_MACH_FRIEND:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					_firstAttacked = true;
					npc.setInvul(true);
				}
				break;
			}
			case ANTHARAS:
			{
				final Npc stig = instance.getNpc(STIG_MACH_FRIEND);
				if (!stig.isInCombat() || (stig.getTarget() == null))
				{
					// Eighteen seconds before Stig attacks Antharas.
					final StatSet params = new StatSet();
					params.set("antharas", npc);
					startScriptTimer("STIG_ATTACK", params, 18000L, stig);
				}
				break;
			}
			case ANTHARAS_TRANSFORM:
			{
				final Npc stig = instance.getNpc(STIG_MACH_FRIEND);
				cancelScriptTimersOf(stig);
				startScriptTimer("p_CheckTransTimer", p_CheckFirstTransInterval, stig);
				break;
			}
		}
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to an {@code Npc} for the first time.<br>
	 * It checks the current phase of the {@code Player}.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A string containing the name of the HTML dialogue file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		if (player.getVariables().getInt(PlayerVariables.BALTHUS_PHASE, 1) == 2)
		{
			htmltext = "stig_friend001.htm";
		}
		else
		{
			htmltext = "stig_friend002.htm";
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic when a creature is attacked.<br>
	 * This method updates the NPC target and triggers specific dialogue or sounds.<br>
	 * It checks if the current instance status is active before executing actions.
	 * @param event The {@code OnCreatureAttacked} event containing attacker and target details.
	 */
	public void onCreatureAttacked(OnCreatureAttacked event)
	{
		final Npc npc = event.getTarget().asNpc();
		final Creature attacker = event.getAttacker();
		final Instance instance = npc.getInstanceWorld();
		
		if (instance.getStatus() == 1)
		{
			npc.setTarget(attacker);
			addAttackDesire(npc, attacker);
			if (_firstAttacked)
			{
				_firstAttacked = false;
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_WON_T_LET_SOME_GEM_DRAGON_DEFEAT_ME);
				switch (Rnd.get(2))
				{
					case 1:
					{
						instance.broadcastPacket(new PlaySound(3, "Npcdialog1.stig_ep50_battle_1", 0, 0, 0, 0, 0));
						break;
					}
					default:
					{
						instance.broadcastPacket(new PlaySound(3, "Npcdialog1.stig_ep50_battle_2", 0, 0, 0, 0, 0));
						break;
					}
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It checks if the target was a specific boss and updates quest progress for the killer.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates whether the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getId() == GEM_DRAGON_ANTHARAS)
		{
			final QuestState qs = killer.getQuestState(Q10555_ChargeAtAntharas.class.getSimpleName());
			if ((qs != null) && qs.isCond(2))
			{
				final Quest instance = ScriptManager.getInstance().getScript(AntharasNest.class.getSimpleName());
				if (instance != null)
				{
					_firstAttacked = true;
				}
			}
		}
	}
	
	/**
	 * Handles periodic timer events for the NPC.<br>
	 * This method checks specific event strings to trigger AI behaviors.<br>
	 * It manages target selection and skill desires based on random chances.
	 * @param event The name of the timer event being processed.
	 * @param params The {@code StatSet} carrying the timer parameters.
	 * @param npc The {@code Npc} instance that triggered the timer.
	 * @param player The {@code Player} associated with the NPC action.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		Instance instance = npc.getInstanceWorld();
		if ((instance != null) && event.equals("p_CheckTimer"))
		{
			synchronized (npc)
			{
				if (!npc.isDead() && !npc.isDecayed())
				{
					startScriptTimer("p_CheckTimer", p_CheckInterval, npc);
					if (Rnd.get(1000) <= 333)
					{
						final Npc antharas = instance.getNpc(ANTHARAS);
						npc.setTarget(antharas);
						if (Rnd.get(1000) <= 333)
						{
							addSkillCastDesire(npc, npc.getTarget(), ChainHydraSkill, 20000);
						}
						else
						{
							addSkillCastDesire(npc, npc.getTarget(), GustBladeSkill, 20000);
						}
					}
					else
					{
						final Npc antharas = instance.getNpc(ANTHARAS);
						addAttackDesire(npc, antharas);
					}
				}
			}
		}
		else if ((instance != null) && event.equals("p_CheckTransTimer"))
		{
			synchronized (npc)
			{
				if (!npc.isDead() && !npc.isDecayed())
				{
					startScriptTimer("p_CheckTransTimer", p_CheckTransInterval, npc);
					if (Rnd.get(1000) <= 333)
					{
						final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
						npc.setTarget(antharas_trans);
						if (Rnd.get(1000) <= 333)
						{
							addSkillCastDesire(npc, npc.getTarget(), ChainHydraSkill, 20000);
						}
						else
						{
							addSkillCastDesire(npc, npc.getTarget(), GustBladeSkill, 20000);
						}
					}
					else
					{
						final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
						addAttackDesire(npc, antharas_trans);
					}
				}
			}
		}
		else if (event.equals("STIG_ATTACK"))
		{
			final Npc antharas = params.getObject("antharas", Npc.class);
			startScriptTimer("p_CheckTimer", p_CheckInterval, npc);
			npc.setRandomWalking(false);
			npc.setTarget(antharas);
			npc.setRunning();
			addAttackDesire(npc, antharas);
		}
	}
	
	/**
	 * This is the entry point for the {@code StigMachFriend} script.<br>
	 * It initializes a new instance of the class.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new StigMachFriend();
	}
}
