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
package quests.Q00345_MethodToRaiseTheDead;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Method to Raise the Dead (345)
 * @author Adry_85, Mobius
 */
public class Q00345_MethodToRaiseTheDead extends Quest
{
	// NPCs
	private static final int XENOVIA = 30912;
	private static final int DOROTHY = 30970;
	private static final int ORPHEUS = 30971;
	private static final int MEDIUM_JAR = 30973;
	
	// Items
	private static final int IMPERIAL_DIAMOND = 3456;
	private static final int VICTIMS_ARM_BONE = 4274;
	private static final int VICTIMS_THIGH_BONE = 4275;
	private static final int VICTIMS_SKULL = 4276;
	private static final int VICTIMS_RIB_BONE = 4277;
	private static final int VICTIMS_SPINE = 4278;
	private static final int USELESS_BONE_PIECES = 4280;
	private static final int POWDER_TO_SUMMON_DEAD_SOULS = 4281;
	private static final int BILL_OF_IASON_HEINE = 4407;
	
	// Misc
	private static final int MIN_LEVEL = 35;
	
	// Monsters
	private static final int CROKIAN = 20789;
	private static final int CROKIAN_WARRIOR = 20791;
	
	// Roll ceiling out of 100 and the bone it drops, a piece instead when that bone is already held.
	private static final int[][] BONE_DROPS =
	{
		// @formatter:off
		{ 5, VICTIMS_ARM_BONE },
		{ 11, VICTIMS_THIGH_BONE },
		{ 17, VICTIMS_SKULL },
		{ 23, VICTIMS_RIB_BONE },
		{ 29, VICTIMS_SPINE }
		// @formatter:on
	};
	
