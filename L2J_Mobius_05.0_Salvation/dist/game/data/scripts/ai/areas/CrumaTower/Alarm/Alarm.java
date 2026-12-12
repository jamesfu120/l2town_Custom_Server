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
package ai.areas.CrumaTower.Alarm;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.variables.NpcVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import quests.Q00184_ArtOfPersuasion.Q00184_ArtOfPersuasion;
import quests.Q00185_NikolasCooperation.Q00185_NikolasCooperation;

/**
 * This class handles the alarm AI logic.<br>
 * It is used for quests {@code 184} and {@code 185}.
 * @author Zoey76
 */
public class Alarm extends Script
{
	// NPC
	private static final int ALARM = 32367;
	
	// Misc
	private static final int ART_OF_PERSUASION_ID = 184;
	private static final int NIKOLAS_COOPERATION_ID = 185;
	
	/**
	 * Initializes the {@code Alarm} script.<br>
	 * This constructor registers all necessary NPC IDs for the quest scripts.
	 */
	private Alarm()
	{
		addStartNpc(ALARM);
		addTalkId(ALARM);
		addFirstTalkId(ALARM);
		addSpawnId(ALARM);
	}
	
	/**
	 * Handles various events for the alarm script.<br>
	 * It manages quest timers, NPC broadcasts, and HTML text responses.<br>
	 * This method updates quest states based on specific event triggers.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} interacting with the script.
	 * @return The HTML text to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final Player player0 = npc.getVariables().getObject("player0", Player.class);
		final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
		switch (event)
		{
			case "32367-184_04.html":
			case "32367-184_06.html":
			case "32367-184_08.html":
			{
				htmltext = event;
				break;
			}
			case "2":
			{
				if (player0 == player)
				{
					if (verifyMemoState(player, ART_OF_PERSUASION_ID, 3))
					{
						htmltext = "32367-184_02.html";
					}
					else if (verifyMemoState(player, NIKOLAS_COOPERATION_ID, 3))
					{
						htmltext = "32367-185_02.html";
					}
				}
				break;
			}
			case "3":
			{
				if (verifyMemoState(player, ART_OF_PERSUASION_ID, 3))
				{
					setMemoStateEx(player, ART_OF_PERSUASION_ID, 1, 1);
					htmltext = "32367-184_04.html";
				}
				else if (verifyMemoState(player, NIKOLAS_COOPERATION_ID, 3))
				{
					setMemoStateEx(player, NIKOLAS_COOPERATION_ID, 1, 1);
					htmltext = "32367-185_04.html";
				}
				break;
			}
			case "4":
			{
				if (verifyMemoState(player, ART_OF_PERSUASION_ID, 3))
				{
					setMemoStateEx(player, ART_OF_PERSUASION_ID, 1, getMemoStateEx(player, ART_OF_PERSUASION_ID, 1) + 1);
					htmltext = "32367-184_06.html";
				}
				else if (verifyMemoState(player, NIKOLAS_COOPERATION_ID, 3))
				{
					setMemoStateEx(player, NIKOLAS_COOPERATION_ID, 1, getMemoStateEx(player, NIKOLAS_COOPERATION_ID, 1) + 1);
					htmltext = "32367-185_06.html";
				}
				break;
			}
			case "5":
			{
				if (verifyMemoState(player, ART_OF_PERSUASION_ID, 3))
				{
					setMemoStateEx(player, ART_OF_PERSUASION_ID, 1, getMemoStateEx(player, ART_OF_PERSUASION_ID, 1) + 1);
					htmltext = "32367-184_08.html";
				}
				else if (verifyMemoState(player, NIKOLAS_COOPERATION_ID, 3))
				{
					setMemoStateEx(player, NIKOLAS_COOPERATION_ID, 1, getMemoStateEx(player, NIKOLAS_COOPERATION_ID, 1) + 1);
					htmltext = "32367-185_08.html";
				}
				break;
			}
			case "6":
			{
				if (verifyMemoState(player, ART_OF_PERSUASION_ID, 3))
				{
					final int i0 = getMemoStateEx(player, ART_OF_PERSUASION_ID, 1);
					if (i0 >= 3)
					{
						if ((npc0 != null) && npc0.getVariables().getBoolean("SPAWNED"))
						{
							npc0.getVariables().set("SPAWNED", false);
						}
						
						setMemoState(player, ART_OF_PERSUASION_ID, 4);
						htmltext = "32367-184_09.html";
						npc.deleteMe();
					}
					else
					{
						setMemoStateEx(player, ART_OF_PERSUASION_ID, 1, 0);
						htmltext = "32367-184_10.html";
					}
				}
				else if (verifyMemoState(player, NIKOLAS_COOPERATION_ID, 3))
				{
					final int i0 = getMemoStateEx(player, NIKOLAS_COOPERATION_ID, 1);
					if (i0 >= 3)
					{
						if ((npc0 != null) && npc0.getVariables().getBoolean("SPAWNED"))
						{
							npc0.getVariables().set("SPAWNED", false);
						}
						
						setMemoState(player, NIKOLAS_COOPERATION_ID, 4);
						htmltext = "32367-185_09.html";
						npc.deleteMe();
					}
					else
					{
						setMemoStateEx(player, NIKOLAS_COOPERATION_ID, 1, 0);
						htmltext = "32367-185_10.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the timers of the alarm script.<br>
	 * It manages the self-destruct countdown and the crushing of the recorder.
	 * @param event The name of the timer to trigger.
	 * @param npc The {@code Npc} instance triggering the timer.
	 * @param player The {@code Player} involved in the timer.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final NpcVariables variables = npc.getVariables();
		final Player player0 = variables.getObject("player0", Player.class);
		final Npc npc0 = variables.getObject("npc0", Npc.class);
		switch (event)
		{
			case "SELF_DESTRUCT_IN_60":
			{
				startScriptTimer("SELF_DESTRUCT_IN_30", 30000, npc);
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_ALARM_WILL_SELF_DESTRUCT_IN_60_SECONDS_ENTER_PASSCODE_TO_OVERRIDE);
				break;
			}
			case "SELF_DESTRUCT_IN_30":
			{
				startScriptTimer("SELF_DESTRUCT_IN_10", 20000, npc);
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_ALARM_WILL_SELF_DESTRUCT_IN_30_SECONDS_ENTER_PASSCODE_TO_OVERRIDE);
				break;
			}
			case "SELF_DESTRUCT_IN_10":
			{
				startScriptTimer("RECORDER_CRUSHED", 10000, npc);
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_ALARM_WILL_SELF_DESTRUCT_IN_10_SECONDS_ENTER_PASSCODE_TO_OVERRIDE);
				break;
			}
			case "RECORDER_CRUSHED":
			{
				if (npc0 != null)
				{
					final NpcVariables deviceVariables = npc0.getVariables();
					if (deviceVariables.getBoolean("SPAWNED"))
					{
						deviceVariables.set("SPAWNED", false);
						if (player0 != null)
						{
							npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.RECORDER_CRUSHED);
							if (verifyMemoState(player0, ART_OF_PERSUASION_ID, -1))
							{
								setMemoState(player0, ART_OF_PERSUASION_ID, 5);
							}
							else if (verifyMemoState(player0, NIKOLAS_COOPERATION_ID, -1))
							{
								setMemoState(player0, NIKOLAS_COOPERATION_ID, 5);
							}
						}
					}
				}
				
				npc.deleteMe();
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	/**
	 * Handles the initial dialogue when a player speaks to an {@code Npc}.<br>
	 * It determines which HTML text to display based on quest progress.<br>
	 * The method checks if the {@code talker} has completed specific quest milestones.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return The name of the HTML file to be displayed as a string.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player talker)
	{
		String htmltext = getNoQuestMsg(talker);
		if (verifyMemoState(talker, ART_OF_PERSUASION_ID, 3) || verifyMemoState(talker, NIKOLAS_COOPERATION_ID, 3))
		{
			final Player player = npc.getVariables().getObject("player0", Player.class);
			if (player == talker)
			{
				htmltext = "32367-01.html";
			}
			else
			{
				htmltext = "32367-02.html";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method is called when the {@code Npc} spawns.<br>
	 * It resets and starts a self-destruct timer for the quest.<br>
	 * It also broadcasts an alert message to nearby players.<br>
	 * If a player is linked to the NPC, it plays a siren sound.
	 * @param npc The {@code Npc} instance that was spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("SELF_DESTRUCT_IN_60", 60000, npc);
		npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.INTRUDER_ALERT_THE_ALARM_WILL_SELF_DESTRUCT_IN_2_MINUTES);
		final Player player = npc.getVariables().getObject("player0", Player.class);
		if (player != null)
		{
			playSound(player, QuestSound.ITEMSOUND_SIREN);
		}
	}
	
	/**
	 * Checks if a player has reached a specific quest memo state.<br>
	 * This method validates the progress for specific quest IDs.<br>
	 * It returns {@code true} if the state is valid or if the state is less than {@code 0}.
	 * @param player The {@code Player} object to check.
	 * @param questId The unique identifier for the quest.
	 * @param memoState The specific state value to verify.
	 * @return {@code true} if the state is valid, otherwise {@code false}.
	 */
	private static boolean verifyMemoState(Player player, int questId, int memoState)
	{
		QuestState qs = null;
		switch (questId)
		{
			case ART_OF_PERSUASION_ID:
			{
				qs = player.getQuestState(Q00184_ArtOfPersuasion.class.getSimpleName());
				break;
			}
			case NIKOLAS_COOPERATION_ID:
			{
				qs = player.getQuestState(Q00185_NikolasCooperation.class.getSimpleName());
				break;
			}
		}
		
		return (qs != null) && ((memoState < 0) || qs.isMemoState(memoState));
	}
	
