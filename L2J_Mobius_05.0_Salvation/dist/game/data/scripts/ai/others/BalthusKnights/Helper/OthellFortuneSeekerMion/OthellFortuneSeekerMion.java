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
package ai.others.BalthusKnights.Helper.OthellFortuneSeekerMion;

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
 * This class defines the artificial intelligence for the {@code OthellFortuneSeekerMion} NPC.<br>
 * It handles the behavior and logic for this specific character within the game world.
 * @author Kazumi
 */
public final class OthellFortuneSeekerMion extends Script
{
	// NPCs
	private static final int MION = 34375;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder ShadowIllusionSkill = new SkillHolder(32141, 1);
	private static final SkillHolder AngelOfDeathSkill = new SkillHolder(32142, 1);
	
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code OthellFortuneSeekerMion} script.<br>
	 * This constructor registers the required spawn IDs and talk IDs.<br>
	 * It sets up the NPC behavior for Mion.
	 */
	public OthellFortuneSeekerMion()
	{
		addSpawnId(MION, INVISIBLE_NPC);
		addFirstTalkId(MION);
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
						if (Rnd.get(1000) <= 333)
						{
							final Npc antharas = instance.getNpc(ANTHARAS);
							npc.setTarget(antharas);
							switch (Rnd.get(2))
							{
								case 1:
								{
									addSkillCastDesire(npc, npc.getTarget(), ShadowIllusionSkill, 20000);
									break;
								}
								default:
								{
									addSkillCastDesire(npc, npc.getTarget(), AngelOfDeathSkill, 20000);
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
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.mion_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.IT_S_CRUCIAL_THAT_YOU_ATTACK_WHERE_THE_ENEMY_IS_MOST_VULNERABLE);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.mion_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.OUR_SINGLE_POWERFUL_ATTACK_MAY_PRESENT_AN_OPPORTUNITY_TO_FELL_THE_ENEMY);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.mion_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.SOMETIMES_IT_S_MORE_EFFECTIVE_TO_ATTACK_THE_ENEMY_FROM_BEHIND);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.mion_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WE_CAN_HIDE_AT_THE_MOMENT_OF_DANGER);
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
			case "DECAY_MION":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPCs based on their IDs.<br>
	 * It sets up tasks and conditions for the Mion and Invisible NPC entities.
	 * @param npc The {@code Npc} instance that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case MION:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					startScriptTimer("CHECK", p_CheckInterval, p_CheckInterval, npc);
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.OTHELL_ROGUE)
					{
						startScriptTimer("TALK", p_TalkInterval, p_TalkInterval, npc);
					}
					
					// Seven seconds before Mion attacks Antharas.
					startScriptTimer("START_ATTACK", params, 7000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc mion = instance.getNpc(MION);
				if (mion != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.OTHELL_ROGUE)
					{
						mion.setWalking();
						mion.setTalkable(true);
						mion.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Mion decays.
						startScriptTimer("DECAY_MION", 5000L, mion);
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
	 * @return A string representing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_othel001.htm";
		return htmltext;
	}
	
	/**
	 * This is the main entry point for the {@code OthellFortuneSeekerMion} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new OthellFortuneSeekerMion();
	}
}
