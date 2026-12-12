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
package ai.others.BalthusKnights.Helper.SayhasSeerNarita;

import org.l2jmobius.commons.util.Rnd;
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
 * This class defines the artificial intelligence behavior for the {@code SayhasSeerNarita} NPC.<br>
 * It handles the specific actions and logic required for this entity within the game world.
 * @author Kazumi
 */
public final class SayhasSeerNarita extends Script
{
	// NPCs
	private static final int NARITA = 34381;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder HydroAttackSkill = new SkillHolder(32157, 1);
	// private static final SkillHolder FatalWoundRecoverySkill = new SkillHolder(32184, 1);
	// Misc
	private static final int p_CheckInterval = 4000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code SayhasSeerNarita} script.<br>
	 * This constructor registers the required NPC and monster IDs.<br>
	 * It also sets up the initial dialogue triggers for the character.
	 */
	public SayhasSeerNarita()
	{
		addSpawnId(NARITA, INVISIBLE_NPC);
		addFirstTalkId(NARITA);
	}
	
	/**
	 * Handles the timers of Narita.<br>
	 * It starts and keeps up the attack on Antharas, talks during the battle and decays Narita.
	 * @param event The name of the timer.
	 * @param params The parameters of the timer.
	 * @param npc The {@code Npc} of the timer.
	 * @param player The {@code Player} of the timer.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		switch (event)
		{
			case "START_ATTACK":
			{
				final Npc antharas = params.getObject("antharas", Npc.class);
				startScriptTimer("CHECK", p_CheckInterval, p_CheckInterval, npc);
				npc.setRandomWalking(false);
				npc.setTarget(antharas);
				npc.setRunning();
				addAttackDesire(npc, antharas);
				break;
			}
			case "CHECK":
			{
				final Instance instance = npc.getInstanceWorld();
				if ((instance != null) && (instance.getStatus() < 4))
				{
					if (!npc.isDead() && !npc.isDecayed())
					{
						final Npc antharas = instance.getNpc(ANTHARAS);
						npc.setTarget(antharas);
						addSkillCastDesire(npc, npc.getTarget(), HydroAttackSkill, 20000);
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
						switch (Rnd.get(1, 4))
						{
							case 1:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.narita_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DON_T_LET_YOUR_GUARD_DOWN_DANGER_CAN_STRIKE_YOU_IN_AN_INSTANT);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.narita_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WE_HAVE_TO_MAKE_GOOD_USE_OF_THE_ENERGY_OF_WIND);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.narita_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.TRUST_YOUR_COMRADES_AND_GIVE_YOUR_BEST_IN_THE_BATTLE);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.narita_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THERE_MUST_BE_OTHER_THINGS_NOT_YET_KNOWN_ABOUT_ANTHARAS_RIGHT);
								break;
							}
						}
					}
				}
				break;
			}
			case "DECAY_NARITA":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific behaviors based on the NPC ID.<br>
	 * It handles logic for both Narita and the invisible NPC.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case NARITA:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.SAYHA_SEER_BALTHUS)
					{
						startScriptTimer("TALK", p_TalkInterval, p_TalkInterval, npc);
					}
					
					// Seven seconds before Narita attacks Antharas.
					startScriptTimer("START_ATTACK", params, 7000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc narita = instance.getNpc(NARITA);
				if (narita != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.SAYHA_SEER_BALTHUS)
					{
						narita.setRunning();
						narita.setTalkable(true);
						narita.teleToLocation(171771, 190975, -11536, 25797, instance);
						narita.setTarget(narita);
						
						// TODO: Check why the head goes crazy with this skill
						// narita.setTarget(narita, TargetChangeReason.STANDARD);
						// addSkillCastDesire(narita, npc.getTarget(), FatalWoundRecoverySkill, 1);
					}
					else
					{
						// Five seconds before Narita decays.
						startScriptTimer("DECAY_NARITA", 5000L, narita);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * This method determines which dialogue file to display first.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_seer001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code SayhasSeerNarita} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args Command line arguments passed during startup.
	 */
	public static void main(String[] args)
	{
		new SayhasSeerNarita();
	}
}
