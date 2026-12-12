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
package quests.Q00510_AClansPrestige;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowInfoUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * A Clan's Prestige (510)
 * @author Mobius
 */
public class Q00510_AClansPrestige extends Quest
{
	// NPC
	private static final int VALDIS = 31331;
	
	// Quest Item
	private static final int TYRANNOSAURUS_CLAW = 8767;
	
	// Misc
	private static final int CLAN_MIN_LEVEL = 5;
	
	public Q00510_AClansPrestige()
	{
		super(510, "A Clan's Reputation");
		addStartNpc(VALDIS);
		addTalkId(VALDIS);
		addKillId(22215, 22216, 22217); // Tyrannosaurus
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		if (event.equals("31331-3.html"))
		{
			if (!qs.isCreated() || !player.isClanLeader() || (player.getClan().getLevel() < CLAN_MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
		}
		else if (event.equals("31331-6.html"))
		{
			takeItems(player, TYRANNOSAURUS_CLAW, -1);
			qs.exitQuest(true, true);
		}
		else
		{
			return null;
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
			if (!player.isClanLeader())
			{
				return "31331-0.htm";
			}
			
			return (player.getClan().getLevel() < CLAN_MIN_LEVEL) ? "31331-0a.htm" : "31331-1.htm";
		}
		
		if (qs.isStarted())
		{
			if (!player.isClanLeader())
			{
				qs.exitQuest(true);
				return "31331-8.html";
			}
			
			if (!hasQuestItems(player, TYRANNOSAURUS_CLAW))
			{
				return "31331-4.html";
			}
			
			final int count = (int) getQuestItemsCount(player, TYRANNOSAURUS_CLAW);
			final int reward = (count < 10) ? (15 * count) : (59 + (15 * count));
			playSound(player, QuestSound.ITEMSOUND_QUEST_FANFARE_1);
			takeItems(player, TYRANNOSAURUS_CLAW, -1);
			
			final Clan clan = player.getClan();
			clan.addReputationScore(reward);
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_HAVE_SUCCESSFULLY_COMPLETED_A_CLAN_QUEST_S1_POINTS_HAVE_BEEN_ADDED_TO_YOUR_CLAN_S_REPUTATION_SCORE).addInt(reward));
			clan.broadcastToOnlineMembers(new PledgeShowInfoUpdate(clan));
			htmltext = "31331-7.html";
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Clan clan = player.getClan();
		if ((clan == null) || (clan.getLevel() < CLAN_MIN_LEVEL))
		{
			return;
		}
		
		final Player leader = clan.getLeader().getPlayer();
		if ((leader == null) || !leader.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		final QuestState qs = getQuestState(leader, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		rewardItems(leader, TYRANNOSAURUS_CLAW, 1);
		playSound(leader, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
