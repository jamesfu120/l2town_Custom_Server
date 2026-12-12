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
package quests.Q00407_PathOfTheElvenScout;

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
 * Path of the Elven Scout (407)
 * @author ivantotov, Mobius
 */
public class Q00407_PathOfTheElvenScout extends Quest
{
	// NPCs
	private static final int MASTER_REORIA = 30328;
	private static final int GUARD_BABENCO = 30334;
	private static final int GUARD_MORETTI = 30337;
	private static final int PRIAS = 30426;
	
	// Items
	private static final int REISAS_LETTER = 1207;
	private static final int PRIASS_1ND_TORN_LETTER = 1208;
	private static final int PRIASS_2ND_TORN_LETTER = 1209;
	private static final int PRIASS_3ND_TORN_LETTER = 1210;
	private static final int PRIASS_4ND_TORN_LETTER = 1211;
	private static final int MORETTIES_HERB = 1212;
	private static final int MORETTIS_LETTER = 1214;
	private static final int PRIASS_LETTER = 1215;
	private static final int HONORARY_GUARD = 1216;
	private static final int REISAS_RECOMMENDATION = 1217;
	private static final int RUSTED_KEY = 1293;
	
	// Monster
	private static final int OL_MAHUM_PATROL = 20053;
	
	// Quest Monster
	private static final int OL_MAHUM_SENTRY = 27031;
	
	// Misc
	private static final int MIN_LEVEL = 18;
	
