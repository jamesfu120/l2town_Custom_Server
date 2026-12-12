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
package quests.Q00021_HiddenTruth;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.taskmanagers.WalkingTaskManager;

import quests.Q00022_TragedyInVonHellmannForest.Q00022_TragedyInVonHellmannForest;

/**
 * Hidden Truth (21)
 * @author xban1x, Mobius
 */
public class Q00021_HiddenTruth extends Quest
{
	// NPCs
	private static final int INNOCENTIN = 31328;
	private static final int AGRIPEL = 31348;
	private static final int BENEDICT = 31349;
	private static final int DOMINIC = 31350;
	private static final int MYSTERIOUS_WIZARD = 31522;
	private static final int TOMBSTONE = 31523;
	private static final int GHOST_OF_VON_HELLMAN = 31524;
	private static final int GHOST_OF_VON_HELLMANS_PAGE = 31525;
	private static final int BROKEN_BOOKSHELF = 31526;
	
	// Location
	private static final Location GHOST_LOC = new Location(51432, -54570, -3136, 0);
	private static final Location PAGE_LOC = new Location(51446, -54514, -3136, 0);
	
	// Items
	private static final int CROSS_OF_EINHASAD = 7140;
	private static final int CROSS_OF_EINHASAD2 = 7141;
	
	// Misc
	private static final int MIN_LEVEL = 63;
	private static final String PAGE_ROUTE_NAME = "rune_ghost1b";
	private static final String GUIDE_COUNT_VAR = "GUIDE_COUNT";
	private static final String ARRIVED_VAR = "ARRIVED";
	private static final int MAX_GUIDES = 20;
	private static final int MAX_PAGES = 5;
	private static int PAGE_COUNT = 0;
	private static boolean GHOST_SPAWNED = false;
	
