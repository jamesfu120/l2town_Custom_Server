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
package quests.Q00034_InSearchOfCloth;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * In Search of Cloth (34)
 * @author malyelfik, Mobius
 */
public class Q00034_InSearchOfCloth extends Quest
{
	// NPCs
	private static final int RADIA = 30088;
	private static final int RALFORD = 30165;
	private static final int VARAN = 30294;
	
	// Monsters
	private static final int[] MOBS =
	{
		20560, // Trisalim Spider
		20561, // Trisalim Tarantula
	};
	
	// Items
	private static final int SUEDE = 1866;
	private static final int THREAD = 1868;
	private static final int MYSTERIOUS_CLOTH = 7076;
	private static final int SKEIN_OF_YARN = 7161;
	private static final int SPINNERET = 7528;
	
	// Misc
	private static final int MIN_LEVEL = 60;
	private static final int SPINNERET_COUNT = 10;
	private static final int SUEDE_COUNT = 3000;
	private static final int THREAD_COUNT = 5000;
	
	public Q00034_InSearchOfCloth()
	{
		super(34, "In Search of Cloth");
		addStartNpc(RADIA);
		addTalkId(RADIA, RALFORD, VARAN);
		addKillId(MOBS);
		registerQuestItems(SKEIN_OF_YARN, SPINNERET);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "30088-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "30294-02.html":
			{
				if (qs.getCond() != 1)
				{
					return null;
				}
				
				qs.setCond(2, true);
				break;
			}
			case "30088-06.html":
			{
				if (qs.getCond() != 2)
				{
					return null;
				}
				
				qs.setCond(3, true);
				break;
			}
			case "30165-02.html":
			{
				if (qs.getCond() != 3)
				{
					return null;
				}
				
				qs.setCond(4, true);
				break;
			}
			case "30165-05.html":
			{
				if ((qs.getCond() != 5) || (getQuestItemsCount(player, SPINNERET) < SPINNERET_COUNT))
				{
					return null;
				}
				
				takeItems(player, SPINNERET, SPINNERET_COUNT);
				giveItems(player, SKEIN_OF_YARN, 1);
				qs.setCond(6, true);
				break;
			}
			case "30088-10.html":
			{
				if (qs.getCond() != 6)
				{
					return null;
				}
				
				if ((getQuestItemsCount(player, SUEDE) >= SUEDE_COUNT) && (getQuestItemsCount(player, THREAD) >= THREAD_COUNT) && hasQuestItems(player, SKEIN_OF_YARN))
				{
					takeItems(player, SKEIN_OF_YARN, -1);
					takeItems(player, SUEDE, SUEDE_COUNT);
					takeItems(player, THREAD, THREAD_COUNT);
					giveItems(player, MYSTERIOUS_CLOTH, 1);
					qs.exitQuest(false, true);
				}
				else
				{
					htmltext = "30088-11.html";
				}
				break;
			}
			default:
			{
				htmltext = null;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case RADIA:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = (player.getLevel() >= MIN_LEVEL) ? "30088-01.htm" : "30088-02.html";
						break;
					}
					case State.STARTED:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "30088-04.html";
								break;
							}
							case 2:
							{
								htmltext = "30088-05.html";
								break;
							}
							case 3:
							{
								htmltext = "30088-07.html";
								break;
							}
							case 6:
							{
								if (hasQuestItems(player, SKEIN_OF_YARN))
								{
									htmltext = ((getQuestItemsCount(player, SUEDE) >= SUEDE_COUNT) && (getQuestItemsCount(player, THREAD) >= THREAD_COUNT)) ? "30088-08.html" : "30088-09.html";
								}
								break;
							}
						}
						break;
					}
					case State.COMPLETED:
					{
						htmltext = getAlreadyCompletedMsg(player);
						break;
					}
				}
				break;
			}
			case VARAN:
			{
				if (qs.isStarted())
				{
					final int cond = qs.getCond();
					if (cond == 1)
					{
						htmltext = "30294-01.html";
					}
					else if (cond == 2)
					{
						htmltext = "30294-03.html";
					}
				}
				break;
			}
			case RALFORD:
			{
				if (qs.isStarted())
				{
					switch (qs.getCond())
					{
						case 3:
						{
							htmltext = "30165-01.html";
							break;
						}
						case 4:
						{
							htmltext = "30165-03.html";
							break;
						}
						case 5:
						{
							htmltext = (getQuestItemsCount(player, SPINNERET) >= SPINNERET_COUNT) ? "30165-04.html" : "30165-03.html";
							break;
						}
						case 6:
						{
							htmltext = "30165-06.html";
							break;
						}
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player member = getRandomPartyMember(player, 4);
		if ((member == null) || !getRandomBoolean())
		{
			return;
		}
		
		giveItems(member, SPINNERET, 1);
		if (getQuestItemsCount(member, SPINNERET) >= SPINNERET_COUNT)
		{
			getQuestState(member, false).setCond(5, true);
		}
		else
		{
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
