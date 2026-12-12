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
package quests.Q10433_KekropusLetterRegardingASeal;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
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
 * Kekropus' Letter: Regarding a Seal (10433)
 * @author Stayway, Trevor The Third
 */
public class Q10433_KekropusLetterRegardingASeal extends Quest
{
	// NPCs
	private static final int MOUEN = 30196;
	private static final int RUA = 33841;
	
	// Items
	private static final int SOE_TOWN_OF_OREN = 37124;
	private static final int SOE_SEL_MAHUM_TRAINING_GROUNDS = 37037;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	private static final Set<Integer> REGARDING_SEAL_CATEGORY = new HashSet<>();
	static
	{
		REGARDING_SEAL_CATEGORY.add(PlayerClass.DREADNOUGHT.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.TITAN.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.FORTUNE_SEEKER.getId());
		REGARDING_SEAL_CATEGORY.add(PlayerClass.MAESTRO.getId());
	}
	
	// Rewards
	private static final int EXP_REWARD = 1412040;
	private static final int SP_REWARD = 14120;
	private static final int GUILD_COINS_REWARD = 235;
	
	public Q10433_KekropusLetterRegardingASeal()
	{
		super(10433);
		addTalkId(MOUEN, RUA);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "");
		addCondStart(p -> REGARDING_SEAL_CATEGORY.contains(p.getPlayerClass().getId()), "");
		registerQuestItems(SOE_TOWN_OF_OREN, SOE_SEL_MAHUM_TRAINING_GROUNDS);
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
			case "30196-02.html":
			{
				htmltext = event;
				break;
			}
			case "30196-03.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					giveItems(player, SOE_SEL_MAHUM_TRAINING_GROUNDS, 1);
					htmltext = event;
				}
				break;
			}
			case "33841-02.html":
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
			if (npc.getId() == MOUEN)
			{
				if (qs.isCond(1))
				{
					htmltext = "30196-01.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "30196-04.html";
				}
			}
			else if (npc.getId() == RUA)
			{
				if (qs.isCond(2))
				{
					htmltext = "33841-01.htm";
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
			
			player.sendPacket(new PlaySound(3, "Npcdialog1.kekrops_quest_12", 0, 0, 0, 0, 0));
			player.sendPacket(new TutorialShowHtml(html));
			giveItems(player, SOE_TOWN_OF_OREN, 1);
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
