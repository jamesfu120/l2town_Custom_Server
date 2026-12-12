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
package quests.Q10554_ThisIsForYou;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.ExTutorialShowId;

/**
 * This Is for You (10554)
 * @author Altur
 */
public class Q10554_ThisIsForYou extends Quest
{
	// NPCs
	private static final int MCCOY = 34383;
	private static final int CAMCUD = 34385;
	private static final int SIBI = 34384;
	private static final int TARTI = 34359;
	private static final int STIG = 34361;
	
	// Items
	private static final int BALTHUS_SUPPLY_LIST = 48221;
	private static final int BALTHUS_SUPPLY_BOX = 48217;
	private static final int BALTHUS_SUPPLY_BOX_WARRIOR = 48218;
	private static final int BALTHUS_SUPPLY_BOX_WIZARD = 48219;
	private static final int BALTHUS_SUPPLY_BOX_SUMMONER = 48220;
	private static final int STOLEN_SECRET_BOX = 1640; // Retail repeat-talk gate at Sibi/cond 3; unrelated to the supply chain, kept as scripted.
	
	// Misc
	private static final int MIN_LEVEL = 80;
	private static final int SUPPLY_TUTORIAL_ID = 36;
	private static final int MAP_TUTORIAL_ID = 12;
	private static final int RAID_TUTORIAL_ID = 33;
	private static final int SOULSHOT_TUTORIAL_ID = 14;
	
	public Q10554_ThisIsForYou()
	{
		super(10554);
		addStartNpc(MCCOY);
		addTalkId(MCCOY, CAMCUD, SIBI, TARTI, STIG);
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
			case "mccoy_q10554_03.htm":
			case "mccoy_q10554_04.htm":
			{
				if (qs.isCreated() && hasProvenMoreThanTalent(player))
				{
					htmltext = event;
				}
				break;
			}
			case "quest_accept":
			{
				if (!qs.isCreated() || !hasProvenMoreThanTalent(player))
				{
					break;
				}
				
				qs.startQuest();
				giveItems(player, BALTHUS_SUPPLY_LIST, 1);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ACCEPT);
				showOnScreenMsg(player, NpcStringId.GO_FIND_AND_TALK_TO_BALTHUS_KNIGHT_CAMCUD, ExShowScreenMessage.TOP_CENTER, 5000);
				htmltext = "mccoy_q10554_05.htm";
				break;
			}
			case "balthus_camcud_q10554_03.htm":
			{
				if (qs.isStarted() && qs.isCond(1) && hasQuestItems(player, BALTHUS_SUPPLY_LIST))
				{
					player.sendPacket(new ExTutorialShowId(SUPPLY_TUTORIAL_ID));
					htmltext = event;
				}
				break;
			}
			case "balthus_camcud_q10554_04.htm":
			{
				if (qs.isStarted() && qs.isCond(1) && hasQuestItems(player, BALTHUS_SUPPLY_LIST))
				{
					qs.setCond(2, false);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					showOnScreenMsg(player, NpcStringId.GO_FIND_AND_TALK_TO_BALTHUS_KNIGHT_SIBIS, ExShowScreenMessage.TOP_CENTER, 5000);
					htmltext = event;
				}
				break;
			}
			case "sivis_balthus_q10554_03.htm":
			{
				if (qs.isStarted() && qs.isCond(2) && hasQuestItems(player, BALTHUS_SUPPLY_LIST))
				{
					giveItems(player, BALTHUS_SUPPLY_BOX, 2);
					takeItems(player, BALTHUS_SUPPLY_LIST, -1);
					qs.setCond(3, false);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					showOnScreenMsg(player, NpcStringId.GO_FIND_AND_TALK_TO_TARTI, ExShowScreenMessage.TOP_CENTER, 5000);
					player.sendPacket(new ExTutorialShowId(MAP_TUTORIAL_ID));
					htmltext = event;
				}
				break;
			}
			case "tarti_balthus_q10554_03.htm":
			{
				if (qs.isStarted() && qs.isCond(3) && (getQuestItemsCount(player, BALTHUS_SUPPLY_BOX) >= 2))
				{
					takeItems(player, BALTHUS_SUPPLY_BOX, 1);
					qs.setCond(4, false);
					playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
					showOnScreenMsg(player, NpcStringId.GO_UP_THE_STAIRS_TO_THE_2ND_FLOOR_AND_NTALK_TO_BALTHUS_KNIGHT_CAPTAIN_STIG_MACH, ExShowScreenMessage.TOP_CENTER, 5000);
					player.sendPacket(new ExTutorialShowId(RAID_TUTORIAL_ID));
					htmltext = event;
				}
				break;
			}
			case "stig_q10554_03.htm":
			{
				if (!qs.isStarted() || !qs.isCond(4) || !hasQuestItems(player, BALTHUS_SUPPLY_BOX))
				{
					break;
				}
				
				// Retail rechecks the minimum level before it pays the reward.
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = getNoQuestLevelRewardMsg(player);
					break;
				}
				
