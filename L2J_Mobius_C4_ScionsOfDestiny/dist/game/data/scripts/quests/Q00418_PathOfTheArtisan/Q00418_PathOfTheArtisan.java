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
package quests.Q00418_PathOfTheArtisan;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;

/**
 * Path Of The Artisan (418)
 */
public class Q00418_PathOfTheArtisan extends Quest
{
	// NPCs
	private static final int SILVERA = 30527;
	private static final int KLUTO = 30317;
	private static final int PINTER = 30298;
	
	// Monsters
	private static final int VUKU_ORC_FIGHTER = 20017;
	private static final int BOOGLE_RATMAN = 20389;
	private static final int BOOGLE_RATMAN_LEADER = 20390;
	
	// Items
	private static final int SILVERA_RING = 1632;
	private static final int FIRST_PASS_CERTIFICATE = 1633;
	private static final int SECOND_PASS_CERTIFICATE = 1634;
	private static final int FINAL_PASS_CERTIFICATE = 1635;
	private static final int BOOGLE_RATMAN_TOOTH = 1636;
	private static final int BOOGLE_RATMAN_LEADER_TOOTH = 1637;
	private static final int KLUTO_LETTER = 1638;
	private static final int FOOTPRINT_OF_THIEF = 1639;
	private static final int STOLEN_SECRET_BOX = 1640;
	private static final int SECRET_BOX = 1641;
	
	// Misc
	private static final String FIRST_ATTACKER = "FIRST_ATTACKER";
	
