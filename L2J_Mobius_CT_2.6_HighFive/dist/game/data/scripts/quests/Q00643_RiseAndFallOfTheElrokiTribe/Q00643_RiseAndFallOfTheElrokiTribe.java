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
package quests.Q00643_RiseAndFallOfTheElrokiTribe;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.util.ArrayUtil;

/**
 * Rise and Fall of the Elroki Tribe (643)
 * @author Mobius
 */
public class Q00643_RiseAndFallOfTheElrokiTribe extends Quest
{
	// NPCs
	private static final int SINGSING = 32106;
	private static final int KARAKAWEI = 32117;
	
	// Item
	private static final int BONES_OF_A_PLAINS_DINOSAUR = 8776;
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int CHANCE_MOBS1 = 116;
	private static final int CHANCE_MOBS2 = 360;
	private static final int CHANCE_DEINO = 558;
	private static final int BONES_FOR_RITUAL = 300;
	private static final int ADENA_PER_BONE = 1374;
	
	// Rewards
	private static final int[] PIECE =
	{
		8712, // Sirra's Blade Edge
		8713, // Sword of Ipos Blade
		8714, // Barakiel's Axe Piece
		8715, // Behemoth's Tuning Fork Piece
		8716, // Naga Storm Piece
		8717, // Tiphon's Spear Edge
		8718, // Shyeed's Bow Shaft
		8719, // Sobekk's Hurricane Edge
		8720, // Themis' Tongue Piece
		8721, // Cabrio's Hand Head
		8722, // Daimon Crystal Fragment
	};
	
	// Mobs
	private static final int[] MOBS1 =
	{
		22200, // Ornithomimus
		22201, // Ornithomimus
		22202, // Ornithomimus
		22204, // Deinonychus
		22205, // Deinonychus
		22208, // Pachycephalosaurus
		22209, // Pachycephalosaurus
		22210, // Pachycephalosaurus
		22211, // Wild Strider
		22212, // Wild Strider
		22213, // Wild Strider
		22219, // Ornithomimus
		22220, // Deinonychus
		22221, // Pachycephalosaurus
		22222, // Wild Strider
		22224, // Ornithomimus
		22225, // Deinonychus
		22226, // Pachycephalosaurus
		22227, // Wild Strider
	};
	
	private static final int[] MOBS2 =
	{
		22742, // Ornithomimus
		22743, // Deinonychus
		22744, // Ornithomimus
		22745, // Deinonychus
	};
	
	private static final int DEINONYCHUS = 22203;
	
	public Q00643_RiseAndFallOfTheElrokiTribe()
	{
		super(643);
		addStartNpc(SINGSING);
		addTalkId(SINGSING, KARAKAWEI);
		addKillId(MOBS1);
		addKillId(MOBS2);
		addKillId(DEINONYCHUS);
		registerQuestItems(BONES_OF_A_PLAINS_DINOSAUR);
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
			case "32106-02.htm":
			{
				return qs.isCreated() && (player.getLevel() >= MIN_LEVEL) ? event : null;
			}
			case "32106-04.htm":
			{
				return qs.isCreated() ? event : null;
			}
			case "quest_accept":
			{
				if (!qs.isCreated())
				{
					return null;
				}
				
				if (player.getLevel() < MIN_LEVEL)
				{
					return "32106-07.html";
				}
				
				qs.startQuest();
				return "32106-03.html";
			}
			case "32106-05.html":
			case "32106-10.html":
			case "32106-13.html":
			case "32117-06.html":
			case "32117-07.html":
			{
				return qs.isStarted() ? event : null;
			}
			case "32117-02.html":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				// Retail marks the introduction on the quest state, so later visits open on the short page.
				qs.setCond(2);
				return event;
			}
			case "32106-09.html":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				final long bones = getQuestItemsCount(player, BONES_OF_A_PLAINS_DINOSAUR);
				if (bones == 0)
				{
					return null;
				}
				
				giveAdena(player, ADENA_PER_BONE * bones, true);
				takeItems(player, BONES_OF_A_PLAINS_DINOSAUR, -1);
				return event;
			}
			case "exit":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				final long bones = getQuestItemsCount(player, BONES_OF_A_PLAINS_DINOSAUR);
				if (bones > 0)
				{
					giveAdena(player, ADENA_PER_BONE * bones, true);
				}
				
				qs.exitQuest(true, true);
				return bones > 0 ? "32106-12.html" : "32106-11.html";
			}
			case "exchange":
			{
				if (!qs.isStarted())
				{
					return null;
				}
				
				if (getQuestItemsCount(player, BONES_OF_A_PLAINS_DINOSAUR) < BONES_FOR_RITUAL)
				{
					return "32117-04.html";
				}
				
				giveItems(player, getRandomEntry(PIECE), 5);
				takeItems(player, BONES_OF_A_PLAINS_DINOSAUR, BONES_FOR_RITUAL);
				playSound(player, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				return "32117-05.html";
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		if (qs.isCreated())
		{
			// Karakawei has nothing to say until Singsing has taken the player on.
			if (npcId != SINGSING)
			{
				return getNoQuestMsg(player);
			}
			
			return player.getLevel() >= MIN_LEVEL ? "32106-01.htm" : "32106-06.html";
		}
		
		if (qs.isStarted())
		{
			if (npcId == SINGSING)
			{
				return hasQuestItems(player, BONES_OF_A_PLAINS_DINOSAUR) ? "32106-08.html" : "32106-14.html";
			}
			
			// The tribe remembers whoever has already heard the story.
			return qs.isCond(2) ? "32117-03.html" : "32117-01.html";
		}
		
		return getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, -1, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		final int npcId = npc.getId();
		if (ArrayUtil.contains(MOBS1, npcId))
		{
			// The failed roll still pays a single bone, so these never drop nothing.
			giveItems(member, BONES_OF_A_PLAINS_DINOSAUR, getRandom(1000) < CHANCE_MOBS1 ? 2 : 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			return;
		}
		
		if (ArrayUtil.contains(MOBS2, npcId))
		{
			if (getRandom(1000) < CHANCE_MOBS2)
			{
				giveItems(member, BONES_OF_A_PLAINS_DINOSAUR, 1);
				playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
			}
			
			return;
		}
		
		if (getRandom(1000) < CHANCE_DEINO)
		{
			giveItems(member, BONES_OF_A_PLAINS_DINOSAUR, 1);
			playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
		}
	}
}
