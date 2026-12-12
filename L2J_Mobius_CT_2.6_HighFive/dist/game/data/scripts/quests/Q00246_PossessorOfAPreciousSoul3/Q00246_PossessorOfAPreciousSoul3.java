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
package quests.Q00246_PossessorOfAPreciousSoul3;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.ArrayUtil;

import quests.Q00242_PossessorOfAPreciousSoul2.Q00242_PossessorOfAPreciousSoul2;

/**
 * Possessor Of A PreciousSoul part 3 (246)
 * @author nonom
 */
public class Q00246_PossessorOfAPreciousSoul3 extends Quest
{
	// NPCs
	private static final int LADD = 30721;
	private static final int CARADINE = 31740;
	private static final int OSSIAN = 31741;
	private static final int PILGRIM_OF_SPLENDOR = 21541;
	private static final int JUDGE_OF_SPLENDOR = 21544;
	private static final int BARAKIEL = 25325;
	private static final int[] MOBS =
	{
		21535, // Signet of Splendor
		21536, // Crown of Splendor
		21537, // Fang of Splendor
		21538, // Fang of Splendor
		21539, // Wailing of Splendor
		21540, // Wailing of Splendor
	};
	
	// Items
	private static final int CARADINE_LETTER = 7678;
	private static final int CARADINE_LETTER_LAST = 7679;
	private static final int WATERBINDER = 7591;
	private static final int EVERGREEN = 7592;
	private static final int RAIN_SONG = 7593;
	private static final int RELIC_BOX = 7594;
	private static final int FRAGMENTS = 21725;
	
	// Misc
	private static final int MIN_LEVEL = 65;
	private static final int FRAGMENT_COUNT = 100;
	
	// Retail rolls every drop out of 1000.
	private static final int CHANCE_FOR_DROP = 200;
	private static final int CHANCE_FOR_DROP_FRAGMENTS = 774;
	
