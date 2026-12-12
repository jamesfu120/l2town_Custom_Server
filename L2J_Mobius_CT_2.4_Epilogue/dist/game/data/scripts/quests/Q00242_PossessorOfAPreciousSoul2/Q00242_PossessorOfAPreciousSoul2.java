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
package quests.Q00242_PossessorOfAPreciousSoul2;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00241_PossessorOfAPreciousSoul1.Q00241_PossessorOfAPreciousSoul1;

/**
 * Possessor Of A PreciousSoul part 2 (242)
 * @author Janiko, Joxit
 */
public class Q00242_PossessorOfAPreciousSoul2 extends Quest
{
	// NPCs
	private static final int VIRGIL = 31742;
	private static final int KASSANDRA = 31743;
	private static final int OGMAR = 31744;
	private static final int FALLEN_UNICORN = 31746;
	private static final int PURE_UNICORN = 31747;
	private static final int CORNERSTONE = 31748;
	private static final int MYSTERIOUS_KNIGHT = 31751;
	private static final int ANGEL_CORPSE = 31752;
	private static final int KALIS = 30759;
	private static final int MATILD = 30738;
	private static final int RESTRAINER_OF_GLORY = 27317;
	
	// Items
	private static final int VIRGILS_LETTER = 7677;
	private static final int ORB_OF_BINDING = 7595;
	private static final int SORCERY_INGREDIENT = 7596;
	private static final int CARADINE_LETTER = 7678;
	
	// Misc
	private static final int MIN_LEVEL = 60;
	private static final int ORB_COUNT = 4;
	
	public Q00242_PossessorOfAPreciousSoul2()
	{
		super(242, "Possessor of a Precious Soul - 2");
		addStartNpc(VIRGIL);
		addTalkId(VIRGIL, KASSANDRA, OGMAR, MYSTERIOUS_KNIGHT, ANGEL_CORPSE, KALIS, MATILD, FALLEN_UNICORN, CORNERSTONE, PURE_UNICORN);
		addKillId(RESTRAINER_OF_GLORY);
		registerQuestItems(ORB_OF_BINDING, SORCERY_INGREDIENT);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return null;
		}
		
		if (!player.isSubClassActive())
		{
			return "no_sub.html";
		}
		
