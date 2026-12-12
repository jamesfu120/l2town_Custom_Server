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
package ai.others.BalthusKnights.Helper.TartiFriend;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.util.StatSet;

import instances.BalthusKnights.AntharasNest;
import quests.Q10555_ChargeAtAntharas.Q10555_ChargeAtAntharas;

/**
 * This class handles the artificial intelligence for the {@code TartiFriend} NPC.<br>
 * It manages behaviors and interactions for this specific entity within the game world.
 * @author Kazumi
 */
public final class TartiFriend extends Script
{
	// NPCs
	private static final int TARTI_FRIEND = 34365;
	
	// Monster
	// private static final int HATCHLING = 24089;
	private static final int GEM_DRAGON_ANTHARAS = 24091;
	private static final int ANTHARAS = 24087;
	private static final int ANTHARAS_TRANSFORM = 24088;
	
	// Skills
	private static final SkillHolder HydroAttackSkill = new SkillHolder(32131, 1);
	// private static final SkillHolder AirRushSkill = new SkillHolder(32132, 1);
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_CheckFirstAntharasInterval = 18000;
	private static final int p_CheckAntharasInterval = 3000;
	private static final int p_CheckFirstTransInterval = 13000;
	private static final int p_CheckTransInterval = 3000;
	private static final int p_TalkInterval = 15000;
	private static boolean _firstAttacked;
	private static boolean _firstAntharasTalk;
	
	/**
	 * Initializes the {@code TartiFriend} script.<br>
	 * Registers the required IDs for talking, spawning, and killing events.
	 */
	public TartiFriend()
	{
		addFirstTalkId(TARTI_FRIEND);
		addSpawnId(TARTI_FRIEND, ANTHARAS, ANTHARAS_TRANSFORM);
		addKillId(GEM_DRAGON_ANTHARAS);
	}
	
