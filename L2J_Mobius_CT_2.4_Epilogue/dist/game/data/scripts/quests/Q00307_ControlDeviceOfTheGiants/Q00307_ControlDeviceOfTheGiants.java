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
package quests.Q00307_ControlDeviceOfTheGiants;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.serverpackets.RadarControl;

/**
 * Control Device of the Giants (307)
 * @author Gladicek, malyelfik, Mobius
 */
public class Q00307_ControlDeviceOfTheGiants extends Quest
{
	// NPC
	private static final int DROPH = 32711;
	
	// RB
	private static final int GORGOLOS = 25681;
	private static final int LAST_TITAN_UTENUS = 25684;
	private static final int GIANT_MARPANAK = 25680;
	private static final int HEKATON_PRIME = 25687;
	
	// Items
	private static final int SUPPORT_ITEMS = 14850;
	private static final int CET_1_SHEET = 14851;
	private static final int CET_2_SHEET = 14852;
	private static final int CET_3_SHEET = 14853;
	
	// Misc
	private static final int MIN_LEVEL = 79;
	private static final int RESPAWN_DELAY = 3600000; // 1 hour
	private static Npc hekaton;
	
	public Q00307_ControlDeviceOfTheGiants()
	{
		super(307, "Control Device of the Giants");
		addStartNpc(DROPH);
		addTalkId(DROPH);
		addKillId(GORGOLOS, LAST_TITAN_UTENUS, GIANT_MARPANAK, HEKATON_PRIME);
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
			case "giant_q_dwarf_q0307_03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				break;
			}
			case "giant_q_dwarf_q0307_04.html":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				htmltext = hasQuestItems(player, CET_1_SHEET, CET_2_SHEET, CET_3_SHEET) ? "giant_q_dwarf_q0307_04a.html" : "giant_q_dwarf_q0307_04.html";
				break;
			}
			case "giant_q_dwarf_q0307_05.html":
			case "giant_q_dwarf_q0307_06.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				break;
			}
			case "giant_q_dwarf_q0307_05a.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				player.sendPacket(new RadarControl(0, 2, 186214, 61591, -4152));
				break;
			}
			case "giant_q_dwarf_q0307_05b.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				player.sendPacket(new RadarControl(0, 2, 187554, 60800, -4984));
				break;
			}
			case "giant_q_dwarf_q0307_05c.html":
			{
				if (!qs.isCond(1))
				{
					return null;
				}
				
				player.sendPacket(new RadarControl(0, 2, 193432, 53922, -4368));
				break;
			}
			case "spawn":
			{
				if (!qs.isCond(1) || !hasQuestItems(player, CET_1_SHEET, CET_2_SHEET, CET_3_SHEET))
				{
					return null;
				}
				
				if ((hekaton != null) && !hekaton.isDead())
				{
					return "giant_q_dwarf_q0307_09.html";
				}
				
				if ((GlobalVariablesManager.getInstance().getLong("GiantsControlDeviceRespawn", 0) - System.currentTimeMillis()) > 0)
				{
					return "giant_q_dwarf_q0307_09a.html";
				}
				
				takeItems(player, CET_1_SHEET, 1);
				takeItems(player, CET_2_SHEET, 1);
				takeItems(player, CET_3_SHEET, 1);
				hekaton = addSpawn(HEKATON_PRIME, 191777, 56197, -7624, 0, false, 0);
				htmltext = "giant_q_dwarf_q0307_09.html";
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
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "giant_q_dwarf_q0307_01.htm" : "giant_q_dwarf_q0307_02.htm";
		}
		else if (qs.isCond(1))
		{
			htmltext = !hasQuestItems(player, CET_1_SHEET, CET_2_SHEET, CET_3_SHEET) ? "giant_q_dwarf_q0307_07.html" : "giant_q_dwarf_q0307_08.html";
		}
		else if (qs.isCond(2))
		{
			giveItems(player, SUPPORT_ITEMS, 1);
			qs.exitQuest(true, true);
			htmltext = "giant_q_dwarf_q0307_10.html";
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final int npcId = npc.getId();
		if (npcId == HEKATON_PRIME)
		{
			GlobalVariablesManager.getInstance().set("GiantsControlDeviceRespawn", Long.toString(System.currentTimeMillis() + RESPAWN_DELAY));
		}
		
		// Retail picks a single random party member holding the quest, within party range.
		final Player partyMember = getRandomPartyMember(player, 1);
		if (partyMember == null)
		{
			return;
		}
		
		switch (npcId)
		{
			case GORGOLOS:
			{
				giveItems(partyMember, CET_1_SHEET, 1);
				playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				break;
			}
			case LAST_TITAN_UTENUS:
			{
				giveItems(partyMember, CET_2_SHEET, 1);
				playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				break;
			}
			case GIANT_MARPANAK:
			{
				giveItems(partyMember, CET_3_SHEET, 1);
				playSound(partyMember, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				break;
			}
			case HEKATON_PRIME:
			{
				getQuestState(partyMember, false).setCond(2, true);
				break;
			}
		}
	}
}
