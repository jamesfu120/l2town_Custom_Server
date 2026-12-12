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
package ai.others.MagicLampGenieLetter;

import java.util.Collection;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerBypass;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLevelChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPressTutorialMark;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowQuestionMark;

/**
 * Handles the logic for the {@code MagicLampGenieLetter} script.<br>
 * This class manages interactions related to the genie letter quest items.
 * @author Serenitty
 */
public class MagicLampGenieLetter extends Script
{
	// NPC
	private static final int GENIE_LAMP_NPC = 34369;
	
	// Item
	private static final ItemHolder GENIE_LAMP = new ItemHolder(97943, 1);
	
	// Misc
	private static final int LEVEL_MIN = 52;
	private static final String TUTORIAL_BYPASS = "Script MagicLampGenieLetter ";
	
	/**
	 * Initializes the {@code MagicLampGenieLetter} script.<br>
	 * This constructor registers the first talk ID for the genie lamp NPC.
	 */
	public MagicLampGenieLetter()
	{
		addFirstTalkId(GENIE_LAMP_NPC);
	}
	
	/**
	 * Handles specific events for the Magic Lamp script.<br>
	 * It processes logic for giving items and returning HTML text.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The HTML text to be displayed or the original event string.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		switch (event)
		{
			case "34369-0.html":
			{
				htmltext = event;
				break;
			}
			case "giveLamp":
			{
				if (player.getInventory().getAllItemsByItemId(GENIE_LAMP.getId()).isEmpty())
				{
					giveItems(player, GENIE_LAMP);
					htmltext = "34369-0.html";
				}
				else
				{
					htmltext = event;
				}
				break;
			}
			case "close":
			{
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to the NPC for the first time.<br>
	 * It checks if the {@code Player} has any active quests between IDs 401 and 469.<br>
	 * If a matching quest is found, it returns the second dialogue page.<br>
	 * Otherwise, it returns the first dialogue page.
	 * @param npc The {@code Npc} interacting with the player.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Collection<Quest> questList;
		questList = player.getAllActiveQuests();
		for (Quest quest : questList)
		{
			final int questId = quest.getId();
			if ((questId >= 401) && (questId <= 469))
			{
				return npc.getId() + "-2.html";
			}
		}
		
		return npc.getId() + "-1.html";
	}
	
	/**
	 * Handles the logic when a player uses a bypass command.<br>
	 * This method checks if the command starts with {@code TUTORIAL_BYPASS}.<br>
	 * If it does, it triggers the corresponding event for that player.
	 * @param event The {@code OnPlayerBypass} event containing the player and the command.
	 */
	@RegisterEvent(EventType.ON_PLAYER_BYPASS)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerBypass(OnPlayerBypass event)
	{
		final Player player = event.getPlayer();
		if (event.getCommand().startsWith(TUTORIAL_BYPASS))
		{
			notifyEvent(event.getCommand().replace(TUTORIAL_BYPASS, ""), null, player);
		}
	}
	
	/**
	 * Handles the logic when a player's level changes.<br>
	 * This method checks if the player meets the minimum level requirements.<br>
	 * It also verifies that the player does not already have the genie lamp item.<br>
	 * If all conditions are met, it sends a tutorial question mark packet to the player.
	 * @param event The {@code OnPlayerLevelChanged} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LEVEL_CHANGED)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		final Player player = event.getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((player.getLevel() < LEVEL_MIN))
		{
			return;
		}
		
		if (!player.getInventory().getAllItemsByItemId(GENIE_LAMP.getId()).isEmpty())
		{
			return;
		}
		
		player.sendPacket(new TutorialShowQuestionMark(220615, 1));
	}
	
	/**
	 * Handles logic when a player logs into the game.<br>
	 * It checks if the player meets the level and item requirements.<br>
	 * If all conditions are met, it sends a tutorial packet to the player.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((player.getLevel() < LEVEL_MIN))
		{
			return;
		}
		
		if (!player.getInventory().getAllItemsByItemId(GENIE_LAMP.getId()).isEmpty())
		{
			return;
		}
		
		player.sendPacket(new TutorialShowQuestionMark(220615, 1));
	}
	
	/**
	 * Handles the action when a player clicks on a specific tutorial mark.<br>
	 * This method checks if the {@code MarkId} matches the required value.<br>
	 * If it matches, it displays the corresponding HTML content to the player.
	 * @param event The {@code OnPlayerPressTutorialMark} event containing player and mark data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_PRESS_TUTORIAL_MARK)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerPressTutorialMark(OnPlayerPressTutorialMark event)
	{
		if (event.getMarkId() != 220615)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		final String html = getHtm(player, "34369-0.html");
		if (html != null)
		{
			showResult(player, html);
		}
	}
	
	/**
	 * This is the entry point for the {@code MagicLampGenieLetter} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new MagicLampGenieLetter();
	}
}
