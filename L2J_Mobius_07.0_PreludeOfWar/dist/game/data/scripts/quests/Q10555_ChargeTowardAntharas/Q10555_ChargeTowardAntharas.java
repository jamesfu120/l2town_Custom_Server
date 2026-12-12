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
package quests.Q10555_ChargeTowardAntharas;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q10554_ThisIsForYou.Q10554_ThisIsForYou;

/**
 * Charge, Toward Antharas (10555)
 * @author Altur
 */
public class Q10555_ChargeTowardAntharas extends Quest
{
	// NPC
	private static final int STIG = 34361;
	
	// Items
	private static final int ANTHARAS_DAGGER_BALTHUS = 48194;
	private static final int ANTHARAS_TWOHAND_SWORD_BALTHUS = 48195;
	private static final int ANTHARAS_BOW_BALTHUS = 48196;
	private static final int ANTHARAS_ONEHAND_MAGIC_SWORD_BALTHUS = 48197;
	private static final int ANTHARAS_ONEHAND_SWORD_BALTHUS = 48198;
	private static final int ANTHARAS_SPEAR_BALTHUS = 48199;
	private static final int ANTHARAS_FIST_BALTHUS = 48200;
	private static final int ANTHARAS_DUAL_SWORD_BALTHUS = 48201;
	
	// Misc
	private static final int ANTHARAS_LAIR_INSTANCE = 271;
	private static final int LAST_COND = 7;
	private static final int MIN_LEVEL = 80;
	private static final long EXP_REWARD = 586207115L;
	private static final int SP_REWARD = 300000;
	
	public Q10555_ChargeTowardAntharas()
	{
		super(10555);
		addStartNpc(STIG);
		addTalkId(STIG);
		
		addCondCompletedQuest(Q10554_ThisIsForYou.class.getSimpleName(), "stig_q10555_02.htm");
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
			case "stig_q10555_03.htm":
			case "stig_q10555_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				htmltext = "stig_q10555_05.htm";
				break;
			}
			case "enter_lair":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				// BLOCKER: retail advances the memo state from 1 to 7 inside the Antharas' Lair instance itself (EP50.ai), which this recovered material does not include.
				// The instance is entered faithfully; nothing here can bring the quest state past cond 1 without that missing script.
				final Instance world = InstanceManager.getInstance().createInstance(ANTHARAS_LAIR_INSTANCE, player);
				player.teleToLocation(world.getEnterLocation(), world);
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "stig_q10555_01.htm";
				break;
			}
			case State.STARTED:
			{
				if (qs.isCond(LAST_COND))
				{
					// Retail rechecks the minimum level before it pays the reward.
					if (player.getLevel() < MIN_LEVEL)
					{
						htmltext = getNoQuestLevelRewardMsg(player);
						break;
					}
					
					takeItems(player, ANTHARAS_DAGGER_BALTHUS, -1);
					takeItems(player, ANTHARAS_TWOHAND_SWORD_BALTHUS, -1);
					takeItems(player, ANTHARAS_BOW_BALTHUS, -1);
					takeItems(player, ANTHARAS_ONEHAND_MAGIC_SWORD_BALTHUS, -1);
					takeItems(player, ANTHARAS_ONEHAND_SWORD_BALTHUS, -1);
					takeItems(player, ANTHARAS_SPEAR_BALTHUS, -1);
					takeItems(player, ANTHARAS_FIST_BALTHUS, -1);
					takeItems(player, ANTHARAS_DUAL_SWORD_BALTHUS, -1);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					qs.exitQuest(false, true);
					htmltext = "stig_q10555_07.htm";
				}
				else
				{
					htmltext = "stig_q10555_06.htm";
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
}