	public Q00407_PathOfTheElvenScout()
	{
		super(407, "Path of the Elven Scout");
		addStartNpc(MASTER_REORIA);
		addTalkId(MASTER_REORIA, GUARD_BABENCO, GUARD_MORETTI, PRIAS);
		addKillId(OL_MAHUM_PATROL, OL_MAHUM_SENTRY);
		addAttackId(OL_MAHUM_PATROL, OL_MAHUM_SENTRY);
		registerQuestItems(REISAS_LETTER, PRIASS_1ND_TORN_LETTER, PRIASS_2ND_TORN_LETTER, PRIASS_3ND_TORN_LETTER, PRIASS_4ND_TORN_LETTER, MORETTIES_HERB, MORETTIS_LETTER, PRIASS_LETTER, HONORARY_GUARD, RUSTED_KEY);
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
				if (player.getPlayerClass() == PlayerClass.ELVEN_FIGHTER)
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						if (hasQuestItems(player, REISAS_RECOMMENDATION))
						{
							htmltext = "master_reoria_q0407_04.htm";
						}
						else
						{
							qs.startQuest();
							qs.unset("variable");
							giveItems(player, REISAS_LETTER, 1);
							htmltext = "master_reoria_q0407_05.htm";
						}
					}
					else
					{
						htmltext = "master_reoria_q0407_03.htm";
					}
				}
				else if (player.getPlayerClass() == PlayerClass.ELVEN_SCOUT)
				{
					htmltext = "master_reoria_q0407_02a.htm";
				}
				else
				{
					htmltext = "master_reoria_q0407_02.htm";
				}
				break;
			}
			case "guard_moretti_q0407_02.html":
			{
				htmltext = event;
				break;
			}
			case "guard_moretti_q0407_03.html":
			{
				if (hasQuestItems(player, REISAS_LETTER))
				{
					takeItems(player, REISAS_LETTER, -1);
					qs.set("variable", 1);
					qs.setCond(2, true);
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
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated() || qs.isCompleted())
		{
			if (npc.getId() == MASTER_REORIA)
			{
				htmltext = "master_reoria_q0407_01.htm";
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case MASTER_REORIA:
				{
					if (hasQuestItems(player, REISAS_LETTER))
					{
						htmltext = "master_reoria_q0407_06.html";
					}
					else if ((qs.getInt("variable") == 1) && !hasAtLeastOneQuestItem(player, REISAS_LETTER, HONORARY_GUARD))
					{
						htmltext = "master_reoria_q0407_08.html";
					}
					else if (hasQuestItems(player, HONORARY_GUARD))
					{
						takeItems(player, HONORARY_GUARD, -1);
						giveItems(player, REISAS_RECOMMENDATION, 1);
						final int level = player.getLevel();
						if (level >= 20)
						{
							addExpAndSp(player, 320534, 19932);
						}
						else if (level == 19)
						{
							addExpAndSp(player, 456128, 26630);
						}
						else
						{
							addExpAndSp(player, 591724, 33328);
						}
						
						giveAdena(player, 163800, true);
						qs.exitQuest(false, true);
						player.sendPacket(new SocialAction(player.getObjectId(), 3));
						htmltext = "master_reoria_q0407_07.html";
					}
					break;
				}
				case GUARD_BABENCO:
				{
					if (qs.getInt("variable") == 1)
					{
						htmltext = "guard_babenco_q0407_01.html";
					}
					break;
				}
				case GUARD_MORETTI:
				{
					final long letterCount = getQuestItemsCount(player, PRIASS_1ND_TORN_LETTER, PRIASS_2ND_TORN_LETTER, PRIASS_3ND_TORN_LETTER, PRIASS_4ND_TORN_LETTER);
					if (hasQuestItems(player, REISAS_LETTER) && (letterCount == 0))
					{
						htmltext = "guard_moretti_q0407_01.html";
					}
					else if ((qs.getInt("variable") == 1) && !hasAtLeastOneQuestItem(player, MORETTIS_LETTER, PRIASS_LETTER, HONORARY_GUARD))
					{
						if (letterCount == 0)
						{
							htmltext = "guard_moretti_q0407_04.html";
						}
						else if (letterCount < 4)
						{
							htmltext = "guard_moretti_q0407_05.html";
						}
						else
						{
							takeItems(player, -1, PRIASS_1ND_TORN_LETTER, PRIASS_2ND_TORN_LETTER, PRIASS_3ND_TORN_LETTER, PRIASS_4ND_TORN_LETTER);
							giveItems(player, MORETTIES_HERB, 1);
							giveItems(player, MORETTIS_LETTER, 1);
							qs.setCond(4, true);
							htmltext = "guard_moretti_q0407_06.html";
						}
					}
					else if (hasQuestItems(player, PRIASS_LETTER))
					{
						takeItems(player, PRIASS_LETTER, -1);
						giveItems(player, HONORARY_GUARD, 1);
						qs.setCond(8, true);
						htmltext = "guard_moretti_q0407_07.html";
					}
					else if (hasQuestItems(player, MORETTIES_HERB, MORETTIS_LETTER))
					{
						htmltext = "guard_moretti_q0407_09.html";
					}
					else if (hasQuestItems(player, HONORARY_GUARD))
					{
						htmltext = "guard_moretti_q0407_08.html";
					}
					break;
				}
				case PRIAS:
				{
					if (hasQuestItems(player, MORETTIS_LETTER, MORETTIES_HERB))
					{
						if (!hasQuestItems(player, RUSTED_KEY))
						{
							qs.setCond(5, true);
							htmltext = "prigun_q0407_01.html";
						}
						else
						{
							takeItems(player, -1, RUSTED_KEY, MORETTIES_HERB, MORETTIS_LETTER);
							giveItems(player, PRIASS_LETTER, 1);
							qs.setCond(7, true);
							htmltext = "prigun_q0407_02.html";
						}
					}
					else if (hasQuestItems(player, PRIASS_LETTER))
					{
						htmltext = "prigun_q0407_04.html";
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final QuestState qs = getQuestState(attacker, false);
		if ((qs != null) && qs.isStarted())
		{
			npc.setScriptValue(attacker.getObjectId());
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.isScriptValue(killer.getObjectId()) && LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, false))
		{
			final QuestState qs = getQuestState(killer, false);
			if (qs == null)
			{
				return;
			}
			
			if (npc.getId() == OL_MAHUM_SENTRY)
			{
				if (qs.isCond(5) && (getRandom(10) < 6) && hasQuestItems(qs.getPlayer(), MORETTIES_HERB, MORETTIS_LETTER) && !hasQuestItems(qs.getPlayer(), RUSTED_KEY))
				{
					giveItems(qs.getPlayer(), RUSTED_KEY, 1);
					qs.setCond(6, true);
				}
			}
			else if (qs.isCond(2))
			{
				final boolean has1stLetter = hasQuestItems(qs.getPlayer(), PRIASS_1ND_TORN_LETTER);
				final boolean has2ndLetter = hasQuestItems(qs.getPlayer(), PRIASS_2ND_TORN_LETTER);
				final boolean has3rdLetter = hasQuestItems(qs.getPlayer(), PRIASS_3ND_TORN_LETTER);
				final boolean has4thLetter = hasQuestItems(qs.getPlayer(), PRIASS_4ND_TORN_LETTER);
				if (!(has1stLetter && has2ndLetter && has3rdLetter && has4thLetter))
				{
					if (!has1stLetter)
					{
						giveLetterAndCheckState(PRIASS_1ND_TORN_LETTER, qs);
					}
					else if (!has2ndLetter)
					{
						giveLetterAndCheckState(PRIASS_2ND_TORN_LETTER, qs);
					}
					else if (!has3rdLetter)
					{
						giveLetterAndCheckState(PRIASS_3ND_TORN_LETTER, qs);
					}
					else if (!has4thLetter)
					{
						giveLetterAndCheckState(PRIASS_4ND_TORN_LETTER, qs);
					}
				}
			}
		}
	}
	
	private void giveLetterAndCheckState(int letterId, QuestState qs)
	{
		giveItems(qs.getPlayer(), letterId, 1);
		if (getQuestItemsCount(qs.getPlayer(), PRIASS_1ND_TORN_LETTER, PRIASS_2ND_TORN_LETTER, PRIASS_3ND_TORN_LETTER, PRIASS_4ND_TORN_LETTER) >= 4)
		{
			qs.setCond(3, true);
		}
		else
		{
			playSound(qs.getPlayer(), QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
