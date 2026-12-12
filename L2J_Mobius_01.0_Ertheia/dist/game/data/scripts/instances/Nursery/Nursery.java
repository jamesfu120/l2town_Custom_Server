/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package instances.Nursery;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.entity.zone.type.ScriptZone;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Defines the logic and behavior for the {@code Nursery} instance zone.<br>
 * This class handles the specific scripts and mechanics required for this area.
 * @author St3eT
 */
public class Nursery extends InstanceScript
{
	// NPCs
	private static final int TIE = 33152;
	private static final int MAGUEN = 19037;
	private static final int[] MONSTERS =
	{
		23033, // Failed Creation
		23034, // Failed Creation
		23035, // Failed Creation
		23036, // Failed Creation
		23037, // Failed Creation
	};
	
	// Items
	private static final int SCORE_ITEM = 17610; // Tissue Energy Residue
	private static final int REWARD_ITEM = 17602; // Tissue Energy Crystal
	
	// Skill
	private static final SkillHolder ENERGY_SKILL_1 = new SkillHolder(14228, 1);
	private static final SkillHolder ENERGY_SKILL_2 = new SkillHolder(14229, 1);
	private static final SkillHolder ENERGY_SKILL_3 = new SkillHolder(14230, 1);
	private static final SkillHolder MAGUEN_STEAL_SKILL = new SkillHolder(14235, 1);
	
	// Zones
	private static final ScriptZone ENTER_ZONE_1 = ZoneManager.getInstance().getZoneById(23601, ScriptZone.class);
	private static final ScriptZone ENTER_ZONE_2 = ZoneManager.getInstance().getZoneById(23602, ScriptZone.class);
	
	// Misc
	private static final int TEMPLATE_ID = 171;
	
	/**
	 * Initializes the {@code Nursery} instance script.<br>
	 * This constructor sets up all required NPCs and events for the zone.<br>
	 * It registers specific IDs for talking, attacking, and killing actions.
	 */
	public Nursery()
	{
		super(TEMPLATE_ID);
		addStartNpc(TIE);
		addFirstTalkId(TIE);
		addTalkId(TIE);
		addAttackId(MAGUEN);
		addKillId(MONSTERS);
		addSpellFinishedId(MAGUEN);
		addEnterZoneId(ENTER_ZONE_1.getId(), ENTER_ZONE_2.getId());
	}
	
