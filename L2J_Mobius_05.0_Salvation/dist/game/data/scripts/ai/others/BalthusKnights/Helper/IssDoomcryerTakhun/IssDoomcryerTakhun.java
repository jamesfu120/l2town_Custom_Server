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
package ai.others.BalthusKnights.Helper.IssDoomcryerTakhun;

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
 * This class defines the artificial intelligence behavior for the {@code IssDoomcryerTakhun} NPC.<br>
 * It handles the specific actions and logic required for this entity to function within the game world.
 * @author Kazumi
 */
public final class IssDoomcryerTakhun extends Script
{
	// NPCs
	private static final int TAKHUN = 34376;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder EnsembleMelodySkill = new SkillHolder(32149, 1);
	
	// Misc
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code IssDoomcryerTakhun} script.<br>
	 * This constructor registers the required spawn and talk IDs.<br>
	 * It sets up the NPC behavior for the Takhun entity.
	 */
	public IssDoomcryerTakhun()
	{
		addSpawnId(TAKHUN, INVISIBLE_NPC);
		addFirstTalkId(TAKHUN);
	}
	
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		switch (event)
		{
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
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.takun_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DON_T_LET_THE_DRAGON_SCARE_YOU_IT_S_JUST_ONE_OF_MANY_ENEMIES_WE_LL_COME_ACROSS);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.takun_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOUR_STRENGTH_MAKES_US_MORE_POWERFUL);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.takun_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WHEN_THE_ENEMY_IS_ALMOST_DOWN_THAT_S_WHEN_WE_MUST_ATTACK_WITH_ALL_OUR_STRENGTH);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.takun_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.STAY_ON_YOUR_TOES_THIS_IS_WHEN_WE_SHOULD_MUSTER_OUR_STRENGTH);
								break;
							}
						}
					}
				}
				break;
			}
			case "CAST_MELODY":
			{
				npc.setTarget(params.getObject("player", Player.class));
				addSkillCastDesire(npc, npc.getTarget(), EnsembleMelodySkill, 100000);
				break;
			}
			case "START_ATTACK":
			{
				final Npc antharas = params.getObject("antharas", Npc.class);
				npc.setRandomWalking(false);
				npc.setTarget(antharas);
				npc.setRunning();
				addAttackDesire(npc, antharas);
				break;
			}
			case "DECAY_TAKHUN":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPCs based on their IDs.<br>
	 * It sets up timers and targets for special events.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case TAKHUN:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					
					final Player player = instance.getFirstPlayer();
					if (player != null)
					{
						if (player.getPlayerClass() == PlayerClass.ISS_ENCHANTER)
						{
							startScriptTimer("TALK", p_TalkInterval, p_TalkInterval, npc);
						}
						
						// Two seconds before Takhun casts the melody on the player.
						params.set("player", player);
						startScriptTimer("CAST_MELODY", params, 2000L, npc);
					}
					
					// Seven seconds before Takhun attacks Antharas.
					startScriptTimer("START_ATTACK", params, 7000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc takhun = instance.getNpc(TAKHUN);
				if (takhun != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.ISS_ENCHANTER)
					{
						takhun.setWalking();
						takhun.setTalkable(true);
						takhun.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Takhun decays.
						startScriptTimer("DECAY_TAKHUN", 5000L, takhun);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the dialogue when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method returns the name of the HTML file to display.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return The name of the dialogue file as a {@code String}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_is001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code IssDoomcryerTakhun} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new IssDoomcryerTakhun();
	}
}
