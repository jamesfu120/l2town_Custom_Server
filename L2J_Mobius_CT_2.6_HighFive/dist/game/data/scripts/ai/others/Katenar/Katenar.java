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
package ai.others.Katenar;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import quests.Q00065_CertifiedSoulBreaker.Q00065_CertifiedSoulBreaker;

/**
 * This class defines the artificial intelligence behavior for the {@code Katenar} NPC.<br>
 * It is specifically used for the quest {@code Q00065_CertifiedSoulBreaker}.
 * @author ivantotov
 */
public class Katenar extends Script
{
	// NPC
	private static final int KATENAR = 32242;
	
	// Item
	private static final int SEALED_DOCUMENT = 9803;
	
	/**
	 * Private constructor for the {@code Katenar} class.<br>
	 * This prevents other classes from creating new instances of this script.
	 */
	private Katenar()
	{
		addStartNpc(KATENAR);
		addTalkId(KATENAR);
		addFirstTalkId(KATENAR);
		addSpawnId(KATENAR);
	}
	
	/**
	 * Handles specific events for the {@code Katenar} script.<br>
	 * It processes logic based on the provided {@code event} string.<br>
	 * This method manages NPC spawning and dialogue actions.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code String} containing HTML text, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
		final String htmltext = null;
		switch (event)
		{
			case "GOOD_LUCK":
			{
				final QuestState qs = player.getQuestState(Q00065_CertifiedSoulBreaker.class.getSimpleName());
				if (qs.isMemoState(14))
				{
					if ((npc0 != null) && !npc.getVariables().getBoolean("SPAWNED", false))
					{
						npc0.getVariables().set("SPAWNED", false);
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.GOOD_LUCK);
					}
					
					npc.deleteMe();
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Removes the {@code Npc} when its creation timer ends.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Npc npc0 = npc.getVariables().getObject("npc0", Npc.class);
		switch (event)
		{
			case "CREATED_50":
			{
				if ((npc0 != null) && !npc.getVariables().getBoolean("SPAWNED", false))
				{
					npc0.getVariables().set("SPAWNED", false);
				}
				
				npc.deleteMe();
				break;
			}
		}
	}
	
	/**
	 * Handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It checks the quest progress for {@code Q00065_CertifiedSoulBreaker}.<br>
	 * The method returns the appropriate HTML text based on the current memo state.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return The name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player talker)
	{
		final QuestState qs = talker.getQuestState(Q00065_CertifiedSoulBreaker.class.getSimpleName());
		String htmltext = getNoQuestMsg(talker);
		final int memoState = qs.getMemoState();
		switch (memoState)
		{
			case 12:
			{
				htmltext = "32242-01.html";
				break;
			}
			case 13:
			{
				final Player player = npc.getVariables().getObject("player0", Player.class);
				if (player == talker)
				{
					qs.setMemoState(14);
					qs.setCond(13, true);
					htmltext = "32242-02.html";
				}
				else
				{
					qs.setMemoState(14);
					qs.setCond(13, true);
					htmltext = "32242-03.html";
				}
				
				if (!hasQuestItems(player, SEALED_DOCUMENT))
				{
					giveItems(player, SEALED_DOCUMENT, 1);
				}
				break;
			}
			case 14:
			{
				htmltext = "32242-04.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This method is called when the {@code Npc} spawns.<br>
	 * It starts a quest timer for the NPC.<br>
	 * It checks if a {@code Player} is linked to the NPC and sends a message if they exist.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startScriptTimer("CREATED_50", 50000, npc);
		final Player player = npc.getVariables().getObject("player0", Player.class);
		if (player != null)
		{
			npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_AM_LATE);
		}
	}
	
	/**
	 * This is the entry point for the {@code Katenar} script.<br>
	 * It initializes a new instance of the {@code Katenar} class.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Katenar();
	}
}
