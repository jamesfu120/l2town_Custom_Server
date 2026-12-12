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
package quests.Q10270_BirthOfTheSeed;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q10272_LightFragment.Q10272_LightFragment;

/**
 * Birth of the Seed (10270)
 * @author Mobius
 */
public class Q10270_BirthOfTheSeed extends Quest
{
	// NPCs
	private static final int ARTIUS = 32559;
	private static final int PLENOS = 32563;
	private static final int GINBY = 32566;
	private static final int LELRIKIA = 32567;
	
	// Monsters
	private static final int COHEMENES = 25634;
	private static final int YEHAN_KLODEKUS = 25665;
	private static final int YEHAN_KLANIKUS = 25666;
	
	// Items
	private static final int YEHAN_KLODEKUS_BADGE = 13868;
	private static final int YEHAN_KLANIKUS_BADGE = 13869;
	private static final int LICH_CRYSTAL = 13870;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int COHEMENES_RANGE = 1500;
	
	// Location
	private static final Location INSTANCE_EXIT = new Location(-185057, 242821, 1576);
	
	public Q10270_BirthOfTheSeed()
	{
		super(10270, "Birth of the Seed");
		addStartNpc(PLENOS);
		addTalkId(PLENOS, GINBY, LELRIKIA, ARTIUS);
		addKillId(COHEMENES, YEHAN_KLODEKUS, YEHAN_KLANIKUS);
		registerQuestItems(YEHAN_KLODEKUS_BADGE, YEHAN_KLANIKUS_BADGE, LICH_CRYSTAL);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isMemoState(2))
		{
			return;
		}
		
