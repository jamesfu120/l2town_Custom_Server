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
package quests.Q10565_ImpossibleIsNothing;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Faction;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Impossible Is Nothing (10565)
 * @author Altur
 */
public class Q10565_ImpossibleIsNothing extends Quest
{
	// NPCs
	private static final int HERPHAH = 34362;
	private static final int PENNY = 34413;
	
	// Items
	private static final int TUTORIAL_RENEWAL_BOX_FIGHTER = 48470;
	private static final int TUTORIAL_RENEWAL_BOX_MAGE = 48471;
	private static final int PC_CAFE_ROSE_CHARM = 37928;
	private static final int SOULSHOT_R_EVENT = 33780;
	private static final int BLESSED_SPIRITSHOT_R_EVENT = 33794;
	
	// Misc
	private static final int MIN_LEVEL = 85;
	private static final int MAX_LEVEL = 99;
	private static final int TARGET_FACTION_LEVEL = 6;
	
	public Q10565_ImpossibleIsNothing()
	{
		super(10565);
		addStartNpc(HERPHAH);
		addTalkId(HERPHAH, PENNY);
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
			case "herphah_q10565_03.htm":
			{
				if (qs.isCreated() && hasConfirmedGrowth(player) && isWithinLevel(player))
				{
					htmltext = event;
				}
				break;
			}
			case "herphah_q10565_04.htm":
			{
				if (qs.isCreated() && hasConfirmedGrowth(player) && isWithinLevel(player))
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (qs.isCreated() && hasConfirmedGrowth(player) && isWithinLevel(player))
				{
					// Retail does not play the accept sound here; the accept handler in the source block is commented out.
					qs.startQuest();
					htmltext = "herphah_q10565_05.htm";
				}
				break;
			}
			case "adventurer_penny_q10565_02.htm":
			{
				if (qs.isStarted() && qs.isCond(1))
				{
					qs.setCond(2, false);
					htmltext = event;
				}
				break;
			}
			case "adventurer_penny_q10565_05.htm":
			{
				if (qs.isStarted() && qs.isCond(2) && (player.getFactionLevel(Faction.ADVENTURE_GUILD) >= TARGET_FACTION_LEVEL))
				{
					qs.setCond(3, false);
					htmltext = event;
				}
				break;
			}
			case "herphah_q10565_09.htm":
			{
				if (qs.isStarted() && qs.isCond(3) && (player.getLevel() >= MIN_LEVEL))
				{
					// BLOCKER: Retail's own reward block for this step is commented out in the off-pack source.
					// It was replaced by an AcceptUserQuest/UserQuestData reward path this fork does not model.
					// The values below are the last documented intent from that disabled block, kept as the closest verified data available.
					giveItems(player, player.getPlayerClass().isMage() ? TUTORIAL_RENEWAL_BOX_MAGE : TUTORIAL_RENEWAL_BOX_FIGHTER, 1);
					giveItems(player, PC_CAFE_ROSE_CHARM, 20);
					giveItems(player, SOULSHOT_R_EVENT, 10000);
					giveItems(player, BLESSED_SPIRITSHOT_R_EVENT, 10000);
					addExpAndSp(player, 67680174062L, 60912157);
					qs.exitQuest(false, true);
					htmltext = event;
				}
				break;
			}
			default:
			{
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
		final int npcId = npc.getId();
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npcId == HERPHAH)
				{
					if (!isWithinLevel(player))
					{
						htmltext = "herphah_q10565_02.htm";
					}
					else if (!hasConfirmedGrowth(player))
					{
						htmltext = "herphah_q10565_02b.htm";
					}
					else
					{
						htmltext = "herphah_q10565_01.htm";
					}
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = qs.getCond();
				if (npcId == HERPHAH)
				{
					switch (cond)
					{
						case 1:
						{
							htmltext = "herphah_q10565_06.htm";
							break;
						}
						case 2:
						{
							htmltext = "herphah_q10565_07.htm";
							break;
						}
						case 3:
						{
							htmltext = "herphah_q10565_08.htm";
							break;
						}
						default:
						{
							break;
						}
					}
				}
				else if (npcId == PENNY)
				{
					switch (cond)
					{
						case 1:
						{
							htmltext = "adventurer_penny_q10565_01.htm";
							break;
						}
						case 2:
						{
							htmltext = (player.getFactionLevel(Faction.ADVENTURE_GUILD) >= TARGET_FACTION_LEVEL) ? "adventurer_penny_q10565_04.htm" : "adventurer_penny_q10565_03.htm";
							break;
						}
						case 3:
						{
							htmltext = "adventurer_penny_q10565_06.htm";
							break;
						}
						default:
						{
							break;
						}
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	private boolean isWithinLevel(Player player)
	{
		final int level = player.getLevel();
		return (level >= MIN_LEVEL) && (level <= MAX_LEVEL);
	}
	
	private boolean hasConfirmedGrowth(Player player)
	{
		final QuestState confirmGrowth = player.getQuestState("Q10564_ConfirmGrowth");
		return (confirmGrowth != null) && confirmGrowth.isCompleted();
	}
}
