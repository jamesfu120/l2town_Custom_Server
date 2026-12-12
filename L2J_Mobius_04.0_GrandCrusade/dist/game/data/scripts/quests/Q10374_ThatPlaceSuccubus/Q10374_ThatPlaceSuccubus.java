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
package quests.Q10374_ThatPlaceSuccubus;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

/**
 * That Place Succubus (10374)
 * @URL https://l2wiki.com/That_Place_Succubus
 * @author Gigi, Trevor The Third, Mobius
 */
public class Q10374_ThatPlaceSuccubus extends Quest
{
	// NPCs
	private static final int ANDREI = 31292;
	private static final int AGNES = 31588;
	private static final int ZENYA = 32140;
	private static final int PHANTOM_SOLIDER = 23186;
	private static final int PHANTOM_WARRIOR = 23187;
	private static final int PHANTOM_ARCHER = 23188;
	private static final int PHANTOM_SHAMAN = 23189;
	private static final int PHANTOM_MARTYR = 23190;
	
	// Misc
	private static final int MIN_LEVEL = 80;
	
	// Rewards
	private static final int EXP_REWARD = 23747100;
	private static final int SP_REWARD = 5699;
	private static final int ADENA_REWARD = 500560;
	
	public Q10374_ThatPlaceSuccubus()
	{
		super(10374);
		addStartNpc(ANDREI);
		addTalkId(ANDREI, AGNES, ZENYA);
		addKillId(PHANTOM_SOLIDER, PHANTOM_WARRIOR, PHANTOM_ARCHER, PHANTOM_SHAMAN, PHANTOM_MARTYR);
		addCondMinLevel(MIN_LEVEL, "conditions.htm");
		addCondInCategory(CategoryType.FOURTH_CLASS_GROUP, "conditions.htm");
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
			case "31292-02.htm":
			case "31292-04.html":
			case "31588-03.html":
			{
				htmltext = event;
				break;
			}
			case "31292-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				htmltext = event;
				break;
			}
			case "31588-02.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "32140-02.html":
			{
				if (!qs.isCond(2))
				{
					break;
				}
				
				qs.setCond(3, true);
				qs.setMemoStateEx(PHANTOM_SOLIDER, 0);
				qs.setMemoStateEx(PHANTOM_WARRIOR, 0);
				qs.setMemoStateEx(PHANTOM_ARCHER, 0);
				qs.setMemoStateEx(PHANTOM_SHAMAN, 0);
				qs.setMemoStateEx(PHANTOM_MARTYR, 0);
				htmltext = event;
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
				switch (npc.getId())
				{
					case ANDREI:
					{
						htmltext = "31292-01.htm";
					}
				}
				break;
			}
			case State.STARTED:
			{
				switch (npc.getId())
				{
					case ANDREI:
					{
						if (qs.isCond(1))
						{
							htmltext = "31292-04.html";
						}
						else if (qs.isCond(2))
						{
							htmltext = "31292-04.html";
						}
						break;
					}
					case AGNES:
					{
						if (qs.isCond(1))
						{
							htmltext = "31588-01.html";
						}
						else if (qs.isCond(2))
						{
							htmltext = "31588-03.html";
						}
						break;
					}
					case ZENYA:
					{
						if (qs.isCond(2))
						{
							htmltext = "32140-01.html";
						}
						else if (qs.isCond(3))
						{
							htmltext = "32140-04.html";
						}
						else if (qs.isCond(4))
						{
							giveAdena(player, ADENA_REWARD, true);
							addExpAndSp(player, EXP_REWARD, SP_REWARD);
							npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), NpcStringId.THANK_YOU_WITH_YOUR_HELP_WE_WERE_ABLE_TO_SURVIVE_A_GREAT_CRISIS));
							qs.exitQuest(false, true);
							htmltext = "32140-03.html";
						}
						break;
					}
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
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(3))
		{
			switch (npc.getId())
			{
				case PHANTOM_SOLIDER:
				{
					final int killedPhantomSoldier = qs.getMemoStateEx(PHANTOM_SOLIDER);
					if (killedPhantomSoldier < 15)
					{
						qs.setMemoStateEx(PHANTOM_SOLIDER, killedPhantomSoldier + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case PHANTOM_WARRIOR:
				{
					final int killedPhantomWarrior = qs.getMemoStateEx(PHANTOM_WARRIOR);
					if (killedPhantomWarrior < 10)
					{
						qs.setMemoStateEx(PHANTOM_WARRIOR, killedPhantomWarrior + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case PHANTOM_ARCHER:
				{
					final int killedPhantomArcher = qs.getMemoStateEx(PHANTOM_ARCHER);
					if (killedPhantomArcher < 5)
					{
						qs.setMemoStateEx(PHANTOM_ARCHER, killedPhantomArcher + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case PHANTOM_SHAMAN:
				{
					final int killedPhantomShaman = qs.getMemoStateEx(PHANTOM_SHAMAN);
					if (killedPhantomShaman < 5)
					{
						qs.setMemoStateEx(PHANTOM_SHAMAN, killedPhantomShaman + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
				case PHANTOM_MARTYR:
				{
					final int killedPhantomMartyr = qs.getMemoStateEx(PHANTOM_MARTYR);
					if (killedPhantomMartyr < 5)
					{
						qs.setMemoStateEx(PHANTOM_MARTYR, killedPhantomMartyr + 1);
						playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					break;
				}
			}
			
			final int killedPhantomSoldiers = qs.getMemoStateEx(PHANTOM_SOLIDER);
			final int killedPhantomWarriors = qs.getMemoStateEx(PHANTOM_WARRIOR);
			final int killedPhantomArchers = qs.getMemoStateEx(PHANTOM_ARCHER);
			final int killedPhantomShamans = qs.getMemoStateEx(PHANTOM_SHAMAN);
			final int killedPhantomMartyrs = qs.getMemoStateEx(PHANTOM_MARTYR);
			
			if ((killedPhantomSoldiers == 15) && (killedPhantomWarriors == 10) && (killedPhantomArchers == 5) && (killedPhantomShamans == 5) && (killedPhantomMartyrs == 5))
			{
				qs.setCond(4, true);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(3))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(5);
			npcLogList.add(new NpcLogListHolder(PHANTOM_SOLIDER, false, qs.getMemoStateEx(PHANTOM_SOLIDER)));
			npcLogList.add(new NpcLogListHolder(PHANTOM_WARRIOR, false, qs.getMemoStateEx(PHANTOM_WARRIOR)));
			npcLogList.add(new NpcLogListHolder(PHANTOM_ARCHER, false, qs.getMemoStateEx(PHANTOM_ARCHER)));
			npcLogList.add(new NpcLogListHolder(PHANTOM_SHAMAN, false, qs.getMemoStateEx(PHANTOM_SHAMAN)));
			npcLogList.add(new NpcLogListHolder(PHANTOM_MARTYR, false, qs.getMemoStateEx(PHANTOM_MARTYR)));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}
