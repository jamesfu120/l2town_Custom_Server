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
package ai.others.BalthusKnights.Helper.WynnArcanaLordElias;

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
 * This class defines the artificial intelligence behavior for the {@code WynnArcanaLordElias} NPC.<br>
 * It handles the logic and actions performed by this specific boss during encounters.
 * @author Kazumi
 */
public final class WynnArcanaLordElias extends Script
{
	// NPCs
	private static final int ELIAS = 34378;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder ArcaneRageSkill = new SkillHolder(32145, 1);
	private static final SkillHolder InvokeSkill = new SkillHolder(32146, 1);
	private static final SkillHolder ArcanasCallSkill = new SkillHolder(32147, 1);
	
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code WynnArcanaLordElias} script.<br>
	 * This constructor registers the required NPC IDs for spawning and dialogue.
	 */
	public WynnArcanaLordElias()
	{
		addSpawnId(ELIAS, INVISIBLE_NPC);
		addFirstTalkId(ELIAS);
	}
	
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
							switch (Rnd.get(3))
							{
								case 1:
								{
									addSkillCastDesire(npc, npc.getTarget(), ArcaneRageSkill, 20000);
									break;
								}
								case 2:
								{
									addSkillCastDesire(npc, npc.getTarget(), ArcanasCallSkill, 20000);
									break;
								}
								default:
								{
									addSkillCastDesire(npc, npc.getTarget(), InvokeSkill, 20000);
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
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elias_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_RE_IN_MY_WAY_SO_COULD_YOU_GET_AWAY_FROM_ME);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elias_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_HAVE_TO_CONCENTRATE_DURING_THE_BATTLE_YOU_OUGHT_TO_PROTECT_YOUR_SERVITOR_YOURSELF_RIGHT);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elias_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_AND_YOUR_SERVITOR_ARE_LIKE_ONE_DON_T_LET_YOUR_GUARD_DOWN_JUST_BECAUSE_YOU_AREN_T_HURT);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.elias_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.POLYMORPH_IS_IT_HOW_ANNOYING);
								break;
							}
						}
					}
				}
				break;
			}
			case "DECAY_ELIAS":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the behavior for specific NPC IDs based on the current instance.<br>
	 * It handles special logic for the {@code ELIAS} and {@code INVISIBLE_NPC} entities.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case ELIAS:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.WYNN_SUMMONER)
					{
						startScriptTimer("TALK", p_TalkInterval, p_TalkInterval, npc);
					}
					
					// Fourteen seconds before Elias attacks Antharas.
					startScriptTimer("START_ATTACK", params, 14000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc elias = instance.getNpc(ELIAS);
				if (elias != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.WYNN_SUMMONER)
					{
						elias.setWalking();
						elias.setTalkable(true);
						elias.setTargetable(true);
						elias.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Elias decays.
						startScriptTimer("DECAY_ELIAS", 5000L, elias);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the dialogue for the first interaction between an {@code Npc} and a {@code Player}.<br>
	 * It returns the identifier for the specific dialogue file to be displayed.
	 * @param npc The {@code Npc} entity involved in the conversation.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_wynn001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code WynnArcanaLordElias} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new WynnArcanaLordElias();
	}
}