	/**
	 * Handles specific timed events within the nursery instance.<br>
	 * This method updates game timers and triggers NPC behaviors based on the event name.
	 * @param event The name of the timer event to process.
	 * @param npc The {@code Npc} entity associated with the timer.
	 * @param player The {@code Player} entity involved in the interaction.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			final StatSet npcVars = npc.getVariables();
			final int gameStage = npcVars.getInt("GAME_STAGE", 0);
			
			switch (event)
			{
				case "CLOCK_TIMER":
				{
					final int gameTime = npcVars.increaseInt("GAME_TIME", 1500, -1);
					instance.getPlayers().forEach(temp -> temp.sendPacket(new ExSendUIEvent(temp, 3, gameTime, npcVars.getInt("GAME_POINTS", 0), 0, 2042, 0, NpcStringId.ELAPSED_TIME.getId())));
					if (gameStage == 1)
					{
						if (gameTime == 0)
						{
							final Player firstPlayer = instance.getFirstPlayer();
							if ((firstPlayer != null) && hasQuestItems(firstPlayer, SCORE_ITEM))
							{
								final int itemCount = (int) getQuestItemsCount(firstPlayer, SCORE_ITEM);
								takeItems(firstPlayer, SCORE_ITEM, itemCount);
								npcVars.increaseInt("GAME_POINTS", 0, itemCount);
							}
							
							instance.despawnGroup("GAME_MONSTERS");
							npcVars.set("GAME_STAGE", 2);
						}
						else
						{
							startScriptTimer("CLOCK_TIMER", 1000, npc);
						}
					}
					break;
				}
				case "MAGUEN_WAIT_TIMER":
				{
					npc.getAI().stopFollow();
					addSkillCastDesire(npc, player, MAGUEN_STEAL_SKILL, 23);
					break;
				}
				case "MAGUEN_HIDE_TIMER":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.OW_SINCE_I_M_DONE_I_M_GONE_OW);
					npc.setTargetable(false);
					npc.setDisplayEffect(5);
					npc.doDie(null);
					npcVars.set("MAGUEN_STATUS", 2);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles the logic when a player talks to an {@code Npc} for the first time.<br>
	 * It checks the current game stage and provides the appropriate HTML text.<br>
	 * This method also handles special rewards based on the player's energy level.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return The name of the HTML file to display, or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		String htmltext = null;
		if (isInInstance(instance))
		{
			final StatSet npcVars = npc.getVariables();
			final int gameStage = npcVars.getInt("GAME_STAGE", 0);
			switch (gameStage)
			{
				case 0:
				{
					htmltext = "GameManager-01.html";
					break;
				}
				case 2:
				{
					htmltext = "GameManager-02.html";
					break;
				}
				case 3:
				{
					htmltext = "GameManager-03.html";
					break;
				}
			}
			
			final BuffInfo energyInfo = player.getEffectList().getFirstBuffInfoByAbnormalType(ENERGY_SKILL_1.getSkill().getAbnormalType());
			final int energyLv = energyInfo == null ? 0 : energyInfo.getSkill().getAbnormalLevel();
			if ((energyLv > 0) && (gameStage == 1))
			{
				int addPoints = 0;
				if (energyLv == 10)
				{
					addPoints = 40;
				}
				else if (energyLv == 11)
				{
					addPoints = 60;
				}
				else if (energyLv == 12)
				{
					addPoints = 80;
				}
				
				npcVars.set("GAME_POINTS", npcVars.getInt("GAME_POINTS", 0) + addPoints);
				showOnScreenMsg(instance, NpcStringId.SOLDIER_TIE_ABSORBED_REPRODUCTIVE_ENERGY_FROM_YOUR_BODY_AND_CONVERTED_S1_PIECES_OF_BIO_ENERGY, ExShowScreenMessage.TOP_CENTER, 3000, String.valueOf(addPoints));
				player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, ENERGY_SKILL_1.getSkill());
				player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, ENERGY_SKILL_2.getSkill());
				player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, ENERGY_SKILL_3.getSkill());
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles specific script events for the Nursery instance.<br>
	 * It manages starting the game and calculating rewards based on points.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} object involved in the event.
	 * @param player The {@code Player} object involved in the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			final StatSet npcVars = npc.getVariables();
			final int gameStage = npcVars.getInt("GAME_STAGE", 0);
			
			switch (event)
			{
				case "startGame":
				{
					if (gameStage == 0)
					{
						instance.setReenterTime();
						instance.spawnGroup("GAME_MONSTERS");
						startScriptTimer("CLOCK_TIMER", 1000, npc);
						npcVars.set("GAME_STAGE", 1);
					}
					break;
				}
				case "calculatePoints":
				{
					if (gameStage == 2)
					{
						final int gamePoints = npcVars.getInt("GAME_POINTS", 0);
						int itemCount = 0;
						if ((gamePoints != 0) && (gamePoints <= 800))
						{
							itemCount = 10;
						}
						else if ((gamePoints > 800) && (gamePoints <= 1600))
						{
							itemCount = 60;
						}
						else if ((gamePoints > 1600) && (gamePoints <= 2000))
						{
							itemCount = 160;
						}
						else if ((gamePoints > 2000) && (gamePoints <= 2400))
						{
							itemCount = 200;
						}
						else if ((gamePoints > 2400) && (gamePoints <= 2800))
						{
							itemCount = 240;
						}
						else if ((gamePoints > 2800) && (gamePoints <= 3200))
						{
							itemCount = 280;
						}
						else if ((gamePoints > 3200) && (gamePoints <= 3600))
						{
							itemCount = 320;
						}
						else if ((gamePoints > 3600) && (gamePoints <= 4000))
						{
							itemCount = 360;
						}
						else if (gamePoints > 4000)
						{
							itemCount = 400;
						}
						
						if (gamePoints != 0)
						{
							giveItems(player, REWARD_ITEM, itemCount);
							addExpAndSp(player, 40000 * gamePoints, 0);
						}
						
						npcVars.set("GAME_STAGE", 3);
						instance.finishInstance(0);
					}
					break;
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles logic when a player attacks an {@code Npc}.<br>
	 * This method checks the current status of the {@code Npc} and triggers specific events.<br>
	 * It may result in the {@code Npc} dying or awarding points to other entities.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack was performed by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			final StatSet npcVars = npc.getVariables();
			final int maguenStatus = npcVars.getInt("MAGUEN_STATUS", 0);
			
			switch (maguenStatus)
			{
				case 0:
				{
					npc.setTargetable(false);
					npc.doDie(null);
					break;
				}
				case 1:
				{
					final int returnPoint = (npcVars.getInt("MAGUEN_STOLEN_COUNT", 0) / 2);
					if (returnPoint > 0)
					{
						final Npc gameManager = instance.getNpc(TIE);
						if (gameManager != null)
						{
							gameManager.getVariables().increaseInt("GAME_POINTS", returnPoint);
						}
						
						showOnScreenMsg(instance, NpcStringId.MAGUEN_GETS_SURPRISED_AND_GIVES_S1_PIECES_OF_BIO_ENERGY_RESIDUE, ExShowScreenMessage.MIDDLE_CENTER, 3000, String.valueOf(returnPoint));
						npc.setTargetable(false);
						npc.doDie(null);
					}
					break;
				}
				case 2:
				{
					npc.doDie(null);
					break;
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It handles special effects like earthquakes and spawning new NPCs.<br>
	 * It also updates the game points based on the killer's category.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			if (getRandom(100) < 6)
			{
				switch (getRandom(3))
				{
					case 0:
					{
						ENERGY_SKILL_1.getSkill().applyEffects(npc, killer);
						break;
					}
					case 1:
					{
						ENERGY_SKILL_2.getSkill().applyEffects(npc, killer);
						break;
					}
					case 2:
					{
						ENERGY_SKILL_3.getSkill().applyEffects(npc, killer);
						break;
					}
				}
				
				instance.broadcastPacket(new Earthquake(npc, 50, 3));
				showOnScreenMsg(instance, NpcStringId.RECEIVED_REGENERATION_ENERGY, ExShowScreenMessage.MIDDLE_CENTER, 2000);
			}
			
			if (getRandom(100) < 4)
			{
				final Npc maguen = addSpawn(MAGUEN, npc, false, 0, false, instance.getId());
				maguen.setRunning();
				maguen.getAI().startFollow(killer);
				showOnScreenMsg(instance, NpcStringId.MAGUEN_APPEARANCE, ExShowScreenMessage.MIDDLE_CENTER, 4000);
				startScriptTimer("MAGUEN_WAIT_TIMER", 4000, maguen, killer);
				startScriptTimer("MAGUEN_HIDE_TIMER", 60000, maguen);
			}
			
			if ((getRandom(10) + 1) < 10)
			{
				int pointsCount = getRandom(6) + 3;
				if (killer.isInCategory(CategoryType.SIXTH_SIGEL_GROUP) || killer.isInCategory(CategoryType.SIXTH_EOLH_GROUP))
				{
					pointsCount += 6;
				}
				else if (killer.isInCategory(CategoryType.SIXTH_TIR_GROUP))
				{
					pointsCount -= 1;
				}
				else if (killer.isInCategory(CategoryType.SIXTH_OTHEL_GROUP))
				{
					pointsCount += 2;
				}
				else if (killer.isInCategory(CategoryType.SIXTH_YR_GROUP))
				{
					pointsCount += 1;
				}
				else if (killer.isInCategory(CategoryType.SIXTH_FEOH_GROUP) || killer.isInCategory(CategoryType.SIXTH_IS_GROUP))
				{
					pointsCount += 0;
				}
				else if (killer.isInCategory(CategoryType.SIXTH_WYNN_GROUP))
				{
					pointsCount += 3;
				}
				
				final Npc gameManager = instance.getNpc(TIE);
				if (gameManager != null)
				{
					gameManager.getVariables().increaseInt("GAME_POINTS", pointsCount);
				}
			}
		}
	}
	
	/**
	 * Handles the logic when a player finishes casting a spell on an {@code Npc}.<br>
	 * This method updates game points and manages the behavior of specific NPCs.<br>
	 * It also handles visual effects and NPC death conditions based on skill results.
	 * @param npc The {@code Npc} that was targeted by the spell.
	 * @param player The {@code Player} who cast the spell.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final Instance instance = npc.getInstanceWorld();
		if (isInInstance(instance))
		{
			final Npc gameManager = instance.getNpc(TIE);
			if (gameManager != null)
			{
				final StatSet managerVars = gameManager.getVariables();
				final StatSet npcVars = npc.getVariables();
				final int gamePoints = managerVars.getInt("GAME_POINTS", 0);
				if (gamePoints > 0)
				{
					int decreasePoints = 0;
					if (gamePoints > 100)
					{
						decreasePoints = getRandom(80) + 21;
					}
					else
					{
						decreasePoints = getRandom(gamePoints) + 1;
					}
					
					npc.setTargetable(true);
					managerVars.increaseInt("GAME_POINTS", decreasePoints * -1);
					showOnScreenMsg(instance, NpcStringId.MAGUEN_STOLE_S1_PIECES_OF_BIO_ENERGY_RESIDUE, ExShowScreenMessage.MIDDLE_CENTER, 4000, String.valueOf(decreasePoints));
					npcVars.set("MAGUEN_STOLEN_COUNT", decreasePoints);
					npcVars.set("MAGUEN_STATUS", 1);
					if (decreasePoints > 50)
					{
						if (getRandom(100) < 20)
						{
							npcVars.set("MAGUEN_STATUS", 2);
							npc.setTargetable(false);
							npc.doDie(null);
						}
						else
						{
							npc.setDisplayEffect(4);
							startScriptTimer("MAGUEN_HIDE_TIMER", getRandom(3000), npc);
						}
					}
					else
					{
						npc.setDisplayEffect(4);
						startScriptTimer("MAGUEN_HIDE_TIMER", getRandom(3000), npc);
					}
				}
				else
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.PFFT_THIS_ONE_IS_A_MISS_I_WASTED_TOO_MUCH_STRENGTH_WHOA);
					npc.setTargetable(false);
					npc.doDie(null);
				}
			}
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method checks if the creature is a player and triggers the instance entry.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The type of the {@code ZoneType} being entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer())
		{
			enterInstance(creature.asPlayer(), null, TEMPLATE_ID);
		}
	}
	
	/**
	 * This is the main entry point for the {@code Nursery} class.<br>
	 * It initializes a new instance of the {@code Nursery} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Nursery();
	}
}