	public Q00246_PossessorOfAPreciousSoul3()
	{
		super(246);
		addStartNpc(CARADINE);
		addTalkId(LADD, CARADINE, OSSIAN);
		addKillId(PILGRIM_OF_SPLENDOR, JUDGE_OF_SPLENDOR, BARAKIEL);
		addKillId(MOBS);
		registerQuestItems(WATERBINDER, EVERGREEN, FRAGMENTS, RAIN_SONG, RELIC_BOX);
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
			case "31740-4.html":
			{
				final QuestState q242 = player.getQuestState(Q00242_PossessorOfAPreciousSoul2.class.getSimpleName());
				if (st.isCreated() && (player.getLevel() >= MIN_LEVEL) && (q242 != null) && q242.isCompleted() && hasQuestItems(player, CARADINE_LETTER))
				{
					takeItems(player, CARADINE_LETTER, -1);
					st.startQuest();
					htmltext = event;
				}
				break;
			}
			case "31741-2.html":
			{
				if (st.isStarted() && st.isCond(1))
				{
					st.set("awaitsWaterbinder", "1");
					st.set("awaitsEvergreen", "1");
					st.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "31741-5.html":
			{
				if (st.isCond(3) && hasQuestItems(player, WATERBINDER) && hasQuestItems(player, EVERGREEN))
				{
					takeItems(player, WATERBINDER, -1);
					takeItems(player, EVERGREEN, -1);
					st.setCond(4, true);
					htmltext = event;
				}
				break;
			}
			case "31741-9.html":
			{
				if (st.isCond(5) && (hasQuestItems(player, RAIN_SONG) || (getQuestItemsCount(player, FRAGMENTS) >= FRAGMENT_COUNT)))
				{
					takeItems(player, RAIN_SONG, -1);
					takeItems(player, FRAGMENTS, -1);
					giveItems(player, RELIC_BOX, 1);
					st.setCond(6, true);
					htmltext = event;
				}
				else
				{
					return "31741-8.html";
				}
				break;
			}
			case "30721-2.html":
			{
				if (st.isCond(6) && hasQuestItems(player, RELIC_BOX))
				{
					takeItems(player, RELIC_BOX, -1);
					giveItems(player, CARADINE_LETTER_LAST, 1);
					addExpAndSp(player, 719843, 0);
					st.exitQuest(false, true);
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
		final QuestState st = getQuestState(player, true);
		if (st.isStarted() && !player.isSubClassActive())
		{
			return "no_sub.html";
		}
		
		String htmltext = getNoQuestMsg(player);
		
		switch (npc.getId())
		{
			case CARADINE:
			{
				if (st.isCreated())
				{
					final QuestState qs = player.getQuestState(Q00242_PossessorOfAPreciousSoul2.class.getSimpleName());
					htmltext = ((player.getLevel() >= MIN_LEVEL) && (qs != null) && qs.isCompleted()) ? "31740-1.htm" : "31740-2.html";
				}
				else if (st.isStarted())
				{
					htmltext = "31740-5.html";
				}
				break;
			}
			case OSSIAN:
			{
				if (!st.isStarted())
				{
					break;
				}
				
				switch (st.getCond())
				{
					case 1:
					{
						htmltext = "31741-1.html";
						break;
					}
					case 2:
					{
						htmltext = "31741-4.html";
						break;
					}
					case 3:
					{
						if (hasQuestItems(player, WATERBINDER) && hasQuestItems(player, EVERGREEN))
						{
							htmltext = "31741-3.html";
						}
						break;
					}
					case 4:
					{
						htmltext = "31741-8.html";
						break;
					}
					case 5:
					{
						if (hasQuestItems(player, RAIN_SONG) || (getQuestItemsCount(player, FRAGMENTS) >= FRAGMENT_COUNT))
						{
							htmltext = "31741-7.html";
						}
						else
						{
							htmltext = "31741-8.html";
						}
						break;
					}
					case 6:
					{
						if (getQuestItemsCount(player, RELIC_BOX) >= 1)
						{
							htmltext = "31741-11.html";
						}
						break;
					}
				}
				break;
			}
			case LADD:
			{
				if (st.isCond(6))
				{
					htmltext = "30721-1.html";
				}
				else if (st.isCompleted())
				{
					htmltext = getAlreadyCompletedMsg(player);
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Player partyMember;
		final QuestState st;
		final int npcId = npc.getId();
		switch (npcId)
		{
			case PILGRIM_OF_SPLENDOR:
			{
				partyMember = getRandomPartyMember(player, "awaitsWaterbinder", "1");
				if (partyMember == null)
				{
					break;
				}
				
				st = getQuestState(partyMember, false);
				if (st.isCond(2) && !hasQuestItems(partyMember, WATERBINDER) && (getRandom(1000) < CHANCE_FOR_DROP))
				{
					giveItems(partyMember, WATERBINDER, 1);
					st.unset("awaitsWaterbinder");
					if (hasQuestItems(partyMember, EVERGREEN))
					{
						st.setCond(3, true);
					}
					else
					{
						playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case JUDGE_OF_SPLENDOR:
			{
				partyMember = getRandomPartyMember(player, "awaitsEvergreen", "1");
				if (partyMember == null)
				{
					break;
				}
				
				st = getQuestState(partyMember, false);
				if (st.isCond(2) && !hasQuestItems(partyMember, EVERGREEN) && (getRandom(1000) < CHANCE_FOR_DROP))
				{
					giveItems(partyMember, EVERGREEN, 1);
					st.unset("awaitsEvergreen");
					if (hasQuestItems(partyMember, WATERBINDER))
					{
						st.setCond(3, true);
					}
					else
					{
						playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case BARAKIEL:
			{
				QuestState pst;
				final Party party = player.getParty();
				if (party != null)
				{
					for (Player member : party.getMembers())
					{
						if (member.calculateDistance3D(npc) > PlayerConfig.ALT_PARTY_RANGE)
						{
							continue;
						}
						
						pst = getQuestState(member, false);
						if ((pst != null) && pst.isCond(4) && !hasQuestItems(member, RAIN_SONG))
						{
							giveItems(member, RAIN_SONG, 1);
							pst.setCond(5, true);
						}
					}
				}
				else
				{
					pst = player.getQuestState(getName());
					if ((pst != null) && pst.isCond(4) && !hasQuestItems(player, RAIN_SONG))
					{
						giveItems(player, RAIN_SONG, 1);
						pst.setCond(5, true);
					}
				}
				break;
			}
			default:
			{
				if (!ArrayUtil.contains(MOBS, npcId))
				{
					return;
				}
				
				partyMember = getRandomPartyMember(player, 4);
				if ((partyMember == null) || (getQuestItemsCount(partyMember, FRAGMENTS) >= FRAGMENT_COUNT) || (getRandom(1000) >= CHANCE_FOR_DROP_FRAGMENTS))
				{
					return;
				}
				
				giveItems(partyMember, FRAGMENTS, 1);
				if (getQuestItemsCount(partyMember, FRAGMENTS) < FRAGMENT_COUNT)
				{
					playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				else
				{
					getQuestState(partyMember, false).setCond(5, true);
				}
				break;
			}
		}
	}
}