	public Q00021_HiddenTruth()
	{
		super(21);
		addStartNpc(MYSTERIOUS_WIZARD);
		addTalkId(MYSTERIOUS_WIZARD, TOMBSTONE, GHOST_OF_VON_HELLMAN, GHOST_OF_VON_HELLMANS_PAGE, BROKEN_BOOKSHELF, AGRIPEL, BENEDICT, DOMINIC, INNOCENTIN);
		addRouteFinishedId(GHOST_OF_VON_HELLMANS_PAGE);
		addCreatureSeeId(GHOST_OF_VON_HELLMANS_PAGE);
		registerQuestItems(CROSS_OF_EINHASAD);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		String htmltext = null;
		if (qs != null)
		{
			switch (event)
			{
				case "31328-02.html":
				case "31328-03.html":
				case "31328-04.html":
				case "31522-01.htm":
				case "31522-04.html":
				case "31523-02.html":
				case "31524-02.html":
				case "31524-03.html":
				case "31524-04.html":
				case "31524-05.html":
				case "31526-01.html":
				case "31526-02.html":
				case "31526-04.html":
				case "31526-05.html":
				case "31526-06.html":
				case "31526-12.html":
				case "31526-13.html":
				{
					htmltext = event;
					break;
				}
				case "31328-05.html":
				{
					if (qs.isCond(7) && hasQuestItems(player, CROSS_OF_EINHASAD))
					{
						giveItems(player, CROSS_OF_EINHASAD2, 1);
						addExpAndSp(player, 131228, 11978);
						qs.exitQuest(false, true);
						htmltext = event;
					}
					break;
				}
				case "31522-02.htm":
				{
					if ((player.getLevel() < MIN_LEVEL) || !qs.isCreated())
					{
						htmltext = "31522-03.htm";
					}
					else
					{
						qs.startQuest();
						htmltext = event;
					}
					break;
				}
				case "31523-03.html":
				{
					// Retail only conjures the ghost while the tombstone branch is still live.
					if (qs.getCond() < 4)
					{
						if (GHOST_SPAWNED)
						{
							htmltext = "31523-04.html";
							playSound(player, QuestSound.SKILLSOUND_HORROR_2);
						}
						else
						{
							final Npc ghost = addSpawn(GHOST_OF_VON_HELLMAN, GHOST_LOC, false, 0);
							ghost.broadcastPacket(new NpcSay(ghost.getObjectId(), ChatType.GENERAL, ghost.getId(), NpcStringId.WHO_AWOKE_ME));
							GHOST_SPAWNED = true;
							startScriptTimer("DESPAWN_GHOST", 1000 * 300, ghost);
							qs.setCond(2);
							playSound(player, QuestSound.SKILLSOUND_HORROR_2);
							htmltext = event;
						}
					}
					break;
				}
				case "31524-06.html":
				{
					if (PAGE_COUNT <= MAX_PAGES)
					{
						spawnGuide(player, qs);
						qs.setCond(3);
						playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
						htmltext = event;
					}
					else
					{
						htmltext = "31524-06a.html";
					}
					break;
				}
				case "31526-03.html":
				{
					playSound(player, QuestSound.ITEMSOUND_ARMOR_CLOTH);
					htmltext = event;
					break;
				}
				case "31526-07.html":
				{
					qs.setCond(4);
					htmltext = event;
					break;
				}
				case "31526-08.html":
				{
					if (qs.isCond(4))
					{
						playSound(player, QuestSound.AMDSOUND_ED_CHIMES);
						qs.setCond(5);
						htmltext = event;
					}
					else if (qs.isCond(5))
					{
						htmltext = "31526-09.html";
					}
					break;
				}
				case "31526-14.html":
				{
					giveItems(player, CROSS_OF_EINHASAD, 1);
					qs.setCond(6);
					htmltext = event;
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "DESPAWN_GHOST":
			{
				GHOST_SPAWNED = false;
				npc.deleteMe();
				return;
			}
			case "DESPAWN":
			{
				PAGE_COUNT--;
				cancelScriptTimer("SAY_GUIDE", npc);
				npc.deleteMe();
				return;
			}
			case "SAY_GUIDE":
			{
				sayGuide(npc);
				return;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case MYSTERIOUS_WIZARD:
			{
				switch (qs.getState())
				{
					case State.CREATED:
					{
						htmltext = "31522-01.htm";
						break;
					}
					case State.STARTED:
					{
						htmltext = "31522-05.html";
						break;
					}
					case State.COMPLETED:
					{
						htmltext = getAlreadyCompletedMsg(player);
						break;
					}
				}
				break;
			}
			case TOMBSTONE:
			{
				if (qs.isStarted() && (qs.getCond() < 4))
				{
					htmltext = "31523-01.html";
				}
				break;
			}
			case GHOST_OF_VON_HELLMAN:
			{
				switch (qs.getCond())
				{
					case 2:
					{
						htmltext = "31524-01.html";
						break;
					}
					case 3:
					{
						// After enough guides the ghost stops sending them and points the way himself.
						if (qs.getInt(GUIDE_COUNT_VAR) > MAX_GUIDES)
						{
							qs.setCond(4);
							playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
							htmltext = "31524-07b.html";
						}
						else if (PAGE_COUNT <= MAX_PAGES)
						{
							spawnGuide(player, qs);
							playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
							htmltext = "31524-07.html";
						}
						else
						{
							htmltext = "31524-07a.html";
						}
						break;
					}
					case 4:
					{
						htmltext = "31524-07c.html";
						break;
					}
				}
				break;
			}
			case GHOST_OF_VON_HELLMANS_PAGE:
			{
				if (qs.isCond(3))
				{
					if (npc.getVariables().getBoolean(ARRIVED_VAR, false))
					{
						htmltext = "31525-02.html";
						startScriptTimer("DESPAWN", 3000, npc);
					}
					else
					{
						htmltext = "31525-01.html";
					}
				}
				break;
			}
			case BROKEN_BOOKSHELF:
			{
				switch (qs.getCond())
				{
					case 3:
					{
						htmltext = "31526-01.html";
						break;
					}
					case 4:
					{
						qs.setCond(5);
						playSound(player, QuestSound.AMDSOUND_ED_CHIMES);
						htmltext = "31526-10.html";
						break;
					}
					case 5:
					{
						htmltext = "31526-11.html";
						break;
					}
					case 6:
					{
						htmltext = "31526-15.html";
						break;
					}
				}
				break;
			}
			case AGRIPEL:
			{
				if (hasQuestItems(player, CROSS_OF_EINHASAD) && qs.isCond(6))
				{
					qs.set("AGRIPEL", "1");
					final int dominic = qs.getInt("DOMINIC");
					final int benedict = qs.getInt("BENEDICT");
					if ((qs.getInt("AGRIPEL") == 1) && (dominic == 1) && (benedict == 1))
					{
						htmltext = "31348-03.html";
						qs.setCond(7);
					}
					else if ((dominic == 1) || (benedict == 1))
					{
						htmltext = "31348-02.html";
					}
					else
					{
						htmltext = "31348-01.html";
					}
				}
				else if (qs.isCond(7))
				{
					htmltext = "31348-03.html";
				}
				break;
			}
			
			case BENEDICT:
			{
				if (hasQuestItems(player, CROSS_OF_EINHASAD) && qs.isCond(6))
				{
					qs.set("BENEDICT", "1");
					
					final int agripel = qs.getInt("AGRIPEL");
					final int dominic = qs.getInt("DOMINIC");
					if ((agripel == 1) && (dominic == 1) && (qs.getInt("BENEDICT") == 1))
					{
						htmltext = "31349-03.html";
						qs.setCond(7);
					}
					else if ((agripel == 1) || (dominic == 1))
					{
						htmltext = "31349-02.html";
					}
					else
					{
						htmltext = "31349-01.html";
					}
				}
				else if (qs.isCond(7))
				{
					htmltext = "31349-03.html";
				}
				break;
			}
			case DOMINIC:
			{
				if (hasQuestItems(player, CROSS_OF_EINHASAD) && qs.isCond(6))
				{
					qs.set("DOMINIC", "1");
					
					final int agripel = qs.getInt("AGRIPEL");
					final int benedict = qs.getInt("BENEDICT");
					if ((agripel == 1) && (qs.getInt("DOMINIC") == 1) && (benedict == 1))
					{
						htmltext = "31350-03.html";
						qs.setCond(7);
					}
					else if ((agripel == 1) || (benedict == 1))
					{
						htmltext = "31350-02.html";
					}
					else
					{
						htmltext = "31350-01.html";
					}
				}
				else if (qs.isCond(7))
				{
					htmltext = "31350-03.html";
				}
				break;
			}
			case INNOCENTIN:
			{
				if (qs.isCond(7) && hasQuestItems(player, CROSS_OF_EINHASAD))
				{
					htmltext = "31328-01.html";
				}
				else if (qs.isCompleted())
				{
					qs = player.getQuestState(Q00022_TragedyInVonHellmannForest.class.getSimpleName());
					if (qs == null)
					{
						htmltext = "31328-06.html";
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer())
		{
			playSound(creature.asPlayer(), QuestSound.HORROR_01);
		}
	}
	
	@Override
	public void onRouteFinished(Npc npc)
	{
		npc.getVariables().set(ARRIVED_VAR, true);
		startScriptTimer("DESPAWN", 15000, npc);
	}
	
	private void spawnGuide(Player player, QuestState qs)
	{
		final Npc page = addSpawn(GHOST_OF_VON_HELLMANS_PAGE, PAGE_LOC, false, 0);
		page.setScriptValue(player.getObjectId());
		
		WalkingTaskManager.getInstance().startMoving(page, PAGE_ROUTE_NAME);
		startScriptTimer("SAY_GUIDE", 500, page);
		startScriptTimer("DESPAWN", 1000 * 120, page);
		
		PAGE_COUNT++;
		qs.set(GUIDE_COUNT_VAR, qs.getInt(GUIDE_COUNT_VAR) + 1);
	}
	
	private void sayGuide(Npc npc)
	{
		final Player owner = World.getPlayer(npc.getScriptValue());
		if (owner != null)
		{
			NpcStringId message = NpcStringId.MY_MASTER_HAS_INSTRUCTED_ME_TO_BE_YOUR_GUIDE_S1;
			if (npc.getVariables().getBoolean(ARRIVED_VAR, false))
			{
				message = NpcStringId.PLEASE_CHECK_THIS_BOOKCASE_S1;
			}
			
			npc.broadcastPacket(new NpcSay(npc.getObjectId(), ChatType.NPC_GENERAL, npc.getId(), message).addStringParameter(owner.getName()));
		}
		
		startScriptTimer("SAY_GUIDE", 9000, npc);
	}
}
