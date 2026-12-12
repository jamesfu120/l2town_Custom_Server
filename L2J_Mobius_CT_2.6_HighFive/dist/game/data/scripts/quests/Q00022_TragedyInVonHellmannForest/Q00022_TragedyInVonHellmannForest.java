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
package quests.Q00022_TragedyInVonHellmannForest;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q00021_HiddenTruth.Q00021_HiddenTruth;

/**
 * Tragedy in Von Hellmann Forest (22)
 * @author Joxit, Mobius
 */
public class Q00022_TragedyInVonHellmannForest extends Quest
{
	// NPCs
	private static final int INNOCENTIN = 31328;
	private static final int TIFAREN = 31334;
	private static final int WELL = 31527;
	private static final int GHOST_OF_PRIEST = 31528;
	private static final int GHOST_OF_ADVENTURER = 31529;
	
	// Mobs
	private static final int[] MOBS =
	{
		21553, // Trampled Man
		21554, // Trampled Man
		21555, // Slaughter Executioner
		21556, // Slaughter Executioner
		21561, // Sacrificed Man
	};
	private static final int SOUL_OF_WELL = 27217;
	
	// Items
	private static final int CROSS_OF_EINHASAD = 7141;
	private static final int LOST_SKULL_OF_ELF = 7142;
	private static final int LETTER_OF_INNOCENTIN = 7143;
	private static final int JEWEL_OF_ADVENTURER_1 = 7144;
	private static final int JEWEL_OF_ADVENTURER_2 = 7145;
	private static final int SEALED_REPORT_BOX = 7146;
	private static final int REPORT_BOX = 7147;
	
	// Misc
	private static final int MIN_LEVEL = 63;
	private static final int REWARD_LEVEL = 64;
	private static final Location PRIEST_LOC = new Location(38354, -49777, -1128);
	private static final Location SOUL_WELL_LOC = new Location(34706, -54590, -2054);
	private static int _tifarenOwner = 0;
	private static Npc _soulWellNpc = null;
	
