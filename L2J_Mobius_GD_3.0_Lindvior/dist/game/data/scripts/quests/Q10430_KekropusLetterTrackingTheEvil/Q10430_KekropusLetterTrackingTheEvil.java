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
package quests.Q10430_KekropusLetterTrackingTheEvil;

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
 * Kekropus' Letter: Tracking The Evil (10430)
 * @author Stayway, Trevor The Third
 */
public class Q10430_KekropusLetterTrackingTheEvil extends Quest
{
	// NPCs
	private static final int VISHOTSKY = 31981;
	private static final int JOKEL = 33868;
	
	// Items
	private static final int SOE_TOWN_OF_SCHUTTGART = 37123;
	private static final int SOE_DEN_OF_EVIL = 37036;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	private static final Set<Integer> TRACKING_EVIL_CATEGORY = new HashSet<>();
	static
	{
		TRACKING_EVIL_CATEGORY.add(PlayerClass.DUELIST.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.PHOENIX_KNIGHT.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.HELL_KNIGHT.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.ADVENTURER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.EVA_TEMPLAR.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.SWORD_MUSE.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.WIND_RIDER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.SHILLIEN_TEMPLAR.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.SPECTRAL_DANCER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.GHOST_HUNTER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.GRAND_KHAVATARI.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.DOOMBRINGER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.MALE_SOUL_HOUND.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.FEMALE_SOUL_HOUND.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.JUDICATOR.getId());
	}
	
	// Rewards
	private static final int EXP_REWARD = 1412040;
	private static final int SP_REWARD = 14120;
	private static final int GUILD_COINS_REWARD = 235;
	
	public Q10430_KekropusLetterTrackingTheEvil()
	{
		super(10430);
		addTalkId(VISHOTSKY, JOKEL);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "");
		addCondStart(p -> TRACKING_EVIL_CATEGORY.contains(p.getPlayerClass().getId()), "");
		registerQuestItems(SOE_TOWN_OF_SCHUTTGART, SOE_DEN_OF_EVIL);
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
			case "31981-02.html":
			{
				htmltext = event;
				break;
			}
			case "31981-03.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					giveItems(player, SOE_DEN_OF_EVIL, 1);
					htmltext = event;
				}
				break;
			}
			case "33868-02.html":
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
			if (npc.getId() == VISHOTSKY)
			{
				if (qs.isCond(1))
				{
					htmltext = "31981-01.htm";
				}
				else if (qs.isCond(2))
				{
					htmltext = "31981-04.html";
				}
			}
			else if (npc.getId() == JOKEL)
			{
				if (qs.isCond(2))
				{
					htmltext = "33868-01.htm";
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
			
			player.sendPacket(new PlaySound(3, "Npcdialog1.kekrops_quest_11", 0, 0, 0, 0, 0));
			player.sendPacket(new TutorialShowHtml(html));
			giveItems(player, SOE_TOWN_OF_SCHUTTGART, 1);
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