				switch (player.getPlayerClass())
				{
					case FEOH_WIZARD:
					case AEORE_HEALER:
					{
						giveItems(player, BALTHUS_SUPPLY_BOX_WIZARD, 1);
						showOnScreenMsg(player, NpcStringId.OPEN_YOUR_INVENTORY_AND_DOUBLE_CLICK_THE_BALTHUS_KNIGHT_SUPPLY_BOX_NTO_CHECK_THE_BLESSED_SPIRITSHOTS, ExShowScreenMessage.TOP_CENTER, 10000);
						break;
					}
					case WYNN_SUMMONER:
					{
						giveItems(player, BALTHUS_SUPPLY_BOX_SUMMONER, 1);
						showOnScreenMsg(player, NpcStringId.OPEN_YOUR_INVENTORY_AND_DOUBLE_CLICK_THE_BALTHUS_KNIGHT_SUPPLY_BOX_NTO_CHECK_THE_BEAST_SOULSHOTS, ExShowScreenMessage.TOP_CENTER, 10000);
						break;
					}
					default:
					{
						giveItems(player, BALTHUS_SUPPLY_BOX_WARRIOR, 1);
						showOnScreenMsg(player, NpcStringId.OPEN_YOUR_INVENTORY_AND_DOUBLE_CLICK_THE_BALTHUS_KNIGHT_SUPPLY_BOX_NTO_CHECK_THE_SOULSHOTS, ExShowScreenMessage.TOP_CENTER, 10000);
						break;
					}
				}
				
				addExpAndSp(player, 514892511, 200000);
				player.sendPacket(new ExTutorialShowId(SOULSHOT_TUTORIAL_ID));
				takeItems(player, BALTHUS_SUPPLY_BOX, -1);
				qs.exitQuest(false, true);
				playSound(player, QuestSound.ITEMSOUND_QUEST_FINISH);
				htmltext = event;
				break;
			}
			default:
			{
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
		final int npcId = npc.getId();
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npcId == MCCOY)
				{
					htmltext = hasProvenMoreThanTalent(player) ? "mccoy_q10554_01.htm" : "mccoy_q10554_02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = qs.getCond();
				if (npcId == MCCOY)
				{
					if (cond == 1)
					{
						htmltext = "mccoy_q10554_06.htm";
					}
				}
				else if (npcId == CAMCUD)
				{
					if (cond == 1)
					{
						htmltext = hasQuestItems(player, BALTHUS_SUPPLY_LIST) ? "balthus_camcud_q10554_02.htm" : "balthus_camcud_q10554_01.htm";
					}
					else if (cond == 2)
					{
						htmltext = "balthus_camcud_q10554_05.htm";
					}
				}
				else if (npcId == SIBI)
				{
					if (cond < 2)
					{
						htmltext = "sivis_balthus_q10554_01.htm";
					}
					else if (cond == 2)
					{
						htmltext = "sivis_balthus_q10554_02.htm";
					}
					else if ((cond == 3) && (getQuestItemsCount(player, STOLEN_SECRET_BOX) >= 2))
					{
						htmltext = "sivis_balthus_q10554_04.htm";
					}
				}
				else if (npcId == TARTI)
				{
					if (cond < 3)
					{
						htmltext = "tarti_balthus_q10554_01.htm";
					}
					else if ((cond == 3) && (getQuestItemsCount(player, BALTHUS_SUPPLY_BOX) >= 2))
					{
						htmltext = "tarti_balthus_q10554_02.htm";
					}
					else if ((cond == 4) && hasQuestItems(player, BALTHUS_SUPPLY_BOX))
					{
						htmltext = "tarti_balthus_q10554_04.htm";
					}
				}
				else if (npcId == STIG)
				{
					if (cond < 4)
					{
						htmltext = "stig_q10554_01.htm";
					}
					else if ((cond == 4) && hasQuestItems(player, BALTHUS_SUPPLY_BOX))
					{
						htmltext = "stig_q10554_02.htm";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	private boolean hasProvenMoreThanTalent(Player player)
	{
		// BLOCKER: Retail gates this quest behind a prior quest.
		// Its numeric id never appears in the off-pack block, the client journal dump, or any donor branch handed to this session.
		// No verified class name exists to reference, so false keeps the gate conservative.
		// McCoy sends the player to Stig first, matching mccoy_q10554_02.htm, instead of inventing an id.
		// Once that earlier quest is identified, replace this with a hasQuestState lookup by name.
		return false;
	}
}
