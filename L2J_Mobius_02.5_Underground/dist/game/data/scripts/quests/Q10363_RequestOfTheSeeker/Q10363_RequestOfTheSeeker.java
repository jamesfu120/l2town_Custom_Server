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
package quests.Q10363_RequestOfTheSeeker;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerSocialAction;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.util.ArrayUtil;

import quests.Q10362_CertificationOfTheSeeker.Q10362_CertificationOfTheSeeker;

/**
 * Request of the Seeker (10363)
 * @author Gladicek, Trevor The Third
 */
public class Q10363_RequestOfTheSeeker extends Quest
{
	// NPCs
	private static final int NAGEL = 33450;
	private static final int CELIN = 33451;
	private static final int STALKER = 22992;
	private static final int CRAWLER = 22991;
	private static final int[] CORPSES =
	{
		32961,
		32962,
		32963,
		32964,
	};
	
	// Items
	private static final int WOODEN_HELMET = 43;
	private static final int HEALING_POTION = 1060;
	
	// Misc
	private static final int MIN_LEVEL = 12;
	private static final int MAX_LEVEL = 20;
	private static final int SOCIAL_SORROW = 13;
	
	// Rewards
	private static final int EXP_REWARD = 70200;
	private static final int SP_REWARD = 16;
	private static final int ADENA_REWARD = 48000;
	private static final int HELMET_REWARD = 1;
	private static final int HEALING_POTION_REWARD = 100;
	
	public Q10363_RequestOfTheSeeker()
	{
		super(10363);
		addStartNpc(NAGEL);
		addTalkId(NAGEL, CELIN);
		addSpawnId(CORPSES);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33450-07.html");
		addCondCompletedQuest(Q10362_CertificationOfTheSeeker.class.getSimpleName(), "33450-07.html");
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
			case "33450-02.htm":
			case "33451-02.html":
			{
				htmltext = event;
				break;
			}
			case "33450-03.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33450-06.html":
			{
				if (qs.isCond(6))
				{
					showOnScreenMsg(player, NpcStringId.USE_THE_YE_SAGIRA_TELEPORT_DEVICE_TO_GO_TO_EXPLORATION_AREA_3, ExShowScreenMessage.TOP_CENTER, 4500);
					qs.setCond(7, true);
					htmltext = event;
					break;
				}
				break;
			}
			
			case "33451-03.html":
			{
				if (qs.isCond(7))
				{
					giveAdena(player, ADENA_REWARD, true);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					giveItems(player, HEALING_POTION, HEALING_POTION_REWARD);
					giveItems(player, WOODEN_HELMET, HELMET_REWARD);
					qs.exitQuest(false, true);
					htmltext = event;
					break;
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == NAGEL)
				{
					htmltext = "33450-01.htm";
					break;
				}
				break;
			}
			case State.STARTED:
			{
				if (npc.getId() == NAGEL)
				{
					switch (qs.getCond())
					{
						case 1:
						case 2:
						case 3:
						case 4:
						case 5:
						{
							htmltext = "33450-04.html";
							break;
						}
						case 6:
						{
							htmltext = "33450-05.html";
							break;
						}
						case 7:
						{
							htmltext = "33450-06.html";
							break;
						}
					}
				}
				else if (npc.getId() == CELIN)
				{
					if (qs.isCond(7))
					{
						htmltext = "33451-01.html";
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = npc.getId() == NAGEL ? "33450-07.html" : "33451-04.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	@RegisterEvent(EventType.ON_PLAYER_SOCIAL_ACTION)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerSocialAction(OnPlayerSocialAction event)
	{
		final Player player = event.getPlayer();
		final QuestState qs = getQuestState(player, false);
		final WorldObject target = player.getTarget();
		if ((target != null) && target.isNpc() && ArrayUtil.contains(CORPSES, target.getId()))
		{
			final Npc npc = player.getTarget().asNpc();
			if (!player.isInsideRadius3D(npc, 120))
			{
				showOnScreenMsg(player, NpcStringId.YOU_ARE_TOO_FAR_FROM_THE_CORPSE, ExShowScreenMessage.TOP_CENTER, 4500);
				npc.deleteMe();
			}
			else if (event.getSocialActionId() != SOCIAL_SORROW)
			{
				addSpawn((getRandomBoolean() ? CRAWLER : STALKER), npc, false, 0, true);
				npc.deleteMe();
			}
			else if ((qs == null) || qs.isCompleted())
			{
				showOnScreenMsg(player, NpcStringId.GRUDGE_OF_YE_SAGIRA_VICTIMS_HAVE_BEEN_RELIEVED_WITH_YOUR_TEARS, ExShowScreenMessage.TOP_CENTER, 4500);
				npc.deleteMe();
			}
			else
			{
				NpcStringId npcStringId = null;
				
				switch (qs.getCond())
				{
					case 1:
					{
						npcStringId = NpcStringId.YOU_VE_SHOWN_YOUR_CONDOLENCES_TO_ONE_CORPSE;
						qs.setCond(2, true);
						break;
					}
					case 2:
					{
						npcStringId = NpcStringId.YOU_VE_SHOWN_YOUR_CONDOLENCES_TO_A_SECOND_CORPSE;
						qs.setCond(3, true);
						break;
					}
					case 3:
					{
						npcStringId = NpcStringId.YOU_VE_SHOWN_YOUR_CONDOLENCES_TO_A_THIRD_CORPSE;
						qs.setCond(4, true);
						break;
					}
					case 4:
					{
						npcStringId = NpcStringId.YOU_VE_SHOWN_YOUR_CONDOLENCES_TO_A_FOURTH_CORPSE;
						qs.setCond(5, true);
						break;
					}
					case 5:
					{
						npcStringId = NpcStringId.YOU_VE_SHOWN_YOUR_CONDOLENCES_TO_A_FIFTH_CORPSE;
						qs.setCond(6, true);
						break;
					}
					case 6:
					case 7:
					{
						npcStringId = NpcStringId.GRUDGE_OF_YE_SAGIRA_VICTIMS_HAVE_BEEN_RELIEVED_WITH_YOUR_TEARS;
						break;
					}
				}
				
				npc.deleteMe();
				
				if (npcStringId != null)
				{
					showOnScreenMsg(player, npcStringId, ExShowScreenMessage.TOP_CENTER, 4500);
				}
			}
		}
	}
	
	@Override
	public void onSpawn(Npc npc)
	{
		npc.setRandomAnimation(false);
	}
}
