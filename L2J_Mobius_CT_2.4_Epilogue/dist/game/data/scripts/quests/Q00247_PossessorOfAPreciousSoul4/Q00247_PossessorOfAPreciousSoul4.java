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
package quests.Q00247_PossessorOfAPreciousSoul4;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

import quests.Q00246_PossessorOfAPreciousSoul3.Q00246_PossessorOfAPreciousSoul3;

/**
 * Possessor Of A PreciousSoul part 4 (247)
 * @author nonom
 */
public class Q00247_PossessorOfAPreciousSoul4 extends Quest
{
	// NPCs
	private static final int CARADINE = 31740;
	private static final int LADY_OF_LAKE = 31745;
	
	// Items
	private static final int CARADINE_LETTER_LAST = 7679;
	private static final int NOBLESS_TIARA = 7694;
	
	// Location
	private static final Location CARADINE_LOC = new Location(143209, 43968, -3038);
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	// Skill
	private static final SkillHolder MIMIRS_ELIXIR = new SkillHolder(4339, 1);
	
	public Q00247_PossessorOfAPreciousSoul4()
	{
		super(247, "Possessor of a Precious Soul - 4");
		addStartNpc(CARADINE);
		addTalkId(CARADINE, LADY_OF_LAKE);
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
			case "caradine_q0247_03.html":
			{
				final QuestState q246 = player.getQuestState(Q00246_PossessorOfAPreciousSoul3.class.getSimpleName());
				if (st.isCreated() && (player.getLevel() >= MIN_LEVEL) && (q246 != null) && q246.isCompleted() && hasQuestItems(player, CARADINE_LETTER_LAST))
				{
					st.startQuest();
					takeItems(player, CARADINE_LETTER_LAST, -1);
					htmltext = event;
				}
				break;
			}
			case "lady_of_the_lake_q0247_02.html":
			case "lady_of_the_lake_q0247_03.html":
			case "lady_of_the_lake_q0247_04.html":
			{
				htmltext = event;
				break;
			}
			case "TELEPORT":
			{
				if (st.isStarted())
				{
					st.setCond(2, true);
					player.teleToLocation(CARADINE_LOC, 0);
					htmltext = "caradine_q0247_05.html";
				}
				break;
			}
			case "lady_of_the_lake_q0247_05.html":
			{
				if (!st.isStarted() || !st.isCond(2))
				{
					break;
				}
				
				// Retail turns a low level away with its own page rather than refusing silently.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "lady_of_the_lake_q0247_06.html";
					break;
				}
				
				player.setNoble(true);
				addExpAndSp(player, 93836, 0);
				giveItems(player, NOBLESS_TIARA, 1);
				npc.setTarget(player);
				npc.doCast(MIMIRS_ELIXIR.getSkill());
				player.broadcastSocialAction(3);
				st.exitQuest(false, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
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
		
		if (npc.getId() == CARADINE)
		{
			switch (st.getState())
			{
				case State.CREATED:
				{
					final QuestState qs = player.getQuestState(Q00246_PossessorOfAPreciousSoul3.class.getSimpleName());
					if ((qs != null) && qs.isCompleted())
					{
						htmltext = ((player.getLevel() >= MIN_LEVEL) ? "caradine_q0247_01.htm" : "caradine_q0247_02.html");
					}
					break;
				}
				case State.STARTED:
				{
					htmltext = st.isCond(1) ? "caradine_q0247_04.html" : "caradine_q0247_06.html";
					break;
				}
				case State.COMPLETED:
				{
					htmltext = getAlreadyCompletedMsg(player);
					break;
				}
			}
		}
		else if (st.isStarted() && st.isCond(2))
		{
			htmltext = "lady_of_the_lake_q0247_01.html";
		}
		else if (st.isCompleted() && !hasQuestItems(player, NOBLESS_TIARA))
		{
			giveItems(player, NOBLESS_TIARA, 1);
			htmltext = "lady_of_the_lake_q0247_07.html";
		}
		
		return htmltext;
	}
}
