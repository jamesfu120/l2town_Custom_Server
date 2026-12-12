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
package quests.Q10814_BefittingOfTheStatus;

import java.util.Arrays;
import java.util.List;

import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;

import quests.Q10811_ExaltedOneWhoFacesTheLimit.Q10811_ExaltedOneWhoFacesTheLimit;

/**
 * Befitting of the Status (10814)
 * @author Gladicek, St3eT, Mobius
 */
public class Q10814_BefittingOfTheStatus extends Quest
{
	// Npc
	private static final int GALLADUCCI = 30097;
	
	// Items
	private static final int REPLICA_TIARA = 37804;
	private static final int GALLADUCI_RODEMAI_CERTIFICATE = 45625;
	private static final int[] HATS =
	{
		6844, // Lady's Hairpin
		8184, // Party Hat
		7696, // Daisy Hairpin
		8185, // Chapeau
		6846, // Monocle
		7681, // Outlaw's Eyepatch
		7695, // Forget-me-not Hairpin
		7682, // Maiden's Hairpin
		8916, // Eyepatch
		8188, // Little Angel Wings
		8186, // Artisan's Goggles
		5808, // Party Mask
		8189, // Fairy Antennae
		21892, // Pirate King Hat
		6845, // Pirate's Eyepatch
		13490, // Arrow-pierced Apple
	};
	
	// Misc
	private static final int MIN_LEVEL = 99;
	
	public Q10814_BefittingOfTheStatus()
	{
		super(10814);
		addStartNpc(GALLADUCCI);
		addTalkId(GALLADUCCI);
		addCondMinLevel(MIN_LEVEL, "30097-09.htm");
		addCondStartedQuest(Q10811_ExaltedOneWhoFacesTheLimit.class.getSimpleName(), "30097-05.htm");
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "30097-02.htm":
			case "30097-03.htm":
			case "30097-06.html":
			{
				htmltext = event;
				break;
			}
			case "30097-04.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "30097-08.html":
			{
				if (qs.isCond(6))
				{
					if ((player.getLevel() >= MIN_LEVEL))
					{
						giveItems(player, REPLICA_TIARA, 1);
						giveItems(player, GALLADUCI_RODEMAI_CERTIFICATE, 1);
						qs.exitQuest(false, true);
						
						final Quest mainQ = ScriptManager.getInstance().getScript(Q10811_ExaltedOneWhoFacesTheLimit.class.getSimpleName());
						if (mainQ != null)
						{
							mainQ.notifyEvent("SUBQUEST_FINISHED_NOTIFY", npc, player);
						}
						
						htmltext = event;
						break;
					}
					
					htmltext = getNoQuestLevelRewardMsg(player);
				}
				break;
			}
			case "showItemList":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				htmltext = generateItemListHtml(player, npc);
				break;
			}
			default:
			{
				if (event.startsWith("insertItem_"))
				{
					final int itemId = Integer.parseInt(event.replace("insertItem_", ""));
					if (ArrayUtil.contains(HATS, itemId))
					{
						if (hasQuestItems(player, itemId))
						{
							for (int i = 1; i < 5; i++)
							{
								final int slotValue = qs.getMemoStateEx(i);
								if (slotValue != 0)
								{
									continue;
								}
								
								qs.setMemoStateEx(i, itemId);
								break;
							}
							
							takeItems(player, itemId, 1);
							if (qs.getCond() < 6)
							{
								// qs.setCond(qs.getCond() + 1);
								qs.setCond(6);
							}
							
							switch (qs.getCond())
							{
								case 2:
								{
									htmltext = "next-item-01.html";
									break;
								}
								case 3:
								{
									htmltext = "next-item-02.html";
									break;
								}
								case 4:
								{
									htmltext = "next-item-03.html";
									break;
								}
								case 5:
								{
									htmltext = "next-item-04.html";
									break;
								}
								case 6:
								{
									htmltext = "30097-07.html";
									break;
								}
							}
						}
						else
						{
							htmltext = "no-item.html";
						}
					}
				}
			}
		}
		
		return htmltext;
	}
	
	private String generateItemListHtml(Player player, Npc npc)
	{
		String html = null;
		final QuestState qs = getQuestState(player, false);
		if (qs != null)
		{
			final String htmlfile;
			switch (qs.getCond())
			{
				case 1:
				{
					htmlfile = "list-01.html";
					break;
				}
				case 2:
				{
					htmlfile = "list-02.html";
					break;
				}
				case 3:
				{
					htmlfile = "list-03.html";
					break;
				}
				case 4:
				{
					htmlfile = "list-04.html";
					break;
				}
				case 5:
				{
					htmlfile = "list-05.html";
					break;
				}
				default:
				{
					htmlfile = "list-01.html";
				}
			}
			
			final NpcHtmlMessage htmlFile = getNpcHtmlMessage(player, npc, htmlfile);
			final StringBuilder sb = new StringBuilder();
			if (htmlFile != null)
			{
				for (int i = 1; i < 5; i++)
				{
					final int itemId = qs.getMemoStateEx(i);
					final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
					if (item != null)
					{
						htmlFile.replace("%slot" + i + "%", item.getName());
					}
				}
				
				final List<Integer> itemList = Arrays.asList(qs.getMemoStateEx(1), qs.getMemoStateEx(2), qs.getMemoStateEx(3), qs.getMemoStateEx(4), qs.getMemoStateEx(5));
				for (int itemId : HATS)
				{
					if (!itemList.contains(itemId))
					{
						final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
						if (item != null)
						{
							sb.append("<Button ALIGN=LEFT ICON=\"NORMAL\" action=\"bypass -h Script Q10814_BefittingOfTheStatus insertItem_" + itemId + "\">" + item.getName() + "</Button>");
						}
					}
				}
				
				htmlFile.replace("%itemList%", sb.toString());
				html = htmlFile.getHtml();
			}
		}
		
		return html;
	}
	
	private NpcHtmlMessage getNpcHtmlMessage(Player player, Npc npc, String fileName)
	{
		final String text = getHtm(player, fileName);
		if (text == null)
		{
			LOGGER.info("Cannot find HTML file for " + Q10814_BefittingOfTheStatus.class.getSimpleName() + " Quest: " + fileName);
			return null;
		}
		
		final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
		html.setHtml(text);
		return html;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "30097-01.htm";
				break;
			}
			case State.STARTED:
			{
				if ((qs.getCond() >= 1) && (qs.getCond() < 6))
				{
					htmltext = generateItemListHtml(player, npc);
				}
				else if (qs.isCond(6))
				{
					htmltext = "30097-07.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
}