		// The twins bleed over the whole party, Cohemenes only over those standing near him.
		final int npcId = npc.getId();
		if (npcId == COHEMENES)
		{
			if (!hasQuestItems(player, LICH_CRYSTAL) && LocationUtil.checkIfInRange(COHEMENES_RANGE, npc, player, true))
			{
				giveItems(player, LICH_CRYSTAL, 1);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			
			return;
		}
		
		final int badge = npcId == YEHAN_KLODEKUS ? YEHAN_KLODEKUS_BADGE : YEHAN_KLANIKUS_BADGE;
		if (!hasQuestItems(player, badge))
		{
			giveItems(player, badge, 1);
			playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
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
			case "32563-02.htm":
			{
				if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
				{
					htmltext = event;
				}
				break;
			}
			case "32563-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setMemoState(1);
				playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				htmltext = event;
				break;
			}
			case "32566-02.html":
			{
				if (qs.isMemoState(4))
				{
					final QuestState st1 = player.getQuestState(Q10272_LightFragment.class.getSimpleName());
					if ((st1 == null) || (st1.isStarted() && (st1.getMemoState() < 10)))
					{
						htmltext = event;
					}
					else if ((st1.isStarted() && (st1.getMemoState() >= 10)) || st1.isCompleted())
					{
						htmltext = "32566-03.html";
					}
				}
				break;
			}
			case "32566-04.html":
			{
				if (qs.isMemoState(4))
				{
					if (getQuestItemsCount(player, Inventory.ADENA_ID) < 10000)
					{
						htmltext = event;
					}
					else
					{
						takeItems(player, Inventory.ADENA_ID, 10000);
						qs.setMemoState(5);
						htmltext = "32566-05.html";
					}
				}
				break;
			}
			case "32566-06.html":
			{
				if (qs.isMemoState(5))
				{
					htmltext = event;
				}
				break;
			}
			case "32567-02.html":
			case "32567-03.html":
			{
				if (qs.isMemoState(10))
				{
					htmltext = event;
				}
				break;
			}
			case "32567-04.html":
			{
				if (qs.isMemoState(10))
				{
					qs.setMemoState(11);
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
			case "32567-05.html":
			{
				if (qs.isMemoState(11))
				{
					qs.setMemoState(20);
					player.setInstanceById(0);
					player.teleToLocation(INSTANCE_EXIT, true);
					htmltext = event;
				}
				break;
			}
			case "32559-02.html":
			{
				if (qs.isMemoState(1))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "32559-08.html":
			{
				if (qs.isMemoState(3))
				{
					final QuestState st1 = player.getQuestState(Q10272_LightFragment.class.getSimpleName());
					if ((st1 == null) || (st1.isStarted() && (st1.getMemoState() < 10)))
					{
						qs.setMemoState(4);
						qs.setCond(4, true);
						htmltext = event;
					}
				}
				break;
			}
			case "32559-10.html":
			{
				if (qs.isMemoState(3))
				{
					final QuestState st1 = player.getQuestState(Q10272_LightFragment.class.getSimpleName());
					if ((st1 != null) && ((st1.isStarted() && (st1.getMemoState() >= 10)) || st1.isCompleted()))
					{
						qs.setMemoState(4);
						qs.setCond(4, true);
						htmltext = event;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCompleted())
		{
			final int npcId = npc.getId();
			if (npcId == PLENOS)
			{
				htmltext = "32563-05.html";
			}
			else if (npcId == ARTIUS)
			{
				htmltext = "32559-03.html";
			}
		}
		else if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "32563-01.htm" : "32563-04.htm";
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case PLENOS:
				{
					if (qs.isMemoState(1))
					{
						htmltext = "32563-06.html";
					}
					break;
				}
				case GINBY:
				{
					final int memoState = qs.getMemoState();
					if (memoState == 4)
					{
						htmltext = "32566-01.html";
					}
					else if (memoState < 4)
					{
						htmltext = "32566-07.html";
					}
					else if (memoState == 5)
					{
						htmltext = "32566-06.html";
					}
					else if ((memoState >= 10) && (memoState < 20))
					{
						htmltext = "32566-08.html";
					}
					else if (memoState == 20)
					{
						htmltext = "32566-09.html";
					}
					break;
				}
				case LELRIKIA:
				{
					final int memoState = qs.getMemoState();
					if (memoState == 10)
					{
						htmltext = "32567-01.html";
					}
					else if (memoState == 11)
					{
						htmltext = "32567-06.html";
					}
					break;
				}
				case ARTIUS:
				{
					switch (qs.getMemoState())
					{
						case 1:
						{
							htmltext = "32559-01.html";
							break;
						}
						case 2:
						{
							if (hasQuestItems(player, YEHAN_KLODEKUS_BADGE, YEHAN_KLANIKUS_BADGE, LICH_CRYSTAL))
							{
								qs.setMemoState(3);
								qs.setCond(3, true);
								takeItems(player, -1, YEHAN_KLODEKUS_BADGE, YEHAN_KLANIKUS_BADGE, LICH_CRYSTAL);
								htmltext = "32559-04.html";
							}
							else
							{
								if (!hasQuestItems(player, YEHAN_KLODEKUS_BADGE) && !hasQuestItems(player, YEHAN_KLANIKUS_BADGE) && !hasQuestItems(player, LICH_CRYSTAL))
								{
									htmltext = "32559-05.html";
								}
								else
								{
									htmltext = "32559-06.html";
								}
							}
							break;
						}
						case 3:
						{
							final QuestState st1 = player.getQuestState(Q10272_LightFragment.class.getSimpleName());
							if ((st1 == null) || (st1.isStarted() && (st1.getMemoState() < 10)))
							{
								htmltext = "32559-07.html";
							}
							else if ((st1.isStarted() && (st1.getMemoState() >= 10)) || st1.isCompleted())
							{
								htmltext = "32559-09.html";
							}
							break;
						}
						case 20:
						{
							giveAdena(player, 133590, true);
							addExpAndSp(player, 625343, 48222);
							qs.exitQuest(false, true);
							htmltext = "32559-11.html";
							break;
						}
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
}
