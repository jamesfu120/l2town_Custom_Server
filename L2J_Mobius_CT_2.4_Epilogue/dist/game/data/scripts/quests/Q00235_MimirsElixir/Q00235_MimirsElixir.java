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
package quests.Q00235_MimirsElixir;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Mimir's Elixir (235)
 * @author Adry_85, Mobius
 */
public class Q00235_MimirsElixir extends Quest
{
	// NPCs
	private static final int JOAN = 30718;
	private static final int LADD = 30721;
	private static final int ALCHEMISTS_MIXING_URN = 31149;
	
	// Items
	private static final int STAR_OF_DESTINY = 5011;
	private static final int MAGISTERS_MIXING_STONE = 5905;
	private static final int BLOOD_FIRE = 6318;
	private static final int MIMIRS_ELIXIR = 6319;
	private static final int PURE_SILVER = 6320;
	private static final int TRUE_GOLD = 6321;
	private static final int SAGES_STONE = 6322;
	
	// Reward
	private static final int ENCHANT_WEAPON_A = 729;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	// Skill
	private static final SkillHolder QUEST_MIMIRS_ELIXIR = new SkillHolder(4339, 1);
	
	// Mobs
	private static final int CHIMERA_PIECE = 20965;
	private static final int BLOODY_GUARDIAN = 21090;
	
