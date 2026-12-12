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
package quests.Q00660_AidingTheFloranVillage;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Aiding the Floran Village (660)
 * @author Mobius
 */
public class Q00660_AidingTheFloranVillage extends Quest
{
	// NPC
	private static final int ALEX = 30291;
	private static final int MARIA = 30608;
	
	// Items
	private static final int SCROLL_ENCHANT_WEAPON_D_GRADE = 955;
	private static final int SCROLL_ENCHANT_ARMOR_D_GRADE = 956;
	private static final int WATCHING_EYES = 8074;
	private static final int ROUGHLY_HEWN_ROCK_GOLEM_SHARD = 8075;
	private static final int DELU_LIZARDMANS_SCALE = 8076;
	
	// Alex takes the proofs in this order when a batch is handed over.
	private static final int[] PROOFS =
	{
		WATCHING_EYES,
		ROUGHLY_HEWN_ROCK_GOLEM_SHARD,
		DELU_LIZARDMANS_SCALE
	};
	
	// Misc
	private static final int MIN_LEVEL = 30;
	private static final int ADENA_PER_PROOF = 100;
	private static final int ADENA_REWARD_1 = 13000;
	private static final int ADENA_REWARD_2 = 1000;
	private static final int ADENA_REWARD_3 = 20000;
	private static final int ADENA_REWARD_4 = 2000;
	private static final int ADENA_REWARD_5 = 45000;
	private static final int ADENA_REWARD_6 = 5000;
	private static final int DELU_LIZARDMAN_COMMANDER_DOUBLE_ITEM_CHANCE = 33;
	
	// Monsters
	private static final int DELU_LIZARDMAN_COMMANDER = 21107; // Delu Lizardman Commander
	
	private static final Map<Integer, ItemChanceHolder> MONSTERS = new HashMap<>();
	static
	{
		MONSTERS.put(21102, new ItemChanceHolder(WATCHING_EYES, 0.500)); // Watchman of the Plains
		MONSTERS.put(21106, new ItemChanceHolder(WATCHING_EYES, 0.630)); // Cursed Seer
		MONSTERS.put(21103, new ItemChanceHolder(ROUGHLY_HEWN_ROCK_GOLEM_SHARD, 0.520)); // Roughly Hewn Rock Golem
		MONSTERS.put(20781, new ItemChanceHolder(DELU_LIZARDMANS_SCALE, 0.650)); // Delu Lizardman Shaman
		MONSTERS.put(21104, new ItemChanceHolder(DELU_LIZARDMANS_SCALE, 0.650)); // Delu Lizardman Supplier
		MONSTERS.put(21105, new ItemChanceHolder(DELU_LIZARDMANS_SCALE, 0.750)); // Delu Lizardman Special Agent
	}
	
