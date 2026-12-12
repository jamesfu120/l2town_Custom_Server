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
package quests.Q00412_PathOfTheDarkWizard;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Path Of The Dark Wizard (412)
 * @author ivantotov, Mobius
 */
public class Q00412_PathOfTheDarkWizard extends Quest
{
	// NPCs
	private static final int CHARKEREN = 30415;
	private static final int ANNIKA = 30418;
	private static final int ARKENIA = 30419;
	private static final int VARIKA = 30421;
	
	// Items
	private static final int SEEDS_OF_ANGER = 1253;
	private static final int SEEDS_OF_DESPAIR = 1254;
	private static final int SEEDS_OF_HORROR = 1255;
	private static final int SEEDS_OF_LUNACY = 1256;
	private static final int FAMILYS_REMAINS = 1257;
	private static final int KNEE_BONE = 1259;
	private static final int HEART_OF_LUNACY = 1260;
	private static final int LUCKY_KEY = 1277;
	private static final int CANDLE = 1278;
	private static final int HUB_SCENT = 1279;
	
	// Reward
	private static final int JEWEL_OF_DARKNESS = 1261;
	
	// Monster
	private static final int MARSH_ZOMBIE = 20015;
	private static final int MISERY_SKELETON = 20022;
	private static final int SKELETON_SCOUT = 20045;
	private static final int SKELETON_HUNTER = 20517;
	private static final int SKELETON_HUNTER_ARCHER = 20518;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	
	public Q00412_PathOfTheDarkWizard()
	{
		super(412, "Path of the Dark Wizard");
		addStartNpc(VARIKA);
		addTalkId(VARIKA, CHARKEREN, ANNIKA, ARKENIA);
		addKillId(MARSH_ZOMBIE, MISERY_SKELETON, SKELETON_SCOUT, SKELETON_HUNTER, SKELETON_HUNTER_ARCHER);
		registerQuestItems(SEEDS_OF_ANGER, SEEDS_OF_DESPAIR, SEEDS_OF_HORROR, SEEDS_OF_LUNACY, FAMILYS_REMAINS, KNEE_BONE, HEART_OF_LUNACY, LUCKY_KEY, CANDLE, HUB_SCENT);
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
			case "ACCEPT":
			{
				if (player.getPlayerClass() == PlayerClass.DARK_MAGE)
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						if (hasQuestItems(player, JEWEL_OF_DARKNESS))
						{
							htmltext = "varika_q0412_04.htm";
						}
						else
						{
							qs.startQuest();
							giveItems(player, SEEDS_OF_DESPAIR, 1);
							htmltext = "varika_q0412_05.htm";
						}
					}
					else
					{
						htmltext = "varika_q0412_02.htm";
					}
				}
				else if (player.getPlayerClass() == PlayerClass.DARK_WIZARD)
				{
					htmltext = "varika_q0412_02a.htm";
				}
				else
				{
					htmltext = "varika_q0412_03.htm";
				}
				break;
			}
			case "varika_q0412_06.html":
			{
				if (hasQuestItems(player, SEEDS_OF_ANGER))
				{
					htmltext = event;
				}
				else
				{
					htmltext = "varika_q0412_07.html";
				}
				break;
			}
			case "varika_q0412_09.html":
			{
				if (hasQuestItems(player, SEEDS_OF_HORROR))
				{
					htmltext = event;
				}
				else
				{
					htmltext = "varika_q0412_10.html";
				}
				break;
			}
			case "varika_q0412_12.html":
			{
				if (hasQuestItems(player, SEEDS_OF_LUNACY))
				{
					htmltext = event;
				}
				else if (!hasQuestItems(player, SEEDS_OF_LUNACY) && hasQuestItems(player, SEEDS_OF_DESPAIR))
				{
					htmltext = "varika_q0412_13.html";
				}
				break;
			}
			case "varika_q0412_08.html":
			case "charkeren_q0412_02.html":
			{
				htmltext = event;
				break;
			}
			case "charkeren_q0412_03.html":
			{
				giveItems(player, LUCKY_KEY, 1);
				htmltext = event;
				break;
			}
			case "annsery_q0412_02.html":
			{
				giveItems(player, CANDLE, 1);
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
		if (qs.isCreated() || qs.isCompleted())
		{
			if (npc.getId() == VARIKA)
			{
				if (!hasQuestItems(player, JEWEL_OF_DARKNESS))
				{
					htmltext = "varika_q0412_01.htm";
				}
				else
				{
					htmltext = "varika_q0412_04.htm";
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case VARIKA:
				{
					if (hasQuestItems(player, SEEDS_OF_DESPAIR, SEEDS_OF_HORROR, SEEDS_OF_LUNACY, SEEDS_OF_ANGER))
					{
						giveAdena(player, 163800, true);
						giveItems(player, JEWEL_OF_DARKNESS, 1);
						final int level = player.getLevel();
						if (level >= 20)
						{
							addExpAndSp(player, 320534, 28630);
						}
						else if (level == 19)
						{
							addExpAndSp(player, 456128, 28630);
						}
						else
						{
							addExpAndSp(player, 591724, 35328);
						}
						
						qs.exitQuest(false, true);
						player.sendPacket(new SocialAction(player.getObjectId(), 3));
						htmltext = "varika_q0412_16.html";
					}
					else if (hasQuestItems(player, SEEDS_OF_DESPAIR))
					{
						if (!hasAtLeastOneQuestItem(player, FAMILYS_REMAINS, LUCKY_KEY, CANDLE, HUB_SCENT, KNEE_BONE, HEART_OF_LUNACY))
						{
							htmltext = "varika_q0412_17.html";
						}
						else if (!hasQuestItems(player, SEEDS_OF_ANGER))
						{
							htmltext = "varika_q0412_08.html";
						}
						else if (!hasQuestItems(player, SEEDS_OF_HORROR))
						{
							htmltext = "varika_q0412_19.html";
						}
						else if (!hasQuestItems(player, SEEDS_OF_LUNACY))
						{
							htmltext = "varika_q0412_13.html";
						}
					}
					break;
				}
				case CHARKEREN:
				{
					if (!hasQuestItems(player, SEEDS_OF_ANGER) && hasQuestItems(player, SEEDS_OF_DESPAIR))
					{
						if (!hasAtLeastOneQuestItem(player, FAMILYS_REMAINS, LUCKY_KEY))
						{
							htmltext = "charkeren_q0412_01.html";
						}
						else if (hasQuestItems(player, LUCKY_KEY) && (getQuestItemsCount(player, FAMILYS_REMAINS) < 3))
						{
							htmltext = "charkeren_q0412_04.html";
						}
						else
						{
							giveItems(player, SEEDS_OF_ANGER, 1);
							takeItems(player, FAMILYS_REMAINS, -1);
							takeItems(player, LUCKY_KEY, -1);
							htmltext = "charkeren_q0412_05.html";
						}
					}
					else
					{
						htmltext = "charkeren_q0412_06.html";
					}
					break;
				}
				case ANNIKA:
				{
					if (!hasQuestItems(player, SEEDS_OF_HORROR) && hasQuestItems(player, SEEDS_OF_DESPAIR))
					{
						if (!hasAtLeastOneQuestItem(player, CANDLE, KNEE_BONE))
						{
							htmltext = "annsery_q0412_01.html";
						}
						else if (hasQuestItems(player, CANDLE) && (getQuestItemsCount(player, KNEE_BONE) < 2))
						{
							htmltext = "annsery_q0412_03.html";
						}
						else
						{
							giveItems(player, SEEDS_OF_HORROR, 1);
							takeItems(player, KNEE_BONE, -1);
							takeItems(player, CANDLE, -1);
							htmltext = "annsery_q0412_04.html";
						}
					}
					break;
				}
				case ARKENIA:
				{
					if (!hasQuestItems(player, SEEDS_OF_LUNACY))
					{
						if (!hasAtLeastOneQuestItem(player, HUB_SCENT, HEART_OF_LUNACY))
						{
							giveItems(player, HUB_SCENT, 1);
							htmltext = "arkenia_q0412_01.html";
						}
						else if (hasQuestItems(player, HUB_SCENT) && (getQuestItemsCount(player, HEART_OF_LUNACY) < 3))
						{
							htmltext = "arkenia_q0412_02.html";
						}
						else
						{
							giveItems(player, SEEDS_OF_LUNACY, 1);
							takeItems(player, HEART_OF_LUNACY, -1);
							takeItems(player, HUB_SCENT, -1);
							htmltext = "arkenia_q0412_03.html";
						}
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			switch (npc.getId())
			{
				case MARSH_ZOMBIE:
				{
					if (hasQuestItems(killer, LUCKY_KEY) && (getQuestItemsCount(killer, FAMILYS_REMAINS) < 3) && (getRandom(2) == 0))
					{
						giveItems(killer, FAMILYS_REMAINS, 1);
						if (getQuestItemsCount(killer, FAMILYS_REMAINS) >= 3)
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						}
						else
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					break;
				}
				case MISERY_SKELETON:
				case SKELETON_HUNTER:
				case SKELETON_HUNTER_ARCHER:
				{
					if (hasQuestItems(killer, CANDLE) && (getQuestItemsCount(killer, KNEE_BONE) < 2) && (getRandom(2) == 0))
					{
						giveItems(killer, KNEE_BONE, 1);
						if (getQuestItemsCount(killer, KNEE_BONE) >= 2)
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						}
						else
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					break;
				}
				case SKELETON_SCOUT:
				{
					if (hasQuestItems(killer, HUB_SCENT) && (getQuestItemsCount(killer, HEART_OF_LUNACY) < 3) && (getRandom(2) == 0))
					{
						giveItems(killer, HEART_OF_LUNACY, 1);
						if (getQuestItemsCount(killer, HEART_OF_LUNACY) >= 3)
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						}
						else
						{
							playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
						}
					}
					break;
				}
			}
		}
	}
}
