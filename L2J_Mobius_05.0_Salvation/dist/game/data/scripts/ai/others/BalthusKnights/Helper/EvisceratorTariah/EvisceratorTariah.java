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
package ai.others.BalthusKnights.Helper.EvisceratorTariah;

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
 * This class defines the artificial intelligence behavior for the {@code EvisceratorTariah} NPC.<br>
 * It handles the logic and actions performed by this specific entity during gameplay.
 * @author Kazumi
 */
public final class EvisceratorTariah extends Script
{
	// NPCs
	private static final int TARIAH = 34377;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder GravityHitSkill = new SkillHolder(32155, 1);
	private static final SkillHolder SteelMindSkill = new SkillHolder(32156, 1);
	
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code EvisceratorTariah} script.<br>
	 * Registers the required NPC IDs for spawning and talking.
	 */
	public EvisceratorTariah()
	{
		addSpawnId(TARIAH, INVISIBLE_NPC);
		addFirstTalkId(TARIAH);
	}
	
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
						startScriptTimer("CHECK", p_CheckInterval, npc);
						if (Rnd.get(1000) <= 333)
						{
							if (Rnd.get(1000) > 333)
							{
								final Npc antharas = instance.getNpc(ANTHARAS);
								npc.setTarget(antharas);
								addSkillCastDesire(npc, npc.getTarget(), GravityHitSkill, 20000);
							}
							else
							{
								npc.setTarget(npc);
								addSkillCastDesire(npc, npc.getTarget(), SteelMindSkill, 20000);
							}
						}
						else
						{
							final Npc antharas = instance.getNpc(ANTHARAS);
							addAttackDesire(npc, antharas);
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
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.taria_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_WONDER_HOW_OLD_THIS_DRAGON_IS);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.taria_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_M_FAST_HUH_I_CAN_ATTACK_EVEN_FASTER);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.taria_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_HAVE_TO_BE_ABLE_TO_USE_YOUR_POWER_AT_THE_RIGHT_TIME);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.taria_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WOW_I_D_LOVE_TO_DO_SOMETHING_LIKE_THAT_TOO);
								break;
							}
						}
					}
				}
				break;
			}
			case "ATTACK":
			{
				final Npc antharas = params.getObject("antharas", Npc.class);
				npc.setRandomWalking(false);
				npc.setTarget(antharas);
				npc.setRunning();
				addAttackDesire(npc, antharas);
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
	 * It initializes the behavior for specific NPC IDs based on the current instance.<br>
	 * It sets up tasks like walking, talking, and attacking depending on player classes.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case TARIAH:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					startScriptTimer("CHECK", p_CheckInterval, npc);
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.EVISCERATOR_BALTHUS)
					{
						startScriptTimer("TALK", p_TalkInterval, npc);
					}
					
					// Seven seconds before Tariah attacks Antharas.
					startScriptTimer("ATTACK", params, 7000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc tariah = instance.getNpc(TARIAH);
				if (tariah != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.EVISCERATOR_BALTHUS)
					{
						tariah.setWalking();
						tariah.setTalkable(true);
						tariah.teleToLocation(171771, 190975, -11536, 25797, instance);
						tariah.setTarget(tariah);
					}
					else
					{
						// Five seconds before Tariah decays out of sight.
						startScriptTimer("DECAY", 5000L, tariah);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the initial interaction between an {@code Npc} and a {@code Player}.<br>
	 * This method determines which dialogue file to display.
	 * @param npc The {@code Npc} entity involved in the conversation.
	 * @param player The {@code Player} entity who initiated the talk.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_lenker001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code EvisceratorTariah} class.<br>
	 * It initializes a new instance of the script to start the AI logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new EvisceratorTariah();
	}
}
