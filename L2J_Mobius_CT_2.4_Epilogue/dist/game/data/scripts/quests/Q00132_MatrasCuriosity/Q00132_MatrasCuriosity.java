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
package quests.Q00132_MatrasCuriosity;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Matras' Curiosity (132)
 * @author GKR, Gladicek, Mobius
 */
public class Q00132_MatrasCuriosity extends Quest
{
	// NPCs
	private static final int MATRAS = 32245;
	private static final int DEMON_PRINCE = 25540;
	private static final int RANKU = 25542;
	
	// Items
	private static final int FIRE = 10521;
	private static final int WATER = 10522;
	private static final int EARTH = 10523;
	private static final int WIND = 10524;
	private static final int DARKNESS = 10525;
	private static final int DIVINITY = 10526;
	private static final int BLUEPRINT_RANKU = 9800;
	private static final int BLUEPRINT_PRINCE = 9801;
	
	public Q00132_MatrasCuriosity()
	{
		super(132, "Matras' Curiosity");
		addStartNpc(MATRAS);
		addTalkId(MATRAS);
		addKillId(RANKU, DEMON_PRINCE);
		registerQuestItems(BLUEPRINT_RANKU, BLUEPRINT_PRINCE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = null;
		if (event.equalsIgnoreCase("matras_q0132_03.htm") && (player.getLevel() >= 76) && !qs.isCompleted())
		{
			if (qs.isCreated())
			{
				qs.startQuest();
				qs.set("rewarded_prince", "1");
				qs.set("rewarded_ranku", "1");
				htmltext = event;
			}
			else
			{
				htmltext = "matras_q0132_03a.htm";
			}
		}
		else if (event.equalsIgnoreCase("matras_q0132_07.htm") && qs.isCond(3) && !qs.isCompleted())
		{
			giveAdena(player, 65884, true);
			addExpAndSp(player, 50541, 5094);
			giveItems(player, FIRE, 1);
			giveItems(player, WATER, 1);
			giveItems(player, EARTH, 1);
			giveItems(player, WIND, 1);
			giveItems(player, DARKNESS, 1);
			giveItems(player, DIVINITY, 1);
			qs.exitQuest(false, true);
			htmltext = event;
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= 76) ? "matras_q0132_01.htm" : "matras_q0132_02.htm";
		}
		else if (qs.isCompleted())
		{
			htmltext = getAlreadyCompletedMsg(player);
		}
		else if (qs.isStarted())
		{
			switch (qs.getCond())
			{
				case 1:
				case 2:
				{
					if (hasQuestItems(player, BLUEPRINT_RANKU) && hasQuestItems(player, BLUEPRINT_PRINCE))
					{
						takeItems(player, BLUEPRINT_RANKU, -1);
						takeItems(player, BLUEPRINT_PRINCE, -1);
						qs.setCond(3, true);
						htmltext = "matras_q0132_05.htm";
					}
					else
					{
						htmltext = "matras_q0132_04.htm";
					}
					break;
				}
				case 3:
				{
					htmltext = "matras_q0132_06.htm";
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		Player pl = null;
		switch (npc.getId())
		{
			case DEMON_PRINCE:
			{
				pl = getRandomPartyMember(player, "rewarded_prince", "1");
				if (pl != null)
				{
					final QuestState qs = getQuestState(pl, false);
					giveItems(player, BLUEPRINT_PRINCE, 1);
					qs.set("rewarded_prince", "2");
					if (hasQuestItems(player, BLUEPRINT_RANKU))
					{
						qs.setCond(2, true);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case RANKU:
			{
				pl = getRandomPartyMember(player, "rewarded_ranku", "1");
				if (pl != null)
				{
					final QuestState qs = getQuestState(pl, false);
					giveItems(player, BLUEPRINT_RANKU, 1);
					qs.set("rewarded_ranku", "2");
					if (hasQuestItems(player, BLUEPRINT_PRINCE))
					{
						qs.setCond(2, true);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
		}
	}
}
