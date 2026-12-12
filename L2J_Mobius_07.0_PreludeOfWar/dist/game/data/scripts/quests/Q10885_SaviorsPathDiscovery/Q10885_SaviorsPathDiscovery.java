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
package quests.Q10885_SaviorsPathDiscovery;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLevelChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPressTutorialMark;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowQuestionMark;

/**
 * Savior's Path - Discovery (10885)
 * @author Altur
 */
public class Q10885_SaviorsPathDiscovery extends Quest
{
	// NPCs
	private static final int ELIKIA = 34057;
	private static final int LEONA = 34425;
	
	// Items
	private static final int LEONA_BLACKBIRDS_MESSAGE = 48545;
	private static final int SOE_BLACKBIRD_CAMPSITE = 46158;
	
	// Misc
	private static final int MIN_LEVEL = 103;
	
	public Q10885_SaviorsPathDiscovery()
	{
		super(10885);
		addTalkId(ELIKIA, LEONA);
		registerQuestItems(LEONA_BLACKBIRDS_MESSAGE);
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
			case "ellikia_vanguard_q10885_03.htm":
			{
				if (qs.isCond(1))
				{
					htmltext = event;
				}
				break;
			}
			case "listen_to_elikia":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				playMovie(player, Movie.EP5_ASTATINE_QST_START);
				break;
			}
			case "at_liona_onehand_q10885_03.htm":
			{
				if ((!qs.isCond(2) && !qs.isCond(3)) || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				addExpAndSp(player, 906387492, 906387);
				qs.exitQuest(false, true);
				htmltext = event;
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
		switch (qs.getState())
		{
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case ELIKIA:
					{
						if (qs.isCond(1))
						{
							htmltext = "ellikia_vanguard_q10885_01.htm";
						}
						else
						{
							if (qs.isCond(2))
							{
								qs.setCond(3, true);
							}
							
							htmltext = "ellikia_vanguard_q10885_05.htm";
						}
						break;
					}
					case LEONA:
					{
						htmltext = qs.isCond(1) ? "at_liona_onehand_q10885_01.htm" : "at_liona_onehand_q10885_02.htm";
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
		
		return htmltext;
	}
	
	@RegisterEvent(EventType.ON_PLAYER_PRESS_TUTORIAL_MARK)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerPressTutorialMark(OnPlayerPressTutorialMark event)
	{
		final Player player = event.getPlayer();
		if ((event.getMarkId() != getId()) || !canReceiveMessage(player))
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, true);
		qs.startQuest();
		giveItems(player, LEONA_BLACKBIRDS_MESSAGE, 1);
		giveItems(player, SOE_BLACKBIRD_CAMPSITE, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ACCEPT);
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LEVEL_CHANGED)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL || (event.getOldLevel() >= event.getNewLevel()))
		{
			return;
		}
		
		showMessageMark(event.getPlayer());
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		showMessageMark(event.getPlayer());
	}
	
	private void showMessageMark(Player player)
	{
		if (!canReceiveMessage(player))
		{
			return;
		}
		
		player.sendPacket(new TutorialShowQuestionMark(getId(), 1));
		playSound(player, QuestSound.ITEMSOUND_QUEST_TUTORIAL);
		showOnScreenMsg(player, NpcStringId.A_MESSAGE_HAS_ARRIVED_FROM_LEONA_BLACKBIRD_NCLICK_THE_QUESTION_MARK_ICON_TO_READ_IT, ExShowScreenMessage.TOP_CENTER, 10000);
	}
	
	private boolean canReceiveMessage(Player player)
	{
		return (player.getLevel() >= MIN_LEVEL) && player.isInCategory(CategoryType.SIXTH_CLASS_GROUP) && (getQuestState(player, false) == null);
	}
}
