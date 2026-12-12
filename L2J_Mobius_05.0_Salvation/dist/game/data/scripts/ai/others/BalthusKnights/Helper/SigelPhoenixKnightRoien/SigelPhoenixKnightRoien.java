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
package ai.others.BalthusKnights.Helper.SigelPhoenixKnightRoien;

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
 * This class defines the artificial intelligence behavior for the {@code SigelPhoenixKnightRoien} NPC.<br>
 * It handles the specific actions and logic required for this unit to function within the game world.
 * @author Kazumi
 */
public final class SigelPhoenixKnightRoien extends Script
{
	// NPCs
	private static final int ROIEN = 34373;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder SuperiorAggressionAuraSkill = new SkillHolder(32137, 1);
	private static final SkillHolder KingOfBeastsSkill = new SkillHolder(32138, 1);
	
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code SigelPhoenixKnightRoien} script.<br>
	 * Registers the required spawn IDs and talk IDs for the NPC.
	 */
	public SigelPhoenixKnightRoien()
	{
		addSpawnId(ROIEN, INVISIBLE_NPC);
		addFirstTalkId(ROIEN);
	}
	
	/**
	 * Handles the timer events of {@code SigelPhoenixKnightRoien}.
	 * @param event The name of the timer event.
	 * @param params The {@code StatSet} parameters associated with the event.
	 * @param npc The {@code Npc} instance associated with the event.
	 * @param player The {@code Player} instance associated with the event.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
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
						if (Rnd.get(1000) <= 333)
						{
							npc.setTarget(instance.getNpc(ANTHARAS));
							switch (Rnd.get(2))
							{
								case 1:
								{
									addSkillCastDesire(npc, npc.getTarget(), SuperiorAggressionAuraSkill, 20000);
									break;
								}
								default:
								{
									addSkillCastDesire(npc, npc.getTarget(), KingOfBeastsSkill, 20000);
									break;
								}
							}
						}
						else
						{
							addAttackDesire(npc, instance.getNpc(ANTHARAS));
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
						switch (Rnd.get(1, 4))
						{
							case 1:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.roien_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_MUSTN_T_FORGET_THAT_YOUR_SHIELD_WHAT_STANDS_BETWEEN_DEATH_AND_YOUR_COMRADES);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.roien_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.BE_CAREFUL_YOU_MUST_LIVE_TO_KEEP_YOUR_COMRADES_ALIVE_TOO);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.roien_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOUR_ROLE_IS_TO_KEEP_THE_ENEMY_DISTRACTED);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.roien_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DON_T_BE_NERVOUS_THAT_HIS_FORM_HAS_CHANGED_I_KNOW_THAT_WE_LL_LEAVE_HERE_ALIVE);
								break;
							}
						}
					}
				}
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
			case "DECAY_ROIEN":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific behaviors based on the NPC ID.<br>
	 * It handles logic for both the ROIEN and INVISIBLE_NPC entities.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case ROIEN:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					startScriptTimer("CHECK", p_CheckInterval, p_CheckInterval, npc);
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.SIGEL_KNIGHT)
					{
						startScriptTimer("TALK", p_TalkInterval, p_TalkInterval, npc);
					}
					
					// Seven seconds before Roien attacks Antharas.
					startScriptTimer("START_ATTACK", params, 7000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc roien = instance.getNpc(ROIEN);
				if (roien != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.SIGEL_KNIGHT)
					{
						roien.setWalking();
						roien.setTalkable(true);
						roien.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Roien decays.
						startScriptTimer("DECAY_ROIEN", 5000L, roien);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the initial interaction between an {@code Npc} and a {@code Player}.<br>
	 * This method determines the dialogue to show when a player speaks to the NPC for the first time.
	 * @param npc The {@code Npc} instance that is being interacted with.
	 * @param player The {@code Player} instance who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_sigel001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code SigelPhoenixKnightRoien} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SigelPhoenixKnightRoien();
	}
}
