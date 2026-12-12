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
package quests.Q10411_KekropusLetterTheForestOfTheDead;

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
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowQuestionMark;

/**
 * Kekropus' Letter: The Forest of the Dead (10411)
 * @author St3eT, Trevor The Third
 */
public class Q10411_KekropusLetterTheForestOfTheDead extends Quest
{
	// NPCs
	private static final int MATHIAS = 31340;
	private static final int HATUBA = 33849;
	
	// Items
	private static final int SOE_TOWN_OF_RUNE = 37118;
	private static final int SOE_FOREST_OF_THE_DEAD = 37031;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 65;
	private static final int MAX_LEVEL = 69;
	
	// Rewards
	private static final int EXP_REWARD = 942690;
	private static final int SP_REWARD = 9426;
	private static final int GUILD_COINS_REWARD = 91;
	
	public Q10411_KekropusLetterTheForestOfTheDead()
	{
		super(10411);
		addTalkId(MATHIAS, HATUBA);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "");
		addCondInCategory(CategoryType.MAGE_GROUP, "");
		registerQuestItems(SOE_TOWN_OF_RUNE, SOE_FOREST_OF_THE_DEAD);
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
			case "31340-02.html":
			{
				htmltext = event;
				break;
			}
			case "31340-03.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					giveItems(player, SOE_FOREST_OF_THE_DEAD, 1);
					htmltext = event;
				}
				break;
			}
			case "33849-02.html":
			{
				if (qs.isCond(2))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = getNoQuestMsg(player);
		
		if (qs.isStarted())
		{
			if (npc.getId() == MATHIAS)
			{
				if (qs.isCond(1))
				{
					htmltext = "31340-01.html";
				}
				else if (qs.isCond(2))
				{
					htmltext = "31340-04.html";
				}
			}
			else if (npc.getId() == HATUBA)
			{
				if (qs.isCond(2))
				{
					htmltext = "33849-01.html";
				}
			}
		}
		
		return htmltext;
	}
	
	@RegisterEvent(EventType.ON_PLAYER_PRESS_TUTORIAL_MARK)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerPressTutorialMark(OnPlayerPressTutorialMark event)
	{
		final Player player = event.getPlayer();
		final QuestState qs = getQuestState(player, true);
		if ((event.getMarkId() == getId()) && super.canStartQuest(player) && !qs.isStarted() && !qs.isCompleted())
		{
			final String html = getHtm(player, "popup.html");
			qs.startQuest();
			qs.setCond(2); // arrow hack
			qs.setCond(1);
			
			player.sendPacket(new PlaySound(3, "Npcdialog1.kekrops_quest_7", 0, 0, 0, 0, 0));
			player.sendPacket(new TutorialShowHtml(html));
			giveItems(player, SOE_TOWN_OF_RUNE, 1);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LEVEL_CHANGED)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		final QuestState qs = getQuestState(player, true);
		final int oldLevel = event.getOldLevel();
		final int newLevel = event.getNewLevel();
		if ((oldLevel < newLevel) && super.canStartQuest(player) && !qs.isStarted() && !qs.isCompleted())
		{
			player.sendPacket(new TutorialShowQuestionMark(getId()));
			playSound(player, QuestSound.ITEMSOUND_QUEST_TUTORIAL);
			showOnScreenMsg(player, NpcStringId.KEKROPUS_LETTER_HAS_ARRIVED_NCLICK_THE_QUESTION_MARK_ICON_TO_READ, ExShowScreenMessage.TOP_CENTER, 10000);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		final QuestState qs = getQuestState(player, true);
		if (super.canStartQuest(player) && !qs.isStarted() && !qs.isCompleted())
		{
			player.sendPacket(new TutorialShowQuestionMark(getId()));
			playSound(player, QuestSound.ITEMSOUND_QUEST_TUTORIAL);
			showOnScreenMsg(player, NpcStringId.KEKROPUS_LETTER_HAS_ARRIVED_NCLICK_THE_QUESTION_MARK_ICON_TO_READ, ExShowScreenMessage.TOP_CENTER, 10000);
		}
	}
}