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
package ai.areas.Gracia.AI.NPC.DestroyedTumors;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the script logic for {@code DestroyedTumors} NPCs in the Gracia area.<br>
 * It manages specific behaviors and interactions for these entities within the game world.
 * @author LordWinter, Mobius
 */
public class DestroyedTumors extends Script
{
	private final long warpTimer = System.currentTimeMillis();
	
	/**
	 * Initializes the {@code DestroyedTumors} script.<br>
	 * This constructor registers the required NPCs and talk IDs for the quest.
	 */
	public DestroyedTumors()
	{
		addStartNpc(32535);
		addFirstTalkId(32535);
		addTalkId(32535);
		
		addStartNpc(32536);
		addFirstTalkId(32536);
		addTalkId(32536);
	}
	
	/**
	 * Handles specific events for the Destroyed Tumors quest.<br>
	 * It determines which HTML text to display based on the event type, world ID, and player status.
	 * @param event The name of the event triggered by the player.
	 * @param npc The {@code Npc} object involved in the interaction.
	 * @param player The {@code Player} object interacting with the NPC.
	 * @return The filename of the HTML text to be displayed.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = event;
		
		QuestState st = player.getQuestState(getName());
		if (st == null)
		{
			st = newQuestState(player);
		}
		
		final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		
		if ((world != null) && (world.getTemplateId() == 119))
		{
			if (event.equalsIgnoreCase("examine_tumor"))
			{
				final Party party = player.getParty();
				if ((party == null) || (party.getLeader() != player))
				{
					htmltext = "32535-2.htm";
				}
				else
				{
					htmltext = "32535-1.htm";
				}
			}
			else if (event.equalsIgnoreCase("showcheckpage"))
			{
				if (player.getInventory().getItemByItemId(13797) == null)
				{
					htmltext = "32535-6.htm";
				}
				else if ((warpTimer + 60000) > System.currentTimeMillis())
				{
					htmltext = "32535-4.htm";
				}
				else if (world.getParameters().getInt("tag", 0) <= 0)
				{
					htmltext = "32535-3.htm";
				}
				else
				{
					htmltext = "32535-5a.htm";
				}
			}
		}
		else if ((world != null) && (world.getTemplateId() == 120))
		{
			if (event.equalsIgnoreCase("examine_tumor"))
			{
				final Party party = player.getParty();
				if ((party == null) || (party.getLeader() != player))
				{
					htmltext = "32535-2.htm";
				}
				else
				{
					htmltext = "32535-1.htm";
				}
			}
			else if (event.equalsIgnoreCase("showcheckpage"))
			{
				if (player.getInventory().getItemByItemId(13797) == null)
				{
					htmltext = "32535-6.htm";
				}
				else if ((warpTimer + 60000) > System.currentTimeMillis())
				{
					htmltext = "32535-4.htm";
				}
				else if (world.getParameters().getInt("tag", 0) <= 0)
				{
					htmltext = "32535-3.htm";
				}
				else
				{
					htmltext = "32535-5b.htm";
				}
			}
		}
		else if ((world != null) && (world.getTemplateId() == 121))
		{
			if (event.equalsIgnoreCase("examine_tumor"))
			{
				final int npcId = npc.getId();
				if (npcId == 32536)
				{
					final Party party = player.getParty();
					if ((party == null) || (party.getLeader() != player))
					{
						htmltext = "32536-2.htm";
					}
					else
					{
						htmltext = "32536-1.htm";
					}
				}
				
				if (npcId == 32535)
				{
					final Party party = player.getParty();
					if ((party == null) || (party.getLeader() != player))
					{
						htmltext = "32535-2.htm";
					}
					else
					{
						htmltext = "32535-7.htm";
					}
				}
			}
			else if (event.equalsIgnoreCase("showcheckpage"))
			{
				if (player.getInventory().getItemByItemId(13797) == null)
				{
					htmltext = "32535-6.htm";
				}
				else if ((warpTimer + 60000) > System.currentTimeMillis())
				{
					htmltext = "32535-4.htm";
				}
				else if (world.getParameters().getInt("tag", 0) <= 0)
				{
					htmltext = "32535-3.htm";
				}
				else
				{
					htmltext = "32535-5.htm";
				}
			}
			else if (event.equalsIgnoreCase("reenter"))
			{
				final Item item = player.getInventory().getItemByItemId(13797);
				if ((item == null) || (item.getCount() < 3))
				{
					htmltext = "32535-6.htm";
				}
				else
				{
					htmltext = "32535-8.htm";
				}
			}
		}
		else if ((world != null) && (world.getTemplateId() == 122))
		{
			if (event.equalsIgnoreCase("examine_tumor"))
			{
				if (npc.getId() == 32535)
				{
					htmltext = "32535-4.htm";
				}
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the dialogue for a player's first interaction with an {@code Npc}.<br>
	 * It checks the {@code Npc} ID to determine which HTML file to display.<br>
	 * The method also ensures the player has a valid {@code QuestState}.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return The name of the HTML file to display, or an empty string if no match is found.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		QuestState st = player.getQuestState(getName());
		if (st == null)
		{
			st = newQuestState(player);
		}
		
		final int npcId = npc.getId();
		if (npcId == 32535)
		{
			return "32535.htm";
		}
		
		if (npcId == 32536)
		{
			return "32536.htm";
		}
		
		return "";
	}
}
