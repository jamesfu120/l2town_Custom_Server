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
package ai.others.Tutorial;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerBypass;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerCreate;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.ExTutorialShowId;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.TutorialCloseHtml;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;

/**
 * This class handles the logic for the in-game tutorial system.<br>
 * It manages the display of tutorial windows and associated instructions for players.
 * @author Gigi
 * @date 2019-08-21 - [21:06:44]
 */
public class Tutorial extends Script
{
	// Misc
	private static final String TUTORIAL_VAR = "TUTORIAL";
	
	/**
	 * Private constructor for the {@code Tutorial} class.<br>
	 * This prevents other classes from creating new instances of this script.
	 */
	private Tutorial()
	{
	}
	
	/**
	 * Handles the delayed tutorial window and the chat window voice.
	 * @param event The name of the timer triggered.
	 * @param npc Always {@code null}.
	 * @param player The {@code Player} receiving the tutorial.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SHOW_TUTORIAL":
			{
				final String html = getHtm(player, (player.getRace() == Race.ERTHEIA) ? "tutorial_01_ertheia.html" : "tutorial_01.html");
				player.sendPacket(new TutorialShowHtml(html));
				player.sendPacket(new ExTutorialShowId(5));
				break;
			}
			case "CHAT_WINDOW_VOICE":
			{
				player.sendPacket(new ExTutorialShowId(1));
				player.sendPacket(new PlaySound(2, "tutorial_voice_006", 0, 0, 0, 0, 0));
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when a player logs into the game.<br>
	 * This method checks if the player should receive a tutorial based on their race and category.<br>
	 * It schedules the delivery of tutorial HTML packets after a delay.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		if (player.isInCategory(CategoryType.ALLOWED_BALTHUS_CLASSES))
		{
			return;
		}
		
		if (player.getVariables().getInt(TUTORIAL_VAR, 0) == 0)
		{
			startScriptTimer("SHOW_TUTORIAL", 26000L, player);
		}
	}
	
	/**
	 * Handles the logic when a player uses a bypass command.<br>
	 * This method checks if the command is {@code chat_window}.<br>
	 * If matched, it sends specific packets and updates the player variables.
	 * @param event The {@code OnPlayerBypass} event containing the player and command data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_BYPASS)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerBypass(OnPlayerBypass event)
	{
		final Player player = event.getPlayer();
		if (event.getCommand().equals("chat_window"))
		{
			startScriptTimer("CHAT_WINDOW_VOICE", 500L, player);
			player.getVariables().set(TUTORIAL_VAR, 1);
			player.sendPacket(TutorialCloseHtml.STATIC_PACKET);
		}
	}
	
	/**
	 * This method is called when a new player is created.<br>
	 * It checks if the tutorial is enabled in the configuration.<br>
	 * If enabled, it initializes the tutorial variable to {@code 0}.
	 * @param event The {@code OnPlayerCreate} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_CREATE)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerCreate(OnPlayerCreate event)
	{
		final Player player = event.getPlayer();
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		player.getVariables().set(TUTORIAL_VAR, 0);
	}
	
	/**
	 * This is the entry point for the {@code Tutorial} class.<br>
	 * It initializes a new instance of the {@code Tutorial} script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Tutorial();
	}
}