		String htmltext = null;
		switch (event)
		{
			case "virgil_q0242_03.html":
			{
				final QuestState q241 = player.getQuestState(Q00241_PossessorOfAPreciousSoul1.class.getSimpleName());
				if (st.isCreated() && (player.getLevel() >= MIN_LEVEL) && (q241 != null) && q241.isCompleted() && hasQuestItems(player, VIRGILS_LETTER))
				{
					st.startQuest();
					takeItems(player, VIRGILS_LETTER, -1);
					htmltext = event;
				}
				break;
			}
			case "kasandra_q0242_05.html":
			{
				if (st.isCond(1))
				{
					st.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "ogmar_q0242_02.html":
			{
				if (st.isCond(2))
				{
					st.setCond(3, true);
					htmltext = event;
				}
				break;
			}
			case "mysterious_knight_q0242_02.html":
			{
				if (st.isCond(3))
				{
					st.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "witch_kalis_q0242_02.html":
			{
				if (st.isCond(6))
				{
					st.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "alchemist_matild_q0242_02.html":
			{
				if (st.isCond(7))
				{
					st.setCond(8, true);
					giveItems(player, SORCERY_INGREDIENT, 1);
					htmltext = event;
				}
				break;
			}
			case "witch_kalis_q0242_05.html":
			{
				if (st.isCond(8))
				{
					takeItems(player, SORCERY_INGREDIENT, -1);
					st.set("awaitsDrops", "1");
					st.setCond(9, true);
					st.set("cornerstones", "0");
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
		switch (event)
		{
			case "PURE_UNICORN":
			{
				npc.getSpawn().stopRespawn();
				npc.deleteMe();
				startScriptTimer("FALLEN_UNICORN", 30000, addSpawn(PURE_UNICORN, 85884, -76588, -3470, 30000), player);
				return;
			}
			case "FALLEN_UNICORN":
			{
				addSpawn(FALLEN_UNICORN, 85884, -76588, -3470, 0).getSpawn().startRespawn();
				return;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState st = getQuestState(player, true);
		if (st.isStarted() && !player.isSubClassActive())
		{
			return "no_sub.html";
		}
		
		String htmltext = getNoQuestMsg(player);
		
		switch (npc.getId())
		{
			case VIRGIL:
			{
				switch (st.getState())
				{
					case State.CREATED:
					{
						final QuestState qs = player.getQuestState(Q00241_PossessorOfAPreciousSoul1.class.getSimpleName());
						if ((qs != null) && qs.isCompleted())
						{
							htmltext = (player.isSubClassActive() && (player.getLevel() >= MIN_LEVEL)) ? "virgil_q0242_01.htm" : "virgil_q0242_02.htm";
						}
						break;
					}
					case State.STARTED:
					{
						if (st.isCond(1))
						{
							htmltext = "virgil_q0242_04.html";
						}
						else if (st.isCond(11))
						{
							htmltext = "virgil_q0242_06.html";
							giveItems(player, CARADINE_LETTER, 1);
							addExpAndSp(player, 455764, 0);
							st.exitQuest(false, true);
						}
						break;
					}
					case State.COMPLETED:
					{
						htmltext = getAlreadyCompletedMsg(player);
						break;
					}
				}
				break;
			}
			case KASSANDRA:
			{
				switch (st.getCond())
				{
					case 1:
					{
						htmltext = "kasandra_q0242_01.html";
						break;
					}
					case 2:
					{
						htmltext = "kasandra_q0242_06.html";
						break;
					}
					case 11:
					{
						htmltext = "kasandra_q0242_07.html";
						break;
					}
				}
				break;
			}
			case OGMAR:
			{
				if (st.isCond(2))
				{
					htmltext = "ogmar_q0242_01.html";
				}
				else if (st.isCond(3))
				{
					htmltext = "ogmar_q0242_03.html";
				}
				break;
			}
			case MYSTERIOUS_KNIGHT:
			{
				switch (st.getCond())
				{
					case 3:
					{
						htmltext = "mysterious_knight_q0242_01.html";
						break;
					}
					case 4:
					{
						htmltext = "mysterious_knight_q0242_03.html";
						break;
					}
					case 5:
					{
						st.setCond(6, true);
						htmltext = "mysterious_knight_q0242_04.html";
						break;
					}
					case 6:
					{
						htmltext = "mysterious_knight_q0242_05.html";
						break;
					}
				}
				break;
			}
			case ANGEL_CORPSE:
			{
				if (st.isCond(4))
				{
					// Retail yields the hair on the third corpse searched, not on a roll.
					npc.doDie(npc);
					final int corpses = st.getInt("corpses") + 1;
					if (corpses < 3)
					{
						st.set("corpses", Integer.toString(corpses));
						htmltext = "dead_angel_q0242_01.html";
					}
					else
					{
						st.unset("corpses");
						st.setCond(5, true);
						htmltext = "dead_angel_q0242_02.html";
					}
				}
				else if (st.isCond(5))
				{
					htmltext = "dead_angel_q0242_01.html";
				}
				break;
			}
			case KALIS:
			{
				switch (st.getCond())
				{
					case 6:
					{
						htmltext = "witch_kalis_q0242_01.html";
						break;
					}
					case 7:
					{
						htmltext = "witch_kalis_q0242_03.html";
						break;
					}
					case 8:
					{
						if (hasQuestItems(player, SORCERY_INGREDIENT))
						{
							htmltext = "witch_kalis_q0242_04.html";
						}
						break;
					}
					case 9:
					{
						htmltext = "witch_kalis_q0242_06.html";
						break;
					}
				}
				break;
			}
			case MATILD:
			{
				if (st.isCond(7))
				{
					htmltext = "alchemist_matild_q0242_01.html";
				}
				else if (st.isCond(8))
				{
					htmltext = "alchemist_matild_q0242_03.html";
				}
				break;
			}
			case CORNERSTONE:
			{
				if (!st.isCond(9))
				{
					break;
				}
				
				if (!hasQuestItems(player, ORB_OF_BINDING))
				{
					htmltext = "holding_cornerstone_q0242_01.html";
					break;
				}
				
				htmltext = "holding_cornerstone_q0242_03.html";
				takeItems(player, ORB_OF_BINDING, 1);
				npc.doDie(npc);
				
				final int cornerstones = st.getInt("cornerstones") + 1;
				st.set("cornerstones", Integer.toString(cornerstones));
				if (cornerstones == ORB_COUNT)
				{
					st.setCond(10);
				}
				
				playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				npc.setTarget(player);
				npc.doCast(SkillData.getInstance().getSkill(4546, 1));
				break;
			}
			case FALLEN_UNICORN:
			{
				if (st.isCond(9))
				{
					htmltext = "fallen_unicorn_q0242_01.html";
				}
				else if (st.isCond(10))
				{
					htmltext = "fallen_unicorn_q0242_02.html";
					startScriptTimer("PURE_UNICORN", 3000, npc, player);
				}
				break;
			}
			case PURE_UNICORN:
			{
				if (st.isCond(10))
				{
					st.setCond(11, true);
					htmltext = "white_unicorn_q0242_01.html";
				}
				else if (st.isCond(11))
				{
					htmltext = "white_unicorn_q0242_02.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player partyMember = getRandomPartyMember(player, "awaitsDrops", "1");
		if ((partyMember == null) || !partyMember.isSubClassActive())
		{
			return;
		}
		
		final QuestState st = getQuestState(partyMember, false);
		if (st.isCond(9) && (getQuestItemsCount(partyMember, ORB_OF_BINDING) < ORB_COUNT))
		{
			giveItems(partyMember, ORB_OF_BINDING, 1);
			playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
		
		if (getQuestItemsCount(partyMember, ORB_OF_BINDING) >= ORB_COUNT)
		{
			st.unset("awaitsDrops");
		}
	}
}
