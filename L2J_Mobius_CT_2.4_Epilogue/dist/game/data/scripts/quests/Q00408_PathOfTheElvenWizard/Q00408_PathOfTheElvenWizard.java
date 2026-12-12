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
package quests.Q00408_PathOfTheElvenWizard;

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
 * Path Of The Elven Wizard (408)
 * @author ivantotov, Mobius
 */
public class Q00408_PathOfTheElvenWizard extends Quest
{
	// NPCs
	private static final int ROSSELA = 30414;
	private static final int GREENIS = 30157;
	private static final int THALIA = 30371;
	private static final int NORTHWIND = 30423;
	
	// Items
	private static final int ROSELLAS_LETTER = 1218;
	private static final int RED_DOWN = 1219;
	private static final int MAGICAL_POWERS_RUBY = 1220;
	private static final int PURE_AQUAMARINE = 1221;
	private static final int APPETIZING_APPLE = 1222;
	private static final int GOLD_LEAVES = 1223;
	private static final int IMMORTAL_LOVE = 1224;
	private static final int AMETHYST = 1225;
	private static final int NOBILITY_AMETHYST = 1226;
	private static final int FERTILITY_PERIDOT = 1229;
	private static final int GREENISS_CHARM = 1272;
	private static final int SAP_OF_THE_MOTHER_TREE = 1273;
	private static final int LUCKY_POTPOURRI = 1274;
	
	// Reward
	private static final int ETERNITY_DIAMOND = 1230;
	
