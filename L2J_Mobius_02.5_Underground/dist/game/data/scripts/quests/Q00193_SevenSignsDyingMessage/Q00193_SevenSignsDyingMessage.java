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
package quests.Q00193_SevenSignsDyingMessage;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

import quests.Q00192_SevenSignsSeriesOfDoubt.Q00192_SevenSignsSeriesOfDoubt;

/**
 * Seven Signs, Dying Message (193)
 * @author Adry_85, Mobius
 */
public class Q00193_SevenSignsDyingMessage extends Quest
{
	// NPCs
	private static final int SHILENS_EVIL_THOUGHTS = 27343;
	private static final int HOLLINT = 30191;
	private static final int SIR_GUSTAV_ATHEBALDT = 30760;
	private static final int CAIN = 32569;
	private static final int ERIC = 32570;
	
	// Items
	private static final int JACOBS_NECKLACE = 13814;
	private static final int DEADMANS_HERB = 13816;
	private static final int SCULPTURE_OF_DOUBT = 14353;
	
	// Misc
	private static final int MIN_LEVEL = 79;
	private boolean isBusy = false;
	
	// Skill
	private static final SkillHolder NPC_HEAL = new SkillHolder(4065, 8);
	
	public Q00193_SevenSignsDyingMessage()
	{
		super(193);
		addStartNpc(HOLLINT);
		addTalkId(HOLLINT, CAIN, ERIC, SIR_GUSTAV_ATHEBALDT);
		addKillId(SHILENS_EVIL_THOUGHTS);
		registerQuestItems(JACOBS_NECKLACE, DEADMANS_HERB, SCULPTURE_OF_DOUBT);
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
			case "hollin_q0193_04.html":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				giveItems(player, JACOBS_NECKLACE, 1);
				htmltext = event;
				break;
			}
			case "priest_kein_q0193_02.html":
			case "priest_kein_q0193_03.html":
			case "priest_kein_q0193_04.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, JACOBS_NECKLACE))
				{
					htmltext = event;
				}
				break;
			}
			case "priest_kein_q0193_05.html":
			{
				if (qs.isCond(1) && hasQuestItems(player, JACOBS_NECKLACE))
				{
					takeItems(player, JACOBS_NECKLACE, -1);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "showmovie":
			{
				if (qs.isCond(3) && hasQuestItems(player, DEADMANS_HERB))
				{
					takeItems(player, DEADMANS_HERB, -1);
					qs.setCond(4, true);
					playMovie(player, Movie.SSQ_DYING_MASSAGE);
					return "";
				}
				break;
			}
			case "priest_kein_q0193_13.html":
			case "priest_kein_q0193_14.html":
			{
				if (qs.isCond(5) && hasQuestItems(player, SCULPTURE_OF_DOUBT))
				{
					htmltext = event;
				}
				break;
			}
			case "priest_kein_q0193_15.html":
			{
				if (qs.isCond(5) && hasQuestItems(player, SCULPTURE_OF_DOUBT))
				{
					takeItems(player, SCULPTURE_OF_DOUBT, -1);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "herbalist_eric_q0193_02.html":
			{
				if (qs.isCond(2))
				{
					giveItems(player, DEADMANS_HERB, 1);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "fight":
			{
				htmltext = "priest_kein_q0193_09a.html";
				if (qs.isCond(4))
				{
					isBusy = true;
					final NpcSay ns = new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.S1_THAT_STRANGER_MUST_BE_DEFEATED_HERE_IS_THE_ULTIMATE_HELP);
					ns.addStringParameter(player.getName());
					npc.broadcastPacket(ns);
					startScriptTimer("heal", 30000 - getRandom(20000), npc, player);
					final Monster monster = addSpawn(SHILENS_EVIL_THOUGHTS, 82425, 47232, -3216, 0, false, 0, false).asMonster();
					monster.broadcastPacket(new NpcSay(monster.getObjectId(), ChatType.NPC_GENERAL, monster.getId(), NpcStringId.YOU_ARE_NOT_THE_OWNER_OF_THAT_ITEM));
					monster.setRunning();
					monster.addDamageHate(player, 0, 999);
					monster.getAI().setIntentionAttack(player);
					startScriptTimer("despawn", 300000, monster);
				}
				break;
			}
			case "reward":
			{
				if (qs.isCond(6))
				{
					if (player.getLevel() >= MIN_LEVEL)
					{
						addExpAndSp(player, 52518015, 5817677);
						qs.exitQuest(false, true);
						htmltext = "sir_gustaf_athebaldt_q0193_02.html";
					}
					else
					{
						htmltext = "level_check.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "despawn":
			{
				if (npc.getId() == SHILENS_EVIL_THOUGHTS)
				{
					if (!npc.isDead())
					{
						isBusy = false;
						npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.NEXT_TIME_YOU_WILL_NOT_ESCAPE));
						npc.deleteMe();
						cancelScriptTimers("heal");
					}
				}
				break;
			}
			case "heal":
			{
				if (getQuestState(player, false) == null)
				{
					break;
				}
				
				if (!npc.isInsideRadius3D(player, 600))
				{
					final NpcSay ns = new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.LOOK_HERE_S1_DON_T_FALL_TOO_FAR_BEHIND);
					ns.addStringParameter(player.getName());
					npc.broadcastPacket(ns);
				}
				else if (!player.isDead())
				{
					npc.setTarget(player);
					npc.doCast(NPC_HEAL.getSkill());
				}
				
				startScriptTimer("heal", 30000 - getRandom(20000), npc, player);
				break;
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(player, 4);
		if (partyMember == null)
		{
			return;
		}
		
		if (npc.isInsideRadius3D(partyMember, PlayerConfig.ALT_PARTY_RANGE))
		{
			giveItems(partyMember, SCULPTURE_OF_DOUBT, 1);
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_FINISH);
			getQuestState(partyMember, false).setCond(5);
		}
		
		isBusy = false;
		cancelScriptTimers("despawn");
		cancelScriptTimers("heal");
		npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.S1_YOU_MAY_HAVE_WON_THIS_TIME_BUT_NEXT_TIME_I_WILL_SURELY_CAPTURE_YOU).addStringParameter(partyMember.getName()));
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			case State.CREATED:
			{
				if (npc.getId() == HOLLINT)
				{
					qs = player.getQuestState(Q00192_SevenSignsSeriesOfDoubt.class.getSimpleName());
					htmltext = ((player.getLevel() >= MIN_LEVEL) && (qs != null) && qs.isCompleted()) ? "hollin_q0193_01.htm" : "hollin_q0193_03.html";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case HOLLINT:
					{
						if (qs.isCond(1) && hasQuestItems(player, JACOBS_NECKLACE))
						{
							htmltext = "hollin_q0193_05.html";
						}
						break;
					}
					case CAIN:
					{
						switch (qs.getCond())
						{
							case 1:
							{
								if (hasQuestItems(player, JACOBS_NECKLACE))
								{
									htmltext = "priest_kein_q0193_01.html";
								}
								break;
							}
							case 2:
							{
								htmltext = "priest_kein_q0193_06.html";
								break;
							}
							case 3:
							{
								if (hasQuestItems(player, DEADMANS_HERB))
								{
									htmltext = "priest_kein_q0193_07.html";
								}
								break;
							}
							case 4:
							{
								htmltext = isBusy ? "priest_kein_q0193_09b.html" : "priest_kein_q0193_09.html";
								break;
							}
							case 5:
							{
								if (hasQuestItems(player, SCULPTURE_OF_DOUBT))
								{
									htmltext = "priest_kein_q0193_12.html";
								}
								break;
							}
						}
						break;
					}
					case ERIC:
					{
						switch (qs.getCond())
						{
							case 2:
							{
								htmltext = "herbalist_eric_q0193_01.html";
								break;
							}
							case 3:
							{
								htmltext = "herbalist_eric_q0193_03.html";
								break;
							}
						}
						break;
					}
					case SIR_GUSTAV_ATHEBALDT:
					{
						if (qs.isCond(6))
						{
							htmltext = "sir_gustaf_athebaldt_q0193_01.html";
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
}
