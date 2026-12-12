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
package quests.Q00458_PerfectForm;

import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.ExQuestNpcLogList;

/**
 * Perfect Form (458)
 * @author jurchiks, Mobius
 */
public class Q00458_PerfectForm extends Quest
{
	// NPCs
	private static final int KELLEYIA = 32768;
	
	// Monsters
	// Level 4 (full grown) feedable beasts
	private static final int[] KOOKABURRAS =
	{
		18878,
		18879
	};
	private static final int[] COUGARS =
	{
		18885,
		18886
	};
	private static final int[] BUFFALOS =
	{
		18892,
		18893
	};
	private static final int[] GRENDELS =
	{
		18899,
		18900
	};
	
	// Rewards
	// 60% Icarus weapon recipes (except kamael weapons)
	// @formatter:off
	private static final int[] ICARUS_WEAPON_RECIPES =
	{
		10373, 10374, 10375, 10376, 10377, 10378, 10379, 10380, 10381
	};
	
	private static final int[] ICARUS_WEAPON_PIECES =
	{
		10397, 10398, 10399, 10400, 10401, 10402, 10403, 10404, 10405
	};
	// @formatter:on
	
	public Q00458_PerfectForm()
	{
		super(458);
		addStartNpc(KELLEYIA);
		addTalkId(KELLEYIA);
		addKillId(KOOKABURRAS);
		addKillId(COUGARS);
		addKillId(BUFFALOS);
		addKillId(GRENDELS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final String noQuest = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return noQuest;
		}
		
		String htmltext = event;
		int overHits = 0;
		boolean overHitHtml = false;
		
		switch (event)
		{
			case "keleia_q0458_12.htm":
			{
				if (!qs.isCreated() || (player.getLevel() <= 81))
				{
					break;
				}
				
				qs.startQuest();
				break;
			}
			case "results1":
			{
				if (qs.isCond(2))
				{
					final int overhitsTotal = qs.getInt("overhitsTotal");
					if (overhitsTotal >= 35)
					{
						htmltext = "keleia_q0458_16a.html";
					}
					else if (overhitsTotal >= 10)
					{
						htmltext = "keleia_q0458_16b.html";
					}
					else
					{
						htmltext = "keleia_q0458_16c.html";
					}
					
					overHits = overhitsTotal;
					overHitHtml = true;
				}
				else
				{
					htmltext = noQuest;
				}
				break;
			}
			case "results2":
			{
				if (qs.isCond(2))
				{
					final int overhitsCritical = qs.getInt("overhitsCritical");
					if (overhitsCritical >= 30)
					{
						htmltext = "keleia_q0458_17a.html";
					}
					else if (overhitsCritical >= 5)
					{
						htmltext = "keleia_q0458_17b.html";
					}
					else
					{
						htmltext = "keleia_q0458_17c.html";
					}
					
					overHits = overhitsCritical;
					overHitHtml = true;
				}
				else
				{
					htmltext = noQuest;
				}
				break;
			}
			case "results3":
			{
				if (qs.isCond(2))
				{
					final int overhitsConsecutive = qs.getInt("overhitsConsecutive");
					if (overhitsConsecutive >= 20)
					{
						htmltext = "keleia_q0458_18a.html";
					}
					else if (overhitsConsecutive >= 7)
					{
						htmltext = "keleia_q0458_18b.html";
					}
					else
					{
						htmltext = "keleia_q0458_18c.html";
					}
					
					overHits = overhitsConsecutive;
					overHitHtml = true;
				}
				else
				{
					htmltext = noQuest;
				}
				break;
			}
			case "keleia_q0458_19.html":
			{
				if (qs.isCond(2))
				{
					final int overhitsConsecutive = qs.getInt("overhitsConsecutive");
					if (overhitsConsecutive >= 20)
					{
						rewardItems(player, getRandomEntry(ICARUS_WEAPON_RECIPES), 1);
					}
					else if (overhitsConsecutive >= 7)
					{
						rewardItems(player, getRandomEntry(ICARUS_WEAPON_PIECES), 5);
					}
					else
					{
						final int rnd = getRandom(ICARUS_WEAPON_PIECES.length);
						rewardItems(player, ICARUS_WEAPON_PIECES[rnd], 2);
						
						// not sure if this should use rewardItems
						giveItems(player, 15482, 10); // Golden Spice Crate
						giveItems(player, 15483, 10); // Crystal Spice Crate
					}
					
					qs.exitQuest(QuestFinishType.DAILY, true);
				}
				else
				{
					htmltext = noQuest;
				}
				break;
			}
		}
		
		if (overHitHtml)
		{
			htmltext = getHtm(player, htmltext);
			htmltext = htmltext.replace("<?number?>", String.valueOf(overHits));
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.COMPLETED:
			{
				if (!qs.isNowAvailable())
				{
					htmltext = "keleia_q0458_02.htm";
					break;
				}
				
				qs.setState(State.CREATED);
				// $FALL-THROUGH$
			}
			case State.CREATED:
			{
				htmltext = (player.getLevel() > 81) ? "keleia_q0458_01.htm" : "keleia_q0458_03.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						if ((qs.getInt("18879") == 0) && (qs.getInt("18886") == 0) && (qs.getInt("18893") == 0) && (qs.getInt("18900") == 0))
						{
							htmltext = "keleia_q0458_13.html";
						}
						else
						{
							htmltext = "keleia_q0458_14.html";
						}
						break;
					}
					case 2:
					{
						htmltext = "keleia_q0458_15.html";
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			int npcId = npc.getId();
			if ((npcId == KOOKABURRAS[0]) || (npcId == COUGARS[0]) || (npcId == BUFFALOS[0]) || (npcId == GRENDELS[0]))
			{
				npcId++;
			}
			
			final String variable = String.valueOf(npcId); // i3
			final int currentValue = qs.getInt(variable);
			if (currentValue < 10)
			{
				qs.set(variable, String.valueOf(currentValue + 1)); // IncreaseNPCLogByID
				
				final Attackable mob = npc.asAttackable();
				if (mob.isOverhit())
				{
					qs.set("overhitsTotal", String.valueOf(qs.getInt("overhitsTotal") + 1)); // memoStateEx 1
					final int maxHp = mob.getMaxHp();
					
					// Attackable#calculateOverhitExp() way of calculating overhit % seems illogical
					final double overhitPercentage = (maxHp + mob.getOverhitDamage()) / maxHp;
					if (overhitPercentage >= 1.2)
					{
						qs.set("overhitsCritical", String.valueOf(qs.getInt("overhitsCritical") + 1)); // memoStateEx 2
					}
					
					qs.set("overhitsConsecutive", String.valueOf(qs.getInt("overhitsConsecutive") + 1)); // memoStateEx 3
					/*
					 * Retail logic (makes for a long/messy string in database): int i0 = overhitsConsecutive % 100; int i1 = overhitsConsecutive - (i0 * 100); if (i0 < i1) { st.set("overhitsConsecutive", String.valueOf((i1 * 100) + i1)); }
					 */
				}
				// st.set("overhitsConsecutive", String.valueOf((st.getInt("overhitsConsecutive") % 100) * 100));
				else if (qs.getInt("overhitsConsecutive") > 0)
				{
					// avoid writing to database if variable is already zero
					qs.set("overhitsConsecutive", "0");
				}
				
				if ((qs.getInt("18879") == 10) && (qs.getInt("18886") == 10) && (qs.getInt("18893") == 10) && (qs.getInt("18900") == 10))
				{
					qs.setCond(2, true);
					// st.set("overhitsConsecutive", String.valueOf(st.getInt("overhitsConsecutive") % 100));
				}
				else
				{
					playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				}
				
				final ExQuestNpcLogList log = new ExQuestNpcLogList(getId());
				log.addNpc(18879, qs.getInt("18879"));
				log.addNpc(18886, qs.getInt("18886"));
				log.addNpc(18893, qs.getInt("18893"));
				log.addNpc(18900, qs.getInt("18900"));
				player.sendPacket(log);
			}
		}
	}
}
