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
package quests.Q00693_DefeatingDragonkinRemnants;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.GraciaSeedsManager;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Quest 693 - Defeating Dragonkin Remnants
 * @author Mobius
 */
public class Q00693_DefeatingDragonkinRemnants extends Quest
{
	private static final int EDRIC = 32527;
	private static final int MIN_LEVEL = 75;
	private static final int FIRST_INSTANCE_ID = 123;
	private static final int LAST_INSTANCE_ID = 126;
	private static final Location ENTER_TELEPORT_LOC = new Location(-242754, 219982, -10011);
	
	public Q00693_DefeatingDragonkinRemnants()
	{
		super(693);
		addStartNpc(EDRIC);
		addFirstTalkId(EDRIC);
		addTalkId(EDRIC);
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (GraciaSeedsManager.getInstance().getSoDState() == 2)
		{
			return "32527-00.html";
		}
		
		return "32527-00a.html";
	}
	
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		if (npc.getId() != EDRIC)
		{
			return getNoQuestMsg(talker);
		}
		
		if (talker.getLevel() < MIN_LEVEL)
		{
			return "32527-lowlevel.htm";
		}
		
		final QuestState qs = getQuestState(talker, true);
		final int memoState = qs.getMemoState();
		if (memoState < 1)
		{
			return "32527-01.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(talker);
		}
		
		// Anyone back from the run collects here, win or lose.
		if (memoState >= 3)
		{
			final String htmltext = (memoState == 3) && rewardPlayer(qs, qs.getInt("difficulty"), qs.getInt("members")) ? "32527-reward.html" : "32527-noreward.html";
			qs.unset("difficulty");
			qs.unset("members");
			playSound(talker, QuestSound.ITEMSOUND_QUEST_FINISH);
			qs.exitQuest(QuestFinishType.REPEATABLE);
			return htmltext;
		}
		
		if (memoState == 2)
		{
			return "32527-11.html";
		}
		
		final Party party = talker.getParty();
		if (party == null)
		{
			return "32527-noparty.html";
		}
		
		final Player leader = party.getLeader();
		if (!leader.equals(talker))
		{
			return getHtm(talker, "32527-noleader.html").replace("%leader%", leader.getName());
		}
		
		// Edric only opens the passage once every member is on the same errand.
		for (Player member : party.getMembers())
		{
			final QuestState memberState = getQuestState(member, false);
			if ((memberState == null) || !memberState.isStarted() || !memberState.isMemoState(1))
			{
				return getHtm(talker, "32527-noquest.html").replace("%member%", member.getName());
			}
		}
		
		return "32527-06.htm";
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("32527-05.htm"))
		{
			if (!checkInstances(player))
			{
				return "32527-12.html";
			}
			
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
			{
				return null;
			}
			
			qs.startQuest();
			qs.setMemoState(1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
			return event;
		}
		
		if (!event.equals("reenter") || (qs.getInt("difficulty") < 1))
		{
			return null;
		}
		
		// A run left behind still owes a reward roll, so close it out rather than reopening the door.
		final Instance world = InstanceManager.getInstance().getPlayerInstance(player, false);
		if (world == null)
		{
			qs.unset("difficulty");
			qs.unset("members");
			playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
			qs.exitQuest(QuestFinishType.REPEATABLE);
			return "32527-noreward.html";
		}
		
		final int templateId = world.getTemplateId();
		if ((templateId >= FIRST_INSTANCE_ID) && (templateId <= LAST_INSTANCE_ID))
		{
			player.teleToLocation(ENTER_TELEPORT_LOC, true, world);
		}
		else
		{
			player.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_ANOTHER_INSTANT_ZONE_THEREFORE_YOU_CANNOT_ENTER_CORRESPONDING_DUNGEON);
		}
		
		return "";
	}
	
	private boolean checkInstances(Player talker)
	{
		final long now = System.currentTimeMillis();
		for (int templateId = FIRST_INSTANCE_ID; templateId <= LAST_INSTANCE_ID; templateId++)
		{
			if (now < InstanceManager.getInstance().getInstanceTime(talker, templateId))
			{
				return false;
			}
		}
		
		return true;
	}
	
	private boolean rewardPlayer(QuestState qs, int difficulty, int memberCount)
	{
		if (getRandom(1000) >= ((10000 / (memberCount * 10)) * (1 + (difficulty * 2))))
		{
			return false;
		}
		
		switch (difficulty)
		{
			case 1:
			{
				giveItems(qs.getPlayer(), 14635, 1); // Low Quality Battle Reward Chest
				break;
			}
			case 2:
			{
				giveItems(qs.getPlayer(), 14636, 1); // Middle Quality Battle Reward Chest
				break;
			}
			case 3:
			{
				giveItems(qs.getPlayer(), 14637, 1); // High-Grade Battle Reward Chest
				break;
			}
			case 4:
			{
				giveItems(qs.getPlayer(), 14638, 1); // Best Quality Battle Reward Chest
				break;
			}
		}
		
		return true;
	}
}
