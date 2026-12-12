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
package instances.BalthusKnights;

import java.util.List;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import quests.Q10552_ChallengeBalthusKnight.Q10552_ChallengeBalthusKnight;

/**
 * This class defines the logic for the {@code HatchlingNest} instance zone.<br>
 * It handles the scripts and mechanics specific to this area.
 * @author Kazumi
 */
public final class HatchlingNest extends InstanceScript
{
	// MOBs
	private static final int HATCHLING = 24089;
	
	// Misc
	private static final int TEMPLATE_ID = 269;
	
	/**
	 * Initializes a new {@code HatchlingNest} instance.<br>
	 * This constructor sets the base template to {@code 269}.<br>
	 * It also registers the monster with ID {@code 24089}.
	 */
	public HatchlingNest()
	{
		super(TEMPLATE_ID);
		addKillId(HATCHLING);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * This method checks for the {@code enterInstance} event to grant skills.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code String} containing HTML text, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		if (event.equals("enterInstance"))
		{
			final QuestState qs = player.getQuestState(Q10552_ChallengeBalthusKnight.class.getSimpleName());
			if ((qs != null) && qs.isStarted())
			{
				enterInstance(player, npc, TEMPLATE_ID);
				player.addSkill(SkillData.getInstance().getSkill(239, 5), true); // Expertise S
				player.refreshExpertisePenalty();
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It displays a message on the player's screen.<br>
	 * It then calls the superclass implementation of {@code onEnter}.
	 * @param player The {@code Player} who entered the zone.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter True if this is the first time the player enters, false otherwise.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		showOnScreenMsg(instance, NpcStringId.ATTACK_A_HATCHLING, ExShowScreenMessage.TOP_CENTER, 30000, false);
		super.onEnter(player, instance, firstEnter);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It checks if the player is in a specific instance zone.<br>
	 * If no hatchlings are alive, it spawns new monsters and shows a message.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who killed the entity.
	 * @param isSummon Indicates if the kill was caused by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance instance = player.getInstanceWorld();
		if ((instance != null) && (instance.getTemplateId() == TEMPLATE_ID))
		{
			if (instance.getAliveNpcs(HATCHLING).isEmpty())
			{
				moveMonsters(instance.spawnGroup("balthus_start_2523_03m1"));
				showOnScreenMsg(player, NpcStringId.ATTACK_A_HATCHLING, ExShowScreenMessage.TOP_CENTER, 30000, false);
			}
		}
	}
	
	/**
	 * Updates the positions of monsters in a specific list.<br>
	 * This method moves each living and attackable {@code Npc} to a random location near the middle point room.<br>
	 * It disables random walking and prevents the monsters from returning to their spawn points.
	 * @param monsterList The list of {@code Npc} objects to be moved.
	 */
	private void moveMonsters(List<Npc> monsterList)
	{
		for (Npc monster : monsterList)
		{
			final Instance instance = monster.getInstanceWorld();
			if (monster.isAttackable() && (instance != null) && !monster.isDead())
			{
				monster.setRandomWalking(false);
				final Location loc = instance.getTemplateParameters().getLocation("middlePointRoom");
				final Location moveTo = new Location(loc.getX() + getRandom(-100, 100), loc.getY() + getRandom(-100, 100), loc.getZ());
				monster.setRunning();
				addMoveToDesire(monster, moveTo, 23);
				monster.asAttackable().setCanReturnToSpawnPoint(false);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code HatchlingNest} script.<br>
	 * It initializes a new instance of the class to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new HatchlingNest();
	}
}
