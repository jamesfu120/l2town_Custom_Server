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
package instances.FaeronTrainingGrounds1;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;

import quests.Q10735_ASpecialPower.Q10735_ASpecialPower;

/**
 * Defines the logic and behavior for the {@code FaeronTrainingGrounds1} instance zone.<br>
 * This class handles the script execution for players entering this specific training area.
 * @author Sdw, malyelfik, Trevor The Third
 */
public class FaeronTrainingGrounds1 extends InstanceScript
{
	// NPCs
	private static final int AYANTHE_2 = 33944;
	
	// Monsters
	private static final int FLOATO = 27526;
	private static final int FLOATO2 = 27531;
	private static final int RATEL = 27527;
	
	// Misc
	private static final int TEMPLATE_ID = 251;
	
	// Rewards
	private static final int EXP_REWARD = 1716;
	private static final int SP_REWARD = 0;
	private static final int NG_SPIRITSHOTS_REWARD = 2509;
	
	/**
	 * Initializes the {@code FaeronTrainingGrounds1} instance script.<br>
	 * Sets up the required NPCs and monsters for this zone.<br>
	 * Configures specific interaction IDs for players.
	 */
	public FaeronTrainingGrounds1()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(AYANTHE_2);
		addTalkId(AYANTHE_2);
		addKillId(FLOATO, FLOATO2, RATEL);
		addAttackId(RATEL);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It checks the quest state of the {@code Player}.<br>
	 * It processes actions like entering, exiting, or showing HTML content.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return The HTML text to display, or {@code null} if no action is taken.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10735_ASpecialPower.class.getSimpleName());
		if (qs == null)
		{
			return null;
		}
		
		final Instance world = player.getInstanceWorld();
		String htmltext = null;
		
		switch (event)
		{
			case "enter_instance":
			{
				enterInstance(player, npc, TEMPLATE_ID);
				break;
			}
			case "exit_instance":
			{
				finishInstance(player, 0);
				break;
			}
			case "33944-03.html":
			{
				if (qs.isCond(6))
				{
					showOnScreenMsg(player, NpcStringId.FIGHT_USING_SKILLS, ExShowScreenMessage.TOP_CENTER, 10000);
				}
				else
				{
					showOnScreenMsg(player, NpcStringId.ATTACK_THE_MONSTER, ExShowScreenMessage.TOP_CENTER, 10000);
				}
				
				htmltext = event;
				break;
			}
			case "33944-07.html":
			{
				if (qs.isCond(5))
				{
					qs.setCond(6, true);
					showOnScreenMsg(player, NpcStringId.FIGHT_USING_SKILLS, ExShowScreenMessage.TOP_CENTER, 10000);
					world.spawnGroup("Ratel");
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It returns the name of the HTML file to display.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles the dialogue logic when a player talks to an {@code Npc}.<br>
	 * It checks the current quest state and updates progress based on conditions.<br>
	 * This method may spawn monsters, give rewards, or show tutorial windows.
	 * @param npc The {@code Npc} that the player is interacting with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return The path to the HTML file to be displayed to the player.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10735_ASpecialPower.class.getSimpleName());
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		final Instance world = player.getInstanceWorld();
		String htmltext = getNoQuestMsg(player);
		
		if (qs.isStarted())
		{
			switch (qs.getCond())
			{
				case 1:
				{
					qs.setCond(2, true);
					world.spawnGroup("Floato");
					htmltext = "33944-01.html";
					break;
				}
				case 2:
				case 4:
				case 6:
				{
					htmltext = "33944-02.html";
					break;
				}
				case 3:
				{
					if (qs.getInt("shots") == 1)
					{
						qs.setCond(4, true);
						world.spawnGroup("Floato2");
						htmltext = "33944-05.html";
					}
					else
					{
						qs.set("shots", 1);
						giveItems(player, NG_SPIRITSHOTS_REWARD, 150);
						showOnScreenMsg(player, NpcStringId.AUTOMATE_SOULSHOT_AS_SHOWN_IN_THE_TUTORIAL, ExShowScreenMessage.TOP_CENTER, 10000);
						player.sendPacket(new TutorialShowHtml(npc.getObjectId(), "..\\L2Text\\QT_003_bullet_01.htm", TutorialShowHtml.LARGE_WINDOW));
						htmltext = "33944-04.html";
						if (player.getLevel() < 5)
						{
							addExpAndSp(player, EXP_REWARD, SP_REWARD);
						}
					}
					break;
				}
				case 5:
				{
					player.sendPacket(new TutorialShowHtml(npc.getObjectId(), "..\\L2Text\\QT_004_skill_01.htm", TutorialShowHtml.LARGE_WINDOW));
					htmltext = "33944-06.html";
					break;
				}
				case 7:
				{
					htmltext = "33944-08.html";
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic when a {@code Player} attacks an {@code Npc}.<br>
	 * This method checks if a specific {@code Skill} is used.<br>
	 * It applies extra damage to certain targets based on their maximum health.
	 * @param npc The {@code Npc} being attacked.
	 * @param player The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt by the attack.
	 * @param isSummon Indicates if the attacker is a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isSummon, Skill skill)
	{
		if (skill != null)
		{
			if (!npc.isDead() && (npc.getId() == RATEL))
			{
				final double dmg = npc.getMaxHp() * 0.5;
				npc.reduceCurrentHp(dmg, player, null);
			}
		}
	}
	
	/**
	 * Handles logic when a monster is killed by a player.<br>
	 * This method updates the quest state based on the specific NPC killed.<br>
	 * It also displays messages to the player for certain targets.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the target was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		final QuestState qs = player.getQuestState(Q10735_ASpecialPower.class.getSimpleName());
		if (qs != null)
		{
			switch (npc.getId())
			{
				case FLOATO:
				case FLOATO2:
				{
					onKillStateChange(player, qs);
					break;
				}
				case RATEL:
				{
					onKillStateChange(player, qs);
					showOnScreenMsg(player, NpcStringId.TALK_TO_AYANTHE_TO_LEAVE_THE_TRAINING_GROUNDS, ExShowScreenMessage.TOP_CENTER, 10000);
					break;
				}
			}
		}
	}
	
	/**
	 * Updates the quest progress when a monster is killed.<br>
	 * This method tracks the kill count and triggers rewards or sounds.<br>
	 * It also updates the NPC log for the player.
	 * @param player The {@code Player} who performed the action.
	 * @param qs The current {@code QuestState} of the quest.
	 */
	private void onKillStateChange(Player player, QuestState qs)
	{
		int _killCount = qs.getMemoStateEx(Q10735_ASpecialPower.KILL_COUNT) + 1;
		if (_killCount >= 2)
		{
			qs.setCond(qs.getCond() + 1, true);
			playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
			_killCount = 0;
		}
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		qs.setMemoStateEx(Q10735_ASpecialPower.KILL_COUNT, _killCount);
		qs.getQuest().sendNpcLogList(player);
	}
	
	/**
	 * This is the entry point for the {@code FaeronTrainingGrounds1} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new FaeronTrainingGrounds1();
	}
}