	// Monster
	private static final int DRYAD_ELDER = 20019;
	private static final int SUKAR_WERERAT_LEADER = 20047;
	private static final int PINCER_SPIDER = 20466;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	
	public Q00408_PathOfTheElvenWizard()
	{
		super(408, "Path of the Elven Wizard");
		addStartNpc(ROSSELA);
		addTalkId(ROSSELA, GREENIS, THALIA, NORTHWIND);
		addKillId(DRYAD_ELDER, SUKAR_WERERAT_LEADER, PINCER_SPIDER);
		registerQuestItems(ROSELLAS_LETTER, RED_DOWN, MAGICAL_POWERS_RUBY, PURE_AQUAMARINE, APPETIZING_APPLE, GOLD_LEAVES, IMMORTAL_LOVE, AMETHYST, NOBILITY_AMETHYST, FERTILITY_PERIDOT, GREENISS_CHARM, SAP_OF_THE_MOTHER_TREE, LUCKY_POTPOURRI);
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
				if (player.getPlayerClass() != PlayerClass.ELVEN_MAGE)
				{
					if (player.getPlayerClass() == PlayerClass.ELVEN_WIZARD)
					{
						htmltext = "rogellia_q0408_02a.htm";
					}
					else
					{
						htmltext = "rogellia_q0408_03.htm";
					}
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "rogellia_q0408_04.htm";
				}
				else if (hasQuestItems(player, ETERNITY_DIAMOND))
				{
					htmltext = "rogellia_q0408_05.htm";
				}
				else
				{
					if (!hasQuestItems(player, FERTILITY_PERIDOT))
					{
						giveItems(player, FERTILITY_PERIDOT, 1);
					}
					
					qs.startQuest();
					htmltext = "rogellia_q0408_06.htm";
				}
				break;
			}
			case "rogellia_q0408_02.htm":
			{
				htmltext = event;
				break;
			}
			case "rogellia_q0408_10.html":
			{
				if (hasQuestItems(player, MAGICAL_POWERS_RUBY))
				{
					htmltext = event;
				}
				else if (!hasQuestItems(player, MAGICAL_POWERS_RUBY) && hasQuestItems(player, FERTILITY_PERIDOT))
				{
					if (!hasQuestItems(player, ROSELLAS_LETTER))
					{
						giveItems(player, ROSELLAS_LETTER, 1);
					}
					
					htmltext = "rogellia_q0408_07.html";
				}
				break;
			}
			case "rogellia_q0408_13.html":
			{
				if (hasQuestItems(player, PURE_AQUAMARINE))
				{
					htmltext = event;
				}
				else if (!hasQuestItems(player, PURE_AQUAMARINE) && hasQuestItems(player, FERTILITY_PERIDOT))
				{
					if (!hasQuestItems(player, APPETIZING_APPLE))
					{
						giveItems(player, APPETIZING_APPLE, 1);
					}
					
					htmltext = "rogellia_q0408_14.html";
				}
				break;
			}
			case "rogellia_q0408_17.html":
			{
				if (hasQuestItems(player, NOBILITY_AMETHYST))
				{
					htmltext = event;
				}
				else if (!hasQuestItems(player, NOBILITY_AMETHYST) && hasQuestItems(player, FERTILITY_PERIDOT))
				{
					if (!hasQuestItems(player, IMMORTAL_LOVE))
					{
						giveItems(player, IMMORTAL_LOVE, 1);
					}
					
					htmltext = "rogellia_q0408_18.html";
				}
				break;
			}
			case "grain_q0408_02.html":
			{
				if (hasQuestItems(player, ROSELLAS_LETTER))
				{
					takeItems(player, ROSELLAS_LETTER, -1);
					if (!hasQuestItems(player, GREENISS_CHARM))
					{
						giveItems(player, GREENISS_CHARM, 1);
					}
				}
				
				htmltext = event;
				break;
			}
			case "thalya_q0408_02.html":
			{
				if (hasQuestItems(player, APPETIZING_APPLE))
				{
					takeItems(player, APPETIZING_APPLE, -1);
					if (!hasQuestItems(player, SAP_OF_THE_MOTHER_TREE))
					{
						giveItems(player, SAP_OF_THE_MOTHER_TREE, 1);
					}
				}
				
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
			if (npc.getId() == ROSSELA)
			{
				htmltext = "rogellia_q0408_01.htm";
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case ROSSELA:
				{
					if (!hasAtLeastOneQuestItem(player, ROSELLAS_LETTER, APPETIZING_APPLE, IMMORTAL_LOVE, GREENISS_CHARM, SAP_OF_THE_MOTHER_TREE, LUCKY_POTPOURRI) && hasQuestItems(player, FERTILITY_PERIDOT) && !hasQuestItems(player, MAGICAL_POWERS_RUBY, NOBILITY_AMETHYST, PURE_AQUAMARINE))
					{
						htmltext = "rogellia_q0408_11.html";
					}
					else if (hasQuestItems(player, ROSELLAS_LETTER))
					{
						htmltext = "rogellia_q0408_08.html";
					}
					else if (hasQuestItems(player, GREENISS_CHARM))
					{
						if (getQuestItemsCount(player, RED_DOWN) < 5)
						{
							htmltext = "rogellia_q0408_09.html";
						}
						else
						{
							htmltext = "rogellia_q0408_25.html";
						}
					}
					else if (hasQuestItems(player, APPETIZING_APPLE))
					{
						htmltext = "rogellia_q0408_15.html";
					}
					else if (hasQuestItems(player, SAP_OF_THE_MOTHER_TREE))
					{
						if (getQuestItemsCount(player, GOLD_LEAVES) < 5)
						{
							htmltext = "rogellia_q0408_16.html";
						}
						else
						{
							htmltext = "rogellia_q0408_26.html";
						}
					}
					else if (hasQuestItems(player, IMMORTAL_LOVE))
					{
						htmltext = "rogellia_q0408_19.html";
					}
					else if (hasQuestItems(player, LUCKY_POTPOURRI))
					{
						if (getQuestItemsCount(player, AMETHYST) < 2)
						{
							htmltext = "rogellia_q0408_20.html";
						}
						else
						{
							htmltext = "rogellia_q0408_27.html";
						}
					}
					else
					{
						if (!hasAtLeastOneQuestItem(player, ROSELLAS_LETTER, APPETIZING_APPLE, IMMORTAL_LOVE, GREENISS_CHARM, SAP_OF_THE_MOTHER_TREE, LUCKY_POTPOURRI) && hasQuestItems(player, FERTILITY_PERIDOT, MAGICAL_POWERS_RUBY, NOBILITY_AMETHYST, PURE_AQUAMARINE))
						{
							giveAdena(player, 163800, true);
							if (!hasQuestItems(player, ETERNITY_DIAMOND))
							{
								giveItems(player, ETERNITY_DIAMOND, 1);
							}
							
							final int level = player.getLevel();
							if (level >= 20)
							{
								addExpAndSp(player, 320534, 22532);
							}
							else if (level == 19)
							{
								addExpAndSp(player, 456128, 29230);
							}
							else
							{
								addExpAndSp(player, 591724, 35928);
							}
							
							qs.exitQuest(false, true);
							player.sendPacket(new SocialAction(player.getObjectId(), 3));
							htmltext = "rogellia_q0408_24.html";
						}
					}
					break;
				}
				case GREENIS:
				{
					if (hasQuestItems(player, ROSELLAS_LETTER))
					{
						htmltext = "grain_q0408_01.html";
					}
					else if (hasQuestItems(player, GREENISS_CHARM))
					{
						if (getQuestItemsCount(player, RED_DOWN) < 5)
						{
							htmltext = "grain_q0408_03.html";
						}
						else
						{
							takeItems(player, RED_DOWN, -1);
							if (!hasQuestItems(player, MAGICAL_POWERS_RUBY))
							{
								giveItems(player, MAGICAL_POWERS_RUBY, 1);
							}
							
							takeItems(player, GREENISS_CHARM, -1);
							htmltext = "grain_q0408_04.html";
						}
					}
					break;
				}
				case THALIA:
				{
					if (hasQuestItems(player, APPETIZING_APPLE))
					{
						htmltext = "thalya_q0408_01.html";
					}
					else if (hasQuestItems(player, SAP_OF_THE_MOTHER_TREE))
					{
						if (getQuestItemsCount(player, GOLD_LEAVES) < 5)
						{
							htmltext = "thalya_q0408_03.html";
						}
						else
						{
							if (!hasQuestItems(player, PURE_AQUAMARINE))
							{
								giveItems(player, PURE_AQUAMARINE, 1);
							}
							
							takeItems(player, GOLD_LEAVES, -1);
							takeItems(player, SAP_OF_THE_MOTHER_TREE, -1);
							htmltext = "thalya_q0408_04.html";
						}
					}
					break;
				}
				case NORTHWIND:
				{
					if (hasQuestItems(player, IMMORTAL_LOVE))
					{
						takeItems(player, IMMORTAL_LOVE, -1);
						if (!hasQuestItems(player, LUCKY_POTPOURRI))
						{
							giveItems(player, LUCKY_POTPOURRI, 1);
						}
						
						htmltext = "northwindel_q0408_01.html";
					}
					else if (hasQuestItems(player, LUCKY_POTPOURRI))
					{
						if (getQuestItemsCount(player, AMETHYST) < 2)
						{
							htmltext = "northwindel_q0408_02.html";
						}
						else
						{
							takeItems(player, AMETHYST, -1);
							if (!hasQuestItems(player, NOBILITY_AMETHYST))
							{
								giveItems(player, NOBILITY_AMETHYST, 1);
							}
							
							takeItems(player, LUCKY_POTPOURRI, -1);
							htmltext = "northwindel_q0408_03.html";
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
				case DRYAD_ELDER:
				{
					if (hasQuestItems(killer, SAP_OF_THE_MOTHER_TREE) && (getQuestItemsCount(killer, GOLD_LEAVES) < 5) && (getRandom(100) < 40))
					{
						giveItems(killer, GOLD_LEAVES, 1);
						if (getQuestItemsCount(killer, GOLD_LEAVES) >= 5)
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
				case SUKAR_WERERAT_LEADER:
				{
					if (hasQuestItems(killer, LUCKY_POTPOURRI) && (getQuestItemsCount(killer, AMETHYST) < 2) && (getRandom(100) < 40))
					{
						giveItems(killer, AMETHYST, 1);
						if (getQuestItemsCount(killer, AMETHYST) >= 2)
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
				case PINCER_SPIDER:
				{
					if (hasQuestItems(killer, GREENISS_CHARM) && (getQuestItemsCount(killer, RED_DOWN) < 5) && (getRandom(100) < 70))
					{
						giveItems(killer, RED_DOWN, 1);
						if (getQuestItemsCount(killer, RED_DOWN) >= 5)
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
