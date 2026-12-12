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
package quests.Q00240_ImTheOnlyOneYouCanTrust;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * I'm the Only One You Can Trust (240)
 * @author malyelfik, Trevor The Third
 */
public class Q00240_ImTheOnlyOneYouCanTrust extends Quest
{
	// NPCs
	private static final int KINTAIJIN = 32640;
	private static final int SPIKED_STAKATO = 22617;
	private static final int SPIKED_STAKATO_WORKER = 22618;
	private static final int SPIKED_STAKATO_GUARD = 22619;
	private static final int FEMALE_SPIKED_STAKATO = 22620;
	private static final int MALE_SPIKED_STAKATO = 22621;
	private static final int MALE_SPIKED_STAKATO_II = 22622;
	private static final int SPIKED_STAKATO_WIZARD = 22623;
	private static final int CANNIBALISTIC_STAKATO_SUBORDINATE = 22624;
	private static final int CANNIBALISTIC_STAKATO_LEADER = 22625;
	private static final int CANNIBALISTIC_STAKATO_LEADER_II = 22626;
	private static final int SPIKED_STAKATO_SOLDIER = 22627;
	private static final int SPIKED_STAKATO_DRONE = 22628;
	private static final int SPIKED_STAKATO_GUARD_CAPTAIN = 22629;
	private static final int SPIKED_STAKATO_NURSE = 22630;
	private static final int SPIKED_STAKATO_NURSE_II = 22631;
	private static final int SPIKED_STAKATO_BABY = 22632;
	private static final int SPIKED_STAKATO_SHAMAN = 22633;
	private static final int[] MONSTERS =
	{
		SPIKED_STAKATO,
		SPIKED_STAKATO_WORKER,
		SPIKED_STAKATO_GUARD,
		FEMALE_SPIKED_STAKATO,
		MALE_SPIKED_STAKATO,
		MALE_SPIKED_STAKATO_II,
		SPIKED_STAKATO_WIZARD,
		CANNIBALISTIC_STAKATO_SUBORDINATE,
		CANNIBALISTIC_STAKATO_LEADER,
		CANNIBALISTIC_STAKATO_LEADER_II,
		SPIKED_STAKATO_SOLDIER,
		SPIKED_STAKATO_DRONE,
		SPIKED_STAKATO_GUARD_CAPTAIN,
		SPIKED_STAKATO_NURSE,
		SPIKED_STAKATO_NURSE_II,
		SPIKED_STAKATO_BABY,
		SPIKED_STAKATO_SHAMAN,
	};
	
	// Items
	private static final int STAKATO_FANG = 14879;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	
	// Rewards
	private static final int EXP_REWARD = 6411717;
	private static final int SP_REWARD = 745691;
	private static final int ADENA_REWARD = 1351512;
	
	public Q00240_ImTheOnlyOneYouCanTrust()
	{
		super(240);
		addStartNpc(KINTAIJIN);
		addTalkId(KINTAIJIN);
		addKillId(MONSTERS);
		addCondMinLevel(MIN_LEVEL, "32640-0.htm");
		registerQuestItems(STAKATO_FANG);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		if (event.equalsIgnoreCase("32640-3.htm") && qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "32640-1.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = !hasQuestItems(player, STAKATO_FANG) ? "32640-8.html" : "32640-9.html";
						break;
					}
					case 2:
					{
						giveAdena(player, ADENA_REWARD, true);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						qs.exitQuest(false, true);
						htmltext = "32640-10.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = "32640-11.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Player member = getRandomPartyMember(killer);
			if (LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, member, false))
			{
				if (giveItemRandomly(member, STAKATO_FANG, 1, 25, 1, true))
				{
					qs.setCond(2, true);
				}
			}
		}
	}
}
