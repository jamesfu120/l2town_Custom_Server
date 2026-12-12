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
package quests.Q10283_RequestOfIceMerchant;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

import quests.Q00115_TheOtherSideOfTruth.Q00115_TheOtherSideOfTruth;

/**
 * Request of Ice Merchant (10283)
 * @author Mobius
 */
public class Q10283_RequestOfIceMerchant extends Quest
{
	// NPCs
	private static final int RAFFORTY = 32020;
	private static final int KIER = 32022;
	private static final int JINIA = 32760;
	
	// Misc
	private static final int JINIA_LIFETIME = 180000;
	
	// Variables
	private boolean isBusy = false;
	private int talker = 0;
	
	public Q10283_RequestOfIceMerchant()
	{
		super(10283);
		addStartNpc(RAFFORTY);
		addTalkId(RAFFORTY, KIER, JINIA);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "32020-03.htm":
			{
				return (qs.isCreated() && canStart(player)) ? event : null;
			}
			case "32020-04.htm":
			{
				if (!qs.isCreated() || !canStart(player))
				{
					return null;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				return event;
			}
			case "32020-05.html":
			case "32020-06.html":
			{
				return qs.isMemoState(1) ? event : null;
			}
			case "32020-07.html":
			{
				if (!qs.isMemoState(1))
				{
					return null;
				}
				
				qs.setMemoState(2);
				qs.setCond(2);
				return event;
			}
			case "32022-02.html":
			{
				if (!qs.isMemoState(2))
				{
					return null;
				}
				
				if (isBusy)
				{
					// Only the one who called her out gets to speak with her.
					return talker == player.getObjectId() ? event : "32022-03.html";
				}
				
				isBusy = true;
				talker = player.getObjectId();
				qs.setCond(3);
				startScriptTimer("DESPAWN", JINIA_LIFETIME, addSpawn(JINIA, 104476, -107535, -3688, 44954, false, 0, false));
				return event;
			}
			case "32760-02.html":
			case "32760-03.html":
			{
				return qs.isMemoState(2) ? event : null;
			}
			case "32760-04.html":
			{
				if (!qs.isMemoState(2))
				{
					return null;
				}
				
				giveAdena(player, 190000, true);
				addExpAndSp(player, 627000, 50300);
				qs.exitQuest(false, true);
				startScriptTimer("DESPAWN", 2000, npc);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		// Jinia leaves of her own accord once her three minutes are up, so the statue never stays locked.
		if ("DESPAWN".equals(event))
		{
			isBusy = false;
			talker = 0;
			npc.deleteMe();
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		if (qs.isCompleted())
		{
			switch (npcId)
			{
				case RAFFORTY:
				{
					return "32020-02.html";
				}
				case KIER:
				{
					return "32022-04.html";
				}
				case JINIA:
				{
					return "32760-06.html";
				}
			}
			
			return getNoQuestMsg(player);
		}
		
		if (qs.isCreated())
		{
			return canStart(player) ? "32020-01.htm" : "32020-08.htm";
		}
		
		switch (npcId)
		{
			case RAFFORTY:
			{
				if (qs.isMemoState(1))
				{
					return "32020-09.html";
				}
				
				return qs.isMemoState(2) ? "32020-10.html" : getNoQuestMsg(player);
			}
			case KIER:
			{
				return qs.isMemoState(2) ? "32022-01.html" : getNoQuestMsg(player);
			}
			case JINIA:
			{
				if (!qs.isMemoState(2))
				{
					return getNoQuestMsg(player);
				}
				
				return talker == player.getObjectId() ? "32760-01.html" : "32760-05.html";
			}
		}
		
		return getNoQuestMsg(player);
	}
	
	private static boolean canStart(Player player)
	{
		final QuestState previous = player.getQuestState(Q00115_TheOtherSideOfTruth.class.getSimpleName());
		return (player.getLevel() >= 82) && (previous != null) && previous.isCompleted();
	}
}
