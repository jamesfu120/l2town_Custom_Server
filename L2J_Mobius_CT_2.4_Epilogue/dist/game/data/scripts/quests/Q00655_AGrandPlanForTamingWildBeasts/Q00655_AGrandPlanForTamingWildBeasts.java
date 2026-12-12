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
package quests.Q00655_AGrandPlanForTamingWildBeasts;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.managers.CHSiegeManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.siege.clanhalls.SiegableHall;

/**
 * A Grand Plan for Taming Wild Beasts (655)
 * @author Mobius
 */
public class Q00655_AGrandPlanForTamingWildBeasts extends Quest
{
	// NPC
	private static final int MESSENGER = 35627;
	
	// Items
	private static final int STONE = 8084;
	private static final int TRAINER_LICENSE = 8293;
	
	// Misc
	private static final int MIN_CLAN_LEVEL = 4;
	private static final int STONE_COUNT = 10;
	
	private static final SiegableHall BEAST_STRONGHOLD = CHSiegeManager.getInstance().getSiegableHall(63);
	
	public Q00655_AGrandPlanForTamingWildBeasts()
	{
		super(655, "A Grand Plan for Taming Wild Beasts");
		addStartNpc(MESSENGER);
		addTalkId(MESSENGER);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equals("ACCEPT"))
		{
			return null;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCreated())
		{
			return null;
		}
		
		final String refusal = whyNotEligible(player);
		if (refusal != null)
		{
			return refusal;
		}
		
		qs.startQuest();
		return "35627-06.htm";
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			final String refusal = whyNotEligible(player);
			return refusal == null ? "35627-01.htm" : refusal;
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		// The licence and the crystals are only good for the contest they were earned in.
		if (!BEAST_STRONGHOLD.isRegistering())
		{
			takeItems(player, TRAINER_LICENSE, -1);
			takeItems(player, STONE, -1);
			qs.exitQuest(true, true);
			return "35627-07.htm";
		}
		
		if (hasQuestItems(player, TRAINER_LICENSE))
		{
			return "35627-09.htm";
		}
		
		if (getQuestItemsCount(player, STONE) < STONE_COUNT)
		{
			return "35627-08.htm";
		}
		
		takeItems(player, STONE, STONE_COUNT);
		giveItems(player, TRAINER_LICENSE, 1);
		return "35627-10.htm";
	}
	
	/**
	 * The qualifying test only runs in the last hour before Wild Beast Reserve registration ends.
	 * @return {@code true} while the test can be taken, {@code false} otherwise.
	 */
	private static boolean isRegistrationOpen()
	{
		return BEAST_STRONGHOLD.isRegistering() && ((BEAST_STRONGHOLD.getNextSiegeTime() - System.currentTimeMillis()) <= 7200000);
	}
	
	/**
	 * Gives a Crystal of Purity to the clan leader on this quest when a member of a level 4 or higher clan tames a beast within 2000 of the leader.
	 * @param player the player who tamed the beast
	 */
	public static void checkCrystalofPurity(Player player)
	{
		final Clan clan = player.getClan();
		if ((clan == null) || (clan.getLevel() < MIN_CLAN_LEVEL))
		{
			return;
		}
		
		final Player leader = clan.getLeader().getPlayer();
		if ((leader == null) || !leader.isInsideRadius3D(player, 2000))
		{
			return;
		}
		
		final QuestState qs = leader.getQuestState(Q00655_AGrandPlanForTamingWildBeasts.class.getSimpleName());
		if ((qs != null) && qs.isCond(1) && (getQuestItemsCount(leader, STONE) < STONE_COUNT))
		{
			giveItems(leader, STONE, 1);
		}
	}
	
	private static String whyNotEligible(Player player)
	{
		final Clan clan = player.getClan();
		if ((clan == null) || !player.isClanLeader())
		{
			return "35627-05.htm";
		}
		
		if (clan.getLevel() < MIN_CLAN_LEVEL)
		{
			return "35627-03.htm";
		}
		
		if (clan.getHideoutId() > 0)
		{
			return "35627-04.htm";
		}
		
		return isRegistrationOpen() ? null : "35627-02.htm";
	}
}
