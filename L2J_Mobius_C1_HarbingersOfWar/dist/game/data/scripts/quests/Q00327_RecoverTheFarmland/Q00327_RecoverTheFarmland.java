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
package quests.Q00327_RecoverTheFarmland;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * Recover the Farmland (327)
 * @author Mobius
 */
public class Q00327_RecoverTheFarmland extends Quest
{
	// NPCs
	private static final int PIOTUR = 30597;
	private static final int IRIS = 30034;
	private static final int ASHA = 30313;
	
	// Monsters
	private static final int TUREK_ORC_WARLORD = 20495;
	private static final int TUREK_ORC_ARCHER = 20496;
	private static final int TUREK_ORC_SKIRMISHER = 20497;
	private static final int TUREK_ORC_SUPPLIER = 20498;
	private static final int TUREK_ORC_FOOTMAN = 20499;
	private static final int TUREK_ORC_SENTINEL = 20500;
	private static final int TUREK_ORC_SHAMAN = 20501;
	
	// Items
	private static final int TUREK_DOGTAG = 1846;
	private static final int TUREK_MEDALLION = 1847;
	private static final int CLAY_URN_FRAGMENT = 1848;
	private static final int BRASS_TRINKET_PIECE = 1849;
	private static final int BRONZE_MIRROR_PIECE = 1850;
	private static final int JADE_NECKLACE_BEAD = 1851;
	private static final int ANCIENT_CLAY_URN = 1852;
	private static final int ANCIENT_BRASS_TIARA = 1853;
	private static final int ANCIENT_BRONZE_MIRROR = 1854;
	private static final int ANCIENT_JADE_NECKLACE = 1855;
	
	// Misc
	private static final int MIN_LEVEL = 25;
	private static final int CRAFT_PIECES = 5;
	private static final int CRAFT_CHANCE = 80;
	
	public Q00327_RecoverTheFarmland()
	{
		super(327, "Recover the Farmland");
		addStartNpc(PIOTUR);
		addTalkId(PIOTUR, IRIS, ASHA);
		addKillId(TUREK_ORC_WARLORD, TUREK_ORC_ARCHER, TUREK_ORC_SKIRMISHER, TUREK_ORC_SUPPLIER, TUREK_ORC_FOOTMAN, TUREK_ORC_SENTINEL, TUREK_ORC_SHAMAN);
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
			case "30034-01.htm":
			case "30313-01.htm":
			case "30597-07.htm":
			{
				return event;
			}
			case "30597-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "30597-06.htm":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				qs.exitQuest(true, true);
				return event;
			}
			case "30034-03.htm":
			{
				return exchangePieces(qs, player, CLAY_URN_FRAGMENT, 152, event);
			}
			case "30034-04.htm":
			{
				return exchangePieces(qs, player, BRASS_TRINKET_PIECE, 182, event);
			}
			case "30034-05.htm":
			{
				return exchangePieces(qs, player, BRONZE_MIRROR_PIECE, 182, event);
			}
			case "30034-06.htm":
			{
				return exchangePieces(qs, player, JADE_NECKLACE_BEAD, 182, event);
			}
			case "30034-07.htm":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				long exp = handInRelic(player, ANCIENT_CLAY_URN, 913);
				exp += handInRelic(player, ANCIENT_BRASS_TIARA, 1065);
				exp += handInRelic(player, ANCIENT_BRONZE_MIRROR, 1065);
				exp += handInRelic(player, ANCIENT_JADE_NECKLACE, 1294);
				if (exp == 0)
				{
					return "30034-02.htm";
				}
				
