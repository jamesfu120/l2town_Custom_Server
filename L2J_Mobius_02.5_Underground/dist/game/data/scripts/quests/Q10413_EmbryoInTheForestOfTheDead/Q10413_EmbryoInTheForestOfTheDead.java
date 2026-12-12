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
package quests.Q10413_EmbryoInTheForestOfTheDead;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import quests.Q10412_ASuspiciousVagabondInTheForest.Q10412_ASuspiciousVagabondInTheForest;

/**
 * Embryo in the Forest of the Dead (10413)
 * @author St3eT, Trevor The Third
 */
public class Q10413_EmbryoInTheForestOfTheDead extends Quest
{
	// NPCs
	private static final int HATUBA = 33849;
	private static final int EMBRYO = 27509;
	private static final int CORRUPTED_KNIGHT = 21547;
	private static final int CORRUPTED_ROYAL_GUARD = 21549;
	private static final int RESURRECTED_ROYAL_GUARD = 21551;
	private static final int TRAMPLED_MAN = 21553;
	private static final int SLAUGHTER_EXECUTIONER = 21555;
	private static final int BONE_SNATCHER = 21557;
	private static final int BONE_MAKER = 21559;
	private static final int BONE_SHAPER = 21560;
	private static final int SACRIFICED_MAN = 21561;
	private static final int GUILLOTINES_GHOST = 21562;
	private static final int BONE_COLLECTOR = 21563;
	private static final int SKULL_COLLECTOR = 21564;
	private static final int BONE_ANIMATOR = 21565;
	private static final int SKULL_ANIMATOR = 21566;
	private static final int BONE_SLAYER = 21567;
	private static final int DEVIL_BAT = 21568;
	private static final int GHOST_OF_BETRAYER = 21570;
	private static final int GHOST_OF_REBEL_SOLDIER = 21571;
	private static final int BONE_SWEEPER = 21572;
	private static final int ATROX = 21573;
	private static final int BONE_GRINDER = 21574;
	private static final int GHOST_OF_GUILLOTINE = 21576;
	private static final int BEHEMOTH_ZOMBIE = 21578;
	private static final int GHOST_OF_REBEL_LEADER = 21579;
	private static final int BONE_CASTER = 21580;
	private static final int BONE_PUPPETEER = 21581;
	private static final int VAMPIRE_SOLDIER = 21582;
	private static final int BONE_SCAVENGER = 21583;
	private static final int VAMPIRE_MAGICIAN = 21585;
	private static final int VAMPIRE_ADEPT = 21586;
	private static final int VAMPIRE_WARRIOR = 21587;
	private static final int VAMPIRE_WIZARD = 21588;
	private static final int VAMPIRE_MAGISTER = 21590;
	private static final int VAMPIRE_MAGISTER_II = 21591;
	private static final int VAMPIRE_WARLORD = 21593;
	private static final int VAMPIRE_WARLORD_II = 21595;
	private static final int REQUIEM_LORD = 21596;
	private static final int REQUIEM_PRIEST = 21599;
	private static final int[] MONSTERS =
	{
		CORRUPTED_KNIGHT,
		CORRUPTED_ROYAL_GUARD,
		RESURRECTED_ROYAL_GUARD,
		TRAMPLED_MAN,
		SLAUGHTER_EXECUTIONER,
		BONE_SNATCHER,
		BONE_MAKER,
		BONE_SHAPER,
		SACRIFICED_MAN,
		GUILLOTINES_GHOST,
		BONE_COLLECTOR,
		SKULL_COLLECTOR,
		BONE_ANIMATOR,
		SKULL_ANIMATOR,
		BONE_SLAYER,
		DEVIL_BAT,
		GHOST_OF_BETRAYER,
		GHOST_OF_REBEL_SOLDIER,
		BONE_SWEEPER,
		ATROX,
		BONE_GRINDER,
		GHOST_OF_GUILLOTINE,
		BEHEMOTH_ZOMBIE,
		GHOST_OF_REBEL_LEADER,
		BONE_CASTER,
		BONE_PUPPETEER,
		VAMPIRE_SOLDIER,
		BONE_SCAVENGER,
		VAMPIRE_MAGICIAN,
		VAMPIRE_ADEPT,
		VAMPIRE_WARRIOR,
		VAMPIRE_WIZARD,
		VAMPIRE_MAGISTER,
		VAMPIRE_MAGISTER_II,
		VAMPIRE_WARLORD,
		VAMPIRE_WARLORD_II,
		REQUIEM_LORD,
		REQUIEM_PRIEST,
	};
	
	// Items
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 65;
	private static final int MAX_LEVEL = 70;
	
	// Rewards
	private static final int EXP_REWARD = 16968420;
	private static final int SP_REWARD = 4072;
	private static final int GUILD_COINS_REWARD = 63;
	
	public Q10413_EmbryoInTheForestOfTheDead()
	{
		super(10413);
		addStartNpc(HATUBA);
		addTalkId(HATUBA);
		addKillId(MONSTERS);
		addKillId(EMBRYO);
		addCondInCategory(CategoryType.MAGE_GROUP, "33849-09.htm");
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "33849-09.htm");
		addCondCompletedQuest(Q10412_ASuspiciousVagabondInTheForest.class.getSimpleName(), "33849-09.htm");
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
			case "33849-02.htm":
			case "33849-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33849-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "33849-07.html":
			{
				if (qs.isCond(2))
				{
					qs.exitQuest(false, true);
					giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
					addExpAndSp(player, EXP_REWARD, SP_REWARD);
					htmltext = event;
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
		String htmltext = null;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "33849-01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = qs.isCond(1) ? "33849-05.html" : "33849-06.html";
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isCond(1))
		{
			if (npc.getId() == EMBRYO)
			{
				final int count = qs.getInt("KillCount");
				
				if (count >= 50)
				{
					qs.setCond(2, true);
				}
				else
				{
					playSound(killer, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					qs.set("KillCount", count + 1);
				}
			}
			else
			{
				final Npc embryo = addSpawn(EMBRYO, npc, false, 60000);
				addAttackPlayerDesire(embryo, killer);
				embryo.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOU_DARE_INTERFERE_WITH_EMBRYO_SURELY_YOU_WISH_FOR_DEATH);
			}
		}
	}
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(1))
		{
			final Set<NpcLogListHolder> npcLogList = new HashSet<>(1);
			npcLogList.add(new NpcLogListHolder(EMBRYO, false, qs.getInt("KillCount")));
			return npcLogList;
		}
		
		return super.getNpcLogList(player);
	}
}