	public Q00345_MethodToRaiseTheDead()
	{
		super(345, "Method to Raise the Dead");
		addStartNpc(DOROTHY);
		addTalkId(DOROTHY, ORPHEUS, MEDIUM_JAR, XENOVIA);
		addKillId(CROKIAN, CROKIAN_WARRIOR);
		registerQuestItems(VICTIMS_ARM_BONE, VICTIMS_THIGH_BONE, VICTIMS_SKULL, VICTIMS_RIB_BONE, VICTIMS_SPINE, USELESS_BONE_PIECES, POWDER_TO_SUMMON_DEAD_SOULS);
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
			case "30970-02.htm":
			{
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "30970-03.html":
			{
				if (qs.isMemoState(0))
				{
					qs.setMemoState(1);
					htmltext = event;
				}
				break;
			}
			case "30970-07.html":
			{
				if (qs.isMemoState(1) && hasQuestItems(player, VICTIMS_ARM_BONE, VICTIMS_THIGH_BONE, VICTIMS_SKULL, VICTIMS_RIB_BONE, VICTIMS_SPINE))
				{
					qs.setMemoState(2);
					qs.setCond(2, true);
					htmltext = event;
				}
				break;
			}
			case "30971-02.html":
			case "30912-05.html":
			{
				htmltext = event;
				break;
			}
			case "30971-03.html":
			{
				final long uselessBonePiecesCount = getQuestItemsCount(player, USELESS_BONE_PIECES);
				if (uselessBonePiecesCount > 0)
				{
					giveAdena(player, uselessBonePiecesCount * 104, true);
					takeItems(player, USELESS_BONE_PIECES, -1);
					htmltext = event;
				}
				break;
			}
			case "30973-02.html":
			{
				switch (qs.getMemoStateEx(1))
				{
					case 1:
					{
						htmltext = event;
						break;
					}
					case 2:
					{
						htmltext = "30973-04.html";
						break;
					}
					case 3:
					{
						htmltext = "30973-06.html";
						break;
					}
				}
				break;
			}
			case "30973-03.html":
			{
				if (qs.isMemoState(7) && (qs.getMemoStateEx(1) == 1))
				{
					qs.setMemoState(8);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "30973-05.html":
			{
				if (qs.isMemoState(7) && (qs.getMemoStateEx(1) == 2))
				{
					qs.setMemoState(8);
					qs.setCond(6, true);
					htmltext = event;
				}
				break;
			}
			case "30973-07.html":
			{
				if (qs.isMemoState(7) && (qs.getMemoStateEx(1) == 3))
				{
					qs.setMemoState(8);
					qs.setCond(7, true);
					htmltext = event;
				}
				break;
			}
			case "30912-02.html":
			{
				if (qs.isMemoState(2))
				{
					htmltext = event;
				}
				break;
			}
			case "30912-03.html":
			{
				if (qs.isMemoState(2))
				{
					if (player.getAdena() >= 1000)
					{
						giveItems(player, POWDER_TO_SUMMON_DEAD_SOULS, 1);
						takeItems(player, Inventory.ADENA_ID, 1000);
						qs.setMemoState(3);
						qs.setCond(3, true);
						htmltext = event;
					}
					else
					{
						htmltext = "30912-04.html";
					}
				}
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
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "30970-01.htm" : "30970-04.htm";
		}
		else if (qs.isStarted())
		{
			switch (npc.getId())
			{
				case DOROTHY:
				{
					switch (qs.getMemoState())
					{
						case 0:
						{
							htmltext = "30970-03.html";
							qs.setMemoState(1);
							break;
						}
						case 1:
						{
							htmltext = (!hasQuestItems(player, VICTIMS_ARM_BONE, VICTIMS_THIGH_BONE, VICTIMS_SKULL, VICTIMS_RIB_BONE, VICTIMS_SPINE)) ? "30970-05.html" : "30970-06.html";
							break;
						}
						case 2:
						{
							htmltext = "30970-08.html";
							break;
						}
						case 3:
						{
							htmltext = "30970-09.html";
							break;
						}
						case 7:
						{
							htmltext = "30970-10.html";
							break;
						}
						case 8:
						{
							final int memoStateEx = qs.getMemoStateEx(1);
							final long uselessBonePiecesCount = getQuestItemsCount(player, USELESS_BONE_PIECES);
							if ((memoStateEx == 1) || (memoStateEx == 2))
							{
								giveItems(player, BILL_OF_IASON_HEINE, 3);
								giveAdena(player, 5390 + (70 * uselessBonePiecesCount), true);
								htmltext = "30970-11.html";
							}
							else if (memoStateEx == 3)
							{
								if (getRandom(100) <= 92)
								{
									giveItems(player, BILL_OF_IASON_HEINE, 5);
								}
								else
								{
									giveItems(player, IMPERIAL_DIAMOND, 1);
								}
								
								giveAdena(player, 3040 + (70 * uselessBonePiecesCount), true);
								htmltext = "30970-12.html";
							}
							
							qs.exitQuest(true, true);
							break;
						}
					}
					break;
				}
				case ORPHEUS:
				{
					if (hasQuestItems(player, USELESS_BONE_PIECES))
					{
						htmltext = "30971-01.html";
					}
					break;
				}
				case MEDIUM_JAR:
				{
					switch (qs.getMemoState())
					{
						case 3:
						{
							takeItems(player, -1, POWDER_TO_SUMMON_DEAD_SOULS, VICTIMS_ARM_BONE, VICTIMS_THIGH_BONE, VICTIMS_SKULL, VICTIMS_RIB_BONE, VICTIMS_SPINE);
							qs.setMemoState(7);
							
							final int random = getRandom(100);
							if (random <= 39)
							{
								qs.setMemoStateEx(1, 1);
							}
							else if (random <= 79)
							{
								qs.setMemoStateEx(1, 2);
							}
							else
							{
								qs.setMemoStateEx(1, 3);
							}
							
							htmltext = "30973-01.html";
							break;
						}
						case 7:
						{
							switch (qs.getMemoStateEx(1))
							{
								case 1:
								{
									htmltext = "30973-08.html";
									break;
								}
								case 2:
								{
									htmltext = "30973-09.html";
									break;
								}
								case 3:
								{
									htmltext = "30973-10.html";
									break;
								}
							}
							break;
						}
						case 8:
						{
							htmltext = "30973-11.html";
							break;
						}
					}
					break;
				}
				case XENOVIA:
				{
					if (qs.isMemoState(2))
					{
						htmltext = "30912-01.html";
					}
					else if (qs.isMemoState(7) || qs.isMemoState(8) || hasQuestItems(player, POWDER_TO_SUMMON_DEAD_SOULS))
					{
						htmltext = "30912-06.html";
					}
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// Retail rolls for the killer alone, these mobs carry no party candidate list.
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isMemoState(1) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, killer, true))
		{
			return;
		}
		
		final int random = getRandom(100);
		for (int[] drop : BONE_DROPS)
		{
			if (random > drop[0])
			{
				continue;
			}
			
			giveItems(killer, hasQuestItems(killer, drop[1]) ? USELESS_BONE_PIECES : drop[1], 1);
			playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			return;
		}
		
		if (random <= 60)
		{
			giveItems(killer, USELESS_BONE_PIECES, 1);
		}
	}
}