	public Q00660_AidingTheFloranVillage()
	{
		super(660, "Aiding the Floran Village");
		addStartNpc(MARIA, ALEX);
		addTalkId(MARIA, ALEX);
		addKillId(MONSTERS.keySet());
		addKillId(DELU_LIZARDMAN_COMMANDER);
		registerQuestItems(WATCHING_EYES, ROUGHLY_HEWN_ROCK_GOLEM_SHARD, DELU_LIZARDMANS_SCALE);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		if (event.equals("30608-06.htm"))
		{
			if (!qs.isCreated())
			{
				return null;
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return "30608-06a.htm";
			}
			
			qs.startQuest();
			return event;
		}
		
		if (event.equals("30291-03.htm"))
		{
			if (player.getLevel() < MIN_LEVEL)
			{
				return "30291-02.htm";
			}
			
			// Alex hands out the hunt himself, so a walk-in starts straight on the second step.
			if (qs.isCreated())
			{
				qs.setState(State.STARTED);
				qs.setCond(2);
				playSound(player, QuestSound.ITEMSOUND_QUEST_ACCEPT);
			}
			
			return event;
		}
		
		if (!qs.isStarted())
		{
			return null;
		}
		
		switch (event)
		{
			case "30608-02.htm":
			case "30608-03.html":
			case "30291-07.html":
			case "30291-09.html":
			case "30291-10.html":
			case "30291-14.html":
			case "30291-18.html":
			{
				return event;
			}
			case "30291-06.html":
			{
				final long proofs = getProofCount(player);
				if (proofs == 0)
				{
					return "30291-08.html";
				}
				
				giveAdena(player, proofs * ADENA_PER_PROOF, true);
				takeItems(player, -1, WATCHING_EYES, ROUGHLY_HEWN_ROCK_GOLEM_SHARD, DELU_LIZARDMANS_SCALE);
				return event;
			}
			case "30291-08a.html":
			{
				takeItems(player, -1, WATCHING_EYES, ROUGHLY_HEWN_ROCK_GOLEM_SHARD, DELU_LIZARDMANS_SCALE);
				qs.exitQuest(true, true);
				return event;
			}
			case "30291-12.html":
			{
				if (getProofCount(player) < 100)
				{
					return "30291-11.html";
				}
				
				takeProofs(player, 100);
				if (getRandom(99) <= 50)
				{
					giveAdena(player, ADENA_REWARD_2, true);
					return "30291-13.html";
				}
				
				giveItems(player, SCROLL_ENCHANT_ARMOR_D_GRADE, 1);
				giveAdena(player, ADENA_REWARD_1, true);
				return event;
			}
			case "30291-16.html":
			{
				if (getProofCount(player) < 200)
				{
					return "30291-15.html";
				}
				
				takeProofs(player, 200);
				if (getRandom(100) < 50)
				{
					giveAdena(player, ADENA_REWARD_4, true);
					return "30291-17.html";
				}
				
				if (getRandom(2) == 0)
				{
					giveItems(player, SCROLL_ENCHANT_ARMOR_D_GRADE, 1);
					giveAdena(player, ADENA_REWARD_3, true);
				}
				else
				{
					giveItems(player, SCROLL_ENCHANT_WEAPON_D_GRADE, 1);
				}
				
				return event;
			}
			case "30291-20.html":
			{
				if (getProofCount(player) < 500)
				{
					return "30291-19.html";
				}
				
				takeProofs(player, 500);
				if (getRandom(100) < 50)
				{
					giveAdena(player, ADENA_REWARD_6, true);
					return "30291-21.html";
				}
				
				giveItems(player, SCROLL_ENCHANT_WEAPON_D_GRADE, 1);
				giveAdena(player, ADENA_REWARD_5, true);
				return event;
			}
			case "30291-22.html":
			{
				final long proofs = getProofCount(player);
				if (proofs > 0)
				{
					giveAdena(player, proofs * ADENA_PER_PROOF, true);
				}
				
				takeItems(player, -1, WATCHING_EYES, ROUGHLY_HEWN_ROCK_GOLEM_SHARD, DELU_LIZARDMANS_SCALE);
				qs.exitQuest(true, true);
				return proofs > 0 ? event : "30291-23.html";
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
			if (npcId == MARIA)
			{
				return player.getLevel() >= MIN_LEVEL ? "30608-01.htm" : "30608-04.html";
			}
			
			return player.getLevel() >= MIN_LEVEL ? "30291-01.htm" : "30291-02.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (npcId == MARIA)
		{
			return "30608-05.html";
		}
		
		// Anyone sent along by Maria still has to be put on the hunt by Alex.
		if (qs.isCond(1))
		{
			qs.setCond(2, true);
			return "30291-04.html";
		}
		
		return qs.isCond(2) ? "30291-05.html" : getNoQuestMsg(player);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, 2, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		final ItemChanceHolder item = MONSTERS.get(npc.getId());
		if (item != null)
		{
			giveItemRandomly(member, npc, item.getId(), item.getCount(), 0, item.getChance(), true);
			return;
		}
		
		// The commander always sheds a scale, and a third of the time it sheds two.
		giveItems(member, DELU_LIZARDMANS_SCALE, getRandom(100) < DELU_LIZARDMAN_COMMANDER_DOUBLE_ITEM_CHANCE ? 2 : 1);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	private long getProofCount(Player player)
	{
		return getQuestItemsCount(player, WATCHING_EYES, ROUGHLY_HEWN_ROCK_GOLEM_SHARD, DELU_LIZARDMANS_SCALE);
	}
	
	private void takeProofs(Player player, long required)
	{
		long left = required;
		for (int itemId : PROOFS)
		{
			final long taken = Math.min(getQuestItemsCount(player, itemId), left);
			takeItems(player, itemId, taken);
			left -= taken;
			if (left == 0)
			{
				return;
			}
		}
	}
}