	/**
	 * Handles the dialogue when a player speaks to the NPC for the first time.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} instance that is being interacted with.
	 * @param player The {@code Player} instance who initiated the conversation.
	 * @return A {@code String} containing the path to the dialogue HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "tarti_friend_tu001.htm";
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific behaviors and timers based on the NPC ID.<br>
	 * It handles logic for both the Tarti Friend and Antharas entities.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case TARTI_FRIEND:
			{
				// Three seconds after spawn before the Tarti friend starts its timers.
				startScriptTimer("TARTI_SETUP", 3000, npc);
				break;
			}
			case ANTHARAS:
			{
				final Npc tarti = instance.getNpc(TARTI_FRIEND);
				cancelScriptTimer("p_CheckTimer", tarti);
				startScriptTimer("p_CheckAntharasTimer", p_CheckFirstAntharasInterval, tarti);
				break;
			}
			case ANTHARAS_TRANSFORM:
			{
				final Npc tarti = instance.getNpc(TARTI_FRIEND);
				cancelScriptTimer("p_CheckAntharasTimer", tarti);
				startScriptTimer("p_CheckTransTimer", p_CheckFirstTransInterval, tarti);
				break;
			}
		}
	}
	
	/**
	 * Handles periodic timer events for the NPC. <br>
	 * It manages movement logic, dialogue triggers, and combat behaviors based on specific event strings.
	 * @param event The name of the timer event to process.
	 * @param npc The {@code Npc} instance that triggered the timer.
	 * @param player The {@code Player} instance involved in the interaction, if any.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		Instance instance = npc.getInstanceWorld();
		if ((instance != null) && event.equals("p_CheckTimer"))
		{
			synchronized (npc)
			{
				final boolean isDead = npc.isDead();
				final boolean isDecayed = npc.isDecayed();
				if (!isDead && !isDecayed)
				{
					startScriptTimer("p_CheckTimer", p_CheckInterval, npc);
					final StatSet npcVars = npc.getVariables();
					final Player target = npcVars.getObject("PLAYER_OBJECT", Player.class);
					if (target != null)
					{
						final double distance = npc.calculateDistance2D(target);
						if (distance > 200)
						{
							final Location loc = new Location(target.getX(), target.getY(), target.getZ() + 50);
							final Location randLoc = new Location(loc.getX() + getRandom(-10, 50), loc.getY() + getRandom(-100, 100), loc.getZ());
							if (distance > 800)
							{
								npc.teleToLocation(loc);
							}
							else
							{
								npc.setRunning();
							}
							
							addMoveToDesire(npc, randLoc, 23);
						}
					}
				}
			}
		}
		else if ((instance != null) && event.equals("p_TalkTimer"))
		{
			synchronized (npc)
			{
				final boolean isDead = npc.isDead();
				final boolean isDecayed = npc.isDecayed();
				if (!isDead && !isDecayed)
				{
					startScriptTimer("p_TalkTimer", p_TalkInterval, npc);
					switch (instance.getTemplateId())
					{
						case 269:
						{
							switch (Rnd.get(3))
							{
								case 1:
								{
									instance.broadcastPacket(new PlaySound(3, "Npcdialog1.tarti_ep50_battle_1", 0, 0, 0, 0, 0));
									npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WHO_LL_BE_SURPRISED_THE_MOST_IF_WE_BECOME_THE_BALTHUS_KNIGHTS);
									break;
								}
								case 2:
								{
									instance.broadcastPacket(new PlaySound(3, "Npcdialog1.tarti_ep50_battle_2", 0, 0, 0, 0, 0));
									npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.AS_IF_ANYONE_WOULD_BE_SCARED_OF_A_HATCHLING);
									break;
								}
								case 3:
								{
									instance.broadcastPacket(new PlaySound(3, "Npcdialog1.tarti_ep50_battle_3", 0, 0, 0, 0, 0));
									npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.ANTHARAS_IS_MINE_I_WON_T_LET_ANYONE_ELSE_TAKE_HIM_NOT_EVEN_YOU);
									break;
								}
							}
							break;
						}
						case 270:
						{
							switch (Rnd.get(2))
							{
								case 1:
								{
									instance.broadcastPacket(new PlaySound(3, "Npcdialog1.tarti_ep50_battle_4", 0, 0, 0, 0, 0));
									npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.IT_LOOKS_JUST_LIKE_THE_HATCHLING_WE_SAW_BEFORE_DOESN_T_IT);
									break;
								}
								case 2:
								{
									instance.broadcastPacket(new PlaySound(3, "Npcdialog1.tarti_ep50_battle_5", 0, 0, 0, 0, 0));
									npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THEY_WOULDN_T_GO_TO_ANTHARAS_WITHOUT_US_WOULD_THEY);
									break;
								}
							}
							break;
						}
					}
				}
			}
		}
		else if ((instance != null) && event.equals("p_CheckAntharasTimer"))
		{
			synchronized (npc)
			{
				final boolean isDead = npc.isDead();
				final boolean isDecayed = npc.isDecayed();
				if (!isDead && !isDecayed)
				{
					startScriptTimer("p_CheckAntharasTimer", p_CheckAntharasInterval, npc);
					final Npc antharas = instance.getNpc(ANTHARAS);
					if (antharas != null)
					{
						npc.setTarget(antharas);
						npc.setRunning();
						addMoveToDesire(npc, npc.getTarget().getLocation(), 23);
						addSkillCastDesire(npc, antharas, HydroAttackSkill, 10000);
					}
				}
			}
		}
		else if ((instance != null) && event.equals("p_CheckTransTimer"))
		{
			synchronized (npc)
			{
				final boolean isDead = npc.isDead();
				final boolean isDecayed = npc.isDecayed();
				if (!isDead && !isDecayed)
				{
					startScriptTimer("p_CheckTransTimer", p_CheckTransInterval, npc);
					if (_firstAntharasTalk)
					{
						instance.broadcastPacket(new PlaySound(3, "Npcdialog1.tarti_ep50_battle_7", 0, 0, 0, 0, 0));
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_DIDN_T_KNOW_THAT_ANTHARAS_COULD_POLYMORPH);
						_firstAntharasTalk = false;
					}
					
					final Npc antharas_trans = instance.getNpc(ANTHARAS_TRANSFORM);
					if (antharas_trans != null)
					{
						npc.setTarget(antharas_trans);
						npc.setRunning();
						addMoveToDesire(npc, npc.getTarget().getLocation(), 23);
						addSkillCastDesire(npc, antharas_trans, HydroAttackSkill, 10000);
					}
				}
			}
		}
		else if ((instance != null) && event.equals("TARTI_SETUP"))
		{
			final StatSet npcVars = npc.getVariables();
			npc.setInvul(true);
			_firstAttacked = true;
			final int templateId = instance.getTemplateId();
			if (templateId == 271)
			{
				_firstAntharasTalk = true;
			}
			
			startScriptTimer("p_CheckTimer", p_CheckInterval, npc);
			if ((templateId == 269) || (templateId == 270))
			{
				startScriptTimer("p_TalkTimer", p_TalkInterval, npc);
			}
			
			final Player firstPlayer = instance.getFirstPlayer();
			if (firstPlayer != null)
			{
				npcVars.set("PLAYER_OBJECT", firstPlayer);
			}
		}
	}
	
	/**
	 * Handles logic when a creature receives damage.<br>
	 * This method checks if the attacker is a {@code Player}.<br>
	 * It triggers specific behaviors for the Tarti friend based on the instance template ID.
	 * @param event The {@code OnCreatureDamageReceived} event containing target and attacker details.
	 */
	public void onCreatureDamageReceived(OnCreatureDamageReceived event)
	{
		final Npc npc = event.getTarget().asNpc();
		final Instance instance = npc.getInstanceWorld();
		final Npc tarti = instance.getNpc(TARTI_FRIEND);
		
		if (event.getAttacker().isPlayer())
		{
			switch (instance.getTemplateId())
			{
				case 269:
				case 270:
				{
					if (tarti != null)
					{
						tarti.setTarget(npc);
						tarti.setRunning();
						addMoveToDesire(tarti, tarti.getTarget().getLocation(), 23);
						addSkillCastDesire(tarti, npc, HydroAttackSkill, 10000);
						break;
					}
					break;
				}
				case 271:
				{
					if ((tarti != null) && (!instance.isStatus(3)))
					{
						tarti.setTarget(npc);
						tarti.setRunning();
						final WorldObject tartiTarget = tarti.getTarget();
						if (tartiTarget != null)
						{
							addMoveToDesire(tarti, tartiTarget.getLocation(), 23);
						}
						
						addSkillCastDesire(tarti, npc, HydroAttackSkill, 10000);
						if (_firstAttacked)
						{
							instance.broadcastPacket(new PlaySound(3, "Npcdialog1.tarti_ep50_battle_6", 0, 0, 0, 0, 0));
							npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_LL_PROTECT_YOU);
							_firstAttacked = false;
						}
						break;
					}
					break;
				}
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed.<br>
	 * This method checks if the killed entity was a specific boss and updates quest states.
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
				if ((instance != null) && (!_firstAttacked))
				{
					_firstAttacked = true;
				}
			}
		}
	}
	
	/**
	 * This method serves as the entry point for the {@code TartiFriend} class.<br>
	 * It initializes a new instance of the {@code TartiFriend} script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new TartiFriend();
	}
}
