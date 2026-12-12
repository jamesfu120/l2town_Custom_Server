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
package quests.Q00509_AClansFame;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowInfoUpdate;
import org.l2jmobius.gameserver.network.serverpackets.RadarControl;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * A Clan's Fame (509)
 * @author Mobius, Altur
 */
public class Q00509_AClansFame extends Quest
{
	// NPC
	private static final int VALDIS = 31331;
	
	private static final Map<Integer, List<Integer>> REWARD_POINTS = new HashMap<>();
	static
	{
		REWARD_POINTS.put(1, Arrays.asList(25290, 8489, 689)); // Daimon The White-Eyed
		REWARD_POINTS.put(2, Arrays.asList(25293, 8490, 689)); // Hestia, Guardian Deity Of The Hot Springs
		REWARD_POINTS.put(3, Arrays.asList(25523, 8491, 535)); // Plague Golem
		REWARD_POINTS.put(4, Arrays.asList(25322, 8492, 391)); // Demon's Agent Falston
		REWARD_POINTS.put(5, Arrays.asList(25671, 8493, 674)); // Queen Shyeed
	}
	
	// Misc
	private static final int CLAN_MIN_LEVEL = 6;
	
	public Q00509_AClansFame()
	{
		super(509, "The Clan's Prestige");
		addStartNpc(VALDIS);
		addTalkId(VALDIS);
		for (List<Integer> rewardPoints : REWARD_POINTS.values())
		{
			addKillId(rewardPoints.get(0));
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		switch (event)
		{
			case "31331-0c.htm":
			{
				if (!qs.isCreated() || !player.isClanLeader() || (player.getClan().getLevel() < CLAN_MIN_LEVEL))
				{
					return null;
				}
				
				break;
			}
			case "31331-0.html":
			{
				if (qs.isCreated())
				{
					if (!player.isClanLeader() || (player.getClan().getLevel() < CLAN_MIN_LEVEL))
					{
						return null;
					}
					
					qs.startQuest();
				}
				else
				{
					qs.set("raid", "0");
				}
				break;
			}
			case "31331-1.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "1");
				player.sendPacket(new RadarControl(0, 2, 186304, -43744, -3193));
				break;
			}
			case "31331-2.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "2");
				player.sendPacket(new RadarControl(0, 2, 134672, -115600, -1216));
				break;
			}
			case "31331-3.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "3");
				player.sendPacket(new RadarControl(0, 2, 170000, -60000, -3500));
				break;
			}
			case "31331-4.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "4");
				player.sendPacket(new RadarControl(0, 2, 93296, -75104, -1824));
				break;
			}
			case "31331-5.html":
			{
				// Queen Shyeed has no fixed spawn, so retail sends no radar target for her.
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "5");
				break;
			}
			case "31331-7.html":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				qs.exitQuest(true, true);
				break;
			}
			default:
			{
				return null;
			}
		}
		
		return event;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = (!player.isClanLeader() || (player.getClan().getLevel() < CLAN_MIN_LEVEL)) ? "31331-0a.htm" : "31331-0b.htm";
		}
		else if (qs.isStarted())
		{
			if (!player.isClanLeader())
			{
				qs.exitQuest(true);
				return "31331-6.html";
			}
			
			final int raid = qs.getInt("raid");
			final List<Integer> rewardPoints = REWARD_POINTS.get(raid);
			if (rewardPoints == null)
			{
				return "31331-0.html";
			}
			
			if (!hasQuestItems(player, rewardPoints.get(1)))
			{
				return "31331-" + raid + "a.html";
			}
			
			htmltext = "31331-" + raid + "b.html";
			playSound(player, QuestSound.ITEMSOUND_QUEST_FANFARE_1);
			takeItems(player, rewardPoints.get(1), -1);
			
			final Clan clan = player.getClan();
			final Integer rep = rewardPoints.get(2);
			clan.addReputationScore(rep);
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_HAVE_SUCCESSFULLY_COMPLETED_A_CLAN_QUEST_S1_POINTS_HAVE_BEEN_ADDED_TO_YOUR_CLAN_S_REPUTATION_SCORE).addInt(rep));
			clan.broadcastToOnlineMembers(new PledgeShowInfoUpdate(clan));
			qs.set("raid", "0");
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Clan clan = player.getClan();
		if (clan == null)
		{
			return;
		}
		
		final Player leader = clan.getLeader().getPlayer();
		if ((leader == null) || !leader.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		final QuestState qs = leader.getQuestState(getName());
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final List<Integer> rewardPoints = REWARD_POINTS.get(qs.getInt("raid"));
		if ((rewardPoints == null) || (npc.getId() != rewardPoints.get(0)) || hasQuestItems(leader, rewardPoints.get(1)))
		{
			return;
		}
		
		rewardItems(leader, rewardPoints.get(1), 1);
		playSound(leader, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	/**
	 * Retail offers a raid boss only to the clan leader, and only while no boss is already assigned.
	 * @param qs the talking player's quest state
	 * @param player the talking player
	 * @return {@code true} when the player may pick a raid boss
	 */
	private static boolean canSelectRaid(QuestState qs, Player player)
	{
		return qs.isStarted() && player.isClanLeader() && !REWARD_POINTS.containsKey(qs.getInt("raid"));
	}
}
