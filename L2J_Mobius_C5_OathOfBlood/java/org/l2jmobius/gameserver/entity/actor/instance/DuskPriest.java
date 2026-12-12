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
package org.l2jmobius.gameserver.entity.actor.instance;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.InstanceType;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.mechanics.sevensigns.SevenSigns;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Represents the {@code DuskPriest} instance actor.<br>
 * This class handles the specific behavior and logic for this unique NPC type.<br>
 * It extends the base functionality provided by {@code SignsPriest}.
 */
public class DuskPriest extends SignsPriest
{
	/**
	 * Creates a new instance of a {@code DuskPriest}.<br>
	 * This constructor initializes the entity using the provided template.<br>
	 * It also sets the specific {@code InstanceType} for this actor.
	 * @param template The {@code NpcTemplate} used to create the priest.
	 */
	public DuskPriest(NpcTemplate template)
	{
		super(template);
		setInstanceType(InstanceType.DuskPriest);
	}
	
	/**
	 * Handles feedback when a player uses a bypass command.<br>
	 * This method checks if the {@code command} starts with "Chat".<br>
	 * If it does, it opens the chat window for the {@code player}.<br>
	 * Otherwise, it passes the command to the superclass.
	 * @param player The {@code Player} who sent the command.
	 * @param command The string content of the bypass command.
	 */
	@Override
	public void onBypassFeedback(Player player, String command)
	{
		if (command.startsWith("Chat"))
		{
			showChatWindow(player);
		}
		else
		{
			super.onBypassFeedback(player, command);
		}
	}
	
	/**
	 * Displays the appropriate chat window to a player.<br>
	 * The content of the window depends on the current game period and cabal status.<br>
	 * It sends an {@code ActionFailed} packet before showing the HTML message.
	 * @param player The {@code Player} who will view the chat window.
	 */
	@Override
	public void showChatWindow(Player player)
	{
		player.sendPacket(ActionFailed.STATIC_PACKET);
		
		String filename = SevenSigns.SEVEN_SIGNS_HTML_PATH;
		final int sealGnosisOwner = SevenSigns.getInstance().getSealOwner(SevenSigns.SEAL_GNOSIS);
		final int playerCabal = SevenSigns.getInstance().getPlayerCabal(player.getObjectId());
		final boolean isSealValidationPeriod = SevenSigns.getInstance().isSealValidationPeriod();
		final boolean isCompResultsPeriod = SevenSigns.getInstance().isCompResultsPeriod();
		final int recruitPeriod = SevenSigns.getInstance().getCurrentPeriod();
		final int compWinner = SevenSigns.getInstance().getCabalHighestScore();
		
		switch (playerCabal)
		{
			case SevenSigns.CABAL_DUSK:
			{
				if (isCompResultsPeriod)
				{
					filename += "dusk_priest_5.htm";
				}
				else if (recruitPeriod == 0)
				{
					filename += "dusk_priest_6.htm";
				}
				else if (isSealValidationPeriod)
				{
					switch (compWinner)
					{
						case SevenSigns.CABAL_DUSK:
						{
							if (compWinner != sealGnosisOwner)
							{
								filename += "dusk_priest_2c.htm";
							}
							else
							{
								filename += "dusk_priest_2a.htm";
							}
							break;
						}
						case SevenSigns.CABAL_NULL:
						{
							filename += "dusk_priest_2d.htm";
							break;
						}
						default:
						{
							filename += "dusk_priest_2b.htm";
							break;
						}
					}
				}
				else
				{
					filename += "dusk_priest_1b.htm";
				}
				break;
			}
			case SevenSigns.CABAL_DAWN:
			{
				if (isSealValidationPeriod)
				{
					filename += "dusk_priest_3a.htm";
				}
				else
				{
					filename += "dusk_priest_3b.htm";
				}
				break;
			}
			default:
			{
				if (isCompResultsPeriod)
				{
					filename += "dusk_priest_5.htm";
				}
				else if (recruitPeriod == 0)
				{
					filename += "dusk_priest_6.htm";
				}
				else if (isSealValidationPeriod)
				{
					switch (compWinner)
					{
						case SevenSigns.CABAL_DUSK:
						{
							filename += "dusk_priest_4.htm";
							break;
						}
						case SevenSigns.CABAL_NULL:
						{
							filename += "dusk_priest_2d.htm";
							break;
						}
						default:
						{
							filename += "dusk_priest_2b.htm";
							break;
						}
					}
				}
				else
				{
					filename += "dusk_priest_1a.htm";
				}
				break;
			}
		}
		
		final int objectId = getObjectId();
		final NpcHtmlMessage html = new NpcHtmlMessage(objectId);
		html.setFile(player, filename);
		html.replace("%objectId%", String.valueOf(objectId));
		player.sendPacket(html);
	}
}