	public Q00235_MimirsElixir()
	{
		super(235, "Mimir's Elixir");
		addStartNpc(LADD);
		addTalkId(LADD, JOAN, ALCHEMISTS_MIXING_URN);
		addKillId(CHIMERA_PIECE, BLOODY_GUARDIAN);
		registerQuestItems(MAGISTERS_MIXING_STONE, BLOOD_FIRE, MIMIRS_ELIXIR, TRUE_GOLD, SAGES_STONE);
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
			case "magister_ladd_q0235_02.htm":
			case "magister_ladd_q0235_03.htm":
			case "magister_ladd_q0235_04.htm":
			case "magister_ladd_q0235_05.htm":
			{
				htmltext = event;
				break;
			}
			case "magister_ladd_q0235_06.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL) && hasQuestItems(player, STAR_OF_DESTINY))
				{
					qs.setMemoState(1);
					qs.startQuest();
					htmltext = event;
				}
				break;
			}
			case "magister_ladd_q0235_09.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2);
					htmltext = event;
				}
				break;
			}
			case "magister_ladd_q0235_12.html":
			{
				if (qs.isMemoState(5))
				{
					giveItems(player, MAGISTERS_MIXING_STONE, 1);
					qs.setMemoState(6);
					qs.setCond(6);
					htmltext = event;
				}
				break;
			}
			case "magister_ladd_q0235_15.html":
			{
				if (qs.isMemoState(8))
				{
					htmltext = event;
				}
				break;
			}
			case "magister_ladd_q0235_16.html":
			{
				if (qs.isMemoState(8) && hasQuestItems(player, MAGISTERS_MIXING_STONE, MIMIRS_ELIXIR))
				{
					npc.setTarget(player);
					npc.doCast(QUEST_MIMIRS_ELIXIR.getSkill());
					takeItems(player, STAR_OF_DESTINY, -1);
					giveItems(player, ENCHANT_WEAPON_A, 1);
					qs.exitQuest(false, true);
					player.broadcastSocialAction(3);
					htmltext = event;
				}
				break;
			}
			case "magister_joan_q0235_02.html":
			{
				if (qs.isMemoState(2))
				{
					htmltext = event;
				}
				break;
			}
			case "magister_joan_q0235_03.html":
			{
				if (qs.isMemoState(2))
				{
					qs.setMemoState(3);
					qs.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "magister_joan_q0235_06.html":
			{
				if (qs.isMemoState(4) && hasQuestItems(player, SAGES_STONE))
				{
					giveItems(player, TRUE_GOLD, 1);
					takeItems(player, SAGES_STONE, 1);
					qs.setMemoState(5);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "alchemical_mixing_jar_q0235_02.html":
			case "alchemical_mixing_jar_q0235_05.html":
			case "alchemical_mixing_jar_q0235_07.html":
			case "alchemical_mixing_jar_q0235_10.html":
			case "alchemical_mixing_jar_q0235_11.html":
			{
				if (qs.isMemoState(7))
				{
					htmltext = event;
				}
				break;
			}
			case "PURE_SILVER":
			{
				if (qs.isMemoState(7))
				{
					htmltext = ((hasQuestItems(player, PURE_SILVER)) ? "alchemical_mixing_jar_q0235_04.html" : "alchemical_mixing_jar_q0235_03.html");
				}
				break;
			}
			case "TRUE_GOLD":
			{
				if (qs.isMemoState(7))
				{
					htmltext = ((hasQuestItems(player, TRUE_GOLD)) ? "alchemical_mixing_jar_q0235_06.html" : "alchemical_mixing_jar_q0235_03.html");
				}
				break;
			}
			case "BLOOD_FIRE":
			{
				if (qs.isMemoState(7))
				{
					htmltext = ((hasQuestItems(player, BLOOD_FIRE)) ? "alchemical_mixing_jar_q0235_09.html" : "alchemical_mixing_jar_q0235_03.html");
				}
				break;
			}
			case "alchemical_mixing_jar_q0235_12.html":
			{
				if (qs.isMemoState(7) && hasQuestItems(player, BLOOD_FIRE, PURE_SILVER, TRUE_GOLD))
				{
					giveItems(player, MIMIRS_ELIXIR, 1);
					takeItems(player, -1, BLOOD_FIRE, PURE_SILVER, TRUE_GOLD);
					qs.setMemoState(8);
					qs.setCond(8, true);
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
		if (qs.isCreated())
		{
			if (npc.getId() == LADD)
			{
				if (player.getRace() == Race.KAMAEL)
				{
					htmltext = "magister_ladd_q0235_01c.html";
				}
				else if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "magister_ladd_q0235_01a.html";
				}
				else
				{
					htmltext = ((hasQuestItems(player, STAR_OF_DESTINY)) ? "magister_ladd_q0235_01.htm" : "magister_ladd_q0235_01b.html");
				}
			}
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case LADD:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = ((hasQuestItems(player, PURE_SILVER)) ? "magister_ladd_q0235_08.html" : "magister_ladd_q0235_07.html");
							break;
						}
						case 2:
						case 3:
						case 4:
						{
							htmltext = "magister_ladd_q0235_10.html";
							break;
						}
						case 5:
						{
							htmltext = "magister_ladd_q0235_11.html";
							break;
						}
						case 6:
						case 7:
						{
							htmltext = "magister_ladd_q0235_13.html";
							break;
						}
						case 8:
						{
							htmltext = "magister_ladd_q0235_14.html";
							break;
						}
					}
					break;
				}
				case JOAN:
				{
					switch (qs.getMemoState())
					{
						case 2:
						{
							htmltext = "magister_joan_q0235_01.html";
							break;
						}
						case 3:
						{
							htmltext = "magister_joan_q0235_04.html";
							break;
						}
						case 4:
						{
							htmltext = "magister_joan_q0235_05.html";
							break;
						}
					}
					break;
				}
				case ALCHEMISTS_MIXING_URN:
				{
					if (qs.isMemoState(7) && hasQuestItems(player, MAGISTERS_MIXING_STONE))
					{
						htmltext = "alchemical_mixing_jar_q0235_01.html";
					}
					break;
				}
			}
		}
		else if (qs.isCompleted())
		{
			if (npc.getId() == LADD)
			{
				htmltext = getAlreadyCompletedMsg(player);
			}
		}
		
		return htmltext;
	}
	
	@Override
	public boolean checkPartyMember(Player member, Npc npc)
	{
		final QuestState qs = getQuestState(member, false);
		if (qs == null)
		{
			return false;
		}
		
		if (npc.getId() == CHIMERA_PIECE)
		{
			return qs.isMemoState(3) && !hasQuestItems(member, SAGES_STONE);
		}
		
		return qs.isMemoState(6) && !hasQuestItems(member, BLOOD_FIRE);
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		if (getRandom(5) != 0)
		{
			return;
		}
		
		final Player luckyPlayer = getRandomPartyMember(player, npc);
		if (luckyPlayer == null)
		{
			return;
		}
		
		final boolean chimera = npc.getId() == CHIMERA_PIECE;
		giveItems(luckyPlayer, chimera ? SAGES_STONE : BLOOD_FIRE, 1);
		playSound(luckyPlayer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		
		final QuestState qs = getQuestState(luckyPlayer, false);
		qs.setMemoState(chimera ? 4 : 7);
		qs.setCond(chimera ? 4 : 7);
	}
}
