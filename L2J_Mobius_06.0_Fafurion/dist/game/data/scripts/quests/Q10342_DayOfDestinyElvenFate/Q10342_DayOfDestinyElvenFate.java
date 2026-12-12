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
package quests.Q10342_DayOfDestinyElvenFate;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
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
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowQuestionMark;
import org.l2jmobius.gameserver.util.ArrayUtil;

/**
 * Day of Destiny: Elven Fate (10342)
 * @author St3eT, Trevor The Third
 */
public class Q10342_DayOfDestinyElvenFate extends Quest
{
	// NPC
	private static final int WINONIN = 30856;
	private static final int QUARTERMASTER = 33407;
	private static final int VANGUARD_MEMBER = 33165;
	private static final int[] VANGUARD_CORPSES =
	{
		33166,
		33167,
		33168,
		33169,
	};
	
	// Items
	private static final int VANGUARD_SOLDIERS_DOG_TAG = 17749;
	private static final int CRY_OF_DESTINY_TEMPLE_KNIGHT = 17495;
	private static final int CRY_OF_DESTINY_SWORDSINGER = 17496;
	private static final int CRY_OF_DESTINY_PLAINS_WALKER = 17497;
	private static final int CRY_OF_DESTINY_SILVER_RANGER = 17498;
	private static final int CRY_OF_DESTINY_SPELLSINGER = 17499;
	private static final int CRY_OF_DESTINY_ELEMENTAL_SUMMONER = 17500;
	private static final int CRY_OF_DESTINY_ELDER = 17501;
	private static final int[] CRY_OF_DESTINY =
	{
		CRY_OF_DESTINY_TEMPLE_KNIGHT,
		CRY_OF_DESTINY_SWORDSINGER,
		CRY_OF_DESTINY_PLAINS_WALKER,
		CRY_OF_DESTINY_SILVER_RANGER,
		CRY_OF_DESTINY_SPELLSINGER,
		CRY_OF_DESTINY_ELEMENTAL_SUMMONER,
		CRY_OF_DESTINY_ELDER,
	};
	
	// Misc
	private static final int MIN_LEVEL = 76;
	
	// Rewards
	private static final int EXP_REWARD = 42000000;
	private static final int SP_REWARD = 0;
	private static final int ADENA_REWARD = 5000000;
	
	public Q10342_DayOfDestinyElvenFate()
	{
		super(10342);
		addStartNpc(WINONIN);
		addTalkId(WINONIN, QUARTERMASTER, VANGUARD_MEMBER);
		addTalkId(VANGUARD_CORPSES);
		addCondMinLevel(MIN_LEVEL, "30856-11.html");
		addCondRace(Race.ELF, "30856-11.html");
		addCondInCategory(CategoryType.THIRD_CLASS_GROUP, "30856-11.html");
		registerQuestItems(VANGUARD_SOLDIERS_DOG_TAG);
		registerQuestItems(CRY_OF_DESTINY);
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
			case "30856-02.htm":
			case "30856-03.htm":
			case "30856-04.htm":
			case "30856-08.html":
			{
				htmltext = event;
				break;
			}
			case "30856-05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				qs.set("STARTED_CLASS", player.getPlayerClass().getId());
				htmltext = event;
				break;
			}
			case "33407-02.html":
			{
				if (qs.isCond(1))
				{
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "33407-05.html":
			{
				if (qs.isCond(3))
				{
					qs.setCond(4, true);
					qs.unset("vanguard");
					takeItems(player, VANGUARD_SOLDIERS_DOG_TAG, -1);
					htmltext = event;
				}
				break;
			}
			case "33165-02.html":
			{
				if (qs.isCond(4))
				{
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "collectTag":
			{
				if (qs.isCond(2))
				{
					final int bit = 1 << (VANGUARD_CORPSES[0] - npc.getId());
					final int vanguard = qs.getInt("vanguard");
					if ((vanguard & bit) != bit)
					{
						giveItems(player, VANGUARD_SOLDIERS_DOG_TAG, 1);
						qs.set("vanguard", vanguard | bit);
						if (getQuestItemsCount(player, VANGUARD_SOLDIERS_DOG_TAG) >= 4)
						{
							qs.setCond(3, true);
							htmltext = "vanguard-04.html";
						}
						else
						{
							htmltext = "vanguard-02.html";
						}
					}
					else
					{
						htmltext = "vanguard-03.html";
					}
				}
				break;
			}
			case "nextClassInfo":
			{
				if ((qs.getInt("STARTED_CLASS") != player.getPlayerClass().getId()) && (player.getLevel() >= MIN_LEVEL))
				{
					htmltext = "30856-10.html";
					break;
				}
				
				final PlayerClass newClassId = player.getPlayerClass().getNextClasses().stream().findFirst().orElse(null);
				if (newClassId != null)
				{
					htmltext = "class_preview_" + newClassId.toString().toLowerCase() + ".html";
				}
				break;
			}
			case "classTransfer":
			{
				if ((qs.getInt("STARTED_CLASS") != player.getPlayerClass().getId()) && (player.getLevel() >= MIN_LEVEL))
				{
					htmltext = "30856-10.html";
					break;
				}
				
				final PlayerClass newClassId = player.getPlayerClass().getNextClasses().stream().findFirst().orElse(null);
				if (newClassId != null)
				{
					final PlayerClass currentPlayerClass = player.getPlayerClass();
					if (!newClassId.childOf(currentPlayerClass))
					{
						break;
					}
					
					if (!player.isSubClassActive())
					{
						player.setBaseClass(newClassId);
					}
					
					player.setPlayerClass(newClassId.getId());
					player.store(false);
					player.broadcastUserInfo();
					player.sendSkillList();
					player.broadcastSocialAction(3);
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
					htmltext = "30856-09.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == WINONIN)
				{
					htmltext = "30856-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case WINONIN:
					{
						if (qs.isCond(1))
						{
							htmltext = "30856-06.html";
						}
						else if (qs.isCond(13))
						{
							htmltext = "30856-07.html";
						}
						break;
					}
					case QUARTERMASTER:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								htmltext = "33407-01.html";
								break;
							}
							case 2:
							{
								htmltext = "33407-03.html";
								break;
							}
							case 3:
							{
								htmltext = "33407-04.html";
								break;
							}
							case 4:
							case 5:
							case 6:
							case 7:
							case 8:
							case 9:
							case 10:
							case 11:
							case 12:
							{
								htmltext = "33407-05.html";
								break;
							}
						}
						break;
					}
					case VANGUARD_MEMBER:
					{
						switch (qs.getCond())
						{
							case 4:
							case 5:
							case 6:
							case 7:
							case 8:
							case 9:
							case 10:
							case 11:
							case 12:
							{
								htmltext = "33165-01.html";
								break;
							}
						}
						break;
					}
					default:
					{
						if (qs.isCond(2) && ArrayUtil.contains(VANGUARD_CORPSES, npc.getId()))
						{
							htmltext = "vanguard-01.html";
						}
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == WINONIN)
				{
					htmltext = "30856-12.html";
					break;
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
			player.sendPacket(new TutorialShowHtml(getHtm(player, "popupInvite.html")));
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
			player.sendPacket(new TutorialShowQuestionMark(getId(), 1));
			playSound(player, QuestSound.ITEMSOUND_QUEST_TUTORIAL);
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
			player.sendPacket(new TutorialShowQuestionMark(getId(), 1));
			playSound(player, QuestSound.ITEMSOUND_QUEST_TUTORIAL);
		}
	}
}
