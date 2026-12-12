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
package quests.Q00003_WillTheSealBeBroken;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Will the Seal be Broken? (3)
 * @author Mobius
 */
public class Q00003_WillTheSealBeBroken extends Quest
{
	// NPC
	private static final int TALLOTH = 30141;
	
	// Monsters
	private static final int OMEN_BEAST = 20031;
	private static final int TAINTED_ZOMBIE = 20041;
	private static final int STINK_ZOMBIE = 20046;
	private static final int LESSER_SUCCUBUS = 20048;
	private static final int LESSER_SUCCUBUS_TUREN = 20052;
	private static final int LESSER_SUCCUBUS_TILFO = 20057;
	
	// Items
	private static final int OMEN_BEAST_EYE = 1081;
	private static final int TAINT_STONE = 1082;
	private static final int SUCCUBUS_BLOOD = 1083;
	private static final int ENCHANT = 956;
	
	// Misc
	private static final int MIN_LEVEL = 16;
	
	public Q00003_WillTheSealBeBroken()
	{
		super(3, "Will the Seal be Broken?");
		addStartNpc(TALLOTH);
		addTalkId(TALLOTH);
		addKillId(OMEN_BEAST, TAINTED_ZOMBIE, STINK_ZOMBIE, LESSER_SUCCUBUS, LESSER_SUCCUBUS_TILFO, LESSER_SUCCUBUS_TUREN);
		registerQuestItems(OMEN_BEAST_EYE, TAINT_STONE, SUCCUBUS_BLOOD);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = event;
		switch (event)
		{
			case "30141-03.htm":
			{
				if (!qs.isCreated() || (player.getRace() != Race.DARK_ELF) || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				break;
			}
			case "30141-05.html":
			{
				break;
			}
			default:
			{
				htmltext = null;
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
				htmltext = (player.getRace() != Race.DARK_ELF) ? "30141-00.htm" : (player.getLevel() >= MIN_LEVEL) ? "30141-02.htm" : "30141-01.html";
				break;
			}
			case State.STARTED:
			{
				if (!hasQuestItems(player, getRegisteredItemIds()))
				{
					htmltext = "30141-04.html";
				}
				else
				{
					giveItems(player, ENCHANT, 1);
					qs.exitQuest(false, true);
					htmltext = "30141-06.html";
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final int item;
		switch (npc.getId())
		{
			case OMEN_BEAST:
			{
				item = OMEN_BEAST_EYE;
				break;
			}
			case STINK_ZOMBIE:
			case TAINTED_ZOMBIE:
			{
				item = TAINT_STONE;
				break;
			}
			case LESSER_SUCCUBUS:
			case LESSER_SUCCUBUS_TILFO:
			case LESSER_SUCCUBUS_TUREN:
			{
				item = SUCCUBUS_BLOOD;
				break;
			}
			default:
			{
				return;
			}
		}
		
		final Player member = getRandomMemberMissing(player, item);
		if (member == null)
		{
			return;
		}
		
		giveItems(member, item, 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_MIDDLE);
		if (hasQuestItems(member, getRegisteredItemIds()))
		{
			getQuestState(member, false).setCond(2, true);
		}
	}
	
	/**
	 * Picks a random quest holder that does not carry the given item yet, as retail does when building its drop candidate list.
	 * @param player the player that landed the kill
	 * @param item the quest item about to drop
	 * @return a matching member, or {@code null} when nobody qualifies
	 */
	private Player getRandomMemberMissing(Player player, int item)
	{
		final Party party = player.getParty();
		if (party == null)
		{
			final QuestState playerQs = getQuestState(player, false);
			return ((playerQs != null) && playerQs.isStarted() && !hasQuestItems(player, item)) ? player : null;
		}
		
		final List<Player> candidates = new ArrayList<>();
		for (Player member : party.getMembers())
		{
			if (member == null)
			{
				continue;
			}
			
			final QuestState qs = getQuestState(member, false);
			if ((qs != null) && qs.isStarted() && !hasQuestItems(member, item) && member.isInsideRadius3D(player, PlayerConfig.ALT_PARTY_RANGE) && (member.getInstanceId() == player.getInstanceId()))
			{
				candidates.add(member);
			}
		}
		
		return candidates.isEmpty() ? null : getRandomEntry(candidates);
	}
}