				addExpAndSp(player, exp, 0);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
				return event;
			}
			case "30313-02.htm":
			{
				return craftRelic(qs, player, CLAY_URN_FRAGMENT, ANCIENT_CLAY_URN, "30313-03.htm");
			}
			case "30313-04.htm":
			{
				return craftRelic(qs, player, BRASS_TRINKET_PIECE, ANCIENT_BRASS_TIARA, "30313-05.htm");
			}
			case "30313-06.htm":
			{
				return craftRelic(qs, player, BRONZE_MIRROR_PIECE, ANCIENT_BRONZE_MIRROR, "30313-07.htm");
			}
			case "30313-08.htm":
			{
				return craftRelic(qs, player, JADE_NECKLACE_BEAD, ANCIENT_JADE_NECKLACE, "30313-09.htm");
			}
			default:
			{
				return null;
			}
		}
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated())
		{
			return player.getLevel() < MIN_LEVEL ? "30597-01.htm" : "30597-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		final int npcId = npc.getId();
		if (npcId != PIOTUR)
		{
			return npcId + "-01.htm";
		}
		
		final int dogtags = getQuestItemsCount(player, TUREK_DOGTAG);
		final int medallions = getQuestItemsCount(player, TUREK_MEDALLION);
		if ((dogtags + medallions) == 0)
		{
			return "30597-04.htm";
		}
		
		takeItems(player, TUREK_DOGTAG, -1);
		takeItems(player, TUREK_MEDALLION, -1);
		giveAdena(player, (20 * dogtags) + (25 * medallions), true);
		return "30597-05.htm";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		final int proofId;
		final int pieceChance;
		switch (npc.getId())
		{
			case TUREK_ORC_ARCHER:
			{
				proofId = TUREK_DOGTAG;
				pieceChance = 9;
				break;
			}
			case TUREK_ORC_SKIRMISHER:
			{
				proofId = TUREK_MEDALLION;
				pieceChance = 11;
				break;
			}
			case TUREK_ORC_SUPPLIER:
			{
				proofId = TUREK_DOGTAG;
				pieceChance = 10;
				break;
			}
			case TUREK_ORC_FOOTMAN:
			{
				proofId = TUREK_DOGTAG;
				pieceChance = 8;
				break;
			}
			case TUREK_ORC_SENTINEL:
			{
				proofId = TUREK_DOGTAG;
				pieceChance = 7;
				break;
			}
			case TUREK_ORC_SHAMAN:
			{
				proofId = TUREK_MEDALLION;
				pieceChance = 12;
				break;
			}
			default:
			{
				proofId = TUREK_MEDALLION;
				pieceChance = 13;
				break;
			}
		}
		
		giveItems(killer, proofId, 1);
		playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		if (getRandom(100) < pieceChance)
		{
			giveItems(killer, getRandom(CLAY_URN_FRAGMENT, JADE_NECKLACE_BEAD), 1);
		}
	}
	
	/**
	 * Hands every carried piece of one kind to Iris in exchange for experience.
	 * @param qs the quest state of the talking player
	 * @param player the talking player
	 * @param itemId the piece Iris is buying
	 * @param exp how much experience one piece is worth
	 * @param page the page served when the exchange goes through
	 * @return the page to serve
	 */
	private String exchangePieces(QuestState qs, Player player, int itemId, int exp, String page)
	{
		if (!qs.isStarted())
		{
			return null;
		}
		
		final long count = getQuestItemsCount(player, itemId);
		if (count == 0)
		{
			return "30034-02.htm";
		}
		
		takeItems(player, itemId, -1);
		addExpAndSp(player, count * exp, 0);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		return page;
	}
	
	/**
	 * Hands every carried relic of one kind to Iris.
	 * @param player the talking player
	 * @param itemId the relic Iris is buying
	 * @param exp how much experience one relic is worth
	 * @return the experience the handed over relics are worth
	 */
	private long handInRelic(Player player, int itemId, int exp)
	{
		final long count = getQuestItemsCount(player, itemId);
		if (count == 0)
		{
			return 0;
		}
		
		takeItems(player, itemId, -1);
		return count * exp;
	}
	
	/**
	 * Lets Asha try to piece five fragments back into one relic. She spoils them one time in five.
	 * @param qs the quest state of the talking player
	 * @param player the talking player
	 * @param pieceId the fragment being handed in
	 * @param relicId the relic those fragments make
	 * @param page the page served when the work succeeds
	 * @return the page to serve
	 */
	private String craftRelic(QuestState qs, Player player, int pieceId, int relicId, String page)
	{
		if (!qs.isStarted() || (getQuestItemsCount(player, pieceId) < CRAFT_PIECES))
		{
			return null;
		}
		
		takeItems(player, pieceId, CRAFT_PIECES);
		if (getRandom(100) >= CRAFT_CHANCE)
		{
			return "30313-10.htm";
		}
		
		giveItems(player, relicId, 1);
		return page;
	}
}
