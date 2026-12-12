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
package quests.Q10341_DayOfDestinyHumansFate;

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
 * Day of Destiny: Human's Fate (10341)
 * @author St3eT, Trevor The Third
 */
public class Q10341_DayOfDestinyHumansFate extends Quest
{
	// NPC
	private static final int ORVEN = 30857;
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
	private static final int VANGUARD_SOLDIERS_DOG_TAG = 17748;
	private static final int CRY_OF_DESTINY_GLADIATOR = 17484;
	private static final int CRY_OF_DESTINY_WARLORD = 17485;
	private static final int CRY_OF_DESTINY_PALADIN = 17486;
	private static final int CRY_OF_DESTINY_DARK_AVENGER = 17487;
	private static final int CRY_OF_DESTINY_TREASURE_HUNTER = 17488;
	private static final int CRY_OF_DESTINY_HAWKEYE = 17489;
	private static final int CRY_OF_DESTINY_SORCERER = 17490;
	private static final int CRY_OF_DESTINY_NECROMANCER = 17491;
	private static final int CRY_OF_DESTINY_WARLOCK = 17492;
	private static final int CRY_OF_DESTINY_BISHOP = 17493;
	private static final int CRY_OF_DESTINY_PROPHET = 17494;
	private static final int[] CRY_OF_DESTINY =
	{
		CRY_OF_DESTINY_GLADIATOR,
		CRY_OF_DESTINY_WARLORD,
		CRY_OF_DESTINY_PALADIN,
		CRY_OF_DESTINY_DARK_AVENGER,
		CRY_OF_DESTINY_TREASURE_HUNTER,
		CRY_OF_DESTINY_HAWKEYE,
		CRY_OF_DESTINY_SORCERER,
		CRY_OF_DESTINY_NECROMANCER,
		CRY_OF_DESTINY_WARLOCK,
		CRY_OF_DESTINY_BISHOP,
		CRY_OF_DESTINY_PROPHET,
	};
	
	// Misc
	private static final int MIN_LEVEL = 76;
	
	// Rewards
	private static final int EXP_REWARD = 42000000;
	private static final int SP_REWARD = 0;
	private static final int ADENA_REWARD = 5000000;
	
	public Q10341_DayOfDestinyHumansFate()
	{
		super(10341);
		addStartNpc(ORVEN);
		addTalkId(ORVEN, QUARTERMASTER, VANGUARD_MEMBER);
		addTalkId(VANGUARD_CORPSES);
		addCondMinLevel(MIN_LEVEL, "30857-11.html");
		addCondRace(Race.HUMAN, "30857-11.html");
		addCondInCategory(CategoryType.THIRD_CLASS_GROUP, "30857-11.html");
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
			case "30857-02.htm":
			case "30857-03.htm":
			case "30857-04.htm":
			case "30857-08.html":
			{
				htmltext = event;
				break;
			}
			case "30857-05.htm":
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
					htmltext = "30857-10.html";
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
					htmltext = "30857-10.html";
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
					htmltext = "30857-09.html";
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
				if (npc.getId() == ORVEN)
				{
					htmltext = "30857-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case ORVEN:
					{
						if (qs.isCond(1))
						{
							htmltext = "30857-06.html";
						}
						else if (qs.isCond(13))
						{
							htmltext = "30857-07.html";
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
				if (npc.getId() == ORVEN)
				{
					htmltext = "30857-12.html";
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
