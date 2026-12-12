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
package ai.others.BalthusKnights.Helper.FeohStormScreamerUltrian;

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
 * This class defines the artificial intelligence behavior for the {@code FeohStormScreamerUltrian} NPC.<br>
 * It handles the specific actions and logic required for this entity to interact with players and other NPCs.
 * @author Kazumi
 */
public final class FeohStormScreamerUltrian extends Script
{
	// NPCs
	private static final int ULTRIAN = 34380;
	
	// Monsters
	private static final int ANTHARAS = 24087;
	private static final int INVISIBLE_NPC = 18918;
	
	// Skills
	private static final SkillHolder ElementalSpikeSkill = new SkillHolder(32152, 1);
	private static final SkillHolder UpdraftDestructionSkill = new SkillHolder(32153, 1);
	private static final SkillHolder QuadrupleBlasterSkill = new SkillHolder(32154, 1);
	
	// Misc
	private static final int p_CheckInterval = 4000;
	private static final int p_TalkInterval = 15000;
	
	/**
	 * Initializes the {@code FeohStormScreamerUltrian} script.<br>
	 * This constructor registers the required spawn IDs and talk IDs.
	 */
	public FeohStormScreamerUltrian()
	{
		addSpawnId(ULTRIAN, INVISIBLE_NPC);
		addFirstTalkId(ULTRIAN);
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
						startScriptTimer("TALK", p_TalkInterval, npc);
						switch (Rnd.get(1, 4))
						{
							case 1:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.oltrian_ep50_battle_1", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_CAN_T_LOSE_TO_A_DRAGON_THAT_HAS_NOTHING_BUT_ITS_MASSIVE_SIZE);
								break;
							}
							case 2:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.oltrian_ep50_battle_2", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HEY_CAN_T_YOU_PUT_MORE_POWER_INTO_YOUR_ATTACKS);
								break;
							}
							case 3:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.oltrian_ep50_battle_3", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.KEEP_ATTACKING_WITHOUT_REST_THAT_S_THE_BEST_YOU_CAN_DO);
								break;
							}
							case 4:
							{
								instance.broadcastPacket(new PlaySound(3, "Npcdialog1.oltrian_ep50_battle_4", 0, 0, 0, 0, 0));
								npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.OH_WE_SHOULD_REALLY_GO_ALL_OUT_WITH_OUR_ATTACKS_NOW);
								break;
							}
						}
					}
				}
				break;
			}
			case "ENGAGE":
			{
				startScriptTimer("CHECK", p_CheckInterval, npc);
				npc.setRandomWalking(false);
				npc.setTargetable(false);
				npc.setTarget(params.getObject("antharas", Npc.class));
				break;
			}
			case "CHECK":
			{
				final Instance instance = npc.getInstanceWorld();
				if ((instance != null) && (instance.getStatus() < 4))
				{
					if (!npc.isDead() && !npc.isDecayed())
					{
						startScriptTimer("CHECK", p_CheckInterval, npc);
						final Npc antharas = instance.getNpc(ANTHARAS);
						npc.setTarget(antharas);
						if (Rnd.get(100) <= 60)
						{
							addSkillCastDesire(npc, npc.getTarget(), ElementalSpikeSkill, 20000);
						}
						else
						{
							if (Rnd.get(100) <= 60)
							{
								addSkillCastDesire(npc, npc.getTarget(), UpdraftDestructionSkill, 20000);
							}
							else
							{
								addSkillCastDesire(npc, npc.getTarget(), QuadrupleBlasterSkill, 20000);
							}
						}
					}
				}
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
	 * It sets properties like invulnerability and targetable status.<br>
	 * It schedules various tasks depending on the player class present.
	 * @param npc The {@code Npc} object that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		
		switch (npc.getId())
		{
			case ULTRIAN:
			{
				if ((instance != null) && (instance.getTemplateId() == 271))
				{
					npc.setInvul(true);
					npc.setTalkable(false);
					final StatSet params = new StatSet();
					params.set("antharas", instance.getNpc(ANTHARAS));
					if (instance.getFirstPlayer().getPlayerClass() == PlayerClass.FEOH_WIZARD)
					{
						startScriptTimer("TALK", p_TalkInterval, npc);
					}
					
					// Seven seconds after Ultrian appears.
					startScriptTimer("ENGAGE", params, 7000L, npc);
				}
				break;
			}
			case INVISIBLE_NPC:
			{
				final Npc ultrian = instance.getNpc(ULTRIAN);
				if (ultrian != null)
				{
					final Player player = instance.getFirstPlayer();
					if (player.getPlayerClass() == PlayerClass.FEOH_WIZARD)
					{
						ultrian.setWalking();
						ultrian.setTalkable(true);
						ultrian.setTargetable(true);
						ultrian.teleToLocation(171771, 190975, -11536, 25797, instance);
						// TODO: Check how NPC sit down
					}
					else
					{
						// Five seconds before Ultrian decays out of sight.
						startScriptTimer("DECAY", 5000L, ultrian);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the initial interaction between an {@code Npc} and a {@code Player}.<br>
	 * This method determines which dialogue file to display.
	 * @param npc The {@code Npc} entity that is being spoken to.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		htmltext = "balthus_feoh001.htm";
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code FeohStormScreamerUltrian} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new FeohStormScreamerUltrian();
	}
}
