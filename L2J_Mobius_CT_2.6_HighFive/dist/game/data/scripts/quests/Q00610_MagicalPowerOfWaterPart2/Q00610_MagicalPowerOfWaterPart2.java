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
package quests.Q00610_MagicalPowerOfWaterPart2;

import org.l2jmobius.gameserver.config.NpcConfig;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * Magical Power of Water - Part 2 (610)
 * @author Mobius
 */
public class Q00610_MagicalPowerOfWaterPart2 extends Quest
{
	// NPCs
	private static final int ASEFA = 31372;
	private static final int VARKA_TOTEM = 31560;
	
	// Monster
	private static final int ASHUTAR = 25316;
	
	// Items
	private static final int GREEN_TOTEM = 7238;
	private static final int ASHUTAR_HEART = 7239;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	
	public Q00610_MagicalPowerOfWaterPart2()
	{
		super(610);
		addStartNpc(ASEFA);
		addTalkId(ASEFA, VARKA_TOTEM);
		addKillId(ASHUTAR);
		registerQuestItems(GREEN_TOTEM, ASHUTAR_HEART);
		
		final long test = GlobalVariablesManager.getInstance().getLong("Q00610_respawn", 0);
		final long remain = test != 0 ? test - System.currentTimeMillis() : 0;
		if (remain > 0)
		{
			startScriptTimer("spawn_npc", remain);
		}
		else
		{
			spawnVarkaTotem();
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (player == null)
		{
			return null;
		}
		
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("31372-02.html"))
		{
			if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !hasQuestItems(player, GREEN_TOTEM))
			{
				return null;
			}
			
			qs.startQuest();
			return event;
		}
		
		if (!qs.isStarted())
		{
			return null;
		}
		
		if (event.equals("give_heart"))
		{
			if (!hasQuestItems(player, ASHUTAR_HEART))
			{
				return "31372-07.html";
			}
			
			addExpAndSp(player, 10000, 0);
			qs.exitQuest(true, true);
			return "31372-06.html";
		}
		
		if (event.equals("spawn_totem"))
		{
			return hasQuestItems(player, GREEN_TOTEM) ? spawnAshutar(npc, qs) : "31560-04.html";
		}
		
		return null;
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (event.equals("despawn_ashutar"))
		{
			npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.THE_POWER_OF_CONSTRAINT_IS_GETTING_WEAKER_YOUR_RITUAL_HAS_FAILED));
			npc.deleteMe();
			spawnVarkaTotem();
		}
		
		if (event.equals("spawn_npc"))
		{
			spawnVarkaTotem();
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		String htmltext = getNoQuestMsg(player);
		if (npcId == ASEFA)
		{
			if (qs.isCreated())
			{
				if (player.getLevel() < MIN_LEVEL)
				{
					htmltext = "31372-00b.html";
				}
				else
				{
					htmltext = hasQuestItems(player, GREEN_TOTEM) ? "31372-01.htm" : "31372-00a.html";
				}
			}
			else if (qs.isStarted())
			{
				if (qs.isCond(1))
				{
					htmltext = "31372-03.html";
				}
				else
				{
					htmltext = hasQuestItems(player, ASHUTAR_HEART) ? "31372-04.html" : "31372-05.html";
				}
			}
		}
		else if ((npcId == VARKA_TOTEM) && qs.isStarted())
		{
			switch (qs.getCond())
			{
				case 1:
				{
					htmltext = "31560-01.html";
					break;
				}
				case 2:
				{
					htmltext = spawnAshutar(npc, qs);
					break;
				}
				case 3:
				{
					htmltext = "31560-05.html";
					break;
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		if (npc.getId() != ASHUTAR)
		{
			return;
		}
		
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !LocationUtil.checkIfInRange(PlayerConfig.ALT_PARTY_RANGE, npc, player, false))
		{
			return;
		}
		
		final int cond = qs.getCond();
		if ((cond != 1) && (cond != 2))
		{
			return;
		}
		
		if (cond == 1)
		{
			takeItems(player, GREEN_TOTEM, 1);
		}
		
		if (!hasQuestItems(player, ASHUTAR_HEART))
		{
			giveItems(player, ASHUTAR_HEART, 1);
		}
		
		qs.setCond(3, true);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int respawnDelay = getRandom((int) (43200000 * NpcConfig.RAID_MIN_RESPAWN_MULTIPLIER), (int) (129600000 * NpcConfig.RAID_MAX_RESPAWN_MULTIPLIER));
		cancelScriptTimer("despawn_ashutar", npc);
		GlobalVariablesManager.getInstance().set("Q00610_respawn", String.valueOf(System.currentTimeMillis() + respawnDelay));
		startScriptTimer("spawn_npc", respawnDelay);
		executeForEachPlayer(killer, npc, isSummon, true, false);
	}
	
	private String spawnAshutar(Npc npc, QuestState qs)
	{
		if (hasScriptTimer("spawn_npc"))
		{
			return "31560-03.html";
		}
		
		if (qs.isCond(1))
		{
			takeItems(qs.getPlayer(), GREEN_TOTEM, 1);
			qs.setCond(2, true);
		}
		
		npc.deleteMe();
		final Npc ashutar = addSpawn(ASHUTAR, 104825, -36926, -1136, 0, false, 0);
		ashutar.broadcastPacket(new NpcSay(ashutar, ChatType.NPC_GENERAL, NpcStringId.THE_MAGICAL_POWER_OF_WATER_COMES_FROM_THE_POWER_OF_STORM_AND_HAIL_IF_YOU_DARE_TO_CONFRONT_IT_ONLY_DEATH_WILL_AWAIT_YOU));
		startScriptTimer("despawn_ashutar", 1200000, ashutar);
		return "31560-02.html";
	}
	
	private void spawnVarkaTotem()
	{
		addSpawn(VARKA_TOTEM, 105452, -36775, -1050, 34000, false, 0, true);
	}
}
