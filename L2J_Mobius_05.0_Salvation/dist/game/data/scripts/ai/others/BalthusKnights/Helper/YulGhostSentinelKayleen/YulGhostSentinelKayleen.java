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
package ai.others.BalthusKnights.Helper.YulGhostSentinelKayleen;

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
 * This class defines the artificial intelligence behavior for the {@code YulGhostSentinelKayleen} NPC.<br>
 * It handles the specific actions and logic required for this entity within the game world.
 * @author Kazumi
 */
public final class YulGhostSentinelKayleen extends Script
{
	// NPCs
	private static final int KAYLEEN = 34382;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder MultipleArrowSkill = new SkillHolder(32143, 1);
	private static final SkillHolder PhoenixArrowSkill = new SkillHolder(32144, 1);
	
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code YulGhostSentinelKayleen} script.<br>
	 * It registers the required spawn IDs and talk IDs for the NPC.
	 */
	public YulGhostSentinelKayleen()
	{
		addSpawnId(KAYLEEN, INVISIBLE_NPC);
		addFirstTalkId(KAYLEEN);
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
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.cairin2_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.OUR_STEADFAST_PRESENCE_IN_THE_BACK_WILL_REASSURE_OUR_COMRADES);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.cairin2_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.MORE_POWERFUL_ATTACKS_DEALING_CRITICAL_WOUNDS);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.cairin2_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.DON_T_BE_DISTRACTED_FOCUS_AND_ATTACK);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.cairin2_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.TRUST_YOUR_COMRADES_AND_DON_T_STOP_ATTACKING);
								break;
							}
						}
					}
				}
				break;
			}
			case "START_ATTACK":
			{
				startScriptTimer("CHECK", p_CheckInterval, p_CheckInterval, npc);
				final Npc antharas = params.getObject("antharas", Npc.class);
				npc.setRandomWalking(false);
				npc.setTargetable(false);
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
						if (Rnd.get(1000) <= 333)
						{
							final Npc antharas = instance.getNpc(ANTHARAS);
							npc.setTarget(antharas);
							switch (Rnd.get(2))
							{
								case 1:
								{
									addSkillCastDesire(npc, npc.getTarget(), MultipleArrowSkill, 20000);
									break;
								}
								default:
								{
									addSkillCastDesire(npc, npc.getTarget(), PhoenixArrowSkill, 20000);
									break;
								}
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
			case "DECAY_KAYLEEN":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPC IDs based on the current instance.<br>
	 * It sets properties like invulnerability and targetable status.<br>
	 * It schedules various tasks such as talking or moving.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case KAYLEEN:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final Npc antharas = instance.getNpc(ANTHARAS);
					final StatSet params = new StatSet();
					params.set("antharas", antharas);
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.YUL_ARCHER)
					{
						startScriptTimer("TALK", p_TalkInterval, p_TalkInterval, npc);
					}
					
					// Fourteen seconds before Kayleen attacks Antharas.
					startScriptTimer("START_ATTACK", params, 14000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc kayleen = instance.getNpc(KAYLEEN);
				if (kayleen != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.YUL_ARCHER)
					{
						kayleen.setWalking();
						kayleen.setTalkable(true);
						kayleen.setTargetable(true);
						kayleen.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Kayleen decays.
						startScriptTimer("DECAY_KAYLEEN", 5000L, kayleen);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the initial interaction between an {@code Npc} and a {@code Player}.<br>
	 * This method determines what happens when a player speaks to the NPC for the first time.
	 * @param npc The {@code Npc} instance that is being interacted with.
	 * @param player The {@code Player} instance who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_yr001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code YulGhostSentinelKayleen} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new YulGhostSentinelKayleen();
	}
}
