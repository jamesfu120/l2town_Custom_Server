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
package ai.others.BalthusKnights.Helper.TyrrDoombringerBrome;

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
 * This class defines the artificial intelligence behavior for the {@code TyrrDoombringerBrome} NPC.<br>
 * It handles the logic for how this specific entity interacts with players and other entities in the game world.
 * @author Kazumi
 */
public final class TyrrDoombringerBrome extends Script
{
	// NPCs
	private static final int BROME = 34374;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder SonicStarSkill = new SkillHolder(32139, 1);
	private static final SkillHolder FuriousSlasherSkill = new SkillHolder(32140, 1);
	
	// Misc
	private static final int p_CheckInterval = 3000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code TyrrDoombringerBrome} script.<br>
	 * This constructor registers the required spawn and talk IDs.
	 */
	public TyrrDoombringerBrome()
	{
		addSpawnId(BROME, INVISIBLE_NPC);
		addFirstTalkId(BROME);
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
									addSkillCastDesire(npc, npc.getTarget(), SonicStarSkill, 20000);
									break;
								}
								default:
								{
									addSkillCastDesire(npc, npc.getTarget(), FuriousSlasherSkill, 20000);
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
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.brome_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HE_MAY_BE_BIG_BUT_HE_S_JUST_AS_SLOW);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.brome_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_WAS_WORRIED_WHEN_I_HEARD_THAT_HE_COULD_POLYMORPH_BUT_IT_S_NO_BIG_DEAL_HUH);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.brome_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HEY_ROOKIE_ARE_YOU_NERVOUS);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.brome_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THIS_BATTLE_WILL_NEVER_END_UNLESS_WE_GIVE_EVERYTHING_WE_VE_GOT_INTO_OUR_ATTACKS);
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
			case "DECAY_BROME":
			{
				npc.decayMe();
				break;
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific behaviors based on the NPC ID.<br>
	 * It handles logic for both the BROME and INVISIBLE_NPC entities.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case BROME:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					startScriptTimer("CHECK", p_CheckInterval, p_CheckInterval, npc);
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.TYRR_WARRIOR)
					{
						startScriptTimer("TALK", p_TalkInterval, p_TalkInterval, npc);
					}
					
					// Seven seconds before Brome attacks Antharas.
					startScriptTimer("START_ATTACK", params, 7000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc brome = instance.getNpc(BROME);
				if (brome != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.TYRR_WARRIOR)
					{
						brome.setRunning();
						brome.setTalkable(true);
						brome.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Brome decays.
						startScriptTimer("DECAY_BROME", 5000L, brome);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the initial interaction between an {@code Npc} and a {@code Player}.<br>
	 * This method determines what happens when a player speaks to the NPC for the first time.
	 * @param npc The {@code Npc} instance involved in the conversation.
	 * @param player The {@code Player} instance who initiated the talk.
	 * @return A {@code String} representing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_tir001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code TyrrDoombringerBrome} script.<br>
	 * It initializes a new instance of the class to start the AI logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new TyrrDoombringerBrome();
	}
}
