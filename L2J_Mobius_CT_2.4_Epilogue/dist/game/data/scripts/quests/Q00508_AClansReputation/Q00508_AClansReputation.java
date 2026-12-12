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
package quests.Q00508_AClansReputation;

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
 * A Clan's Reputation (508)
 * @author Mobius, Altur
 */
public class Q00508_AClansReputation extends Quest
{
	// NPC
	private static final int SIR_ERIC_RODEMAI = 30868;
	
	private static final Map<Integer, List<Integer>> REWARD_POINTS = new HashMap<>();
	static
	{
		REWARD_POINTS.put(1, Arrays.asList(25252, 8277, 280)); // Palibati Queen Themis
		REWARD_POINTS.put(2, Arrays.asList(25478, 14883, 292)); // Shilen's Priest Hisilrome
		REWARD_POINTS.put(3, Arrays.asList(25255, 8280, 301)); // Gargoyle Lord Tiphon
		REWARD_POINTS.put(4, Arrays.asList(25245, 8281, 392)); // Last Lesser Giant Glaki
		REWARD_POINTS.put(5, Arrays.asList(25051, 8282, 279)); // Rahha
		REWARD_POINTS.put(6, Arrays.asList(25524, 8494, 384)); // Flamestone Giant
	}
	
	// Misc
	private static final int CLAN_MIN_LEVEL = 5;
	
	public Q00508_AClansReputation()
	{
		super(508, "A Clan's Reputation");
		addStartNpc(SIR_ERIC_RODEMAI);
		addTalkId(SIR_ERIC_RODEMAI);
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
			case "30868-0c.htm":
			{
				if (!qs.isCreated() || !player.isClanLeader() || (player.getClan().getLevel() < CLAN_MIN_LEVEL))
				{
					return null;
				}
				
				break;
			}
			case "30868-0.html":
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
			case "30868-1.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "1");
				player.sendPacket(new RadarControl(0, 2, 192376, 22087, -3608));
				break;
			}
			case "30868-2.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "2");
				player.sendPacket(new RadarControl(0, 2, 168288, 28368, -3632));
				break;
			}
			case "30868-3.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "3");
				player.sendPacket(new RadarControl(0, 2, 170048, -24896, -3440));
				break;
			}
			case "30868-4.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "4");
				player.sendPacket(new RadarControl(0, 2, 188809, 47780, -5968));
				break;
			}
			case "30868-5.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "5");
				player.sendPacket(new RadarControl(0, 2, 117760, -9072, -3264));
				break;
			}
			case "30868-6.html":
			{
				if (!canSelectRaid(qs, player))
				{
					return null;
				}
				
				qs.set("raid", "6");
				player.sendPacket(new RadarControl(0, 2, 144600, -5500, -4100));
				break;
			}
			case "30868-7.html":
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
			htmltext = (!player.isClanLeader() || (player.getClan().getLevel() < CLAN_MIN_LEVEL)) ? "30868-0a.htm" : "30868-0b.htm";
		}
		else if (qs.isStarted())
		{
			if (!player.isClanLeader())
			{
				qs.exitQuest(true);
				return "30868-8.html";
			}
			
			final int raid = qs.getInt("raid");
			final List<Integer> rewardPoints = REWARD_POINTS.get(raid);
			if (rewardPoints == null)
			{
				return "30868-0.html";
			}
			
			if (!hasQuestItems(player, rewardPoints.get(1)))
			{
				return "30868-" + raid + "a.html";
			}
			
			htmltext = "30868-" + raid + "b.html";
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