	/**
	 * Updates the memo state for a specific quest.<br>
	 * This method identifies the correct {@code QuestState} based on the provided {@code questId}.<br>
	 * It then applies the new {@code memoState} to that quest object.
	 * @param player The {@code Player} whose quest progress is being updated.
	 * @param questId The unique identifier for the quest.
	 * @param memoState The new state value to assign to the quest.
	 */
	private void setMemoState(Player player, int questId, int memoState)
	{
		QuestState qs = null;
		switch (questId)
		{
			case ART_OF_PERSUASION_ID:
			{
				qs = player.getQuestState(Q00184_ArtOfPersuasion.class.getSimpleName());
				break;
			}
			case NIKOLAS_COOPERATION_ID:
			{
				qs = player.getQuestState(Q00185_NikolasCooperation.class.getSimpleName());
				break;
			}
		}
		
		if (qs != null)
		{
			qs.setMemoState(memoState);
		}
	}
	
	/**
	 * Retrieves the extended memo state for a specific quest and slot.<br>
	 * It checks if the player has the required quest active.<br>
	 * If the quest is not found, it returns -1.
	 * @param player The {@code Player} object to check.
	 * @param questId The unique identifier for the quest.
	 * @param slot The specific slot index for the memo state.
	 * @return The integer value of the extended memo state or -1 if null.
	 */
	private static int getMemoStateEx(Player player, int questId, int slot)
	{
		QuestState qs = null;
		switch (questId)
		{
			case ART_OF_PERSUASION_ID:
			{
				qs = player.getQuestState(Q00184_ArtOfPersuasion.class.getSimpleName());
				break;
			}
			case NIKOLAS_COOPERATION_ID:
			{
				qs = player.getQuestState(Q00185_NikolasCooperation.class.getSimpleName());
				break;
			}
		}
		
		return (qs != null) ? qs.getMemoStateEx(slot) : -1;
	}
	
	/**
	 * Updates the extended memory state for a specific quest.<br>
	 * This method identifies the correct {@code QuestState} based on the provided {@code questId}.<br>
	 * It then applies the new value to the specified slot.
	 * @param player The {@code Player} whose quest data is being updated.
	 * @param questId The unique identifier for the quest.
	 * @param slot The specific memory slot index to update.
	 * @param memoStateEx The new integer value to store in the memory slot.
	 */
	private void setMemoStateEx(Player player, int questId, int slot, int memoStateEx)
	{
		QuestState qs = null;
		switch (questId)
		{
			case ART_OF_PERSUASION_ID:
			{
				qs = player.getQuestState(Q00184_ArtOfPersuasion.class.getSimpleName());
				break;
			}
			case NIKOLAS_COOPERATION_ID:
			{
				qs = player.getQuestState(Q00185_NikolasCooperation.class.getSimpleName());
				break;
			}
		}
		
		if (qs != null)
		{
			qs.setMemoStateEx(slot, memoStateEx);
		}
	}
	
	/**
	 * This is the entry point for the {@code Alarm} class.<br>
	 * It initializes a new instance of the {@code Alarm} script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Alarm();
	}
}