	public Q00418_PathOfTheArtisan()
	{
		super(418, "Path to an Artisan");
		registerQuestItems(SILVERA_RING, FIRST_PASS_CERTIFICATE, SECOND_PASS_CERTIFICATE, BOOGLE_RATMAN_TOOTH, BOOGLE_RATMAN_LEADER_TOOTH, KLUTO_LETTER, FOOTPRINT_OF_THIEF, STOLEN_SECRET_BOX, SECRET_BOX);
		addStartNpc(SILVERA);
		addTalkId(SILVERA, KLUTO, PINTER);
		addAttackId(BOOGLE_RATMAN, BOOGLE_RATMAN_LEADER, VUKU_ORC_FIGHTER);
		addKillId(BOOGLE_RATMAN, BOOGLE_RATMAN_LEADER, VUKU_ORC_FIGHTER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return null;
		}
		
		String htmltext = null;
		switch (event)
		{
			case "30527-05.htm":
			{
				final PlayerClass playerClass = player.getPlayerClass();
				if (playerClass != PlayerClass.DWARVEN_FIGHTER)
				{
					htmltext = (playerClass == PlayerClass.ARTISAN) ? "30527-02a.htm" : "30527-02.htm";
				}
				else if (player.getLevel() < 19)
				{
					htmltext = "30527-03.htm";
				}
				else if (hasQuestItems(player, FINAL_PASS_CERTIFICATE))
				{
					htmltext = "30527-04.htm";
				}
				else
				{
					htmltext = event;
				}
				break;
			}
			case "30527-06.htm":
			{
				// Retail only offers this page behind the checks above, so repeat the whole gate here.
				if (st.isCreated() && (player.getPlayerClass() == PlayerClass.DWARVEN_FIGHTER) && (player.getLevel() >= 19) && !hasQuestItems(player, FINAL_PASS_CERTIFICATE))
				{
					st.startQuest();
					giveItems(player, SILVERA_RING, 1);
					htmltext = event;
				}
				break;
			}
			case "30317-04.htm":
			case "30317-07.htm":
			{
				if (hasQuestItems(player, FIRST_PASS_CERTIFICATE) && !hasQuestItems(player, KLUTO_LETTER))
				{
					st.setCond(4, true);
					giveItems(player, KLUTO_LETTER, 1);
					htmltext = event;
				}
				break;
			}
			case "30317-10.htm":
			case "30317-12.htm":
			{
				if (hasQuestItems(player, FIRST_PASS_CERTIFICATE, SECOND_PASS_CERTIFICATE, SECRET_BOX))
				{
					takeItems(player, FIRST_PASS_CERTIFICATE, -1);
					takeItems(player, SECOND_PASS_CERTIFICATE, -1);
					takeItems(player, SECRET_BOX, -1);
					giveItems(player, FINAL_PASS_CERTIFICATE, 1);
					addExpAndSp(player, 3200, 2790);
					player.broadcastPacket(new SocialAction(player.getObjectId(), 3));
					st.exitQuest(true, true);
					htmltext = event;
				}
				break;
			}
			case "30298-03.htm":
			{
				if (hasQuestItems(player, KLUTO_LETTER))
				{
					st.setCond(5, true);
					takeItems(player, KLUTO_LETTER, -1);
					giveItems(player, FOOTPRINT_OF_THIEF, 1);
					htmltext = event;
				}
				break;
			}
			case "30298-06.htm":
			{
				if (hasQuestItems(player, FOOTPRINT_OF_THIEF, STOLEN_SECRET_BOX))
				{
					st.setCond(7, true);
					takeItems(player, FOOTPRINT_OF_THIEF, -1);
					takeItems(player, STOLEN_SECRET_BOX, -1);
					giveItems(player, SECOND_PASS_CERTIFICATE, 1);
					giveItems(player, SECRET_BOX, 1);
					htmltext = event;
				}
				break;
			}
			case "30298-02.htm":
			case "30317-02.htm":
			case "30317-03.htm":
			case "30317-05.htm":
			case "30317-06.htm":
			case "30317-11.htm":
			{
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState st = getQuestState(player, true);
		
		switch (st.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == SILVERA)
				{
					htmltext = "30527-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				switch (npc.getId())
				{
					case SILVERA:
					{
						if (cond == 1)
						{
							htmltext = "30527-07.htm";
						}
						else if (cond == 2)
						{
							htmltext = "30527-08.htm";
							st.setCond(3, true);
							takeItems(player, BOOGLE_RATMAN_LEADER_TOOTH, -1);
							takeItems(player, BOOGLE_RATMAN_TOOTH, -1);
							takeItems(player, SILVERA_RING, -1);
							giveItems(player, FIRST_PASS_CERTIFICATE, 1);
						}
						else if (cond == 3)
						{
							htmltext = "30527-09.htm";
						}
						break;
					}
					case KLUTO:
					{
						if (cond == 3)
						{
							htmltext = "30317-01.htm";
						}
						else if (cond == 4)
						{
							htmltext = "30317-08.htm";
						}
						else if (cond == 7)
						{
							htmltext = "30317-09.htm";
						}
						break;
					}
					case PINTER:
					{
						if (cond == 4)
						{
							htmltext = "30298-01.htm";
						}
						else if (cond == 5)
						{
							htmltext = "30298-04.htm";
						}
						else if (cond == 6)
						{
							htmltext = "30298-05.htm";
						}
						else if (cond == 7)
						{
							htmltext = "30298-07.htm";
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
	public void onAttack(Npc npc, Player player, int damage, boolean isPet)
	{
		// Retail tags the first attacker and voids the drop as soon as anyone else joins in.
		final QuestState st = getQuestState(player, false);
		if ((st == null) || !st.isStarted())
		{
			return;
		}
		
		if (npc.isScriptValue(0))
		{
			npc.setScriptValue(1);
			npc.getVariables().set(FIRST_ATTACKER, player.getObjectId());
		}
		else if (npc.isScriptValue(1) && (npc.getVariables().getInt(FIRST_ATTACKER) != player.getObjectId()))
		{
			npc.setScriptValue(2);
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isPet)
	{
		final QuestState st = getQuestState(player, false);
		if ((st == null) || !st.isStarted() || !npc.isScriptValue(1))
		{
			return;
		}
		
		switch (npc.getId())
		{
			case BOOGLE_RATMAN:
			{
				if (st.isCond(1) && (getRandom(10) < 7))
				{
					if (getQuestItemsCount(player, BOOGLE_RATMAN_TOOTH) < 10)
					{
						giveItems(player, BOOGLE_RATMAN_TOOTH, 1);
					}
					
					if ((getQuestItemsCount(player, BOOGLE_RATMAN_TOOTH) >= 10) && (getQuestItemsCount(player, BOOGLE_RATMAN_LEADER_TOOTH) >= 2))
					{
						st.setCond(2, true);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case BOOGLE_RATMAN_LEADER:
			{
				if (st.isCond(1) && (getRandom(10) < 5))
				{
					if (getQuestItemsCount(player, BOOGLE_RATMAN_LEADER_TOOTH) < 2)
					{
						giveItems(player, BOOGLE_RATMAN_LEADER_TOOTH, 1);
					}
					
					if ((getQuestItemsCount(player, BOOGLE_RATMAN_LEADER_TOOTH) >= 2) && (getQuestItemsCount(player, BOOGLE_RATMAN_TOOTH) >= 10))
					{
						st.setCond(2, true);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case VUKU_ORC_FIGHTER:
			{
				if (st.isCond(5) && (getRandom(10) < 2))
				{
					giveItems(player, STOLEN_SECRET_BOX, 1);
					st.setCond(6, true);
				}
				break;
			}
		}
	}
}
