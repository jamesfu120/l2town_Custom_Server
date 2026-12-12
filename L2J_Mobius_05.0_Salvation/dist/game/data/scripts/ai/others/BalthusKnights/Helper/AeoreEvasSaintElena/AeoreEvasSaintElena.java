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
package ai.others.BalthusKnights.Helper.AeoreEvasSaintElena;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the artificial intelligence for the {@code AeoreEvaSaintElena} NPC.<br>
 * It defines the behaviors and actions performed by this specific entity within the game world.
 * @author Kazumi
 */
public final class AeoreEvasSaintElena extends Script
{
	// NPCs
	private static final int ELENA = 34379;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder SalvationSkill = new SkillHolder(32181, 1);
	private static final SkillHolder BrilliantHealSkill = new SkillHolder(32150, 1);
	private static final SkillHolder BrilliantRechargeSkill = new SkillHolder(32151, 1);
	
	// Misc
	private static final int p_CheckInterval = 1000;
	private static final int p_TalkInterval = 15000;
	private static final int p_HpCheckInterval = 1000;
	private static final int p_FirstHPCheckInterval = 4000;
	
	/**
	 * Initializes the {@code AeoreEvasSaintElena} script.<br>
	 * This constructor registers the required NPC IDs and talk IDs.<br>
	 * It sets up the behavior for both visible and invisible entities.
	 */
	public AeoreEvasSaintElena()
	{
		addSpawnId(ELENA, INVISIBLE_NPC);
		addFirstTalkId(ELENA);
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "CHECK":
			{
				final Instance instance = npc.getInstanceWorld();
				if ((instance != null) && (instance.getStatus() < 4))
				{
					if (!npc.isDead() && !npc.isDecayed())
					{
						startScriptTimer("CHECK", p_CheckInterval, npc);
						final Player c_ai0 = npc.getVariables().getObject("PLAYER_OBJECT", Player.class);
						if (c_ai0 != null)
						{
							final double distance = npc.calculateDistance2D(c_ai0);
							if (distance > 300)
							{
								final Location loc = new Location(c_ai0.getX(), c_ai0.getY(), c_ai0.getZ() + 50);
								final Location randLoc = new Location(loc.getX() + getRandom(-100, 100), loc.getY() + getRandom(-100, 100), loc.getZ());
								if (distance > 600)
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
				break;
			}
			case "HP_CHECK":
			{
				final Instance instance = npc.getInstanceWorld();
				if ((instance != null) && (instance.getStatus() < 4))
				{
					if (!npc.isDead() && !npc.isDecayed())
					{
						startScriptTimer("HP_CHECK", p_HpCheckInterval, npc);
						final Player c_ai0 = npc.getVariables().getObject("PLAYER_OBJECT", Player.class);
						if ((c_ai0 != null) && !c_ai0.isDead() && (c_ai0.getCurrentHpPercent() < 80))
						{
							npc.setTarget(c_ai0);
							addSkillCastDesire(npc, npc.getTarget(), BrilliantHealSkill, 100000);
						}
						else if ((c_ai0 != null) && !c_ai0.isDead() && (c_ai0.getCurrentMpPercent() < 40))
						{
							npc.setTarget(c_ai0);
							addSkillCastDesire(npc, npc.getTarget(), BrilliantRechargeSkill, 100000);
						}
					}
				}
				break;
			}
			case "TALK":
			{
				final Instance instance = npc.getInstanceWorld();
				if ((instance != null) && (instance.getStatus() < 4))
				{
					if (!npc.isDead() && !npc.isDecayed())
					{
						startScriptTimer("TALK", p_TalkInterval, npc);
						switch (Rnd.get(1, 4))
						{
							case 1:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elena_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WE_VE_GOT_TO_STAY_ALIVE_UNTIL_THE_VERY_END);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elena_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HEY_YOU_WON_T_BE_HEALED_IF_YOU_STRAY_TOO_FAR_AWAY);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elena_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_CHOICE_YOU_MAKE_AT_THE_MOST_CRITICAL_MOMENT_WILL_DECIDE_EVERYONE_S_FATE);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elena_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DARN_IT_WHAT_IS_THAT_NOW_I_WASN_T_TOLD_ABOUT_THIS);
								break;
							}
						}
					}
				}
				break;
			}
			case "SALVATION":
			{
				npc.setTarget(npc.getVariables().getObject("PLAYER_OBJECT", Player.class));
				addSkillCastDesire(npc, npc.getTarget(), SalvationSkill, 100000);
				// npc.say(1717915); // Everyone's life depends on the decisions you make in battle.
				break;
			}
			case "DECAY":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPC IDs.<br>
	 * It sets up tasks and properties based on the current instance and player class.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		final StatSet npcVars = npc.getVariables();
		
		switch (npc.getId())
		{
			case ELENA:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					npc.setRandomWalking(false);
					npc.setRunning();
					startScriptTimer("CHECK", p_CheckInterval, npc);
					startScriptTimer("HP_CHECK", p_HpCheckInterval + p_FirstHPCheckInterval, npc);
					
					final Player player = instance.getFirstPlayer();
					if (player != null)
					{
						if (player.getPlayerClass() == PlayerClass.AEORE_HEALER)
						{
							startScriptTimer("TALK", p_TalkInterval, npc);
						}
						
						npcVars.set("PLAYER_OBJECT", player);
						// Two seconds before Elena casts the Salvation skill.
						startScriptTimer("SALVATION", 2000L, npc);
					}
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc elena = instance.getNpc(ELENA);
				if (elena != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.AEORE_HEALER)
					{
						elena.setWalking();
						elena.setTalkable(true);
						elena.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Elena decays out of sight.
						startScriptTimer("DECAY", 5000L, elena);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the dialogue for the first time a player talks to an {@code Npc}.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the filename of the dialogue text.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_eolh001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code AeoreEvasSaintElena} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args Command line arguments passed during startup.
	 */
	public static void main(String[] args)
	{
		new AeoreEvasSaintElena();
	}
}