	public Q00022_TragedyInVonHellmannForest()
	{
		super(22);
		addKillId(MOBS);
		addKillId(SOUL_OF_WELL);
		addAttackId(SOUL_OF_WELL);
		addStartNpc(TIFAREN);
		addTalkId(INNOCENTIN, TIFAREN, WELL, GHOST_OF_PRIEST, GHOST_OF_ADVENTURER);
		registerQuestItems(LOST_SKULL_OF_ELF, CROSS_OF_EINHASAD, REPORT_BOX, JEWEL_OF_ADVENTURER_1, JEWEL_OF_ADVENTURER_2, SEALED_REPORT_BOX);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		String htmltext = null;
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "31529-02.html":
			case "31529-04.html":
			case "31529-05.html":
			case "31529-06.html":
			case "31529-07.html":
			case "31529-09.html":
			case "31529-13.html":
			case "31529-13a.html":
			case "31528-02.html":
			case "31528-03.html":
			case "31528-05.html":
			case "31528-06.html":
			case "31528-07.html":
			case "31328-13.html":
			case "31328-06.html":
			case "31328-05.html":
			case "31328-02.html":
			case "31328-07.html":
			case "31328-08.html":
			case "31328-14.html":
			case "31328-15.html":
			case "31328-16.html":
			case "31328-17.html":
			case "31328-18.html":
			case "31334-12.html":
			{
				htmltext = event;
				break;
			}
			case "31334-02.htm":
			{
				if (qs.isCreated())
				{
					final QuestState q21 = player.getQuestState(Q00021_HiddenTruth.class.getSimpleName());
					if ((player.getLevel() >= MIN_LEVEL) && (q21 != null) && q21.isCompleted())
					{
						htmltext = event;
					}
					else
					{
						htmltext = "31334-03.html";
					}
				}
				break;
			}
			case "31334-04.html":
			{
				final QuestState q21 = player.getQuestState(Q00021_HiddenTruth.class.getSimpleName());
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && (q21 != null) && q21.isCompleted())
				{
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "31334-06.html":
			{
				final int cond = qs.getCond();
				if ((cond >= 1) && (cond <= 3))
				{
					if (hasQuestItems(player, CROSS_OF_EINHASAD))
					{
						htmltext = event;
					}
					else
					{
						qs.setCond(2, true);
						htmltext = "31334-07.html";
					}
				}
				break;
			}
			case "31334-08.html":
			{
				if (qs.isCond(3) && hasQuestItems(player, CROSS_OF_EINHASAD))
				{
					qs.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "31334-13.html":
			{
				final int cond = qs.getCond();
				if (((5 <= cond) && (cond <= 7)) && hasQuestItems(player, CROSS_OF_EINHASAD))
				{
					if (_tifarenOwner == 0)
					{
						final int objectId = player.getObjectId();
						_tifarenOwner = objectId;
						
						final Npc ghost2 = addSpawn(GHOST_OF_PRIEST, PRIEST_LOC, true, 0);
						ghost2.setScriptValue(objectId);
						startScriptTimer("DESPAWN_GHOST2", 1000 * 120, ghost2, player);
						ghost2.broadcastPacket(new NpcSay(ghost2.getObjectId(), ChatType.NPC_GENERAL, ghost2.getId(), NpcStringId.DID_YOU_CALL_ME_S1).addStringParameter(player.getName()));
						
						if (((cond == 5) || (cond == 6)) && hasQuestItems(player, LOST_SKULL_OF_ELF))
						{
							takeItems(player, LOST_SKULL_OF_ELF, -1);
							qs.setCond(7, true);
						}
						
						htmltext = event;
					}
					else
					{
						qs.setCond(6, true);
						htmltext = "31334-14.html";
					}
				}
				break;
			}
			case "31528-04.html":
			{
				if (npc.getScriptValue() == player.getObjectId())
				{
					playSound(player, QuestSound.AMBSOUND_HORROR_03);
					htmltext = event;
				}
				break;
			}
			case "31528-08.html":
			{
				if (hasScriptTimer("DESPAWN_GHOST2", npc, player) && (npc.getScriptValue() == player.getObjectId()))
				{
					cancelScriptTimer("DESPAWN_GHOST2", npc, player);
					npc.setScriptValue(0);
					startScriptTimer("DESPAWN_GHOST2", 1000 * 3, npc, player);
					qs.setCond(8);
					htmltext = event;
				}
				break;
			}
			case "31328-03.html":
			{
				if (qs.isCond(8) && hasQuestItems(player, CROSS_OF_EINHASAD))
				{
					takeItems(player, CROSS_OF_EINHASAD, -1);
					htmltext = event;
				}
				break;
			}
			case "31328-09.html":
			{
				if (qs.isCond(8) && !hasQuestItems(player, CROSS_OF_EINHASAD))
				{
					giveItems(player, LETTER_OF_INNOCENTIN, 1);
					qs.setCond(9, true);
					htmltext = event;
				}
				break;
			}
			case "31328-11.html":
			{
				if (qs.isCond(14) && hasQuestItems(player, REPORT_BOX))
				{
					takeItems(player, REPORT_BOX, -1);
					qs.setCond(15, true);
					htmltext = event;
				}
				break;
			}
			case "31328-19.html":
			{
				if (qs.isCond(15))
				{
					qs.setCond(16, true);
					htmltext = event;
				}
				break;
			}
			case "31527-02.html":
			{
				if (qs.isCond(10) && (_soulWellNpc == null))
				{
					_soulWellNpc = addSpawn(SOUL_OF_WELL, SOUL_WELL_LOC, true, 0);
					startScriptTimer("activateSoulOfWell", 90000, _soulWellNpc, player);
					startScriptTimer("despawnSoulOfWell", 120000, _soulWellNpc, player);
					_soulWellNpc.getAI().setIntentionAttack(player);
					playSound(player, QuestSound.SKILLSOUND_ANTARAS_FEAR);
					htmltext = event;
				}
				else
				{
					htmltext = "31527-03.html";
				}
				break;
			}
			case "31529-03.html":
			{
				if (qs.isCond(9) && hasQuestItems(player, LETTER_OF_INNOCENTIN))
				{
					takeItems(player, LETTER_OF_INNOCENTIN, -1);
					qs.setMemoState(8);
					htmltext = event;
				}
				break;
			}
			case "31529-08.html":
			{
				if (qs.isMemoState(8))
				{
					qs.setMemoState(9);
					htmltext = event;
				}
				break;
			}
			case "31529-11.html":
			{
				if (qs.isMemoState(9))
				{
					giveItems(player, JEWEL_OF_ADVENTURER_1, 1);
					qs.setCond(10, true);
					qs.setMemoState(10);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (getQuestState(player, false) == null)
		{
			return;
		}
		
		switch (event)
		{
			case "DESPAWN_GHOST2":
			{
				_tifarenOwner = 0;
				if (npc.getScriptValue() != 0)
				{
					npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.I_M_CONFUSED_MAYBE_IT_S_TIME_TO_GO_BACK));
				}
				
				npc.deleteMe();
				break;
			}
			case "activateSoulOfWell":
			{
				// This enables onAttack ELSE IF block which allows the player to proceed the quest.
				npc.setScriptValue(1);
				break;
			}
			case "despawnSoulOfWell":
			{
				// If the player fails to proceed the quest in 2 minutes, the soul is unspawned.
				if (!npc.isDead())
				{
					_soulWellNpc = null;
				}
				
				npc.deleteMe();
				break;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		final QuestState qs = getQuestState(talker, true);
		String htmltext = getNoQuestMsg(talker);
		switch (npc.getId())
		{
			case TIFAREN:
			{
				switch (qs.getCond())
				{
					case 0:
					{
						if (qs.isCreated())
						{
							htmltext = "31334-01.htm";
						}
						else if (qs.isCompleted())
						{
							htmltext = getAlreadyCompletedMsg(talker);
						}
						break;
					}
					case 1:
					case 2:
					case 3:
					{
						htmltext = "31334-05.html";
						break;
					}
					case 4:
					case 5:
					{
						if (hasQuestItems(talker, CROSS_OF_EINHASAD))
						{
							if (!hasQuestItems(talker, LOST_SKULL_OF_ELF))
							{
								htmltext = "31334-09.html";
							}
							else if (_tifarenOwner == 0)
							{
								htmltext = "31334-10.html";
							}
							else
							{
								htmltext = "31334-11.html";
							}
						}
						break;
					}
					case 6:
					case 7:
					{
						if (hasQuestItems(talker, CROSS_OF_EINHASAD))
						{
							if (_tifarenOwner == 0)
							{
								htmltext = "31334-17.html";
							}
							else if (_tifarenOwner == talker.getObjectId())
							{
								htmltext = "31334-15.html";
							}
							else
							{
								htmltext = "31334-16.html";
								qs.setCond(6, true);
							}
						}
						break;
					}
					case 8:
					{
						if (hasQuestItems(talker, CROSS_OF_EINHASAD))
						{
							htmltext = "31334-19.html";
						}
						break;
					}
				}
				break;
			}
			case GHOST_OF_PRIEST:
			{
				playSound(talker, QuestSound.AMBSOUND_HORROR_15);
				if (npc.getScriptValue() == talker.getObjectId())
				{
					htmltext = "31528-01.html";
				}
				else
				{
					htmltext = "31528-01a.html";
				}
				break;
			}
			case INNOCENTIN:
			{
				switch (qs.getCond())
				{
					case 1:
					case 2:
					case 3:
					case 4:
					case 5:
					case 6:
					case 7:
					{
						if (hasQuestItems(talker, CROSS_OF_EINHASAD))
						{
							htmltext = "31328-01b.html";
						}
						else
						{
							giveItems(talker, CROSS_OF_EINHASAD, 1);
							qs.setCond(3, true);
							htmltext = "31328-01.html";
						}
						break;
					}
					case 8:
					{
						if (hasQuestItems(talker, CROSS_OF_EINHASAD))
						{
							htmltext = "31328-02.html";
						}
						else
						{
							htmltext = "31328-04.html";
						}
						break;
					}
					case 9:
					{
						htmltext = "31328-09a.html";
						break;
					}
					case 14:
					{
						if (hasQuestItems(talker, REPORT_BOX))
						{
							htmltext = "31328-10.html";
						}
						break;
					}
					case 15:
					{
						htmltext = "31328-12.html";
						break;
					}
					case 16:
					{
						addExpAndSp(talker, 345966, 31578);
						qs.exitQuest(false, true);
						if (talker.getLevel() >= REWARD_LEVEL)
						{
							htmltext = "31328-20.html";
						}
						else
						{
							htmltext = "31328-21.html";
						}
						break;
					}
				}
				break;
			}
			case WELL:
			{
				switch (qs.getCond())
				{
					case 10:
					{
						if (hasQuestItems(talker, JEWEL_OF_ADVENTURER_1))
						{
							htmltext = "31527-01.html";
							playSound(talker, QuestSound.AMBSOUND_HORROR_01);
						}
						break;
					}
					case 11:
					case 12:
					{
						if (hasQuestItems(talker, JEWEL_OF_ADVENTURER_2) && !hasQuestItems(talker, SEALED_REPORT_BOX))
						{
							giveItems(talker, SEALED_REPORT_BOX, 1);
							qs.setCond(13, true);
							htmltext = "31527-04.html";
						}
						break;
					}
					case 13:
					case 14:
					case 15:
					case 16:
					{
						htmltext = "31527-05.html";
						break;
					}
				}
				break;
			}
			case GHOST_OF_ADVENTURER:
			{
				switch (qs.getCond())
				{
					case 9:
					{
						switch (qs.getMemoState())
						{
							case 0:
							{
								if (hasQuestItems(talker, LETTER_OF_INNOCENTIN))
								{
									htmltext = "31529-01.html";
								}
								break;
							}
							case 8:
							{
								htmltext = "31529-03a.html";
								break;
							}
							case 9:
							{
								htmltext = "31529-10.html";
								break;
							}
						}
						break;
					}
					case 10:
					{
						if (hasQuestItems(talker, JEWEL_OF_ADVENTURER_1))
						{
							final int id = qs.getMemoState();
							if (id == 10)
							{
								htmltext = "31529-12.html";
							}
							else if (id == 11)
							{
								htmltext = "31529-14.html";
							}
						}
						break;
					}
					case 11:
					{
						if (hasQuestItems(talker, JEWEL_OF_ADVENTURER_2) && !hasQuestItems(talker, SEALED_REPORT_BOX))
						{
							htmltext = "31529-15.html";
							qs.setCond(12, true);
						}
						break;
					}
					case 13:
					{
						if (hasQuestItems(talker, JEWEL_OF_ADVENTURER_2) && hasQuestItems(talker, SEALED_REPORT_BOX))
						{
							giveItems(talker, REPORT_BOX, 1);
							takeItems(talker, SEALED_REPORT_BOX, -1);
							takeItems(talker, JEWEL_OF_ADVENTURER_2, -1);
							qs.setCond(14, true);
							htmltext = "31529-16.html";
						}
						break;
					}
					case 14:
					{
						if (hasQuestItems(talker, REPORT_BOX))
						{
							htmltext = "31529-17.html";
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final QuestState qs = getQuestState(attacker, false);
		if ((qs != null) && qs.isCond(10) && hasQuestItems(attacker, JEWEL_OF_ADVENTURER_1))
		{
			if (qs.isMemoState(10))
			{
				qs.setMemoState(11);
			}
			else if (npc.isScriptValue(1))
			{
				takeItems(attacker, JEWEL_OF_ADVENTURER_1, -1);
				giveItems(attacker, JEWEL_OF_ADVENTURER_2, 1);
				qs.setCond(11, true);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (!LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, killer, npc, true))
		{
			return;
		}
		
		if (npc.getId() == SOUL_OF_WELL)
		{
			_soulWellNpc = null;
			return;
		}
		
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(4) && hasQuestItems(killer, CROSS_OF_EINHASAD) && !hasQuestItems(killer, LOST_SKULL_OF_ELF) && (getRandom(100) < 10))
		{
			giveItems(killer, LOST_SKULL_OF_ELF, 1);
			qs.setCond(5, true);
		}
	}
}
